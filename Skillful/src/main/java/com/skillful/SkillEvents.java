package com.skillful;

import com.skillful.network.MessageSyncSkills;
import com.skillful.network.NetworkHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockMelon;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** All gameplay hooks: XP sources and skill effects. */
public class SkillEvents {
    private static final UUID ATHLETICS_SPEED_ID = UUID.fromString("5f1d2c3a-7b4e-4c1d-9a8f-3e2b1c0d4a55");
    private static final long NONE = Long.MIN_VALUE;

    /** Key of the block that was just broken although a player had placed it (no bonus drops for it). */
    private long skipBonusKey = NONE;

    // ------------------------------------------------------------------ data

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(new ResourceLocation(Skillful.MODID, "skills"), new SkillsCapability.Provider());
        }
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerSkills old = PlayerSkills.of(event.getOriginal());
        PlayerSkills now = PlayerSkills.of(event.getEntityPlayer());
        if (old != null && now != null) {
            now.copyFrom(old);
        }
    }

    // ------------------------------------------------------------ gathering

    @Nullable
    private static Skill toolSkill(IBlockState state) {
        String tool = state.getBlock().getHarvestTool(state);
        if ("pickaxe".equals(tool)) {
            return Skill.MINING;
        }
        if ("axe".equals(tool)) {
            return Skill.WOODCUTTING;
        }
        if ("shovel".equals(tool)) {
            return Skill.EXCAVATION;
        }
        Material material = state.getMaterial();
        // Several vanilla blocks do not declare a Forge harvest tool.
        if (material == Material.WOOD) return Skill.WOODCUTTING;
        if (material == Material.GROUND || material == Material.GRASS || material == Material.SAND || material == Material.CLAY) return Skill.EXCAVATION;
        if (material == Material.ROCK || material == Material.IRON) return Skill.MINING;
        return null;
    }

    private static boolean isFarmingBlock(IBlockState state) {
        Block block = state.getBlock();
        if (block instanceof BlockCrops) {
            return ((BlockCrops) block).isMaxAge(state);
        }
        if (block instanceof BlockNetherWart) {
            return state.getValue(BlockNetherWart.AGE) >= 3;
        }
        return block instanceof BlockMelon || block instanceof BlockPumpkin;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlace(BlockEvent.PlaceEvent event) {
        World world = event.getWorld();
        if (!world.isRemote) {
            IBlockState state = world.getBlockState(event.getPos());
            // Planting immature crops is legitimate farming, not place/break farming.
            if ((state.getBlock() instanceof BlockCrops || state.getBlock() instanceof BlockNetherWart) && !isFarmingBlock(state)) return;
            PlacedBlocks.add(world.provider.getDimension(), event.getPos());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        EntityPlayer player = event.getPlayer();
        if (world.isRemote || player == null) {
            return;
        }
        BlockPos pos = event.getPos();
        IBlockState state = event.getState();
        int dimension = world.provider.getDimension();

        skipBonusKey = NONE;
        if (PlacedBlocks.remove(dimension, pos)) {
            skipBonusKey = PlacedBlocks.key(dimension, pos);
            return;
        }

        if (!SkillManager.canEarn(player)) return;

        if (isFarmingBlock(state)) {
            int xp = state.getBlock() instanceof BlockNetherWart || state.getBlock() instanceof BlockMelon
                    || state.getBlock() instanceof BlockPumpkin ? 4 : 3;
            SkillManager.addXp(player, Skill.FARMING, xp);
            return;
        }

        Skill skill = toolSkill(state);
        if (skill == null || !state.getBlock().canHarvestBlock(world, pos, player)) {
            return;
        }
        float hardness = state.getBlockHardness(world, pos);
        if (hardness <= 0F) {
            return;
        }
        SkillManager.addXp(player, skill, MathHelper.clamp(Math.round(hardness * 1.5F), 1, 15));
    }

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        World world = event.getWorld();
        EntityPlayer player = event.getHarvester();
        if (world.isRemote || event.isSilkTouching() || player == null || !SkillManager.canEarn(player)) {
            return;
        }
        if (PlacedBlocks.key(world.provider.getDimension(), event.getPos()) == skipBonusKey) {
            skipBonusKey = NONE;
            return;
        }
        IBlockState state = event.getState();
        Skill skill = isFarmingBlock(state) ? Skill.FARMING : toolSkill(state);
        PlayerSkills s = PlayerSkills.of(player);
        if (skill == null || s == null) {
            return;
        }
        double chance = SkillMath.dropChance(s.effective(skill));
        if (chance > 0D && world.rand.nextDouble() < chance) {
            List<ItemStack> extra = new ArrayList<ItemStack>();
            for (ItemStack stack : event.getDrops()) {
                extra.add(stack.copy());
            }
            event.getDrops().addAll(extra);
        }
    }

    /** Runs on both sides (the client predicts breaking speed with its own copy of the data). */
    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Skill skill = toolSkill(event.getState());
        PlayerSkills s = PlayerSkills.of(event.getEntityPlayer());
        if (skill == null || s == null) {
            return;
        }
        double bonus = SkillMath.gatherSpeedBonus(s.effective(skill));
        if (bonus > 0D) {
            event.setNewSpeed((float) (event.getNewSpeed() * (1.0D + bonus)));
        }
    }

    @SubscribeEvent
    public void onBaby(BabyEntitySpawnEvent event) {
        EntityPlayer player = event.getCausedByPlayer();
        if (player != null) {
            SkillManager.addXp(player, Skill.FARMING, 6);
        }
    }

    // --------------------------------------------------------------- combat

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target.world.isRemote) {
            return;
        }
        DamageSource source = event.getSource();
        Entity attacker = source.getTrueSource();

        // The player deals damage: Melee / Archery.
        if (attacker instanceof EntityPlayer && !(target instanceof EntityPlayer) && !(target instanceof EntityArmorStand)
                && SkillManager.canEarn((EntityPlayer) attacker)) {
            EntityPlayer player = (EntityPlayer) attacker;
            Skill skill = null;
            if (source.getImmediateSource() == attacker && "player".equals(source.getDamageType())) {
                skill = Skill.MELEE;
            } else if (source.isProjectile() && source.getImmediateSource() instanceof EntityArrow) {
                skill = Skill.ARCHERY;
            }
            PlayerSkills s = skill == null ? null : PlayerSkills.of(player);
            float original = event.getAmount();
            if (s != null && original > 0F) {
                double bonus = SkillMath.damageBonus(s.effective(skill));
                event.setAmount((float) (original * (1.0D + bonus)));
                float dealt = Math.min(original, target.getHealth());
                SkillManager.addXp(player, skill, MathHelper.clamp(Math.round(dealt * 0.5F), 1, 10));
            }
        }

        // The player takes damage: Toughness.
        if (target instanceof EntityPlayer && SkillManager.canEarn((EntityPlayer) target) && !source.isDamageAbsolute()) {
            EntityPlayer victim = (EntityPlayer) target;
            PlayerSkills s = PlayerSkills.of(victim);
            float original = event.getAmount();
            if (s != null && original > 0F) {
                double reduction = SkillMath.damageReduction(s.effective(Skill.TOUGHNESS));
                event.setAmount((float) (original * (1.0D - reduction)));
                SkillManager.addXp(victim, Skill.TOUGHNESS, MathHelper.clamp(Math.round(original * 0.5F), 1, 10));
            }
        }
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof EntityPlayer) || event.getEntity().world.isRemote) {
            return;
        }
        PlayerSkills s = PlayerSkills.of((EntityPlayer) event.getEntity());
        if (s != null) {
            float reduced = event.getDistance() - (float) SkillMath.fallReduction(s.effective(Skill.ATHLETICS));
            event.setDistance(Math.max(0F, reduced));
        }
    }

    // ----------------------------------------------------------------- tick

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        PlayerSkills s = PlayerSkills.of(player);
        if (s == null) {
            return;
        }

        // Athletics XP: 1 XP per 16 blocks sprinted on the ground.
        if (s.hasLastPos && s.lastDimension == player.dimension && SkillManager.canEarn(player)) {
            double dx = player.posX - s.lastX;
            double dz = player.posZ - s.lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 3.0D && player.isSprinting() && player.onGround && !player.isRiding()
                    && !MotionState.active(player, MotionState.ROLL) && !MotionState.active(player, MotionState.GLIDE)) {
                s.athleticsDistance += (float) dist;
                if (s.athleticsDistance >= 16F) {
                    s.athleticsDistance -= 16F;
                    SkillManager.addXp(player, Skill.ATHLETICS, 1);
                }
            }
        }
        s.lastDimension = player.dimension;
        s.lastX = player.posX;
        s.lastZ = player.posZ;
        s.hasLastPos = true;

        if (player.ticksExisted % 20 == 0) {
            updateAthleticsSpeed(player, s);
        }

        if (s.syncCooldown > 0) {
            s.syncCooldown--;
        }
        if (s.dirty && s.syncCooldown <= 0) {
            NetworkHandler.INSTANCE.sendTo(new MessageSyncSkills(s), player);
            Arrays.fill(s.pendingGain, 0);
            s.dirty = false;
            s.syncCooldown = 10;
        }
    }

    private static void updateAthleticsSpeed(EntityPlayerMP player, PlayerSkills s) {
        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }
        double bonus = SkillMath.athleticsSpeed(s.effective(Skill.ATHLETICS));
        AttributeModifier old = attribute.getModifier(ATHLETICS_SPEED_ID);
        if (old != null) {
            if (Math.abs(old.getAmount() - bonus) < 1.0E-9D && old.getOperation() == 1) {
                return;
            }
            attribute.removeModifier(ATHLETICS_SPEED_ID);
        }
        if (bonus > 0D) {
            attribute.applyModifier(new AttributeModifier(ATHLETICS_SPEED_ID, "Skillful athletics", bonus, 1).setSaved(false));
        }
    }
}

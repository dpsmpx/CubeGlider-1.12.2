package com.cwchar;

import java.util.UUID;
import net.minecraft.init.Enchantments;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

public class ServerEvents {
    private static final String TAG = "cwchar";
    private static final UUID HEALTH_ID = UUID.fromString("5c1e6f0a-3b7d-4a52-9f1e-0d2a8b6c4e11");
    private static final UUID SPEED_ID = UUID.fromString("a7d3b9c2-61f4-4e08-8c35-72b1e5f9d003");
    private static final UUID ATKSPD_ID = UUID.fromString("e92f4a68-0c1b-47d5-b3a6-18f7c2d5a9b7");

    public static CharacterData get(EntityPlayer p) {
        NBTTagCompound persisted = p.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        return persisted.hasKey(TAG) ? CharacterData.readNBT(persisted.getCompoundTag(TAG)) : new CharacterData();
    }

    private static void save(EntityPlayer p, CharacterData d) {
        NBTTagCompound root = p.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        persisted.setTag(TAG, d.writeNBT());
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
    }

    /** Called when a client confirms the editor. Validates, stores, applies, broadcasts. */
    public static void apply(EntityPlayerMP p, CharacterData data) {
        if (!p.isEntityAlive() || p.isSpectator()) return;
        data.clamp();
        boolean first = !get(p).created;
        data.created = true;
        save(p, data);
        applyBonuses(p, data);
        if (first) {
            giveStartItems(p, data.cls);
            p.setHealth(p.getMaxHealth());
        }
        Network.CHANNEL.sendToAll(new Network.PacketSync(p.getUniqueID(), data));
    }

    private static void setMod(EntityPlayer p, IAttribute attr, UUID id, double amount, int op, boolean on) {
        IAttributeInstance inst = p.getEntityAttribute(attr);
        if (inst == null) return;
        AttributeModifier existing = inst.getModifier(id);
        if (on && existing != null && existing.getAmount() == amount && existing.getOperation() == op) return;
        if (existing != null) inst.removeModifier(id);
        if (on) inst.applyModifier(new AttributeModifier(id, "cwchar.class", amount, op).setSaved(false));
    }

    public static void applyBonuses(EntityPlayer p, CharacterData d) {
        boolean c = d.created;
        setMod(p, SharedMonsterAttributes.MAX_HEALTH, HEALTH_ID, 6.0, 0, c && d.cls == 0);
        double spd = d.cls == 1 ? 0.10 : (d.cls == 3 ? 0.05 : 0);
        setMod(p, SharedMonsterAttributes.MOVEMENT_SPEED, SPEED_ID, spd, 1, c && spd > 0);
        setMod(p, SharedMonsterAttributes.ATTACK_SPEED, ATKSPD_ID, 0.6, 0, c && d.cls == 3);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void give(EntityPlayer p, ItemStack s) {
        if (!p.inventory.addItemStackToInventory(s)) p.dropItem(s, false);
    }

    private static void giveStartItems(EntityPlayer p, int cls) {
        switch (cls) {
            case 0: give(p, new ItemStack(Items.IRON_SWORD)); give(p, new ItemStack(Items.SHIELD)); break;
            case 1: give(p, new ItemStack(Items.BOW)); give(p, new ItemStack(Items.ARROW, 32)); break;
            case 2: {
                ItemStack staff = new ItemStack(Items.STICK);
                staff.addEnchantment(Enchantments.FIRE_ASPECT, 1);
                staff.setStackDisplayName("Посох мага");
                give(p, staff);
                break;
            }
            default: give(p, new ItemStack(Items.STONE_SWORD)); give(p, new ItemStack(Items.ENDER_PEARL, 2)); break;
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent e) {
        if (!(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        CharacterData d = get(p);
        applyBonuses(p, d);
        for (EntityPlayerMP o : p.getServer().getPlayerList().getPlayers()) {
            Network.CHANNEL.sendTo(new Network.PacketSync(o.getUniqueID(), get(o)), p);
        }
        Network.CHANNEL.sendToAll(new Network.PacketSync(p.getUniqueID(), d));
        if (!d.created) Network.CHANNEL.sendTo(new Network.PacketOpen(), p);
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone e) {
        NBTTagCompound old = e.getOriginal().getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (old.hasKey(TAG)) save(e.getEntityPlayer(), CharacterData.readNBT(old.getCompoundTag(TAG)));
    }

    @SubscribeEvent
    public void onRespawn(PlayerRespawnEvent e) {
        if (!(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        CharacterData d = get(p);
        applyBonuses(p, d);
        Network.CHANNEL.sendToAll(new Network.PacketSync(p.getUniqueID(), d));
        if (!d.created) Network.CHANNEL.sendTo(new Network.PacketOpen(), p);
    }
}

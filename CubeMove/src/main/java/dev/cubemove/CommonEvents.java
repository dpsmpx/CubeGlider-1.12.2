package dev.cubemove;

import java.util.UUID;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Работает и на клиенте, и на сервере. */
public class CommonEvents {
    private static final UUID SPEED_UUID = UUID.fromString("7a3c1f52-9d0e-4b6a-8a41-3c5e2f7b9d10");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.START) {
            return;
        }
        EntityPlayer p = e.player;

        // Лёгкое вхождение на блоки (должно быть и на сервере, иначе будут откаты позиции).
        p.stepHeight = CubeConfig.stepHeight;

        if (p.world.isRemote) return; // vanilla attribute sync is authoritative
        if (p instanceof EntityPlayerMP) RollManager.tick((EntityPlayerMP) p);

        // Shared additive base-speed modifiers (class + movement + athletics).
        IAttributeInstance attr = p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (attr != null) {
            AttributeModifier cur = attr.getModifier(SPEED_UUID);
            double want = CubeConfig.speedBonus;
            if (want <= 0.0D) {
                if (cur != null) {
                    attr.removeModifier(cur);
                }
            } else if (cur == null || cur.getAmount() != want || cur.getOperation() != 1) {
                if (cur != null) {
                    attr.removeModifier(cur);
                }
                attr.applyModifier(new AttributeModifier(SPEED_UUID, "Cube Move speed", want, 1).setSaved(false));
            }
        }
    }

    /** Неуязвимость во время переката (только сервер решает). */
    @SubscribeEvent
    public void onAttack(LivingAttackEvent e) {
        if (!CubeConfig.rollIFrames || e.getEntityLiving().world.isRemote) {
            return;
        }
        if (!(e.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        DamageSource src = e.getSource();
        if (src.canHarmInCreative()) {
            return; // пустота, /kill
        }
        if (src.getTrueSource() == null && !src.isProjectile() && !src.isExplosion()) {
            return; // падение, огонь и т.п. продолжают наносить урон
        }
        if (RollManager.isRolling((EntityPlayer) e.getEntityLiving())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        RollManager.clear(e.player);
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) { RollManager.clear(e.player); }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) { RollManager.clear(e.player); }

    @SubscribeEvent
    public void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent e) { RollManager.clear(e.player); }
}

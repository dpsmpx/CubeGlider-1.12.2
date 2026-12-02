package dev.cubemove.client;

import dev.cubemove.CubeConfig;
import dev.cubemove.MotionState;
import dev.cubemove.RollManager;
import dev.cubemove.net.NetworkHandler;
import dev.cubemove.net.PacketRollStart;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

/**
 * Клиентская часть: перекат (ввод + физика), наклоны тела, плавная камера при подъёме на блок.
 *
 * Соглашение об углах: yaw как в Minecraft; вектор вперёд = (-sin yaw, cos yaw).
 */
@SideOnly(Side.CLIENT)
public class ClientHandler {
    public static final KeyBinding KEY_ROLL =
            new KeyBinding("key.cubemove.roll", Keyboard.KEY_LMENU, "key.categories.cubemove");

    /** entityId -> идущий перекат (и свой, и чужих игроков). Трогаем только из главного потока. */
    private static final Map<Integer, RollState> ROLLS = new HashMap<Integer, RollState>();
    private static final Map<Integer, LeanState> LEAN = new HashMap<Integer, LeanState>();

    private static final class LeanState {
        float vx;
        float vz;
        long last;
    }

    private final Minecraft mc = Minecraft.getMinecraft();

    // перекат
    private long nextRollTime;
    private net.minecraft.world.World rollWorld;
    private EntityPlayer rollPlayer;

    // плавная камера на ступеньках
    private EntityPlayer lastPlayer;
    private double lastY;
    private boolean lastGround;
    private float stepLag;
    private long lastCamNanos;
    private float smoothStrafe;

    // рендер: что нужно вернуть в Post
    private boolean pushed;
    private boolean restoreAngles;
    private float sBody, sPBody, sHead, sPHead, sPitch, sPPitch;

    // ------------------------------------------------------------------ перекат

    public static void onRemoteRoll(int entityId, float yaw) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        if (!Float.isFinite(yaw)) {
            ROLLS.remove(entityId);
            Entity entity = mc.world.getEntityByID(entityId);
            if (entity != null) MotionState.set(entity, MotionState.ROLL, false);
            return;
        }
        if (entityId == mc.player.getEntityId()) {
            return; // свой перекат мы уже запустили локально
        }
        ROLLS.put(entityId, new RollState(yaw));
        Entity entity = mc.world.getEntityByID(entityId);
        if (entity != null) MotionState.set(entity, MotionState.ROLL, true);
    }

    private void tryRoll(EntityPlayerSP p) {
        if (ROLLS.containsKey(p.getEntityId())) {
            return;
        }
        long now = mc.world.getTotalWorldTime();
        if (now < nextRollTime) {
            return;
        }
        if (!p.onGround || !RollManager.canContinue(p)) {
            return;
        }

        // Направление: куда жмёт игрок; если стоит на месте - куда смотрит.
        float forward = p.movementInput.moveForward;
        float strafe = p.movementInput.moveStrafe;
        float dir = p.rotationYaw;
        if (Math.abs(forward) > 0.01F || Math.abs(strafe) > 0.01F) {
            double rad = Math.toRadians(p.rotationYaw);
            double dx = strafe * Math.cos(rad) - forward * Math.sin(rad);
            double dz = forward * Math.cos(rad) + strafe * Math.sin(rad);
            dir = (float) Math.toDegrees(Math.atan2(-dx, dz));
        }

        ROLLS.put(p.getEntityId(), new RollState(dir));
        MotionState.set(p, MotionState.ROLL, true);
        nextRollTime = now + CubeConfig.rollCooldown;
        NetworkHandler.CHANNEL.sendToServer(new PacketRollStart(dir));
    }

    /** Во время переката ввод игрока отключён (ни ходьбы, ни прыжка). */
    @SubscribeEvent
    public void onInput(InputUpdateEvent e) {
        if (ROLLS.containsKey(e.getEntityPlayer().getEntityId())) {
            MovementInput in = e.getMovementInput();
            in.moveForward = 0.0F;
            in.moveStrafe = 0.0F;
            in.jump = false;
            in.sneak = false;
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.START || e.side != Side.CLIENT || e.player != mc.player) {
            return;
        }
        EntityPlayer p = e.player;

        // Лучшая управляемость в воздухе.
        p.jumpMovementFactor = MotionState.active(p, MotionState.GLIDE) ? 0.02F : CubeConfig.airControl;

        RollState r = ROLLS.get(p.getEntityId());
        if (r != null) {
            if (!RollManager.canContinue(p)) {
                ROLLS.remove(p.getEntityId());
                MotionState.set(p, MotionState.ROLL, false);
                return;
            }
            float prog = r.tick / (float) Math.max(1, CubeConfig.rollDuration);
            double speed = CubeConfig.rollSpeed * (1.0D - 0.55D * prog);
            double rad = Math.toRadians(r.dirYaw);
            p.motionX = -Math.sin(rad) * speed;
            p.motionZ = Math.cos(rad) * speed;
            p.setSprinting(false);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayerSP p = mc.player;
        if (mc.world != rollWorld || p != rollPlayer) {
            ROLLS.clear();
            LEAN.clear();
            nextRollTime = 0;
            smoothStrafe = 0;
            stepLag = 0;
            rollWorld = mc.world;
            rollPlayer = p;
        }
        if (p == null || mc.world == null) {
            ROLLS.clear();
            LEAN.clear();
            stepLag = 0.0F;
            lastPlayer = null;
            while (KEY_ROLL.isPressed()) {
                // сбрасываем накопленные нажатия
            }
            return;
        }

        // продвигаем перекаты
        Iterator<Map.Entry<Integer, RollState>> it = ROLLS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, RollState> entry = it.next();
            RollState r = entry.getValue();
            Entity entity = mc.world.getEntityByID(entry.getKey());
            r.tick++;
            boolean active = entity != null && r.tick < CubeConfig.rollDuration && !MotionState.active(entity, MotionState.GLIDE);
            if (entity != null) MotionState.set(entity, MotionState.ROLL, active);
            if (!active) it.remove();
        }

        // клавиша переката
        boolean pressed = false;
        while (KEY_ROLL.isPressed()) {
            pressed = true;
        }
        if (pressed && mc.currentScreen == null) {
            tryRoll(p);
        }

        LEAN.keySet().removeIf(id -> mc.world.getEntityByID(id) == null);

        // детектор "шага" вверх по блоку для сглаживания камеры
        if (p != lastPlayer) {
            lastPlayer = p;
            lastY = p.posY;
            lastGround = p.onGround;
            stepLag = 0.0F;
        } else {
            double dy = p.posY - lastY;
            if (CubeConfig.smoothStepCamera && p.onGround && lastGround && !p.isRiding()
                    && dy > 0.02D && dy <= CubeConfig.stepHeight + 0.05D) {
                stepLag = Math.min(stepLag + (float) dy, 1.25F);
            }
            lastY = p.posY;
            lastGround = p.onGround;
        }
    }

    // ------------------------------------------------------------------ камера

    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup e) {
        EntityPlayerSP p = mc.player;
        Entity viewer = e.getEntity();
        if (p == null || viewer != p) {
            return;
        }

        long now = System.nanoTime();
        float dt = lastCamNanos == 0L ? 0.0F : Math.min(0.1F, (now - lastCamNanos) / 1.0e9F);
        lastCamNanos = now;
        if (MotionState.active(p, MotionState.GLIDE) || p.isElytraFlying() || mc.currentScreen != null) {
            stepLag = 0F;
            smoothStrafe = 0F;
            return;
        }
        float pt = mc.getRenderPartialTicks();
        boolean firstPerson = mc.gameSettings.thirdPersonView == 0;

        float roll = e.getRoll();
        float pitch = e.getPitch();

        if (firstPerson) {
            // лёгкий крен при беге боком
            if (CubeConfig.cameraTilt != 0.0F) {
                double yawRad = Math.toRadians(p.rotationYaw);
                double vx = p.posX - p.prevPosX;
                double vz = p.posZ - p.prevPosZ;
                float left = (float) (vx * Math.cos(yawRad) + vz * Math.sin(yawRad));
                smoothStrafe += (left - smoothStrafe) * (1.0F - (float) Math.exp(-dt * 10.0F));
                float tilt = smoothStrafe * CubeConfig.cameraTilt;
                tilt = Math.max(-5.0F, Math.min(5.0F, tilt));
                roll -= tilt;
            }
            // "кивок" камеры во время переката
            RollState r = ROLLS.get(p.getEntityId());
            if (r != null) {
                float prog = Math.min(1.0F, (r.tick + pt) / (float) Math.max(1, CubeConfig.rollDuration));
                pitch += 35.0F * (float) Math.sin(Math.PI * prog);
            }
            e.setRoll(roll);
            e.setPitch(pitch);
        }

        // Камера чуть позади реальной высоты после подъёма на блок и плавно догоняет.
        if (stepLag > 0.0F) {
            stepLag *= (float) Math.exp(-dt * CubeConfig.stepSmoothSpeed);
            if (stepLag < 0.002F) {
                stepLag = 0.0F;
            }
            // Сдвиг по мировой оси Y, выраженный в системе камеры (после поворотов roll/pitch).
            double cp = Math.cos(Math.toRadians(pitch));
            double sp = Math.sin(Math.toRadians(pitch));
            double cr = Math.cos(Math.toRadians(roll));
            double sr = Math.sin(Math.toRadians(roll));
            GlStateManager.translate(-stepLag * cp * sr, stepLag * cp * cr, stepLag * sp);
        }
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        if (!CubeConfig.stableFov) {
            return;
        }
        EntityPlayer p = e.getEntity();
        double walk = p.capabilities.getWalkSpeed();
        IAttributeInstance attr = p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (walk > 0.0D && attr != null) {
            double factor = (attr.getAttributeValue() / walk + 1.0D) / 2.0D;
            if (factor > 0.01D) {
                e.setNewfov(e.getNewfov() / (float) factor);
            }
        }
    }

    // ------------------------------------------------------------------ рендер модели игроков

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onRenderPre(RenderLivingEvent.Pre<EntityLivingBase> e) {
        if (e.isCanceled() || pushed) {
            return;
        }
        EntityLivingBase en = e.getEntity();
        if (!(en instanceof AbstractClientPlayer)) {
            return;
        }
        AbstractClientPlayer p = (AbstractClientPlayer) en;
        float pt = mc.getRenderPartialTicks();
        float x = (float) e.getX();
        float y = (float) e.getY();
        float z = (float) e.getZ();

        RollState roll = ROLLS.get(p.getEntityId());
        if (roll != null && !MotionState.active(p, MotionState.GLIDE) && mc.currentScreen == null) {
            // Кувырок вперёд вокруг центра тела, тело повёрнуто лицом по ходу переката.
            float prog = Math.max(0.0F, Math.min(1.0F, (roll.tick + pt) / (float) Math.max(1, CubeConfig.rollDuration)));

            sBody = p.renderYawOffset;
            sPBody = p.prevRenderYawOffset;
            sHead = p.rotationYawHead;
            sPHead = p.prevRotationYawHead;
            sPitch = p.rotationPitch;
            sPPitch = p.prevRotationPitch;
            restoreAngles = true;
            p.renderYawOffset = roll.dirYaw;
            p.prevRenderYawOffset = roll.dirYaw;
            p.rotationYawHead = roll.dirYaw;
            p.prevRotationYawHead = roll.dirYaw;
            p.rotationPitch = 0.0F;
            p.prevRotationPitch = 0.0F;

            double rad = Math.toRadians(roll.dirYaw);
            float cy = y + 0.9F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, cy, z);
            GlStateManager.rotate(360.0F * prog, (float) Math.cos(rad), 0.0F, (float) Math.sin(rad));
            GlStateManager.translate(-x, -cy, -z);
            pushed = true;
            return;
        }

        if (!CubeConfig.leanEnabled || !p.onGround || MotionState.active(p, MotionState.GLIDE) || p.isElytraFlying() || p.isPlayerSleeping() || p.isRiding() || mc.currentScreen != null) {
            return;
        }

        LeanState ls = LEAN.get(p.getEntityId());
        if (ls == null) {
            ls = new LeanState();
            LEAN.put(p.getEntityId(), ls);
        }
        long now = System.nanoTime();
        float dt = ls.last == 0L ? 0.05F : Math.min(0.1F, (now - ls.last) / 1.0e9F);
        ls.last = now;
        float k = 1.0F - (float) Math.exp(-dt * 14.0F);
        ls.vx += ((float) (p.posX - p.prevPosX) - ls.vx) * k;
        ls.vz += ((float) (p.posZ - p.prevPosZ) - ls.vz) * k;

        float speed = (float) Math.sqrt(ls.vx * ls.vx + ls.vz * ls.vz);
        if (speed < 0.02F) {
            return;
        }
        float angle = Math.min(CubeConfig.leanMax, speed * CubeConfig.leanPerSpeed);
        float dx = ls.vx / speed;
        float dz = ls.vz / speed;

        // Наклон вперёд по направлению движения, ось поворота = (dz, 0, -dx), пивот у ног.
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(angle, dz, 0.0F, -dx);
        GlStateManager.translate(-x, -y, -z);
        pushed = true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderPost(RenderLivingEvent.Post<EntityLivingBase> e) {
        if (!pushed) {
            return;
        }
        GlStateManager.popMatrix();
        pushed = false;
        if (restoreAngles) {
            EntityLivingBase p = e.getEntity();
            p.renderYawOffset = sBody;
            p.prevRenderYawOffset = sPBody;
            p.rotationYawHead = sHead;
            p.prevRotationYawHead = sPHead;
            p.rotationPitch = sPitch;
            p.prevRotationPitch = sPPitch;
            restoreAngles = false;
        }
    }
}

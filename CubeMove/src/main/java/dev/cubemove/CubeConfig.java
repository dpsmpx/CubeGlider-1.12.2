package dev.cubemove;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class CubeConfig {
    // движение
    public static float stepHeight = 1.0F;
    public static float speedBonus = 0.15F;
    public static float airControl = 0.035F;
    // перекат
    public static int rollDuration = 12;
    public static int rollCooldown = 24;
    public static float rollSpeed = 0.55F;
    public static float rollExhaustion = 0.15F;
    public static boolean rollIFrames = true;
    // визуал
    public static boolean smoothStepCamera = true;
    public static float stepSmoothSpeed = 8.0F;
    public static boolean leanEnabled = true;
    public static float leanPerSpeed = 55.0F;
    public static float leanMax = 16.0F;
    public static float cameraTilt = 14.0F;
    public static boolean stableFov = true;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();

        String m = "movement";
        stepHeight = c.getFloat("stepHeight", m, 1.0F, 0.6F, 2.0F,
                "Высота, на которую персонаж взбегает без прыжка (блоков). 1.0 = один блок.");
        speedBonus = c.getFloat("speedBonus", m, 0.15F, 0.0F, 1.0F,
                "Прибавка к скорости бега (0.15 = +15%).");
        airControl = c.getFloat("airControl", m, 0.035F, 0.02F, 0.1F,
                "Управляемость в воздухе (в ванили 0.02).");

        String r = "roll";
        rollDuration = c.getInt("durationTicks", r, 12, 4, 40, "Длительность переката в тиках (20 тиков = 1 с).");
        rollCooldown = c.getInt("cooldownTicks", r, 24, 4, 200, "Перезарядка переката в тиках (от начала переката).");
        rollSpeed = c.getFloat("startSpeed", r, 0.55F, 0.2F, 1.2F,
                "Начальная скорость переката (блоков/тик); к концу падает примерно вдвое.");
        rollExhaustion = c.getFloat("exhaustion", r, 0.15F, 0.0F, 4.0F, "Трата сытости на один перекат.");
        rollIFrames = c.getBoolean("invulnerable", r, true,
                "Неуязвимость к ударам мобов/игроков и снарядам во время переката (проверяется на сервере).");
        rollCooldown = Math.max(rollCooldown, rollDuration);

        String v = "visual";
        smoothStepCamera = c.getBoolean("smoothStepCamera", v, true, "Плавное движение камеры при подъёме на блок.");
        stepSmoothSpeed = c.getFloat("stepSmoothSpeed", v, 8.0F, 2.0F, 30.0F,
                "Скорость сглаживания камеры (больше = быстрее).");
        leanEnabled = c.getBoolean("leanEnabled", v, true, "Наклон тела вперёд при беге (виден в третьем лице и у других игроков).");
        leanPerSpeed = c.getFloat("leanPerSpeed", v, 55.0F, 0.0F, 200.0F, "Градусов наклона на 1 блок/тик скорости.");
        leanMax = c.getFloat("leanMax", v, 16.0F, 0.0F, 45.0F, "Максимальный наклон в градусах.");
        cameraTilt = c.getFloat("cameraTilt", v, 14.0F, -60.0F, 60.0F,
                "Крен камеры от первого лица при беге боком (градусов на 1 блок/тик). 0 = выкл, минус = в другую сторону.");
        stableFov = c.getBoolean("stableFov", v, true, "Не менять поле зрения от скорости бега.");

        if (c.hasChanged()) {
            c.save();
        }
    }
}

package com.skillful.client;

import com.skillful.ClientSkillData;
import com.skillful.PlayerSkills;
import com.skillful.Skill;
import com.skillful.SkillMath;
import com.skillful.SkillfulConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (KeyBindings.OPEN.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null && mc.currentScreen == null) {
                mc.displayGuiScreen(new GuiSkills());
            }
        }
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ClientSkillData.reset();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !SkillfulConfig.showHud) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.hideGUI || mc.gameSettings.showDebugInfo) {
            return;
        }
        FontRenderer font = mc.fontRenderer;
        PlayerSkills s = ClientSkillData.LOCAL;

        int x = 6;
        int y = 6;
        boolean maxLevel = s.level >= SkillfulConfig.maxCharacterLevel;
        float frac = maxLevel ? 1F : MathHelper.clamp((float) s.xp / SkillMath.charXpToNext(s.level), 0F, 1F);

        font.drawStringWithShadow(I18n.format("hud.skillful.level", String.valueOf(s.level)), x, y, 0xFFFFAA);
        int barX = x + 36;
        Gui.drawRect(barX - 1, y, barX + 71, y + 7, 0xFF000000);
        Gui.drawRect(barX, y + 1, barX + 70, y + 6, 0xFF3A3A3A);
        Gui.drawRect(barX, y + 1, barX + (int) (70 * frac), y + 6, 0xFF55AA55);
        y += 11;

        if (s.points > 0) {
            font.drawStringWithShadow(I18n.format("hud.skillful.points", String.valueOf(s.points),
                    KeyBindings.OPEN.getDisplayName()), x, y, 0xFFDD33);
            y += 10;
        }

        long now = System.currentTimeMillis();
        for (int i = 0; i < Skill.COUNT; i++) {
            if (now - ClientSkillData.gainTime[i] < 3000L && ClientSkillData.gainAmount[i] > 0) {
                font.drawStringWithShadow("+" + ClientSkillData.gainAmount[i] + " "
                        + I18n.format(Skill.byIndex(i).nameKey()), x, y, 0xCCCCCC);
                y += 10;
            }
        }
    }
}

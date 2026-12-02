package com.skillful.client;

import com.skillful.ClientSkillData;
import com.skillful.PlayerSkills;
import com.skillful.Skill;
import com.skillful.SkillMath;
import com.skillful.SkillfulConfig;
import com.skillful.network.MessageInvest;
import com.skillful.network.NetworkHandler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Skills window: character level, skill levels and "+" buttons to spend skill points. */
@SideOnly(Side.CLIENT)
public class GuiSkills extends GuiScreen {
    private static final int PANEL_W = 320;
    private static final int ROW_H = 22;
    private static final int ROWS_TOP = 54;

    private final Skill[] skills = Skill.values();
    private final GuiButton[] plus = new GuiButton[Skill.COUNT];
    private int left;
    private int top;
    private int panelH;

    @Override
    public void initGui() {
        panelH = ROWS_TOP + skills.length * ROW_H + 8;
        left = (width - PANEL_W) / 2;
        top = (height - panelH) / 2;
        buttonList.clear();
        for (int i = 0; i < skills.length; i++) {
            plus[i] = new GuiButton(i, left + PANEL_W - 28, top + ROWS_TOP + i * ROW_H + 1, 20, 20, "+");
            buttonList.add(plus[i]);
        }
        updateButtons();
    }

    private void updateButtons() {
        PlayerSkills s = ClientSkillData.LOCAL;
        for (int i = 0; i < skills.length; i++) {
            plus[i].enabled = s.points > 0 && !s.isSkillMaxed(i);
        }
    }

    @Override
    public void updateScreen() {
        updateButtons();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.enabled && button.id >= 0 && button.id < skills.length) {
            NetworkHandler.INSTANCE.sendToServer(new MessageInvest(button.id));
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == KeyBindings.OPEN.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void drawBar(int x, int y, int w, int h, float fraction, int color) {
        drawRect(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        drawRect(x, y, x + w, y + h, 0xFF3A3A3A);
        drawRect(x, y, x + (int) (w * MathHelper.clamp(fraction, 0F, 1F)), y + h, color);
    }

    private static String pct(double value) {
        return String.format(Locale.ROOT, "%.1f", value * 100.0D);
    }

    private static String effectLine(Skill skill, int eff) {
        switch (skill) {
            case MINING:
            case WOODCUTTING:
            case EXCAVATION:
                return I18n.format("effect.skillful.gather", pct(SkillMath.gatherSpeedBonus(eff)), pct(SkillMath.dropChance(eff)));
            case FARMING:
                return I18n.format("effect.skillful.farming", pct(SkillMath.dropChance(eff)));
            case MELEE:
                return I18n.format("effect.skillful.melee", pct(SkillMath.damageBonus(eff)));
            case ARCHERY:
                return I18n.format("effect.skillful.archery", pct(SkillMath.damageBonus(eff)));
            case TOUGHNESS:
                return I18n.format("effect.skillful.toughness", pct(SkillMath.damageReduction(eff)));
            case ATHLETICS:
                return I18n.format("effect.skillful.athletics", pct(SkillMath.athleticsSpeed(eff)),
                        String.format(Locale.ROOT, "%.1f", SkillMath.fallReduction(eff)));
            default:
                return "";
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        PlayerSkills s = ClientSkillData.LOCAL;

        drawRect(left - 2, top - 2, left + PANEL_W + 2, top + panelH + 2, 0xFF000000);
        drawRect(left, top, left + PANEL_W, top + panelH, 0xF0222233);
        drawCenteredString(fontRenderer, I18n.format("gui.skillful.title"), left + PANEL_W / 2, top + 6, 0xFFFFFF);

        // Character level and XP.
        boolean maxLevel = s.level >= SkillfulConfig.maxCharacterLevel;
        int need = SkillMath.charXpToNext(s.level);
        drawString(fontRenderer, I18n.format("gui.skillful.level", String.valueOf(s.level)), left + 10, top + 20, 0xFFFFAA);
        drawBar(left + 90, top + 21, PANEL_W - 110, 7, maxLevel ? 1F : (float) s.xp / need, 0xFF55AA55);
        String xpText = maxLevel ? I18n.format("gui.skillful.max") : s.xp + " / " + need;
        drawCenteredString(fontRenderer, xpText, left + 90 + (PANEL_W - 110) / 2, top + 30, 0xBBBBBB);
        drawString(fontRenderer, I18n.format("gui.skillful.points", String.valueOf(s.points)), left + 10, top + 40,
                s.points > 0 ? 0xFFDD33 : 0x999999);

        // Skill rows.
        List<String> tooltip = null;
        for (int i = 0; i < skills.length; i++) {
            Skill skill = skills[i];
            int y = top + ROWS_TOP + i * ROW_H;
            int eff = s.effective(i);
            boolean maxed = s.isSkillMaxed(i);

            drawRect(left + 6, y, left + PANEL_W - 6, y + ROW_H - 2, 0x40FFFFFF);
            drawString(fontRenderer, I18n.format(skill.nameKey()), left + 12, y + 7, 0xFFFFFF);
            String lv = I18n.format("gui.skillful.skill_level", String.valueOf(eff))
                    + (s.invested[i] > 0 ? " (+" + s.invested[i] + ")" : "");
            drawString(fontRenderer, lv, left + 140, y + 7, 0xDDDDDD);
            int needSkill = SkillMath.skillXpToNext(s.skillLevel[i]);
            drawBar(left + 205, y + 9, 70, 4, maxed ? 1F : (float) s.skillXp[i] / needSkill, 0xFF5588DD);

            if (mouseX >= left + 6 && mouseX < left + PANEL_W - 34 && mouseY >= y && mouseY < y + ROW_H - 2) {
                tooltip = new ArrayList<String>();
                tooltip.add(I18n.format(skill.nameKey()));
                tooltip.add(effectLine(skill, eff));
                tooltip.add(maxed ? I18n.format("gui.skillful.max") : "XP: " + s.skillXp[i] + " / " + needSkill);
                tooltip.add(I18n.format("gui.skillful.breakdown", String.valueOf(s.skillLevel[i]), String.valueOf(s.invested[i])));
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
        if (tooltip != null) {
            drawHoveringText(tooltip, mouseX, mouseY);
        }
    }
}

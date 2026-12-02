package com.cwchar.client;

import java.io.IOException;
import java.util.Random;
import java.util.UUID;
import com.cwchar.CharacterData;
import com.cwchar.Network;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import org.lwjgl.input.Keyboard;

public class GuiCharacterCreation extends GuiScreen {
    private static final String[] LABELS = {"Класс", "Пол", "Прическа", "Цвет волос", "Цвет кожи", "Лицо"};
    private final UUID id;
    private final CharacterData draft;
    private final CharacterData original;
    private final boolean hadCreated;
    private boolean confirmed;
    private int rowHeight() { return Math.min(24, Math.max(15, (height - 58) / 6)); }
    private int top() { return Math.max(20, (height - (6 * rowHeight() + 42)) / 2); }
    private int left() { return width / 2 - 80; }

    public GuiCharacterCreation() {
        id = net.minecraft.client.Minecraft.getMinecraft().player.getUniqueID();
        CharacterData cur = ClientData.get(id);
        original = cur == null ? null : cur.copy();
        hadCreated = original != null && original.created;
        draft = cur == null ? new CharacterData() : cur.copy();
        draft.created = true;
        ClientData.put(id, draft); // live preview
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int bx = left(), y0 = top();
        for (int i = 0; i < LABELS.length; i++) {
            buttonList.add(new GuiButton(i * 2, bx, y0 + i * rowHeight(), 20, rowHeight() - 2, "<"));
            buttonList.add(new GuiButton(i * 2 + 1, bx + 120, y0 + i * rowHeight(), 20, rowHeight() - 2, ">"));
        }
        buttonList.add(new GuiButton(101, bx - 10, y0 + 6 * rowHeight() + 16, 80, 20, "Случайно"));
        buttonList.add(new GuiButton(100, bx + 75, y0 + 6 * rowHeight() + 16, 80, 20, "Создать"));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 100) {
            confirmed = true;
            draft.created = true;
            Network.CHANNEL.sendToServer(new Network.PacketCreate(draft.copy()));
            mc.displayGuiScreen(null);
        } else if (b.id == 101) {
            Random r = new Random();
            draft.cls = r.nextInt(CharacterData.CLASSES.length);
            draft.gender = r.nextInt(2);
            draft.hair = r.nextInt(CharacterData.HAIR_STYLES);
            draft.hairColor = r.nextInt(CharacterData.HAIR_COLORS.length);
            draft.skin = r.nextInt(CharacterData.SKIN_TONES.length);
            draft.face = r.nextInt(CharacterData.FACES);
        } else if (b.id < 12) {
            int dir = b.id % 2 == 0 ? -1 : 1;
            switch (b.id / 2) {
                case 0: draft.cls += dir; break;
                case 1: draft.gender += dir; break;
                case 2: draft.hair += dir; break;
                case 3: draft.hairColor += dir; break;
                case 4: draft.skin += dir; break;
                default: draft.face += dir; break;
            }
            draft.clamp();
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE && !hadCreated) return; // first creation is mandatory
        super.keyTyped(c, key);
    }

    @Override
    public void onGuiClosed() {
        if (!confirmed) {
            if (original != null) ClientData.put(id, original); else ClientData.remove(id);
        }
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Создание персонажа", width / 2, top() - 15, 0xFFFFFF);
        int bx = left(), y0 = top();
        for (int i = 0; i < LABELS.length; i++) {
            int y = y0 + i * rowHeight();
            fontRenderer.drawStringWithShadow(LABELS[i], bx - 85, y + 6, 0xCCCCCC);
            int cx = bx + 70;
            switch (i) {
                case 0: drawCenteredString(fontRenderer, CharacterData.CLASSES[draft.cls], cx, y + 6, 0xFFFFFF); break;
                case 1: drawCenteredString(fontRenderer, CharacterData.GENDERS[draft.gender], cx, y + 6, 0xFFFFFF); break;
                case 2: drawCenteredString(fontRenderer, "Стиль " + (draft.hair + 1), cx, y + 6, 0xFFFFFF); break;
                case 3: drawRect(bx + 30, y + 3, bx + 110, y + 17, 0xFF000000 | CharacterData.HAIR_COLORS[draft.hairColor]); break;
                case 4: drawRect(bx + 30, y + 3, bx + 110, y + 17, 0xFF000000 | CharacterData.SKIN_TONES[draft.skin]); break;
                default: drawCenteredString(fontRenderer, "Тип " + (draft.face + 1), cx, y + 6, 0xFFFFFF); break;
            }
        }
        drawCenteredString(fontRenderer, CharacterData.CLASS_INFO[draft.cls], width / 2 - 10, y0 + 6 * rowHeight() + 2, 0xFFD060);
        super.drawScreen(mx, my, pt);
        int px = width / 2 + 120, py = height / 2 + 60;
        GuiInventory.drawEntityOnScreen(px, py, Math.min(55, Math.max(25, height / 5)), px - mx, py - 100 - my, mc.player);
    }
}

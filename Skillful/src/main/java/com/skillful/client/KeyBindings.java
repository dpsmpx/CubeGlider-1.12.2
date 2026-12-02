package com.skillful.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class KeyBindings {
    public static final KeyBinding OPEN = new KeyBinding("key.skillful.open", Keyboard.KEY_K, "key.categories.skillful");
}

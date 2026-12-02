package com.cwchar;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CharacterData {
    public static final String[] CLASSES = {"Воин", "Лучник", "Маг", "Разбойник"};
    public static final String[] CLASS_INFO = {
        "+3 сердца, железный меч и щит",
        "+10% к скорости, лук и стрелы",
        "Огненный посох",
        "Быстрые атаки, меч и жемчуг эндера"};
    public static final String[] GENDERS = {"Мужской", "Женский"};
    public static final int HAIR_STYLES = 5;
    public static final int FACES = 4;
    public static final int[] HAIR_COLORS = {0x2B1B0E, 0x5A3825, 0x8B5A2B, 0xC9A227, 0xE8D9A0,
        0xB22222, 0xD2D2D2, 0x1E1E1E, 0x2E5EAA, 0x8E44AD};
    public static final int[] SKIN_TONES = {0xFFDFC4, 0xF0C8A0, 0xE0AC69, 0xC68642,
        0x8D5524, 0x5C3A21, 0x9CCC65, 0x90A4AE};
    public static final int[] OUTFIT_COLORS = {0xA83232, 0x3E7D3E, 0x3B4FA8, 0x4A4A55};

    public boolean created;
    public int cls, gender, hair, hairColor, skin, face;

    public void clamp() {
        cls = Math.floorMod(cls, CLASSES.length);
        gender = Math.floorMod(gender, GENDERS.length);
        hair = Math.floorMod(hair, HAIR_STYLES);
        hairColor = Math.floorMod(hairColor, HAIR_COLORS.length);
        skin = Math.floorMod(skin, SKIN_TONES.length);
        face = Math.floorMod(face, FACES);
    }

    public CharacterData copy() {
        CharacterData d = new CharacterData();
        d.created = created; d.cls = cls; d.gender = gender; d.hair = hair;
        d.hairColor = hairColor; d.skin = skin; d.face = face;
        return d;
    }

    public NBTTagCompound writeNBT() {
        NBTTagCompound t = new NBTTagCompound();
        t.setBoolean("created", created);
        t.setByte("cls", (byte) cls); t.setByte("gender", (byte) gender);
        t.setByte("hair", (byte) hair); t.setByte("hairColor", (byte) hairColor);
        t.setByte("skin", (byte) skin); t.setByte("face", (byte) face);
        return t;
    }

    public static CharacterData readNBT(NBTTagCompound t) {
        CharacterData d = new CharacterData();
        d.created = t.getBoolean("created");
        d.cls = t.getByte("cls"); d.gender = t.getByte("gender");
        d.hair = t.getByte("hair"); d.hairColor = t.getByte("hairColor");
        d.skin = t.getByte("skin"); d.face = t.getByte("face");
        d.clamp();
        return d;
    }

    public void toBytes(ByteBuf b) {
        b.writeBoolean(created);
        b.writeByte(cls); b.writeByte(gender); b.writeByte(hair);
        b.writeByte(hairColor); b.writeByte(skin); b.writeByte(face);
    }

    public static CharacterData fromBytes(ByteBuf b) {
        CharacterData d = new CharacterData();
        d.created = b.readBoolean();
        d.cls = b.readByte(); d.gender = b.readByte(); d.hair = b.readByte();
        d.hairColor = b.readByte(); d.skin = b.readByte(); d.face = b.readByte();
        d.clamp();
        return d;
    }
}

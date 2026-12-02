package com.skillful;

import javax.annotation.Nullable;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

public class SkillsCapability {
    @CapabilityInject(PlayerSkills.class)
    public static Capability<PlayerSkills> SKILLS = null;

    public static void register() {
        CapabilityManager.INSTANCE.register(PlayerSkills.class, new Storage(), PlayerSkills::new);
    }

    public static class Storage implements Capability.IStorage<PlayerSkills> {
        @Nullable
        @Override
        public NBTBase writeNBT(Capability<PlayerSkills> capability, PlayerSkills instance, EnumFacing side) {
            return instance.writeNBT();
        }

        @Override
        public void readNBT(Capability<PlayerSkills> capability, PlayerSkills instance, EnumFacing side, NBTBase nbt) {
            if (nbt instanceof NBTTagCompound) {
                instance.readNBT((NBTTagCompound) nbt);
            }
        }
    }

    public static class Provider implements ICapabilitySerializable<NBTTagCompound> {
        private final PlayerSkills instance = new PlayerSkills();

        @Override
        public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
            return capability == SKILLS;
        }

        @Nullable
        @Override
        public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
            return capability == SKILLS ? SKILLS.<T>cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() {
            return instance.writeNBT();
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.readNBT(nbt);
        }
    }
}

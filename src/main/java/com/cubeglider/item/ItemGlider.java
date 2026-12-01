package com.cubeglider.item;

import com.cubeglider.CubeGlider;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemGlider extends Item {
    public ItemGlider() {
        setRegistryName(CubeGlider.MODID, "glider");
        setUnlocalizedName(CubeGlider.MODID + ".glider");
        setCreativeTab(CreativeTabs.TRANSPORTATION);
        setMaxStackSize(1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("tooltip.cubeglider.glider.1"));
        tooltip.add(I18n.format("tooltip.cubeglider.glider.2"));
    }
}

package com.cubeglider.client;

import com.cubeglider.CubeGlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws the glider on every player whose glider is open (or opening / closing). */
@SideOnly(Side.CLIENT)
public class LayerGlider implements LayerRenderer<EntityPlayer> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(CubeGlider.MODID, "textures/entity/glider.png");

    private final ModelGlider model = new ModelGlider();

    @Override
    public void doRenderLayer(EntityPlayer player, float limbSwing, float limbSwingAmount, float partialTicks,
                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        float open = ClientGliderState.getOpen(player, partialTicks);
        if (open <= 0.01F) {
            return;
        }
        float eased = open * open * (3.0F - 2.0F * open);

        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
        GlStateManager.pushMatrix();
        // Unfolds from the shoulders.
        GlStateManager.scale(eased, eased, eased);
        model.renderAll(scale);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

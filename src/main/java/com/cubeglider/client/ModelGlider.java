package com.cubeglider.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * A simple hang glider. Coordinates are in the player-model space:
 * origin = top of the shoulders, +y = down, front = -z, 1 unit = 1/16 block.
 * The glider hangs above the head and the player is held by two shoulder straps.
 */
@SideOnly(Side.CLIENT)
public class ModelGlider extends ModelBase {
    private final ModelRenderer wingLeft;
    private final ModelRenderer wingRight;
    private final ModelRenderer spar;
    private final ModelRenderer strutLeft;
    private final ModelRenderer strutRight;
    private final ModelRenderer strapLeft;
    private final ModelRenderer strapRight;

    public ModelGlider() {
        textureWidth = 128;
        textureHeight = 128;

        // Wings: slightly bent down at the tips, like a paraglider canopy.
        wingLeft = new ModelRenderer(this, 0, 0);
        wingLeft.addBox(0F, -0.5F, -14F, 22, 1, 28);
        wingLeft.setRotationPoint(0F, -26F, 0F);
        wingLeft.rotateAngleZ = 0.18F;

        wingRight = new ModelRenderer(this, 0, 30);
        wingRight.addBox(-22F, -0.5F, -14F, 22, 1, 28);
        wingRight.setRotationPoint(0F, -26F, 0F);
        wingRight.rotateAngleZ = -0.18F;

        // Cross bar above the head.
        spar = new ModelRenderer(this, 0, 60);
        spar.addBox(-9F, -14F, -1.5F, 18, 2, 3);
        spar.setRotationPoint(0F, 0F, 0F);

        // Struts from the cross bar up to the wings.
        strutLeft = new ModelRenderer(this, 50, 60);
        strutLeft.addBox(8F, -25F, -1F, 1, 12, 2);
        strutLeft.setRotationPoint(0F, 0F, 0F);

        strutRight = new ModelRenderer(this, 58, 60);
        strutRight.addBox(-9F, -25F, -1F, 1, 12, 2);
        strutRight.setRotationPoint(0F, 0F, 0F);

        // Straps from the cross bar down to the shoulders.
        strapLeft = new ModelRenderer(this, 66, 60);
        strapLeft.addBox(4F, -12F, -0.5F, 1, 12, 1);
        strapLeft.setRotationPoint(0F, 0F, 0F);

        strapRight = new ModelRenderer(this, 72, 60);
        strapRight.addBox(-5F, -12F, -0.5F, 1, 12, 1);
        strapRight.setRotationPoint(0F, 0F, 0F);
    }

    public void renderAll(float scale) {
        wingLeft.render(scale);
        wingRight.render(scale);
        spar.render(scale);
        strutLeft.render(scale);
        strutRight.render(scale);
        strapLeft.render(scale);
        strapRight.render(scale);
    }
}

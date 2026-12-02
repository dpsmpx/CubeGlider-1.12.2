package com.cwchar.client;

import java.util.ArrayList;
import java.util.List;
import com.cwchar.CharacterData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

/**
 * Draws a flat-colored "Cube World" style character (skin, outfit, face, hair)
 * over the vanilla player model. Parts hidden by armor are skipped.
 */
public class LayerCharacter implements LayerRenderer<AbstractClientPlayer> {
    private static final int WHITE = 0xFFFFFF, DARK = 0x222222, LIPS = 0xB04040;
    private static ResourceLocation whiteTex;

    private static class Part {
        final ModelRenderer r; final int color; // color -1 = hair color
        Part(ModelRenderer r, int color) { this.r = r; this.color = color; }
    }

    private final RenderPlayer renderer;
    private final ModelBase base = new ModelBase() {};
    private final List<List<Part>> hair = new ArrayList<>();
    private final List<List<Part>> face = new ArrayList<>();
    private final List<Part> femaleExtra = new ArrayList<>();

    public LayerCharacter(RenderPlayer renderer) {
        this.renderer = renderer;
        buildHair();
        buildFaces();
        femaleExtra.add(p(-1f, -2f, -4.3f, 2, 1, 1, LIPS));
    }

    private Part p(float x, float y, float z, int w, int h, int d, int color) {
        ModelRenderer r = new ModelRenderer(base, 0, 0);
        r.addBox(x, y, z, w, h, d);
        r.setRotationPoint(0, 0, 0);
        return new Part(r, color);
    }

    private List<Part> shortHair() {
        List<Part> l = new ArrayList<>();
        l.add(p(-4.5f, -8.5f, -4.5f, 9, 2, 9, -1));
        l.add(p(-4.5f, -8.5f, 2.5f, 9, 8, 2, -1));
        l.add(p(-4.5f, -6.5f, -2.5f, 1, 4, 5, -1));
        l.add(p(3.5f, -6.5f, -2.5f, 1, 4, 5, -1));
        return l;
    }

    private void buildHair() {
        hair.add(new ArrayList<>());                       // 0 bald
        hair.add(shortHair());                             // 1 short
        List<Part> longH = shortHair();                    // 2 long
        longH.add(p(-4.5f, -0.5f, 2.5f, 9, 7, 2, -1));
        longH.add(p(-4.5f, -2.5f, -2.5f, 1, 3, 5, -1));
        longH.add(p(3.5f, -2.5f, -2.5f, 1, 3, 5, -1));
        hair.add(longH);
        List<Part> mohawk = new ArrayList<>();             // 3 mohawk
        mohawk.add(p(-1f, -10f, -4.5f, 2, 2, 9, -1));
        mohawk.add(p(-1f, -8.5f, 2.5f, 2, 6, 2, -1));
        hair.add(mohawk);
        List<Part> pony = shortHair();                     // 4 ponytail
        pony.add(p(-1.5f, -7f, 4.5f, 3, 3, 3, -1));
        pony.add(p(-1f, -4f, 5f, 2, 6, 2, -1));
        hair.add(pony);
    }

    private void buildFaces() {
        List<Part> f0 = new ArrayList<>();                 // plain
        f0.add(p(-2.5f, -4f, -4.3f, 1, 2, 1, DARK));
        f0.add(p(1.5f, -4f, -4.3f, 1, 2, 1, DARK));
        face.add(f0);
        List<Part> f1 = new ArrayList<>();                 // big eyes
        f1.add(p(-3.5f, -4.5f, -4.3f, 2, 2, 1, WHITE));
        f1.add(p(1.5f, -4.5f, -4.3f, 2, 2, 1, WHITE));
        f1.add(p(-2.5f, -4f, -4.4f, 1, 1, 1, DARK));
        f1.add(p(1.5f, -4f, -4.4f, 1, 1, 1, DARK));
        face.add(f1);
        List<Part> f2 = new ArrayList<>();                 // smile
        f2.add(p(-2.5f, -4f, -4.3f, 1, 1, 1, DARK));
        f2.add(p(1.5f, -4f, -4.3f, 1, 1, 1, DARK));
        f2.add(p(-2.5f, -2.5f, -4.3f, 1, 1, 1, LIPS));
        f2.add(p(-1.5f, -2f, -4.3f, 3, 1, 1, LIPS));
        f2.add(p(1.5f, -2.5f, -4.3f, 1, 1, 1, LIPS));
        face.add(f2);
        List<Part> f3 = new ArrayList<>();                 // stern
        f3.add(p(-3.5f, -4f, -4.3f, 2, 1, 1, DARK));
        f3.add(p(1.5f, -4f, -4.3f, 2, 1, 1, DARK));
        f3.add(p(-3.5f, -5.5f, -4.4f, 2, 1, 1, -1));
        f3.add(p(1.5f, -5.5f, -4.4f, 2, 1, 1, -1));
        f3.add(p(-1.5f, -1.5f, -4.3f, 3, 1, 1, 0x7A4A3A));
        face.add(f3);
    }

    private static ResourceLocation white() {
        if (whiteTex == null) {
            DynamicTexture t = new DynamicTexture(1, 1);
            t.getTextureData()[0] = 0xFFFFFFFF;
            t.updateDynamicTexture();
            whiteTex = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("cwchar_white", t);
        }
        return whiteTex;
    }

    private static void tint(int rgb, float mul) {
        GlStateManager.color(((rgb >> 16) & 255) / 255f * mul, ((rgb >> 8) & 255) / 255f * mul, (rgb & 255) / 255f * mul, 1f);
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer pl, float ls, float lsa, float pt, float age, float yaw, float pitch, float scale) {
        CharacterData d = ClientData.get(pl.getUniqueID());
        if (d == null || !d.created || pl.isInvisible()) return;
        ModelPlayer m = renderer.getMainModel();
        boolean helmet = !pl.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty();
        boolean chest = !pl.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty();
        boolean legs = !pl.getItemStackFromSlot(EntityEquipmentSlot.LEGS).isEmpty()
                || !pl.getItemStackFromSlot(EntityEquipmentSlot.FEET).isEmpty();

        int skin = CharacterData.SKIN_TONES[d.skin];
        int hairCol = CharacterData.HAIR_COLORS[d.hairColor];
        int outfit = CharacterData.OUTFIT_COLORS[d.cls];

        Minecraft.getMinecraft().getTextureManager().bindTexture(white());
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset(-2f, -2f);

        if (!helmet) {
            tint(skin, 1f);
            m.bipedHead.render(scale);
            List<Part> parts = new ArrayList<>(face.get(d.face));
            if (d.gender == 1) parts.addAll(femaleExtra);
            parts.addAll(hair.get(d.hair));
            for (Part part : parts) {
                ModelBase.copyModelAngles(m.bipedHead, part.r);
                tint(part.color == -1 ? hairCol : part.color, 1f);
                part.r.render(scale);
            }
        }
        if (!chest) {
            tint(outfit, 1f);
            m.bipedBody.render(scale);
            tint(skin, 1f);
            m.bipedRightArm.render(scale);
            m.bipedLeftArm.render(scale);
        }
        if (!legs) {
            tint(outfit, 0.6f);
            m.bipedRightLeg.render(scale);
            m.bipedLeftLeg.render(scale);
        }

        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.doPolygonOffset(0f, 0f);
        GlStateManager.disablePolygonOffset();
    }

    @Override
    public boolean shouldCombineTextures() { return false; }
}

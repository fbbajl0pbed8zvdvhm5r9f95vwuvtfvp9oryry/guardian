package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

@Environment(EnvType.CLIENT)
public class PandaRenderer extends MobRenderer<Panda, PandaModel<Panda>> {
    private static final Map<Panda.Gene, ResourceLocation> TEXTURES = Util.make(Maps.newEnumMap(Panda.Gene.class), enumMap -> {
        enumMap.put(Panda.Gene.NORMAL, new ResourceLocation("textures/entity/panda/panda.png"));
        enumMap.put(Panda.Gene.LAZY, new ResourceLocation("textures/entity/panda/lazy_panda.png"));
        enumMap.put(Panda.Gene.WORRIED, new ResourceLocation("textures/entity/panda/worried_panda.png"));
        enumMap.put(Panda.Gene.PLAYFUL, new ResourceLocation("textures/entity/panda/playful_panda.png"));
        enumMap.put(Panda.Gene.BROWN, new ResourceLocation("textures/entity/panda/brown_panda.png"));
        enumMap.put(Panda.Gene.WEAK, new ResourceLocation("textures/entity/panda/weak_panda.png"));
        enumMap.put(Panda.Gene.AGGRESSIVE, new ResourceLocation("textures/entity/panda/aggressive_panda.png"));
    });

    public PandaRenderer(EntityRendererProvider.Context context) {
        super(context, new PandaModel<>(context.bakeLayer(ModelLayers.PANDA)), 0.9F);
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet()));
        this.addLayer(new PandaHoldsItemLayer(this));
    }

    public ResourceLocation getTextureLocation(Panda panda) {
        return TEXTURES.getOrDefault(panda.getVariant(), TEXTURES.get(Panda.Gene.NORMAL));
    }

    protected void setupRotations(Panda panda, PoseStack poseStack, float f, float g, float h) {
        super.setupRotations(panda, poseStack, f, g, h);
        if (panda.rollCounter > 0) {
            int i = panda.rollCounter;
            int j = i + 1;
            float k = 7.0F;
            float l = panda.isBaby() ? 0.3F : 0.8F;
            if (i < 8) {
                float m = 90 * i / 7.0F;
                float n = 90 * j / 7.0F;
                float o = this.getAngle(m, n, j, h, 8.0F);
                poseStack.translate(0.0, (l + 0.2F) * (o / 90.0F), 0.0);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-o));
            } else if (i < 16) {
                float p = (i - 8.0F) / 7.0F;
                float q = 90.0F + 90.0F * p;
                float r = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float s = this.getAngle(q, r, j, h, 16.0F);
                poseStack.translate(0.0, l + 0.2F + (l - 0.2F) * (s - 90.0F) / 90.0F, 0.0);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-s));
            } else if (i < 24.0F) {
                float t = (i - 16.0F) / 7.0F;
                float u = 180.0F + 90.0F * t;
                float v = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float w = this.getAngle(u, v, j, h, 24.0F);
                poseStack.translate(0.0, l + l * (270.0F - w) / 90.0F, 0.0);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-w));
            } else if (i < 32) {
                float x = (i - 24.0F) / 7.0F;
                float y = 270.0F + 90.0F * x;
                float z = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float ab = this.getAngle(y, z, j, h, 32.0F);
                poseStack.translate(0.0, l * ((360.0F - ab) / 90.0F), 0.0);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-ab));
            }
        }

        float bb = panda.getSitAmount(h);
        if (bb > 0.0F) {
            poseStack.translate(0.0, 0.8F * bb, 0.0);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(Mth.lerp(bb, panda.getXRot(), panda.getXRot() + 90.0F)));
            poseStack.translate(0.0, -1.0F * bb, 0.0);
            if (panda.isScared()) {
                float cb = (float)(Math.cos(panda.tickCount * 1.25) * Math.PI * 0.05F);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(cb));
                if (panda.isBaby()) {
                    poseStack.translate(0.0, 0.8F, 0.55F);
                }
            }
        }

        float db = panda.getLieOnBackAmount(h);
        if (db > 0.0F) {
            float eb = panda.isBaby() ? 0.5F : 1.3F;
            poseStack.translate(0.0, eb * db, 0.0);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(Mth.lerp(db, panda.getXRot(), panda.getXRot() + 180.0F)));
        }
    }

    private float getAngle(float f, float g, int i, float h, float j) {
        return i < j ? Mth.lerp(h, f, g) : f;
    }
}


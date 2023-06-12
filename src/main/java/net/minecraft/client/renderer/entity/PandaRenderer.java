package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

@Environment(EnvType.CLIENT)
public class PandaRenderer extends MobRenderer<Panda, PandaModel<Panda>> {
    private static final Map<Panda.Gene, ResourceLocation> TEXTURES = Util.make(Maps.newEnumMap(Panda.Gene.class), map -> {
        map.put(Panda.Gene.NORMAL, new ResourceLocation("textures/entity/panda/panda.png"));
        map.put(Panda.Gene.LAZY, new ResourceLocation("textures/entity/panda/lazy_panda.png"));
        map.put(Panda.Gene.WORRIED, new ResourceLocation("textures/entity/panda/worried_panda.png"));
        map.put(Panda.Gene.PLAYFUL, new ResourceLocation("textures/entity/panda/playful_panda.png"));
        map.put(Panda.Gene.BROWN, new ResourceLocation("textures/entity/panda/brown_panda.png"));
        map.put(Panda.Gene.WEAK, new ResourceLocation("textures/entity/panda/weak_panda.png"));
        map.put(Panda.Gene.AGGRESSIVE, new ResourceLocation("textures/entity/panda/aggressive_panda.png"));
    });

    public PandaRenderer(EntityRendererProvider.Context context) {
        super(context, new PandaModel<>(context.bakeLayer(ModelLayers.PANDA)), 0.9F);
        this.addLayer(new PandaHoldsItemLayer(this, context.getItemInHandRenderer()));
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Panda entity) {
        return TEXTURES.getOrDefault(entity.getVariant(), TEXTURES.get(Panda.Gene.NORMAL));
    }

    protected void setupRotations(Panda entityLiving, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, poseStack, ageInTicks, rotationYaw, partialTicks);
        if (entityLiving.rollCounter > 0) {
            int i = entityLiving.rollCounter;
            int j = i + 1;
            float f = 7.0F;
            float g = entityLiving.isBaby() ? 0.3F : 0.8F;
            if (i < 8) {
                float h = 90 * i / 7.0F;
                float k = 90 * j / 7.0F;
                float l = this.getAngle(h, k, j, partialTicks, 8.0F);
                poseStack.translate(0.0F, (g + 0.2F) * (l / 90.0F), 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-l));
            } else if (i < 16) {
                float m = (i - 8.0F) / 7.0F;
                float n = 90.0F + 90.0F * m;
                float o = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float p = this.getAngle(n, o, j, partialTicks, 16.0F);
                poseStack.translate(0.0F, g + 0.2F + (g - 0.2F) * (p - 90.0F) / 90.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-p));
            } else if (i < 24.0F) {
                float q = (i - 16.0F) / 7.0F;
                float r = 180.0F + 90.0F * q;
                float s = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float t = this.getAngle(r, s, j, partialTicks, 24.0F);
                poseStack.translate(0.0F, g + g * (270.0F - t) / 90.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-t));
            } else if (i < 32) {
                float u = (i - 24.0F) / 7.0F;
                float v = 270.0F + 90.0F * u;
                float w = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float x = this.getAngle(v, w, j, partialTicks, 32.0F);
                poseStack.translate(0.0F, g * ((360.0F - x) / 90.0F), 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-x));
            }
        }

        float y = entityLiving.getSitAmount(partialTicks);
        if (y > 0.0F) {
            poseStack.translate(0.0F, 0.8F * y, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(y, entityLiving.getXRot(), entityLiving.getXRot() + 90.0F)));
            poseStack.translate(0.0F, -1.0F * y, 0.0F);
            if (entityLiving.isScared()) {
                float z = (float)(Math.cos(entityLiving.tickCount * 1.25) * Math.PI * 0.05F);
                poseStack.mulPose(Axis.YP.rotationDegrees(z));
                if (entityLiving.isBaby()) {
                    poseStack.translate(0.0F, 0.8F, 0.55F);
                }
            }
        }

        float ab = entityLiving.getLieOnBackAmount(partialTicks);
        if (ab > 0.0F) {
            float bb = entityLiving.isBaby() ? 0.5F : 1.3F;
            poseStack.translate(0.0F, bb * ab, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(ab, entityLiving.getXRot(), entityLiving.getXRot() + 180.0F)));
        }
    }

    private float getAngle(float currentAngle, float nextAngle, int nextRollCounter, float partialTick, float rollEndCount) {
        return nextRollCounter < rollEndCount ? Mth.lerp(partialTick, currentAngle, nextAngle) : currentAngle;
    }
}


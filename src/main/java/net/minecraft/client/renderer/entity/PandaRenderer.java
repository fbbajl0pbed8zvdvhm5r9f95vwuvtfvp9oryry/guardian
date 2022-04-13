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
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

@Environment(EnvType.CLIENT)
public class PandaRenderer extends MobRenderer<Panda, PandaModel<Panda>> {
    private static final Map<Panda.Gene, ResourceLocation> TEXTURES = (Map)Util.make(Maps.newEnumMap(Panda.Gene.class), (enumMap) -> {
        enumMap.put(Panda.Gene.NORMAL, new ResourceLocation("textures/entity/panda/panda.png"));
        enumMap.put(Panda.Gene.LAZY, new ResourceLocation("textures/entity/panda/lazy_panda.png"));
        enumMap.put(Panda.Gene.WORRIED, new ResourceLocation("textures/entity/panda/worried_panda.png"));
        enumMap.put(Panda.Gene.PLAYFUL, new ResourceLocation("textures/entity/panda/playful_panda.png"));
        enumMap.put(Panda.Gene.BROWN, new ResourceLocation("textures/entity/panda/brown_panda.png"));
        enumMap.put(Panda.Gene.WEAK, new ResourceLocation("textures/entity/panda/weak_panda.png"));
        enumMap.put(Panda.Gene.AGGRESSIVE, new ResourceLocation("textures/entity/panda/aggressive_panda.png"));
    });

    public PandaRenderer(EntityRendererProvider.Context context) {
        super(context, new PandaModel(context.bakeLayer(ModelLayers.PANDA)), 0.9F);
        this.addLayer(new PandaHoldsItemLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(Panda panda) {
        return (ResourceLocation)TEXTURES.getOrDefault(panda.getVariant(), (ResourceLocation)TEXTURES.get(Panda.Gene.NORMAL));
    }

    protected void setupRotations(Panda panda, PoseStack poseStack, float f, float g, float h) {
        super.setupRotations(panda, poseStack, f, g, h);
        float eb;
        if (panda.rollCounter > 0) {
            int i = panda.rollCounter;
            int j = i + 1;
            eb = 7.0F;
            float l = panda.isBaby() ? 0.3F : 0.8F;
            float ab;
            float x;
            float y;
            if (i < 8) {
                x = (float)(90 * i) / 7.0F;
                y = (float)(90 * j) / 7.0F;
                ab = this.getAngle(x, y, j, h, 8.0F);
                poseStack.translate(0.0, (double)((l + 0.2F) * (ab / 90.0F)), 0.0);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-ab));
            } else {
                float z;
                if (i < 16) {
                    x = ((float)i - 8.0F) / 7.0F;
                    y = 90.0F + 90.0F * x;
                    z = 90.0F + 90.0F * ((float)j - 8.0F) / 7.0F;
                    ab = this.getAngle(y, z, j, h, 16.0F);
                    poseStack.translate(0.0, (double)(l + 0.2F + (l - 0.2F) * (ab - 90.0F) / 90.0F), 0.0);
                    poseStack.mulPose(Vector3f.XP.rotationDegrees(-ab));
                } else if ((float)i < 24.0F) {
                    x = ((float)i - 16.0F) / 7.0F;
                    y = 180.0F + 90.0F * x;
                    z = 180.0F + 90.0F * ((float)j - 16.0F) / 7.0F;
                    ab = this.getAngle(y, z, j, h, 24.0F);
                    poseStack.translate(0.0, (double)(l + l * (270.0F - ab) / 90.0F), 0.0);
                    poseStack.mulPose(Vector3f.XP.rotationDegrees(-ab));
                } else if (i < 32) {
                    x = ((float)i - 24.0F) / 7.0F;
                    y = 270.0F + 90.0F * x;
                    z = 270.0F + 90.0F * ((float)j - 24.0F) / 7.0F;
                    ab = this.getAngle(y, z, j, h, 32.0F);
                    poseStack.translate(0.0, (double)(l * ((360.0F - ab) / 90.0F)), 0.0);
                    poseStack.mulPose(Vector3f.XP.rotationDegrees(-ab));
                }
            }
        }

        float bb = panda.getSitAmount(h);
        float db;
        if (bb > 0.0F) {
            poseStack.translate(0.0, (double)(0.8F * bb), 0.0);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(Mth.lerp(bb, panda.getXRot(), panda.getXRot() + 90.0F)));
            poseStack.translate(0.0, (double)(-1.0F * bb), 0.0);
            if (panda.isScared()) {
                db = (float)(Math.cos((double)panda.tickCount * 1.25) * Math.PI * 0.05000000074505806);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(db));
                if (panda.isBaby()) {
                    poseStack.translate(0.0, 0.800000011920929, 0.550000011920929);
                }
            }
        }

        db = panda.getLieOnBackAmount(h);
        if (db > 0.0F) {
            eb = panda.isBaby() ? 0.5F : 1.3F;
            poseStack.translate(0.0, (double)(eb * db), 0.0);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(Mth.lerp(db, panda.getXRot(), panda.getXRot() + 180.0F)));
        }

    }

    private float getAngle(float f, float g, int i, float h, float j) {
        return (float)i < j ? Mth.lerp(h, f, g) : f;
    }
}


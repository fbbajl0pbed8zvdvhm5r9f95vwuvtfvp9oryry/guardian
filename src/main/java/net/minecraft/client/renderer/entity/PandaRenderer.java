package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

@Environment(EnvType.CLIENT)
public class PandaRenderer extends AgeableMobRenderer<Panda, PandaRenderState, PandaModel> {
    private static final Map<Panda.Gene, ResourceLocation> TEXTURES = Maps.newEnumMap(
        Map.of(
            Panda.Gene.NORMAL,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/panda.png"),
            Panda.Gene.LAZY,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/lazy_panda.png"),
            Panda.Gene.WORRIED,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/worried_panda.png"),
            Panda.Gene.PLAYFUL,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/playful_panda.png"),
            Panda.Gene.BROWN,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/brown_panda.png"),
            Panda.Gene.WEAK,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/weak_panda.png"),
            Panda.Gene.AGGRESSIVE,
            ResourceLocation.withDefaultNamespace("textures/entity/panda/aggressive_panda.png")
        )
    );

    public PandaRenderer(EntityRendererProvider.Context context) {
        super(context, new PandaModel(context.bakeLayer(ModelLayers.PANDA)), new PandaModel(context.bakeLayer(ModelLayers.PANDA_BABY)), 0.9F);
        this.addLayer(new PandaHoldsItemLayer(this));
    }

    public ResourceLocation getTextureLocation(PandaRenderState pandaRenderState) {
        return TEXTURES.getOrDefault(pandaRenderState.variant, TEXTURES.get(Panda.Gene.NORMAL));
    }

    public PandaRenderState createRenderState() {
        return new PandaRenderState();
    }

    public void extractRenderState(Panda panda, PandaRenderState pandaRenderState, float f) {
        super.extractRenderState(panda, pandaRenderState, f);
        HoldingEntityRenderState.extractHoldingEntityRenderState(panda, pandaRenderState, this.itemModelResolver);
        pandaRenderState.variant = panda.getVariant();
        pandaRenderState.isUnhappy = panda.getUnhappyCounter() > 0;
        pandaRenderState.isSneezing = panda.isSneezing();
        pandaRenderState.sneezeTime = panda.getSneezeCounter();
        pandaRenderState.isEating = panda.isEating();
        pandaRenderState.isScared = panda.isScared();
        pandaRenderState.isSitting = panda.isSitting();
        pandaRenderState.sitAmount = panda.getSitAmount(f);
        pandaRenderState.lieOnBackAmount = panda.getLieOnBackAmount(f);
        pandaRenderState.rollAmount = panda.isBaby() ? 0.0F : panda.getRollAmount(f);
        pandaRenderState.rollTime = panda.rollCounter > 0 ? panda.rollCounter + f : 0.0F;
    }

    protected void setupRotations(PandaRenderState pandaRenderState, PoseStack poseStack, float f, float g) {
        super.setupRotations(pandaRenderState, poseStack, f, g);
        if (pandaRenderState.rollTime > 0.0F) {
            float h = Mth.frac(pandaRenderState.rollTime);
            int i = Mth.floor(pandaRenderState.rollTime);
            int j = i + 1;
            float k = 7.0F;
            float l = pandaRenderState.isBaby ? 0.3F : 0.8F;
            if (i < 8.0F) {
                float m = 90.0F * i / 7.0F;
                float n = 90.0F * j / 7.0F;
                float o = this.getAngle(m, n, j, h, 8.0F);
                poseStack.translate(0.0F, (l + 0.2F) * (o / 90.0F), 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-o));
            } else if (i < 16.0F) {
                float p = (i - 8.0F) / 7.0F;
                float q = 90.0F + 90.0F * p;
                float r = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float s = this.getAngle(q, r, j, h, 16.0F);
                poseStack.translate(0.0F, l + 0.2F + (l - 0.2F) * (s - 90.0F) / 90.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-s));
            } else if (i < 24.0F) {
                float t = (i - 16.0F) / 7.0F;
                float u = 180.0F + 90.0F * t;
                float v = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float w = this.getAngle(u, v, j, h, 24.0F);
                poseStack.translate(0.0F, l + l * (270.0F - w) / 90.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-w));
            } else if (i < 32) {
                float x = (i - 24.0F) / 7.0F;
                float y = 270.0F + 90.0F * x;
                float z = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float ab = this.getAngle(y, z, j, h, 32.0F);
                poseStack.translate(0.0F, l * ((360.0F - ab) / 90.0F), 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(-ab));
            }
        }

        float bb = pandaRenderState.sitAmount;
        if (bb > 0.0F) {
            poseStack.translate(0.0F, 0.8F * bb, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(bb, pandaRenderState.xRot, pandaRenderState.xRot + 90.0F)));
            poseStack.translate(0.0F, -1.0F * bb, 0.0F);
            if (pandaRenderState.isScared) {
                float cb = (float)(Math.cos(pandaRenderState.ageInTicks * 1.25F) * Math.PI * 0.05F);
                poseStack.mulPose(Axis.YP.rotationDegrees(cb));
                if (pandaRenderState.isBaby) {
                    poseStack.translate(0.0F, 0.8F, 0.55F);
                }
            }
        }

        float db = pandaRenderState.lieOnBackAmount;
        if (db > 0.0F) {
            float eb = pandaRenderState.isBaby ? 0.5F : 1.3F;
            poseStack.translate(0.0F, eb * db, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(db, pandaRenderState.xRot, pandaRenderState.xRot + 180.0F)));
        }
    }

    private float getAngle(float currentAngle, float nextAngle, int nextRollCounter, float partialTick, float rollEndCount) {
        return nextRollCounter < rollEndCount ? Mth.lerp(partialTick, currentAngle, nextAngle) : currentAngle;
    }
}


package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer<Guardian, GuardianRenderState, GuardianModel> {
    private static final ResourceLocation GUARDIAN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian.png");
    private static final ResourceLocation GUARDIAN_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_LOCATION);

    public GuardianRenderer(EntityRendererProvider.Context context) {
        this(context, 0.5F, ModelLayers.GUARDIAN);
    }

    protected GuardianRenderer(EntityRendererProvider.Context context, float shadowRadius, ModelLayerLocation layer) {
        super(context, new GuardianModel(context.bakeLayer(layer)), shadowRadius);
    }

    public boolean shouldRender(Guardian livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (super.shouldRender(livingEntity, camera, camX, camY, camZ)) {
            return true;
        }

        if (livingEntity.hasActiveAttackTarget()) {
            LivingEntity livingEntity2 = livingEntity.getActiveAttackTarget();
            if (livingEntity2 != null) {
                Vec3 vec3 = this.getPosition(livingEntity2, livingEntity2.getBbHeight() * 0.5, 1.0F);
                Vec3 vec32 = this.getPosition(livingEntity, livingEntity.getEyeHeight(), 1.0F);
                return camera.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z));
            }
        }

        return false;
    }

    private Vec3 getPosition(LivingEntity livingEntity, double yOffset, float partialTick) {
        double d = Mth.lerp(partialTick, livingEntity.xOld, livingEntity.getX());
        double e = Mth.lerp(partialTick, livingEntity.yOld, livingEntity.getY()) + yOffset;
        double f = Mth.lerp(partialTick, livingEntity.zOld, livingEntity.getZ());
        return new Vec3(d, e, f);
    }

    public void submit(GuardianRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        super.submit(renderState, poseStack, nodeCollector, cameraRenderState);
        Vec3 vec3 = renderState.attackTargetPosition;
        if (vec3 != null) {
            float f = renderState.attackTime * 0.5F % 1.0F;
            poseStack.pushPose();
            poseStack.translate(0.0F, renderState.eyeHeight, 0.0F);
            renderBeam(poseStack, nodeCollector, vec3.subtract(renderState.eyePosition), renderState.attackTime, renderState.attackScale, f);
            poseStack.popPose();
        }
    }

    private static void renderBeam(PoseStack poseStack, SubmitNodeCollector nodeCollector, Vec3 beamVector, float attackTime, float scale, float animationTime) {
        float f = (float)(beamVector.length() + 1.0);
        beamVector = beamVector.normalize();
        float g = (float)Math.acos(beamVector.y);
        float h = (float) (Math.PI / 2) - (float)Math.atan2(beamVector.z, beamVector.x);
        poseStack.mulPose(Axis.YP.rotationDegrees(h * (180.0F / (float)Math.PI)));
        poseStack.mulPose(Axis.XP.rotationDegrees(g * (180.0F / (float)Math.PI)));
        float i = attackTime * 0.05F * -1.5F;
        float j = scale * scale;
        int k = 64 + (int)(j * 191.0F);
        int l = 32 + (int)(j * 191.0F);
        int m = 128 - (int)(j * 64.0F);
        float n = 0.2F;
        float o = 0.282F;
        float p = Mth.cos(i + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
        float q = Mth.sin(i + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
        float r = Mth.cos(i + (float) (Math.PI / 4)) * 0.282F;
        float s = Mth.sin(i + (float) (Math.PI / 4)) * 0.282F;
        float t = Mth.cos(i + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
        float u = Mth.sin(i + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
        float v = Mth.cos(i + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
        float w = Mth.sin(i + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
        float x = Mth.cos(i + (float) Math.PI) * 0.2F;
        float y = Mth.sin(i + (float) Math.PI) * 0.2F;
        float z = Mth.cos(i + 0.0F) * 0.2F;
        float ab = Mth.sin(i + 0.0F) * 0.2F;
        float bb = Mth.cos(i + (float) (Math.PI / 2)) * 0.2F;
        float cb = Mth.sin(i + (float) (Math.PI / 2)) * 0.2F;
        float db = Mth.cos(i + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
        float eb = Mth.sin(i + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
        float fb = f;
        float gb = 0.0F;
        float hb = 0.4999F;
        float ib = -1.0F + animationTime;
        float jb = ib + f * 2.5F;
        nodeCollector.submitCustomGeometry(poseStack, BEAM_RENDER_TYPE, (pose, vertexConsumer) -> {
            vertex(vertexConsumer, pose, x, fb, y, k, l, m, 0.4999F, jb);
            vertex(vertexConsumer, pose, x, 0.0F, y, k, l, m, 0.4999F, ib);
            vertex(vertexConsumer, pose, z, 0.0F, ab, k, l, m, 0.0F, ib);
            vertex(vertexConsumer, pose, z, fb, ab, k, l, m, 0.0F, jb);
            vertex(vertexConsumer, pose, bb, fb, cb, k, l, m, 0.4999F, jb);
            vertex(vertexConsumer, pose, bb, 0.0F, cb, k, l, m, 0.4999F, ib);
            vertex(vertexConsumer, pose, db, 0.0F, eb, k, l, m, 0.0F, ib);
            vertex(vertexConsumer, pose, db, fb, eb, k, l, m, 0.0F, jb);
            float cbx = Mth.floor(attackTime) % 2 == 0 ? 0.5F : 0.0F;
            vertex(vertexConsumer, pose, p, fb, q, k, l, m, 0.5F, cbx + 0.5F);
            vertex(vertexConsumer, pose, r, fb, s, k, l, m, 1.0F, cbx + 0.5F);
            vertex(vertexConsumer, pose, v, fb, w, k, l, m, 1.0F, cbx);
            vertex(vertexConsumer, pose, t, fb, u, k, l, m, 0.5F, cbx);
        });
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, int red, int green, int blue, float u, float v) {
        consumer.addVertex(pose, x, y, z)
            .setColor(red, green, blue, 255)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public ResourceLocation getTextureLocation(GuardianRenderState renderState) {
        return GUARDIAN_LOCATION;
    }

    public GuardianRenderState createRenderState() {
        return new GuardianRenderState();
    }

    public void extractRenderState(Guardian entity, GuardianRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        reusedState.spikesAnimation = entity.getSpikesAnimation(partialTick);
        reusedState.tailAnimation = entity.getTailAnimation(partialTick);
        reusedState.eyePosition = entity.getEyePosition(partialTick);
        Entity entity2 = getEntityToLookAt(entity);
        if (entity2 != null) {
            reusedState.lookDirection = entity.getViewVector(partialTick);
            reusedState.lookAtPosition = entity2.getEyePosition(partialTick);
        } else {
            reusedState.lookDirection = null;
            reusedState.lookAtPosition = null;
        }

        LivingEntity livingEntity = entity.getActiveAttackTarget();
        if (livingEntity != null) {
            reusedState.attackScale = entity.getAttackAnimationScale(partialTick);
            reusedState.attackTime = entity.getClientSideAttackTime() + partialTick;
            reusedState.attackTargetPosition = this.getPosition(livingEntity, livingEntity.getBbHeight() * 0.5, partialTick);
        } else {
            reusedState.attackTargetPosition = null;
        }
    }

    @Nullable
    private static Entity getEntityToLookAt(Guardian guardian) {
        Entity entity = Minecraft.getInstance().getCameraEntity();
        return guardian.hasActiveAttackTarget() ? guardian.getActiveAttackTarget() : entity;
    }
}


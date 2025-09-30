package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.dragon.EnderDragonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends EntityRenderer<EnderDragon, EnderDragonRenderState> {
    public static final ResourceLocation CRYSTAL_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal_beam.png");
    private static final ResourceLocation DRAGON_EXPLODING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
    private static final ResourceLocation DRAGON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
    private static final ResourceLocation DRAGON_EYES_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(DRAGON_LOCATION);
    private static final RenderType DECAL = RenderType.entityDecal(DRAGON_LOCATION);
    private static final RenderType EYES = RenderType.eyes(DRAGON_EYES_LOCATION);
    private static final RenderType BEAM = RenderType.entitySmoothCutout(CRYSTAL_BEAM_LOCATION);
    private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0) / 2.0);
    private final EnderDragonModel model;

    public EnderDragonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.model = new EnderDragonModel(context.bakeLayer(ModelLayers.ENDER_DRAGON));
    }

    public void submit(EnderDragonRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        float f = renderState.getHistoricalPos(7).yRot();
        float g = (float)(renderState.getHistoricalPos(5).y() - renderState.getHistoricalPos(10).y());
        poseStack.mulPose(Axis.YP.rotationDegrees(-f));
        poseStack.mulPose(Axis.XP.rotationDegrees(g * 10.0F));
        poseStack.translate(0.0F, 0.0F, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        int i = OverlayTexture.pack(0.0F, renderState.hasRedOverlay);
        if (renderState.deathTime > 0.0F) {
            int j = ARGB.white(renderState.deathTime / 200.0F);
            nodeCollector.order(0)
                .submitModel(
                    this.model,
                    renderState,
                    poseStack,
                    RenderType.dragonExplosionAlpha(DRAGON_EXPLODING_LOCATION),
                    renderState.lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    j,
                    null,
                    renderState.outlineColor,
                    null
                );
            nodeCollector.order(1).submitModel(this.model, renderState, poseStack, DECAL, renderState.lightCoords, i, -1, null, renderState.outlineColor, null);
        } else {
            nodeCollector.order(0)
                .submitModel(this.model, renderState, poseStack, RENDER_TYPE, renderState.lightCoords, i, -1, null, renderState.outlineColor, null);
        }

        nodeCollector.submitModel(this.model, renderState, poseStack, EYES, renderState.lightCoords, OverlayTexture.NO_OVERLAY, renderState.outlineColor, null);
        if (renderState.deathTime > 0.0F) {
            float h = renderState.deathTime / 200.0F;
            poseStack.pushPose();
            poseStack.translate(0.0F, -1.0F, -2.0F);
            submitRays(poseStack, h, nodeCollector, RenderType.dragonRays());
            submitRays(poseStack, h, nodeCollector, RenderType.dragonRaysDepth());
            poseStack.popPose();
        }

        poseStack.popPose();
        if (renderState.beamOffset != null) {
            submitCrystalBeams(
                (float)renderState.beamOffset.x,
                (float)renderState.beamOffset.y,
                (float)renderState.beamOffset.z,
                renderState.ageInTicks,
                poseStack,
                nodeCollector,
                renderState.lightCoords
            );
        }

        super.submit(renderState, poseStack, nodeCollector, cameraRenderState);
    }

    private static void submitRays(PoseStack poseStack, float deathProgress, SubmitNodeCollector nodeCollector, RenderType renderType) {
        nodeCollector.submitCustomGeometry(
            poseStack,
            renderType,
            (pose, vertexConsumer) -> {
                float g = Math.min(deathProgress > 0.8F ? (deathProgress - 0.8F) / 0.2F : 0.0F, 1.0F);
                int i = ARGB.colorFromFloat(1.0F - g, 1.0F, 1.0F, 1.0F);
                int j = 16711935;
                RandomSource randomSource = RandomSource.create(432L);
                Vector3f vector3f = new Vector3f();
                Vector3f vector3f2 = new Vector3f();
                Vector3f vector3f3 = new Vector3f();
                Vector3f vector3f4 = new Vector3f();
                Quaternionf quaternionf = new Quaternionf();
                int k = Mth.floor((deathProgress + deathProgress * deathProgress) / 2.0F * 60.0F);

                for (int l = 0; l < k; l++) {
                    quaternionf.rotationXYZ(
                            randomSource.nextFloat() * (float) (Math.PI * 2),
                            randomSource.nextFloat() * (float) (Math.PI * 2),
                            randomSource.nextFloat() * (float) (Math.PI * 2)
                        )
                        .rotateXYZ(
                            randomSource.nextFloat() * (float) (Math.PI * 2),
                            randomSource.nextFloat() * (float) (Math.PI * 2),
                            randomSource.nextFloat() * (float) (Math.PI * 2) + deathProgress * (float) (Math.PI / 2)
                        );
                    pose.rotate(quaternionf);
                    float h = randomSource.nextFloat() * 20.0F + 5.0F + g * 10.0F;
                    float m = randomSource.nextFloat() * 2.0F + 1.0F + g * 2.0F;
                    vector3f2.set(-HALF_SQRT_3 * m, h, -0.5F * m);
                    vector3f3.set(HALF_SQRT_3 * m, h, -0.5F * m);
                    vector3f4.set(0.0F, h, m);
                    vertexConsumer.addVertex(pose, vector3f).setColor(i);
                    vertexConsumer.addVertex(pose, vector3f2).setColor(16711935);
                    vertexConsumer.addVertex(pose, vector3f3).setColor(16711935);
                    vertexConsumer.addVertex(pose, vector3f).setColor(i);
                    vertexConsumer.addVertex(pose, vector3f3).setColor(16711935);
                    vertexConsumer.addVertex(pose, vector3f4).setColor(16711935);
                    vertexConsumer.addVertex(pose, vector3f).setColor(i);
                    vertexConsumer.addVertex(pose, vector3f4).setColor(16711935);
                    vertexConsumer.addVertex(pose, vector3f2).setColor(16711935);
                }
            }
        );
    }

    public static void submitCrystalBeams(
        float offsetX, float offsetY, float offsetZ, float ageInTicks, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight
    ) {
        float f = Mth.sqrt(offsetX * offsetX + offsetZ * offsetZ);
        float g = Mth.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
        poseStack.pushPose();
        poseStack.translate(0.0F, 2.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotation((float)(-Math.atan2(offsetZ, offsetX)) - (float) (Math.PI / 2)));
        poseStack.mulPose(Axis.XP.rotation((float)(-Math.atan2(f, offsetY)) - (float) (Math.PI / 2)));
        float h = 0.0F - ageInTicks * 0.01F;
        float i = g / 32.0F - ageInTicks * 0.01F;
        nodeCollector.submitCustomGeometry(
            poseStack,
            BEAM,
            (pose, vertexConsumer) -> {
                int j = 8;
                float k = 0.0F;
                float l = 0.75F;
                float m = 0.0F;

                for (int n = 1; n <= 8; n++) {
                    float o = Mth.sin(n * (float) (Math.PI * 2) / 8.0F) * 0.75F;
                    float p = Mth.cos(n * (float) (Math.PI * 2) / 8.0F) * 0.75F;
                    float q = n / 8.0F;
                    vertexConsumer.addVertex(pose, k * 0.2F, l * 0.2F, 0.0F)
                        .setColor(-16777216)
                        .setUv(m, h)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, 0.0F, -1.0F, 0.0F);
                    vertexConsumer.addVertex(pose, k, l, g)
                        .setColor(-1)
                        .setUv(m, i)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, 0.0F, -1.0F, 0.0F);
                    vertexConsumer.addVertex(pose, o, p, g)
                        .setColor(-1)
                        .setUv(q, i)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, 0.0F, -1.0F, 0.0F);
                    vertexConsumer.addVertex(pose, o * 0.2F, p * 0.2F, 0.0F)
                        .setColor(-16777216)
                        .setUv(q, h)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, 0.0F, -1.0F, 0.0F);
                    k = o;
                    l = p;
                    m = q;
                }
            }
        );
        poseStack.popPose();
    }

    public EnderDragonRenderState createRenderState() {
        return new EnderDragonRenderState();
    }

    public void extractRenderState(EnderDragon entity, EnderDragonRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        reusedState.flapTime = Mth.lerp(partialTick, entity.oFlapTime, entity.flapTime);
        reusedState.deathTime = entity.dragonDeathTime > 0 ? entity.dragonDeathTime + partialTick : 0.0F;
        reusedState.hasRedOverlay = entity.hurtTime > 0;
        EndCrystal endCrystal = entity.nearestCrystal;
        if (endCrystal != null) {
            Vec3 vec3 = endCrystal.getPosition(partialTick).add(0.0, EndCrystalRenderer.getY(endCrystal.time + partialTick), 0.0);
            reusedState.beamOffset = vec3.subtract(entity.getPosition(partialTick));
        } else {
            reusedState.beamOffset = null;
        }

        DragonPhaseInstance dragonPhaseInstance = entity.getPhaseManager().getCurrentPhase();
        reusedState.isLandingOrTakingOff = dragonPhaseInstance == EnderDragonPhase.LANDING || dragonPhaseInstance == EnderDragonPhase.TAKEOFF;
        reusedState.isSitting = dragonPhaseInstance.isSitting();
        BlockPos blockPos = entity.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(entity.getFightOrigin()));
        reusedState.distanceToEgg = blockPos.distToCenterSqr(entity.position());
        reusedState.partialTicks = entity.isDeadOrDying() ? 0.0F : partialTick;
        reusedState.flightHistory.copyFrom(entity.flightHistory);
    }

    protected void extractAdditionalHitboxes(EnderDragon entity, Builder<HitboxRenderState> hitboxes, float partialTick) {
        super.extractAdditionalHitboxes(entity, hitboxes, partialTick);
        double d = -Mth.lerp(partialTick, entity.xOld, entity.getX());
        double e = -Mth.lerp(partialTick, entity.yOld, entity.getY());
        double f = -Mth.lerp(partialTick, entity.zOld, entity.getZ());

        for (EnderDragonPart enderDragonPart : entity.getSubEntities()) {
            AABB aABB = enderDragonPart.getBoundingBox();
            HitboxRenderState hitboxRenderState = new HitboxRenderState(
                aABB.minX - enderDragonPart.getX(),
                aABB.minY - enderDragonPart.getY(),
                aABB.minZ - enderDragonPart.getZ(),
                aABB.maxX - enderDragonPart.getX(),
                aABB.maxY - enderDragonPart.getY(),
                aABB.maxZ - enderDragonPart.getZ(),
                (float)(d + Mth.lerp(partialTick, enderDragonPart.xOld, enderDragonPart.getX())),
                (float)(e + Mth.lerp(partialTick, enderDragonPart.yOld, enderDragonPart.getY())),
                (float)(f + Mth.lerp(partialTick, enderDragonPart.zOld, enderDragonPart.getZ())),
                0.25F,
                1.0F,
                0.0F
            );
            hitboxes.add(hitboxRenderState);
        }
    }

    protected boolean affectedByCulling(EnderDragon display) {
        return false;
    }
}


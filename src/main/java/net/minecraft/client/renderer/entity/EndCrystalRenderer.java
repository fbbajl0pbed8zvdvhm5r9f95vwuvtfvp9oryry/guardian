package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

@Environment(EnvType.CLIENT)
public class EndCrystalRenderer extends EntityRenderer<EndCrystal> {
    private static final ResourceLocation END_CRYSTAL_LOCATION = new ResourceLocation("textures/entity/end_crystal/end_crystal.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(END_CRYSTAL_LOCATION);
    private static final float SIN_45 = (float)Math.sin(Math.PI / 4);
    private final ModelPart cube;
    private final ModelPart glass;
    private final ModelPart base;

    public EndCrystalRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowRadius = 0.5F;
        this.glass = new ModelPart(64, 32, 0, 0);
        this.glass.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.cube = new ModelPart(64, 32, 32, 0);
        this.cube.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.base = new ModelPart(64, 32, 0, 16);
        this.base.addBox(-6.0F, 0.0F, -6.0F, 12.0F, 4.0F, 12.0F);
    }

    public void render(EndCrystal entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        matrixStack.pushPose();
        float f = getY(entity, partialTicks);
        float g = (entity.time + partialTicks) * 3.0F;
        VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
        matrixStack.pushPose();
        matrixStack.scale(2.0F, 2.0F, 2.0F);
        matrixStack.translate(0.0, -0.5, 0.0);
        int i = OverlayTexture.NO_OVERLAY;
        if (entity.showsBottom()) {
            this.base.render(matrixStack, vertexConsumer, packedLight, i);
        }

        matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
        matrixStack.translate(0.0, 1.5F + f / 2.0F, 0.0);
        matrixStack.mulPose(new Quaternion(new Vector3f(SIN_45, 0.0F, SIN_45), 60.0F, true));
        this.glass.render(matrixStack, vertexConsumer, packedLight, i);
        float h = 0.875F;
        matrixStack.scale(0.875F, 0.875F, 0.875F);
        matrixStack.mulPose(new Quaternion(new Vector3f(SIN_45, 0.0F, SIN_45), 60.0F, true));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
        this.glass.render(matrixStack, vertexConsumer, packedLight, i);
        matrixStack.scale(0.875F, 0.875F, 0.875F);
        matrixStack.mulPose(new Quaternion(new Vector3f(SIN_45, 0.0F, SIN_45), 60.0F, true));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
        this.cube.render(matrixStack, vertexConsumer, packedLight, i);
        matrixStack.popPose();
        matrixStack.popPose();
        BlockPos blockPos = entity.getBeamTarget();
        if (blockPos != null) {
            float j = blockPos.getX() + 0.5F;
            float k = blockPos.getY() + 0.5F;
            float l = blockPos.getZ() + 0.5F;
            float m = (float)(j - entity.getX());
            float n = (float)(k - entity.getY());
            float o = (float)(l - entity.getZ());
            matrixStack.translate(m, n, o);
            EnderDragonRenderer.renderCrystalBeams(-m, -n + f, -o, partialTicks, entity.time, matrixStack, buffer, packedLight);
        }

        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
    }

    public static float getY(EndCrystal endCrystal, float f) {
        float g = endCrystal.time + f;
        float h = Mth.sin(g * 0.2F) / 2.0F + 0.5F;
        h = (h * h + h) * 0.4F;
        return h - 1.4F;
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(EndCrystal entity) {
        return END_CRYSTAL_LOCATION;
    }

    public boolean shouldRender(EndCrystal livingEntity, Frustum camera, double camX, double camY, double camZ) {
        return super.shouldRender(livingEntity, camera, camX, camY, camZ) || livingEntity.getBeamTarget() != null;
    }
}


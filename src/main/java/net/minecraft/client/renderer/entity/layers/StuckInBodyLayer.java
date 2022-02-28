package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public abstract class StuckInBodyLayer<T extends LivingEntity, M extends PlayerModel<T>> extends RenderLayer<T, M> {
    public StuckInBodyLayer(LivingEntityRenderer<T, M> renderer) {
        super(renderer);
    }

    protected abstract int numStuck(T entity);

    protected abstract void renderStuckItem(
        PoseStack poseStack, MultiBufferSource buffer, int packedLight, Entity entity, float f, float partialTick, float ageInTicks, float g
    );

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        T livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        int i = this.numStuck(livingEntity);
        Random random = new Random(livingEntity.getId());
        if (i > 0) {
            for (int j = 0; j < i; j++) {
                matrixStack.pushPose();
                ModelPart modelPart = this.getParentModel().getRandomModelPart(random);
                ModelPart.Cube cube = modelPart.getRandomCube(random);
                modelPart.translateAndRotate(matrixStack);
                float f = random.nextFloat();
                float g = random.nextFloat();
                float h = random.nextFloat();
                float k = Mth.lerp(f, cube.minX, cube.maxX) / 16.0F;
                float l = Mth.lerp(g, cube.minY, cube.maxY) / 16.0F;
                float m = Mth.lerp(h, cube.minZ, cube.maxZ) / 16.0F;
                matrixStack.translate(k, l, m);
                f = -1.0F * (f * 2.0F - 1.0F);
                g = -1.0F * (g * 2.0F - 1.0F);
                h = -1.0F * (h * 2.0F - 1.0F);
                this.renderStuckItem(matrixStack, buffer, packedLight, livingEntity, f, g, h, partialTicks);
                matrixStack.popPose();
            }
        }
    }
}


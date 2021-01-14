package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

@Environment(EnvType.CLIENT)
public class SpawnerRenderer extends BlockEntityRenderer<SpawnerBlockEntity> {
    public SpawnerRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(
        SpawnerBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.0, 0.5);
        BaseSpawner baseSpawner = blockEntity.getSpawner();
        Entity entity = baseSpawner.getOrCreateDisplayEntity();
        if (entity != null) {
            float f = 0.53125F;
            float g = Math.max(entity.getBbWidth(), entity.getBbHeight());
            if (g > 1.0) {
                f /= g;
            }

            matrixStack.translate(0.0, 0.4F, 0.0);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees((float)Mth.lerp(partialTicks, baseSpawner.getoSpin(), baseSpawner.getSpin()) * 10.0F));
            matrixStack.translate(0.0, -0.2F, 0.0);
            matrixStack.mulPose(Vector3f.XP.rotationDegrees(-30.0F));
            matrixStack.scale(f, f, f);
            Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0.0, 0.0, 0.0, 0.0F, partialTicks, matrixStack, buffer, combinedLight);
        }

        matrixStack.popPose();
    }
}


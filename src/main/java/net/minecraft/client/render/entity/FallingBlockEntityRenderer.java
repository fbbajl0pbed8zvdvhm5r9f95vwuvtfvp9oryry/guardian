package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.state.FallingBlockEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class FallingBlockEntityRenderer extends EntityRenderer<FallingBlockEntity, FallingBlockEntityRenderState> {
    public FallingBlockEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    public boolean shouldRender(FallingBlockEntity fallingBlockEntity, Frustum frustum, double d, double e, double f) {
        return !super.shouldRender(fallingBlockEntity, frustum, d, e, f)
            ? false
            : fallingBlockEntity.getBlockState() != fallingBlockEntity.getEntityWorld().getBlockState(fallingBlockEntity.getBlockPos());
    }

    public void render(FallingBlockEntityRenderState fallingBlockEntityRenderState, MatrixStack matrixStack, EntityRenderCommandQueue entityRenderCommandQueue) {
        BlockState blockState = fallingBlockEntityRenderState.field_62257.field_62247;
        if (blockState.getRenderType() == BlockRenderType.MODEL) {
            matrixStack.push();
            matrixStack.translate(-0.5, 0.0, -0.5);
            entityRenderCommandQueue.method_73485(matrixStack, fallingBlockEntityRenderState.field_62257);
            matrixStack.pop();
            super.render(fallingBlockEntityRenderState, matrixStack, entityRenderCommandQueue);
        }
    }

    public FallingBlockEntityRenderState createRenderState() {
        return new FallingBlockEntityRenderState();
    }

    public void updateRenderState(FallingBlockEntity fallingBlockEntity, FallingBlockEntityRenderState fallingBlockEntityRenderState, float f) {
        super.updateRenderState(fallingBlockEntity, fallingBlockEntityRenderState, f);
        BlockPos blockPos = BlockPos.ofFloored(fallingBlockEntity.getX(), fallingBlockEntity.getBoundingBox().maxY, fallingBlockEntity.getZ());
        fallingBlockEntityRenderState.field_62257.field_62245 = fallingBlockEntity.getFallingBlockPos();
        fallingBlockEntityRenderState.field_62257.field_62246 = blockPos;
        fallingBlockEntityRenderState.field_62257.field_62247 = fallingBlockEntity.getBlockState();
        fallingBlockEntityRenderState.field_62257.field_62248 = fallingBlockEntity.getEntityWorld().getBiome(blockPos);
        fallingBlockEntityRenderState.field_62257.field_62249 = fallingBlockEntity.getEntityWorld();
    }
}


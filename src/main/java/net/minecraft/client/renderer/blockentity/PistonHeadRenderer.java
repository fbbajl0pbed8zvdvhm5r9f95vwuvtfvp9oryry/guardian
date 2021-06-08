package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;

@Environment(EnvType.CLIENT)
public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public PistonHeadRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    public void render(
        PistonMovingBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        Level level = blockEntity.getLevel();
        if (level != null) {
            BlockPos blockPos = blockEntity.getBlockPos().relative(blockEntity.getMovementDirection().getOpposite());
            BlockState blockState = blockEntity.getMovedState();
            if (!blockState.isAir()) {
                ModelBlockRenderer.enableCaching();
                matrixStack.pushPose();
                matrixStack.translate(blockEntity.getXOff(partialTicks), blockEntity.getYOff(partialTicks), blockEntity.getZOff(partialTicks));
                if (blockState.is(Blocks.PISTON_HEAD) && blockEntity.getProgress(partialTicks) <= 4.0F) {
                    blockState = blockState.setValue(PistonHeadBlock.SHORT, blockEntity.getProgress(partialTicks) <= 0.5F);
                    this.renderBlock(blockPos, blockState, matrixStack, buffer, level, false, combinedOverlay);
                } else if (blockEntity.isSourcePiston() && !blockEntity.isExtending()) {
                    PistonType pistonType = blockState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                    BlockState blockState2 = Blocks.PISTON_HEAD
                        .defaultBlockState()
                        .setValue(PistonHeadBlock.TYPE, pistonType)
                        .setValue(PistonHeadBlock.FACING, blockState.getValue(PistonBaseBlock.FACING));
                    blockState2 = blockState2.setValue(PistonHeadBlock.SHORT, blockEntity.getProgress(partialTicks) >= 0.5F);
                    this.renderBlock(blockPos, blockState2, matrixStack, buffer, level, false, combinedOverlay);
                    BlockPos blockPos2 = blockPos.relative(blockEntity.getMovementDirection());
                    matrixStack.popPose();
                    matrixStack.pushPose();
                    blockState = blockState.setValue(PistonBaseBlock.EXTENDED, true);
                    this.renderBlock(blockPos2, blockState, matrixStack, buffer, level, true, combinedOverlay);
                } else {
                    this.renderBlock(blockPos, blockState, matrixStack, buffer, level, false, combinedOverlay);
                }

                matrixStack.popPose();
                ModelBlockRenderer.clearCache();
            }
        }
    }

    private void renderBlock(BlockPos blockPos, BlockState blockState, PoseStack poseStack, MultiBufferSource multiBufferSource, Level level, boolean bl, int i) {
        RenderType renderType = ItemBlockRenderTypes.getMovingBlockRenderType(blockState);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);
        this.blockRenderer
            .getModelRenderer()
            .tesselateBlock(
                level,
                this.blockRenderer.getBlockModel(blockState),
                blockState,
                blockPos,
                poseStack,
                vertexConsumer,
                bl,
                new Random(),
                blockState.getSeed(blockPos),
                i
            );
    }

    @Override
    public int getViewDistance() {
        return 68;
    }
}


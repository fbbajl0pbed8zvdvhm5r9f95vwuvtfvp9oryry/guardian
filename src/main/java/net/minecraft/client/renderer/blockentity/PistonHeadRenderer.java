package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity, PistonHeadRenderState> {
    public PistonHeadRenderState createRenderState() {
        return new PistonHeadRenderState();
    }

    public void extractRenderState(
        PistonMovingBlockEntity blockEntity,
        PistonHeadRenderState renderState,
        float partialTick,
        Vec3 cameraPosition,
        @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTick, cameraPosition, breakProgress);
        renderState.xOffset = blockEntity.getXOff(partialTick);
        renderState.yOffset = blockEntity.getYOff(partialTick);
        renderState.zOffset = blockEntity.getZOff(partialTick);
        renderState.block = null;
        renderState.base = null;
        BlockState blockState = blockEntity.getMovedState();
        Level level = blockEntity.getLevel();
        if (level != null && !blockState.isAir()) {
            BlockPos blockPos = blockEntity.getBlockPos().relative(blockEntity.getMovementDirection().getOpposite());
            Holder<Biome> holder = level.getBiome(blockPos);
            if (blockState.is(Blocks.PISTON_HEAD) && blockEntity.getProgress(partialTick) <= 4.0F) {
                blockState = blockState.setValue(PistonHeadBlock.SHORT, blockEntity.getProgress(partialTick) <= 0.5F);
                renderState.block = createMovingBlock(blockPos, blockState, holder, level);
            } else if (blockEntity.isSourcePiston() && !blockEntity.isExtending()) {
                PistonType pistonType = blockState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                BlockState blockState2 = Blocks.PISTON_HEAD
                    .defaultBlockState()
                    .setValue(PistonHeadBlock.TYPE, pistonType)
                    .setValue(PistonHeadBlock.FACING, blockState.getValue(PistonBaseBlock.FACING));
                blockState2 = blockState2.setValue(PistonHeadBlock.SHORT, blockEntity.getProgress(partialTick) >= 0.5F);
                renderState.block = createMovingBlock(blockPos, blockState2, holder, level);
                BlockPos blockPos2 = blockPos.relative(blockEntity.getMovementDirection());
                blockState = blockState.setValue(PistonBaseBlock.EXTENDED, true);
                renderState.base = createMovingBlock(blockPos2, blockState, holder, level);
            } else {
                renderState.block = createMovingBlock(blockPos, blockState, holder, level);
            }
        }
    }

    public void submit(PistonHeadRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        if (renderState.block != null) {
            poseStack.pushPose();
            poseStack.translate(renderState.xOffset, renderState.yOffset, renderState.zOffset);
            nodeCollector.submitMovingBlock(poseStack, renderState.block);
            poseStack.popPose();
            if (renderState.base != null) {
                nodeCollector.submitMovingBlock(poseStack, renderState.base);
            }
        }
    }

    private static MovingBlockRenderState createMovingBlock(BlockPos pos, BlockState state, Holder<Biome> biome, Level level) {
        MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        movingBlockRenderState.randomSeedPos = pos;
        movingBlockRenderState.blockPos = pos;
        movingBlockRenderState.blockState = state;
        movingBlockRenderState.biome = biome;
        movingBlockRenderState.level = level;
        return movingBlockRenderState;
    }

    @Override
    public int getViewDistance() {
        return 68;
    }
}


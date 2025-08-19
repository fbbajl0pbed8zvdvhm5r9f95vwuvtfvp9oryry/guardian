package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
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
public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity> {
    public PistonHeadRenderer(BlockEntityRendererProvider.Context context) {
    }

    public void submit(
        PistonMovingBlockEntity pistonMovingBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        Level level = pistonMovingBlockEntity.getLevel();
        if (level != null) {
            BlockPos blockPos = pistonMovingBlockEntity.getBlockPos().relative(pistonMovingBlockEntity.getMovementDirection().getOpposite());
            BlockState blockState = pistonMovingBlockEntity.getMovedState();
            if (!blockState.isAir()) {
                ModelBlockRenderer.enableCaching();
                poseStack.pushPose();
                poseStack.translate(pistonMovingBlockEntity.getXOff(f), pistonMovingBlockEntity.getYOff(f), pistonMovingBlockEntity.getZOff(f));
                Holder<Biome> holder = level.getBiome(blockPos);
                if (blockState.is(Blocks.PISTON_HEAD) && pistonMovingBlockEntity.getProgress(f) <= 4.0F) {
                    blockState = blockState.setValue(PistonHeadBlock.SHORT, pistonMovingBlockEntity.getProgress(f) <= 0.5F);
                    submitMovingBlock(poseStack, submitNodeCollector, blockPos, blockState, holder, level);
                } else if (pistonMovingBlockEntity.isSourcePiston() && !pistonMovingBlockEntity.isExtending()) {
                    PistonType pistonType = blockState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                    BlockState blockState2 = Blocks.PISTON_HEAD
                        .defaultBlockState()
                        .setValue(PistonHeadBlock.TYPE, pistonType)
                        .setValue(PistonHeadBlock.FACING, blockState.getValue(PistonBaseBlock.FACING));
                    blockState2 = blockState2.setValue(PistonHeadBlock.SHORT, pistonMovingBlockEntity.getProgress(f) >= 0.5F);
                    submitMovingBlock(poseStack, submitNodeCollector, blockPos, blockState2, holder, level);
                    BlockPos blockPos2 = blockPos.relative(pistonMovingBlockEntity.getMovementDirection());
                    poseStack.popPose();
                    poseStack.pushPose();
                    blockState = blockState.setValue(PistonBaseBlock.EXTENDED, true);
                    submitMovingBlock(poseStack, submitNodeCollector, blockPos2, blockState, holder, level);
                } else {
                    submitMovingBlock(poseStack, submitNodeCollector, blockPos, blockState, holder, level);
                }

                poseStack.popPose();
                ModelBlockRenderer.clearCache();
            }
        }
    }

    private static void submitMovingBlock(
        PoseStack poseStack, SubmitNodeCollector submitNodeCollector, BlockPos blockPos, BlockState blockState, Holder<Biome> holder, Level level
    ) {
        MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        movingBlockRenderState.randomSeedPos = blockPos;
        movingBlockRenderState.blockPos = blockPos;
        movingBlockRenderState.blockState = blockState;
        movingBlockRenderState.biome = holder;
        movingBlockRenderState.level = level;
        submitNodeCollector.submitMovingBlock(poseStack, movingBlockRenderState);
    }

    @Override
    public int getViewDistance() {
        return 68;
    }
}


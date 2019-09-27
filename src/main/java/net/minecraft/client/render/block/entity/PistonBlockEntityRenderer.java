package net.minecraft.client.render.block.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PistonBlockEntityRenderer extends BlockEntityRenderer<PistonBlockEntity> {
    private final BlockRenderManager manager = MinecraftClient.getInstance().getBlockRenderManager();

    public PistonBlockEntityRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void method_3576(PistonBlockEntity pistonBlockEntity, double d, double e, double f, float g, class_4587 lvt9, class_4597 lvt10, int i) {
        World world = pistonBlockEntity.getWorld();
        if (world != null) {
            BlockPos blockPos = pistonBlockEntity.getPos().offset(pistonBlockEntity.getMovementDirection().getOpposite());
            BlockState blockState = pistonBlockEntity.getPushedBlock();
            if (!blockState.isAir() && !(pistonBlockEntity.getProgress(g) >= 1.0F)) {
                BlockModelRenderer.enableBrightnessCache();
                lvt9.method_22903();
                lvt9.method_22904(
                    -(blockPos.getX() & 15) + pistonBlockEntity.getRenderOffsetX(g),
                    -(blockPos.getY() & 15) + pistonBlockEntity.getRenderOffsetY(g),
                    -(blockPos.getZ() & 15) + pistonBlockEntity.getRenderOffsetZ(g)
                );
                if (blockState.getBlock() == Blocks.PISTON_HEAD && pistonBlockEntity.getProgress(g) <= 4.0F) {
                    blockState = blockState.with(PistonHeadBlock.SHORT, true);
                    this.method_3575(blockPos, blockState, lvt9, lvt10, world, false);
                } else if (pistonBlockEntity.isSource() && !pistonBlockEntity.isExtending()) {
                    PistonType pistonType = blockState.getBlock() == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.DEFAULT;
                    BlockState blockState2 = Blocks.PISTON_HEAD
                        .getDefaultState()
                        .with(PistonHeadBlock.TYPE, pistonType)
                        .with(PistonHeadBlock.FACING, blockState.get(PistonBlock.FACING));
                    blockState2 = blockState2.with(PistonHeadBlock.SHORT, pistonBlockEntity.getProgress(g) >= 0.5F);
                    this.method_3575(blockPos, blockState2, lvt9, lvt10, world, false);
                    BlockPos blockPos2 = blockPos.offset(pistonBlockEntity.getMovementDirection());
                    lvt9.method_22909();
                    lvt9.method_22904(-(blockPos2.getX() & 15), -(blockPos2.getY() & 15), -(blockPos2.getZ() & 15));
                    blockState = blockState.with(PistonBlock.EXTENDED, true);
                    this.method_3575(blockPos2, blockState, lvt9, lvt10, world, true);
                    lvt9.method_22903();
                } else {
                    this.method_3575(blockPos, blockState, lvt9, lvt10, world, false);
                }

                lvt9.method_22909();
                BlockModelRenderer.disableBrightnessCache();
            }
        }
    }

    private void method_3575(BlockPos blockPos, BlockState blockState, class_4587 lvt3, class_4597 lvt4, World world, boolean bl) {
        BlockRenderLayer blockRenderLayer = BlockRenderLayer.method_22715(blockState);
        class_4588 lvt8 = lvt4.getBuffer(blockRenderLayer);
        this.manager
            .getModelRenderer()
            .tesselate(world, this.manager.getModel(blockState), blockState, blockPos, lvt3, lvt8, bl, new Random(), blockState.getRenderingSeed(blockPos));
        MinecraftClient.getInstance().getBlockRenderManager().tesselateBlock(blockState, blockPos, world, lvt3, lvt8, bl, new Random());
    }
}


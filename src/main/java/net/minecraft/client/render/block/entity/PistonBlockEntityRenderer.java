package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11968;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.client.render.block.MovingBlockRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class PistonBlockEntityRenderer implements BlockEntityRenderer<PistonBlockEntity, class_11968> {
    public class_11968 method_74335() {
        return new class_11968();
    }

    public void method_74331(
        PistonBlockEntity pistonBlockEntity,
        class_11968 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(pistonBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62731 = pistonBlockEntity.getRenderOffsetX(f);
        lvt2.field_62732 = pistonBlockEntity.getRenderOffsetY(f);
        lvt2.field_62733 = pistonBlockEntity.getRenderOffsetZ(f);
        lvt2.field_62729 = null;
        lvt2.field_62730 = null;
        BlockState blockState = pistonBlockEntity.getPushedBlock();
        World world = pistonBlockEntity.getWorld();
        if (world != null && !blockState.isAir()) {
            BlockPos blockPos = pistonBlockEntity.getPos().offset(pistonBlockEntity.getMovementDirection().getOpposite());
            RegistryEntry<Biome> registryEntry = world.getBiome(blockPos);
            if (blockState.isOf(Blocks.PISTON_HEAD) && pistonBlockEntity.getProgress(f) <= 4.0F) {
                blockState = blockState.with(PistonHeadBlock.SHORT, pistonBlockEntity.getProgress(f) <= 0.5F);
                lvt2.field_62729 = renderModel(blockPos, blockState, registryEntry, world);
            } else if (pistonBlockEntity.isSource() && !pistonBlockEntity.isExtending()) {
                PistonType pistonType = blockState.isOf(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                BlockState blockState2 = Blocks.PISTON_HEAD
                    .getDefaultState()
                    .with(PistonHeadBlock.TYPE, pistonType)
                    .with(PistonHeadBlock.FACING, blockState.get(PistonBlock.FACING));
                blockState2 = blockState2.with(PistonHeadBlock.SHORT, pistonBlockEntity.getProgress(f) >= 0.5F);
                lvt2.field_62729 = renderModel(blockPos, blockState2, registryEntry, world);
                BlockPos blockPos2 = blockPos.offset(pistonBlockEntity.getMovementDirection());
                blockState = blockState.with(PistonBlock.EXTENDED, true);
                lvt2.field_62730 = renderModel(blockPos2, blockState, registryEntry, world);
            } else {
                lvt2.field_62729 = renderModel(blockPos, blockState, registryEntry, world);
            }
        }
    }

    public void render(class_11968 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62729 != null) {
            matrixStack.push();
            matrixStack.translate(lvt1.field_62731, lvt1.field_62732, lvt1.field_62733);
            orderedRenderCommandQueue.submitMovingBlock(matrixStack, lvt1.field_62729);
            matrixStack.pop();
            if (lvt1.field_62730 != null) {
                orderedRenderCommandQueue.submitMovingBlock(matrixStack, lvt1.field_62730);
            }
        }
    }

    private static MovingBlockRenderState renderModel(BlockPos blockPos, BlockState blockState, RegistryEntry<Biome> registryEntry, World world) {
        MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        movingBlockRenderState.fallingBlockPos = blockPos;
        movingBlockRenderState.entityBlockPos = blockPos;
        movingBlockRenderState.blockState = blockState;
        movingBlockRenderState.biome = registryEntry;
        movingBlockRenderState.world = world;
        return movingBlockRenderState;
    }

    @Override
    public int getRenderDistance() {
        return 68;
    }
}


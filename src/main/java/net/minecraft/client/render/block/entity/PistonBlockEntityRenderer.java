package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11791;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.command.ModelCommandRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
public class PistonBlockEntityRenderer implements BlockEntityRenderer<PistonBlockEntity> {
    public PistonBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    public void render(
        PistonBlockEntity pistonBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.class_11792 record,
        EntityRenderCommandQueue entityRenderCommandQueue
    ) {
        World world = pistonBlockEntity.getWorld();
        if (world != null) {
            BlockPos blockPos = pistonBlockEntity.getPos().offset(pistonBlockEntity.getMovementDirection().getOpposite());
            BlockState blockState = pistonBlockEntity.getPushedBlock();
            if (!blockState.isAir()) {
                BlockModelRenderer.enableBrightnessCache();
                matrixStack.push();
                matrixStack.translate(pistonBlockEntity.getRenderOffsetX(f), pistonBlockEntity.getRenderOffsetY(f), pistonBlockEntity.getRenderOffsetZ(f));
                RegistryEntry<Biome> registryEntry = world.getBiome(blockPos);
                if (blockState.isOf(Blocks.PISTON_HEAD) && pistonBlockEntity.getProgress(f) <= 4.0F) {
                    blockState = blockState.with(PistonHeadBlock.SHORT, pistonBlockEntity.getProgress(f) <= 0.5F);
                    renderModel(matrixStack, entityRenderCommandQueue, blockPos, blockState, registryEntry, world);
                } else if (pistonBlockEntity.isSource() && !pistonBlockEntity.isExtending()) {
                    PistonType pistonType = blockState.isOf(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
                    BlockState blockState2 = Blocks.PISTON_HEAD
                        .getDefaultState()
                        .with(PistonHeadBlock.TYPE, pistonType)
                        .with(PistonHeadBlock.FACING, blockState.get(PistonBlock.FACING));
                    blockState2 = blockState2.with(PistonHeadBlock.SHORT, pistonBlockEntity.getProgress(f) >= 0.5F);
                    renderModel(matrixStack, entityRenderCommandQueue, blockPos, blockState2, registryEntry, world);
                    BlockPos blockPos2 = blockPos.offset(pistonBlockEntity.getMovementDirection());
                    matrixStack.pop();
                    matrixStack.push();
                    blockState = blockState.with(PistonBlock.EXTENDED, true);
                    renderModel(matrixStack, entityRenderCommandQueue, blockPos2, blockState, registryEntry, world);
                } else {
                    renderModel(matrixStack, entityRenderCommandQueue, blockPos, blockState, registryEntry, world);
                }

                matrixStack.pop();
                BlockModelRenderer.disableBrightnessCache();
            }
        }
    }

    private static void renderModel(
        MatrixStack matrixStack,
        EntityRenderCommandQueue entityRenderCommandQueue,
        BlockPos blockPos,
        BlockState blockState,
        RegistryEntry<Biome> registryEntry,
        World world
    ) {
        class_11791 blockRenderView = new class_11791();
        blockRenderView.field_62245 = blockPos;
        blockRenderView.field_62246 = blockPos;
        blockRenderView.field_62247 = blockState;
        blockRenderView.field_62248 = registryEntry;
        blockRenderView.field_62249 = world;
        entityRenderCommandQueue.method_73485(matrixStack, blockRenderView);
    }

    @Override
    public int getRenderDistance() {
        return 68;
    }
}


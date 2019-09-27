package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.StructureBlockBlockEntity;
import net.minecraft.block.enums.StructureBlockMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class StructureBlockBlockEntityRenderer extends BlockEntityRenderer<StructureBlockBlockEntity> {
    public StructureBlockBlockEntityRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void method_3587(
        StructureBlockBlockEntity structureBlockBlockEntity, double d, double e, double f, float g, class_4587 lvt9, class_4597 lvt10, int i
    ) {
        if (MinecraftClient.getInstance().player.isCreativeLevelTwoOp() || MinecraftClient.getInstance().player.isSpectator()) {
            BlockPos blockPos = structureBlockBlockEntity.getOffset();
            BlockPos blockPos2 = structureBlockBlockEntity.getSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockBlockEntity.getMode() == StructureBlockMode.LOAD) {
                    double h = blockPos.getX();
                    double j = blockPos.getZ();
                    double k = blockPos.getY();
                    double l = k + blockPos2.getY();
                    double m;
                    double n;
                    switch (structureBlockBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            m = blockPos2.getX();
                            n = -blockPos2.getZ();
                            break;
                        case FRONT_BACK:
                            m = -blockPos2.getX();
                            n = blockPos2.getZ();
                            break;
                        default:
                            m = blockPos2.getX();
                            n = blockPos2.getZ();
                    }

                    double eb;
                    double fb;
                    double gb;
                    double hb;
                    switch (structureBlockBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            eb = n < 0.0 ? h : h + 1.0;
                            fb = m < 0.0 ? j + 1.0 : j;
                            gb = eb - n;
                            hb = fb + m;
                            break;
                        case CLOCKWISE_180:
                            eb = m < 0.0 ? h : h + 1.0;
                            fb = n < 0.0 ? j : j + 1.0;
                            gb = eb - m;
                            hb = fb - n;
                            break;
                        case COUNTERCLOCKWISE_90:
                            eb = n < 0.0 ? h + 1.0 : h;
                            fb = m < 0.0 ? j : j + 1.0;
                            gb = eb + n;
                            hb = fb - m;
                            break;
                        default:
                            eb = m < 0.0 ? h + 1.0 : h;
                            fb = n < 0.0 ? j + 1.0 : j;
                            gb = eb + m;
                            hb = fb + n;
                    }

                    float ib = 1.0F;
                    float jb = 0.9F;
                    float kb = 0.5F;
                    class_4588 lvt37 = lvt10.getBuffer(BlockRenderLayer.LINES);
                    if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockBlockEntity.shouldShowBoundingBox()) {
                        WorldRenderer.method_22981(lvt9, lvt37, eb, k, fb, gb, l, hb, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);
                    }

                    if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE && structureBlockBlockEntity.shouldShowAir()) {
                        this.method_3585(structureBlockBlockEntity, lvt37, blockPos, true, lvt9);
                        this.method_3585(structureBlockBlockEntity, lvt37, blockPos, false, lvt9);
                    }
                }
            }
        }
    }

    private void method_3585(StructureBlockBlockEntity structureBlockBlockEntity, class_4588 lvt2, BlockPos blockPos, boolean bl, class_4587 lvt5) {
        BlockView blockView = structureBlockBlockEntity.getWorld();
        BlockPos blockPos2 = structureBlockBlockEntity.getPos();
        BlockPos blockPos3 = blockPos2.add(blockPos);

        for (BlockPos blockPos4 : BlockPos.iterate(blockPos3, blockPos3.add(structureBlockBlockEntity.getSize()).add(-1, -1, -1))) {
            BlockState blockState = blockView.getBlockState(blockPos4);
            boolean bl2 = blockState.isAir();
            boolean bl3 = blockState.getBlock() == Blocks.STRUCTURE_VOID;
            if (bl2 || bl3) {
                float f = bl2 ? 0.05F : 0.0F;
                double d = blockPos4.getX() - blockPos2.getX() + 0.45F - f;
                double e = blockPos4.getY() - blockPos2.getY() + 0.45F - f;
                double g = blockPos4.getZ() - blockPos2.getZ() + 0.45F - f;
                double h = blockPos4.getX() - blockPos2.getX() + 0.55F + f;
                double i = blockPos4.getY() - blockPos2.getY() + 0.55F + f;
                double j = blockPos4.getZ() - blockPos2.getZ() + 0.55F + f;
                if (bl) {
                    WorldRenderer.method_22981(lvt5, lvt2, d, e, g, h, i, j, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
                } else if (bl2) {
                    WorldRenderer.method_22981(lvt5, lvt2, d, e, g, h, i, j, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                } else {
                    WorldRenderer.method_22981(lvt5, lvt2, d, e, g, h, i, j, 1.0F, 0.25F, 0.25F, 1.0F, 1.0F, 0.25F, 0.25F);
                }
            }
        }
    }

    public boolean method_3588(StructureBlockBlockEntity structureBlockBlockEntity) {
        return true;
    }
}


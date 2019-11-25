package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.StructureBlockBlockEntity;
import net.minecraft.block.enums.StructureBlockMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class StructureBlockBlockEntityRenderer extends BlockEntityRenderer<StructureBlockBlockEntity> {
    public StructureBlockBlockEntityRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(
        StructureBlockBlockEntity structureBlockBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j
    ) {
        if (MinecraftClient.getInstance().player.isCreativeLevelTwoOp() || MinecraftClient.getInstance().player.isSpectator()) {
            BlockPos blockPos = structureBlockBlockEntity.getOffset();
            BlockPos blockPos2 = structureBlockBlockEntity.getSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockBlockEntity.getMode() == StructureBlockMode.LOAD) {
                    double d = blockPos.getX();
                    double e = blockPos.getZ();
                    double g = blockPos.getY();
                    double h = g + blockPos2.getY();
                    double k;
                    double l;
                    switch (structureBlockBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            k = blockPos2.getX();
                            l = -blockPos2.getZ();
                            break;
                        case FRONT_BACK:
                            k = -blockPos2.getX();
                            l = blockPos2.getZ();
                            break;
                        default:
                            k = blockPos2.getX();
                            l = blockPos2.getZ();
                    }

                    double cb;
                    double db;
                    double eb;
                    double fb;
                    switch (structureBlockBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            cb = l < 0.0 ? d : d + 1.0;
                            db = k < 0.0 ? e + 1.0 : e;
                            eb = cb - l;
                            fb = db + k;
                            break;
                        case CLOCKWISE_180:
                            cb = k < 0.0 ? d : d + 1.0;
                            db = l < 0.0 ? e : e + 1.0;
                            eb = cb - k;
                            fb = db - l;
                            break;
                        case COUNTERCLOCKWISE_90:
                            cb = l < 0.0 ? d + 1.0 : d;
                            db = k < 0.0 ? e : e + 1.0;
                            eb = cb + l;
                            fb = db - k;
                            break;
                        default:
                            cb = k < 0.0 ? d + 1.0 : d;
                            db = l < 0.0 ? e + 1.0 : e;
                            eb = cb + k;
                            fb = db + l;
                    }

                    float gb = 1.0F;
                    float hb = 0.9F;
                    float ib = 0.5F;
                    VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayer.getLines());
                    if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockBlockEntity.shouldShowBoundingBox()) {
                        WorldRenderer.drawBox(matrixStack, vertexConsumer, cb, g, db, eb, h, fb, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);
                    }

                    if (structureBlockBlockEntity.getMode() == StructureBlockMode.SAVE && structureBlockBlockEntity.shouldShowAir()) {
                        this.method_3585(structureBlockBlockEntity, vertexConsumer, blockPos, true, matrixStack);
                        this.method_3585(structureBlockBlockEntity, vertexConsumer, blockPos, false, matrixStack);
                    }
                }
            }
        }
    }

    private void method_3585(
        StructureBlockBlockEntity structureBlockBlockEntity, VertexConsumer vertexConsumer, BlockPos blockPos, boolean bl, MatrixStack matrixStack
    ) {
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
                    WorldRenderer.drawBox(matrixStack, vertexConsumer, d, e, g, h, i, j, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
                } else if (bl2) {
                    WorldRenderer.drawBox(matrixStack, vertexConsumer, d, e, g, h, i, j, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                } else {
                    WorldRenderer.drawBox(matrixStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 0.25F, 0.25F, 1.0F, 1.0F, 0.25F, 0.25F);
                }
            }
        }
    }

    public boolean rendersOutsideBoundingBox(StructureBlockBlockEntity structureBlockBlockEntity) {
        return true;
    }
}


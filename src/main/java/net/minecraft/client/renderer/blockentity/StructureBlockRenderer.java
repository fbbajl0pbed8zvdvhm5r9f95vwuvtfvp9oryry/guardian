package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;

@Environment(EnvType.CLIENT)
public class StructureBlockRenderer extends BlockEntityRenderer<StructureBlockEntity> {
    public StructureBlockRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(StructureBlockEntity structureBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        if (Minecraft.getInstance().player.canUseGameMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            BlockPos blockPos = structureBlockEntity.getStructurePos();
            BlockPos blockPos2 = structureBlockEntity.getStructureSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockEntity.getMode() == StructureMode.SAVE || structureBlockEntity.getMode() == StructureMode.LOAD) {
                    double d = (double)blockPos.getX();
                    double e = (double)blockPos.getZ();
                    double g = (double)blockPos.getY();
                    double h = g + (double)blockPos2.getY();
                    double o;
                    double p;
                    switch (structureBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            o = (double)blockPos2.getX();
                            p = (double)(-blockPos2.getZ());
                            break;
                        case FRONT_BACK:
                            o = (double)(-blockPos2.getX());
                            p = (double)blockPos2.getZ();
                            break;
                        default:
                            o = (double)blockPos2.getX();
                            p = (double)blockPos2.getZ();
                    }

                    double cb;
                    double db;
                    double eb;
                    double fb;
                    switch (structureBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            cb = p < 0.0 ? d : d + 1.0;
                            db = o < 0.0 ? e + 1.0 : e;
                            eb = cb - p;
                            fb = db + o;
                            break;
                        case CLOCKWISE_180:
                            cb = o < 0.0 ? d : d + 1.0;
                            db = p < 0.0 ? e : e + 1.0;
                            eb = cb - o;
                            fb = db - p;
                            break;
                        case COUNTERCLOCKWISE_90:
                            cb = p < 0.0 ? d + 1.0 : d;
                            db = o < 0.0 ? e : e + 1.0;
                            eb = cb + p;
                            fb = db - o;
                            break;
                        default:
                            cb = o < 0.0 ? d + 1.0 : d;
                            db = p < 0.0 ? e + 1.0 : e;
                            eb = cb + o;
                            fb = db + p;
                    }

                    float gb = 1.0F;
                    float hb = 0.9F;
                    float ib = 0.5F;
                    VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.lines());
                    if (structureBlockEntity.getMode() == StructureMode.SAVE || structureBlockEntity.getShowBoundingBox()) {
                        LevelRenderer.renderLineBox(poseStack, vertexConsumer, cb, g, db, eb, h, fb, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);
                    }

                    if (structureBlockEntity.getMode() == StructureMode.SAVE && structureBlockEntity.getShowAir()) {
                        this.renderInvisibleBlocks(structureBlockEntity, vertexConsumer, blockPos, true, poseStack);
                        this.renderInvisibleBlocks(structureBlockEntity, vertexConsumer, blockPos, false, poseStack);
                    }

                }
            }
        }
    }

    private void renderInvisibleBlocks(StructureBlockEntity structureBlockEntity, VertexConsumer vertexConsumer, BlockPos blockPos, boolean bl, PoseStack poseStack) {
        BlockGetter blockGetter = structureBlockEntity.getLevel();
        BlockPos blockPos2 = structureBlockEntity.getBlockPos();
        BlockPos blockPos3 = blockPos2.offset(blockPos);
        Iterator var9 = BlockPos.betweenClosed(blockPos3, blockPos3.offset(structureBlockEntity.getStructureSize()).offset(-1, -1, -1)).iterator();

        while(true) {
            BlockPos blockPos4;
            boolean bl2;
            boolean bl3;
            do {
                if (!var9.hasNext()) {
                    return;
                }

                blockPos4 = (BlockPos)var9.next();
                BlockState blockState = blockGetter.getBlockState(blockPos4);
                bl2 = blockState.isAir();
                bl3 = blockState.getBlock() == Blocks.STRUCTURE_VOID;
            } while(!bl2 && !bl3);

            float f = bl2 ? 0.05F : 0.0F;
            double d = (double)((float)(blockPos4.getX() - blockPos2.getX()) + 0.45F - f);
            double e = (double)((float)(blockPos4.getY() - blockPos2.getY()) + 0.45F - f);
            double g = (double)((float)(blockPos4.getZ() - blockPos2.getZ()) + 0.45F - f);
            double h = (double)((float)(blockPos4.getX() - blockPos2.getX()) + 0.55F + f);
            double i = (double)((float)(blockPos4.getY() - blockPos2.getY()) + 0.55F + f);
            double j = (double)((float)(blockPos4.getZ() - blockPos2.getZ()) + 0.55F + f);
            if (bl) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
            } else if (bl2) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
            } else {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 0.25F, 0.25F, 1.0F, 1.0F, 0.25F, 0.25F);
            }
        }
    }

    public boolean shouldRenderOffScreen(StructureBlockEntity structureBlockEntity) {
        return true;
    }
}


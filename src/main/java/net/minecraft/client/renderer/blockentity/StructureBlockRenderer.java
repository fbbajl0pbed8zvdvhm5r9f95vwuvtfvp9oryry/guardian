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

    public void render(StructureBlockEntity structureBlockEntity, double d, double e, double f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        if (Minecraft.getInstance().player.canUseGameMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            BlockPos blockPos = structureBlockEntity.getStructurePos();
            BlockPos blockPos2 = structureBlockEntity.getStructureSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockEntity.getMode() == StructureMode.SAVE || structureBlockEntity.getMode() == StructureMode.LOAD) {
                    double h = (double)blockPos.getX();
                    double j = (double)blockPos.getZ();
                    double k = (double)blockPos.getY();
                    double l = k + (double)blockPos2.getY();
                    double q;
                    double r;
                    switch (structureBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            q = (double)blockPos2.getX();
                            r = (double)(-blockPos2.getZ());
                            break;
                        case FRONT_BACK:
                            q = (double)(-blockPos2.getX());
                            r = (double)blockPos2.getZ();
                            break;
                        default:
                            q = (double)blockPos2.getX();
                            r = (double)blockPos2.getZ();
                    }

                    double hb;
                    double eb;
                    double fb;
                    double gb;
                    switch (structureBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            eb = r < 0.0 ? h : h + 1.0;
                            fb = q < 0.0 ? j + 1.0 : j;
                            gb = eb - r;
                            hb = fb + q;
                            break;
                        case CLOCKWISE_180:
                            eb = q < 0.0 ? h : h + 1.0;
                            fb = r < 0.0 ? j : j + 1.0;
                            gb = eb - q;
                            hb = fb - r;
                            break;
                        case COUNTERCLOCKWISE_90:
                            eb = r < 0.0 ? h + 1.0 : h;
                            fb = q < 0.0 ? j : j + 1.0;
                            gb = eb + r;
                            hb = fb - q;
                            break;
                        default:
                            eb = q < 0.0 ? h + 1.0 : h;
                            fb = r < 0.0 ? j + 1.0 : j;
                            gb = eb + q;
                            hb = fb + r;
                    }

                    float ib = 1.0F;
                    float jb = 0.9F;
                    float kb = 0.5F;
                    VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.LINES);
                    if (structureBlockEntity.getMode() == StructureMode.SAVE || structureBlockEntity.getShowBoundingBox()) {
                        LevelRenderer.renderLineBox(poseStack, vertexConsumer, eb, k, fb, gb, l, hb, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);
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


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
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;

@Environment(EnvType.CLIENT)
public class StructureBlockRenderer implements BlockEntityRenderer<StructureBlockEntity> {
    public StructureBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    public void render(StructureBlockEntity structureBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        if (Minecraft.getInstance().player.canUseGameMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            BlockPos blockPos = structureBlockEntity.getStructurePos();
            Vec3i vec3i = structureBlockEntity.getStructureSize();
            if (vec3i.getX() >= 1 && vec3i.getY() >= 1 && vec3i.getZ() >= 1) {
                if (structureBlockEntity.getMode() == StructureMode.SAVE || structureBlockEntity.getMode() == StructureMode.LOAD) {
                    double d = (double)blockPos.getX();
                    double e = (double)blockPos.getZ();
                    double g = (double)blockPos.getY();
                    double h = g + (double)vec3i.getY();
                    double o;
                    double p;
                    switch (structureBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            o = (double)vec3i.getX();
                            p = (double)(-vec3i.getZ());
                            break;
                        case FRONT_BACK:
                            o = (double)(-vec3i.getX());
                            p = (double)vec3i.getZ();
                            break;
                        default:
                            o = (double)vec3i.getX();
                            p = (double)vec3i.getZ();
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
                        this.renderInvisibleBlocks(structureBlockEntity, vertexConsumer, blockPos, poseStack);
                    }

                }
            }
        }
    }

    private void renderInvisibleBlocks(StructureBlockEntity structureBlockEntity, VertexConsumer vertexConsumer, BlockPos blockPos, PoseStack poseStack) {
        BlockGetter blockGetter = structureBlockEntity.getLevel();
        BlockPos blockPos2 = structureBlockEntity.getBlockPos();
        BlockPos blockPos3 = blockPos2.offset(blockPos);
        Iterator var8 = BlockPos.betweenClosed(blockPos3, blockPos3.offset(structureBlockEntity.getStructureSize()).offset(-1, -1, -1)).iterator();

        while(true) {
            BlockPos blockPos4;
            boolean bl;
            boolean bl2;
            boolean bl3;
            boolean bl4;
            boolean bl5;
            do {
                if (!var8.hasNext()) {
                    return;
                }

                blockPos4 = (BlockPos)var8.next();
                BlockState blockState = blockGetter.getBlockState(blockPos4);
                bl = blockState.isAir();
                bl2 = blockState.is(Blocks.STRUCTURE_VOID);
                bl3 = blockState.is(Blocks.BARRIER);
                bl4 = blockState.is(Blocks.LIGHT);
                bl5 = bl2 || bl3 || bl4;
            } while(!bl && !bl5);

            float f = bl ? 0.05F : 0.0F;
            double d = (double)((float)(blockPos4.getX() - blockPos2.getX()) + 0.45F - f);
            double e = (double)((float)(blockPos4.getY() - blockPos2.getY()) + 0.45F - f);
            double g = (double)((float)(blockPos4.getZ() - blockPos2.getZ()) + 0.45F - f);
            double h = (double)((float)(blockPos4.getX() - blockPos2.getX()) + 0.55F + f);
            double i = (double)((float)(blockPos4.getY() - blockPos2.getY()) + 0.55F + f);
            double j = (double)((float)(blockPos4.getZ() - blockPos2.getZ()) + 0.55F + f);
            if (bl) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
            } else if (bl2) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 0.75F, 0.75F, 1.0F, 1.0F, 0.75F, 0.75F);
            } else if (bl3) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F);
            } else if (bl4) {
                LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
            }
        }
    }

    public boolean shouldRenderOffScreen(StructureBlockEntity structureBlockEntity) {
        return true;
    }

    public int getViewDistance() {
        return 96;
    }
}


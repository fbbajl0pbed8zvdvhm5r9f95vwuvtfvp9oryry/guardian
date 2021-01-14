package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

    public void render(
        StructureBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        if (Minecraft.getInstance().player.canUseGameMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            BlockPos blockPos = blockEntity.getStructurePos();
            BlockPos blockPos2 = blockEntity.getStructureSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (blockEntity.getMode() == StructureMode.SAVE || blockEntity.getMode() == StructureMode.LOAD) {
                    double d = blockPos.getX();
                    double e = blockPos.getZ();
                    double f = blockPos.getY();
                    double g = f + blockPos2.getY();
                    double h;
                    double i;
                    switch (blockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            h = blockPos2.getX();
                            i = -blockPos2.getZ();
                            break;
                        case FRONT_BACK:
                            h = -blockPos2.getX();
                            i = blockPos2.getZ();
                            break;
                        default:
                            h = blockPos2.getX();
                            i = blockPos2.getZ();
                    }

                    double z;
                    double ab;
                    double bb;
                    double cb;
                    switch (blockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            z = i < 0.0 ? d : d + 1.0;
                            ab = h < 0.0 ? e + 1.0 : e;
                            bb = z - i;
                            cb = ab + h;
                            break;
                        case CLOCKWISE_180:
                            z = h < 0.0 ? d : d + 1.0;
                            ab = i < 0.0 ? e : e + 1.0;
                            bb = z - h;
                            cb = ab - i;
                            break;
                        case COUNTERCLOCKWISE_90:
                            z = i < 0.0 ? d + 1.0 : d;
                            ab = h < 0.0 ? e : e + 1.0;
                            bb = z + i;
                            cb = ab - h;
                            break;
                        default:
                            z = h < 0.0 ? d + 1.0 : d;
                            ab = i < 0.0 ? e + 1.0 : e;
                            bb = z + h;
                            cb = ab + i;
                    }

                    float db = 1.0F;
                    float eb = 0.9F;
                    float fb = 0.5F;
                    VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lines());
                    if (blockEntity.getMode() == StructureMode.SAVE || blockEntity.getShowBoundingBox()) {
                        LevelRenderer.renderLineBox(matrixStack, vertexConsumer, z, f, ab, bb, g, cb, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);
                    }

                    if (blockEntity.getMode() == StructureMode.SAVE && blockEntity.getShowAir()) {
                        this.renderInvisibleBlocks(blockEntity, vertexConsumer, blockPos, true, matrixStack);
                        this.renderInvisibleBlocks(blockEntity, vertexConsumer, blockPos, false, matrixStack);
                    }
                }
            }
        }
    }

    private void renderInvisibleBlocks(
        StructureBlockEntity structureBlockEntity, VertexConsumer vertexConsumer, BlockPos blockPos, boolean bl, PoseStack poseStack
    ) {
        BlockGetter blockGetter = structureBlockEntity.getLevel();
        BlockPos blockPos2 = structureBlockEntity.getBlockPos();
        BlockPos blockPos3 = blockPos2.offset(blockPos);

        for (BlockPos blockPos4 : BlockPos.betweenClosed(blockPos3, blockPos3.offset(structureBlockEntity.getStructureSize()).offset(-1, -1, -1))) {
            BlockState blockState = blockGetter.getBlockState(blockPos4);
            boolean bl2 = blockState.isAir();
            boolean bl3 = blockState.is(Blocks.STRUCTURE_VOID);
            if (bl2 || bl3) {
                float f = bl2 ? 0.05F : 0.0F;
                double d = blockPos4.getX() - blockPos2.getX() + 0.45F - f;
                double e = blockPos4.getY() - blockPos2.getY() + 0.45F - f;
                double g = blockPos4.getZ() - blockPos2.getZ() + 0.45F - f;
                double h = blockPos4.getX() - blockPos2.getX() + 0.55F + f;
                double i = blockPos4.getY() - blockPos2.getY() + 0.55F + f;
                double j = blockPos4.getZ() - blockPos2.getZ() + 0.55F + f;
                if (bl) {
                    LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
                } else if (bl2) {
                    LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                } else {
                    LevelRenderer.renderLineBox(poseStack, vertexConsumer, d, e, g, h, i, j, 1.0F, 0.25F, 0.25F, 1.0F, 1.0F, 0.25F, 0.25F);
                }
            }
        }
    }

    public boolean shouldRenderOffScreen(StructureBlockEntity te) {
        return true;
    }
}


package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class StructureBlockRenderer extends BlockEntityRenderer<StructureBlockEntity> {
    public void render(StructureBlockEntity structureBlockEntity, double d, double e, double f, float g, int i, float h) {
        if (Minecraft.getInstance().player.canUseMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            super.render(structureBlockEntity, d, e, f, g, i, h);
            BlockPos blockPos = structureBlockEntity.getStructurePos();
            BlockPos blockPos2 = structureBlockEntity.getSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockEntity.getMode() == StructureBlockEntity.Mode.SAVE || structureBlockEntity.getMode() == StructureBlockEntity.Mode.LOAD) {
                    double j = 0.01;
                    double k = blockPos.getX();
                    double l = blockPos.getZ();
                    double m = e + blockPos.getY() - 0.01;
                    double n = m + blockPos2.getY() + 0.02;
                    double o;
                    double p;
                    switch (structureBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            o = blockPos2.getX() + 0.02;
                            p = -(blockPos2.getZ() + 0.02);
                            break;
                        case FRONT_BACK:
                            o = -(blockPos2.getX() + 0.02);
                            p = blockPos2.getZ() + 0.02;
                            break;
                        default:
                            o = blockPos2.getX() + 0.02;
                            p = blockPos2.getZ() + 0.02;
                    }

                    double gb;
                    double hb;
                    double ib;
                    double jb;
                    switch (structureBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            gb = d + (p < 0.0 ? k - 0.01 : k + 1.0 + 0.01);
                            hb = f + (o < 0.0 ? l + 1.0 + 0.01 : l - 0.01);
                            ib = gb - p;
                            jb = hb + o;
                            break;
                        case CLOCKWISE_180:
                            gb = d + (o < 0.0 ? k - 0.01 : k + 1.0 + 0.01);
                            hb = f + (p < 0.0 ? l - 0.01 : l + 1.0 + 0.01);
                            ib = gb - o;
                            jb = hb - p;
                            break;
                        case COUNTERCLOCKWISE_90:
                            gb = d + (p < 0.0 ? k + 1.0 + 0.01 : k - 0.01);
                            hb = f + (o < 0.0 ? l - 0.01 : l + 1.0 + 0.01);
                            ib = gb + p;
                            jb = hb - o;
                            break;
                        default:
                            gb = d + (o < 0.0 ? k + 1.0 + 0.01 : k - 0.01);
                            hb = f + (p < 0.0 ? l + 1.0 + 0.01 : l - 0.01);
                            ib = gb + o;
                            jb = hb + p;
                    }

                    int kb = 255;
                    int lb = 223;
                    int mb = 127;
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    GlStateManager.disableFog();
                    GlStateManager.disableLighting();
                    GlStateManager.disableTexture();
                    GlStateManager.enableBlend();
                    GlStateManager.blendFuncSeparate(
                        GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    this.glTexture(true);
                    if (structureBlockEntity.getMode() == StructureBlockEntity.Mode.SAVE || structureBlockEntity.showBoundingBox()) {
                        this.renderBounds(tesselator, bufferBuilder, gb, m, hb, ib, n, jb, 255, 223, 127);
                    }

                    if (structureBlockEntity.getMode() == StructureBlockEntity.Mode.SAVE && structureBlockEntity.showAir()) {
                        this.renderInvisibleBlocks(structureBlockEntity, d, e, f, blockPos, tesselator, bufferBuilder, true);
                        this.renderInvisibleBlocks(structureBlockEntity, d, e, f, blockPos, tesselator, bufferBuilder, false);
                    }

                    this.glTexture(false);
                    GlStateManager.lineWidth(1.0F);
                    GlStateManager.enableLighting();
                    GlStateManager.enableTexture();
                    GlStateManager.enableDepthTest();
                    GlStateManager.depthMask(true);
                    GlStateManager.enableFog();
                }
            }
        }
    }

    private void renderInvisibleBlocks(
        StructureBlockEntity structureBlockEntity,
        double d,
        double e,
        double f,
        BlockPos blockPos,
        Tesselator tesselator,
        BufferBuilder bufferBuilder,
        boolean bl
    ) {
        GlStateManager.lineWidth(bl ? 3.0F : 1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        World world = structureBlockEntity.getWorld();
        BlockPos blockPos2 = structureBlockEntity.getPos();
        BlockPos blockPos3 = blockPos2.add(blockPos);

        for (BlockPos blockPos4 : BlockPos.iterateRegion(blockPos3, blockPos3.add(structureBlockEntity.getSize()).add(-1, -1, -1))) {
            BlockState blockState = world.getBlockState(blockPos4);
            boolean bl2 = blockState == Blocks.AIR.defaultState();
            boolean bl3 = blockState == Blocks.STRUCTURE_VOID.defaultState();
            if (bl2 || bl3) {
                float g = bl2 ? 0.05F : 0.0F;
                double h = blockPos4.getX() - blockPos2.getX() + 0.45F + d - g;
                double i = blockPos4.getY() - blockPos2.getY() + 0.45F + e - g;
                double j = blockPos4.getZ() - blockPos2.getZ() + 0.45F + f - g;
                double k = blockPos4.getX() - blockPos2.getX() + 0.55F + d + g;
                double l = blockPos4.getY() - blockPos2.getY() + 0.55F + e + g;
                double m = blockPos4.getZ() - blockPos2.getZ() + 0.55F + f + g;
                if (bl) {
                    WorldRenderer.addVerticesForOutlineShape(bufferBuilder, h, i, j, k, l, m, 0.0F, 0.0F, 0.0F, 1.0F);
                } else if (bl2) {
                    WorldRenderer.addVerticesForOutlineShape(bufferBuilder, h, i, j, k, l, m, 0.5F, 0.5F, 1.0F, 1.0F);
                } else {
                    WorldRenderer.addVerticesForOutlineShape(bufferBuilder, h, i, j, k, l, m, 1.0F, 0.25F, 0.25F, 1.0F);
                }
            }
        }

        tesselator.end();
    }

    private void renderBounds(
        Tesselator tesselator, BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, int j, int k, int l
    ) {
        GlStateManager.lineWidth(2.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(d, e, f).color(k, k, k, 0.0F).nextVertex();
        bufferBuilder.vertex(d, e, f).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, e, f).color(k, l, l, j).nextVertex();
        bufferBuilder.vertex(g, e, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, e, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, e, f).color(l, l, k, j).nextVertex();
        bufferBuilder.vertex(d, h, f).color(l, k, l, j).nextVertex();
        bufferBuilder.vertex(g, h, f).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, h, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, h, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, h, f).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, h, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(d, e, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, e, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, h, i).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, h, f).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, e, f).color(k, k, k, j).nextVertex();
        bufferBuilder.vertex(g, e, f).color(k, k, k, 0.0F).nextVertex();
        tesselator.end();
        GlStateManager.lineWidth(1.0F);
    }

    public boolean shouldRenderOffScreen(StructureBlockEntity structureBlockEntity) {
        return true;
    }
}


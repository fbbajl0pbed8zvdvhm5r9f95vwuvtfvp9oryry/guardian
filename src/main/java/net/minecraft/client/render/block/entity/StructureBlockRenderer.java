package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class StructureBlockRenderer extends BlockEntityRenderer<StructureBlockEntity> {
    public void render(StructureBlockEntity structureBlockEntity, double d, double e, double f, float g, int i) {
        if (Minecraft.getInstance().player.canUseMasterBlocks() || Minecraft.getInstance().player.isSpectator()) {
            super.render(structureBlockEntity, d, e, f, g, i);
            BlockPos blockPos = structureBlockEntity.getStructurePos();
            BlockPos blockPos2 = structureBlockEntity.getSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockEntity.getMode() == StructureBlockMode.LOAD) {
                    double h = 0.01;
                    double j = blockPos.getX();
                    double k = blockPos.getZ();
                    double l = e + blockPos.getY() - 0.01;
                    double m = l + blockPos2.getY() + 0.02;
                    double n;
                    double o;
                    switch (structureBlockEntity.getMirror()) {
                        case LEFT_RIGHT:
                            n = blockPos2.getX() + 0.02;
                            o = -(blockPos2.getZ() + 0.02);
                            break;
                        case FRONT_BACK:
                            n = -(blockPos2.getX() + 0.02);
                            o = blockPos2.getZ() + 0.02;
                            break;
                        default:
                            n = blockPos2.getX() + 0.02;
                            o = blockPos2.getZ() + 0.02;
                    }

                    double fb;
                    double gb;
                    double hb;
                    double ib;
                    switch (structureBlockEntity.getRotation()) {
                        case CLOCKWISE_90:
                            fb = d + (o < 0.0 ? j - 0.01 : j + 1.0 + 0.01);
                            gb = f + (n < 0.0 ? k + 1.0 + 0.01 : k - 0.01);
                            hb = fb - o;
                            ib = gb + n;
                            break;
                        case CLOCKWISE_180:
                            fb = d + (n < 0.0 ? j - 0.01 : j + 1.0 + 0.01);
                            gb = f + (o < 0.0 ? k - 0.01 : k + 1.0 + 0.01);
                            hb = fb - n;
                            ib = gb - o;
                            break;
                        case COUNTERCLOCKWISE_90:
                            fb = d + (o < 0.0 ? j + 1.0 + 0.01 : j - 0.01);
                            gb = f + (n < 0.0 ? k - 0.01 : k + 1.0 + 0.01);
                            hb = fb + o;
                            ib = gb - n;
                            break;
                        default:
                            fb = d + (n < 0.0 ? j + 1.0 + 0.01 : j - 0.01);
                            gb = f + (o < 0.0 ? k + 1.0 + 0.01 : k - 0.01);
                            hb = fb + n;
                            ib = gb + o;
                    }

                    int jb = 255;
                    int kb = 223;
                    int lb = 127;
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
                    if (structureBlockEntity.getMode() == StructureBlockMode.SAVE || structureBlockEntity.showBoundingBox()) {
                        this.renderBounds(tesselator, bufferBuilder, fb, l, gb, hb, m, ib, 255, 223, 127);
                    }

                    if (structureBlockEntity.getMode() == StructureBlockMode.SAVE && structureBlockEntity.showAir()) {
                        this.renderInvisibleBlocks(structureBlockEntity, d, e, f, blockPos, tesselator, bufferBuilder, true);
                        this.renderInvisibleBlocks(structureBlockEntity, d, e, f, blockPos, tesselator, bufferBuilder, false);
                    }

                    this.glTexture(false);
                    GlStateManager.m_16290917(1.0F);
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
        GlStateManager.m_16290917(bl ? 3.0F : 1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        BlockView blockView = structureBlockEntity.getWorld();
        BlockPos blockPos2 = structureBlockEntity.getPos();
        BlockPos blockPos3 = blockPos2.add(blockPos);

        for (BlockPos blockPos4 : BlockPos.iterateRegion(blockPos3, blockPos3.add(structureBlockEntity.getSize()).add(-1, -1, -1))) {
            BlockState blockState = blockView.getBlockState(blockPos4);
            boolean bl2 = blockState.isAir();
            boolean bl3 = blockState.getBlock() == Blocks.STRUCTURE_VOID;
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
        GlStateManager.m_16290917(2.0F);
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
        GlStateManager.m_16290917(1.0F);
    }

    public boolean shouldRenderOffScreen(StructureBlockEntity structureBlockEntity) {
        return true;
    }
}


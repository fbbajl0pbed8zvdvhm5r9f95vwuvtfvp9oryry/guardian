package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.StructureBlockBlockEntity;
import net.minecraft.block.enums.StructureBlockMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class StructureBlockBlockEntityRenderer extends BlockEntityRenderer<StructureBlockBlockEntity> {
    public void method_3587(StructureBlockBlockEntity structureBlockBlockEntity, double d, double e, double f, float g, int i) {
        if (MinecraftClient.getInstance().field_1724.isCreativeLevelTwoOp() || MinecraftClient.getInstance().field_1724.isSpectator()) {
            super.render(structureBlockBlockEntity, d, e, f, g, i);
            BlockPos blockPos = structureBlockBlockEntity.getOffset();
            BlockPos blockPos2 = structureBlockBlockEntity.getSize();
            if (blockPos2.getX() >= 1 && blockPos2.getY() >= 1 && blockPos2.getZ() >= 1) {
                if (structureBlockBlockEntity.method_11374() == StructureBlockMode.field_12695
                    || structureBlockBlockEntity.method_11374() == StructureBlockMode.field_12697) {
                    double h = 0.01;
                    double j = blockPos.getX();
                    double k = blockPos.getZ();
                    double l = e + blockPos.getY() - 0.01;
                    double m = l + blockPos2.getY() + 0.02;
                    double n;
                    double o;
                    switch (structureBlockBlockEntity.getMirror()) {
                        case field_11300:
                            n = blockPos2.getX() + 0.02;
                            o = -(blockPos2.getZ() + 0.02);
                            break;
                        case field_11301:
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
                    switch (structureBlockBlockEntity.getRotation()) {
                        case field_11463:
                            fb = d + (o < 0.0 ? j - 0.01 : j + 1.0 + 0.01);
                            gb = f + (n < 0.0 ? k + 1.0 + 0.01 : k - 0.01);
                            hb = fb - o;
                            ib = gb + n;
                            break;
                        case field_11464:
                            fb = d + (n < 0.0 ? j - 0.01 : j + 1.0 + 0.01);
                            gb = f + (o < 0.0 ? k - 0.01 : k + 1.0 + 0.01);
                            hb = fb - n;
                            ib = gb - o;
                            break;
                        case field_11465:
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
                    Tessellator tessellator = Tessellator.getInstance();
                    BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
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
                    this.disableLightmap(true);
                    if (structureBlockBlockEntity.method_11374() == StructureBlockMode.field_12695 || structureBlockBlockEntity.shouldShowBoundingBox()) {
                        this.method_3586(tessellator, bufferBuilder, fb, l, gb, hb, m, ib, 255, 223, 127);
                    }

                    if (structureBlockBlockEntity.method_11374() == StructureBlockMode.field_12695 && structureBlockBlockEntity.shouldShowAir()) {
                        this.method_3585(structureBlockBlockEntity, d, e, f, blockPos, tessellator, bufferBuilder, true);
                        this.method_3585(structureBlockBlockEntity, d, e, f, blockPos, tessellator, bufferBuilder, false);
                    }

                    this.disableLightmap(false);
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

    private void method_3585(
        StructureBlockBlockEntity structureBlockBlockEntity,
        double d,
        double e,
        double f,
        BlockPos blockPos,
        Tessellator tessellator,
        BufferBuilder bufferBuilder,
        boolean bl
    ) {
        GlStateManager.lineWidth(bl ? 3.0F : 1.0F);
        bufferBuilder.method_1328(3, VertexFormats.field_1576);
        BlockView blockView = structureBlockBlockEntity.getWorld();
        BlockPos blockPos2 = structureBlockBlockEntity.getPos();
        BlockPos blockPos3 = blockPos2.add(blockPos);

        for (BlockPos blockPos4 : BlockPos.iterate(blockPos3, blockPos3.add(structureBlockBlockEntity.getSize()).add(-1, -1, -1))) {
            BlockState blockState = blockView.method_8320(blockPos4);
            boolean bl2 = blockState.isAir();
            boolean bl3 = blockState.getBlock() == Blocks.field_10369;
            if (bl2 || bl3) {
                float g = bl2 ? 0.05F : 0.0F;
                double h = blockPos4.getX() - blockPos2.getX() + 0.45F + d - g;
                double i = blockPos4.getY() - blockPos2.getY() + 0.45F + e - g;
                double j = blockPos4.getZ() - blockPos2.getZ() + 0.45F + f - g;
                double k = blockPos4.getX() - blockPos2.getX() + 0.55F + d + g;
                double l = blockPos4.getY() - blockPos2.getY() + 0.55F + e + g;
                double m = blockPos4.getZ() - blockPos2.getZ() + 0.55F + f + g;
                if (bl) {
                    WorldRenderer.buildBoxOutline(bufferBuilder, h, i, j, k, l, m, 0.0F, 0.0F, 0.0F, 1.0F);
                } else if (bl2) {
                    WorldRenderer.buildBoxOutline(bufferBuilder, h, i, j, k, l, m, 0.5F, 0.5F, 1.0F, 1.0F);
                } else {
                    WorldRenderer.buildBoxOutline(bufferBuilder, h, i, j, k, l, m, 1.0F, 0.25F, 0.25F, 1.0F);
                }
            }
        }

        tessellator.draw();
    }

    private void method_3586(
        Tessellator tessellator, BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, int j, int k, int l
    ) {
        GlStateManager.lineWidth(2.0F);
        bufferBuilder.method_1328(3, VertexFormats.field_1576);
        bufferBuilder.vertex(d, e, f).color(k, k, k, 0.0F).next();
        bufferBuilder.vertex(d, e, f).color(k, k, k, j).next();
        bufferBuilder.vertex(g, e, f).color(k, l, l, j).next();
        bufferBuilder.vertex(g, e, i).color(k, k, k, j).next();
        bufferBuilder.vertex(d, e, i).color(k, k, k, j).next();
        bufferBuilder.vertex(d, e, f).color(l, l, k, j).next();
        bufferBuilder.vertex(d, h, f).color(l, k, l, j).next();
        bufferBuilder.vertex(g, h, f).color(k, k, k, j).next();
        bufferBuilder.vertex(g, h, i).color(k, k, k, j).next();
        bufferBuilder.vertex(d, h, i).color(k, k, k, j).next();
        bufferBuilder.vertex(d, h, f).color(k, k, k, j).next();
        bufferBuilder.vertex(d, h, i).color(k, k, k, j).next();
        bufferBuilder.vertex(d, e, i).color(k, k, k, j).next();
        bufferBuilder.vertex(g, e, i).color(k, k, k, j).next();
        bufferBuilder.vertex(g, h, i).color(k, k, k, j).next();
        bufferBuilder.vertex(g, h, f).color(k, k, k, j).next();
        bufferBuilder.vertex(g, e, f).color(k, k, k, j).next();
        bufferBuilder.vertex(g, e, f).color(k, k, k, 0.0F).next();
        tessellator.draw();
        GlStateManager.lineWidth(1.0F);
    }

    public boolean method_3588(StructureBlockBlockEntity structureBlockBlockEntity) {
        return true;
    }
}


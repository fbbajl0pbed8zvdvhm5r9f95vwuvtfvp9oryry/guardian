package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PaneBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class PaneBlockRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselatePaneBlock((PaneBlock)var1, var2);
    }

    private boolean tesselatePaneBlock(PaneBlock var1, BlockPos var2) {
        int var3 = this.world.getHeight();
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var4.color(var6, var7, var8);
        Sprite var67;
        Sprite var68;
        if (this.hasForcedSprite()) {
            var67 = this.forcedSprite;
            var68 = this.forcedSprite;
        } else {
            int var69 = this.world.getBlockMetadata(var2);
            var67 = this.getSprite(var1, Direction.DOWN, var69);
            var68 = var1.getTopSprite();
        }

        double var70 = var67.getUMin();
        double var13 = var67.getU(8.0);
        double var15 = var67.getUMax();
        double var17 = var67.getVMin();
        double var19 = var67.getVMax();
        double var21 = var68.getU(7.0);
        double var23 = var68.getU(9.0);
        double var25 = var68.getVMin();
        double var27 = var68.getV(8.0);
        double var29 = var68.getVMax();
        double var31 = var2.getX();
        double var33 = var2.getY();
        double var35 = var2.getZ();
        double var37 = var31;
        double var39 = var31 + 0.5;
        double var41 = var31 + 1.0;
        double var43 = var35;
        double var45 = var35 + 0.5;
        double var47 = var35 + 1.0;
        double var49 = var31 + 0.5 - 0.0625;
        double var51 = var31 + 0.5 + 0.0625;
        double var53 = var35 + 0.5 - 0.0625;
        double var55 = var35 + 0.5 + 0.0625;
        boolean var57 = var1.shouldConnectTo(this.world.getBlock(var2.north()));
        boolean var58 = var1.shouldConnectTo(this.world.getBlock(var2.south()));
        boolean var59 = var1.shouldConnectTo(this.world.getBlock(var2.west()));
        boolean var60 = var1.shouldConnectTo(this.world.getBlock(var2.east()));
        boolean var61 = var1.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var62 = var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        double var63 = 0.01;
        double var65 = 0.005;
        if ((!var59 || !var60) && (var59 || var60 || var57 || var58)) {
            if (var59) {
                var4.vertex(var37, var33 + 1.0, var45, var70, var17);
                var4.vertex(var37, var33 + 0.0, var45, var70, var19);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 1.0, var45, var70, var17);
                var4.vertex(var39, var33 + 0.0, var45, var70, var19);
                var4.vertex(var37, var33 + 0.0, var45, var13, var19);
                var4.vertex(var37, var33 + 1.0, var45, var13, var17);
                if (!var58 && !var57) {
                    var4.vertex(var39, var33 + 1.0, var55, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var55, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var53, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var53, var23, var25);
                    var4.vertex(var39, var33 + 1.0, var53, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var53, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var55, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.west().up())) {
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.west().down())) {
                    var4.vertex(var37, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                }
            } else if (var60) {
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var41, var33 + 0.0, var45, var15, var19);
                var4.vertex(var41, var33 + 1.0, var45, var15, var17);
                var4.vertex(var41, var33 + 1.0, var45, var13, var17);
                var4.vertex(var41, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 0.0, var45, var15, var19);
                var4.vertex(var39, var33 + 1.0, var45, var15, var17);
                if (!var58 && !var57) {
                    var4.vertex(var39, var33 + 1.0, var53, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var53, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0, var55, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var55, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var53, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var53, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.east().up())) {
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.east().down())) {
                    var4.vertex(var39, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        } else {
            var4.vertex(var37, var33 + 1.0, var45, var70, var17);
            var4.vertex(var37, var33 + 0.0, var45, var70, var19);
            var4.vertex(var41, var33 + 0.0, var45, var15, var19);
            var4.vertex(var41, var33 + 1.0, var45, var15, var17);
            var4.vertex(var41, var33 + 1.0, var45, var70, var17);
            var4.vertex(var41, var33 + 0.0, var45, var70, var19);
            var4.vertex(var37, var33 + 0.0, var45, var15, var19);
            var4.vertex(var37, var33 + 1.0, var45, var15, var17);
            if (var61) {
                var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.world.isAir(var2.west().up())) {
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var33 < var3 - 1 && this.world.isAir(var2.east().up())) {
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }
            }

            if (var62) {
                var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                var4.vertex(var41, var33 - 0.01, var55, var23, var29);
                var4.vertex(var37, var33 - 0.01, var55, var23, var25);
                var4.vertex(var37, var33 - 0.01, var53, var21, var25);
                var4.vertex(var41, var33 - 0.01, var53, var21, var29);
            } else {
                if (var33 > 1.0 && this.world.isAir(var2.west().down())) {
                    var4.vertex(var37, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                }

                if (var33 > 1.0 && this.world.isAir(var2.east().down())) {
                    var4.vertex(var39, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        }

        if ((!var57 || !var58) && (var59 || var60 || var57 || var58)) {
            if (var57) {
                var4.vertex(var39, var33 + 1.0, var43, var70, var17);
                var4.vertex(var39, var33 + 0.0, var43, var70, var19);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 1.0, var45, var70, var17);
                var4.vertex(var39, var33 + 0.0, var45, var70, var19);
                var4.vertex(var39, var33 + 0.0, var43, var13, var19);
                var4.vertex(var39, var33 + 1.0, var43, var13, var17);
                if (!var60 && !var59) {
                    var4.vertex(var49, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var49, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var51, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0, var45, var23, var25);
                    var4.vertex(var51, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var51, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var49, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var49, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.north().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.north().down())) {
                    var4.vertex(var49, var33 - 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var25);
                }
            } else if (var58) {
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 0.0, var47, var15, var19);
                var4.vertex(var39, var33 + 1.0, var47, var15, var17);
                var4.vertex(var39, var33 + 1.0, var47, var13, var17);
                var4.vertex(var39, var33 + 0.0, var47, var13, var19);
                var4.vertex(var39, var33 + 0.0, var45, var15, var19);
                var4.vertex(var39, var33 + 1.0, var45, var15, var17);
                if (!var60 && !var59) {
                    var4.vertex(var51, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var51, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var49, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var49, var33 + 1.0, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var49, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var51, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.south().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.south().down())) {
                    var4.vertex(var49, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        } else {
            var4.vertex(var39, var33 + 1.0, var47, var70, var17);
            var4.vertex(var39, var33 + 0.0, var47, var70, var19);
            var4.vertex(var39, var33 + 0.0, var43, var15, var19);
            var4.vertex(var39, var33 + 1.0, var43, var15, var17);
            var4.vertex(var39, var33 + 1.0, var43, var70, var17);
            var4.vertex(var39, var33 + 0.0, var43, var70, var19);
            var4.vertex(var39, var33 + 0.0, var47, var15, var19);
            var4.vertex(var39, var33 + 1.0, var47, var15, var17);
            if (var61) {
                var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var43, var23, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var43, var21, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var43, var23, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var43, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.world.isAir(var2.north().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var33 < var3 - 1 && this.world.isAir(var2.south().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }
            }

            if (var62) {
                var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                var4.vertex(var51, var33 - 0.005, var43, var23, var25);
                var4.vertex(var49, var33 - 0.005, var43, var21, var25);
                var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                var4.vertex(var51, var33 - 0.005, var43, var23, var29);
                var4.vertex(var51, var33 - 0.005, var47, var23, var25);
                var4.vertex(var49, var33 - 0.005, var47, var21, var25);
                var4.vertex(var49, var33 - 0.005, var43, var21, var29);
            } else {
                if (var33 > 1.0 && this.world.isAir(var2.north().down())) {
                    var4.vertex(var49, var33 - 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var25);
                }

                if (var33 > 1.0 && this.world.isAir(var2.south().down())) {
                    var4.vertex(var49, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        }

        return true;
    }
}


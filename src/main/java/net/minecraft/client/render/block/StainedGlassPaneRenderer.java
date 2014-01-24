package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class StainedGlassPaneRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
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
        boolean var71 = var1 instanceof StainedGlassPaneBlock;
        Sprite var69;
        Sprite var70;
        if (this.hasForcedSprite()) {
            var69 = this.forcedSprite;
            var70 = this.forcedSprite;
        } else {
            int var12 = this.world.getBlockMetadata(var2);
            var69 = this.getSprite(var1, Direction.DOWN, var12);
            var70 = var71 ? ((StainedGlassPaneBlock)var1).getTopSprite(var12) : ((PaneBlock)var1).getTopSprite();
        }

        double var72 = var69.getUMin();
        double var14 = var69.getU(7.0);
        double var16 = var69.getU(9.0);
        double var18 = var69.getUMax();
        double var20 = var69.getVMin();
        double var22 = var69.getVMax();
        double var24 = var70.getU(7.0);
        double var26 = var70.getU(9.0);
        double var28 = var70.getVMin();
        double var30 = var70.getVMax();
        double var32 = var70.getV(7.0);
        double var34 = var70.getV(9.0);
        double var36 = var2.getX();
        double var38 = var2.getY();
        double var40 = var2.getZ();
        double var42 = var36;
        double var44 = var36 + 1.0;
        double var46 = var40;
        double var48 = var40 + 1.0;
        double var50 = var36 + 0.5 - 0.0625;
        double var52 = var36 + 0.5 + 0.0625;
        double var54 = var40 + 0.5 - 0.0625;
        double var56 = var40 + 0.5 + 0.0625;
        boolean var58 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.north()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.north()));
        boolean var59 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.south()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.south()));
        boolean var60 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.west()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.west()));
        boolean var61 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.east()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.east()));
        double var62 = 0.001;
        double var64 = 0.999;
        double var66 = 0.001;
        boolean var68 = !var58 && !var59 && !var60 && !var61;
        if (!var60 && !var68) {
            if (!var58 && !var59) {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
            }
        } else if (var60 && var61) {
            if (!var58) {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
            }

            if (!var59) {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            }

            var4.vertex(var42, var38 + 0.999, var56, var26, var28);
            var4.vertex(var44, var38 + 0.999, var56, var26, var30);
            var4.vertex(var44, var38 + 0.999, var54, var24, var30);
            var4.vertex(var42, var38 + 0.999, var54, var24, var28);
            var4.vertex(var44, var38 + 0.001, var56, var24, var30);
            var4.vertex(var42, var38 + 0.001, var56, var24, var28);
            var4.vertex(var42, var38 + 0.001, var54, var26, var28);
            var4.vertex(var44, var38 + 0.001, var54, var26, var30);
        } else {
            if (!var58 && !var68) {
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            }

            if (!var59 && !var68) {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            } else {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
            }

            var4.vertex(var42, var38 + 0.999, var56, var26, var28);
            var4.vertex(var50, var38 + 0.999, var56, var26, var32);
            var4.vertex(var50, var38 + 0.999, var54, var24, var32);
            var4.vertex(var42, var38 + 0.999, var54, var24, var28);
            var4.vertex(var50, var38 + 0.001, var56, var24, var32);
            var4.vertex(var42, var38 + 0.001, var56, var24, var28);
            var4.vertex(var42, var38 + 0.001, var54, var26, var28);
            var4.vertex(var50, var38 + 0.001, var54, var26, var32);
        }

        if ((var61 || var68) && !var60) {
            if (!var59 && !var68) {
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            }

            if (!var58 && !var68) {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            } else {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var56, var26, var34);
            var4.vertex(var44, var38 + 0.999, var56, var26, var28);
            var4.vertex(var44, var38 + 0.999, var54, var24, var28);
            var4.vertex(var52, var38 + 0.999, var54, var24, var34);
            var4.vertex(var44, var38 + 0.001, var56, var24, var30);
            var4.vertex(var52, var38 + 0.001, var56, var24, var34);
            var4.vertex(var52, var38 + 0.001, var54, var26, var34);
            var4.vertex(var44, var38 + 0.001, var54, var26, var30);
        } else if (!var61 && !var58 && !var59) {
            var4.vertex(var52, var38 + 0.999, var56, var14, var20);
            var4.vertex(var52, var38 + 0.001, var56, var14, var22);
            var4.vertex(var52, var38 + 0.001, var54, var16, var22);
            var4.vertex(var52, var38 + 0.999, var54, var16, var20);
        }

        if (!var58 && !var68) {
            if (!var61 && !var60) {
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            }
        } else if (var58 && var59) {
            if (!var60) {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61) {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var46, var26, var28);
            var4.vertex(var50, var38 + 0.999, var46, var24, var28);
            var4.vertex(var50, var38 + 0.999, var48, var24, var30);
            var4.vertex(var52, var38 + 0.999, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var46, var24, var28);
            var4.vertex(var52, var38 + 0.001, var46, var26, var28);
            var4.vertex(var52, var38 + 0.001, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var48, var24, var30);
        } else {
            if (!var60 && !var68) {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            }

            if (!var61 && !var68) {
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            }

            var4.vertex(var52, var38 + 0.999, var46, var26, var28);
            var4.vertex(var50, var38 + 0.999, var46, var24, var28);
            var4.vertex(var50, var38 + 0.999, var54, var24, var32);
            var4.vertex(var52, var38 + 0.999, var54, var26, var32);
            var4.vertex(var50, var38 + 0.001, var46, var24, var28);
            var4.vertex(var52, var38 + 0.001, var46, var26, var28);
            var4.vertex(var52, var38 + 0.001, var54, var26, var32);
            var4.vertex(var50, var38 + 0.001, var54, var24, var32);
        }

        if ((var59 || var68) && !var58) {
            if (!var60 && !var68) {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61 && !var68) {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var56, var26, var34);
            var4.vertex(var50, var38 + 0.999, var56, var24, var34);
            var4.vertex(var50, var38 + 0.999, var48, var24, var30);
            var4.vertex(var52, var38 + 0.999, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var56, var24, var34);
            var4.vertex(var52, var38 + 0.001, var56, var26, var34);
            var4.vertex(var52, var38 + 0.001, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var48, var24, var30);
        } else if (!var59 && !var61 && !var60) {
            var4.vertex(var50, var38 + 0.999, var56, var14, var20);
            var4.vertex(var50, var38 + 0.001, var56, var14, var22);
            var4.vertex(var52, var38 + 0.001, var56, var16, var22);
            var4.vertex(var52, var38 + 0.999, var56, var16, var20);
        }

        var4.vertex(var52, var38 + 0.999, var54, var26, var32);
        var4.vertex(var50, var38 + 0.999, var54, var24, var32);
        var4.vertex(var50, var38 + 0.999, var56, var24, var34);
        var4.vertex(var52, var38 + 0.999, var56, var26, var34);
        var4.vertex(var50, var38 + 0.001, var54, var24, var32);
        var4.vertex(var52, var38 + 0.001, var54, var26, var32);
        var4.vertex(var52, var38 + 0.001, var56, var26, var34);
        var4.vertex(var50, var38 + 0.001, var56, var24, var34);
        if (var68) {
            var4.vertex(var42, var38 + 0.999, var54, var14, var20);
            var4.vertex(var42, var38 + 0.001, var54, var14, var22);
            var4.vertex(var42, var38 + 0.001, var56, var16, var22);
            var4.vertex(var42, var38 + 0.999, var56, var16, var20);
            var4.vertex(var44, var38 + 0.999, var56, var14, var20);
            var4.vertex(var44, var38 + 0.001, var56, var14, var22);
            var4.vertex(var44, var38 + 0.001, var54, var16, var22);
            var4.vertex(var44, var38 + 0.999, var54, var16, var20);
            var4.vertex(var52, var38 + 0.999, var46, var16, var20);
            var4.vertex(var52, var38 + 0.001, var46, var16, var22);
            var4.vertex(var50, var38 + 0.001, var46, var14, var22);
            var4.vertex(var50, var38 + 0.999, var46, var14, var20);
            var4.vertex(var50, var38 + 0.999, var48, var14, var20);
            var4.vertex(var50, var38 + 0.001, var48, var14, var22);
            var4.vertex(var52, var38 + 0.001, var48, var16, var22);
            var4.vertex(var52, var38 + 0.999, var48, var16, var20);
        }

        return true;
    }
}


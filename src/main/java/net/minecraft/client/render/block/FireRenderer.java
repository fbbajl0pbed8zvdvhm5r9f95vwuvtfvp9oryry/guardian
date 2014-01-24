package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FireBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateFire((FireBlock)var1, var2);
    }

    public boolean tesselateFire(FireBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = var1.get(0);
        Sprite var5 = var1.get(1);
        Sprite var6 = var4;
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        var3.color(1.0F, 1.0F, 1.0F);
        var3.brightness(var1.getLightColor(this.world, var2));
        double var7 = var6.getUMin();
        double var9 = var6.getVMin();
        double var11 = var6.getUMax();
        double var13 = var6.getVMax();
        float var15 = 1.4F;
        int var16 = var2.getX();
        int var17 = var2.getY();
        int var18 = var2.getZ();
        if (!World.hasSolidTop(this.world, var2.down()) && !Blocks.FIRE.isFlammable(this.world, var2.down())) {
            float var66 = 0.2F;
            float var20 = 0.0625F;
            if ((var16 + var17 + var18 & 1) == 1) {
                var6 = var5;
                var7 = var6.getUMin();
                var9 = var6.getVMin();
                var11 = var6.getUMax();
                var13 = var6.getVMax();
            }

            if ((var16 / 2 + var17 / 2 + var18 / 2 & 1) == 1) {
                double var68 = var11;
                var11 = var7;
                var7 = var68;
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.west())) {
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.east())) {
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.north())) {
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.south())) {
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.up())) {
                double var69 = var16 + 0.5 + 0.5;
                double var71 = var16 + 0.5 - 0.5;
                double var73 = var18 + 0.5 + 0.5;
                double var75 = var18 + 0.5 - 0.5;
                double var77 = var16 + 0.5 - 0.5;
                double var79 = var16 + 0.5 + 0.5;
                double var81 = var18 + 0.5 - 0.5;
                double var35 = var18 + 0.5 + 0.5;
                var6 = var4;
                var7 = var6.getUMin();
                var9 = var6.getVMin();
                var11 = var6.getUMax();
                var13 = var6.getVMax();
                var17++;
                var15 = -0.2F;
                if ((var16 + var17 + var18 & 1) == 0) {
                    var3.vertex(var77, var17 + var15, var18 + 0, var11, var9);
                    var3.vertex(var69, var17 + 0, var18 + 0, var11, var13);
                    var3.vertex(var69, var17 + 0, var18 + 1, var7, var13);
                    var3.vertex(var77, var17 + var15, var18 + 1, var7, var9);
                    var6 = var5;
                    var7 = var6.getUMin();
                    var9 = var6.getVMin();
                    var11 = var6.getUMax();
                    var13 = var6.getVMax();
                    var3.vertex(var79, var17 + var15, var18 + 1, var11, var9);
                    var3.vertex(var71, var17 + 0, var18 + 1, var11, var13);
                    var3.vertex(var71, var17 + 0, var18 + 0, var7, var13);
                    var3.vertex(var79, var17 + var15, var18 + 0, var7, var9);
                } else {
                    var3.vertex(var16 + 0, var17 + var15, var35, var11, var9);
                    var3.vertex(var16 + 0, var17 + 0, var75, var11, var13);
                    var3.vertex(var16 + 1, var17 + 0, var75, var7, var13);
                    var3.vertex(var16 + 1, var17 + var15, var35, var7, var9);
                    var6 = var5;
                    var7 = var6.getUMin();
                    var9 = var6.getVMin();
                    var11 = var6.getUMax();
                    var13 = var6.getVMax();
                    var3.vertex(var16 + 1, var17 + var15, var81, var11, var9);
                    var3.vertex(var16 + 1, var17 + 0, var73, var11, var13);
                    var3.vertex(var16 + 0, var17 + 0, var73, var7, var13);
                    var3.vertex(var16 + 0, var17 + var15, var81, var7, var9);
                }
            }
        } else {
            double var19 = var16 + 0.5 + 0.2;
            double var21 = var16 + 0.5 - 0.2;
            double var23 = var18 + 0.5 + 0.2;
            double var25 = var18 + 0.5 - 0.2;
            double var27 = var16 + 0.5 - 0.3;
            double var29 = var16 + 0.5 + 0.3;
            double var31 = var18 + 0.5 - 0.3;
            double var33 = var18 + 0.5 + 0.3;
            var3.vertex(var27, var17 + var15, var18 + 1, var11, var9);
            var3.vertex(var19, var17 + 0, var18 + 1, var11, var13);
            var3.vertex(var19, var17 + 0, var18 + 0, var7, var13);
            var3.vertex(var27, var17 + var15, var18 + 0, var7, var9);
            var3.vertex(var29, var17 + var15, var18 + 0, var11, var9);
            var3.vertex(var21, var17 + 0, var18 + 0, var11, var13);
            var3.vertex(var21, var17 + 0, var18 + 1, var7, var13);
            var3.vertex(var29, var17 + var15, var18 + 1, var7, var9);
            var6 = var5;
            var7 = var6.getUMin();
            var9 = var6.getVMin();
            var11 = var6.getUMax();
            var13 = var6.getVMax();
            var3.vertex(var16 + 1, var17 + var15, var33, var11, var9);
            var3.vertex(var16 + 1, var17 + 0, var25, var11, var13);
            var3.vertex(var16 + 0, var17 + 0, var25, var7, var13);
            var3.vertex(var16 + 0, var17 + var15, var33, var7, var9);
            var3.vertex(var16 + 0, var17 + var15, var31, var11, var9);
            var3.vertex(var16 + 0, var17 + 0, var23, var11, var13);
            var3.vertex(var16 + 1, var17 + 0, var23, var7, var13);
            var3.vertex(var16 + 1, var17 + var15, var31, var7, var9);
            var19 = var16 + 0.5 - 0.5;
            var21 = var16 + 0.5 + 0.5;
            var23 = var18 + 0.5 - 0.5;
            var25 = var18 + 0.5 + 0.5;
            var27 = var16 + 0.5 - 0.4;
            var29 = var16 + 0.5 + 0.4;
            var31 = var18 + 0.5 - 0.4;
            var33 = var18 + 0.5 + 0.4;
            var3.vertex(var27, var17 + var15, var18 + 0, var7, var9);
            var3.vertex(var19, var17 + 0, var18 + 0, var7, var13);
            var3.vertex(var19, var17 + 0, var18 + 1, var11, var13);
            var3.vertex(var27, var17 + var15, var18 + 1, var11, var9);
            var3.vertex(var29, var17 + var15, var18 + 1, var7, var9);
            var3.vertex(var21, var17 + 0, var18 + 1, var7, var13);
            var3.vertex(var21, var17 + 0, var18 + 0, var11, var13);
            var3.vertex(var29, var17 + var15, var18 + 0, var11, var9);
            var6 = var4;
            var7 = var6.getUMin();
            var9 = var6.getVMin();
            var11 = var6.getUMax();
            var13 = var6.getVMax();
            var3.vertex(var16 + 0, var17 + var15, var33, var7, var9);
            var3.vertex(var16 + 0, var17 + 0, var25, var7, var13);
            var3.vertex(var16 + 1, var17 + 0, var25, var11, var13);
            var3.vertex(var16 + 1, var17 + var15, var33, var11, var9);
            var3.vertex(var16 + 1, var17 + var15, var31, var7, var9);
            var3.vertex(var16 + 1, var17 + 0, var23, var7, var13);
            var3.vertex(var16 + 0, var17 + 0, var23, var11, var13);
            var3.vertex(var16 + 0, var17 + var15, var31, var11, var9);
        }

        return true;
    }
}


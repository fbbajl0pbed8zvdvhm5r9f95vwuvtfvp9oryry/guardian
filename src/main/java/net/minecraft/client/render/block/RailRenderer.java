package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class RailRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateRail((AbstractRailBlock)var1, var2);
    }

    public boolean tesselateRail(AbstractRailBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Sprite var5 = this.getSprite(var1, Direction.DOWN, var4);
        if (this.hasForcedSprite()) {
            var5 = this.forcedSprite;
        }

        if (var1.isAlwaysStraight()) {
            var4 &= 7;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var6 = var5.getUMin();
        double var8 = var5.getVMin();
        double var10 = var5.getUMax();
        double var12 = var5.getVMax();
        double var14 = 0.0625;
        double var16 = var2.getX();
        double var18 = var2.getY();
        double var20 = var2.getZ();
        double var22 = var16 + 1.0;
        double var24 = var16 + 1.0;
        double var26 = var16 + 0.0;
        double var28 = var16 + 0.0;
        double var30 = var20 + 0.0;
        double var32 = var20 + 1.0;
        double var34 = var20 + 1.0;
        double var36 = var20 + 0.0;
        double var38 = var18 + var14;
        double var40 = var18 + var14;
        double var42 = var18 + var14;
        double var44 = var18 + var14;
        if (var4 == 1 || var4 == 2 || var4 == 3 || var4 == 7) {
            var22 = var28 = var16 + 1.0;
            var24 = var26 = var16 + 0.0;
            var30 = var32 = var20 + 1.0;
            var34 = var36 = var20 + 0.0;
        } else if (var4 == 8) {
            var22 = var24 = var16 + 0.0;
            var26 = var28 = var16 + 1.0;
            var30 = var36 = var20 + 1.0;
            var32 = var34 = var20 + 0.0;
        } else if (var4 == 9) {
            var22 = var28 = var16 + 0.0;
            var24 = var26 = var16 + 1.0;
            var30 = var32 = var20 + 0.0;
            var34 = var36 = var20 + 1.0;
        }

        if (var4 == 2 || var4 == 4) {
            var38++;
            var44++;
        } else if (var4 == 3 || var4 == 5) {
            var40++;
            var42++;
        }

        var3.vertex(var22, var38, var30, var10, var8);
        var3.vertex(var24, var40, var32, var10, var12);
        var3.vertex(var26, var42, var34, var6, var12);
        var3.vertex(var28, var44, var36, var6, var8);
        var3.vertex(var28, var44, var36, var6, var8);
        var3.vertex(var26, var42, var34, var6, var12);
        var3.vertex(var24, var40, var32, var10, var12);
        var3.vertex(var22, var38, var30, var10, var8);
        return true;
    }
}


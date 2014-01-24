package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.TripwireBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class TripwireRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateTripwire((TripwireBlock)var1, var2);
    }

    public boolean tesselateTripwire(TripwireBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        int var5 = this.world.getBlockMetadata(var2);
        boolean var6 = (var5 & 4) == 4;
        boolean var7 = (var5 & 2) == 2;
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var8 = var4.getUMin();
        double var10 = var4.getV(var6 ? 2.0 : 0.0);
        double var12 = var4.getUMax();
        double var14 = var4.getV(var6 ? 4.0 : 2.0);
        double var16 = (var7 ? 3.5F : 1.5F) / 16.0;
        boolean var18 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.WEST);
        boolean var19 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.EAST);
        boolean var20 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.NORTH);
        boolean var21 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.SOUTH);
        float var22 = 0.03125F;
        float var23 = 0.5F - var22 / 2.0F;
        float var24 = var23 + var22;
        double var25 = var2.getX();
        double var27 = var2.getY();
        double var29 = var2.getZ();
        if (!var20 && !var19 && !var21 && !var18) {
            var20 = true;
            var21 = true;
        }

        if (var20) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
        }

        if (var20 || var21 && !var19 && !var18) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
        }

        if (var21 || var20 && !var19 && !var18) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
        }

        if (var21) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
        }

        if (var18) {
            var3.vertex(var25, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var18 || var19 && !var20 && !var21) {
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19 || var18 && !var20 && !var21) {
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19) {
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
        }

        return true;
    }
}


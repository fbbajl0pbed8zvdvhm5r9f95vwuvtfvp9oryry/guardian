package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class RedstoneWireRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateRedstoneWire((RedstoneWireBlock)var1, var2);
    }

    public boolean tesselateRedstoneWire(RedstoneWireBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Sprite var5 = RedstoneWireBlock.getSprite("cross");
        Sprite var6 = RedstoneWireBlock.getSprite("line");
        Sprite var7 = RedstoneWireBlock.getSprite("cross_overlay");
        Sprite var8 = RedstoneWireBlock.getSprite("line_overlay");
        var3.brightness(var1.getLightColor(this.world, var2));
        float var9 = var4 / 15.0F;
        float var10 = var9 * 0.6F + 0.4F;
        if (var4 == 0) {
            var10 = 0.3F;
        }

        float var11 = var9 * var9 * 0.7F - 0.5F;
        float var12 = var9 * var9 * 0.6F - 0.7F;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var12 < 0.0F) {
            var12 = 0.0F;
        }

        var3.color(var10, var11, var12);
        double var13 = 0.015625;
        double var15 = 0.015625;
        BlockPos var17 = var2.west();
        BlockPos var18 = var2.east();
        BlockPos var19 = var2.north();
        BlockPos var20 = var2.south();
        boolean var21 = RedstoneWireBlock.shouldConnectTo(this.world, var17, Direction.WEST)
            || !this.world.getBlock(var17).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var17.down());
        boolean var22 = RedstoneWireBlock.shouldConnectTo(this.world, var18, Direction.EAST)
            || !this.world.getBlock(var18).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var18.down());
        boolean var23 = RedstoneWireBlock.shouldConnectTo(this.world, var19, Direction.NORTH)
            || !this.world.getBlock(var19).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var19.down());
        boolean var24 = RedstoneWireBlock.shouldConnectTo(this.world, var20, Direction.SOUTH)
            || !this.world.getBlock(var20).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var20.down());
        if (!this.world.getBlock(var2.up()).blocksAmbientLight()) {
            if (this.world.getBlock(var17).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var17.up())) {
                var21 = true;
            }

            if (this.world.getBlock(var18).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var18.up())) {
                var22 = true;
            }

            if (this.world.getBlock(var19).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var19.up())) {
                var23 = true;
            }

            if (this.world.getBlock(var20).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var20.up())) {
                var24 = true;
            }
        }

        float var25 = var2.getX();
        float var26 = var2.getY();
        float var27 = var2.getZ();
        float var28 = var25 + 0.0F;
        float var29 = var25 + 1.0F;
        float var30 = var27 + 0.0F;
        float var31 = var27 + 1.0F;
        byte var32 = 0;
        if ((var21 || var22) && !var23 && !var24) {
            var32 = 1;
        }

        if ((var23 || var24) && !var22 && !var21) {
            var32 = 2;
        }

        if (var32 == 0) {
            byte var33 = 0;
            byte var34 = 0;
            byte var35 = 16;
            byte var36 = 16;
            byte var37 = 5;
            if (!var21) {
                var28 += 0.3125F;
            }

            if (!var21) {
                var33 += 5;
            }

            if (!var22) {
                var29 -= 0.3125F;
            }

            if (!var22) {
                var35 -= 5;
            }

            if (!var23) {
                var30 += 0.3125F;
            }

            if (!var23) {
                var34 += 5;
            }

            if (!var24) {
                var31 -= 0.3125F;
            }

            if (!var24) {
                var36 -= 5;
            }

            var3.vertex(var29, var26 + 0.015625, var31, var5.getU(var35), var5.getV(var36));
            var3.vertex(var29, var26 + 0.015625, var30, var5.getU(var35), var5.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var30, var5.getU(var33), var5.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var31, var5.getU(var33), var5.getV(var36));
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var7.getU(var35), var7.getV(var36));
            var3.vertex(var29, var26 + 0.015625, var30, var7.getU(var35), var7.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var30, var7.getU(var33), var7.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var31, var7.getU(var33), var7.getV(var36));
        } else if (var32 == 1) {
            var3.vertex(var29, var26 + 0.015625, var31, var6.getUMax(), var6.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var6.getUMax(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var30, var6.getUMin(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var6.getUMin(), var6.getVMax());
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var8.getUMax(), var8.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var8.getUMax(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var30, var8.getUMin(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var8.getUMin(), var8.getVMax());
        } else {
            var3.vertex(var29, var26 + 0.015625, var31, var6.getUMax(), var6.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var6.getUMin(), var6.getVMax());
            var3.vertex(var28, var26 + 0.015625, var30, var6.getUMin(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var6.getUMax(), var6.getVMin());
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var8.getUMax(), var8.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var8.getUMin(), var8.getVMax());
            var3.vertex(var28, var26 + 0.015625, var30, var8.getUMin(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var8.getUMax(), var8.getVMin());
        }

        if (!this.world.getBlock(var2.up()).blocksAmbientLight()) {
            float var38 = 0.021875F;
            if (this.world.getBlock(var17).blocksAmbientLight() && this.world.getBlock(var17.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var6.getUMin(), var6.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.getUMax(), var6.getVMax());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var8.getUMin(), var8.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.getUMax(), var8.getVMax());
            }

            if (this.world.getBlock(var18).blocksAmbientLight() && this.world.getBlock(var18.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.getUMax(), var6.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var6.getUMin(), var6.getVMin());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.getUMax(), var8.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var8.getUMin(), var8.getVMin());
            }

            if (this.world.getBlock(var19).blocksAmbientLight() && this.world.getBlock(var19.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.getUMax(), var6.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var6.getUMin(), var6.getVMin());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.getUMax(), var8.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var8.getUMin(), var8.getVMin());
            }

            if (this.world.getBlock(var20).blocksAmbientLight() && this.world.getBlock(var20.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.getUMin(), var6.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.getUMax(), var6.getVMax());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.getUMin(), var8.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.getUMax(), var8.getVMax());
            }
        }

        return true;
    }
}


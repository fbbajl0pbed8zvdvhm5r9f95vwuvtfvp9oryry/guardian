package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LiquidRenderer extends BlockRenderer {
    private TextureAtlasSprite[] lavaSprites = new TextureAtlasSprite[2];
    private TextureAtlasSprite[] waterSprites = new TextureAtlasSprite[2];

    public LiquidRenderer() {
        this.reload();
    }

    protected void reload() {
        TextureAtlas var1 = this.minecraft.getBlocksAtlas();
        this.lavaSprites[0] = var1.getSprite("minecraft:blocks/lava_still");
        this.lavaSprites[1] = var1.getSprite("minecraft:blocks/lava_flow");
        this.waterSprites[0] = var1.getSprite("minecraft:blocks/water_still");
        this.waterSprites[1] = var1.getSprite("minecraft:blocks/water_flow");
    }

    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        return this.tesselateInWorld((LiquidBlock)var1, var2);
    }

    @Override
    public boolean tesselateBlock(Block var1, BlockPos var2) {
        return this.tesselateInWorld((LiquidBlock)var1, var2);
    }

    public boolean tesselateInWorld(LiquidBlock var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        TextureAtlasSprite[] var3 = var1.getMaterial() == Material.LAVA ? this.lavaSprites : this.waterSprites;
        Tesselator var4 = Tesselator.INSTANCE;
        int var5 = var1.getColor(this.world, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        boolean var9 = var1.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var10 = var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        boolean[] var11 = new boolean[]{
            var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH),
            var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH),
            var1.shouldRenderFace(this.world, var2.west(), Direction.WEST),
            var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)
        };
        if (!var9 && !var10 && !var11[0] && !var11[1] && !var11[2] && !var11[3]) {
            return false;
        }

        boolean var12 = false;
        float var13 = 0.5F;
        float var14 = 1.0F;
        float var15 = 0.8F;
        float var16 = 0.6F;
        double var17 = 0.0;
        double var19 = 1.0;
        Material var21 = var1.getMaterial();
        double var22 = this.getLiquidHeight(var2, var21);
        double var24 = this.getLiquidHeight(var2.south(), var21);
        double var26 = this.getLiquidHeight(var2.east().south(), var21);
        double var28 = this.getLiquidHeight(var2.east(), var21);
        double var30 = var2.getX();
        double var32 = var2.getY();
        double var34 = var2.getZ();
        double var36 = 0.001F;
        if (var9) {
            var12 = true;
            TextureAtlasSprite var38 = var3[0];
            float var39 = (float)LiquidBlock.getFlowAngle(this.world, var2, var21);
            if (var39 > -999.0F) {
                var38 = var3[1];
            }

            var22 -= var36;
            var24 -= var36;
            var26 -= var36;
            var28 -= var36;
            double var40;
            double var42;
            double var44;
            double var46;
            double var48;
            double var50;
            double var52;
            double var54;
            if (var39 < -999.0F) {
                var40 = var38.getU(0.0);
                var48 = var38.getV(0.0);
                var42 = var40;
                var50 = var38.getV(16.0);
                var44 = var38.getU(16.0);
                var52 = var50;
                var46 = var44;
                var54 = var48;
            } else {
                float var56 = MathHelper.sin(var39) * 0.25F;
                float var57 = MathHelper.cos(var39) * 0.25F;
                float var58 = 8.0F;
                var40 = var38.getU(8.0F + (-var57 - var56) * 16.0F);
                var48 = var38.getV(8.0F + (-var57 + var56) * 16.0F);
                var42 = var38.getU(8.0F + (-var57 + var56) * 16.0F);
                var50 = var38.getV(8.0F + (var57 + var56) * 16.0F);
                var44 = var38.getU(8.0F + (var57 + var56) * 16.0F);
                var52 = var38.getV(8.0F + (var57 - var56) * 16.0F);
                var46 = var38.getU(8.0F + (var57 - var56) * 16.0F);
                var54 = var38.getV(8.0F + (-var57 - var56) * 16.0F);
            }

            var4.brightness(var1.getLightColor(this.world, var2));
            var4.color(var14 * var6, var14 * var7, var14 * var8);
            var4.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var4.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
            var4.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var4.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var4.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var4.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var4.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var4.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
        }

        if (var10) {
            var4.brightness(var1.getLightColor(this.world, var2.down()));
            var4.color(var13, var13, var13);
            float var62 = var3[0].getUMin();
            float var64 = var3[0].getUMax();
            float var41 = var3[0].getVMin();
            float var67 = var3[0].getVMax();
            var4.vertex(
                var30 + this.faceShape[Direction.WEST.getId()],
                var32 + this.faceShape[Direction.DOWN.getId()],
                var34 + this.faceShape[Direction.SOUTH.getId()],
                var62,
                var67
            );
            var4.vertex(
                var30 + this.faceShape[Direction.WEST.getId()],
                var32 + this.faceShape[Direction.DOWN.getId()],
                var34 + this.faceShape[Direction.NORTH.getId()],
                var62,
                var41
            );
            var4.vertex(
                var30 + this.faceShape[Direction.EAST.getId()],
                var32 + this.faceShape[Direction.DOWN.getId()],
                var34 + this.faceShape[Direction.NORTH.getId()],
                var64,
                var41
            );
            var4.vertex(
                var30 + this.faceShape[Direction.EAST.getId()],
                var32 + this.faceShape[Direction.DOWN.getId()],
                var34 + this.faceShape[Direction.SOUTH.getId()],
                var64,
                var67
            );
            var12 = true;
        }

        for (int var63 = 0; var63 < 4; var63++) {
            int var65 = 0;
            int var66 = 0;
            if (var63 == 0) {
                var66--;
            }

            if (var63 == 1) {
                var66++;
            }

            if (var63 == 2) {
                var65--;
            }

            if (var63 == 3) {
                var65++;
            }

            BlockPos var68 = var2.add(var65, 0, var66);
            TextureAtlasSprite var61 = var3[1];
            if (var11[var63]) {
                double var43;
                double var45;
                double var47;
                double var49;
                double var51;
                double var53;
                if (var63 == 0) {
                    var43 = var22;
                    var45 = var28;
                    var47 = var30;
                    var51 = var30 + 1.0;
                    var49 = var34 + var36;
                    var53 = var34 + var36;
                } else if (var63 == 1) {
                    var43 = var26;
                    var45 = var24;
                    var47 = var30 + 1.0;
                    var51 = var30;
                    var49 = var34 + 1.0 - var36;
                    var53 = var34 + 1.0 - var36;
                } else if (var63 == 2) {
                    var43 = var24;
                    var45 = var22;
                    var47 = var30 + var36;
                    var51 = var30 + var36;
                    var49 = var34 + 1.0;
                    var53 = var34;
                } else {
                    var43 = var28;
                    var45 = var26;
                    var47 = var30 + 1.0 - var36;
                    var51 = var30 + 1.0 - var36;
                    var49 = var34;
                    var53 = var34 + 1.0;
                }

                var12 = true;
                float var55 = var61.getU(0.0);
                float var69 = var61.getU(8.0);
                float var70 = var61.getV((1.0 - var43) * 16.0 * 0.5);
                float var71 = var61.getV((1.0 - var45) * 16.0 * 0.5);
                float var59 = var61.getV(8.0);
                var4.brightness(var1.getLightColor(this.world, var68));
                float var60 = 1.0F;
                var60 *= var63 < 2 ? var15 : var16;
                var4.color(var14 * var60 * var6, var14 * var60 * var7, var14 * var60 * var8);
                var4.vertex(var47, var32 + var43, var49, var55, var70);
                var4.vertex(var51, var32 + var45, var53, var69, var71);
                var4.vertex(var51, var32 + 0.0, var53, var69, var59);
                var4.vertex(var47, var32 + 0.0, var49, var55, var59);
                var4.vertex(var47, var32 + 0.0, var49, var55, var59);
                var4.vertex(var51, var32 + 0.0, var53, var69, var59);
                var4.vertex(var51, var32 + var45, var53, var69, var71);
                var4.vertex(var47, var32 + var43, var49, var55, var70);
            }
        }

        this.minY = var17;
        this.maxY = var19;
        return var12;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
    }

    private float getLiquidHeight(BlockPos var1, Material var2) {
        int var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var1.add(-(var5 & 1), 0, -(var5 >> 1 & 1));
            if (this.world.getBlock(var6.up()).getMaterial() == var2) {
                return 1.0F;
            }

            Material var7 = this.world.getBlock(var6).getMaterial();
            if (var7 == var2) {
                int var8 = this.world.getBlockMetadata(var6);
                if (var8 >= 8 || var8 == 0) {
                    var4 += LiquidBlock.getHeightLoss(var8) * 10.0F;
                    var3 += 10;
                }

                var4 += LiquidBlock.getHeightLoss(var8);
                var3++;
            } else if (!var7.isSolid()) {
                var4++;
                var3++;
            }
        }

        return 1.0F - var4 / var3;
    }
}


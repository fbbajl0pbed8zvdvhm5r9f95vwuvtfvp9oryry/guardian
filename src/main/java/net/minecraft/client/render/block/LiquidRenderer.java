package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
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
    public boolean tesselateInWorld(BlockState var1, BlockPos var2, BufferBuilder var3) {
        return this.tesselateLiquid(var1, var2, var3);
    }

    @Override
    public boolean tesselateBlock(BlockState var1, BlockPos var2, BufferBuilder var3) {
        return this.tesselateLiquid(var1, var2, var3);
    }

    public boolean tesselateLiquid(BlockState var1, BlockPos var2, BufferBuilder var3) {
        LiquidBlock var4 = (LiquidBlock)var1.getBlock();
        var4.updateShape(this.world, var2);
        this.prepare(var4);
        TextureAtlasSprite[] var5 = var4.getMaterial() == Material.LAVA ? this.lavaSprites : this.waterSprites;
        int var6 = var4.getColor(this.world, var2);
        float var7 = (var6 >> 16 & 0xFF) / 255.0F;
        float var8 = (var6 >> 8 & 0xFF) / 255.0F;
        float var9 = (var6 & 0xFF) / 255.0F;
        boolean var10 = var4.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var11 = var4.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        boolean[] var12 = new boolean[]{
            var4.shouldRenderFace(this.world, var2.north(), Direction.NORTH),
            var4.shouldRenderFace(this.world, var2.south(), Direction.SOUTH),
            var4.shouldRenderFace(this.world, var2.west(), Direction.WEST),
            var4.shouldRenderFace(this.world, var2.east(), Direction.EAST)
        };
        if (!var10 && !var11 && !var12[0] && !var12[1] && !var12[2] && !var12[3]) {
            return false;
        }

        boolean var13 = false;
        float var14 = 0.5F;
        float var15 = 1.0F;
        float var16 = 0.8F;
        float var17 = 0.6F;
        double var18 = 0.0;
        double var20 = 1.0;
        Material var22 = var4.getMaterial();
        double var23 = this.getLiquidHeight(var2, var22);
        double var25 = this.getLiquidHeight(var2.south(), var22);
        double var27 = this.getLiquidHeight(var2.east().south(), var22);
        double var29 = this.getLiquidHeight(var2.east(), var22);
        double var31 = var2.getX();
        double var33 = var2.getY();
        double var35 = var2.getZ();
        double var37 = 0.001F;
        if (var10) {
            var13 = true;
            TextureAtlasSprite var39 = var5[0];
            float var40 = (float)LiquidBlock.getFlowAngle(this.world, var2, var22);
            if (var40 > -999.0F) {
                var39 = var5[1];
            }

            var23 -= var37;
            var25 -= var37;
            var27 -= var37;
            var29 -= var37;
            double var41;
            double var43;
            double var45;
            double var47;
            double var49;
            double var51;
            double var53;
            double var55;
            if (var40 < -999.0F) {
                var41 = var39.getU(0.0);
                var49 = var39.getV(0.0);
                var43 = var41;
                var51 = var39.getV(16.0);
                var45 = var39.getU(16.0);
                var53 = var51;
                var47 = var45;
                var55 = var49;
            } else {
                float var57 = MathHelper.sin(var40) * 0.25F;
                float var58 = MathHelper.cos(var40) * 0.25F;
                float var59 = 8.0F;
                var41 = var39.getU(8.0F + (-var58 - var57) * 16.0F);
                var49 = var39.getV(8.0F + (-var58 + var57) * 16.0F);
                var43 = var39.getU(8.0F + (-var58 + var57) * 16.0F);
                var51 = var39.getV(8.0F + (var58 + var57) * 16.0F);
                var45 = var39.getU(8.0F + (var58 + var57) * 16.0F);
                var53 = var39.getV(8.0F + (var58 - var57) * 16.0F);
                var47 = var39.getU(8.0F + (var58 - var57) * 16.0F);
                var55 = var39.getV(8.0F + (-var58 - var57) * 16.0F);
            }

            var3.brightness(var4.getLightColor(this.world, var2));
            var3.color(var15 * var7, var15 * var8, var15 * var9);
            var3.vertex(var31 + 0.0, var33 + var23, var35 + 0.0, var41, var49);
            var3.vertex(var31 + 0.0, var33 + var25, var35 + 1.0, var43, var51);
            var3.vertex(var31 + 1.0, var33 + var27, var35 + 1.0, var45, var53);
            var3.vertex(var31 + 1.0, var33 + var29, var35 + 0.0, var47, var55);
            var3.vertex(var31 + 0.0, var33 + var23, var35 + 0.0, var41, var49);
            var3.vertex(var31 + 1.0, var33 + var29, var35 + 0.0, var47, var55);
            var3.vertex(var31 + 1.0, var33 + var27, var35 + 1.0, var45, var53);
            var3.vertex(var31 + 0.0, var33 + var25, var35 + 1.0, var43, var51);
        }

        if (var11) {
            var3.brightness(var4.getLightColor(this.world, var2.down()));
            var3.color(var14, var14, var14);
            float var63 = var5[0].getUMin();
            float var65 = var5[0].getUMax();
            float var42 = var5[0].getVMin();
            float var68 = var5[0].getVMax();
            var3.vertex(
                var31 + this.faceShape[Direction.WEST.getId()],
                var33 + this.faceShape[Direction.DOWN.getId()],
                var35 + this.faceShape[Direction.SOUTH.getId()],
                var63,
                var68
            );
            var3.vertex(
                var31 + this.faceShape[Direction.WEST.getId()],
                var33 + this.faceShape[Direction.DOWN.getId()],
                var35 + this.faceShape[Direction.NORTH.getId()],
                var63,
                var42
            );
            var3.vertex(
                var31 + this.faceShape[Direction.EAST.getId()],
                var33 + this.faceShape[Direction.DOWN.getId()],
                var35 + this.faceShape[Direction.NORTH.getId()],
                var65,
                var42
            );
            var3.vertex(
                var31 + this.faceShape[Direction.EAST.getId()],
                var33 + this.faceShape[Direction.DOWN.getId()],
                var35 + this.faceShape[Direction.SOUTH.getId()],
                var65,
                var68
            );
            var13 = true;
        }

        for (int var64 = 0; var64 < 4; var64++) {
            int var66 = 0;
            int var67 = 0;
            if (var64 == 0) {
                var67--;
            }

            if (var64 == 1) {
                var67++;
            }

            if (var64 == 2) {
                var66--;
            }

            if (var64 == 3) {
                var66++;
            }

            BlockPos var69 = var2.add(var66, 0, var67);
            TextureAtlasSprite var62 = var5[1];
            if (var12[var64]) {
                double var44;
                double var46;
                double var48;
                double var50;
                double var52;
                double var54;
                if (var64 == 0) {
                    var44 = var23;
                    var46 = var29;
                    var48 = var31;
                    var52 = var31 + 1.0;
                    var50 = var35 + var37;
                    var54 = var35 + var37;
                } else if (var64 == 1) {
                    var44 = var27;
                    var46 = var25;
                    var48 = var31 + 1.0;
                    var52 = var31;
                    var50 = var35 + 1.0 - var37;
                    var54 = var35 + 1.0 - var37;
                } else if (var64 == 2) {
                    var44 = var25;
                    var46 = var23;
                    var48 = var31 + var37;
                    var52 = var31 + var37;
                    var50 = var35 + 1.0;
                    var54 = var35;
                } else {
                    var44 = var29;
                    var46 = var27;
                    var48 = var31 + 1.0 - var37;
                    var52 = var31 + 1.0 - var37;
                    var50 = var35;
                    var54 = var35 + 1.0;
                }

                var13 = true;
                float var56 = var62.getU(0.0);
                float var70 = var62.getU(8.0);
                float var71 = var62.getV((1.0 - var44) * 16.0 * 0.5);
                float var72 = var62.getV((1.0 - var46) * 16.0 * 0.5);
                float var60 = var62.getV(8.0);
                var3.brightness(var4.getLightColor(this.world, var69));
                float var61 = 1.0F;
                var61 *= var64 < 2 ? var16 : var17;
                var3.color(var15 * var61 * var7, var15 * var61 * var8, var15 * var61 * var9);
                var3.vertex(var48, var33 + var44, var50, var56, var71);
                var3.vertex(var52, var33 + var46, var54, var70, var72);
                var3.vertex(var52, var33 + 0.0, var54, var70, var60);
                var3.vertex(var48, var33 + 0.0, var50, var56, var60);
                var3.vertex(var48, var33 + 0.0, var50, var56, var60);
                var3.vertex(var52, var33 + 0.0, var54, var70, var60);
                var3.vertex(var52, var33 + var46, var54, var70, var72);
                var3.vertex(var48, var33 + var44, var50, var56, var71);
            }
        }

        this.minY = var18;
        this.maxY = var20;
        return var13;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
    }

    private float getLiquidHeight(BlockPos var1, Material var2) {
        int var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var1.add(-(var5 & 1), 0, -(var5 >> 1 & 1));
            if (this.world.getBlockState(var6.up()).getBlock().getMaterial() == var2) {
                return 1.0F;
            }

            BlockState var7 = this.world.getBlockState(var6);
            Material var8 = var7.getBlock().getMaterial();
            if (var8 == var2) {
                int var9 = (Integer)var7.get(LiquidBlock.LEVEL);
                if (var9 >= 8 || var9 == 0) {
                    var4 += LiquidBlock.getHeightLoss(var9) * 10.0F;
                    var3 += 10;
                }

                var4 += LiquidBlock.getHeightLoss(var9);
                var3++;
            } else if (!var8.isSolid()) {
                var4++;
                var3++;
            }
        }

        return 1.0F - var4 / var3;
    }
}


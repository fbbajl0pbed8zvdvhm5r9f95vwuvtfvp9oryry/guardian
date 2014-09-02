package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private Sprite[] lavaSprites = new Sprite[2];
    private Sprite[] waterSprites = new Sprite[2];

    public FluidRenderer() {
        this.onResourceReload();
    }

    protected void onResourceReload() {
        SpriteAtlasTexture var1 = MinecraftClient.getInstance().getSpriteAtlasTexture();
        this.lavaSprites[0] = var1.getSprite("minecraft:blocks/lava_still");
        this.lavaSprites[1] = var1.getSprite("minecraft:blocks/lava_flow");
        this.waterSprites[0] = var1.getSprite("minecraft:blocks/water_still");
        this.waterSprites[1] = var1.getSprite("minecraft:blocks/water_flow");
    }

    public boolean render(BlockView var1, BlockState var2, BlockPos var3, BufferBuilder var4) {
        AbstractFluidBlock var5 = (AbstractFluidBlock)var2.getBlock();
        var5.setBoundingBox(var1, var3);
        Sprite[] var6 = var5.getMaterial() == Material.LAVA ? this.lavaSprites : this.waterSprites;
        int var7 = var5.getBlendColor(var1, var3);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        boolean var11 = var5.isSideInvisible(var1, var3.up(), Direction.UP);
        boolean var12 = var5.isSideInvisible(var1, var3.down(), Direction.DOWN);
        boolean[] var13 = new boolean[]{
            var5.isSideInvisible(var1, var3.north(), Direction.NORTH),
            var5.isSideInvisible(var1, var3.south(), Direction.SOUTH),
            var5.isSideInvisible(var1, var3.west(), Direction.WEST),
            var5.isSideInvisible(var1, var3.east(), Direction.EAST)
        };
        if (!var11 && !var12 && !var13[0] && !var13[1] && !var13[2] && !var13[3]) {
            return false;
        }

        boolean var14 = false;
        float var15 = 0.5F;
        float var16 = 1.0F;
        float var17 = 0.8F;
        float var18 = 0.6F;
        Material var19 = var5.getMaterial();
        float var20 = this.getFluidHeight(var1, var3, var19);
        float var21 = this.getFluidHeight(var1, var3.south(), var19);
        float var22 = this.getFluidHeight(var1, var3.east().south(), var19);
        float var23 = this.getFluidHeight(var1, var3.east(), var19);
        double var24 = var3.getX();
        double var26 = var3.getY();
        double var28 = var3.getZ();
        float var30 = 0.001F;
        if (var11) {
            var14 = true;
            Sprite var31 = var6[0];
            float var32 = (float)AbstractFluidBlock.getDirection(var1, var3, var19);
            if (var32 > -999.0F) {
                var31 = var6[1];
            }

            var20 -= var30;
            var21 -= var30;
            var22 -= var30;
            var23 -= var30;
            float var33;
            float var34;
            float var35;
            float var36;
            float var37;
            float var38;
            float var39;
            float var40;
            if (var32 < -999.0F) {
                var33 = var31.getFrameU(0.0);
                var37 = var31.getFrameV(0.0);
                var34 = var33;
                var38 = var31.getFrameV(16.0);
                var35 = var31.getFrameU(16.0);
                var39 = var38;
                var36 = var35;
                var40 = var37;
            } else {
                float var41 = MathHelper.sin(var32) * 0.25F;
                float var42 = MathHelper.cos(var32) * 0.25F;
                float var43 = 8.0F;
                var33 = var31.getFrameU(8.0F + (-var42 - var41) * 16.0F);
                var37 = var31.getFrameV(8.0F + (-var42 + var41) * 16.0F);
                var34 = var31.getFrameU(8.0F + (-var42 + var41) * 16.0F);
                var38 = var31.getFrameV(8.0F + (var42 + var41) * 16.0F);
                var35 = var31.getFrameU(8.0F + (var42 + var41) * 16.0F);
                var39 = var31.getFrameV(8.0F + (var42 - var41) * 16.0F);
                var36 = var31.getFrameU(8.0F + (var42 - var41) * 16.0F);
                var40 = var31.getFrameV(8.0F + (-var42 - var41) * 16.0F);
            }

            var4.method_21804(var5.getBrightness(var1, var3));
            var4.method_21803(var16 * var8, var16 * var9, var16 * var10);
            var4.method_9728(var24 + 0.0, var26 + var20, var28 + 0.0, var33, var37);
            var4.method_9728(var24 + 0.0, var26 + var21, var28 + 1.0, var34, var38);
            var4.method_9728(var24 + 1.0, var26 + var22, var28 + 1.0, var35, var39);
            var4.method_9728(var24 + 1.0, var26 + var23, var28 + 0.0, var36, var40);
            if (var5.shouldDisableCullingSides(var1, var3.up())) {
                var4.method_9728(var24 + 0.0, var26 + var20, var28 + 0.0, var33, var37);
                var4.method_9728(var24 + 1.0, var26 + var23, var28 + 0.0, var36, var40);
                var4.method_9728(var24 + 1.0, var26 + var22, var28 + 1.0, var35, var39);
                var4.method_9728(var24 + 0.0, var26 + var21, var28 + 1.0, var34, var38);
            }
        }

        if (var12) {
            var4.method_21804(var5.getBrightness(var1, var3.down()));
            var4.method_21803(var15, var15, var15);
            float var53 = var6[0].getMinU();
            float var55 = var6[0].getMaxU();
            float var57 = var6[0].getMinV();
            float var59 = var6[0].getMaxV();
            var4.method_9728(var24, var26, var28 + 1.0, var53, var59);
            var4.method_9728(var24, var26, var28, var53, var57);
            var4.method_9728(var24 + 1.0, var26, var28, var55, var57);
            var4.method_9728(var24 + 1.0, var26, var28 + 1.0, var55, var59);
            var14 = true;
        }

        for (int var54 = 0; var54 < 4; var54++) {
            int var56 = 0;
            int var58 = 0;
            if (var54 == 0) {
                var58--;
            }

            if (var54 == 1) {
                var58++;
            }

            if (var54 == 2) {
                var56--;
            }

            if (var54 == 3) {
                var56++;
            }

            BlockPos var60 = var3.add(var56, 0, var58);
            Sprite var52 = var6[1];
            if (var13[var54]) {
                double var44;
                float var61;
                float var62;
                double var63;
                double var64;
                double var65;
                if (var54 == 0) {
                    var61 = var20;
                    var62 = var23;
                    var63 = var24;
                    var65 = var24 + 1.0;
                    var64 = var28 + var30;
                    var44 = var28 + var30;
                } else if (var54 == 1) {
                    var61 = var22;
                    var62 = var21;
                    var63 = var24 + 1.0;
                    var65 = var24;
                    var64 = var28 + 1.0 - var30;
                    var44 = var28 + 1.0 - var30;
                } else if (var54 == 2) {
                    var61 = var21;
                    var62 = var20;
                    var63 = var24 + var30;
                    var65 = var24 + var30;
                    var64 = var28 + 1.0;
                    var44 = var28;
                } else {
                    var61 = var23;
                    var62 = var22;
                    var63 = var24 + 1.0 - var30;
                    var65 = var24 + 1.0 - var30;
                    var64 = var28;
                    var44 = var28 + 1.0;
                }

                var14 = true;
                float var46 = var52.getFrameU(0.0);
                float var47 = var52.getFrameU(8.0);
                float var48 = var52.getFrameV((1.0F - var61) * 16.0F * 0.5F);
                float var49 = var52.getFrameV((1.0F - var62) * 16.0F * 0.5F);
                float var50 = var52.getFrameV(8.0);
                var4.method_21804(var5.getBrightness(var1, var60));
                float var51 = 1.0F;
                var51 *= var54 < 2 ? var17 : var18;
                var4.method_21803(var16 * var51 * var8, var16 * var51 * var9, var16 * var51 * var10);
                var4.method_9728(var63, var26 + var61, var64, var46, var48);
                var4.method_9728(var65, var26 + var62, var44, var47, var49);
                var4.method_9728(var65, var26 + 0.0, var44, var47, var50);
                var4.method_9728(var63, var26 + 0.0, var64, var46, var50);
                var4.method_9728(var63, var26 + 0.0, var64, var46, var50);
                var4.method_9728(var65, var26 + 0.0, var44, var47, var50);
                var4.method_9728(var65, var26 + var62, var44, var47, var49);
                var4.method_9728(var63, var26 + var61, var64, var46, var48);
            }
        }

        return var14;
    }

    private float getFluidHeight(BlockView var1, BlockPos var2, Material var3) {
        int var4 = 0;
        float var5 = 0.0F;

        for (int var6 = 0; var6 < 4; var6++) {
            BlockPos var7 = var2.add(-(var6 & 1), 0, -(var6 >> 1 & 1));
            if (var1.getBlockState(var7.up()).getBlock().getMaterial() == var3) {
                return 1.0F;
            }

            BlockState var8 = var1.getBlockState(var7);
            Material var9 = var8.getBlock().getMaterial();
            if (var9 == var3) {
                int var10 = (Integer)var8.get(AbstractFluidBlock.LEVEL);
                if (var10 >= 8 || var10 == 0) {
                    var5 += AbstractFluidBlock.getHeightPercent(var10) * 10.0F;
                    var4 += 10;
                }

                var5 += AbstractFluidBlock.getHeightPercent(var10);
                var4++;
            } else if (!var9.isSolid()) {
                var5++;
                var4++;
            }
        }

        return 1.0F - var5 / var4;
    }
}


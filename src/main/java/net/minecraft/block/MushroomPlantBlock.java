package net.minecraft.block;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class MushroomPlantBlock extends PlantBlock implements Fertilizable {
    protected MushroomPlantBlock() {
        float var1 = 0.2F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(25) == 0) {
            byte var6 = 4;
            int var7 = 5;

            for (int var8 = var2 - var6; var8 <= var2 + var6; var8++) {
                for (int var9 = var4 - var6; var9 <= var4 + var6; var9++) {
                    for (int var10 = var3 - 1; var10 <= var3 + 1; var10++) {
                        if (var1.getBlock(var8, var10, var9) == this && --var7 <= 0) {
                            return;
                        }
                    }
                }
            }

            int var12 = var2 + var5.nextInt(3) - 1;
            int var13 = var3 + var5.nextInt(2) - var5.nextInt(2);
            int var14 = var4 + var5.nextInt(3) - 1;

            for (int var11 = 0; var11 < 4; var11++) {
                if (var1.isAir(var12, var13, var14) && this.canSurvive(var1, var12, var13, var14)) {
                    var2 = var12;
                    var3 = var13;
                    var4 = var14;
                }

                var12 = var2 + var5.nextInt(3) - 1;
                var13 = var3 + var5.nextInt(2) - var5.nextInt(2);
                var14 = var4 + var5.nextInt(3) - 1;
            }

            if (var1.isAir(var12, var13, var14) && this.canSurvive(var1, var12, var13, var14)) {
                var1.setBlockWithMetadata(var12, var13, var14, this, 0, 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && this.canSurvive(var1, var2, var3, var4);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return isOpaqueCube(var1);
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        if (var3 >= 0 && var3 < 256) {
            Block var5 = var1.getBlock(var2, var3 - 1, var4);
            return var5 == Blocks.MYCELIUM
                || var5 == Blocks.DIRT && var1.getBlockMetadata(var2, var3 - 1, var4) == 2
                || var1.getActualLight(var2, var3, var4) < 13 && this.canBePlacedOn(var5);
        } else {
            return false;
        }
    }

    public boolean grow(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        var1.removeBlock(var2, var3, var4);
        HugeMushroomFeature var7 = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            var7 = new HugeMushroomFeature(0);
        } else if (this == Blocks.RED_MUSHROOM) {
            var7 = new HugeMushroomFeature(1);
        }

        if (var7 != null && var7.place(var1, var5, var2, var3, var4)) {
            return true;
        }

        var1.setBlockWithMetadata(var2, var3, var4, this, var6, 3);
        return false;
    }

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return var2.nextFloat() < 0.4;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        this.grow(var1, var3, var4, var5, var2);
    }
}


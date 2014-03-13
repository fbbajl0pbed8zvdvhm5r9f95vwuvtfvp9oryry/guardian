package net.minecraft.block;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class MushroomPlantBlock extends PlantBlock implements Fertilizable {
    protected MushroomPlantBlock() {
        float var1 = 0.2F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var3.nextInt(25) == 0) {
            byte var4 = 4;
            int var5 = 5;

            for (int var6 = -var4; var6 <= var4; var6++) {
                for (int var7 = -var4; var7 <= var4; var7++) {
                    for (int var8 = -1; var8 <= 1; var8++) {
                        if (var1.getBlock(var2.add(var6, var8, var7)) == this && --var5 <= 0) {
                            return;
                        }
                    }
                }
            }

            BlockPos var9 = var2.add(var3.nextInt(3) - 1, var3.nextInt(2) - var3.nextInt(2), var3.nextInt(3) - 1);

            for (int var10 = 0; var10 < 4; var10++) {
                if (var1.isAir(var9) && this.canSurvive(var1, var9)) {
                    var2 = var9;
                }

                var9 = var2.add(var3.nextInt(3) - 1, var3.nextInt(2) - var3.nextInt(2), var3.nextInt(3) - 1);
            }

            if (var1.isAir(var9) && this.canSurvive(var1, var9)) {
                var1.setBlockWithMetadata(var9, this, 0, 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && this.canSurvive(var1, var2);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1.isOpaque();
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        if (var2.getY() >= 0 && var2.getY() < 256) {
            Block var3 = var1.getBlock(var2.down());
            return var3 == Blocks.MYCELIUM
                || var3 == Blocks.DIRT && var1.getBlockMetadata(var2.down()) == DirtBlock__Variant.PODZOL.getId()
                || var1.getActualLight(var2) < 13 && this.canBePlacedOn(var3);
        } else {
            return false;
        }
    }

    public boolean grow(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        var1.removeBlock(var2);
        HugeMushroomFeature var5 = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            var5 = new HugeMushroomFeature(0);
        } else if (this == Blocks.RED_MUSHROOM) {
            var5 = new HugeMushroomFeature(1);
        }

        if (var5 != null && var5.place(var1, var3, var2)) {
            return true;
        }

        var1.setBlockWithMetadata(var2, this, var4, 3);
        return false;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return var2.nextFloat() < 0.4;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        this.grow(var1, var3, var2);
    }
}


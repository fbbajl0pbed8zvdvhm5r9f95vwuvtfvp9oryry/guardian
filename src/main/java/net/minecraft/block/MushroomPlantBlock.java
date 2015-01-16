package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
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
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var4.nextInt(25) == 0) {
            int var5 = 5;
            byte var6 = 4;

            for (BlockPos var8 : BlockPos.iterateRegionMutable(var2.add(-4, -1, -4), var2.add(4, 1, 4))) {
                if (var1.getBlockState(var8).getBlock() == this && --var5 <= 0) {
                    return;
                }
            }

            BlockPos var9 = var2.add(var4.nextInt(3) - 1, var4.nextInt(2) - var4.nextInt(2), var4.nextInt(3) - 1);

            for (int var10 = 0; var10 < 4; var10++) {
                if (var1.isAir(var9) && this.canSurvive(var1, var9, this.defaultState())) {
                    var2 = var9;
                }

                var9 = var2.add(var4.nextInt(3) - 1, var4.nextInt(2) - var4.nextInt(2), var4.nextInt(3) - 1);
            }

            if (var1.isAir(var9) && this.canSurvive(var1, var9, this.defaultState())) {
                var1.setBlockState(var9, this.defaultState(), 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && this.canSurvive(var1, var2, this.defaultState());
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1.isOpaque();
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        if (var2.getY() >= 0 && var2.getY() < 256) {
            BlockState var4 = var1.getBlockState(var2.down());
            if (var4.getBlock() == Blocks.MYCELIUM) {
                return true;
            } else {
                return var4.getBlock() == Blocks.DIRT && var4.get(DirtBlock.VARIANT) == DirtBlock__Variant.PODZOL
                    ? true
                    : var1.getActualLight(var2) < 13 && this.canBePlacedOn(var4.getBlock());
            }
        } else {
            return false;
        }
    }

    public boolean grow(World var1, BlockPos var2, BlockState var3, Random var4) {
        var1.removeBlock(var2);
        HugeMushroomFeature var5 = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            var5 = new HugeMushroomFeature(Blocks.BROWN_MUSHROOM_BLOCK);
        } else if (this == Blocks.RED_MUSHROOM) {
            var5 = new HugeMushroomFeature(Blocks.RED_MUSHROOM_BLOCK);
        }

        if (var5 != null && var5.place(var1, var4, var2)) {
            return true;
        }

        var1.setBlockState(var2, var3, 3);
        return false;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return var2.nextFloat() < 0.4;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        this.grow(var1, var3, var4, var2);
    }
}


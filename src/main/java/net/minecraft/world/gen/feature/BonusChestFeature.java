package net.minecraft.world.gen.feature;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BonusChestFeature extends Feature {
    private final List lootTable;
    private final int maxItemsToGenerate;

    public BonusChestFeature(List var1, int var2) {
        this.lootTable = var1;
        this.maxItemsToGenerate = var2;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.AIR || var4.getMaterial() == Material.FOLIAGE) && var3.getY() > 1) {
            var3 = var3.down();
        }

        if (var3.getY() < 1) {
            return false;
        }

        var3 = var3.up();

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var3.add(var2.nextInt(4) - var2.nextInt(4), var2.nextInt(3) - var2.nextInt(3), var2.nextInt(4) - var2.nextInt(4));
            if (var1.isAir(var6) && World.isOpaque(var1, var6.down())) {
                var1.setBlockState(var6, Blocks.CHEST.getDefaultState(), 2);
                BlockEntity var7 = var1.getBlockEntity(var6);
                if (var7 instanceof ChestBlockEntity) {
                    WeightedRandomChestContent.fillInventory(var2, this.lootTable, (ChestBlockEntity)var7, this.maxItemsToGenerate);
                }

                BlockPos var8 = var6.east();
                BlockPos var9 = var6.west();
                BlockPos var10 = var6.north();
                BlockPos var11 = var6.south();
                if (var1.isAir(var9) && World.isOpaque(var1, var9.down())) {
                    var1.setBlockState(var9, Blocks.TORCH.getDefaultState(), 2);
                }

                if (var1.isAir(var8) && World.isOpaque(var1, var8.down())) {
                    var1.setBlockState(var8, Blocks.TORCH.getDefaultState(), 2);
                }

                if (var1.isAir(var10) && World.isOpaque(var1, var10.down())) {
                    var1.setBlockState(var10, Blocks.TORCH.getDefaultState(), 2);
                }

                if (var1.isAir(var11) && World.isOpaque(var1, var11.down())) {
                    var1.setBlockState(var11, Blocks.TORCH.getDefaultState(), 2);
                }

                return true;
            }
        }

        return false;
    }
}


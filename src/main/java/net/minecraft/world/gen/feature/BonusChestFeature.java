package net.minecraft.world.gen.feature;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class BonusChestFeature extends Feature {
    private final List lootEntries;
    private final int amountOfLoot;

    public BonusChestFeature(List var1, int var2) {
        this.lootEntries = var1;
        this.amountOfLoot = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.AIR || var4.getMaterial() == Material.LEAVES) && var3.getY() > 1) {
            var3 = var3.down();
        }

        if (var3.getY() < 1) {
            return false;
        }

        var3 = var3.up();

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var3.add(var2.nextInt(4) - var2.nextInt(4), var2.nextInt(3) - var2.nextInt(3), var2.nextInt(4) - var2.nextInt(4));
            if (var1.isAir(var6) && World.hasSolidTop(var1, var6.down())) {
                var1.setBlockState(var6, Blocks.CHEST.defaultState(), 2);
                BlockEntity var7 = var1.getBlockEntity(var6);
                if (var7 instanceof ChestBlockEntity) {
                    LootEntry.addLoot(var2, this.lootEntries, (ChestBlockEntity)var7, this.amountOfLoot);
                }

                BlockPos var8 = var6.east();
                BlockPos var9 = var6.west();
                BlockPos var10 = var6.north();
                BlockPos var11 = var6.south();
                if (var1.isAir(var9) && World.hasSolidTop(var1, var9.down())) {
                    var1.setBlockState(var9, Blocks.TORCH.defaultState(), 2);
                }

                if (var1.isAir(var8) && World.hasSolidTop(var1, var8.down())) {
                    var1.setBlockState(var8, Blocks.TORCH.defaultState(), 2);
                }

                if (var1.isAir(var10) && World.hasSolidTop(var1, var10.down())) {
                    var1.setBlockState(var10, Blocks.TORCH.defaultState(), 2);
                }

                if (var1.isAir(var11) && World.hasSolidTop(var1, var11.down())) {
                    var1.setBlockState(var11, Blocks.TORCH.defaultState(), 2);
                }

                return true;
            }
        }

        return false;
    }
}


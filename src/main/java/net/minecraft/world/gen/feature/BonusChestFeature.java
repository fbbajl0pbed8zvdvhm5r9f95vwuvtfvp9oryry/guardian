package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class BonusChestFeature extends Feature {
    private final LootEntry[] lootEntries;
    private final int amountOfLoot;

    public BonusChestFeature(LootEntry[] var1, int var2) {
        this.lootEntries = var1;
        this.amountOfLoot = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlock(var3)).getMaterial() == Material.AIR || var4.getMaterial() == Material.LEAVES) && var3.getY() > 1) {
            var3 = var3.down();
        }

        if (var3.getY() < 1) {
            return false;
        }

        var3 = var3.up();

        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = var3.getX() + var2.nextInt(4) - var2.nextInt(4);
            int var7 = var3.getY() + var2.nextInt(3) - var2.nextInt(3);
            int var8 = var3.getZ() + var2.nextInt(4) - var2.nextInt(4);
            if (var1.isAir(new BlockPos(var6, var7, var8)) && World.hasSolidTop(var1, new BlockPos(var6, var7 - 1, var8))) {
                var1.setBlockWithMetadata(new BlockPos(var6, var7, var8), Blocks.CHEST, 0, 2);
                ChestBlockEntity var9 = (ChestBlockEntity)var1.getBlockEntity(new BlockPos(var6, var7, var8));
                if (var9 != null) {
                    LootEntry.addLoot(var2, this.lootEntries, var9, this.amountOfLoot);
                }

                if (var1.isAir(new BlockPos(var6 - 1, var7, var8)) && World.hasSolidTop(var1, new BlockPos(var6 - 1, var7 - 1, var8))) {
                    var1.setBlockWithMetadata(new BlockPos(var6 - 1, var7, var8), Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(new BlockPos(var6 + 1, var7, var8)) && World.hasSolidTop(var1, new BlockPos(var6 - 1, var7 - 1, var8))) {
                    var1.setBlockWithMetadata(new BlockPos(var6 + 1, var7, var8), Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(new BlockPos(var6, var7, var8 - 1)) && World.hasSolidTop(var1, new BlockPos(var6 - 1, var7 - 1, var8))) {
                    var1.setBlockWithMetadata(new BlockPos(var6, var7, var8 - 1), Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(new BlockPos(var6, var7, var8 + 1)) && World.hasSolidTop(var1, new BlockPos(var6 - 1, var7 - 1, var8))) {
                    var1.setBlockWithMetadata(new BlockPos(var6, var7, var8 + 1), Blocks.TORCH, 0, 2);
                }

                return true;
            }
        }

        return false;
    }
}


package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FallingBlock extends Block {
    public static boolean instantFall;

    public FallingBlock() {
        super(Material.SAND);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    public FallingBlock(Material var1) {
        super(var1);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            this.scheduledTick(var1, var2);
        }
    }

    private void scheduledTick(World var1, BlockPos var2) {
        if (canFallThrough(var1, var2.down()) && var2.getY() >= 0) {
            byte var3 = 32;
            if (instantFall || !var1.isRegionLoaded(var2.add(-var3, -var3, -var3), var2.add(var3, var3, var3))) {
                var1.setAir(var2);
                BlockPos var5 = var2.down();

                while (canFallThrough(var1, var5) && var5.getY() > 0) {
                    var5 = var5.down();
                }

                if (var5.getY() > 0) {
                    var1.setBlockState(var5.up(), this.getDefaultState());
                }
            } else if (!var1.isClient) {
                FallingBlockEntity var4 = new FallingBlockEntity(var1, var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, var1.getBlockState(var2));
                this.configureFallingBlockEntity(var4);
                var1.spawnEntity(var4);
            }
        }
    }

    protected void configureFallingBlockEntity(FallingBlockEntity var1) {
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    public static boolean canFallThrough(World var0, BlockPos var1) {
        Block var2 = var0.getBlockState(var1).getBlock();
        Material var3 = var2.material;
        return var2 == Blocks.FIRE || var3 == Material.AIR || var3 == Material.WATER || var3 == Material.LAVA;
    }

    public void onDestroyedOnLanding(World var1, BlockPos var2) {
    }
}


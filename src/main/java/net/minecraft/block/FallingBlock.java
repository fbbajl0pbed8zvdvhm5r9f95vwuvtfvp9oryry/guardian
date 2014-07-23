package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FallingBlock extends Block {
    public static boolean fallImmediately;

    public FallingBlock() {
        super(Material.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    public FallingBlock(Material var1) {
        super(var1);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        var1.scheduleTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        var1.scheduleTick(var2, this, this.getTickRate(var1));
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            this.tryFall(var1, var2);
        }
    }

    private void tryFall(World var1, BlockPos var2) {
        if (canFallThrough(var1, var2.down()) && var2.getY() >= 0) {
            byte var3 = 32;
            if (fallImmediately || !var1.isAreaLoaded(var2.add(-var3, -var3, -var3), var2.add(var3, var3, var3))) {
                var1.removeBlock(var2);
                BlockPos var5 = var2.down();

                while (canFallThrough(var1, var5) && var5.getY() > 0) {
                    var5 = var5.down();
                }

                if (var5.getY() > 0) {
                    var1.setBlockState(var5.up(), this.defaultState());
                }
            } else if (!var1.isClient) {
                FallingBlockEntity var4 = new FallingBlockEntity(var1, var2.getX() + 0.5F, var2.getY(), var2.getZ() + 0.5F, var1.getBlockState(var2));
                this.beforeStartFalling(var4);
                var1.addEntity(var4);
            }
        }
    }

    protected void beforeStartFalling(FallingBlockEntity var1) {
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

    public void onTickFallingBlockEntity(World var1, BlockPos var2) {
    }
}


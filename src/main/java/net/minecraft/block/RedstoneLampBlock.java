package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    private final boolean lit;

    public RedstoneLampBlock(boolean var1) {
        super(Material.REDSTONE_LAMP);
        this.lit = var1;
        if (var1) {
            this.setLight(1.0F);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (!var1.isClient) {
            if (this.lit && !var1.hasNeighborSignal(var2)) {
                var1.setBlockWithMetadata(var2, Blocks.REDSTONE_LAMP, 0, 2);
            } else if (!this.lit && var1.hasNeighborSignal(var2)) {
                var1.setBlockWithMetadata(var2, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            if (this.lit && !var1.hasNeighborSignal(var2)) {
                var1.scheduleTick(var2, this, 4);
            } else if (!this.lit && var1.hasNeighborSignal(var2)) {
                var1.setBlockWithMetadata(var2, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient && this.lit && !var1.hasNeighborSignal(var2)) {
            var1.setBlockWithMetadata(var2, Blocks.REDSTONE_LAMP, 0, 2);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Blocks.REDSTONE_LAMP);
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}


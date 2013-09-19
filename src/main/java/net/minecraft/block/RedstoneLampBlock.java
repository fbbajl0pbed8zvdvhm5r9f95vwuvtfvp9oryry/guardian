package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            if (this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
                var1.scheduleTick(var2, var3, var4, this, 4);
            } else if (!this.lit && var1.hasNeighborSignal(var2, var3, var4)) {
                var1.setBlockWithMetadata(var2, var3, var4, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isMultiplayer) {
            if (this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
                var1.scheduleTick(var2, var3, var4, this, 4);
            } else if (!this.lit && var1.hasNeighborSignal(var2, var3, var4)) {
                var1.setBlockWithMetadata(var2, var3, var4, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer && this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
            var1.setBlockWithMetadata(var2, var3, var4, Blocks.REDSTONE_LAMP, 0, 2);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Blocks.REDSTONE_LAMP);
    }
}


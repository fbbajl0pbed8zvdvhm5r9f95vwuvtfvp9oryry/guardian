package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    private final boolean powered;

    public RedstoneLampBlock(boolean var1) {
        super(Material.REDSTONE_LAMP);
        this.powered = var1;
        if (var1) {
            this.setLightLevel(1.0F);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            if (this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3599(var2, var3, var4, this, 4);
            } else if (!this.powered && var1.isAnyFacePowered(var2, var3, var4)) {
                var1.setBlock(var2, var3, var4, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isClient) {
            if (this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3599(var2, var3, var4, this, 4);
            } else if (!this.powered && var1.isAnyFacePowered(var2, var3, var4)) {
                var1.setBlock(var2, var3, var4, Blocks.LIT_REDSTONE_LAMP, 0, 2);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient && this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
            var1.setBlock(var2, var3, var4, Blocks.REDSTONE_LAMP, 0, 2);
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.REDSTONE_LAMP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.fromBlock(Blocks.REDSTONE_LAMP);
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Blocks.REDSTONE_LAMP);
    }
}


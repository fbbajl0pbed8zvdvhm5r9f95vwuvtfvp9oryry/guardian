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
    private final boolean powered;

    public RedstoneLampBlock(boolean var1) {
        super(Material.REDSTONE_LAMP);
        this.powered = var1;
        if (var1) {
            this.setLightLevel(1.0F);
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            if (this.powered && !var1.isReceivingRedstonePower(var2)) {
                var1.setBlockState(var2, Blocks.REDSTONE_LAMP.getDefaultState(), 2);
            } else if (!this.powered && var1.isReceivingRedstonePower(var2)) {
                var1.setBlockState(var2, Blocks.LIT_REDSTONE_LAMP.getDefaultState(), 2);
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            if (this.powered && !var1.isReceivingRedstonePower(var2)) {
                var1.createAndScheduleBlockTick(var2, this, 4);
            } else if (!this.powered && var1.isReceivingRedstonePower(var2)) {
                var1.setBlockState(var2, Blocks.LIT_REDSTONE_LAMP.getDefaultState(), 2);
            }
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (this.powered && !var1.isReceivingRedstonePower(var2)) {
                var1.setBlockState(var2, Blocks.REDSTONE_LAMP.getDefaultState(), 2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.REDSTONE_LAMP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.REDSTONE_LAMP);
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        return new ItemStack(Blocks.REDSTONE_LAMP);
    }
}


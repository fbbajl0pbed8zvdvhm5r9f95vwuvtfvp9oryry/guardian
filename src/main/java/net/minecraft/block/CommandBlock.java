package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithEntity {
    public CommandBlock() {
        super(Material.IRON);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isClient) {
            boolean var6 = var1.isAnyFacePowered(var2, var3, var4);
            int var7 = var1.getBlockData(var2, var3, var4);
            boolean var8 = (var7 & 1) != 0;
            if (var6 && !var8) {
                var1.method_4718(var2, var3, var4, var7 | 1, 4);
                var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
            } else if (!var6 && var8) {
                var1.method_4718(var2, var3, var4, var7 & -2, 4);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        if (var6 != null && var6 instanceof CommandBlockBlockEntity) {
            CommandBlockExecutor var7 = ((CommandBlockBlockEntity)var6).getCommandExecutor();
            var7.execute(var1);
            var1.method_4725(var2, var3, var4, this);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 1;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        CommandBlockBlockEntity var10 = (CommandBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_4572(var10);
        }

        return true;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        return var6 != null && var6 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var6).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        CommandBlockBlockEntity var7 = (CommandBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var6.hasCustomName()) {
            var7.getCommandExecutor().setName(var6.getCustomName());
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }
}


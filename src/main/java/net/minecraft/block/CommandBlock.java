package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithBlockEntity {
    public CommandBlock() {
        super(Material.IRON);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isMultiplayer) {
            boolean var6 = var1.hasNeighborSignal(var2, var3, var4);
            int var7 = var1.getBlockMetadata(var2, var3, var4);
            boolean var8 = (var7 & 1) != 0;
            if (var6 && !var8) {
                var1.setBlockMetadata(var2, var3, var4, var7 | 1, 4);
                var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
            } else if (!var6 && var8) {
                var1.setBlockMetadata(var2, var3, var4, var7 & -2, 4);
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        if (var6 != null && var6 instanceof CommandBlockBlockEntity) {
            CommandExecutor var7 = ((CommandBlockBlockEntity)var6).getCommandExecutor();
            var7.setSuccessCount(var7.run(var1));
            var1.updateNeighborComparators(var2, var3, var4, this);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 1;
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        CommandBlockBlockEntity var10 = (CommandBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openSignEditor(var10);
        }

        return true;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        return var6 != null && var6 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var6).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        CommandBlockBlockEntity var7 = (CommandBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var6.hasCustomHoverName()) {
            var7.getCommandExecutor().setName(var6.getHoverName());
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }
}


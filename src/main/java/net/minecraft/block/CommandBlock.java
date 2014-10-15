package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithEntity {
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");

    public CommandBlock() {
        super(Material.IRON, MaterialColor.ORANGE);
        this.setDefaultState(this.stateManager.getDefaultState().with(TRIGGERED, false));
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            boolean var5 = var1.isReceivingRedstonePower(var2);
            boolean var6 = (Boolean)var3.get(TRIGGERED);
            if (var5 && !var6) {
                var1.setBlockState(var2, var3.with(TRIGGERED, true), 4);
                var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
            } else if (!var5 && var6) {
                var1.setBlockState(var2, var3.with(TRIGGERED, false), 4);
            }
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof CommandBlockBlockEntity) {
            ((CommandBlockBlockEntity)var5).getCommandExecutor().execute(var1);
            var1.updateHorizontalAdjacent(var2, this);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 1;
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        BlockEntity var9 = var1.getBlockEntity(var2);
        return var9 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var9).getCommandExecutor().interact(var4) : false;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var3).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof CommandBlockBlockEntity) {
            CommandBlockExecutor var7 = ((CommandBlockBlockEntity)var6).getCommandExecutor();
            if (var5.hasCustomName()) {
                var7.setName(var5.getCustomName());
            }

            if (!var1.isClient) {
                var7.setTrackOutput(var1.getGameRules().getBoolean("sendCommandFeedback"));
            }
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(TRIGGERED, (var1 & 1) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        byte var2 = 0;
        if ((Boolean)var1.get(TRIGGERED)) {
            var2 |= 1;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, TRIGGERED);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(TRIGGERED, false);
    }
}


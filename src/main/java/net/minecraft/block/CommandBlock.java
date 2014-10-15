package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithBlockEntity {
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");

    public CommandBlock() {
        super(Material.IRON, MapColor.ORANGE);
        this.setDefaultState(this.stateDefinition.any().set(TRIGGERED, false));
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            boolean var5 = var1.hasNeighborSignal(var2);
            boolean var6 = (Boolean)var3.get(TRIGGERED);
            if (var5 && !var6) {
                var1.setBlockState(var2, var3.set(TRIGGERED, true), 4);
                var1.scheduleTick(var2, this, this.getTickRate(var1));
            } else if (!var5 && var6) {
                var1.setBlockState(var2, var3.set(TRIGGERED, false), 4);
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof CommandBlockBlockEntity) {
            ((CommandBlockBlockEntity)var5).getCommandExecutor().run(var1);
            var1.updateNeighborComparators(var2, this);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 1;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        BlockEntity var9 = var1.getBlockEntity(var2);
        return var9 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var9).getCommandExecutor().openScreen(var4) : false;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var3).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof CommandBlockBlockEntity) {
            CommandExecutor var7 = ((CommandBlockBlockEntity)var6).getCommandExecutor();
            if (var5.hasCustomHoverName()) {
                var7.setName(var5.getHoverName());
            }

            if (!var1.isClient) {
                var7.setTrackOutput(var1.getGameRules().getBoolean("sendCommandFeedback"));
            }
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(TRIGGERED, (var1 & 1) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        if ((Boolean)var1.get(TRIGGERED)) {
            var2 |= 1;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TRIGGERED);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(TRIGGERED, false);
    }
}


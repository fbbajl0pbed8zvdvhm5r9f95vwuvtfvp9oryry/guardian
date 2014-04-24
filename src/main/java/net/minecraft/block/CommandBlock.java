package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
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
import net.minecraft.world.WorldView;

public class CommandBlock extends BlockWithBlockEntity {
    private static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");

    public CommandBlock() {
        super(Material.IRON);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            boolean var4 = var1.hasNeighborSignal(var2);
            int var5 = var1.getBlockMetadata(var2);
            boolean var6 = (var5 & 1) != 0;
            if (var4 && !var6) {
                var1.setBlockMetadata(var2, var5 | 1, 4);
                var1.scheduleTick(var2, this, this.getTickRate(var1));
            } else if (!var4 && var6) {
                var1.setBlockMetadata(var2, var5 & -2, 4);
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 != null && var4 instanceof CommandBlockBlockEntity) {
            CommandExecutor var5 = ((CommandBlockBlockEntity)var4).getCommandExecutor();
            var5.run(var1);
            var1.updateNeighborComparators(var2, this);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 1;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (!var3.abilities.creativeMode) {
            return false;
        }

        BlockEntity var8 = var1.getBlockEntity(var2);
        CommandBlockBlockEntity var9 = var8 instanceof CommandBlockBlockEntity ? (CommandBlockBlockEntity)var8 : null;
        if (var9 != null) {
            var3.openSignEditor(var9);
        }

        return true;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        return var4 != null && var4 instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)var4).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        CommandBlockBlockEntity var5 = (CommandBlockBlockEntity)var1.getBlockEntity(var2);
        if (var4.hasCustomHoverName()) {
            var5.getCommandExecutor().setName(var4.getHoverName());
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(TRIGGERED, (var3 & 1) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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
}


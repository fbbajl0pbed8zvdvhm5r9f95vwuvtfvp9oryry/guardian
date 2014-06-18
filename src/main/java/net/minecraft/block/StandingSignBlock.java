package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StandingSignBlock extends SignBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.getBlock(var2.down()).getMaterial().isSolid()) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3, var4);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(ROTATION, var3);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(ROTATION);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, ROTATION);
    }
}


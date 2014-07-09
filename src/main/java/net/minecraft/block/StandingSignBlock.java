package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StandingSignBlock extends SignBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(ROTATION, 0);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid()) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3, var4);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(ROTATION, var1);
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


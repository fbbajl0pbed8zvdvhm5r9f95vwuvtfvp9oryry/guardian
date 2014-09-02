package net.minecraft.block;

import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StandingSignBlock extends AbstractSignBlock {
    public static final IntProperty ROTATION = IntProperty.of("rotation", 0, 15);

    public StandingSignBlock() {
        this.setDefaultState(this.stateManager.getDefaultState().with(ROTATION, 0));
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid()) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }

        super.neighborUpdate(var1, var2, var3, var4);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(ROTATION, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(ROTATION);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, ROTATION);
    }
}


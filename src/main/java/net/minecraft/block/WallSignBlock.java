package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallSignBlock extends SignBlock {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = (Direction)var1.getBlockState(var2).get(FACING);
        float var4 = 0.28125F;
        float var5 = 0.78125F;
        float var6 = 0.0F;
        float var7 = 1.0F;
        float var8 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        switch (var3) {
            case NORTH:
                this.setShape(var6, var4, 1.0F - var8, var7, var5, 1.0F);
                break;
            case SOUTH:
                this.setShape(var6, var4, 0.0F, var7, var5, var8);
                break;
            case WEST:
                this.setShape(1.0F - var8, var4, var6, 1.0F, var5, var7);
                break;
            case EAST:
                this.setShape(0.0F, var4, var6, var8, var5, var7);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (!var1.getBlockState(var2.offset(var5.getOpposite())).getBlock().getMaterial().isSolid()) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3, var4);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byId(var1);
        if (var2.getAxis() == Direction__Axis.Y) {
            var2 = Direction.NORTH;
        }

        return this.defaultState().set(FACING, var2);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}


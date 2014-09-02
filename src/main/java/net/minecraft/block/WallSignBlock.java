package net.minecraft.block;

import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class WallSignBlock extends AbstractSignBlock {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);

    public WallSignBlock() {
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        Direction var3 = (Direction)var1.getBlockState(var2).get(FACING);
        float var4 = 0.28125F;
        float var5 = 0.78125F;
        float var6 = 0.0F;
        float var7 = 1.0F;
        float var8 = 0.125F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        switch (var3) {
            case NORTH:
                this.setBoundingBox(var6, var4, 1.0F - var8, var7, var5, 1.0F);
                break;
            case SOUTH:
                this.setBoundingBox(var6, var4, 0.0F, var7, var5, var8);
                break;
            case WEST:
                this.setBoundingBox(1.0F - var8, var4, var6, 1.0F, var5, var7);
                break;
            case EAST:
                this.setBoundingBox(0.0F, var4, var6, var8, var5, var7);
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (!var1.getBlockState(var2.offset(var5.getOpposite())).getBlock().getMaterial().isSolid()) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }

        super.neighborUpdate(var1, var2, var3, var4);
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.getById(var1);
        if (var2.method_10538() == class_2558.Y) {
            var2 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var2);
    }

    @Override
    public int getData(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }
}


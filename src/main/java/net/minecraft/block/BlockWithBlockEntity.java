package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class BlockWithBlockEntity extends Block implements BlockEntityProvider {
    protected BlockWithBlockEntity(Material var1) {
        this(var1, var1.getColor());
    }

    protected BlockWithBlockEntity(Material var1, MapColor var2) {
        super(var1, var2);
        this.hasBlockEntity = true;
    }

    protected boolean isNeighboringCactus(World var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2.offset(var3)).getBlock().getMaterial() == Material.CACTUS;
    }

    protected boolean isNeighboringCactus(World var1, BlockPos var2) {
        return this.isNeighboringCactus(var1, var2, Direction.NORTH)
            || this.isNeighboringCactus(var1, var2, Direction.SOUTH)
            || this.isNeighboringCactus(var1, var2, Direction.WEST)
            || this.isNeighboringCactus(var1, var2, Direction.EAST);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        var1.removeBlockEntity(var2);
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        super.doEvent(var1, var2, var3, var4, var5);
        BlockEntity var6 = var1.getBlockEntity(var2);
        return var6 == null ? false : var6.doEvent(var4, var5);
    }
}


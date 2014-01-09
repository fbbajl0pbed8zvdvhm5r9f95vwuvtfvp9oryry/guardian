package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class BlockWithBlockEntity extends Block implements BlockEntityProvider {
    protected BlockWithBlockEntity(Material var1) {
        super(var1);
        this.hasBlockEntity = true;
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        super.onRemoved(var1, var2, var3, var4);
        var1.removeBlockEntity(var2);
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, int var3, int var4) {
        super.doEvent(var1, var2, var3, var4);
        BlockEntity var5 = var1.getBlockEntity(var2);
        return var5 != null ? var5.doEvent(var3, var4) : false;
    }
}


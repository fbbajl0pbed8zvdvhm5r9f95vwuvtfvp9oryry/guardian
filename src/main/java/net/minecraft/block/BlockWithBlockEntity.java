package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public abstract class BlockWithBlockEntity extends Block {
    protected BlockWithBlockEntity(int var1, Material var2) {
        super(var1, var2);
        this.hasBlockEntity = true;
    }

    protected BlockWithBlockEntity(int var1, int var2, Material var3) {
        super(var1, var2, var3);
        this.hasBlockEntity = true;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        var1.setBlockEntity(var2, var3, var4, this.createBlockEntity(var1));
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        var1.removeBlockEntity(var2, var3, var4);
    }

    public abstract BlockEntity createBlockEntity(World world);

    @Override
    public void doEvent(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.doEvent(var1, var2, var3, var4, var5, var6);
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            var7.doEvent(var5, var6);
        }
    }
}


package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public abstract class BlockWithEntity extends Block implements BlockEntityProvider {
    protected BlockWithEntity(int var1, Material var2) {
        super(var1, var2);
        this.blockEntity = true;
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        var1.method_3725(var2, var3, var4);
    }

    @Override
    public boolean method_435(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.method_435(var1, var2, var3, var4, var5, var6);
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        return var7 != null ? var7.onBlockAction(var5, var6) : false;
    }
}


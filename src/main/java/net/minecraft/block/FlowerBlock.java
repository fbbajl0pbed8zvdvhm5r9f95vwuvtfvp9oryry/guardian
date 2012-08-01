package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class FlowerBlock extends Block {
    protected FlowerBlock(int var1, int var2, Material var3) {
        super(var1, var3);
        this.field_439 = var2;
        this.setTickRandomly(true);
        float var4 = 0.2F;
        this.setBoundingBox(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, var4 * 3.0F, 0.5F + var4);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    protected FlowerBlock(int var1, int var2) {
        this(var1, var2, Material.PLANT);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && this.method_283(var1.getBlock(var2, var3 - 1, var4));
    }

    protected boolean method_283(int var1) {
        return var1 == Block.GRASS_BLOCK.id || var1 == Block.DIRT.id || var1 == Block.FARMLAND.id;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        super.onNeighborUpdate(var1, var2, var3, var4, var5);
        this.method_282(var1, var2, var3, var4);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        this.method_282(var1, var2, var3, var4);
    }

    protected final void method_282(World var1, int var2, int var3, int var4) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return (var1.method_3718(var2, var3, var4) >= 8 || var1.isAboveHighestBlock(var2, var3, var4)) && this.method_283(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 1;
    }
}


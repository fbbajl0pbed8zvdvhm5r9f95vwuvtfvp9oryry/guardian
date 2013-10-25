package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PlantBlock extends Block {
    protected PlantBlock(Material var1) {
        super(var1);
        this.setTickRandomly(true);
        float var2 = 0.2F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var2 * 3.0F, 0.5F + var2);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    protected PlantBlock() {
        this(Material.PLANT);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && this.canPlantOnTop(var1.getBlock(var2, var3 - 1, var4));
    }

    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.GRASS || var1 == Blocks.DIRT || var1 == Blocks.FARMLAND;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        super.onNeighborUpdate(var1, var2, var3, var4, var5);
        this.method_6464(var1, var2, var3, var4);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        this.method_6464(var1, var2, var3, var4);
    }

    protected void method_6464(World var1, int var2, int var3, int var4) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, getById(0), 0, 2);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return this.canPlantOnTop(var1.getBlock(var2, var3 - 1, var4));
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


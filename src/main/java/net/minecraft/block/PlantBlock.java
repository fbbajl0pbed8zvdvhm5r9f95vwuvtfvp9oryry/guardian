package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PlantBlock extends Block {
    protected PlantBlock(Material var1) {
        super(var1);
        this.setTicksRandomly(true);
        float var2 = 0.2F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var2 * 3.0F, 0.5F + var2);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    protected PlantBlock() {
        this(Material.PLANT);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
    }

    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.GRASS || var1 == Blocks.DIRT || var1 == Blocks.FARMLAND;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        super.neighborChanged(var1, var2, var3, var4, var5);
        this.canSurviveOrBreak(var1, var2, var3, var4);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        this.canSurviveOrBreak(var1, var2, var3, var4);
    }

    protected void canSurviveOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlockWithMetadata(var2, var3, var4, byId(0), 0, 2);
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 1;
    }
}


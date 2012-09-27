package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PlantBlock extends Block {
    protected PlantBlock(int var1, int var2, Material var3) {
        super(var1, var3);
        this.sprite = var2;
        this.setTicksRandomly(true);
        float var4 = 0.2F;
        this.setShape(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, var4 * 3.0F, 0.5F + var4);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    protected PlantBlock(int var1, int var2) {
        this(var1, var2, Material.PLANT);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
    }

    protected boolean canBePlacedOn(int var1) {
        return var1 == Block.GRASS.id || var1 == Block.DIRT.id || var1 == Block.FARMLAND.id;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        super.neighborChanged(var1, var2, var3, var4, var5);
        this.canSurviveOrBreak(var1, var2, var3, var4);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        this.canSurviveOrBreak(var1, var2, var3, var4);
    }

    protected final void canSurviveOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return (var1.getActualLight(var2, var3, var4) >= 8 || var1.hasSkyAccess(var2, var3, var4)) && this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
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

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 1;
    }
}


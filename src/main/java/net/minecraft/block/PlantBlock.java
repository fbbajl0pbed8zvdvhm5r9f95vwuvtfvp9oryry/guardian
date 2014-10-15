package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PlantBlock extends Block {
    protected PlantBlock() {
        this(Material.PLANT);
    }

    protected PlantBlock(Material var1) {
        this(var1, var1.getColor());
    }

    protected PlantBlock(Material var1, MapColor var2) {
        super(var1, var2);
        this.setTicksRandomly(true);
        float var3 = 0.2F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var3 * 3.0F, 0.5F + var3);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && this.canBePlacedOn(var1.getBlockState(var2.down()).getBlock());
    }

    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.GRASS || var1 == Blocks.DIRT || var1 == Blocks.FARMLAND;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborChanged(var1, var2, var3, var4);
        this.canSurviveOrBreak(var1, var2, var3);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.canSurviveOrBreak(var1, var2, var3);
    }

    protected void canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canSurvive(var1, var2, var3)) {
            this.dropItems(var1, var2, var3, 0);
            var1.setBlockState(var2, Blocks.AIR.defaultState(), 3);
        }
    }

    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        return this.canBePlacedOn(var1.getBlockState(var2.down()).getBlock());
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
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
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}


package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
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
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) && this.canPlantOnTop(var1.getBlockState(var2.down()).getBlock());
    }

    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.GRASS || var1 == Blocks.DIRT || var1 == Blocks.FARMLAND;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborUpdate(var1, var2, var3, var4);
        this.plantAt(var1, var2, var3);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.plantAt(var1, var2, var3);
    }

    protected void plantAt(World var1, BlockPos var2, BlockState var3) {
        if (!this.canPlantAt(var1, var2, var3)) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setBlockState(var2, Blocks.AIR.getDefaultState(), 3);
        }
    }

    public boolean canPlantAt(World var1, BlockPos var2, BlockState var3) {
        return this.canPlantOnTop(var1.getBlockState(var2.down()).getBlock());
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }
}


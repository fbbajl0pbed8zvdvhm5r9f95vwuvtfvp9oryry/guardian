package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class SugarCaneBlock extends Block {
    public static final IntProperty AGE = IntProperty.of("age", 0, 15);

    protected SugarCaneBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0));
        float var1 = 0.375F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 1.0F, 0.5F + var1);
        this.setTickRandomly(true);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getBlockState(var2.down()).getBlock() == Blocks.SUGARCANE || this.placeSugarCaneBlock(var1, var2, var3)) {
            if (var1.isAir(var2.up())) {
                int var5 = 1;

                while (var1.getBlockState(var2.down(var5)).getBlock() == this) {
                    var5++;
                }

                if (var5 < 3) {
                    int var6 = (Integer)var3.get(AGE);
                    if (var6 == 15) {
                        var1.setBlockState(var2.up(), this.getDefaultState());
                        var1.setBlockState(var2, var3.with(AGE, 0), 4);
                    } else {
                        var1.setBlockState(var2, var3.with(AGE, var6 + 1), 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2.down()).getBlock();
        if (var3 == this) {
            return true;
        }

        if (var3 != Blocks.GRASS && var3 != Blocks.DIRT && var3 != Blocks.SAND) {
            return false;
        }

        for (Direction var5 : class_2560.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var5).down()).getBlock().getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.placeSugarCaneBlock(var1, var2, var3);
    }

    protected final boolean placeSugarCaneBlock(World var1, BlockPos var2, BlockState var3) {
        if (this.canPlaceAt(var1, var2)) {
            return true;
        }

        this.dropAsItem(var1, var2, var3, 0);
        var1.setAir(var2);
        return false;
    }

    public boolean canPlaceAt(World var1, BlockPos var2) {
        return this.canBePlacedAtPos(var1, var2);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SUGARCANE;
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
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.SUGARCANE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getGrassColor(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(AGE, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, AGE);
    }
}


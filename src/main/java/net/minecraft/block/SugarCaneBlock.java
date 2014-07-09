package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SugarCaneBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);

    protected SugarCaneBlock() {
        super(Material.PLANT);
        float var1 = 0.375F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 1.0F, 0.5F + var1);
        this.setTicksRandomly(true);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(AGE, 0);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getBlockState(var2.down()).getBlock() == Blocks.REEDS || this.canSurviveOrBreak(var1, var2, var3)) {
            if (var1.isAir(var2.up())) {
                int var5 = 1;

                while (var1.getBlockState(var2.down(var5)).getBlock() == this) {
                    var5++;
                }

                if (var5 < 3) {
                    int var6 = (Integer)var3.get(AGE);
                    if (var6 == 15) {
                        var1.setBlock(var2.up(), this);
                        var1.setBlockState(var2, var3.set(AGE, 0), 4);
                    } else {
                        var1.setBlockState(var2, var3.set(AGE, var6 + 1), 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2.down()).getBlock();
        if (var3 == this) {
            return true;
        }

        if (var3 != Blocks.GRASS && var3 != Blocks.DIRT && var3 != Blocks.SAND) {
            return false;
        }

        for (Direction var5 : Direction__Plane.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var5).down()).getBlock().getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.canSurviveOrBreak(var1, var2, var3);
    }

    protected final boolean canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canSurvive(var1, var2)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    public boolean canSurvive(World var1, BlockPos var2) {
        return this.canBePlaced(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REEDS;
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
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REEDS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getGrassColor(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(AGE, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}


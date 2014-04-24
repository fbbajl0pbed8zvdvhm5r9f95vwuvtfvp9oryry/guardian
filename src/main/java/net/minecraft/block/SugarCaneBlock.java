package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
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
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var1.getBlock(var2.down()) == Blocks.REEDS || this.canSurviveOrBreak(var1, var2)) {
            if (var1.isAir(var2.up())) {
                int var4 = 1;

                while (var1.getBlock(var2.down(var4)) == this) {
                    var4++;
                }

                if (var4 < 3) {
                    int var5 = var1.getBlockMetadata(var2);
                    if (var5 == 15) {
                        var1.setBlock(var2.up(), this);
                        var1.setBlockMetadata(var2, 0, 4);
                    } else {
                        var1.setBlockMetadata(var2, var5 + 1, 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2.down());
        if (var3 == this) {
            return true;
        } else if (var3 != Blocks.GRASS && var3 != Blocks.DIRT && var3 != Blocks.SAND) {
            return false;
        } else if (var1.getBlock(var2.west().down()).getMaterial() == Material.WATER) {
            return true;
        } else if (var1.getBlock(var2.east().down()).getMaterial() == Material.WATER) {
            return true;
        } else {
            return var1.getBlock(var2.north().down()).getMaterial() == Material.WATER
                ? true
                : var1.getBlock(var2.south().down()).getMaterial() == Material.WATER;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.canSurviveOrBreak(var1, var2);
    }

    protected final boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canSurvive(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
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
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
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

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REEDS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        return var1.getBiome(var2).getGrassColor(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(AGE, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}


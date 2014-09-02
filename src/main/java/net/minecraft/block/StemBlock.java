package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.class_4660;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class StemBlock extends PlantBlock implements Growable {
    public static final IntProperty AGE = IntProperty.of("age", 0, 7);
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new class_4660());
    private final Block mainBlock;

    protected StemBlock(Block var1) {
        this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0).with(FACING, Direction.UP));
        this.mainBlock = var1;
        this.setTickRandomly(true);
        float var2 = 0.125F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setItemGroup(null);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        var1 = var1.with(FACING, Direction.UP);

        for (Direction var5 : class_2560.HORIZONTAL) {
            if (var2.getBlockState(var3.offset(var5)).getBlock() == this.mainBlock) {
                var1 = var1.with(FACING, var5);
                break;
            }
        }

        return var1;
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.FARMLAND;
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.onScheduledTick(var1, var2, var3, var4);
        if (var1.getLightLevelWithNeighbours(var2.up()) >= 9) {
            float var5 = CropBlock.getAvailableMoisture(this, var1, var2);
            if (var4.nextInt((int)(25.0F / var5) + 1) == 0) {
                int var6 = (Integer)var3.get(AGE);
                if (var6 < 7) {
                    var3 = var3.with(AGE, var6 + 1);
                    var1.setBlockState(var2, var3, 2);
                } else {
                    for (Direction var8 : class_2560.HORIZONTAL) {
                        if (var1.getBlockState(var2.offset(var8)).getBlock() == this.mainBlock) {
                            return;
                        }
                    }

                    var2 = var2.offset(class_2560.HORIZONTAL.method_10551(var4));
                    Block var11 = var1.getBlockState(var2.down()).getBlock();
                    if (var1.getBlockState(var2).getBlock().material == Material.AIR
                        && (var11 == Blocks.FARMLAND || var11 == Blocks.DIRT || var11 == Blocks.GRASS)) {
                        var1.setBlockState(var2, this.mainBlock.getDefaultState());
                    }
                }
            }
        }
    }

    public void grow(World var1, BlockPos var2, BlockState var3) {
        int var4 = (Integer)var3.get(AGE) + MathHelper.nextInt(var1.random, 2, 5);
        var1.setBlockState(var2, var3.with(AGE, Math.min(7, var4)), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        if (var1.getBlock() != this) {
            return super.getColor(var1);
        }

        int var2 = (Integer)var1.get(AGE);
        int var3 = var2 * 32;
        int var4 = 255 - var2 * 8;
        int var5 = var2 * 4;
        return var3 << 16 | var4 << 8 | var5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return this.getColor(var1.getBlockState(var2));
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.125F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.boundingBoxMaxY = ((Integer)var1.getBlockState(var2).get(AGE) * 2 + 2) / 16.0F;
        float var3 = 0.125F;
        this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, (float)this.boundingBoxMaxY, 0.5F + var3);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.randomDropAsItem(var1, var2, var3, var4, var5);
        if (!var1.isClient) {
            Item var6 = this.getSeeds();
            if (var6 != null) {
                int var7 = (Integer)var3.get(AGE);

                for (int var8 = 0; var8 < 3; var8++) {
                    if (var1.random.nextInt(15) <= var7) {
                        onBlockBreak(var1, var2, new ItemStack(var6));
                    }
                }
            }
        }
    }

    protected Item getSeeds() {
        if (this.mainBlock == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.mainBlock == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : null;
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return (Integer)var3.get(AGE) != 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        Item var3 = this.getSeeds();
        return var3 != null ? var3 : null;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        this.grow(var1, var3, var4);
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
        return new StateManager(this, AGE, FACING);
    }
}


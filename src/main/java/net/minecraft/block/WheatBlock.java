package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WheatBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);

    protected WheatBlock() {
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
        float f = 0.5F;
        this.setShape(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.25F, 0.5F + f);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.disableStats();
    }

    @Override
    protected boolean canBePlacedOn(Block block) {
        return block == Blocks.FARMLAND;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        super.tick(world, blockPos, blockState, random);
        if (world.getRawBrightness(blockPos.up()) >= 9) {
            int i = blockState.get(AGE);
            if (i < 7) {
                float f = getGrowthSpeed(this, world, blockPos);
                if (random.nextInt((int)(25.0F / f) + 1) == 0) {
                    world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
                }
            }
        }
    }

    public void growFully(World world, BlockPos blockPos, BlockState blockState) {
        int i = blockState.get(AGE) + MathHelper.nextInt(world.random, 2, 5);
        if (i > 7) {
            i = 7;
        }

        world.setBlockState(blockPos, blockState.set(AGE, i), 2);
    }

    protected static float getGrowthSpeed(Block block, World world, BlockPos blockPos) {
        float f = 1.0F;
        BlockPos blockPos2 = blockPos.down();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                float g = 0.0F;
                BlockState blockState = world.getBlockState(blockPos2.add(i, 0, j));
                if (blockState.getBlock() == Blocks.FARMLAND) {
                    g = 1.0F;
                    if (blockState.get(FarmlandBlock.MOISTURE) > 0) {
                        g = 3.0F;
                    }
                }

                if (i != 0 || j != 0) {
                    g /= 4.0F;
                }

                f += g;
            }
        }

        BlockPos blockPos3 = blockPos.north();
        BlockPos blockPos4 = blockPos.south();
        BlockPos blockPos5 = blockPos.west();
        BlockPos blockPos6 = blockPos.east();
        boolean bl = block == world.getBlockState(blockPos5).getBlock() || block == world.getBlockState(blockPos6).getBlock();
        boolean bl2 = block == world.getBlockState(blockPos3).getBlock() || block == world.getBlockState(blockPos4).getBlock();
        if (bl && bl2) {
            f /= 2.0F;
        } else {
            boolean bl3 = block == world.getBlockState(blockPos5.north()).getBlock()
                || block == world.getBlockState(blockPos6.north()).getBlock()
                || block == world.getBlockState(blockPos6.south()).getBlock()
                || block == world.getBlockState(blockPos5.south()).getBlock();
            if (bl3) {
                f /= 2.0F;
            }
        }

        return f;
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        return (world.getActualLight(blockPos) >= 8 || world.hasSkyAccess(blockPos)) && this.canBePlacedOn(world.getBlockState(blockPos.down()).getBlock());
    }

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getPlantItem() {
        return Items.WHEAT;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        super.dropItems(world, blockPos, blockState, f, 0);
        if (!world.isClient) {
            int j = blockState.get(AGE);
            if (j >= 7) {
                int k = 3 + i;

                for (int l = 0; l < k; l++) {
                    if (world.random.nextInt(15) <= j) {
                        dropItem(world, blockPos, new ItemStack(this.getSeedItem(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return blockState.get(AGE) == 7 ? this.getPlantItem() : this.getSeedItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return this.getSeedItem();
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) < 7;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.growFully(world, blockPos, blockState);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}


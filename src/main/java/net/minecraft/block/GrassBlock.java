package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrassBlock extends Block implements Fertilizable {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected GrassBlock() {
        super(Material.GRASS);
        this.setDefaultState(this.stateDefinition.any().set(SNOWY, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.up()).getBlock();
        return blockState.set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        return this.getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return BiomeColors.getGrassColor(worldView, blockPos);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (world.getRawBrightness(blockPos.up()) < 4 && world.getBlockState(blockPos.up()).getOpacity() > 2) {
                world.setBlockState(blockPos, Blocks.DIRT.defaultState());
            } else {
                if (world.getRawBrightness(blockPos.up()) >= 9) {
                    for (int i = 0; i < 4; i++) {
                        BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                        if (blockPos2.getY() >= 0 && blockPos2.getY() < 256 && !world.isChunkLoaded(blockPos2)) {
                            return;
                        }

                        BlockState blockState2 = world.getBlockState(blockPos2.up());
                        BlockState blockState3 = world.getBlockState(blockPos2);
                        if (blockState3.getBlock() == Blocks.DIRT
                            && blockState3.get(DirtBlock.VARIANT) == DirtBlock.Variant.DIRT
                            && world.getRawBrightness(blockPos2.up()) >= 4
                            && blockState2.getOpacity() <= 2) {
                            world.setBlockState(blockPos2, Blocks.GRASS.defaultState());
                        }
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT), random, i);
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();

        label38:
        for (int i = 0; i < 128; i++) {
            BlockPos blockPos3 = blockPos2;

            for (int j = 0; j < i / 16; j++) {
                blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (world.getBlockState(blockPos3.down()).getBlock() != Blocks.GRASS || world.getBlockState(blockPos3).isSolid()) {
                    continue label38;
                }
            }

            if (world.getBlockState(blockPos3).getBlock().material == Material.AIR) {
                if (random.nextInt(8) == 0) {
                    FlowerBlock.Type type = world.getBiome(blockPos3).getRandomFlower(random, blockPos3);
                    FlowerBlock flowerBlock = type.getGroup().getBlock();
                    BlockState blockState2 = flowerBlock.defaultState().set(flowerBlock.getTypeProperty(), type);
                    if (flowerBlock.canSurvive(world, blockPos3, blockState2)) {
                        world.setBlockState(blockPos3, blockState2, 3);
                    }
                } else {
                    BlockState blockState3 = Blocks.TALLGRASS.defaultState().set(TallPlantBlock.TYPE, TallPlantBlock.Type.GRASS);
                    if (Blocks.TALLGRASS.canSurvive(world, blockPos3, blockState3)) {
                        world.setBlockState(blockPos3, blockState3, 3);
                    }
                }
            }
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}


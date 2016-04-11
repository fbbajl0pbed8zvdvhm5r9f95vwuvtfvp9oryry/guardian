package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MyceliumBlock extends Block {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected MyceliumBlock() {
        super(Material.GRASS, MapColor.PURPLE);
        this.setDefaultState(this.stateDefinition.any().set(SNOWY, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.up()).getBlock();
        return blockState.set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (world.getRawBrightness(blockPos.up()) < 4 && world.getBlockState(blockPos.up()).getOpacity() > 2) {
                world.setBlockState(blockPos, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT));
            } else {
                if (world.getRawBrightness(blockPos.up()) >= 9) {
                    for (int i = 0; i < 4; i++) {
                        BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                        BlockState blockState2 = world.getBlockState(blockPos2);
                        BlockState blockState3 = world.getBlockState(blockPos2.up());
                        if (blockState2.getBlock() == Blocks.DIRT
                            && blockState2.get(DirtBlock.VARIANT) == DirtBlock.Variant.DIRT
                            && world.getRawBrightness(blockPos2.up()) >= 4
                            && blockState3.getOpacity() <= 2) {
                            world.setBlockState(blockPos2, this.defaultState());
                        }
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.randomDisplayTick(blockState, world, blockPos, random);
        if (random.nextInt(10) == 0) {
            world.addParticle(
                ParticleType.TOWN_AURA, blockPos.getX() + random.nextFloat(), blockPos.getY() + 1.1F, blockPos.getZ() + random.nextFloat(), 0.0, 0.0, 0.0
            );
        }
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT), random, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}


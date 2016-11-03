package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SpongeBlock extends Block {
    public static final BooleanProperty WET = BooleanProperty.of("wet");

    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setDefaultState(this.stateDefinition.any().set(WET, false));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".dry.name");
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(WET) ? 1 : 0;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.getWet(world, blockPos, blockState);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.getWet(world, blockPos, blockState);
        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
    }

    protected void getWet(World world, BlockPos blockPos, BlockState blockState) {
        if (!blockState.get(WET) && this.removeWater(world, blockPos)) {
            world.setBlockState(blockPos, blockState.set(WET, true), 2);
            world.doEvent(2001, blockPos, Block.getId(Blocks.WATER));
        }
    }

    private boolean removeWater(World world, BlockPos blockPos) {
        Queue<Pair<BlockPos, Integer>> queue = Lists.newLinkedList();
        List<BlockPos> list = Lists.newArrayList();
        queue.add(new Pair<>(blockPos, 0));
        int i = 0;

        while (!queue.isEmpty()) {
            Pair<BlockPos, Integer> pair = queue.poll();
            BlockPos blockPos2 = pair.getLeft();
            int j = pair.getRight();

            for (Direction direction : Direction.values()) {
                BlockPos blockPos3 = blockPos2.offset(direction);
                if (world.getBlockState(blockPos3).getMaterial() == Material.WATER) {
                    world.setBlockState(blockPos3, Blocks.AIR.defaultState(), 2);
                    list.add(blockPos3);
                    i++;
                    if (j < 6) {
                        queue.add(new Pair<>(blockPos3, j + 1));
                    }
                }
            }

            if (i > 64) {
                break;
            }
        }

        for (BlockPos blockPos4 : list) {
            world.updateNeighbors(blockPos4, Blocks.AIR, false);
        }

        return i > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(item, 1, 0));
        defaultedList.add(new ItemStack(item, 1, 1));
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(WET, (i & 1) == 1);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(WET) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, WET);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WET)) {
            Direction direction = Direction.pick(random);
            if (direction != Direction.UP && !world.getBlockState(blockPos.offset(direction)).isFullBlock()) {
                double d = blockPos.getX();
                double e = blockPos.getY();
                double f = blockPos.getZ();
                if (direction == Direction.DOWN) {
                    e -= 0.05;
                    d += random.nextDouble();
                    f += random.nextDouble();
                } else {
                    e += random.nextDouble() * 0.8;
                    if (direction.getAxis() == Direction.Axis.X) {
                        f += random.nextDouble();
                        if (direction == Direction.EAST) {
                            d += 1.1;
                        } else {
                            d += 0.05;
                        }
                    } else {
                        d += random.nextDouble();
                        if (direction == Direction.SOUTH) {
                            f += 1.1;
                        } else {
                            f += 0.05;
                        }
                    }
                }

                world.addParticle(ParticleType.DRIP_WATER, d, e, f, 0.0, 0.0, 0.0);
            }
        }
    }
}


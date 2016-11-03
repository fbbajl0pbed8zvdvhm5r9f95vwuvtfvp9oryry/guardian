package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneTorchBlock extends TorchBlock {
    private static final Map<World, List<RedstoneTorchBlock.ToggleEntry>> RECENT_TOGGLES = Maps.newHashMap();
    private final boolean lit;

    private boolean shouldBurnOut(World world, BlockPos blockPos, boolean bl) {
        if (!RECENT_TOGGLES.containsKey(world)) {
            RECENT_TOGGLES.put(world, Lists.newArrayList());
        }

        List<RedstoneTorchBlock.ToggleEntry> list = RECENT_TOGGLES.get(world);
        if (bl) {
            list.add(new RedstoneTorchBlock.ToggleEntry(blockPos, world.getTime()));
        }

        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            RedstoneTorchBlock.ToggleEntry toggleEntry = list.get(j);
            if (toggleEntry.pos.equals(blockPos) && ++i >= 8) {
                return true;
            }
        }

        return false;
    }

    protected RedstoneTorchBlock(boolean bl) {
        this.lit = bl;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public int getTickRate(World world) {
        return 2;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (this.lit) {
            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this, false);
            }
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (this.lit) {
            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this, false);
            }
        }
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return this.lit && blockState.get(FACING) != direction ? 15 : 0;
    }

    private boolean hasNeighborSignal(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING).getOpposite();
        return world.hasSignal(blockPos.offset(direction), direction);
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        boolean bl = this.hasNeighborSignal(world, blockPos, blockState);
        List<RedstoneTorchBlock.ToggleEntry> list = RECENT_TOGGLES.get(world);

        while (list != null && !list.isEmpty() && world.getTime() - list.get(0).time > 60L) {
            list.remove(0);
        }

        if (this.lit) {
            if (bl) {
                System.out.println("lskdjfldskjf");
                world.setBlockState(blockPos, Blocks.UNLIT_REDSTONE_TORCH.defaultState().set(FACING, blockState.get(FACING)), 3);
                if (this.shouldBurnOut(world, blockPos, true)) {
                    world.playSound(
                        null,
                        blockPos,
                        SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT,
                        SoundCategory.BLOCKS,
                        0.5F,
                        2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
                    );

                    for (int i = 0; i < 5; i++) {
                        double d = blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                        double e = blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                        double f = blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                        world.addParticle(ParticleType.SMOKE_NORMAL, d, e, f, 0.0, 0.0, 0.0);
                    }

                    world.scheduleTick(blockPos, world.getBlockState(blockPos).getBlock(), 160);
                }
            }
        } else if (!bl && !this.shouldBurnOut(world, blockPos, false)) {
            world.setBlockState(blockPos, Blocks.REDSTONE_TORCH.defaultState().set(FACING, blockState.get(FACING)), 3);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.tryBreak(world, blockPos, blockState)) {
            if (this.lit == this.hasNeighborSignal(world, blockPos, blockState)) {
                world.scheduleTick(blockPos, this, this.getTickRate(world));
            }
        }
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? blockState.getSignal(worldView, blockPos, direction) : 0;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (this.lit) {
            double d = blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double e = blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            double f = blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            Direction direction = blockState.get(FACING);
            if (direction.getAxis().isHorizontal()) {
                Direction direction2 = direction.getOpposite();
                double g = 0.27;
                d += 0.27 * direction2.getOffsetX();
                e += 0.22;
                f += 0.27 * direction2.getOffsetZ();
            }

            world.addParticle(ParticleType.REDSTONE, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean is(Block block) {
        return block == Blocks.UNLIT_REDSTONE_TORCH || block == Blocks.REDSTONE_TORCH;
    }

    static class ToggleEntry {
        BlockPos pos;
        long time;

        public ToggleEntry(BlockPos blockPos, long l) {
            this.pos = blockPos;
            this.time = l;
        }
    }
}


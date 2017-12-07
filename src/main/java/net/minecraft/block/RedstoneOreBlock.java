package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class RedstoneOreBlock extends Block {
    public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

    public RedstoneOreBlock() {
        super(Material.STONE);
        this.setDefaultState(this.defaultState().set(LIT, false));
        this.setTicksRandomly(true);
    }

    @Override
    public int getLight(BlockState blockState) {
        return blockState.get(LIT) ? super.getLight(blockState) : 0;
    }

    @Override
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        interact(blockState, world, blockPos);
        super.startMining(blockState, world, blockPos, playerEntity);
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        interact(world.getBlockState(blockPos), world, blockPos);
        super.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        interact(blockState, world, blockPos);
        return super.use(blockState, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
    }

    private static void interact(BlockState blockState, World world, BlockPos blockPos) {
        addParticles(world, blockPos);
        if (!blockState.get(LIT)) {
            world.setBlockState(blockPos, blockState.set(LIT, true), 3);
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LIT)) {
            world.setBlockState(blockPos, blockState.set(LIT, false), 3);
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.REDSTONE;
    }

    @Override
    public int getDropCount(BlockState blockState, int i, World world, BlockPos blockPos, Random random) {
        return this.getBaseDropCount(blockState, random) + random.nextInt(i + 1);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 4 + random.nextInt(2);
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        super.dropItems(blockState, world, blockPos, f, i);
        if (this.getDropItem(blockState, world, blockPos, i) != this) {
            int j = 1 + world.random.nextInt(5);
            this.dropXp(world, blockPos, j);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LIT)) {
            addParticles(world, blockPos);
        }
    }

    private static void addParticles(World world, BlockPos blockPos) {
        double d = 0.5625;
        Random random = world.random;

        for (Direction direction : Direction.values()) {
            BlockPos blockPos2 = blockPos.offset(direction);
            if (!world.getBlockState(blockPos2).isSolidRender(world, blockPos2)) {
                Direction.Axis axis = direction.getAxis();
                double e = axis == Direction.Axis.X ? 0.5 + 0.5625 * direction.getOffsetX() : random.nextFloat();
                double f = axis == Direction.Axis.Y ? 0.5 + 0.5625 * direction.getOffsetY() : random.nextFloat();
                double g = axis == Direction.Axis.Z ? 0.5 + 0.5625 * direction.getOffsetZ() : random.nextFloat();
                world.addParticle(DustParticleOptions.REDSTONE, blockPos.getX() + e, blockPos.getY() + f, blockPos.getZ() + g, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LIT);
    }
}


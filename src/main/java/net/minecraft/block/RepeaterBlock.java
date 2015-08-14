package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends DiodeBlock {
    public static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    public static final IntegerProperty DELAY = IntegerProperty.of("delay", 1, 4);

    protected RepeaterBlock(boolean bl) {
        super(bl);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(DELAY, 1).set(LOCKED, false));
    }

    @Override
    public String getName() {
        return I18n.translate("item.diode.name");
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(LOCKED, this.isLocked(worldView, blockPos, blockState));
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!playerEntity.abilities.canModifyWorld) {
            return false;
        }

        world.setBlockState(blockPos, blockState.next(DELAY), 3);
        return true;
    }

    @Override
    protected int getDelay(BlockState blockState) {
        return blockState.get(DELAY) * 2;
    }

    @Override
    protected BlockState setUnpowered(BlockState blockState) {
        Integer integer = blockState.get(DELAY);
        Boolean boolean_ = blockState.get(LOCKED);
        Direction direction = blockState.get(FACING);
        return Blocks.POWERED_REPEATER.defaultState().set(FACING, direction).set(DELAY, integer).set(LOCKED, boolean_);
    }

    @Override
    protected BlockState setPowered(BlockState blockState) {
        Integer integer = blockState.get(DELAY);
        Boolean boolean_ = blockState.get(LOCKED);
        Direction direction = blockState.get(FACING);
        return Blocks.REPEATER.defaultState().set(FACING, direction).set(DELAY, integer).set(LOCKED, boolean_);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.REPEATER;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.REPEATER);
    }

    @Override
    public boolean isLocked(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        return this.getInputSignalFromSides(worldView, blockPos, blockState) > 0;
    }

    @Override
    protected boolean isValidSideInput(Block block) {
        return isDiode(block);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (this.powered) {
            Direction direction = blockState.get(FACING);
            double d = blockPos.getX() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
            double e = blockPos.getY() + 0.4F + (random.nextFloat() - 0.5F) * 0.2;
            double f = blockPos.getZ() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
            float g = -5.0F;
            if (random.nextBoolean()) {
                g = blockState.get(DELAY) * 2 - 1;
            }

            g /= 16.0F;
            double h = g * direction.getOffsetX();
            double i = g * direction.getOffsetZ();
            world.addParticle(ParticleType.REDSTONE, d + h, e, f + i, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i)).set(LOCKED, false).set(DELAY, 1 + (i >> 2));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        return i | blockState.get(DELAY) - 1 << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DELAY, LOCKED);
    }
}


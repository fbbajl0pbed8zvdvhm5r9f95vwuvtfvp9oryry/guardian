package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Instrument;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class NoteBlock extends Block {
    public static final EnumProperty<Instrument> INSTRUMENT = net.minecraft.state.property.Properties.INSTRUMENT;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final IntegerProperty NOTE = net.minecraft.state.property.Properties.NOTE;

    public NoteBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(INSTRUMENT, Instrument.HARP).set(NOTE, 0).set(POWERED, false));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(INSTRUMENT, Instrument.byNeighborState(blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().down())));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction == Direction.DOWN
            ? blockState.set(INSTRUMENT, Instrument.byNeighborState(blockState2))
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        boolean bl = world.hasNeighborSignal(blockPos);
        if (bl != blockState.get(POWERED)) {
            if (bl) {
                this.playNote(world, blockPos);
            }

            world.setBlockState(blockPos, blockState.set(POWERED, bl), 3);
        }
    }

    private void playNote(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos.up()).isAir()) {
            world.addBlockEvent(blockPos, this, 0, 0);
        }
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
        if (world.isClient) {
            return true;
        }

        blockState = blockState.m_70434050(NOTE);
        world.setBlockState(blockPos, blockState, 3);
        this.playNote(world, blockPos);
        playerEntity.incrementStat(Stats.NOTE_BLOCKS_TUNED);
        return true;
    }

    @Override
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (!world.isClient) {
            this.playNote(world, blockPos);
            playerEntity.incrementStat(Stats.NOTE_BLOCKS_PLAYED);
        }
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        int k = blockState.get(NOTE);
        float f = (float)Math.pow(2.0, (k - 12) / 12.0);
        world.playSound(null, blockPos, blockState.get(INSTRUMENT).getSound(), SoundCategory.RECORDS, 3.0F, f);
        world.addParticle(ParticleTypes.NOTE, blockPos.getX() + 0.5, blockPos.getY() + 1.2, blockPos.getZ() + 0.5, k / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INSTRUMENT, POWERED, NOTE);
    }
}


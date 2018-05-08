package net.minecraft.block;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.tick.TickPriority;

public class ComparatorBlock extends DiodeBlock implements BlockEntityProvider {
    public static final EnumProperty<ComparatorBlock.Mode> MODE = EnumProperty.of("mode", ComparatorBlock.Mode.class);

    public ComparatorBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(MODE, ComparatorBlock.Mode.COMPARE));
        this.hasBlockEntity = true;
    }

    @Override
    protected int getDelay(BlockState blockState) {
        return 2;
    }

    @Override
    protected int getOutputSignal(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        return blockEntity instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)blockEntity).getOutputSignal() : 0;
    }

    private int calculateOutputSignal(World world, BlockPos blockPos, BlockState blockState) {
        return blockState.get(MODE) == ComparatorBlock.Mode.SUBTRACT
            ? Math.max(this.getInputSignal(world, blockPos, blockState) - this.getInputSignalFromSides(world, blockPos, blockState), 0)
            : this.getInputSignal(world, blockPos, blockState);
    }

    @Override
    protected boolean shouldBePowered(World world, BlockPos blockPos, BlockState blockState) {
        int i = this.getInputSignal(world, blockPos, blockState);
        if (i >= 15) {
            return true;
        } else {
            return i == 0 ? false : i >= this.getInputSignalFromSides(world, blockPos, blockState);
        }
    }

    @Override
    protected int getInputSignal(World world, BlockPos blockPos, BlockState blockState) {
        int i = super.getInputSignal(world, blockPos, blockState);
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.isAnalogSignalSource()) {
            i = blockState2.getAnalogSignal(world, blockPos2);
        } else if (i < 15 && blockState2.isSolid()) {
            blockPos2 = blockPos2.offset(direction);
            blockState2 = world.getBlockState(blockPos2);
            if (blockState2.isAnalogSignalSource()) {
                i = blockState2.getAnalogSignal(world, blockPos2);
            } else if (blockState2.isAir()) {
                ItemFrameEntity itemFrameEntity = this.getItemFrame(world, direction, blockPos2);
                if (itemFrameEntity != null) {
                    i = itemFrameEntity.getAnalogSignal();
                }
            }
        }

        return i;
    }

    @Nullable
    private ItemFrameEntity getItemFrame(World world, final Direction direction, BlockPos blockPos) {
        List<ItemFrameEntity> list = world.getEntitiesOfType(
            ItemFrameEntity.class,
            new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1),
            new Predicate<Entity>() {
                public boolean test(@Nullable Entity entity) {
                    return entity != null && entity.getHorizontalFacing() == direction;
                }
            }
        );
        return list.size() == 1 ? list.get(0) : null;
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
        if (!playerEntity.abilities.canModifyWorld) {
            return false;
        }

        blockState = blockState.next(MODE);
        float i = blockState.get(MODE) == ComparatorBlock.Mode.SUBTRACT ? 0.55F : 0.5F;
        world.playSound(playerEntity, blockPos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.3F, i);
        world.setBlockState(blockPos, blockState, 2);
        this.updateOutputState(world, blockPos, blockState);
        return true;
    }

    @Override
    protected void checkOutputState(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.getBlockTicks().willTickThisTick(blockPos, this)) {
            int i = this.calculateOutputSignal(world, blockPos, blockState);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            int j = blockEntity instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)blockEntity).getOutputSignal() : 0;
            if (i != j || blockState.get(POWERED) != this.shouldBePowered(world, blockPos, blockState)) {
                TickPriority tickPriority = this.shouldPrioritize(world, blockPos, blockState) ? TickPriority.HIGH : TickPriority.NORMAL;
                world.getBlockTicks().scheduleTick(blockPos, this, 2, tickPriority);
            }
        }
    }

    private void updateOutputState(World world, BlockPos blockPos, BlockState blockState) {
        int i = this.calculateOutputSignal(world, blockPos, blockState);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        int j = 0;
        if (blockEntity instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity comparatorBlockEntity = (ComparatorBlockEntity)blockEntity;
            j = comparatorBlockEntity.getOutputSignal();
            comparatorBlockEntity.setOutputSignal(i);
        }

        if (j != i || blockState.get(MODE) == ComparatorBlock.Mode.COMPARE) {
            boolean bl = this.shouldBePowered(world, blockPos, blockState);
            boolean bl2 = blockState.get(POWERED);
            if (bl2 && !bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, false), 2);
            } else if (!bl2 && bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, true), 2);
            }

            this.updateNeighbors(world, blockPos, blockState);
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.updateOutputState(world, blockPos, blockState);
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        super.doEvent(blockState, world, blockPos, i, j);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity != null && blockEntity.doEvent(i, j);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new ComparatorBlockEntity();
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MODE, POWERED);
    }

    public enum Mode implements StringSerializable {
        COMPARE("compare"),
        SUBTRACT("subtract");

        private final String key;

        Mode(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}


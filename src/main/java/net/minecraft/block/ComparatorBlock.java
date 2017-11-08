package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock implements BlockEntityProvider {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty<ComparatorBlock.Mode> MODE = EnumProperty.of("mode", ComparatorBlock.Mode.class);

    public ComparatorBlock(boolean bl) {
        super(bl);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(MODE, ComparatorBlock.Mode.COMPARE));
        this.hasBlockEntity = true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return I18n.translate("item.comparator.name");
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.COMPARATOR;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.COMPARATOR);
    }

    @Override
    protected int getDelay(BlockState blockState) {
        return 2;
    }

    @Override
    protected BlockState setUnpowered(BlockState blockState) {
        Boolean boolean_ = blockState.get(POWERED);
        ComparatorBlock.Mode mode = blockState.get(MODE);
        Direction direction = blockState.get(FACING);
        return Blocks.POWERED_COMPARATOR.defaultState().set(FACING, direction).set(POWERED, boolean_).set(MODE, mode);
    }

    @Override
    protected BlockState setPowered(BlockState blockState) {
        Boolean boolean_ = blockState.get(POWERED);
        ComparatorBlock.Mode mode = blockState.get(MODE);
        Direction direction = blockState.get(FACING);
        return Blocks.COMPARATOR.defaultState().set(FACING, direction).set(POWERED, boolean_).set(MODE, mode);
    }

    @Override
    protected boolean isPowered(BlockState blockState) {
        return this.powered || blockState.get(POWERED);
    }

    @Override
    protected int getOutputSignal(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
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
        }

        if (i == 0) {
            return false;
        }

        int j = this.getInputSignalFromSides(world, blockPos, blockState);
        return j == 0 ? true : i >= j;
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
            } else if (blockState2.getMaterial() == Material.AIR) {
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
                public boolean apply(@Nullable Entity entity) {
                    return entity != null && entity.getHorizontalFacing() == direction;
                }
            }
        );
        return list.size() == 1 ? list.get(0) : null;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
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
        if (!world.willTickThisTick(blockPos, this)) {
            int i = this.calculateOutputSignal(world, blockPos, blockState);
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            int j = blockEntity instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)blockEntity).getOutputSignal() : 0;
            if (i != j || this.isPowered(blockState) != this.shouldBePowered(world, blockPos, blockState)) {
                if (this.shouldPrioritize(world, blockPos, blockState)) {
                    world.scheduleTick(blockPos, this, 2, -1);
                } else {
                    world.scheduleTick(blockPos, this, 2, 0);
                }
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
            boolean bl2 = this.isPowered(blockState);
            if (bl2 && !bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, false), 2);
            } else if (!bl2 && bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, true), 2);
            }

            this.updateNeighbors(world, blockPos, blockState);
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (this.powered) {
            world.setBlockState(blockPos, this.setPowered(blockState).set(POWERED, true), 4);
        }

        this.updateOutputState(world, blockPos, blockState);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        world.setBlockEntity(blockPos, this.createBlockEntity(world, 0));
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        world.removeBlockEntity(blockPos);
        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        super.doEvent(blockState, world, blockPos, i, j);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity == null ? false : blockEntity.doEvent(i, j);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new ComparatorBlockEntity();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState()
            .set(FACING, Direction.byIdHorizontal(i))
            .set(POWERED, (i & 8) > 0)
            .set(MODE, (i & 4) > 0 ? ComparatorBlock.Mode.SUBTRACT : ComparatorBlock.Mode.COMPARE);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        if (blockState.get(MODE) == ComparatorBlock.Mode.SUBTRACT) {
            i |= 4;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, MODE, POWERED);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite()).set(POWERED, false).set(MODE, ComparatorBlock.Mode.COMPARE);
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


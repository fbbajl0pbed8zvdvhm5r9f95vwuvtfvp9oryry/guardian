package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithBlockEntity {
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");

    protected JukeboxBlock() {
        super(Material.WOOD, MapColor.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(HAS_RECORD, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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
        if (blockState.get(HAS_RECORD)) {
            this.removeRecord(world, blockPos, blockState);
            blockState = blockState.set(HAS_RECORD, false);
            world.setBlockState(blockPos, blockState, 2);
            return true;
        } else {
            return false;
        }
    }

    public void setRecord(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof JukeboxBlockEntity) {
            ((JukeboxBlockEntity)blockEntity).setRecord(itemStack.copy());
            world.setBlockState(blockPos, blockState.set(HAS_RECORD, true), 2);
        }
    }

    private void removeRecord(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof JukeboxBlockEntity) {
                JukeboxBlockEntity jukeboxBlockEntity = (JukeboxBlockEntity)blockEntity;
                ItemStack itemStack = jukeboxBlockEntity.getRecord();
                if (!itemStack.isEmpty()) {
                    world.doEvent(1010, blockPos, 0);
                    world.playGlobalSound(blockPos, null);
                    jukeboxBlockEntity.setRecord(ItemStack.EMPTY);
                    float f = 0.7F;
                    double d = world.random.nextFloat() * 0.7F + 0.15F;
                    double e = world.random.nextFloat() * 0.7F + 0.060000002F + 0.6;
                    double g = world.random.nextFloat() * 0.7F + 0.15F;
                    ItemStack itemStack2 = itemStack.copy();
                    ItemEntity itemEntity = new ItemEntity(world, blockPos.getX() + d, blockPos.getY() + e, blockPos.getZ() + g, itemStack2);
                    itemEntity.setDefaultPickUpDelay();
                    world.addEntity(itemEntity);
                }
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            this.removeRecord(world, blockPos, blockState);
            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!world.isClient) {
            super.dropItems(blockState, world, blockPos, f, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new JukeboxBlockEntity();
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof JukeboxBlockEntity) {
            Item item = ((JukeboxBlockEntity)blockEntity).getRecord().getItem();
            if (item instanceof MusicDiscItem) {
                return ((MusicDiscItem)item).getAnalogSignal();
            }
        }

        return 0;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_RECORD);
    }
}


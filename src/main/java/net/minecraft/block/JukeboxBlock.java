package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithBlockEntity {
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntitySlotFix(JukeboxBlock.JukeboxBlockEntity.class, "RecordItem"));
    }

    protected JukeboxBlock() {
        super(Material.WOOD, MapColor.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(HAS_RECORD, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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
        if (blockState.get(HAS_RECORD)) {
            this.removeRecord(world, blockPos, blockState);
            blockState = blockState.set(HAS_RECORD, false);
            world.setBlockState(blockPos, blockState, 2);
            this.m_24344740(world, blockPos, false);
            return true;
        } else {
            return false;
        }
    }

    public void m_24344740(World world, BlockPos blockPos, boolean bl) {
        for (LivingEntity livingEntity : world.getEntitiesOfType(LivingEntity.class, new Box(blockPos).expand(3.0))) {
            livingEntity.setRecordPlayingNearby(blockPos, bl);
        }
    }

    public void setRecord(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof JukeboxBlock.JukeboxBlockEntity) {
            ((JukeboxBlock.JukeboxBlockEntity)blockEntity).setRecord(itemStack.copy());
            world.setBlockState(blockPos, blockState.set(HAS_RECORD, true), 2);
        }
    }

    private void removeRecord(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof JukeboxBlock.JukeboxBlockEntity) {
                JukeboxBlock.JukeboxBlockEntity jukeboxBlockEntity = (JukeboxBlock.JukeboxBlockEntity)blockEntity;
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
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        this.removeRecord(world, blockPos, blockState);
        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient) {
            super.dropItems(world, blockPos, blockState, f, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new JukeboxBlock.JukeboxBlockEntity();
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof JukeboxBlock.JukeboxBlockEntity) {
            ItemStack itemStack = ((JukeboxBlock.JukeboxBlockEntity)blockEntity).getRecord();
            if (!itemStack.isEmpty()) {
                return Item.getId(itemStack.getItem()) + 1 - Item.getId(Items.RECORD_13);
            }
        }

        return 0;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(HAS_RECORD, i > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(HAS_RECORD) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_RECORD);
    }

    public static class JukeboxBlockEntity extends BlockEntity {
        private ItemStack record = ItemStack.EMPTY;

        @Override
        public void readNbt(NbtCompound nbtCompound) {
            super.readNbt(nbtCompound);
            if (nbtCompound.contains("RecordItem", 10)) {
                this.setRecord(new ItemStack(nbtCompound.getCompound("RecordItem")));
            } else if (nbtCompound.getInt("Record") > 0) {
                this.setRecord(new ItemStack(Item.byId(nbtCompound.getInt("Record"))));
            }
        }

        @Override
        public NbtCompound writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            if (!this.getRecord().isEmpty()) {
                nbtCompound.put("RecordItem", this.getRecord().writeNbt(new NbtCompound()));
            }

            return nbtCompound;
        }

        public ItemStack getRecord() {
            return this.record;
        }

        public void setRecord(ItemStack itemStack) {
            this.record = itemStack;
            this.markDirty();
        }
    }
}


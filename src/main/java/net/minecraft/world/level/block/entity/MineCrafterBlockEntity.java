package net.minecraft.world.level.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MineCraftingMenu;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.MineTravellingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.phys.Vec3;

public class MineCrafterBlockEntity extends BaseContainerBlockEntity implements StackedContentsCompatible {
    public static final int MAX_WORLD_EFFECTS = 50;
    public static final int EXPERIENCE_DONATION_CHUNK_SIZE = 20;
    public static final int WIN_EXPERIENCE = 60;
    protected NonNullList<ItemStack> items = NonNullList.withSize(99, ItemStack.EMPTY);
    @Nullable
    private BlockPos mineTravellingBlockPos;
    private int dropRewardsInTicks = 0;

    public MineCrafterBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.MINE_CRAFTER, blockPos, blockState);
    }

    public static int experienceRequiredForLevel(int i) {
        if (i >= 15) {
            return 2000 + (i - 10) * 400;
        } else {
            return i >= 5 ? 400 + (i - 5) * 160 : 100 + Math.max(0, i) * 60;
        }
    }

    public static int craftingSlotsForLevel(int i) {
        return Math.min(50, 3 + i);
    }

    public static int randomCraftingSlotsForLevel(int i) {
        return 1 + Mth.floor(craftingSlotsForLevel(i) / 3.0F);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compoundTag, this.items, provider);
        this.mineTravellingBlockPos = compoundTag.read("mine_travelling_block_pos", BlockPos.CODEC).filter(Level::isInSpawnableBounds).orElse(null);
        this.dropRewardsInTicks = compoundTag.getIntOr("drop_rewards_in_ticks", 0);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        compoundTag.storeNullable("mine_travelling_block_pos", BlockPos.CODEC, this.mineTravellingBlockPos);
        compoundTag.putInt("drop_rewards_in_ticks", this.dropRewardsInTicks);
        ContainerHelper.saveAllItems(compoundTag, this.items, provider);
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, MineCrafterBlockEntity mineCrafterBlockEntity) {
        if (level instanceof ServerLevel serverLevel) {
            boolean bl = false;
            if (mineCrafterBlockEntity.dropRewardsInTicks > 0) {
                mineCrafterBlockEntity.dropRewardsInTicks--;
                if (mineCrafterBlockEntity.dropRewardsInTicks == 0) {
                    mineCrafterBlockEntity.dispenseRewards(serverLevel, blockPos);
                    mineCrafterBlockEntity.setChanged();
                }
            }

            if (mineCrafterBlockEntity.mineTravellingBlockPos != null) {
                ItemStack itemStack = mineCrafterBlockEntity.items.getFirst();
                if (itemStack != null) {
                    boolean bl2 = itemStack.get(DataComponents.MINE_ACTIVE) != null;
                    Boolean boolean_ = itemStack.get(DataComponents.MINE_COMPLETED);
                    if (bl2
                        && boolean_ == null
                        && level.getBlockEntity(mineCrafterBlockEntity.mineTravellingBlockPos) instanceof MineTravellingBlockEntity mineTravellingBlockEntity) {
                        ServerLevel serverLevel3 = serverLevel.theGame().getLevel(mineTravellingBlockEntity.getTargetDimension());
                        if (serverLevel3 != null && serverLevel3.isMine() && serverLevel3.isMineCompleted()) {
                            itemStack.set(DataComponents.MINE_COMPLETED, serverLevel3.isMineWon());
                            itemStack.remove(DataComponents.MINE_ACTIVE);
                            level.destroyBlock(mineCrafterBlockEntity.mineTravellingBlockPos, false, null);
                            mineCrafterBlockEntity.mineTravellingBlockPos = null;
                            mineCrafterBlockEntity.dropRewardsInTicks = 20;
                            bl = true;
                        }
                    }
                } else {
                    mineCrafterBlockEntity.mineTravellingBlockPos = null;
                    bl = true;
                }
            }

            if (bl) {
                setChanged(level, blockPos, blockState);
            }
        }
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> nonNullList) {
        this.items = nonNullList;
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items.set(i, itemStack);
        itemStack.limitSize(this.getMaxStackSize(itemStack));
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemStack) {
        return i != 0;
    }

    @Override
    public void fillStackedContents(StackedItemContents stackedItemContents) {
        for (ItemStack itemStack : this.items) {
            stackedItemContents.accountStack(itemStack);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.mine_crafter");
    }

    @Override
    protected AbstractContainerMenu createMenu(int i, Inventory inventory) {
        return new MineCraftingMenu(
            i,
            inventory,
            ContainerLevelAccess.create(this.getLevel(), this.getBlockPos()),
            this,
            resourceKey -> this.makeMineTravellingBlock(this.getLevel(), this.getBlockPos(), resourceKey),
            this.getAdditionalData()
        );
    }

    private void makeMineTravellingBlock(Level level, BlockPos blockPos, ResourceKey<LevelStem> resourceKey) {
        this.mineTravellingBlockPos = blockPos.above();
        MineTravellingBlock.createBlock(level, blockPos.above(), resourceKey, false);
        this.setChanged();
    }

    public static List<Integer> getAdditionalData(ServerLevel serverLevel) {
        int i = serverLevel.getMineCrafterLevel();
        int j = serverLevel.getMineCrafterExp();
        return List.of(i, j);
    }

    @Override
    public List<Integer> getAdditionalData() {
        return this.getLevel() instanceof ServerLevel serverLevel ? getAdditionalData(serverLevel) : super.getAdditionalData();
    }

    @Override
    public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
        if (this.getLevel() instanceof ServerLevel serverLevel) {
            int i = randomCraftingSlotsForLevel(serverLevel.getMineCrafterLevel());

            for (int j = 0; j < i + 1; j++) {
                this.items.set(j, ItemStack.EMPTY);
            }
        }

        super.preRemoveSideEffects(blockPos, blockState);
    }

    public void dispenseRewards(ServerLevel serverLevel, BlockPos blockPos) {
        ItemStack itemStack = this.getItem(0);
        Boolean boolean_ = itemStack.get(DataComponents.MINE_COMPLETED);
        if (boolean_ != null) {
            boolean bl = boolean_;
            ItemStack itemStack2 = itemStack.copyWithCount(1);
            ItemEntity itemEntity = new ItemEntity(serverLevel, blockPos.getX(), blockPos.getY() + 2.5 + 1.0E-5F, blockPos.getZ(), itemStack2);
            Vec3 vec3 = new Vec3(
                (serverLevel.random.nextDouble() * 0.2F - 0.1F) * 2.0,
                serverLevel.random.nextDouble() * 0.4,
                (serverLevel.random.nextDouble() * 0.2F - 0.1F) * 2.0
            );
            itemEntity.push(vec3);
            serverLevel.addFreshEntity(itemEntity);
            serverLevel.playSound(null, blockPos, bl ? SoundEvents.UI_LOOM_TAKE_RESULT : SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.dropRewards(blockPos);
            this.getItems().forEach(itemStackx -> itemStackx.setCount(0));
        }
    }
}


package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CrafterBlockEntity extends RandomizableContainerBlockEntity implements CraftingContainer {
    public static final int CONTAINER_WIDTH = 3;
    public static final int CONTAINER_HEIGHT = 3;
    public static final int CONTAINER_SIZE = 9;
    public static final int SLOT_DISABLED = 1;
    public static final int SLOT_ENABLED = 0;
    public static final int DATA_TRIGGERED = 9;
    public static final int NUM_DATA = 10;
    private NonNullList<ItemStack> items;
    private int craftingTicksRemaining;
    protected final ContainerData containerData;

    public CrafterBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.CRAFTER, blockPos, blockState);
        this.items = NonNullList.withSize(9, ItemStack.EMPTY);
        this.craftingTicksRemaining = 0;
        this.containerData = new ContainerData() {
            private final int[] slotStates = new int[9];
            private int triggered = 0;

            public int get(int i) {
                return i == 9 ? this.triggered : this.slotStates[i];
            }

            public void set(int i, int j) {
                if (i == 9) {
                    this.triggered = j;
                } else {
                    this.slotStates[i] = j;
                }

            }

            public int getCount() {
                return 10;
            }
        };
    }

    protected Component getDefaultName() {
        return Component.translatable("container.crafter");
    }

    protected AbstractContainerMenu createMenu(int i, Inventory inventory) {
        return new CrafterMenu(i, inventory, this, this.containerData);
    }

    public void setSlotState(int i, boolean bl) {
        if (this.slotCanBeDisabled(i)) {
            this.containerData.set(i, bl ? 0 : 1);
            this.setChanged();
        }
    }

    public boolean isSlotDisabled(int i) {
        if (i >= 0 && i < 9) {
            return this.containerData.get(i) == 1;
        } else {
            return false;
        }
    }

    public boolean canPlaceItem(int i, ItemStack itemStack) {
        if (this.containerData.get(i) == 1) {
            return false;
        } else {
            ItemStack itemStack2 = (ItemStack)this.items.get(i);
            int j = itemStack2.getCount();
            if (j >= itemStack2.getMaxStackSize()) {
                return false;
            } else if (itemStack2.isEmpty()) {
                return true;
            } else {
                return !this.smallerStackExist(j, itemStack2, i);
            }
        }
    }

    private boolean smallerStackExist(int i, ItemStack itemStack, int j) {
        for(int k = j + 1; k < 9; ++k) {
            if (!this.isSlotDisabled(k)) {
                ItemStack itemStack2 = this.getItem(k);
                if (itemStack2.isEmpty() || itemStack2.getCount() < i && ItemStack.isSameItemSameTags(itemStack2, itemStack)) {
                    return true;
                }
            }
        }

        return false;
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.craftingTicksRemaining = compoundTag.getInt("crafting_ticks_remaining");
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(compoundTag)) {
            ContainerHelper.loadAllItems(compoundTag, this.items);
        }

        int[] is = compoundTag.getIntArray("disabled_slots");

        for(int i = 0; i < 9; ++i) {
            this.containerData.set(i, 0);
        }

        int[] var7 = is;
        int var4 = is.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            int j = var7[var5];
            if (this.slotCanBeDisabled(j)) {
                this.containerData.set(j, 1);
            }
        }

        this.containerData.set(9, compoundTag.getInt("triggered"));
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
        if (!this.trySaveLootTable(compoundTag)) {
            ContainerHelper.saveAllItems(compoundTag, this.items);
        }

        this.addDisabledSlots(compoundTag);
        this.addTriggered(compoundTag);
    }

    public int getContainerSize() {
        return 9;
    }

    public boolean isEmpty() {
        Iterator var1 = this.items.iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = (ItemStack)var1.next();
        } while(itemStack.isEmpty());

        return false;
    }

    public ItemStack getItem(int i) {
        return (ItemStack)this.items.get(i);
    }

    public void setItem(int i, ItemStack itemStack) {
        if (this.isSlotDisabled(i)) {
            this.setSlotState(i, true);
        }

        super.setItem(i, itemStack);
    }

    public boolean stillValid(Player player) {
        if (this.level != null && this.level.getBlockEntity(this.worldPosition) == this) {
            return !(player.distanceToSqr((double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5) > 64.0);
        } else {
            return false;
        }
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    protected void setItems(NonNullList<ItemStack> nonNullList) {
        this.items = nonNullList;
    }

    public int getWidth() {
        return 3;
    }

    public int getHeight() {
        return 3;
    }

    public void fillStackedContents(StackedContents stackedContents) {
        Iterator var2 = this.items.iterator();

        while(var2.hasNext()) {
            ItemStack itemStack = (ItemStack)var2.next();
            stackedContents.accountSimpleStack(itemStack);
        }

    }

    private void addDisabledSlots(CompoundTag compoundTag) {
        IntList intList = new IntArrayList();

        for(int i = 0; i < 9; ++i) {
            if (this.isSlotDisabled(i)) {
                intList.add(i);
            }
        }

        compoundTag.putIntArray("disabled_slots", (List)intList);
    }

    private void addTriggered(CompoundTag compoundTag) {
        compoundTag.putInt("triggered", this.containerData.get(9));
    }

    public void setTriggered(boolean bl) {
        this.containerData.set(9, bl ? 1 : 0);
    }

    @VisibleForTesting
    public boolean isTriggered() {
        return this.containerData.get(9) == 1;
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, CrafterBlockEntity crafterBlockEntity) {
        int i = crafterBlockEntity.craftingTicksRemaining - 1;
        if (i >= 0) {
            crafterBlockEntity.craftingTicksRemaining = i;
            if (i == 0) {
                level.setBlock(blockPos, (BlockState)blockState.setValue(CrafterBlock.CRAFTING, false), 3);
            }

        }
    }

    public void setCraftingTicksRemaining(int i) {
        this.craftingTicksRemaining = i;
    }

    public int getRedstoneSignal() {
        int i = 0;

        for(int j = 0; j < this.getContainerSize(); ++j) {
            ItemStack itemStack = this.getItem(j);
            if (!itemStack.isEmpty() || this.isSlotDisabled(j)) {
                ++i;
            }
        }

        return i;
    }

    private boolean slotCanBeDisabled(int i) {
        return i > -1 && i < 9 && ((ItemStack)this.items.get(i)).isEmpty();
    }
}


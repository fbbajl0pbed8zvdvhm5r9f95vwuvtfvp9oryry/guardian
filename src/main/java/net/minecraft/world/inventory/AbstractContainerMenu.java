package net.minecraft.world.inventory;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class AbstractContainerMenu {
    private final NonNullList<ItemStack> lastSlots = NonNullList.create();
    public final List<Slot> slots = Lists.newArrayList();
    private final List<DataSlot> dataSlots = Lists.newArrayList();
    @Nullable
    private final MenuType<?> menuType;
    public final int containerId;
    @Environment(EnvType.CLIENT)
    private short changeUid;
    private int quickcraftType = -1;
    private int quickcraftStatus;
    private final Set<Slot> quickcraftSlots = Sets.newHashSet();
    private final List<ContainerListener> containerListeners = Lists.newArrayList();
    private final Set<Player> unSynchedPlayers = Sets.newHashSet();

    protected AbstractContainerMenu(@Nullable MenuType<?> menuType, int containerId) {
        this.menuType = menuType;
        this.containerId = containerId;
    }

    protected static boolean stillValid(ContainerLevelAccess levelPos, Player player, Block targetBlock) {
        return levelPos.evaluate(
            (level, blockPos) -> !level.getBlockState(blockPos).is(targetBlock)
                ? false
                : player.distanceToSqr(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
            true
        );
    }

    public MenuType<?> getType() {
        if (this.menuType == null) {
            throw new UnsupportedOperationException("Unable to construct this menu by type");
        } else {
            return this.menuType;
        }
    }

    protected static void checkContainerSize(Container inventory, int minSize) {
        int i = inventory.getContainerSize();
        if (i < minSize) {
            throw new IllegalArgumentException("Container size " + i + " is smaller than expected " + minSize);
        }
    }

    protected static void checkContainerDataCount(ContainerData intArray, int minSize) {
        int i = intArray.getCount();
        if (i < minSize) {
            throw new IllegalArgumentException("Container data count " + i + " is smaller than expected " + minSize);
        }
    }

    /**
     * Adds an item slot to this container
     */
    protected Slot addSlot(Slot slot) {
        slot.index = this.slots.size();
        this.slots.add(slot);
        this.lastSlots.add(ItemStack.EMPTY);
        return slot;
    }

    protected DataSlot addDataSlot(DataSlot intValue) {
        this.dataSlots.add(intValue);
        return intValue;
    }

    protected void addDataSlots(ContainerData array) {
        for (int i = 0; i < array.getCount(); i++) {
            this.addDataSlot(DataSlot.forContainer(array, i));
        }
    }

    public void addSlotListener(ContainerListener listener) {
        if (!this.containerListeners.contains(listener)) {
            this.containerListeners.add(listener);
            listener.refreshContainer(this, this.getItems());
            this.broadcastChanges();
        }
    }

    /**
     * Remove the given Listener. Method name is for legacy.
     */
    @Environment(EnvType.CLIENT)
    public void removeSlotListener(ContainerListener listener) {
        this.containerListeners.remove(listener);
    }

    /**
     * returns a list if itemStacks, for each slot.
     */
    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> nonNullList = NonNullList.create();

        for (int i = 0; i < this.slots.size(); i++) {
            nonNullList.add(this.slots.get(i).getItem());
        }

        return nonNullList;
    }

    /**
     * Looks for changes made in the container, sends them to every listener.
     */
    public void broadcastChanges() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            ItemStack itemStack2 = this.lastSlots.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                ItemStack itemStack3 = itemStack.copy();
                this.lastSlots.set(i, itemStack3);

                for (ContainerListener containerListener : this.containerListeners) {
                    containerListener.slotChanged(this, i, itemStack3);
                }
            }
        }

        for (int j = 0; j < this.dataSlots.size(); j++) {
            DataSlot dataSlot = this.dataSlots.get(j);
            if (dataSlot.checkAndClearUpdateFlag()) {
                for (ContainerListener containerListener2 : this.containerListeners) {
                    containerListener2.setContainerData(this, j, dataSlot.get());
                }
            }
        }
    }

    /**
     * Handles the given Button-click on the server, currently only used by enchanting. Name is for legacy.
     */
    public boolean clickMenuButton(Player player, int id) {
        return false;
    }

    public Slot getSlot(int slotId) {
        return this.slots.get(slotId);
    }

    /**
     * Handle when the stack in slot {@code index} is shift-clicked. Normally this moves the stack between the player inventory and the other inventory(s).
     */
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        return slot != null ? slot.getItem() : ItemStack.EMPTY;
    }

    public ItemStack clicked(int slotId, int dragType, ClickType clickType, Player player) {
        try {
            return this.doClick(slotId, dragType, clickType, player);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable(exception, "Container click");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> this.menuType != null ? Registry.MENU.getKey(this.menuType).toString() : "<no type>");
            crashReportCategory.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
            crashReportCategory.setDetail("Slot Count", this.slots.size());
            crashReportCategory.setDetail("Slot", slotId);
            crashReportCategory.setDetail("Button", dragType);
            crashReportCategory.setDetail("Type", clickType);
            throw new ReportedException(crashReport);
        }
    }

    private ItemStack doClick(int slotId, int dragType, ClickType clickType, Player player) {
        ItemStack itemStack = ItemStack.EMPTY;
        Inventory inventory = player.inventory;
        if (clickType == ClickType.QUICK_CRAFT) {
            int i = this.quickcraftStatus;
            this.quickcraftStatus = getQuickcraftHeader(dragType);
            if ((i != 1 || this.quickcraftStatus != 2) && i != this.quickcraftStatus) {
                this.resetQuickCraft();
            } else if (inventory.getCarried().isEmpty()) {
                this.resetQuickCraft();
            } else if (this.quickcraftStatus == 0) {
                this.quickcraftType = getQuickcraftType(dragType);
                if (isValidQuickcraftType(this.quickcraftType, player)) {
                    this.quickcraftStatus = 1;
                    this.quickcraftSlots.clear();
                } else {
                    this.resetQuickCraft();
                }
            } else if (this.quickcraftStatus == 1) {
                Slot slot = this.slots.get(slotId);
                ItemStack itemStack2 = inventory.getCarried();
                if (slot != null
                    && canItemQuickReplace(slot, itemStack2, true)
                    && slot.mayPlace(itemStack2)
                    && (this.quickcraftType == 2 || itemStack2.getCount() > this.quickcraftSlots.size())
                    && this.canDragTo(slot)) {
                    this.quickcraftSlots.add(slot);
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    ItemStack itemStack3 = inventory.getCarried().copy();
                    int j = inventory.getCarried().getCount();

                    for (Slot slot2 : this.quickcraftSlots) {
                        ItemStack itemStack4 = inventory.getCarried();
                        if (slot2 != null
                            && canItemQuickReplace(slot2, itemStack4, true)
                            && slot2.mayPlace(itemStack4)
                            && (this.quickcraftType == 2 || itemStack4.getCount() >= this.quickcraftSlots.size())
                            && this.canDragTo(slot2)) {
                            ItemStack itemStack5 = itemStack3.copy();
                            int k = slot2.hasItem() ? slot2.getItem().getCount() : 0;
                            getQuickCraftSlotCount(this.quickcraftSlots, this.quickcraftType, itemStack5, k);
                            int l = Math.min(itemStack5.getMaxStackSize(), slot2.getMaxStackSize(itemStack5));
                            if (itemStack5.getCount() > l) {
                                itemStack5.setCount(l);
                            }

                            j -= itemStack5.getCount() - k;
                            slot2.set(itemStack5);
                        }
                    }

                    itemStack3.setCount(j);
                    inventory.setCarried(itemStack3);
                }

                this.resetQuickCraft();
            } else {
                this.resetQuickCraft();
            }
        } else if (this.quickcraftStatus != 0) {
            this.resetQuickCraft();
        } else if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (dragType == 0 || dragType == 1)) {
            if (slotId == -999) {
                if (!inventory.getCarried().isEmpty()) {
                    if (dragType == 0) {
                        player.drop(inventory.getCarried(), true);
                        inventory.setCarried(ItemStack.EMPTY);
                    }

                    if (dragType == 1) {
                        player.drop(inventory.getCarried().split(1), true);
                    }
                }
            } else if (clickType == ClickType.QUICK_MOVE) {
                if (slotId < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot3 = this.slots.get(slotId);
                if (slot3 == null || !slot3.mayPickup(player)) {
                    return ItemStack.EMPTY;
                }

                for (ItemStack itemStack6 = this.quickMoveStack(player, slotId);
                    !itemStack6.isEmpty() && ItemStack.isSame(slot3.getItem(), itemStack6);
                    itemStack6 = this.quickMoveStack(player, slotId)
                ) {
                    itemStack = itemStack6.copy();
                }
            } else {
                if (slotId < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot4 = this.slots.get(slotId);
                if (slot4 != null) {
                    ItemStack itemStack7 = slot4.getItem();
                    ItemStack itemStack8 = inventory.getCarried();
                    if (!itemStack7.isEmpty()) {
                        itemStack = itemStack7.copy();
                    }

                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty() && slot4.mayPlace(itemStack8)) {
                            int m = dragType == 0 ? itemStack8.getCount() : 1;
                            if (m > slot4.getMaxStackSize(itemStack8)) {
                                m = slot4.getMaxStackSize(itemStack8);
                            }

                            slot4.set(itemStack8.split(m));
                        }
                    } else if (slot4.mayPickup(player)) {
                        if (itemStack8.isEmpty()) {
                            if (itemStack7.isEmpty()) {
                                slot4.set(ItemStack.EMPTY);
                                inventory.setCarried(ItemStack.EMPTY);
                            } else {
                                int n = dragType == 0 ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                                inventory.setCarried(slot4.remove(n));
                                if (itemStack7.isEmpty()) {
                                    slot4.set(ItemStack.EMPTY);
                                }

                                slot4.onTake(player, inventory.getCarried());
                            }
                        } else if (slot4.mayPlace(itemStack8)) {
                            if (consideredTheSameItem(itemStack7, itemStack8)) {
                                int o = dragType == 0 ? itemStack8.getCount() : 1;
                                if (o > slot4.getMaxStackSize(itemStack8) - itemStack7.getCount()) {
                                    o = slot4.getMaxStackSize(itemStack8) - itemStack7.getCount();
                                }

                                if (o > itemStack8.getMaxStackSize() - itemStack7.getCount()) {
                                    o = itemStack8.getMaxStackSize() - itemStack7.getCount();
                                }

                                itemStack8.shrink(o);
                                itemStack7.grow(o);
                            } else if (itemStack8.getCount() <= slot4.getMaxStackSize(itemStack8)) {
                                slot4.set(itemStack8);
                                inventory.setCarried(itemStack7);
                            }
                        } else if (itemStack8.getMaxStackSize() > 1 && consideredTheSameItem(itemStack7, itemStack8) && !itemStack7.isEmpty()) {
                            int p = itemStack7.getCount();
                            if (p + itemStack8.getCount() <= itemStack8.getMaxStackSize()) {
                                itemStack8.grow(p);
                                itemStack7 = slot4.remove(p);
                                if (itemStack7.isEmpty()) {
                                    slot4.set(ItemStack.EMPTY);
                                }

                                slot4.onTake(player, inventory.getCarried());
                            }
                        }
                    }

                    slot4.setChanged();
                }
            }
        } else if (clickType == ClickType.SWAP) {
            Slot slot5 = this.slots.get(slotId);
            ItemStack itemStack9 = inventory.getItem(dragType);
            ItemStack itemStack10 = slot5.getItem();
            if (!itemStack9.isEmpty() || !itemStack10.isEmpty()) {
                if (itemStack9.isEmpty()) {
                    if (slot5.mayPickup(player)) {
                        inventory.setItem(dragType, itemStack10);
                        slot5.onSwapCraft(itemStack10.getCount());
                        slot5.set(ItemStack.EMPTY);
                        slot5.onTake(player, itemStack10);
                    }
                } else if (itemStack10.isEmpty()) {
                    if (slot5.mayPlace(itemStack9)) {
                        int q = slot5.getMaxStackSize(itemStack9);
                        if (itemStack9.getCount() > q) {
                            slot5.set(itemStack9.split(q));
                        } else {
                            slot5.set(itemStack9);
                            inventory.setItem(dragType, ItemStack.EMPTY);
                        }
                    }
                } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack9)) {
                    int r = slot5.getMaxStackSize(itemStack9);
                    if (itemStack9.getCount() > r) {
                        slot5.set(itemStack9.split(r));
                        slot5.onTake(player, itemStack10);
                        if (!inventory.add(itemStack10)) {
                            player.drop(itemStack10, true);
                        }
                    } else {
                        slot5.set(itemStack9);
                        inventory.setItem(dragType, itemStack10);
                        slot5.onTake(player, itemStack10);
                    }
                }
            }
        } else if (clickType == ClickType.CLONE && player.abilities.instabuild && inventory.getCarried().isEmpty() && slotId >= 0) {
            Slot slot6 = this.slots.get(slotId);
            if (slot6 != null && slot6.hasItem()) {
                ItemStack itemStack11 = slot6.getItem().copy();
                itemStack11.setCount(itemStack11.getMaxStackSize());
                inventory.setCarried(itemStack11);
            }
        } else if (clickType == ClickType.THROW && inventory.getCarried().isEmpty() && slotId >= 0) {
            Slot slot7 = this.slots.get(slotId);
            if (slot7 != null && slot7.hasItem() && slot7.mayPickup(player)) {
                ItemStack itemStack12 = slot7.remove(dragType == 0 ? 1 : slot7.getItem().getCount());
                slot7.onTake(player, itemStack12);
                player.drop(itemStack12, true);
            }
        } else if (clickType == ClickType.PICKUP_ALL && slotId >= 0) {
            Slot slot8 = this.slots.get(slotId);
            ItemStack itemStack13 = inventory.getCarried();
            if (!itemStack13.isEmpty() && (slot8 == null || !slot8.hasItem() || !slot8.mayPickup(player))) {
                int s = dragType == 0 ? 0 : this.slots.size() - 1;
                int t = dragType == 0 ? 1 : -1;

                for (int u = 0; u < 2; u++) {
                    for (int v = s; v >= 0 && v < this.slots.size() && itemStack13.getCount() < itemStack13.getMaxStackSize(); v += t) {
                        Slot slot9 = this.slots.get(v);
                        if (slot9.hasItem()
                            && canItemQuickReplace(slot9, itemStack13, true)
                            && slot9.mayPickup(player)
                            && this.canTakeItemForPickAll(itemStack13, slot9)) {
                            ItemStack itemStack14 = slot9.getItem();
                            if (u != 0 || itemStack14.getCount() != itemStack14.getMaxStackSize()) {
                                int w = Math.min(itemStack13.getMaxStackSize() - itemStack13.getCount(), itemStack14.getCount());
                                ItemStack itemStack15 = slot9.remove(w);
                                itemStack13.grow(w);
                                if (itemStack15.isEmpty()) {
                                    slot9.set(ItemStack.EMPTY);
                                }

                                slot9.onTake(player, itemStack15);
                            }
                        }
                    }
                }
            }

            this.broadcastChanges();
        }

        return itemStack;
    }

    public static boolean consideredTheSameItem(ItemStack stack1, ItemStack stack2) {
        return stack1.getItem() == stack2.getItem() && ItemStack.tagMatches(stack1, stack2);
    }

    /**
     * Called to determine if the current slot is valid for the stack merging (double-click) code. The stack passed in is null for the initial slot that was double-clicked.
     */
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return true;
    }

    /**
     * Called when the container is closed.
     */
    public void removed(Player player) {
        Inventory inventory = player.inventory;
        if (!inventory.getCarried().isEmpty()) {
            player.drop(inventory.getCarried(), false);
            inventory.setCarried(ItemStack.EMPTY);
        }
    }

    protected void clearContainer(Player player, Level level, Container container) {
        if (!player.isAlive() || player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected()) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                player.drop(container.removeItemNoUpdate(i), false);
            }
        } else {
            for (int j = 0; j < container.getContainerSize(); j++) {
                player.inventory.placeItemBackInInventory(level, container.removeItemNoUpdate(j));
            }
        }
    }

    /**
     * Callback for when the crafting matrix is changed.
     */
    public void slotsChanged(Container inventory) {
        this.broadcastChanges();
    }

    /**
     * Puts an ItemStack in a slot.
     */
    public void setItem(int slotID, ItemStack stack) {
        this.getSlot(slotID).set(stack);
    }

    public void setData(int id, int data) {
        this.dataSlots.get(id).set(data);
    }

    @Environment(EnvType.CLIENT)
    public void setAll(List<ItemStack> stacks) {
        for (int i = 0; i < stacks.size(); i++) {
            this.getSlot(i).set(stacks.get(i));
        }
    }

    @Environment(EnvType.CLIENT)
    public short backup(Inventory playerInventory) {
        this.changeUid++;
        return this.changeUid;
    }

    public boolean isSynched(Player player) {
        return !this.unSynchedPlayers.contains(player);
    }

    public void setSynched(Player player, boolean isSynched) {
        if (isSynched) {
            this.unSynchedPlayers.remove(player);
        } else {
            this.unSynchedPlayers.add(player);
        }
    }

    /**
     * Determines whether supplied player can use this container
     */
    public abstract boolean stillValid(Player player);

    /**
     * Merges provided ItemStack with the first avaliable one in the container/player inventor between minIndex (included) and maxIndex (excluded). Args : stack, minIndex, maxIndex, negativDirection. [!] the Container implementation do not check if the item is valid for the slot
     */
    protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {
        boolean bl = false;
        int i = startIndex;
        if (reverseDirection) {
            i = endIndex - 1;
        }

        if (stack.isStackable()) {
            while (!stack.isEmpty() && (reverseDirection ? i >= startIndex : i < endIndex)) {
                Slot slot = this.slots.get(i);
                ItemStack itemStack = slot.getItem();
                if (!itemStack.isEmpty() && consideredTheSameItem(stack, itemStack)) {
                    int j = itemStack.getCount() + stack.getCount();
                    if (j <= stack.getMaxStackSize()) {
                        stack.setCount(0);
                        itemStack.setCount(j);
                        slot.setChanged();
                        bl = true;
                    } else if (itemStack.getCount() < stack.getMaxStackSize()) {
                        stack.shrink(stack.getMaxStackSize() - itemStack.getCount());
                        itemStack.setCount(stack.getMaxStackSize());
                        slot.setChanged();
                        bl = true;
                    }
                }

                if (reverseDirection) {
                    i--;
                } else {
                    i++;
                }
            }
        }

        if (!stack.isEmpty()) {
            if (reverseDirection) {
                i = endIndex - 1;
            } else {
                i = startIndex;
            }

            while (reverseDirection ? i >= startIndex : i < endIndex) {
                Slot slot2 = this.slots.get(i);
                ItemStack itemStack2 = slot2.getItem();
                if (itemStack2.isEmpty() && slot2.mayPlace(stack)) {
                    if (stack.getCount() > slot2.getMaxStackSize()) {
                        slot2.set(stack.split(slot2.getMaxStackSize()));
                    } else {
                        slot2.set(stack.split(stack.getCount()));
                    }

                    slot2.setChanged();
                    bl = true;
                    break;
                }

                if (reverseDirection) {
                    i--;
                } else {
                    i++;
                }
            }
        }

        return bl;
    }

    /**
     * Extracts the drag mode. Args : eventButton. Return (0 : evenly split, 1 : one item by slot, 2 : not used ?)
     */
    public static int getQuickcraftType(int eventButton) {
        return eventButton >> 2 & 3;
    }

    /**
     * Args : clickedButton, Returns (0 : start drag, 1 : add slot, 2 : end drag)
     */
    public static int getQuickcraftHeader(int clickedButton) {
        return clickedButton & 3;
    }

    @Environment(EnvType.CLIENT)
    public static int getQuickcraftMask(int quickCraftingHeader, int quickCraftingType) {
        return quickCraftingHeader & 3 | (quickCraftingType & 3) << 2;
    }

    public static boolean isValidQuickcraftType(int dragMode, Player player) {
        if (dragMode == 0) {
            return true;
        } else {
            return dragMode == 1 ? true : dragMode == 2 && player.abilities.instabuild;
        }
    }

    /**
     * Reset the drag fields
     */
    protected void resetQuickCraft() {
        this.quickcraftStatus = 0;
        this.quickcraftSlots.clear();
    }

    /**
     * Checks if it's possible to add the given itemstack to the given slot.
     */
    public static boolean canItemQuickReplace(@Nullable Slot slot, ItemStack stack, boolean stackSizeMatters) {
        boolean bl = slot == null || !slot.hasItem();
        return !bl && stack.sameItem(slot.getItem()) && ItemStack.tagMatches(slot.getItem(), stack)
            ? slot.getItem().getCount() + (stackSizeMatters ? 0 : stack.getCount()) <= stack.getMaxStackSize()
            : bl;
    }

    /**
     * Compute the new stack size, Returns the stack with the new size. Args : dragSlots, dragMode, dragStack, slotStackSize
     */
    public static void getQuickCraftSlotCount(Set<Slot> dragSlots, int dragMode, ItemStack stack, int slotStackSize) {
        switch (dragMode) {
            case 0:
                stack.setCount(Mth.floor((float)stack.getCount() / dragSlots.size()));
                break;
            case 1:
                stack.setCount(1);
                break;
            case 2:
                stack.setCount(stack.getItem().getMaxStackSize());
        }

        stack.grow(slotStackSize);
    }

    /**
     * Returns true if the player can "drag-spilt" items into this slot,. returns true by default. Called to check if the slot can be added to a list of Slots to split the held ItemStack across.
     */
    public boolean canDragTo(Slot slot) {
        return true;
    }

    /**
     * Like the version that takes an inventory. If the given TileEntity is not an Inventory, 0 is returned instead.
     */
    public static int getRedstoneSignalFromBlockEntity(@Nullable BlockEntity te) {
        return te instanceof Container ? getRedstoneSignalFromContainer((Container)te) : 0;
    }

    public static int getRedstoneSignalFromContainer(@Nullable Container inv) {
        if (inv == null) {
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < inv.getContainerSize(); j++) {
            ItemStack itemStack = inv.getItem(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getCount() / Math.min(inv.getMaxStackSize(), itemStack.getMaxStackSize());
                i++;
            }
        }

        f /= inv.getContainerSize();
        return Mth.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


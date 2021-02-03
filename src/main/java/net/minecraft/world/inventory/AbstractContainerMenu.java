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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class AbstractContainerMenu {
    private final NonNullList<ItemStack> lastSlots = NonNullList.create();
    public final NonNullList<Slot> slots = NonNullList.create();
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

    protected AbstractContainerMenu(@Nullable MenuType<?> menuType, int i) {
        this.menuType = menuType;
        this.containerId = i;
    }

    protected static boolean stillValid(ContainerLevelAccess containerLevelAccess, Player player, Block block) {
        return containerLevelAccess.evaluate(
            (level, blockPos) -> !level.getBlockState(blockPos).is(block)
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

    protected static void checkContainerSize(Container container, int i) {
        int j = container.getContainerSize();
        if (j < i) {
            throw new IllegalArgumentException("Container size " + j + " is smaller than expected " + i);
        }
    }

    protected static void checkContainerDataCount(ContainerData containerData, int i) {
        int j = containerData.getCount();
        if (j < i) {
            throw new IllegalArgumentException("Container data count " + j + " is smaller than expected " + i);
        }
    }

    protected Slot addSlot(Slot slot) {
        slot.index = this.slots.size();
        this.slots.add(slot);
        this.lastSlots.add(ItemStack.EMPTY);
        return slot;
    }

    protected DataSlot addDataSlot(DataSlot dataSlot) {
        this.dataSlots.add(dataSlot);
        return dataSlot;
    }

    protected void addDataSlots(ContainerData containerData) {
        for (int i = 0; i < containerData.getCount(); i++) {
            this.addDataSlot(DataSlot.forContainer(containerData, i));
        }
    }

    public void addSlotListener(ContainerListener containerListener) {
        if (!this.containerListeners.contains(containerListener)) {
            this.containerListeners.add(containerListener);
            containerListener.refreshContainer(this, this.getItems());
            this.broadcastChanges();
        }
    }

    @Environment(EnvType.CLIENT)
    public void removeSlotListener(ContainerListener containerListener) {
        this.containerListeners.remove(containerListener);
    }

    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> nonNullList = NonNullList.create();

        for (int i = 0; i < this.slots.size(); i++) {
            nonNullList.add(this.slots.get(i).getItem());
        }

        return nonNullList;
    }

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

    public boolean clickMenuButton(Player player, int i) {
        return false;
    }

    public Slot getSlot(int i) {
        return this.slots.get(i);
    }

    public ItemStack quickMoveStack(Player player, int i) {
        return this.slots.get(i).getItem();
    }

    public ItemStack clicked(int i, int j, ClickType clickType, Player player) {
        try {
            return this.doClick(i, j, clickType, player);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable(exception, "Container click");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> this.menuType != null ? Registry.MENU.getKey(this.menuType).toString() : "<no type>");
            crashReportCategory.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
            crashReportCategory.setDetail("Slot Count", this.slots.size());
            crashReportCategory.setDetail("Slot", i);
            crashReportCategory.setDetail("Button", j);
            crashReportCategory.setDetail("Type", clickType);
            throw new ReportedException(crashReport);
        }
    }

    private ItemStack doClick(int i, int j, ClickType clickType, Player player) {
        ItemStack itemStack = ItemStack.EMPTY;
        Inventory inventory = player.getInventory();
        if (clickType == ClickType.QUICK_CRAFT) {
            int k = this.quickcraftStatus;
            this.quickcraftStatus = getQuickcraftHeader(j);
            if ((k != 1 || this.quickcraftStatus != 2) && k != this.quickcraftStatus) {
                this.resetQuickCraft();
            } else if (inventory.getCarried().isEmpty()) {
                this.resetQuickCraft();
            } else if (this.quickcraftStatus == 0) {
                this.quickcraftType = getQuickcraftType(j);
                if (isValidQuickcraftType(this.quickcraftType, player)) {
                    this.quickcraftStatus = 1;
                    this.quickcraftSlots.clear();
                } else {
                    this.resetQuickCraft();
                }
            } else if (this.quickcraftStatus == 1) {
                Slot slot = this.slots.get(i);
                ItemStack itemStack2 = inventory.getCarried();
                if (canItemQuickReplace(slot, itemStack2, true)
                    && slot.mayPlace(itemStack2)
                    && (this.quickcraftType == 2 || itemStack2.getCount() > this.quickcraftSlots.size())
                    && this.canDragTo(slot)) {
                    this.quickcraftSlots.add(slot);
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        int l = this.quickcraftSlots.iterator().next().index;
                        this.resetQuickCraft();
                        return this.doClick(l, this.quickcraftType, ClickType.PICKUP, player);
                    }

                    ItemStack itemStack3 = inventory.getCarried().copy();
                    int m = inventory.getCarried().getCount();

                    for (Slot slot2 : this.quickcraftSlots) {
                        ItemStack itemStack4 = inventory.getCarried();
                        if (slot2 != null
                            && canItemQuickReplace(slot2, itemStack4, true)
                            && slot2.mayPlace(itemStack4)
                            && (this.quickcraftType == 2 || itemStack4.getCount() >= this.quickcraftSlots.size())
                            && this.canDragTo(slot2)) {
                            ItemStack itemStack5 = itemStack3.copy();
                            int n = slot2.hasItem() ? slot2.getItem().getCount() : 0;
                            getQuickCraftSlotCount(this.quickcraftSlots, this.quickcraftType, itemStack5, n);
                            int o = Math.min(itemStack5.getMaxStackSize(), slot2.getMaxStackSize(itemStack5));
                            if (itemStack5.getCount() > o) {
                                itemStack5.setCount(o);
                            }

                            m -= itemStack5.getCount() - n;
                            slot2.set(itemStack5);
                        }
                    }

                    itemStack3.setCount(m);
                    inventory.setCarried(itemStack3);
                }

                this.resetQuickCraft();
            } else {
                this.resetQuickCraft();
            }
        } else if (this.quickcraftStatus != 0) {
            this.resetQuickCraft();
        } else if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (j == 0 || j == 1)) {
            ClickAction clickAction = j == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY;
            if (i == -999) {
                if (!inventory.getCarried().isEmpty()) {
                    if (clickAction == ClickAction.PRIMARY) {
                        player.drop(inventory.getCarried(), true);
                        inventory.setCarried(ItemStack.EMPTY);
                    } else {
                        player.drop(inventory.getCarried().split(1), true);
                    }
                }
            } else if (clickType == ClickType.QUICK_MOVE) {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot3 = this.slots.get(i);
                if (!slot3.mayPickup(player)) {
                    return ItemStack.EMPTY;
                }

                for (ItemStack itemStack6 = this.quickMoveStack(player, i);
                    !itemStack6.isEmpty() && ItemStack.isSame(slot3.getItem(), itemStack6);
                    itemStack6 = this.quickMoveStack(player, i)
                ) {
                    itemStack = itemStack6.copy();
                }
            } else {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot4 = this.slots.get(i);
                ItemStack itemStack7 = slot4.getItem();
                ItemStack itemStack8 = inventory.getCarried();
                if (!itemStack7.isEmpty()) {
                    itemStack = itemStack7.copy();
                }

                player.updateTutorialInventoryAction(itemStack8, slot4.getItem(), clickAction);
                if (!itemStack8.overrideStackedOnOther(slot4, clickAction, inventory)
                    && !itemStack7.overrideOtherStackedOnMe(itemStack8, slot4, clickAction, inventory)) {
                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty()) {
                            int p = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
                            inventory.setCarried(slot4.safeInsert(itemStack8, p));
                        }
                    } else if (slot4.mayPickup(player)) {
                        if (itemStack8.isEmpty()) {
                            int q = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                            inventory.setCarried(slot4.safeTake(q, Integer.MAX_VALUE, player));
                        } else if (slot4.mayPlace(itemStack8)) {
                            if (ItemStack.isSameItemSameTags(itemStack7, itemStack8)) {
                                int r = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
                                inventory.setCarried(slot4.safeInsert(itemStack8, r));
                            } else if (itemStack8.getCount() <= slot4.getMaxStackSize(itemStack8)) {
                                slot4.set(itemStack8);
                                inventory.setCarried(itemStack7);
                            }
                        } else if (ItemStack.isSameItemSameTags(itemStack7, itemStack8)) {
                            ItemStack itemStack9 = slot4.safeTake(itemStack7.getCount(), itemStack8.getMaxStackSize() - itemStack8.getCount(), player);
                            itemStack8.grow(itemStack9.getCount());
                        }
                    }
                }

                slot4.setChanged();
            }
        } else if (clickType == ClickType.SWAP) {
            Slot slot5 = this.slots.get(i);
            ItemStack itemStack10 = inventory.getItem(j);
            ItemStack itemStack11 = slot5.getItem();
            if (!itemStack10.isEmpty() || !itemStack11.isEmpty()) {
                if (itemStack10.isEmpty()) {
                    if (slot5.mayPickup(player)) {
                        inventory.setItem(j, itemStack11);
                        slot5.onSwapCraft(itemStack11.getCount());
                        slot5.set(ItemStack.EMPTY);
                        slot5.onTake(player, itemStack11);
                    }
                } else if (itemStack11.isEmpty()) {
                    if (slot5.mayPlace(itemStack10)) {
                        int s = slot5.getMaxStackSize(itemStack10);
                        if (itemStack10.getCount() > s) {
                            slot5.set(itemStack10.split(s));
                        } else {
                            slot5.set(itemStack10);
                            inventory.setItem(j, ItemStack.EMPTY);
                        }
                    }
                } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack10)) {
                    int t = slot5.getMaxStackSize(itemStack10);
                    if (itemStack10.getCount() > t) {
                        slot5.set(itemStack10.split(t));
                        slot5.onTake(player, itemStack11);
                        if (!inventory.add(itemStack11)) {
                            player.drop(itemStack11, true);
                        }
                    } else {
                        slot5.set(itemStack10);
                        inventory.setItem(j, itemStack11);
                        slot5.onTake(player, itemStack11);
                    }
                }
            }
        } else if (clickType == ClickType.CLONE && player.getAbilities().instabuild && inventory.getCarried().isEmpty() && i >= 0) {
            Slot slot6 = this.slots.get(i);
            if (slot6.hasItem()) {
                ItemStack itemStack12 = slot6.getItem().copy();
                itemStack12.setCount(itemStack12.getMaxStackSize());
                inventory.setCarried(itemStack12);
            }
        } else if (clickType == ClickType.THROW && inventory.getCarried().isEmpty() && i >= 0) {
            Slot slot7 = this.slots.get(i);
            int u = j == 0 ? 1 : slot7.getItem().getCount();
            ItemStack itemStack13 = slot7.safeTake(u, Integer.MAX_VALUE, player);
            player.drop(itemStack13, true);
        } else if (clickType == ClickType.PICKUP_ALL && i >= 0) {
            Slot slot8 = this.slots.get(i);
            ItemStack itemStack14 = inventory.getCarried();
            if (!itemStack14.isEmpty() && (!slot8.hasItem() || !slot8.mayPickup(player))) {
                int v = j == 0 ? 0 : this.slots.size() - 1;
                int w = j == 0 ? 1 : -1;

                for (int x = 0; x < 2; x++) {
                    for (int y = v; y >= 0 && y < this.slots.size() && itemStack14.getCount() < itemStack14.getMaxStackSize(); y += w) {
                        Slot slot9 = this.slots.get(y);
                        if (slot9.hasItem()
                            && canItemQuickReplace(slot9, itemStack14, true)
                            && slot9.mayPickup(player)
                            && this.canTakeItemForPickAll(itemStack14, slot9)) {
                            ItemStack itemStack15 = slot9.getItem();
                            if (x != 0 || itemStack15.getCount() != itemStack15.getMaxStackSize()) {
                                ItemStack itemStack16 = slot9.safeTake(itemStack15.getCount(), itemStack14.getMaxStackSize() - itemStack14.getCount(), player);
                                itemStack14.grow(itemStack16.getCount());
                            }
                        }
                    }
                }
            }

            this.broadcastChanges();
        }

        return itemStack;
    }

    public boolean canTakeItemForPickAll(ItemStack itemStack, Slot slot) {
        return true;
    }

    public void removed(Player player) {
        Inventory inventory = player.getInventory();
        if (!inventory.getCarried().isEmpty()) {
            player.drop(inventory.getCarried(), false);
            inventory.setCarried(ItemStack.EMPTY);
        }
    }

    protected void clearContainer(Player player, Container container) {
        if (!player.isAlive() || player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected()) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                player.drop(container.removeItemNoUpdate(i), false);
            }
        } else {
            for (int j = 0; j < container.getContainerSize(); j++) {
                Inventory inventory = player.getInventory();
                if (inventory.player instanceof ServerPlayer) {
                    inventory.placeItemBackInInventory(container.removeItemNoUpdate(j));
                }
            }
        }
    }

    public void slotsChanged(Container container) {
        this.broadcastChanges();
    }

    public void setItem(int i, ItemStack itemStack) {
        this.getSlot(i).set(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public void setAll(List<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            this.getSlot(i).set(list.get(i));
        }
    }

    public void setData(int i, int j) {
        this.dataSlots.get(i).set(j);
    }

    public boolean isSynched(Player player) {
        return !this.unSynchedPlayers.contains(player);
    }

    @Environment(EnvType.CLIENT)
    public short backup(Inventory inventory) {
        this.changeUid++;
        return this.changeUid;
    }

    public void setSynched(Player player, boolean bl) {
        if (bl) {
            this.unSynchedPlayers.remove(player);
        } else {
            this.unSynchedPlayers.add(player);
        }
    }

    public abstract boolean stillValid(Player player);

    protected boolean moveItemStackTo(ItemStack itemStack, int i, int j, boolean bl) {
        boolean bl2 = false;
        int k = i;
        if (bl) {
            k = j - 1;
        }

        if (itemStack.isStackable()) {
            while (!itemStack.isEmpty() && (bl ? k >= i : k < j)) {
                Slot slot = this.slots.get(k);
                ItemStack itemStack2 = slot.getItem();
                if (!itemStack2.isEmpty() && ItemStack.isSameItemSameTags(itemStack, itemStack2)) {
                    int l = itemStack2.getCount() + itemStack.getCount();
                    if (l <= itemStack.getMaxStackSize()) {
                        itemStack.setCount(0);
                        itemStack2.setCount(l);
                        slot.setChanged();
                        bl2 = true;
                    } else if (itemStack2.getCount() < itemStack.getMaxStackSize()) {
                        itemStack.shrink(itemStack.getMaxStackSize() - itemStack2.getCount());
                        itemStack2.setCount(itemStack.getMaxStackSize());
                        slot.setChanged();
                        bl2 = true;
                    }
                }

                if (bl) {
                    k--;
                } else {
                    k++;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            if (bl) {
                k = j - 1;
            } else {
                k = i;
            }

            while (bl ? k >= i : k < j) {
                Slot slot2 = this.slots.get(k);
                ItemStack itemStack3 = slot2.getItem();
                if (itemStack3.isEmpty() && slot2.mayPlace(itemStack)) {
                    if (itemStack.getCount() > slot2.getMaxStackSize()) {
                        slot2.set(itemStack.split(slot2.getMaxStackSize()));
                    } else {
                        slot2.set(itemStack.split(itemStack.getCount()));
                    }

                    slot2.setChanged();
                    bl2 = true;
                    break;
                }

                if (bl) {
                    k--;
                } else {
                    k++;
                }
            }
        }

        return bl2;
    }

    public static int getQuickcraftType(int i) {
        return i >> 2 & 3;
    }

    public static int getQuickcraftHeader(int i) {
        return i & 3;
    }

    public static boolean isValidQuickcraftType(int i, Player player) {
        if (i == 0) {
            return true;
        } else {
            return i == 1 ? true : i == 2 && player.getAbilities().instabuild;
        }
    }

    @Environment(EnvType.CLIENT)
    public static int getQuickcraftMask(int i, int j) {
        return i & 3 | (j & 3) << 2;
    }

    protected void resetQuickCraft() {
        this.quickcraftStatus = 0;
        this.quickcraftSlots.clear();
    }

    public static boolean canItemQuickReplace(@Nullable Slot slot, ItemStack itemStack, boolean bl) {
        boolean bl2 = slot == null || !slot.hasItem();
        return !bl2 && ItemStack.isSameItemSameTags(itemStack, slot.getItem())
            ? slot.getItem().getCount() + (bl ? 0 : itemStack.getCount()) <= itemStack.getMaxStackSize()
            : bl2;
    }

    public static void getQuickCraftSlotCount(Set<Slot> set, int i, ItemStack itemStack, int j) {
        switch (i) {
            case 0:
                itemStack.setCount(Mth.floor((float)itemStack.getCount() / set.size()));
                break;
            case 1:
                itemStack.setCount(1);
                break;
            case 2:
                itemStack.setCount(itemStack.getItem().getMaxStackSize());
        }

        itemStack.grow(j);
    }

    public boolean canDragTo(Slot slot) {
        return true;
    }

    public static int getRedstoneSignalFromBlockEntity(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof Container ? getRedstoneSignalFromContainer((Container)blockEntity) : 0;
    }

    public static int getRedstoneSignalFromContainer(@Nullable Container container) {
        if (container == null) {
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < container.getContainerSize(); j++) {
            ItemStack itemStack = container.getItem(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getCount() / Math.min(container.getMaxStackSize(), itemStack.getMaxStackSize());
                i++;
            }
        }

        f /= container.getContainerSize();
        return Mth.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


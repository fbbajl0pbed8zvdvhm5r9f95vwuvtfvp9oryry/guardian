package net.minecraft.world.inventory;

import com.google.common.base.Suppliers;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.Table;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.Logger;

public abstract class AbstractContainerMenu {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int SLOT_CLICKED_OUTSIDE = -999;
    public static final int QUICKCRAFT_TYPE_CHARITABLE = 0;
    public static final int QUICKCRAFT_TYPE_GREEDY = 1;
    public static final int QUICKCRAFT_TYPE_CLONE = 2;
    public static final int QUICKCRAFT_HEADER_START = 0;
    public static final int QUICKCRAFT_HEADER_CONTINUE = 1;
    public static final int QUICKCRAFT_HEADER_END = 2;
    public static final int CARRIED_SLOT_SIZE = Integer.MAX_VALUE;
    private final NonNullList<ItemStack> lastSlots = NonNullList.create();
    public final NonNullList<Slot> slots = NonNullList.create();
    private final List<DataSlot> dataSlots = Lists.newArrayList();
    private ItemStack carried = ItemStack.EMPTY;
    private final NonNullList<ItemStack> remoteSlots = NonNullList.create();
    private final IntList remoteDataSlots = new IntArrayList();
    private ItemStack remoteCarried = ItemStack.EMPTY;
    private int stateId;
    @Nullable
    private final MenuType<?> menuType;
    public final int containerId;
    private int quickcraftType = -1;
    private int quickcraftStatus;
    private final Set<Slot> quickcraftSlots = Sets.newHashSet();
    private final List<ContainerListener> containerListeners = Lists.newArrayList();
    @Nullable
    private ContainerSynchronizer synchronizer;
    private boolean suppressRemoteUpdates;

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

    public boolean isValidSlotIndex(int i) {
        return i == -1 || i == -999 || i < this.slots.size();
    }

    protected Slot addSlot(Slot slot) {
        slot.index = this.slots.size();
        this.slots.add(slot);
        this.lastSlots.add(ItemStack.EMPTY);
        this.remoteSlots.add(ItemStack.EMPTY);
        return slot;
    }

    protected DataSlot addDataSlot(DataSlot dataSlot) {
        this.dataSlots.add(dataSlot);
        this.remoteDataSlots.add(0);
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
            this.broadcastChanges();
        }
    }

    public void setSynchronizer(ContainerSynchronizer containerSynchronizer) {
        this.synchronizer = containerSynchronizer;
        this.sendAllDataToRemote();
    }

    public void sendAllDataToRemote() {
        int i = 0;

        for (int j = this.slots.size(); i < j; i++) {
            this.remoteSlots.set(i, this.slots.get(i).getItem().copy());
        }

        this.remoteCarried = this.getCarried().copy();
        i = 0;

        for (int l = this.dataSlots.size(); i < l; i++) {
            this.remoteDataSlots.set(i, this.dataSlots.get(i).get());
        }

        if (this.synchronizer != null) {
            this.synchronizer.sendInitialData(this, this.remoteSlots, this.remoteCarried, this.remoteDataSlots.toIntArray());
        }
    }

    public void removeSlotListener(ContainerListener containerListener) {
        this.containerListeners.remove(containerListener);
    }

    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> nonNullList = NonNullList.create();

        for (Slot slot : this.slots) {
            nonNullList.add(slot.getItem());
        }

        return nonNullList;
    }

    public void broadcastChanges() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            Supplier<ItemStack> supplier = Suppliers.memoize(itemStack::copy);
            this.triggerSlotListeners(i, itemStack, supplier);
            this.synchronizeSlotToRemote(i, itemStack, supplier);
        }

        this.synchronizeCarriedToRemote();

        for (int j = 0; j < this.dataSlots.size(); j++) {
            DataSlot dataSlot = this.dataSlots.get(j);
            int k = dataSlot.get();
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(j, k);
            }

            this.synchronizeDataSlotToRemote(j, k);
        }
    }

    public void broadcastFullState() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            this.triggerSlotListeners(i, itemStack, itemStack::copy);
        }

        for (int j = 0; j < this.dataSlots.size(); j++) {
            DataSlot dataSlot = this.dataSlots.get(j);
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(j, dataSlot.get());
            }
        }

        this.sendAllDataToRemote();
    }

    private void updateDataSlotListeners(int i, int j) {
        for (ContainerListener containerListener : this.containerListeners) {
            containerListener.dataChanged(this, i, j);
        }
    }

    private void triggerSlotListeners(int i, ItemStack itemStack, Supplier<ItemStack> supplier) {
        ItemStack itemStack2 = this.lastSlots.get(i);
        if (!ItemStack.matches(itemStack2, itemStack)) {
            ItemStack itemStack3 = supplier.get();
            this.lastSlots.set(i, itemStack3);

            for (ContainerListener containerListener : this.containerListeners) {
                containerListener.slotChanged(this, i, itemStack3);
            }
        }
    }

    private void synchronizeSlotToRemote(int i, ItemStack itemStack, Supplier<ItemStack> supplier) {
        if (!this.suppressRemoteUpdates) {
            ItemStack itemStack2 = this.remoteSlots.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                ItemStack itemStack3 = supplier.get();
                this.remoteSlots.set(i, itemStack3);
                if (this.synchronizer != null) {
                    this.synchronizer.sendSlotChange(this, i, itemStack3);
                }
            }
        }
    }

    private void synchronizeDataSlotToRemote(int i, int j) {
        if (!this.suppressRemoteUpdates) {
            int k = this.remoteDataSlots.getInt(i);
            if (k != j) {
                this.remoteDataSlots.set(i, j);
                if (this.synchronizer != null) {
                    this.synchronizer.sendDataChange(this, i, j);
                }
            }
        }
    }

    private void synchronizeCarriedToRemote() {
        if (!this.suppressRemoteUpdates) {
            if (!ItemStack.matches(this.getCarried(), this.remoteCarried)) {
                this.remoteCarried = this.getCarried().copy();
                if (this.synchronizer != null) {
                    this.synchronizer.sendCarriedChange(this, this.remoteCarried);
                }
            }
        }
    }

    public void setRemoteSlot(int i, ItemStack itemStack) {
        this.remoteSlots.set(i, itemStack.copy());
    }

    public void setRemoteSlotNoCopy(int i, ItemStack itemStack) {
        if (i >= 0 && i < this.remoteSlots.size()) {
            this.remoteSlots.set(i, itemStack);
        } else {
            LOGGER.debug("Incorrect slot index: {} available slots: {}", i, this.remoteSlots.size());
        }
    }

    public void setRemoteCarried(ItemStack itemStack) {
        this.remoteCarried = itemStack.copy();
    }

    public boolean clickMenuButton(Player player, int i) {
        return false;
    }

    public Slot getSlot(int i) {
        return this.slots.get(i);
    }

    public abstract ItemStack quickMoveStack(Player player, int i);

    public void clicked(int i, int j, ClickType clickType, Player player) {
        try {
            this.doClick(i, j, clickType, player);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable(exception, "Container click");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> this.menuType != null ? BuiltInRegistries.MENU.getKey(this.menuType).toString() : "<no type>");
            crashReportCategory.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
            crashReportCategory.setDetail("Slot Count", this.slots.size());
            crashReportCategory.setDetail("Slot", i);
            crashReportCategory.setDetail("Button", j);
            crashReportCategory.setDetail("Type", clickType);
            throw new ReportedException(crashReport);
        }
    }

    private void doClick(int i, int j, ClickType clickType, Player player) {
        Inventory inventory = player.getInventory();
        if (clickType == ClickType.QUICK_CRAFT) {
            int k = this.quickcraftStatus;
            this.quickcraftStatus = getQuickcraftHeader(j);
            if ((k != 1 || this.quickcraftStatus != 2) && k != this.quickcraftStatus) {
                this.resetQuickCraft();
            } else if (this.getCarried().isEmpty()) {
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
                ItemStack itemStack = this.getCarried();
                if (canItemQuickReplace(slot, itemStack, true)
                    && slot.mayPlace(itemStack)
                    && (this.quickcraftType == 2 || itemStack.getCount() > this.quickcraftSlots.size())
                    && this.canDragTo(slot)) {
                    this.quickcraftSlots.add(slot);
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        int l = this.quickcraftSlots.iterator().next().index;
                        this.resetQuickCraft();
                        this.doClick(l, this.quickcraftType, ClickType.PICKUP, player);
                        return;
                    }

                    ItemStack itemStack2 = this.getCarried().copy();
                    int m = this.getCarried().getCount();

                    for (Slot slot2 : this.quickcraftSlots) {
                        ItemStack itemStack3 = this.getCarried();
                        if (slot2 != null
                            && canItemQuickReplace(slot2, itemStack3, true)
                            && slot2.mayPlace(itemStack3)
                            && (this.quickcraftType == 2 || itemStack3.getCount() >= this.quickcraftSlots.size())
                            && this.canDragTo(slot2)) {
                            ItemStack itemStack4 = itemStack2.copy();
                            int n = slot2.hasItem() ? slot2.getItem().getCount() : 0;
                            getQuickCraftSlotCount(this.quickcraftSlots, this.quickcraftType, itemStack4, n);
                            int o = Math.min(itemStack4.getMaxStackSize(), slot2.getMaxStackSize(itemStack4));
                            if (itemStack4.getCount() > o) {
                                itemStack4.setCount(o);
                            }

                            m -= itemStack4.getCount() - n;
                            slot2.setByPlayer(itemStack4);
                        }
                    }

                    itemStack2.setCount(m);
                    this.setCarried(itemStack2);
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
                if (!this.getCarried().isEmpty()) {
                    if (clickAction == ClickAction.PRIMARY) {
                        player.drop(this.getCarried(), true);
                        this.setCarried(ItemStack.EMPTY);
                    } else {
                        player.drop(this.getCarried().split(1), true);
                    }
                }
            } else if (clickType == ClickType.QUICK_MOVE) {
                if (i < 0) {
                    return;
                }

                Slot slot3 = this.slots.get(i);
                if (!slot3.mayPickup(player)) {
                    return;
                }

                ItemStack itemStack5 = this.quickMoveStack(player, i);

                while (!itemStack5.isEmpty() && ItemStack.isSame(slot3.getItem(), itemStack5)) {
                    itemStack5 = this.quickMoveStack(player, i);
                }
            } else {
                if (i < 0) {
                    return;
                }

                Slot slot4 = this.slots.get(i);
                ItemStack itemStack6 = slot4.getItem();
                ItemStack itemStack7 = this.getCarried();
                player.updateTutorialInventoryAction(itemStack7, slot4.getItem(), clickAction);
                if (!this.tryItemClickBehaviourOverride(player, clickAction, slot4, itemStack6, itemStack7)) {
                    if (itemStack6.isEmpty()) {
                        if (!itemStack7.isEmpty()) {
                            int p = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : 1;
                            this.setCarried(slot4.safeInsert(itemStack7, p));
                        }
                    } else if (slot4.mayPickup(player)) {
                        if (itemStack7.isEmpty()) {
                            int q = clickAction == ClickAction.PRIMARY ? itemStack6.getCount() : (itemStack6.getCount() + 1) / 2;
                            Optional<ItemStack> optional = slot4.tryRemove(q, Integer.MAX_VALUE, player);
                            optional.ifPresent(itemStack -> {
                                this.setCarried(itemStack);
                                slot4.onTake(player, itemStack);
                            });
                        } else if (slot4.mayPlace(itemStack7)) {
                            if (ItemStack.isSameItemSameTags(itemStack6, itemStack7)) {
                                int r = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : 1;
                                this.setCarried(slot4.safeInsert(itemStack7, r));
                            } else if (itemStack7.getCount() <= slot4.getMaxStackSize(itemStack7)) {
                                this.setCarried(itemStack6);
                                slot4.setByPlayer(itemStack7);
                            }
                        } else if (ItemStack.isSameItemSameTags(itemStack6, itemStack7)) {
                            Optional<ItemStack> optional2 = slot4.tryRemove(itemStack6.getCount(), itemStack7.getMaxStackSize() - itemStack7.getCount(), player);
                            optional2.ifPresent(itemStack2 -> {
                                itemStack7.grow(itemStack2.getCount());
                                slot4.onTake(player, itemStack2);
                            });
                        }
                    }
                }

                slot4.setChanged();
            }
        } else if (clickType == ClickType.SWAP) {
            Slot slot5 = this.slots.get(i);
            ItemStack itemStack8 = inventory.getItem(j);
            ItemStack itemStack9 = slot5.getItem();
            if (!itemStack8.isEmpty() || !itemStack9.isEmpty()) {
                if (itemStack8.isEmpty()) {
                    if (slot5.mayPickup(player)) {
                        inventory.setItem(j, itemStack9);
                        slot5.onSwapCraft(itemStack9.getCount());
                        slot5.setByPlayer(ItemStack.EMPTY);
                        slot5.onTake(player, itemStack9);
                    }
                } else if (itemStack9.isEmpty()) {
                    if (slot5.mayPlace(itemStack8)) {
                        int s = slot5.getMaxStackSize(itemStack8);
                        if (itemStack8.getCount() > s) {
                            slot5.setByPlayer(itemStack8.split(s));
                        } else {
                            inventory.setItem(j, ItemStack.EMPTY);
                            slot5.setByPlayer(itemStack8);
                        }
                    }
                } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack8)) {
                    int t = slot5.getMaxStackSize(itemStack8);
                    if (itemStack8.getCount() > t) {
                        slot5.setByPlayer(itemStack8.split(t));
                        slot5.onTake(player, itemStack9);
                        if (!inventory.add(itemStack9)) {
                            player.drop(itemStack9, true);
                        }
                    } else {
                        inventory.setItem(j, itemStack9);
                        slot5.setByPlayer(itemStack8);
                        slot5.onTake(player, itemStack9);
                    }
                }
            }
        } else if (clickType == ClickType.CLONE && player.getAbilities().instabuild && this.getCarried().isEmpty() && i >= 0) {
            Slot slot6 = this.slots.get(i);
            if (slot6.hasItem()) {
                ItemStack itemStack10 = slot6.getItem().copy();
                itemStack10.setCount(itemStack10.getMaxStackSize());
                this.setCarried(itemStack10);
            }
        } else if (clickType == ClickType.THROW && this.getCarried().isEmpty() && i >= 0) {
            Slot slot7 = this.slots.get(i);
            int u = j == 0 ? 1 : slot7.getItem().getCount();
            ItemStack itemStack11 = slot7.safeTake(u, Integer.MAX_VALUE, player);
            player.drop(itemStack11, true);
        } else if (clickType == ClickType.PICKUP_ALL && i >= 0) {
            Slot slot8 = this.slots.get(i);
            ItemStack itemStack12 = this.getCarried();
            if (!itemStack12.isEmpty() && (!slot8.hasItem() || !slot8.mayPickup(player))) {
                int v = j == 0 ? 0 : this.slots.size() - 1;
                int w = j == 0 ? 1 : -1;

                for (int x = 0; x < 2; x++) {
                    for (int y = v; y >= 0 && y < this.slots.size() && itemStack12.getCount() < itemStack12.getMaxStackSize(); y += w) {
                        Slot slot9 = this.slots.get(y);
                        if (slot9.hasItem()
                            && canItemQuickReplace(slot9, itemStack12, true)
                            && slot9.mayPickup(player)
                            && this.canTakeItemForPickAll(itemStack12, slot9)) {
                            ItemStack itemStack13 = slot9.getItem();
                            if (x != 0 || itemStack13.getCount() != itemStack13.getMaxStackSize()) {
                                ItemStack itemStack14 = slot9.safeTake(itemStack13.getCount(), itemStack12.getMaxStackSize() - itemStack12.getCount(), player);
                                itemStack12.grow(itemStack14.getCount());
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean tryItemClickBehaviourOverride(Player player, ClickAction clickAction, Slot slot, ItemStack itemStack, ItemStack itemStack2) {
        FeatureFlagSet featureFlagSet = player.getLevel().enabledFeatures();
        return itemStack2.isItemEnabled(featureFlagSet) && itemStack2.overrideStackedOnOther(slot, clickAction, player)
            ? true
            : itemStack.isItemEnabled(featureFlagSet)
                && itemStack.overrideOtherStackedOnMe(itemStack2, slot, clickAction, player, this.createCarriedSlotAccess());
    }

    private SlotAccess createCarriedSlotAccess() {
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return AbstractContainerMenu.this.getCarried();
            }

            @Override
            public boolean set(ItemStack itemStack) {
                AbstractContainerMenu.this.setCarried(itemStack);
                return true;
            }
        };
    }

    public boolean canTakeItemForPickAll(ItemStack itemStack, Slot slot) {
        return true;
    }

    public void removed(Player player) {
        if (player instanceof ServerPlayer) {
            ItemStack itemStack = this.getCarried();
            if (!itemStack.isEmpty()) {
                if (player.isAlive() && !((ServerPlayer)player).hasDisconnected()) {
                    player.getInventory().placeItemBackInInventory(itemStack);
                } else {
                    player.drop(itemStack, false);
                }

                this.setCarried(ItemStack.EMPTY);
            }
        }
    }

    public void safeDropItem(Player player, ItemStack itemStack) {
        if (player.isAlive() && !(player instanceof ServerPlayer serverPlayer && serverPlayer.hasDisconnected())) {
            if (player instanceof ServerPlayer) {
                player.getInventory().placeItemBackInInventory(itemStack);
            }
        } else {
            player.drop(itemStack, false);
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

    public void setItem(int i, int j, ItemStack itemStack) {
        this.getSlot(i).set(itemStack);
        this.stateId = j;
    }

    public void initializeContents(int i, List<ItemStack> list, ItemStack itemStack) {
        for (int j = 0; j < list.size(); j++) {
            this.getSlot(j).set(list.get(j));
        }

        this.carried = itemStack;
        this.stateId = i;
    }

    public void setData(int i, int j) {
        this.dataSlots.get(i).set(j);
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
                        slot2.setByPlayer(itemStack.split(slot2.getMaxStackSize()));
                    } else {
                        slot2.setByPlayer(itemStack.split(itemStack.getCount()));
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

    public static int getQuickcraftMask(int i, int j) {
        return i & 3 | (j & 3) << 2;
    }

    public static boolean isValidQuickcraftType(int i, Player player) {
        if (i == 0) {
            return true;
        } else {
            return i == 1 ? true : i == 2 && player.getAbilities().instabuild;
        }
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

    public void setCarried(ItemStack itemStack) {
        this.carried = itemStack;
    }

    public ItemStack getCarried() {
        return this.carried;
    }

    public void suppressRemoteUpdates() {
        this.suppressRemoteUpdates = true;
    }

    public void resumeRemoteUpdates() {
        this.suppressRemoteUpdates = false;
    }

    public void transferState(AbstractContainerMenu abstractContainerMenu) {
        Table<Container, Integer, Integer> table = HashBasedTable.create();

        for (int i = 0; i < abstractContainerMenu.slots.size(); i++) {
            Slot slot = abstractContainerMenu.slots.get(i);
            table.put(slot.container, slot.getContainerSlot(), i);
        }

        for (int j = 0; j < this.slots.size(); j++) {
            Slot slot2 = this.slots.get(j);
            Integer integer = table.get(slot2.container, slot2.getContainerSlot());
            if (integer != null) {
                this.lastSlots.set(j, abstractContainerMenu.lastSlots.get(integer));
                this.remoteSlots.set(j, abstractContainerMenu.remoteSlots.get(integer));
            }
        }
    }

    public OptionalInt findSlot(Container container, int i) {
        for (int j = 0; j < this.slots.size(); j++) {
            Slot slot = this.slots.get(j);
            if (slot.container == container && i == slot.getContainerSlot()) {
                return OptionalInt.of(j);
            }
        }

        return OptionalInt.empty();
    }

    public int getStateId() {
        return this.stateId;
    }

    public int incrementStateId() {
        this.stateId = this.stateId + 1 & 32767;
        return this.stateId;
    }

    public void tick(Level level) {
    }
}


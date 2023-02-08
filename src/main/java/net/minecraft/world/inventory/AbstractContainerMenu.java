package net.minecraft.world.inventory;

import com.google.common.base.Suppliers;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.Table;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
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
    private ItemStack carried;
    private final NonNullList<ItemStack> remoteSlots;
    private final IntList remoteDataSlots;
    private ItemStack remoteCarried;
    private int stateId;
    @Nullable
    private final MenuType<?> menuType;
    public final int containerId;
    private int quickcraftType;
    private int quickcraftStatus;
    private final Set<Slot> quickcraftSlots;
    private final List<ContainerListener> containerListeners;
    @Nullable
    private ContainerSynchronizer synchronizer;
    private boolean suppressRemoteUpdates;

    protected AbstractContainerMenu(@Nullable MenuType<?> menuType, int i) {
        this.carried = ItemStack.EMPTY;
        this.remoteSlots = NonNullList.create();
        this.remoteDataSlots = new IntArrayList();
        this.remoteCarried = ItemStack.EMPTY;
        this.quickcraftType = -1;
        this.quickcraftSlots = Sets.newHashSet();
        this.containerListeners = Lists.newArrayList();
        this.menuType = menuType;
        this.containerId = i;
    }

    protected static boolean stillValid(ContainerLevelAccess containerLevelAccess, Player player, Block block) {
        return (Boolean)containerLevelAccess.evaluate((level, blockPos) -> {
            return !level.getBlockState(blockPos).is(block) ? false : player.distanceToSqr((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5) <= 64.0;
        }, true);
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
        for(int i = 0; i < containerData.getCount(); ++i) {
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
        int k = 0;

        int l;
        for(l = this.slots.size(); k < l; ++k) {
            this.remoteSlots.set(k, ((Slot)this.slots.get(k)).getItem().copy());
        }

        this.remoteCarried = this.getCarried().copy();
        k = 0;

        for(l = this.dataSlots.size(); k < l; ++k) {
            this.remoteDataSlots.set(k, ((DataSlot)this.dataSlots.get(k)).get());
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
        Iterator var2 = this.slots.iterator();

        while(var2.hasNext()) {
            Slot slot = (Slot)var2.next();
            nonNullList.add(slot.getItem());
        }

        return nonNullList;
    }

    public void broadcastChanges() {
        int j;
        for(j = 0; j < this.slots.size(); ++j) {
            ItemStack itemStack = ((Slot)this.slots.get(j)).getItem();
            Objects.requireNonNull(itemStack);
            Supplier<ItemStack> supplier = Suppliers.memoize(itemStack::copy);
            this.triggerSlotListeners(j, itemStack, supplier);
            this.synchronizeSlotToRemote(j, itemStack, supplier);
        }

        this.synchronizeCarriedToRemote();

        for(j = 0; j < this.dataSlots.size(); ++j) {
            DataSlot dataSlot = (DataSlot)this.dataSlots.get(j);
            int k = dataSlot.get();
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(j, k);
            }

            this.synchronizeDataSlotToRemote(j, k);
        }

    }

    public void broadcastFullState() {
        int j;
        for(j = 0; j < this.slots.size(); ++j) {
            ItemStack itemStack = ((Slot)this.slots.get(j)).getItem();
            Objects.requireNonNull(itemStack);
            this.triggerSlotListeners(j, itemStack, itemStack::copy);
        }

        for(j = 0; j < this.dataSlots.size(); ++j) {
            DataSlot dataSlot = (DataSlot)this.dataSlots.get(j);
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(j, dataSlot.get());
            }
        }

        this.sendAllDataToRemote();
    }

    private void updateDataSlotListeners(int i, int j) {
        Iterator var3 = this.containerListeners.iterator();

        while(var3.hasNext()) {
            ContainerListener containerListener = (ContainerListener)var3.next();
            containerListener.dataChanged(this, i, j);
        }

    }

    private void triggerSlotListeners(int i, ItemStack itemStack, Supplier<ItemStack> supplier) {
        ItemStack itemStack2 = (ItemStack)this.lastSlots.get(i);
        if (!ItemStack.matches(itemStack2, itemStack)) {
            ItemStack itemStack3 = (ItemStack)supplier.get();
            this.lastSlots.set(i, itemStack3);
            Iterator var6 = this.containerListeners.iterator();

            while(var6.hasNext()) {
                ContainerListener containerListener = (ContainerListener)var6.next();
                containerListener.slotChanged(this, i, itemStack3);
            }
        }

    }

    private void synchronizeSlotToRemote(int i, ItemStack itemStack, Supplier<ItemStack> supplier) {
        if (!this.suppressRemoteUpdates) {
            ItemStack itemStack2 = (ItemStack)this.remoteSlots.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                ItemStack itemStack3 = (ItemStack)supplier.get();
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
            LOGGER.debug((String)"Incorrect slot index: {} available slots: {}", (Object)i, (Object)this.remoteSlots.size());
        }
    }

    public void setRemoteCarried(ItemStack itemStack) {
        this.remoteCarried = itemStack.copy();
    }

    public boolean clickMenuButton(Player player, int i) {
        return false;
    }

    public Slot getSlot(int i) {
        return (Slot)this.slots.get(i);
    }

    public abstract ItemStack quickMoveStack(Player var1, int var2);

    public void clicked(int i, int j, ClickType clickType, Player player) {
        try {
            this.doClick(i, j, clickType, player);
        } catch (Exception var8) {
            CrashReport crashReport = CrashReport.forThrowable(var8, "Container click");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> {
                return this.menuType != null ? BuiltInRegistries.MENU.getKey(this.menuType).toString() : "<no type>";
            });
            crashReportCategory.setDetail("Menu Class", () -> {
                return this.getClass().getCanonicalName();
            });
            crashReportCategory.setDetail("Slot Count", (Object)this.slots.size());
            crashReportCategory.setDetail("Slot", (Object)i);
            crashReportCategory.setDetail("Button", (Object)j);
            crashReportCategory.setDetail("Type", (Object)clickType);
            throw new ReportedException(crashReport);
        }
    }

    private void doClick(int i, int j, ClickType clickType, Player player) {
        Inventory inventory = player.getInventory();
        Slot slot4;
        ItemStack itemStack6;
        ItemStack itemStack2;
        int l;
        int m;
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
                slot4 = (Slot)this.slots.get(i);
                itemStack6 = this.getCarried();
                if (canItemQuickReplace(slot4, itemStack6, true) && slot4.mayPlace(itemStack6) && (this.quickcraftType == 2 || itemStack6.getCount() > this.quickcraftSlots.size()) && this.canDragTo(slot4)) {
                    this.quickcraftSlots.add(slot4);
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        l = ((Slot)this.quickcraftSlots.iterator().next()).index;
                        this.resetQuickCraft();
                        this.doClick(l, this.quickcraftType, ClickType.PICKUP, player);
                        return;
                    }

                    itemStack2 = this.getCarried().copy();
                    m = this.getCarried().getCount();
                    Iterator var9 = this.quickcraftSlots.iterator();

                    label303:
                    while(true) {
                        Slot slot2;
                        ItemStack itemStack3;
                        do {
                            do {
                                do {
                                    do {
                                        if (!var9.hasNext()) {
                                            itemStack2.setCount(m);
                                            this.setCarried(itemStack2);
                                            break label303;
                                        }

                                        slot2 = (Slot)var9.next();
                                        itemStack3 = this.getCarried();
                                    } while(slot2 == null);
                                } while(!canItemQuickReplace(slot2, itemStack3, true));
                            } while(!slot2.mayPlace(itemStack3));
                        } while(this.quickcraftType != 2 && itemStack3.getCount() < this.quickcraftSlots.size());

                        if (this.canDragTo(slot2)) {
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
                }

                this.resetQuickCraft();
            } else {
                this.resetQuickCraft();
            }
        } else if (this.quickcraftStatus != 0) {
            this.resetQuickCraft();
        } else {
            int x;
            if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (j == 0 || j == 1)) {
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

                    slot4 = (Slot)this.slots.get(i);
                    if (!slot4.mayPickup(player)) {
                        return;
                    }

                    for(itemStack6 = this.quickMoveStack(player, i); !itemStack6.isEmpty() && ItemStack.isSame(slot4.getItem(), itemStack6); itemStack6 = this.quickMoveStack(player, i)) {
                    }
                } else {
                    if (i < 0) {
                        return;
                    }

                    slot4 = (Slot)this.slots.get(i);
                    itemStack6 = slot4.getItem();
                    ItemStack itemStack7 = this.getCarried();
                    player.updateTutorialInventoryAction(itemStack7, slot4.getItem(), clickAction);
                    if (!this.tryItemClickBehaviourOverride(player, clickAction, slot4, itemStack6, itemStack7)) {
                        if (itemStack6.isEmpty()) {
                            if (!itemStack7.isEmpty()) {
                                x = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : 1;
                                this.setCarried(slot4.safeInsert(itemStack7, x));
                            }
                        } else if (slot4.mayPickup(player)) {
                            if (itemStack7.isEmpty()) {
                                x = clickAction == ClickAction.PRIMARY ? itemStack6.getCount() : (itemStack6.getCount() + 1) / 2;
                                Optional<ItemStack> optional = slot4.tryRemove(x, Integer.MAX_VALUE, player);
                                optional.ifPresent((itemStack) -> {
                                    this.setCarried(itemStack);
                                    slot4.onTake(player, itemStack);
                                });
                            } else if (slot4.mayPlace(itemStack7)) {
                                if (ItemStack.isSameItemSameTags(itemStack6, itemStack7)) {
                                    x = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : 1;
                                    this.setCarried(slot4.safeInsert(itemStack7, x));
                                } else if (itemStack7.getCount() <= slot4.getMaxStackSize(itemStack7)) {
                                    this.setCarried(itemStack6);
                                    slot4.setByPlayer(itemStack7);
                                }
                            } else if (ItemStack.isSameItemSameTags(itemStack6, itemStack7)) {
                                Optional<ItemStack> optional2 = slot4.tryRemove(itemStack6.getCount(), itemStack7.getMaxStackSize() - itemStack7.getCount(), player);
                                optional2.ifPresent((itemStack2x) -> {
                                    itemStack7.grow(itemStack2x.getCount());
                                    slot4.onTake(player, itemStack2x);
                                });
                            }
                        }
                    }

                    slot4.setChanged();
                }
            } else {
                Slot slot5;
                int w;
                if (clickType == ClickType.SWAP) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack2 = inventory.getItem(j);
                    itemStack6 = slot5.getItem();
                    if (!itemStack2.isEmpty() || !itemStack6.isEmpty()) {
                        if (itemStack2.isEmpty()) {
                            if (slot5.mayPickup(player)) {
                                inventory.setItem(j, itemStack6);
                                slot5.onSwapCraft(itemStack6.getCount());
                                slot5.setByPlayer(ItemStack.EMPTY);
                                slot5.onTake(player, itemStack6);
                            }
                        } else if (itemStack6.isEmpty()) {
                            if (slot5.mayPlace(itemStack2)) {
                                w = slot5.getMaxStackSize(itemStack2);
                                if (itemStack2.getCount() > w) {
                                    slot5.setByPlayer(itemStack2.split(w));
                                } else {
                                    inventory.setItem(j, ItemStack.EMPTY);
                                    slot5.setByPlayer(itemStack2);
                                }
                            }
                        } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack2)) {
                            w = slot5.getMaxStackSize(itemStack2);
                            if (itemStack2.getCount() > w) {
                                slot5.setByPlayer(itemStack2.split(w));
                                slot5.onTake(player, itemStack6);
                                if (!inventory.add(itemStack6)) {
                                    player.drop(itemStack6, true);
                                }
                            } else {
                                inventory.setItem(j, itemStack6);
                                slot5.setByPlayer(itemStack2);
                                slot5.onTake(player, itemStack6);
                            }
                        }
                    }
                } else if (clickType == ClickType.CLONE && player.getAbilities().instabuild && this.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    if (slot5.hasItem()) {
                        itemStack2 = slot5.getItem().copy();
                        itemStack2.setCount(itemStack2.getMaxStackSize());
                        this.setCarried(itemStack2);
                    }
                } else if (clickType == ClickType.THROW && this.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    l = j == 0 ? 1 : slot5.getItem().getCount();
                    itemStack6 = slot5.safeTake(l, Integer.MAX_VALUE, player);
                    player.drop(itemStack6, true);
                } else if (clickType == ClickType.PICKUP_ALL && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack2 = this.getCarried();
                    if (!itemStack2.isEmpty() && (!slot5.hasItem() || !slot5.mayPickup(player))) {
                        m = j == 0 ? 0 : this.slots.size() - 1;
                        w = j == 0 ? 1 : -1;

                        for(x = 0; x < 2; ++x) {
                            for(int y = m; y >= 0 && y < this.slots.size() && itemStack2.getCount() < itemStack2.getMaxStackSize(); y += w) {
                                Slot slot9 = (Slot)this.slots.get(y);
                                if (slot9.hasItem() && canItemQuickReplace(slot9, itemStack2, true) && slot9.mayPickup(player) && this.canTakeItemForPickAll(itemStack2, slot9)) {
                                    ItemStack itemStack13 = slot9.getItem();
                                    if (x != 0 || itemStack13.getCount() != itemStack13.getMaxStackSize()) {
                                        ItemStack itemStack14 = slot9.safeTake(itemStack13.getCount(), itemStack2.getMaxStackSize() - itemStack2.getCount(), player);
                                        itemStack2.grow(itemStack14.getCount());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    }

    private boolean tryItemClickBehaviourOverride(Player player, ClickAction clickAction, Slot slot, ItemStack itemStack, ItemStack itemStack2) {
        FeatureFlagSet featureFlagSet = player.getLevel().enabledFeatures();
        if (itemStack2.isItemEnabled(featureFlagSet) && itemStack2.overrideStackedOnOther(slot, clickAction, player)) {
            return true;
        } else {
            return itemStack.isItemEnabled(featureFlagSet) && itemStack.overrideOtherStackedOnMe(itemStack2, slot, clickAction, player, this.createCarriedSlotAccess());
        }
    }

    private SlotAccess createCarriedSlotAccess() {
        return new SlotAccess() {
            public ItemStack get() {
                return AbstractContainerMenu.this.getCarried();
            }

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

    protected void clearContainer(Player player, Container container) {
        int j;
        if (!player.isAlive() || player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected()) {
            for(j = 0; j < container.getContainerSize(); ++j) {
                player.drop(container.removeItemNoUpdate(j), false);
            }

        } else {
            for(j = 0; j < container.getContainerSize(); ++j) {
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
        for(int j = 0; j < list.size(); ++j) {
            this.getSlot(j).set((ItemStack)list.get(j));
        }

        this.carried = itemStack;
        this.stateId = i;
    }

    public void setData(int i, int j) {
        ((DataSlot)this.dataSlots.get(i)).set(j);
    }

    public abstract boolean stillValid(Player var1);

    protected boolean moveItemStackTo(ItemStack itemStack, int i, int j, boolean bl) {
        boolean bl2 = false;
        int k = i;
        if (bl) {
            k = j - 1;
        }

        Slot slot2;
        ItemStack itemStack2;
        if (itemStack.isStackable()) {
            while(!itemStack.isEmpty()) {
                if (bl) {
                    if (k < i) {
                        break;
                    }
                } else if (k >= j) {
                    break;
                }

                slot2 = (Slot)this.slots.get(k);
                itemStack2 = slot2.getItem();
                if (!itemStack2.isEmpty() && ItemStack.isSameItemSameTags(itemStack, itemStack2)) {
                    int l = itemStack2.getCount() + itemStack.getCount();
                    if (l <= itemStack.getMaxStackSize()) {
                        itemStack.setCount(0);
                        itemStack2.setCount(l);
                        slot2.setChanged();
                        bl2 = true;
                    } else if (itemStack2.getCount() < itemStack.getMaxStackSize()) {
                        itemStack.shrink(itemStack.getMaxStackSize() - itemStack2.getCount());
                        itemStack2.setCount(itemStack.getMaxStackSize());
                        slot2.setChanged();
                        bl2 = true;
                    }
                }

                if (bl) {
                    --k;
                } else {
                    ++k;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            if (bl) {
                k = j - 1;
            } else {
                k = i;
            }

            while(true) {
                if (bl) {
                    if (k < i) {
                        break;
                    }
                } else if (k >= j) {
                    break;
                }

                slot2 = (Slot)this.slots.get(k);
                itemStack2 = slot2.getItem();
                if (itemStack2.isEmpty() && slot2.mayPlace(itemStack)) {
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
                    --k;
                } else {
                    ++k;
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
        } else if (i == 1) {
            return true;
        } else {
            return i == 2 && player.getAbilities().instabuild;
        }
    }

    protected void resetQuickCraft() {
        this.quickcraftStatus = 0;
        this.quickcraftSlots.clear();
    }

    public static boolean canItemQuickReplace(@Nullable Slot slot, ItemStack itemStack, boolean bl) {
        boolean bl2 = slot == null || !slot.hasItem();
        if (!bl2 && ItemStack.isSameItemSameTags(itemStack, slot.getItem())) {
            return slot.getItem().getCount() + (bl ? 0 : itemStack.getCount()) <= itemStack.getMaxStackSize();
        } else {
            return bl2;
        }
    }

    public static void getQuickCraftSlotCount(Set<Slot> set, int i, ItemStack itemStack, int j) {
        switch (i) {
            case 0:
                itemStack.setCount(Mth.floor((float)itemStack.getCount() / (float)set.size()));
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
        } else {
            int i = 0;
            float f = 0.0F;

            for(int j = 0; j < container.getContainerSize(); ++j) {
                ItemStack itemStack = container.getItem(j);
                if (!itemStack.isEmpty()) {
                    f += (float)itemStack.getCount() / (float)Math.min(container.getMaxStackSize(), itemStack.getMaxStackSize());
                    ++i;
                }
            }

            f /= (float)container.getContainerSize();
            return Mth.floor(f * 14.0F) + (i > 0 ? 1 : 0);
        }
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

        int j;
        Slot slot2;
        for(j = 0; j < abstractContainerMenu.slots.size(); ++j) {
            slot2 = (Slot)abstractContainerMenu.slots.get(j);
            table.put(slot2.container, slot2.getContainerSlot(), j);
        }

        for(j = 0; j < this.slots.size(); ++j) {
            slot2 = (Slot)this.slots.get(j);
            Integer integer = (Integer)table.get(slot2.container, slot2.getContainerSlot());
            if (integer != null) {
                this.lastSlots.set(j, (ItemStack)abstractContainerMenu.lastSlots.get(integer));
                this.remoteSlots.set(j, (ItemStack)abstractContainerMenu.remoteSlots.get(integer));
            }
        }

    }

    public OptionalInt findSlot(Container container, int i) {
        for(int j = 0; j < this.slots.size(); ++j) {
            Slot slot = (Slot)this.slots.get(j);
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
}


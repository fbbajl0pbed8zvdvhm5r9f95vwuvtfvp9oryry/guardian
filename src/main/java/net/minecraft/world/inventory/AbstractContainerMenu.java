package net.minecraft.world.inventory;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Iterator;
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
        for(int i = 0; i < containerData.getCount(); ++i) {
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

        for(int i = 0; i < this.slots.size(); ++i) {
            nonNullList.add(((Slot)this.slots.get(i)).getItem());
        }

        return nonNullList;
    }

    public void broadcastChanges() {
        int j;
        for(j = 0; j < this.slots.size(); ++j) {
            ItemStack itemStack = ((Slot)this.slots.get(j)).getItem();
            ItemStack itemStack2 = (ItemStack)this.lastSlots.get(j);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                ItemStack itemStack3 = itemStack.copy();
                this.lastSlots.set(j, itemStack3);
                Iterator var5 = this.containerListeners.iterator();

                while(var5.hasNext()) {
                    ContainerListener containerListener = (ContainerListener)var5.next();
                    containerListener.slotChanged(this, j, itemStack3);
                }
            }
        }

        for(j = 0; j < this.dataSlots.size(); ++j) {
            DataSlot dataSlot = (DataSlot)this.dataSlots.get(j);
            if (dataSlot.checkAndClearUpdateFlag()) {
                Iterator var8 = this.containerListeners.iterator();

                while(var8.hasNext()) {
                    ContainerListener containerListener2 = (ContainerListener)var8.next();
                    containerListener2.setContainerData(this, j, dataSlot.get());
                }
            }
        }

    }

    public boolean clickMenuButton(Player player, int i) {
        return false;
    }

    public Slot getSlot(int i) {
        return (Slot)this.slots.get(i);
    }

    public ItemStack quickMoveStack(Player player, int i) {
        return ((Slot)this.slots.get(i)).getItem();
    }

    public ItemStack clicked(int i, int j, ClickType clickType, Player player) {
        try {
            return this.doClick(i, j, clickType, player);
        } catch (Exception var8) {
            CrashReport crashReport = CrashReport.forThrowable(var8, "Container click");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> {
                return this.menuType != null ? Registry.MENU.getKey(this.menuType).toString() : "<no type>";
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

    private ItemStack doClick(int i, int j, ClickType clickType, Player player) {
        ItemStack itemStack = ItemStack.EMPTY;
        Inventory inventory = player.getInventory();
        Slot slot4;
        ItemStack itemStack7;
        ItemStack itemStack3;
        int l;
        int m;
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
                slot4 = (Slot)this.slots.get(i);
                itemStack7 = inventory.getCarried();
                if (canItemQuickReplace(slot4, itemStack7, true) && slot4.mayPlace(itemStack7) && (this.quickcraftType == 2 || itemStack7.getCount() > this.quickcraftSlots.size()) && this.canDragTo(slot4)) {
                    this.quickcraftSlots.add(slot4);
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        l = ((Slot)this.quickcraftSlots.iterator().next()).index;
                        this.resetQuickCraft();
                        return this.doClick(l, this.quickcraftType, ClickType.PICKUP, player);
                    }

                    itemStack3 = inventory.getCarried().copy();
                    m = inventory.getCarried().getCount();
                    Iterator var10 = this.quickcraftSlots.iterator();

                    label313:
                    while(true) {
                        Slot slot2;
                        ItemStack itemStack4;
                        do {
                            do {
                                do {
                                    do {
                                        if (!var10.hasNext()) {
                                            itemStack3.setCount(m);
                                            inventory.setCarried(itemStack3);
                                            break label313;
                                        }

                                        slot2 = (Slot)var10.next();
                                        itemStack4 = inventory.getCarried();
                                    } while(slot2 == null);
                                } while(!canItemQuickReplace(slot2, itemStack4, true));
                            } while(!slot2.mayPlace(itemStack4));
                        } while(this.quickcraftType != 2 && itemStack4.getCount() < this.quickcraftSlots.size());

                        if (this.canDragTo(slot2)) {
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
                }

                this.resetQuickCraft();
            } else {
                this.resetQuickCraft();
            }
        } else if (this.quickcraftStatus != 0) {
            this.resetQuickCraft();
        } else {
            int r;
            if (clickType != ClickType.PICKUP && clickType != ClickType.QUICK_MOVE || j != 0 && j != 1) {
                Slot slot5;
                int w;
                if (clickType == ClickType.SWAP) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack3 = inventory.getItem(j);
                    itemStack7 = slot5.getItem();
                    if (!itemStack3.isEmpty() || !itemStack7.isEmpty()) {
                        if (itemStack3.isEmpty()) {
                            if (slot5.mayPickup(player)) {
                                inventory.setItem(j, itemStack7);
                                slot5.onSwapCraft(itemStack7.getCount());
                                slot5.set(ItemStack.EMPTY);
                                slot5.onTake(player, itemStack7);
                            }
                        } else if (itemStack7.isEmpty()) {
                            if (slot5.mayPlace(itemStack3)) {
                                w = slot5.getMaxStackSize(itemStack3);
                                if (itemStack3.getCount() > w) {
                                    slot5.set(itemStack3.split(w));
                                } else {
                                    slot5.set(itemStack3);
                                    inventory.setItem(j, ItemStack.EMPTY);
                                }
                            }
                        } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack3)) {
                            w = slot5.getMaxStackSize(itemStack3);
                            if (itemStack3.getCount() > w) {
                                slot5.set(itemStack3.split(w));
                                slot5.onTake(player, itemStack7);
                                if (!inventory.add(itemStack7)) {
                                    player.drop(itemStack7, true);
                                }
                            } else {
                                slot5.set(itemStack3);
                                inventory.setItem(j, itemStack7);
                                slot5.onTake(player, itemStack7);
                            }
                        }
                    }
                } else if (clickType == ClickType.CLONE && player.getAbilities().instabuild && inventory.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    if (slot5.hasItem()) {
                        itemStack3 = slot5.getItem().copy();
                        itemStack3.setCount(itemStack3.getMaxStackSize());
                        inventory.setCarried(itemStack3);
                    }
                } else if (clickType == ClickType.THROW && inventory.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    l = j == 0 ? 1 : slot5.getItem().getCount();
                    itemStack7 = slot5.safeTake(l, Integer.MAX_VALUE, player);
                    player.drop(itemStack7, true);
                } else if (clickType == ClickType.PICKUP_ALL && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack3 = inventory.getCarried();
                    if (!itemStack3.isEmpty() && (!slot5.hasItem() || !slot5.mayPickup(player))) {
                        m = j == 0 ? 0 : this.slots.size() - 1;
                        w = j == 0 ? 1 : -1;

                        for(r = 0; r < 2; ++r) {
                            for(int y = m; y >= 0 && y < this.slots.size() && itemStack3.getCount() < itemStack3.getMaxStackSize(); y += w) {
                                Slot slot9 = (Slot)this.slots.get(y);
                                if (slot9.hasItem() && canItemQuickReplace(slot9, itemStack3, true) && slot9.mayPickup(player) && this.canTakeItemForPickAll(itemStack3, slot9)) {
                                    ItemStack itemStack15 = slot9.getItem();
                                    if (r != 0 || itemStack15.getCount() != itemStack15.getMaxStackSize()) {
                                        ItemStack itemStack16 = slot9.safeTake(itemStack15.getCount(), itemStack3.getMaxStackSize() - itemStack3.getCount(), player);
                                        itemStack3.grow(itemStack16.getCount());
                                    }
                                }
                            }
                        }
                    }

                    this.broadcastChanges();
                }
            } else {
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

                    slot4 = (Slot)this.slots.get(i);
                    if (!slot4.mayPickup(player)) {
                        return ItemStack.EMPTY;
                    }

                    for(itemStack7 = this.quickMoveStack(player, i); !itemStack7.isEmpty() && ItemStack.isSame(slot4.getItem(), itemStack7); itemStack7 = this.quickMoveStack(player, i)) {
                        itemStack = itemStack7.copy();
                    }
                } else {
                    if (i < 0) {
                        return ItemStack.EMPTY;
                    }

                    slot4 = (Slot)this.slots.get(i);
                    itemStack7 = slot4.getItem();
                    ItemStack itemStack8 = inventory.getCarried();
                    if (!itemStack7.isEmpty()) {
                        itemStack = itemStack7.copy();
                    }

                    player.updateTutorialInventoryAction(itemStack8, slot4.getItem(), clickAction);
                    if (!itemStack8.overrideStackedOnOther(slot4, clickAction, inventory) && !itemStack7.overrideOtherStackedOnMe(itemStack8, slot4, clickAction, inventory)) {
                        if (itemStack7.isEmpty()) {
                            if (!itemStack8.isEmpty()) {
                                r = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
                                inventory.setCarried(slot4.safeInsert(itemStack8, r));
                            }
                        } else if (slot4.mayPickup(player)) {
                            if (itemStack8.isEmpty()) {
                                r = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                                inventory.setCarried(slot4.safeTake(r, Integer.MAX_VALUE, player));
                            } else if (slot4.mayPlace(itemStack8)) {
                                if (ItemStack.isSameItemSameTags(itemStack7, itemStack8)) {
                                    r = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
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
            }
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

    public void setItem(int i, ItemStack itemStack) {
        this.getSlot(i).set(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public void setAll(List<ItemStack> list) {
        for(int i = 0; i < list.size(); ++i) {
            this.getSlot(i).set((ItemStack)list.get(i));
        }

    }

    public void setData(int i, int j) {
        ((DataSlot)this.dataSlots.get(i)).set(j);
    }

    public boolean isSynched(Player player) {
        return !this.unSynchedPlayers.contains(player);
    }

    @Environment(EnvType.CLIENT)
    public short backup(Inventory inventory) {
        ++this.changeUid;
        return this.changeUid;
    }

    public void setSynched(Player player, boolean bl) {
        if (bl) {
            this.unSynchedPlayers.remove(player);
        } else {
            this.unSynchedPlayers.add(player);
        }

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
                        slot2.set(itemStack.split(slot2.getMaxStackSize()));
                    } else {
                        slot2.set(itemStack.split(itemStack.getCount()));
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

    public static boolean isValidQuickcraftType(int i, Player player) {
        if (i == 0) {
            return true;
        } else if (i == 1) {
            return true;
        } else {
            return i == 2 && player.getAbilities().instabuild;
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
}


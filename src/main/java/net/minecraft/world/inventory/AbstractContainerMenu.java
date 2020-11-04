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
        int n;
        ItemStack itemStack13;
        int l;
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
                    itemStack13 = inventory.getCarried().copy();
                    l = inventory.getCarried().getCount();
                    Iterator var10 = this.quickcraftSlots.iterator();

                    label340:
                    while(true) {
                        Slot slot2;
                        ItemStack itemStack4;
                        do {
                            do {
                                do {
                                    do {
                                        if (!var10.hasNext()) {
                                            itemStack13.setCount(l);
                                            inventory.setCarried(itemStack13);
                                            break label340;
                                        }

                                        slot2 = (Slot)var10.next();
                                        itemStack4 = inventory.getCarried();
                                    } while(slot2 == null);
                                } while(!canItemQuickReplace(slot2, itemStack4, true));
                            } while(!slot2.mayPlace(itemStack4));
                        } while(this.quickcraftType != 2 && itemStack4.getCount() < this.quickcraftSlots.size());

                        if (this.canDragTo(slot2)) {
                            ItemStack itemStack5 = itemStack13.copy();
                            int m = slot2.hasItem() ? slot2.getItem().getCount() : 0;
                            getQuickCraftSlotCount(this.quickcraftSlots, this.quickcraftType, itemStack5, m);
                            n = Math.min(itemStack5.getMaxStackSize(), slot2.getMaxStackSize(itemStack5));
                            if (itemStack5.getCount() > n) {
                                itemStack5.setCount(n);
                            }

                            l -= itemStack5.getCount() - m;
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
            int q;
            if (clickType != ClickType.PICKUP && clickType != ClickType.QUICK_MOVE || j != 0 && j != 1) {
                Slot slot5;
                int v;
                if (clickType == ClickType.SWAP) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack13 = inventory.getItem(j);
                    itemStack7 = slot5.getItem();
                    if (!itemStack13.isEmpty() || !itemStack7.isEmpty()) {
                        if (itemStack13.isEmpty()) {
                            if (slot5.mayPickup(player)) {
                                inventory.setItem(j, itemStack7);
                                slot5.onSwapCraft(itemStack7.getCount());
                                slot5.set(ItemStack.EMPTY);
                                slot5.onTake(player, itemStack7);
                            }
                        } else if (itemStack7.isEmpty()) {
                            if (slot5.mayPlace(itemStack13)) {
                                v = slot5.getMaxStackSize(itemStack13);
                                if (itemStack13.getCount() > v) {
                                    slot5.set(itemStack13.split(v));
                                } else {
                                    slot5.set(itemStack13);
                                    inventory.setItem(j, ItemStack.EMPTY);
                                }
                            }
                        } else if (slot5.mayPickup(player) && slot5.mayPlace(itemStack13)) {
                            v = slot5.getMaxStackSize(itemStack13);
                            if (itemStack13.getCount() > v) {
                                slot5.set(itemStack13.split(v));
                                slot5.onTake(player, itemStack7);
                                if (!inventory.add(itemStack7)) {
                                    player.drop(itemStack7, true);
                                }
                            } else {
                                slot5.set(itemStack13);
                                inventory.setItem(j, itemStack7);
                                slot5.onTake(player, itemStack7);
                            }
                        }
                    }
                } else if (clickType == ClickType.CLONE && player.getAbilities().instabuild && inventory.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    if (slot5.hasItem()) {
                        itemStack13 = slot5.getItem().copy();
                        itemStack13.setCount(itemStack13.getMaxStackSize());
                        inventory.setCarried(itemStack13);
                    }
                } else if (clickType == ClickType.THROW && inventory.getCarried().isEmpty() && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    if (slot5.hasItem() && slot5.mayPickup(player)) {
                        itemStack13 = slot5.remove(j == 0 ? 1 : slot5.getItem().getCount());
                        slot5.onTake(player, itemStack13);
                        player.drop(itemStack13, true);
                    }
                } else if (clickType == ClickType.PICKUP_ALL && i >= 0) {
                    slot5 = (Slot)this.slots.get(i);
                    itemStack13 = inventory.getCarried();
                    if (!itemStack13.isEmpty() && (!slot5.hasItem() || !slot5.mayPickup(player))) {
                        l = j == 0 ? 0 : this.slots.size() - 1;
                        v = j == 0 ? 1 : -1;

                        for(q = 0; q < 2; ++q) {
                            for(int x = l; x >= 0 && x < this.slots.size() && itemStack13.getCount() < itemStack13.getMaxStackSize(); x += v) {
                                Slot slot9 = (Slot)this.slots.get(x);
                                if (slot9.hasItem() && canItemQuickReplace(slot9, itemStack13, true) && slot9.mayPickup(player) && this.canTakeItemForPickAll(itemStack13, slot9)) {
                                    ItemStack itemStack14 = slot9.getItem();
                                    if (q != 0 || itemStack14.getCount() != itemStack14.getMaxStackSize()) {
                                        n = Math.min(itemStack13.getMaxStackSize() - itemStack13.getCount(), itemStack14.getCount());
                                        ItemStack itemStack15 = slot9.remove(n);
                                        itemStack13.grow(n);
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

                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty() && slot4.mayPlace(itemStack8)) {
                            q = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
                            if (q > slot4.getMaxStackSize(itemStack8)) {
                                q = slot4.getMaxStackSize(itemStack8);
                            }

                            slot4.set(itemStack8.split(q));
                        }
                    } else if (slot4.mayPickup(player)) {
                        if (itemStack8.isEmpty()) {
                            if (!itemStack7.overrideOtherStackedOnMe(itemStack8, clickAction, inventory)) {
                                q = clickAction == ClickAction.PRIMARY ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                                inventory.setCarried(slot4.remove(q));
                                if (itemStack7.isEmpty()) {
                                    slot4.set(ItemStack.EMPTY);
                                }

                                slot4.onTake(player, inventory.getCarried());
                            }
                        } else if (slot4.mayPlace(itemStack8)) {
                            if (!itemStack8.overrideStackedOnOther(itemStack7, clickAction, inventory) && !itemStack7.overrideOtherStackedOnMe(itemStack8, clickAction, inventory)) {
                                if (consideredTheSameItem(itemStack7, itemStack8)) {
                                    q = clickAction == ClickAction.PRIMARY ? itemStack8.getCount() : 1;
                                    if (q > slot4.getMaxStackSize(itemStack8) - itemStack7.getCount()) {
                                        q = slot4.getMaxStackSize(itemStack8) - itemStack7.getCount();
                                    }

                                    if (q > itemStack8.getMaxStackSize() - itemStack7.getCount()) {
                                        q = itemStack8.getMaxStackSize() - itemStack7.getCount();
                                    }

                                    itemStack8.shrink(q);
                                    itemStack7.grow(q);
                                } else if (itemStack8.getCount() <= slot4.getMaxStackSize(itemStack8)) {
                                    slot4.set(itemStack8);
                                    inventory.setCarried(itemStack7);
                                }
                            }
                        } else if (consideredTheSameItem(itemStack7, itemStack8)) {
                            q = itemStack7.getCount();
                            if (q + itemStack8.getCount() <= itemStack8.getMaxStackSize()) {
                                itemStack8.grow(q);
                                slot4.remove(q);
                                slot4.set(ItemStack.EMPTY);
                                slot4.onTake(player, inventory.getCarried());
                            }
                        }
                    }

                    slot4.setChanged();
                }
            }
        }

        return itemStack;
    }

    public static boolean consideredTheSameItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.is(itemStack2.getItem()) && ItemStack.tagMatches(itemStack, itemStack2);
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

    public void setData(int i, int j) {
        ((DataSlot)this.dataSlots.get(i)).set(j);
    }

    @Environment(EnvType.CLIENT)
    public void setAll(List<ItemStack> list) {
        for(int i = 0; i < list.size(); ++i) {
            this.getSlot(i).set((ItemStack)list.get(i));
        }

    }

    @Environment(EnvType.CLIENT)
    public short backup(Inventory inventory) {
        ++this.changeUid;
        return this.changeUid;
    }

    public boolean isSynched(Player player) {
        return !this.unSynchedPlayers.contains(player);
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
                if (!itemStack2.isEmpty() && consideredTheSameItem(itemStack, itemStack2)) {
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

    @Environment(EnvType.CLIENT)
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
        if (!bl2 && itemStack.sameItem(slot.getItem()) && ItemStack.tagMatches(slot.getItem(), itemStack)) {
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


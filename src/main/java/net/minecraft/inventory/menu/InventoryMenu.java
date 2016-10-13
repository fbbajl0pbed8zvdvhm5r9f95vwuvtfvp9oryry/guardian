package net.minecraft.inventory.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.MathHelper;

public abstract class InventoryMenu {
    public DefaultedList<ItemStack> items = DefaultedList.ofNull();
    public List<InventorySlot> slots = Lists.newArrayList();
    public int networkId;
    @Environment(EnvType.CLIENT)
    private short nextInteractionId;
    private int clickDragMode = -1;
    private int clickDragStage;
    private final Set<InventorySlot> clickDragSlots = Sets.newHashSet();
    protected List<InventoryMenuListener> listeners = Lists.newArrayList();
    private final Set<PlayerEntity> restrictedPlayers = Sets.newHashSet();

    protected InventorySlot addSlot(InventorySlot inventorySlot) {
        inventorySlot.index = this.slots.size();
        this.slots.add(inventorySlot);
        this.items.add(ItemStack.EMPTY);
        return inventorySlot;
    }

    public void addListener(InventoryMenuListener inventoryMenuListener) {
        if (this.listeners.contains(inventoryMenuListener)) {
            throw new IllegalArgumentException("Listener already listening");
        }

        this.listeners.add(inventoryMenuListener);
        inventoryMenuListener.onMenuChanged(this, this.getItems());
        this.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    public void removeListener(InventoryMenuListener inventoryMenuListener) {
        this.listeners.remove(inventoryMenuListener);
    }

    public DefaultedList<ItemStack> getItems() {
        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

        for (int i = 0; i < this.slots.size(); i++) {
            defaultedList.add(this.slots.get(i).getItem());
        }

        return defaultedList;
    }

    public void updateListeners() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            ItemStack itemStack2 = this.items.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                itemStack2 = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
                this.items.set(i, itemStack2);

                for (int j = 0; j < this.listeners.size(); j++) {
                    this.listeners.get(j).onSlotChanged(this, i, itemStack2);
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        return false;
    }

    @Nullable
    public InventorySlot getSlot(Inventory inventory, int i) {
        for (int j = 0; j < this.slots.size(); j++) {
            InventorySlot inventorySlot = this.slots.get(j);
            if (inventorySlot.equals(inventory, i)) {
                return inventorySlot;
            }
        }

        return null;
    }

    public InventorySlot getSlot(int i) {
        return this.slots.get(i);
    }

    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        InventorySlot inventorySlot = this.slots.get(i);
        return inventorySlot != null ? inventorySlot.getItem() : ItemStack.EMPTY;
    }

    public ItemStack onClickSlot(int i, int j, ActionType actionType, PlayerEntity playerEntity) {
        ItemStack itemStack = ItemStack.EMPTY;
        PlayerInventory playerInventory = playerEntity.inventory;
        if (actionType == ActionType.QUICK_CRAFT) {
            int k = this.clickDragStage;
            this.clickDragStage = unpackClickDragStage(j);
            if ((k != 1 || this.clickDragStage != 2) && k != this.clickDragStage) {
                this.dropClickDragging();
            } else if (playerInventory.getCursorItem().isEmpty()) {
                this.dropClickDragging();
            } else if (this.clickDragStage == 0) {
                this.clickDragMode = unpackClickDragMode(j);
                if (isValidClickDragMode(this.clickDragMode, playerEntity)) {
                    this.clickDragStage = 1;
                    this.clickDragSlots.clear();
                } else {
                    this.dropClickDragging();
                }
            } else if (this.clickDragStage == 1) {
                InventorySlot inventorySlot = this.slots.get(i);
                ItemStack itemStack2 = playerInventory.getCursorItem();
                if (inventorySlot != null
                    && canClickDragInto(inventorySlot, itemStack2, true)
                    && inventorySlot.isItemAllowed(itemStack2)
                    && itemStack2.getSize() > this.clickDragSlots.size()
                    && this.canClickDragInto(inventorySlot)) {
                    this.clickDragSlots.add(inventorySlot);
                }
            } else if (this.clickDragStage == 2) {
                if (!this.clickDragSlots.isEmpty()) {
                    ItemStack itemStack3 = playerInventory.getCursorItem().copy();
                    int l = playerInventory.getCursorItem().getSize();

                    for (InventorySlot inventorySlot2 : this.clickDragSlots) {
                        if (inventorySlot2 != null
                            && canClickDragInto(inventorySlot2, playerInventory.getCursorItem(), true)
                            && inventorySlot2.isItemAllowed(playerInventory.getCursorItem())
                            && playerInventory.getCursorItem().getSize() >= this.clickDragSlots.size()
                            && this.canClickDragInto(inventorySlot2)) {
                            ItemStack itemStack4 = itemStack3.copy();
                            int m = inventorySlot2.hasItem() ? inventorySlot2.getItem().getSize() : 0;
                            updateClickDragStackSize(this.clickDragSlots, this.clickDragMode, itemStack4, m);
                            int n = Math.min(itemStack4.getMaxSize(), inventorySlot2.getMaxStackSize(itemStack4));
                            if (itemStack4.getSize() > n) {
                                itemStack4.setSize(n);
                            }

                            l -= itemStack4.getSize() - m;
                            inventorySlot2.setItem(itemStack4);
                        }
                    }

                    itemStack3.setSize(l);
                    playerInventory.setCursorItem(itemStack3);
                }

                this.dropClickDragging();
            } else {
                this.dropClickDragging();
            }
        } else if (this.clickDragStage != 0) {
            this.dropClickDragging();
        } else if ((actionType == ActionType.PICKUP || actionType == ActionType.QUICK_MOVE) && (j == 0 || j == 1)) {
            if (i == -999) {
                if (!playerInventory.getCursorItem().isEmpty()) {
                    if (j == 0) {
                        playerEntity.dropItem(playerInventory.getCursorItem(), true);
                        playerInventory.setCursorItem(ItemStack.EMPTY);
                    }

                    if (j == 1) {
                        playerEntity.dropItem(playerInventory.getCursorItem().split(1), true);
                    }
                }
            } else if (actionType == ActionType.QUICK_MOVE) {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                InventorySlot inventorySlot3 = this.slots.get(i);
                if (inventorySlot3 != null && inventorySlot3.canPickUp(playerEntity)) {
                    ItemStack itemStack5 = this.quickMoveItem(playerEntity, i);
                    if (!itemStack5.isEmpty()) {
                        Item item = itemStack5.getItem();
                        itemStack = itemStack5.copy();
                        if (inventorySlot3.getItem().getItem() == item) {
                            this.clickSlot(i, j, true, playerEntity);
                        }
                    }
                }
            } else {
                if (i < 0) {
                    return ItemStack.EMPTY;
                }

                InventorySlot inventorySlot4 = this.slots.get(i);
                if (inventorySlot4 != null) {
                    ItemStack itemStack6 = inventorySlot4.getItem();
                    ItemStack itemStack7 = playerInventory.getCursorItem();
                    if (!itemStack6.isEmpty()) {
                        itemStack = itemStack6.copy();
                    }

                    if (itemStack6.isEmpty()) {
                        if (!itemStack7.isEmpty() && inventorySlot4.isItemAllowed(itemStack7)) {
                            int o = j == 0 ? itemStack7.getSize() : 1;
                            if (o > inventorySlot4.getMaxStackSize(itemStack7)) {
                                o = inventorySlot4.getMaxStackSize(itemStack7);
                            }

                            inventorySlot4.setItem(itemStack7.split(o));
                        }
                    } else if (inventorySlot4.canPickUp(playerEntity)) {
                        if (itemStack7.isEmpty()) {
                            if (itemStack6.isEmpty()) {
                                inventorySlot4.setItem(ItemStack.EMPTY);
                                playerInventory.setCursorItem(ItemStack.EMPTY);
                            } else {
                                int p = j == 0 ? itemStack6.getSize() : (itemStack6.getSize() + 1) / 2;
                                playerInventory.setCursorItem(inventorySlot4.removeItem(p));
                                if (itemStack6.isEmpty()) {
                                    inventorySlot4.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            }
                        } else if (inventorySlot4.isItemAllowed(itemStack7)) {
                            if (itemStack6.getItem() == itemStack7.getItem()
                                && itemStack6.getMetadata() == itemStack7.getMetadata()
                                && ItemStack.matchesNbt(itemStack6, itemStack7)) {
                                int q = j == 0 ? itemStack7.getSize() : 1;
                                if (q > inventorySlot4.getMaxStackSize(itemStack7) - itemStack6.getSize()) {
                                    q = inventorySlot4.getMaxStackSize(itemStack7) - itemStack6.getSize();
                                }

                                if (q > itemStack7.getMaxSize() - itemStack6.getSize()) {
                                    q = itemStack7.getMaxSize() - itemStack6.getSize();
                                }

                                itemStack7.decrease(q);
                                itemStack6.increase(q);
                            } else if (itemStack7.getSize() <= inventorySlot4.getMaxStackSize(itemStack7)) {
                                inventorySlot4.setItem(itemStack7);
                                playerInventory.setCursorItem(itemStack6);
                            }
                        } else if (itemStack6.getItem() == itemStack7.getItem()
                            && itemStack7.getMaxSize() > 1
                            && (!itemStack6.hasCustomData() || itemStack6.getMetadata() == itemStack7.getMetadata())
                            && ItemStack.matchesNbt(itemStack6, itemStack7)
                            && !itemStack6.isEmpty()) {
                            int r = itemStack6.getSize();
                            if (r + itemStack7.getSize() <= itemStack7.getMaxSize()) {
                                itemStack7.increase(r);
                                itemStack6 = inventorySlot4.removeItem(r);
                                if (itemStack6.isEmpty()) {
                                    inventorySlot4.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            }
                        }
                    }

                    inventorySlot4.markDirty();
                }
            }
        } else if (actionType == ActionType.SWAP && j >= 0 && j < 9) {
            InventorySlot inventorySlot5 = this.slots.get(i);
            ItemStack itemStack8 = playerInventory.getItem(j);
            ItemStack itemStack9 = inventorySlot5.getItem();
            if (!itemStack8.isEmpty() || !itemStack9.isEmpty()) {
                if (itemStack8.isEmpty()) {
                    if (inventorySlot5.canPickUp(playerEntity)) {
                        playerInventory.setItem(j, itemStack9);
                        inventorySlot5.onSwapCraft(itemStack9.getSize());
                        inventorySlot5.setItem(ItemStack.EMPTY);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack9);
                    }
                } else if (itemStack9.isEmpty()) {
                    if (inventorySlot5.isItemAllowed(itemStack8)) {
                        int s = inventorySlot5.getMaxStackSize(itemStack8);
                        if (itemStack8.getSize() > s) {
                            inventorySlot5.setItem(itemStack8.split(s));
                        } else {
                            inventorySlot5.setItem(itemStack8);
                            playerInventory.setItem(j, ItemStack.EMPTY);
                        }
                    }
                } else if (inventorySlot5.canPickUp(playerEntity) && inventorySlot5.isItemAllowed(itemStack8)) {
                    int t = inventorySlot5.getMaxStackSize(itemStack8);
                    if (itemStack8.getSize() > t) {
                        inventorySlot5.setItem(itemStack8.split(t));
                        inventorySlot5.onItemRemoved(playerEntity, itemStack9);
                        if (!playerInventory.addItem(itemStack9)) {
                            playerEntity.dropItem(itemStack9, true);
                        }
                    } else {
                        inventorySlot5.setItem(itemStack8);
                        playerInventory.setItem(j, itemStack9);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack9);
                    }
                }
            }
        } else if (actionType == ActionType.CLONE && playerEntity.abilities.creativeMode && playerInventory.getCursorItem().isEmpty() && i >= 0) {
            InventorySlot inventorySlot6 = this.slots.get(i);
            if (inventorySlot6 != null && inventorySlot6.hasItem()) {
                ItemStack itemStack10 = inventorySlot6.getItem().copy();
                itemStack10.setSize(itemStack10.getMaxSize());
                playerInventory.setCursorItem(itemStack10);
            }
        } else if (actionType == ActionType.THROW && playerInventory.getCursorItem().isEmpty() && i >= 0) {
            InventorySlot inventorySlot7 = this.slots.get(i);
            if (inventorySlot7 != null && inventorySlot7.hasItem() && inventorySlot7.canPickUp(playerEntity)) {
                ItemStack itemStack11 = inventorySlot7.removeItem(j == 0 ? 1 : inventorySlot7.getItem().getSize());
                inventorySlot7.onItemRemoved(playerEntity, itemStack11);
                playerEntity.dropItem(itemStack11, true);
            }
        } else if (actionType == ActionType.PICKUP_ALL && i >= 0) {
            InventorySlot inventorySlot8 = this.slots.get(i);
            ItemStack itemStack12 = playerInventory.getCursorItem();
            if (!itemStack12.isEmpty() && (inventorySlot8 == null || !inventorySlot8.hasItem() || !inventorySlot8.canPickUp(playerEntity))) {
                int u = j == 0 ? 0 : this.slots.size() - 1;
                int v = j == 0 ? 1 : -1;

                for (int w = 0; w < 2; w++) {
                    for (int x = u; x >= 0 && x < this.slots.size() && itemStack12.getSize() < itemStack12.getMaxSize(); x += v) {
                        InventorySlot inventorySlot9 = this.slots.get(x);
                        if (inventorySlot9.hasItem()
                            && canClickDragInto(inventorySlot9, itemStack12, true)
                            && inventorySlot9.canPickUp(playerEntity)
                            && this.canRemoveForPickupAll(itemStack12, inventorySlot9)) {
                            ItemStack itemStack13 = inventorySlot9.getItem();
                            if (w != 0 || itemStack13.getSize() != itemStack13.getMaxSize()) {
                                int y = Math.min(itemStack12.getMaxSize() - itemStack12.getSize(), itemStack13.getSize());
                                ItemStack itemStack14 = inventorySlot9.removeItem(y);
                                itemStack12.increase(y);
                                if (itemStack14.isEmpty()) {
                                    inventorySlot9.setItem(ItemStack.EMPTY);
                                }

                                inventorySlot9.onItemRemoved(playerEntity, itemStack14);
                            }
                        }
                    }
                }
            }

            this.updateListeners();
        }

        return itemStack;
    }

    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return true;
    }

    protected void clickSlot(int i, int j, boolean bl, PlayerEntity playerEntity) {
        this.onClickSlot(i, j, ActionType.QUICK_MOVE, playerEntity);
    }

    public void close(PlayerEntity playerEntity) {
        PlayerInventory playerInventory = playerEntity.inventory;
        if (!playerInventory.getCursorItem().isEmpty()) {
            playerEntity.dropItem(playerInventory.getCursorItem(), false);
            playerInventory.setCursorItem(ItemStack.EMPTY);
        }
    }

    public void onContentsChanged(Inventory inventory) {
        this.updateListeners();
    }

    public void setItem(int i, ItemStack itemStack) {
        this.getSlot(i).setItem(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public void setItems(List<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            this.getSlot(i).setItem(list.get(i));
        }
    }

    @Environment(EnvType.CLIENT)
    public void setData(int i, int j) {
    }

    @Environment(EnvType.CLIENT)
    public short nextInteractionId(PlayerInventory playerInventory) {
        this.nextInteractionId++;
        return this.nextInteractionId;
    }

    public boolean isSynced(PlayerEntity playerEntity) {
        return !this.restrictedPlayers.contains(playerEntity);
    }

    public void setSynced(PlayerEntity playerEntity, boolean bl) {
        if (bl) {
            this.restrictedPlayers.remove(playerEntity);
        } else {
            this.restrictedPlayers.add(playerEntity);
        }
    }

    public abstract boolean isValid(PlayerEntity playerEntity);

    protected boolean moveItem(ItemStack itemStack, int i, int j, boolean bl) {
        boolean bl2 = false;
        int k = i;
        if (bl) {
            k = j - 1;
        }

        if (itemStack.isStackable()) {
            while (!itemStack.isEmpty() && (bl ? k >= i : k < j)) {
                InventorySlot inventorySlot = this.slots.get(k);
                ItemStack itemStack2 = inventorySlot.getItem();
                if (!itemStack2.isEmpty()
                    && itemStack2.getItem() == itemStack.getItem()
                    && (!itemStack.hasCustomData() || itemStack.getMetadata() == itemStack2.getMetadata())
                    && ItemStack.matchesNbt(itemStack, itemStack2)) {
                    int l = itemStack2.getSize() + itemStack.getSize();
                    if (l <= itemStack.getMaxSize()) {
                        itemStack.setSize(0);
                        itemStack2.setSize(l);
                        inventorySlot.markDirty();
                        bl2 = true;
                    } else if (itemStack2.getSize() < itemStack.getMaxSize()) {
                        itemStack.decrease(itemStack.getMaxSize() - itemStack2.getSize());
                        itemStack2.setSize(itemStack.getMaxSize());
                        inventorySlot.markDirty();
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
                InventorySlot inventorySlot2 = this.slots.get(k);
                ItemStack itemStack3 = inventorySlot2.getItem();
                if (itemStack3.isEmpty() && inventorySlot2.isItemAllowed(itemStack)) {
                    if (itemStack.getSize() > inventorySlot2.getMaxStackSize()) {
                        inventorySlot2.setItem(itemStack.split(inventorySlot2.getMaxStackSize()));
                    } else {
                        inventorySlot2.setItem(itemStack.split(itemStack.getSize()));
                    }

                    inventorySlot2.markDirty();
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

    public static int unpackClickDragMode(int i) {
        return i >> 2 & 3;
    }

    public static int unpackClickDragStage(int i) {
        return i & 3;
    }

    @Environment(EnvType.CLIENT)
    public static int packClickData(int i, int j) {
        return i & 3 | (j & 3) << 2;
    }

    public static boolean isValidClickDragMode(int i, PlayerEntity playerEntity) {
        if (i == 0) {
            return true;
        } else {
            return i == 1 ? true : i == 2 && playerEntity.abilities.creativeMode;
        }
    }

    protected void dropClickDragging() {
        this.clickDragStage = 0;
        this.clickDragSlots.clear();
    }

    public static boolean canClickDragInto(@Nullable InventorySlot inventorySlot, ItemStack itemStack, boolean bl) {
        boolean bl2 = inventorySlot == null || !inventorySlot.hasItem();
        return !bl2 && itemStack.matchesItem(inventorySlot.getItem()) && ItemStack.matchesNbt(inventorySlot.getItem(), itemStack)
            ? inventorySlot.getItem().getSize() + (bl ? 0 : itemStack.getSize()) <= itemStack.getMaxSize()
            : bl2;
    }

    public static void updateClickDragStackSize(Set<InventorySlot> set, int i, ItemStack itemStack, int j) {
        switch (i) {
            case 0:
                itemStack.setSize(MathHelper.floor((float)itemStack.getSize() / set.size()));
                break;
            case 1:
                itemStack.setSize(1);
                break;
            case 2:
                itemStack.setSize(itemStack.getItem().getMaxStackSize());
        }

        itemStack.increase(j);
    }

    public boolean canClickDragInto(InventorySlot inventorySlot) {
        return true;
    }

    public static int getAnalogSignal(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof Inventory ? getAnalogSignal((Inventory)blockEntity) : 0;
    }

    public static int getAnalogSignal(@Nullable Inventory inventory) {
        if (inventory == null) {
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack = inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getSize() / Math.min(inventory.getMaxStackSize(), itemStack.getMaxSize());
                i++;
            }
        }

        f /= inventory.getSize();
        return MathHelper.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


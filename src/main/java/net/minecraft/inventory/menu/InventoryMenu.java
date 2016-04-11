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
import net.minecraft.util.math.MathHelper;

public abstract class InventoryMenu {
    public List<ItemStack> items = Lists.newArrayList();
    public List<InventorySlot> slots = Lists.newArrayList();
    public int networkId;
    @Environment(EnvType.CLIENT)
    private short nextInteractionId;
    private int clickDragMode = -1;
    private int clickDragStage;
    private final Set<InventorySlot> clickDragSlots = Sets.newHashSet();
    protected List<InventoryMenuListener> listeners = Lists.newArrayList();
    private Set<PlayerEntity> restrictedPlayers = Sets.newHashSet();

    protected InventorySlot addSlot(InventorySlot inventorySlot) {
        inventorySlot.index = this.slots.size();
        this.slots.add(inventorySlot);
        this.items.add(null);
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

    public List<ItemStack> getItems() {
        List<ItemStack> list = Lists.newArrayList();

        for (int i = 0; i < this.slots.size(); i++) {
            list.add(this.slots.get(i).getItem());
        }

        return list;
    }

    public void updateListeners() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getItem();
            ItemStack itemStack2 = this.items.get(i);
            if (!ItemStack.matches(itemStack2, itemStack)) {
                itemStack2 = itemStack == null ? null : itemStack.copy();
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

    @Nullable
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        InventorySlot inventorySlot = this.slots.get(i);
        return inventorySlot != null ? inventorySlot.getItem() : null;
    }

    @Nullable
    public ItemStack onClickSlot(int i, int j, ActionType actionType, PlayerEntity playerEntity) {
        ItemStack itemStack = null;
        PlayerInventory playerInventory = playerEntity.inventory;
        if (actionType == ActionType.QUICK_CRAFT) {
            int k = this.clickDragStage;
            this.clickDragStage = unpackClickDragStage(j);
            if ((k != 1 || this.clickDragStage != 2) && k != this.clickDragStage) {
                this.dropClickDragging();
            } else if (playerInventory.getCursorItem() == null) {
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
                if (inventorySlot != null
                    && canClickDragInto(inventorySlot, playerInventory.getCursorItem(), true)
                    && inventorySlot.isItemAllowed(playerInventory.getCursorItem())
                    && playerInventory.getCursorItem().size > this.clickDragSlots.size()
                    && this.canClickDragInto(inventorySlot)) {
                    this.clickDragSlots.add(inventorySlot);
                }
            } else if (this.clickDragStage == 2) {
                if (!this.clickDragSlots.isEmpty()) {
                    ItemStack itemStack2 = playerInventory.getCursorItem().copy();
                    int l = playerInventory.getCursorItem().size;

                    for (InventorySlot inventorySlot2 : this.clickDragSlots) {
                        if (inventorySlot2 != null
                            && canClickDragInto(inventorySlot2, playerInventory.getCursorItem(), true)
                            && inventorySlot2.isItemAllowed(playerInventory.getCursorItem())
                            && playerInventory.getCursorItem().size >= this.clickDragSlots.size()
                            && this.canClickDragInto(inventorySlot2)) {
                            ItemStack itemStack3 = itemStack2.copy();
                            int m = inventorySlot2.hasItem() ? inventorySlot2.getItem().size : 0;
                            updateClickDragStackSize(this.clickDragSlots, this.clickDragMode, itemStack3, m);
                            if (itemStack3.size > itemStack3.getMaxSize()) {
                                itemStack3.size = itemStack3.getMaxSize();
                            }

                            if (itemStack3.size > inventorySlot2.getMaxStackSize(itemStack3)) {
                                itemStack3.size = inventorySlot2.getMaxStackSize(itemStack3);
                            }

                            l -= itemStack3.size - m;
                            inventorySlot2.setItem(itemStack3);
                        }
                    }

                    itemStack2.size = l;
                    if (itemStack2.size <= 0) {
                        itemStack2 = null;
                    }

                    playerInventory.setCursorItem(itemStack2);
                }

                this.dropClickDragging();
            } else {
                this.dropClickDragging();
            }
        } else if (this.clickDragStage != 0) {
            this.dropClickDragging();
        } else if ((actionType == ActionType.PICKUP || actionType == ActionType.QUICK_MOVE) && (j == 0 || j == 1)) {
            if (i == -999) {
                if (playerInventory.getCursorItem() != null) {
                    if (j == 0) {
                        playerEntity.dropItem(playerInventory.getCursorItem(), true);
                        playerInventory.setCursorItem(null);
                    }

                    if (j == 1) {
                        playerEntity.dropItem(playerInventory.getCursorItem().split(1), true);
                        if (playerInventory.getCursorItem().size == 0) {
                            playerInventory.setCursorItem(null);
                        }
                    }
                }
            } else if (actionType == ActionType.QUICK_MOVE) {
                if (i < 0) {
                    return null;
                }

                InventorySlot inventorySlot3 = this.slots.get(i);
                if (inventorySlot3 != null && inventorySlot3.canPickUp(playerEntity)) {
                    ItemStack itemStack4 = inventorySlot3.getItem();
                    if (itemStack4 != null && itemStack4.size <= 0) {
                        itemStack = itemStack4.copy();
                        inventorySlot3.setItem(null);
                    }

                    ItemStack itemStack5 = this.quickMoveItem(playerEntity, i);
                    if (itemStack5 != null) {
                        Item item = itemStack5.getItem();
                        itemStack = itemStack5.copy();
                        if (inventorySlot3.getItem() != null && inventorySlot3.getItem().getItem() == item) {
                            this.clickSlot(i, j, true, playerEntity);
                        }
                    }
                }
            } else {
                if (i < 0) {
                    return null;
                }

                InventorySlot inventorySlot4 = this.slots.get(i);
                if (inventorySlot4 != null) {
                    ItemStack itemStack6 = inventorySlot4.getItem();
                    ItemStack itemStack7 = playerInventory.getCursorItem();
                    if (itemStack6 != null) {
                        itemStack = itemStack6.copy();
                    }

                    if (itemStack6 == null) {
                        if (itemStack7 != null && inventorySlot4.isItemAllowed(itemStack7)) {
                            int n = j == 0 ? itemStack7.size : 1;
                            if (n > inventorySlot4.getMaxStackSize(itemStack7)) {
                                n = inventorySlot4.getMaxStackSize(itemStack7);
                            }

                            inventorySlot4.setItem(itemStack7.split(n));
                            if (itemStack7.size == 0) {
                                playerInventory.setCursorItem(null);
                            }
                        }
                    } else if (inventorySlot4.canPickUp(playerEntity)) {
                        if (itemStack7 == null) {
                            if (itemStack6.size > 0) {
                                int o = j == 0 ? itemStack6.size : (itemStack6.size + 1) / 2;
                                playerInventory.setCursorItem(inventorySlot4.removeItem(o));
                                if (itemStack6.size <= 0) {
                                    inventorySlot4.setItem(null);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            } else {
                                inventorySlot4.setItem(null);
                                playerInventory.setCursorItem(null);
                            }
                        } else if (inventorySlot4.isItemAllowed(itemStack7)) {
                            if (itemStack6.getItem() == itemStack7.getItem()
                                && itemStack6.getMetadata() == itemStack7.getMetadata()
                                && ItemStack.matchesNbt(itemStack6, itemStack7)) {
                                int p = j == 0 ? itemStack7.size : 1;
                                if (p > inventorySlot4.getMaxStackSize(itemStack7) - itemStack6.size) {
                                    p = inventorySlot4.getMaxStackSize(itemStack7) - itemStack6.size;
                                }

                                if (p > itemStack7.getMaxSize() - itemStack6.size) {
                                    p = itemStack7.getMaxSize() - itemStack6.size;
                                }

                                itemStack7.split(p);
                                if (itemStack7.size == 0) {
                                    playerInventory.setCursorItem(null);
                                }

                                itemStack6.size += p;
                            } else if (itemStack7.size <= inventorySlot4.getMaxStackSize(itemStack7)) {
                                inventorySlot4.setItem(itemStack7);
                                playerInventory.setCursorItem(itemStack6);
                            }
                        } else if (itemStack6.getItem() == itemStack7.getItem()
                            && itemStack7.getMaxSize() > 1
                            && (!itemStack6.hasCustomData() || itemStack6.getMetadata() == itemStack7.getMetadata())
                            && ItemStack.matchesNbt(itemStack6, itemStack7)) {
                            int q = itemStack6.size;
                            if (q > 0 && q + itemStack7.size <= itemStack7.getMaxSize()) {
                                itemStack7.size += q;
                                itemStack6 = inventorySlot4.removeItem(q);
                                if (itemStack6.size == 0) {
                                    inventorySlot4.setItem(null);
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
            if (itemStack8 != null && itemStack8.size <= 0) {
                itemStack8 = null;
                playerInventory.setItem(j, null);
            }

            ItemStack itemStack9 = inventorySlot5.getItem();
            if (itemStack8 != null || itemStack9 != null) {
                if (itemStack8 == null) {
                    if (inventorySlot5.canPickUp(playerEntity)) {
                        ItemStack itemStack10 = itemStack9;
                        playerInventory.setItem(j, itemStack10);
                        inventorySlot5.setItem(null);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack10);
                    }
                } else if (itemStack9 == null) {
                    if (inventorySlot5.isItemAllowed(itemStack8)) {
                        int r = inventorySlot5.getMaxStackSize(itemStack8);
                        if (itemStack8.size > r) {
                            inventorySlot5.setItem(itemStack8.split(r));
                        } else {
                            inventorySlot5.setItem(itemStack8);
                            playerInventory.setItem(j, null);
                        }
                    }
                } else if (inventorySlot5.canPickUp(playerEntity) && inventorySlot5.isItemAllowed(itemStack8)) {
                    int s = inventorySlot5.getMaxStackSize(itemStack8);
                    if (itemStack8.size > s) {
                        inventorySlot5.setItem(itemStack8.split(s));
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
        } else if (actionType == ActionType.CLONE && playerEntity.abilities.creativeMode && playerInventory.getCursorItem() == null && i >= 0) {
            InventorySlot inventorySlot6 = this.slots.get(i);
            if (inventorySlot6 != null && inventorySlot6.hasItem()) {
                if (inventorySlot6.getItem().size > 0) {
                    ItemStack itemStack11 = inventorySlot6.getItem().copy();
                    itemStack11.size = itemStack11.getMaxSize();
                    playerInventory.setCursorItem(itemStack11);
                } else {
                    inventorySlot6.setItem(null);
                }
            }
        } else if (actionType == ActionType.THROW && playerInventory.getCursorItem() == null && i >= 0) {
            InventorySlot inventorySlot7 = this.slots.get(i);
            if (inventorySlot7 != null && inventorySlot7.hasItem() && inventorySlot7.canPickUp(playerEntity)) {
                ItemStack itemStack12 = inventorySlot7.removeItem(j == 0 ? 1 : inventorySlot7.getItem().size);
                inventorySlot7.onItemRemoved(playerEntity, itemStack12);
                playerEntity.dropItem(itemStack12, true);
            }
        } else if (actionType == ActionType.PICKUP_ALL && i >= 0) {
            InventorySlot inventorySlot8 = this.slots.get(i);
            ItemStack itemStack13 = playerInventory.getCursorItem();
            if (itemStack13 != null && (inventorySlot8 == null || !inventorySlot8.hasItem() || !inventorySlot8.canPickUp(playerEntity))) {
                int t = j == 0 ? 0 : this.slots.size() - 1;
                int u = j == 0 ? 1 : -1;

                for (int v = 0; v < 2; v++) {
                    for (int w = t; w >= 0 && w < this.slots.size() && itemStack13.size < itemStack13.getMaxSize(); w += u) {
                        InventorySlot inventorySlot9 = this.slots.get(w);
                        if (inventorySlot9.hasItem()
                            && canClickDragInto(inventorySlot9, itemStack13, true)
                            && inventorySlot9.canPickUp(playerEntity)
                            && this.canRemoveForPickupAll(itemStack13, inventorySlot9)
                            && (v != 0 || inventorySlot9.getItem().size != inventorySlot9.getItem().getMaxSize())) {
                            int x = Math.min(itemStack13.getMaxSize() - itemStack13.size, inventorySlot9.getItem().size);
                            ItemStack itemStack14 = inventorySlot9.removeItem(x);
                            itemStack13.size += x;
                            if (itemStack14.size <= 0) {
                                inventorySlot9.setItem(null);
                            }

                            inventorySlot9.onItemRemoved(playerEntity, itemStack14);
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
        if (playerInventory.getCursorItem() != null) {
            playerEntity.dropItem(playerInventory.getCursorItem(), false);
            playerInventory.setCursorItem(null);
        }
    }

    public void onContentsChanged(Inventory inventory) {
        this.updateListeners();
    }

    public void setItem(int i, ItemStack itemStack) {
        this.getSlot(i).setItem(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public void setItems(ItemStack[] itemStacks) {
        for (int i = 0; i < itemStacks.length; i++) {
            this.getSlot(i).setItem(itemStacks[i]);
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
            while (itemStack.size > 0 && (!bl && k < j || bl && k >= i)) {
                InventorySlot inventorySlot = this.slots.get(k);
                ItemStack itemStack2 = inventorySlot.getItem();
                if (itemStack2 != null && areItemsTheSame(itemStack, itemStack2)) {
                    int l = itemStack2.size + itemStack.size;
                    if (l <= itemStack.getMaxSize()) {
                        itemStack.size = 0;
                        itemStack2.size = l;
                        inventorySlot.markDirty();
                        bl2 = true;
                    } else if (itemStack2.size < itemStack.getMaxSize()) {
                        itemStack.size = itemStack.size - (itemStack.getMaxSize() - itemStack2.size);
                        itemStack2.size = itemStack.getMaxSize();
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

        if (itemStack.size > 0) {
            if (bl) {
                k = j - 1;
            } else {
                k = i;
            }

            while (!bl && k < j || bl && k >= i) {
                InventorySlot inventorySlot2 = this.slots.get(k);
                ItemStack itemStack3 = inventorySlot2.getItem();
                if (itemStack3 == null) {
                    inventorySlot2.setItem(itemStack.copy());
                    inventorySlot2.markDirty();
                    itemStack.size = 0;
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

    private static boolean areItemsTheSame(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.getItem() == itemStack.getItem()
            && (!itemStack.hasCustomData() || itemStack.getMetadata() == itemStack2.getMetadata())
            && ItemStack.matchesNbt(itemStack, itemStack2);
    }

    public static int unpackClickDragMode(int i) {
        return i >> 2 & 3;
    }

    public static int unpackClickDragStage(int i) {
        return i & 3;
    }

    public static boolean isValidClickDragMode(int i, PlayerEntity playerEntity) {
        if (i == 0) {
            return true;
        } else {
            return i == 1 ? true : i == 2 && playerEntity.abilities.creativeMode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static int packClickData(int i, int j) {
        return i & 3 | (j & 3) << 2;
    }

    protected void dropClickDragging() {
        this.clickDragStage = 0;
        this.clickDragSlots.clear();
    }

    public static boolean canClickDragInto(InventorySlot inventorySlot, ItemStack itemStack, boolean bl) {
        boolean bl2 = inventorySlot == null || !inventorySlot.hasItem();
        if (inventorySlot != null
            && inventorySlot.hasItem()
            && itemStack != null
            && itemStack.matchesItem(inventorySlot.getItem())
            && ItemStack.matchesNbt(inventorySlot.getItem(), itemStack)) {
            int var10002 = bl ? 0 : itemStack.size;
            bl2 |= inventorySlot.getItem().size + var10002 <= itemStack.getMaxSize();
        }

        return bl2;
    }

    public static void updateClickDragStackSize(Set<InventorySlot> set, int i, ItemStack itemStack, int j) {
        switch (i) {
            case 0:
                itemStack.size = MathHelper.floor((float)itemStack.size / set.size());
                break;
            case 1:
                itemStack.size = 1;
                break;
            case 2:
                itemStack.size = itemStack.getItem().getMaxStackSize();
        }

        itemStack.size += j;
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
            if (itemStack != null) {
                f += (float)itemStack.size / Math.min(inventory.getMaxStackSize(), itemStack.getMaxSize());
                i++;
            }
        }

        f /= inventory.getSize();
        return MathHelper.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


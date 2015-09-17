package net.minecraft.inventory.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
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
        return inventorySlot != null ? inventorySlot.getItem() : null;
    }

    public ItemStack onClickSlot(int i, int j, int k, PlayerEntity playerEntity) {
        ItemStack itemStack = null;
        PlayerInventory playerInventory = playerEntity.inventory;
        if (k == 5) {
            int l = this.clickDragStage;
            this.clickDragStage = unpackClickDragStage(j);
            if ((l != 1 || this.clickDragStage != 2) && l != this.clickDragStage) {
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
                    int m = playerInventory.getCursorItem().size;

                    for (InventorySlot inventorySlot2 : this.clickDragSlots) {
                        if (inventorySlot2 != null
                            && canClickDragInto(inventorySlot2, playerInventory.getCursorItem(), true)
                            && inventorySlot2.isItemAllowed(playerInventory.getCursorItem())
                            && playerInventory.getCursorItem().size >= this.clickDragSlots.size()
                            && this.canClickDragInto(inventorySlot2)) {
                            ItemStack itemStack3 = itemStack2.copy();
                            int n = inventorySlot2.hasItem() ? inventorySlot2.getItem().size : 0;
                            updateClickDragStackSize(this.clickDragSlots, this.clickDragMode, itemStack3, n);
                            if (itemStack3.size > itemStack3.getMaxSize()) {
                                itemStack3.size = itemStack3.getMaxSize();
                            }

                            if (itemStack3.size > inventorySlot2.getMaxStackSize(itemStack3)) {
                                itemStack3.size = inventorySlot2.getMaxStackSize(itemStack3);
                            }

                            m -= itemStack3.size - n;
                            inventorySlot2.setItem(itemStack3);
                        }
                    }

                    itemStack2.size = m;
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
        } else if ((k == 0 || k == 1) && (j == 0 || j == 1)) {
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
            } else if (k == 1) {
                if (i < 0) {
                    return null;
                }

                InventorySlot inventorySlot3 = this.slots.get(i);
                if (inventorySlot3 != null && inventorySlot3.canPickUp(playerEntity)) {
                    ItemStack itemStack4 = this.quickMoveItem(playerEntity, i);
                    if (itemStack4 != null) {
                        if (itemStack4.size > 0) {
                            Item item = itemStack4.getItem();
                            itemStack = itemStack4.copy();
                            if (inventorySlot3.getItem() != null && inventorySlot3.getItem().getItem() == item) {
                                this.clickSlot(i, j, true, playerEntity);
                            }
                        } else {
                            itemStack = itemStack4.copy();
                            inventorySlot3.setItem(null);
                        }
                    } else {
                        inventorySlot3.setItem(null);
                    }
                }
            } else {
                if (i < 0) {
                    return null;
                }

                InventorySlot inventorySlot4 = this.slots.get(i);
                if (inventorySlot4 != null) {
                    ItemStack itemStack5 = inventorySlot4.getItem();
                    ItemStack itemStack6 = playerInventory.getCursorItem();
                    if (itemStack5 != null) {
                        itemStack = itemStack5.copy();
                    }

                    if (itemStack5 == null) {
                        if (itemStack6 != null && inventorySlot4.isItemAllowed(itemStack6)) {
                            int o = j == 0 ? itemStack6.size : 1;
                            if (o > inventorySlot4.getMaxStackSize(itemStack6)) {
                                o = inventorySlot4.getMaxStackSize(itemStack6);
                            }

                            if (itemStack6.size >= o) {
                                inventorySlot4.setItem(itemStack6.split(o));
                            }

                            if (itemStack6.size == 0) {
                                playerInventory.setCursorItem(null);
                            }
                        }
                    } else if (inventorySlot4.canPickUp(playerEntity)) {
                        if (itemStack6 == null) {
                            if (itemStack5.size > 0) {
                                int p = j == 0 ? itemStack5.size : (itemStack5.size + 1) / 2;
                                ItemStack itemStack7 = inventorySlot4.removeItem(p);
                                playerInventory.setCursorItem(itemStack7);
                                if (itemStack5.size <= 0) {
                                    inventorySlot4.setItem(null);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            } else {
                                inventorySlot4.setItem(null);
                                playerInventory.setCursorItem(null);
                            }
                        } else if (inventorySlot4.isItemAllowed(itemStack6)) {
                            if (itemStack5.getItem() == itemStack6.getItem()
                                && itemStack5.getMetadata() == itemStack6.getMetadata()
                                && ItemStack.matchesNbt(itemStack5, itemStack6)) {
                                int q = j == 0 ? itemStack6.size : 1;
                                if (q > inventorySlot4.getMaxStackSize(itemStack6) - itemStack5.size) {
                                    q = inventorySlot4.getMaxStackSize(itemStack6) - itemStack5.size;
                                }

                                if (q > itemStack6.getMaxSize() - itemStack5.size) {
                                    q = itemStack6.getMaxSize() - itemStack5.size;
                                }

                                itemStack6.split(q);
                                if (itemStack6.size == 0) {
                                    playerInventory.setCursorItem(null);
                                }

                                itemStack5.size += q;
                            } else if (itemStack6.size <= inventorySlot4.getMaxStackSize(itemStack6)) {
                                inventorySlot4.setItem(itemStack6);
                                playerInventory.setCursorItem(itemStack5);
                            }
                        } else if (itemStack5.getItem() == itemStack6.getItem()
                            && itemStack6.getMaxSize() > 1
                            && (!itemStack5.hasCustomData() || itemStack5.getMetadata() == itemStack6.getMetadata())
                            && ItemStack.matchesNbt(itemStack5, itemStack6)) {
                            int r = itemStack5.size;
                            if (r > 0 && r + itemStack6.size <= itemStack6.getMaxSize()) {
                                itemStack6.size += r;
                                itemStack5 = inventorySlot4.removeItem(r);
                                if (itemStack5.size == 0) {
                                    inventorySlot4.setItem(null);
                                }

                                inventorySlot4.onItemRemoved(playerEntity, playerInventory.getCursorItem());
                            }
                        }
                    }

                    inventorySlot4.markDirty();
                }
            }
        } else if (k == 2 && j >= 0 && j < 9) {
            InventorySlot inventorySlot5 = this.slots.get(i);
            if (inventorySlot5.canPickUp(playerEntity)) {
                ItemStack itemStack8 = playerInventory.getItem(j);
                if (itemStack8 != null && itemStack8.size <= 0) {
                    itemStack8 = null;
                    playerInventory.setItem(j, null);
                }

                boolean bl = itemStack8 == null || inventorySlot5.inventory == playerInventory && inventorySlot5.isItemAllowed(itemStack8);
                int s = -1;
                if (!bl) {
                    s = playerInventory.getEmptySlot();
                    bl |= s != -1;
                }

                if (inventorySlot5.hasItem() && bl) {
                    ItemStack itemStack9 = inventorySlot5.getItem();
                    playerInventory.setItem(j, itemStack9.copy());
                    if ((inventorySlot5.inventory != playerInventory || !inventorySlot5.isItemAllowed(itemStack8)) && itemStack8 != null) {
                        if (s > -1) {
                            playerInventory.addItem(itemStack8);
                            inventorySlot5.removeItem(itemStack9.size);
                            inventorySlot5.setItem(null);
                            inventorySlot5.onItemRemoved(playerEntity, itemStack9);
                        }
                    } else {
                        inventorySlot5.removeItem(itemStack9.size);
                        inventorySlot5.setItem(itemStack8);
                        inventorySlot5.onItemRemoved(playerEntity, itemStack9);
                    }
                } else if (!inventorySlot5.hasItem() && itemStack8 != null && inventorySlot5.isItemAllowed(itemStack8)) {
                    playerInventory.setItem(j, null);
                    inventorySlot5.setItem(itemStack8);
                }
            }
        } else if (k == 3 && playerEntity.abilities.creativeMode && playerInventory.getCursorItem() == null && i >= 0) {
            InventorySlot inventorySlot6 = this.slots.get(i);
            if (inventorySlot6 != null && inventorySlot6.hasItem()) {
                if (inventorySlot6.getItem().size > 0) {
                    ItemStack itemStack10 = inventorySlot6.getItem().copy();
                    itemStack10.size = itemStack10.getMaxSize();
                    playerInventory.setCursorItem(itemStack10);
                } else {
                    inventorySlot6.setItem(null);
                }
            }
        } else if (k == 4 && playerInventory.getCursorItem() == null && i >= 0) {
            InventorySlot inventorySlot7 = this.slots.get(i);
            if (inventorySlot7 != null && inventorySlot7.hasItem() && inventorySlot7.canPickUp(playerEntity)) {
                ItemStack itemStack11 = inventorySlot7.removeItem(j == 0 ? 1 : inventorySlot7.getItem().size);
                inventorySlot7.onItemRemoved(playerEntity, itemStack11);
                playerEntity.dropItem(itemStack11, true);
            }
        } else if (k == 6 && i >= 0) {
            InventorySlot inventorySlot8 = this.slots.get(i);
            ItemStack itemStack12 = playerInventory.getCursorItem();
            if (itemStack12 != null && (inventorySlot8 == null || !inventorySlot8.hasItem() || !inventorySlot8.canPickUp(playerEntity))) {
                int t = j == 0 ? 0 : this.slots.size() - 1;
                int u = j == 0 ? 1 : -1;

                for (int v = 0; v < 2; v++) {
                    for (int w = t; w >= 0 && w < this.slots.size() && itemStack12.size < itemStack12.getMaxSize(); w += u) {
                        InventorySlot inventorySlot9 = this.slots.get(w);
                        if (inventorySlot9.hasItem()
                            && canClickDragInto(inventorySlot9, itemStack12, true)
                            && inventorySlot9.canPickUp(playerEntity)
                            && this.canRemoveForPickupAll(itemStack12, inventorySlot9)
                            && (v != 0 || inventorySlot9.getItem().size != inventorySlot9.getItem().getMaxSize())) {
                            int x = Math.min(itemStack12.getMaxSize() - itemStack12.size, inventorySlot9.getItem().size);
                            ItemStack itemStack13 = inventorySlot9.removeItem(x);
                            itemStack12.size += x;
                            if (itemStack13.size <= 0) {
                                inventorySlot9.setItem(null);
                            }

                            inventorySlot9.onItemRemoved(playerEntity, itemStack13);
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
        this.onClickSlot(i, j, 1, playerEntity);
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
                if (itemStack2 != null
                    && itemStack2.getItem() == itemStack.getItem()
                    && (!itemStack.hasCustomData() || itemStack.getMetadata() == itemStack2.getMetadata())
                    && ItemStack.matchesNbt(itemStack, itemStack2)) {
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

    public static int getAnalogSignal(BlockEntity blockEntity) {
        return blockEntity instanceof Inventory ? getAnalogSignal((Inventory)blockEntity) : 0;
    }

    public static int getAnalogSignal(Inventory inventory) {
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


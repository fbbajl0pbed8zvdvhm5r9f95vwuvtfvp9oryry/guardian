package net.minecraft.inventory.menu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public abstract class InventoryMenu {
    public List items = new ArrayList();
    public List slots = new ArrayList();
    public int networkId = 0;
    private short nextInteractionId = 0;
    protected List listeners = new ArrayList();
    private Set restrictedPlayers = new HashSet();

    protected InventorySlot addSlot(InventorySlot var1) {
        var1.index = this.slots.size();
        this.slots.add(var1);
        this.items.add(null);
        return var1;
    }

    public void addListener(InventoryMenuListener var1) {
        if (this.listeners.contains(var1)) {
            throw new IllegalArgumentException("Listener already listening");
        }

        this.listeners.add(var1);
        var1.onMenuChanged(this, this.getItems());
        this.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    public void removeListener(InventoryMenuListener var1) {
        this.listeners.remove(var1);
    }

    public List getItems() {
        ArrayList var1 = new ArrayList();

        for (int var2 = 0; var2 < this.slots.size(); var2++) {
            var1.add(((InventorySlot)this.slots.get(var2)).getItem());
        }

        return var1;
    }

    public void updateListeners() {
        for (int var1 = 0; var1 < this.slots.size(); var1++) {
            ItemStack var2 = ((InventorySlot)this.slots.get(var1)).getItem();
            ItemStack var3 = (ItemStack)this.items.get(var1);
            if (!ItemStack.matches(var3, var2)) {
                var3 = var2 == null ? null : var2.copy();
                this.items.set(var1, var3);

                for (int var4 = 0; var4 < this.listeners.size(); var4++) {
                    ((InventoryMenuListener)this.listeners.get(var4)).onSlotChanged(this, var1, var3);
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity var1, int var2) {
        return false;
    }

    public InventorySlot getSlot(Inventory var1, int var2) {
        for (int var3 = 0; var3 < this.slots.size(); var3++) {
            InventorySlot var4 = (InventorySlot)this.slots.get(var3);
            if (var4.equals(var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    public InventorySlot getSlot(int var1) {
        return (InventorySlot)this.slots.get(var1);
    }

    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        InventorySlot var3 = (InventorySlot)this.slots.get(var2);
        return var3 != null ? var3.getItem() : null;
    }

    public ItemStack onClickSlot(int var1, int var2, int var3, PlayerEntity var4) {
        ItemStack var5 = null;
        PlayerInventory var6 = var4.inventory;
        if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
            if (var1 == -999) {
                if (var6.getCursorItem() != null && var1 == -999) {
                    if (var2 == 0) {
                        var4.dropItem(var6.getCursorItem());
                        var6.setCursorItem(null);
                    }

                    if (var2 == 1) {
                        var4.dropItem(var6.getCursorItem().split(1));
                        if (var6.getCursorItem().size == 0) {
                            var6.setCursorItem(null);
                        }
                    }
                }
            } else if (var3 == 1) {
                InventorySlot var13 = (InventorySlot)this.slots.get(var1);
                if (var13 != null && var13.canPickUp(var4)) {
                    ItemStack var16 = this.quickMoveItem(var4, var1);
                    if (var16 != null) {
                        int var19 = var16.id;
                        var5 = var16.copy();
                        if (var13 != null && var13.getItem() != null && var13.getItem().id == var19) {
                            this.clickSlot(var1, var2, true, var4);
                        }
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                InventorySlot var14 = (InventorySlot)this.slots.get(var1);
                if (var14 != null) {
                    ItemStack var17 = var14.getItem();
                    ItemStack var20 = var6.getCursorItem();
                    if (var17 != null) {
                        var5 = var17.copy();
                    }

                    if (var17 == null) {
                        if (var20 != null && var14.isItemAllowed(var20)) {
                            int var24 = var2 == 0 ? var20.size : 1;
                            if (var24 > var14.getMaxStackSize()) {
                                var24 = var14.getMaxStackSize();
                            }

                            var14.setItem(var20.split(var24));
                            if (var20.size == 0) {
                                var6.setCursorItem(null);
                            }
                        }
                    } else if (var14.canPickUp(var4)) {
                        if (var20 == null) {
                            int var23 = var2 == 0 ? var17.size : (var17.size + 1) / 2;
                            ItemStack var25 = var14.removeItem(var23);
                            var6.setCursorItem(var25);
                            if (var17.size == 0) {
                                var14.setItem(null);
                            }

                            var14.onItemRemoved(var4, var6.getCursorItem());
                        } else if (!var14.isItemAllowed(var20)) {
                            if (var17.id == var20.id
                                && var20.getMaxSize() > 1
                                && (!var17.hasCustomData() || var17.getMetadata() == var20.getMetadata())
                                && ItemStack.matchesNbt(var17, var20)) {
                                int var22 = var17.size;
                                if (var22 > 0 && var22 + var20.size <= var20.getMaxSize()) {
                                    var20.size += var22;
                                    var17 = var14.removeItem(var22);
                                    if (var17.size == 0) {
                                        var14.setItem(null);
                                    }

                                    var14.onItemRemoved(var4, var6.getCursorItem());
                                }
                            }
                        } else if (var17.id == var20.id
                            && (!var17.hasCustomData() || var17.getMetadata() == var20.getMetadata())
                            && ItemStack.matchesNbt(var17, var20)) {
                            int var21 = var2 == 0 ? var20.size : 1;
                            if (var21 > var14.getMaxStackSize() - var17.size) {
                                var21 = var14.getMaxStackSize() - var17.size;
                            }

                            if (var21 > var20.getMaxSize() - var17.size) {
                                var21 = var20.getMaxSize() - var17.size;
                            }

                            var20.split(var21);
                            if (var20.size == 0) {
                                var6.setCursorItem(null);
                            }

                            var17.size += var21;
                        } else if (var20.size <= var14.getMaxStackSize()) {
                            var14.setItem(var20);
                            var6.setCursorItem(var17);
                        }
                    }

                    var14.markDirty();
                }
            }
        } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
            InventorySlot var12 = (InventorySlot)this.slots.get(var1);
            if (var12.canPickUp(var4)) {
                ItemStack var15 = var6.getItem(var2);
                boolean var9 = var15 == null || var12.inventory == var6 && var12.isItemAllowed(var15);
                int var10 = -1;
                if (!var9) {
                    var10 = var6.getEmptySlot();
                    var9 |= var10 > -1;
                }

                if (var12.hasItem() && var9) {
                    ItemStack var11 = var12.getItem();
                    var6.setItem(var2, var11);
                    if ((var12.inventory != var6 || !var12.isItemAllowed(var15)) && var15 != null) {
                        if (var10 > -1) {
                            var6.addItem(var15);
                            var12.removeItem(var11.size);
                            var12.setItem(null);
                            var12.onItemRemoved(var4, var11);
                        }
                    } else {
                        var12.removeItem(var11.size);
                        var12.setItem(var15);
                        var12.onItemRemoved(var4, var11);
                    }
                } else if (!var12.hasItem() && var15 != null && var12.isItemAllowed(var15)) {
                    var6.setItem(var2, null);
                    var12.setItem(var15);
                }
            }
        } else if (var3 == 3 && var4.abilities.creativeMode && var6.getCursorItem() == null && var1 >= 0) {
            InventorySlot var7 = (InventorySlot)this.slots.get(var1);
            if (var7 != null && var7.hasItem()) {
                ItemStack var8 = var7.getItem().copy();
                var8.size = var8.getMaxSize();
                var6.setCursorItem(var8);
            }
        }

        return var5;
    }

    protected void clickSlot(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.onClickSlot(var1, var2, 1, var4);
    }

    public void close(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;
        if (var2.getCursorItem() != null) {
            var1.dropItem(var2.getCursorItem());
            var2.setCursorItem(null);
        }
    }

    public void onContentsChanged(Inventory var1) {
        this.updateListeners();
    }

    public void setItem(int var1, ItemStack var2) {
        this.getSlot(var1).setItem(var2);
    }

    public boolean isSynced(PlayerEntity var1) {
        return !this.restrictedPlayers.contains(var1);
    }

    @Environment(EnvType.CLIENT)
    public void setItems(ItemStack[] var1) {
        for (int var2 = 0; var2 < var1.length; var2++) {
            this.getSlot(var2).setItem(var1[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public void setData(int var1, int var2) {
    }

    @Environment(EnvType.CLIENT)
    public short nextInteractionId(PlayerInventory var1) {
        this.nextInteractionId++;
        return this.nextInteractionId;
    }

    public void setSynced(PlayerEntity var1, boolean var2) {
        if (var2) {
            this.restrictedPlayers.remove(var1);
        } else {
            this.restrictedPlayers.add(var1);
        }
    }

    public abstract boolean isValid(PlayerEntity playerEntity);

    protected boolean moveItem(ItemStack var1, int var2, int var3, boolean var4) {
        boolean var5 = false;
        int var6 = var2;
        if (var4) {
            var6 = var3 - 1;
        }

        if (var1.isStackable()) {
            while (var1.size > 0 && (!var4 && var6 < var3 || var4 && var6 >= var2)) {
                InventorySlot var7 = (InventorySlot)this.slots.get(var6);
                ItemStack var8 = var7.getItem();
                if (var8 != null
                    && var8.id == var1.id
                    && (!var1.hasCustomData() || var1.getMetadata() == var8.getMetadata())
                    && ItemStack.matchesNbt(var1, var8)) {
                    int var9 = var8.size + var1.size;
                    if (var9 <= var1.getMaxSize()) {
                        var1.size = 0;
                        var8.size = var9;
                        var7.markDirty();
                        var5 = true;
                    } else if (var8.size < var1.getMaxSize()) {
                        var1.size = var1.size - (var1.getMaxSize() - var8.size);
                        var8.size = var1.getMaxSize();
                        var7.markDirty();
                        var5 = true;
                    }
                }

                if (var4) {
                    var6--;
                } else {
                    var6++;
                }
            }
        }

        if (var1.size > 0) {
            if (var4) {
                var6 = var3 - 1;
            } else {
                var6 = var2;
            }

            while (!var4 && var6 < var3 || var4 && var6 >= var2) {
                InventorySlot var11 = (InventorySlot)this.slots.get(var6);
                ItemStack var12 = var11.getItem();
                if (var12 == null) {
                    var11.setItem(var1.copy());
                    var11.markDirty();
                    var1.size = 0;
                    var5 = true;
                    break;
                }

                if (var4) {
                    var6--;
                } else {
                    var6++;
                }
            }
        }

        return var5;
    }
}


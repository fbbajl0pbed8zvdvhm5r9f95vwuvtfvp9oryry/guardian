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

    public List getItems() {
        ArrayList var1 = new ArrayList();

        for (InventorySlot var3 : this.slots) {
            var1.add(var3.getItem());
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

                for (InventoryMenuListener var5 : this.listeners) {
                    var5.onSlotChanged(this, var1, var3);
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity var1, int var2) {
        return false;
    }

    public InventorySlot getSlot(Inventory var1, int var2) {
        for (InventorySlot var4 : this.slots) {
            if (var4.equals(var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    public InventorySlot getSlot(int var1) {
        return (InventorySlot)this.slots.get(var1);
    }

    public ItemStack quickMoveItem(int var1) {
        InventorySlot var2 = (InventorySlot)this.slots.get(var1);
        return var2 != null ? var2.getItem() : null;
    }

    public ItemStack onClickSlot(int var1, int var2, boolean var3, PlayerEntity var4) {
        ItemStack var5 = null;
        if (var2 > 1) {
            return null;
        }

        if (var2 == 0 || var2 == 1) {
            PlayerInventory var6 = var4.inventory;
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
            } else if (var3) {
                ItemStack var7 = this.quickMoveItem(var1);
                if (var7 != null) {
                    int var8 = var7.id;
                    var5 = var7.copy();
                    InventorySlot var9 = (InventorySlot)this.slots.get(var1);
                    if (var9 != null && var9.getItem() != null && var9.getItem().id == var8) {
                        this.clickSlot(var1, var2, var3, var4);
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                InventorySlot var12 = (InventorySlot)this.slots.get(var1);
                if (var12 != null) {
                    ItemStack var13 = var12.getItem();
                    ItemStack var15 = var6.getCursorItem();
                    if (var13 != null) {
                        var5 = var13.copy();
                    }

                    if (var13 == null) {
                        if (var15 != null && var12.isItemAllowed(var15)) {
                            int var18 = var2 == 0 ? var15.size : 1;
                            if (var18 > var12.getMaxStackSize()) {
                                var18 = var12.getMaxStackSize();
                            }

                            var12.setItem(var15.split(var18));
                            if (var15.size == 0) {
                                var6.setCursorItem(null);
                            }
                        }
                    } else if (var15 == null) {
                        int var17 = var2 == 0 ? var13.size : (var13.size + 1) / 2;
                        ItemStack var11 = var12.removeItem(var17);
                        var6.setCursorItem(var11);
                        if (var13.size == 0) {
                            var12.setItem(null);
                        }

                        var12.onItemRemoved(var6.getCursorItem());
                    } else if (!var12.isItemAllowed(var15)) {
                        if (var13.id == var15.id
                            && var15.getMaxSize() > 1
                            && (!var13.hasCustomData() || var13.getMetadata() == var15.getMetadata())
                            && ItemStack.matchesNbt(var13, var15)) {
                            int var16 = var13.size;
                            if (var16 > 0 && var16 + var15.size <= var15.getMaxSize()) {
                                var15.size += var16;
                                var13 = var12.removeItem(var16);
                                if (var13.size == 0) {
                                    var12.setItem(null);
                                }

                                var12.onItemRemoved(var6.getCursorItem());
                            }
                        }
                    } else if (var13.id == var15.id
                        && (!var13.hasCustomData() || var13.getMetadata() == var15.getMetadata())
                        && ItemStack.matchesNbt(var13, var15)) {
                        int var10 = var2 == 0 ? var15.size : 1;
                        if (var10 > var12.getMaxStackSize() - var13.size) {
                            var10 = var12.getMaxStackSize() - var13.size;
                        }

                        if (var10 > var15.getMaxSize() - var13.size) {
                            var10 = var15.getMaxSize() - var13.size;
                        }

                        var15.split(var10);
                        if (var15.size == 0) {
                            var6.setCursorItem(null);
                        }

                        var13.size += var10;
                    } else if (var15.size <= var12.getMaxStackSize()) {
                        var12.setItem(var15);
                        var6.setCursorItem(var13);
                    }

                    var12.markDirty();
                }
            }
        }

        return var5;
    }

    protected void clickSlot(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.onClickSlot(var1, var2, var3, var4);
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

    public boolean isSynced(PlayerEntity var1) {
        return !this.restrictedPlayers.contains(var1);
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


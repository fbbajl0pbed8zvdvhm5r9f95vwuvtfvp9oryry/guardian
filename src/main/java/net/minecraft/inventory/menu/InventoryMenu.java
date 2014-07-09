package net.minecraft.inventory.menu;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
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
    public List items = Lists.newArrayList();
    public List slots = Lists.newArrayList();
    public int networkId;
    @Environment(EnvType.CLIENT)
    private short nextInteractionId;
    private int clickDragMode = -1;
    private int clickDragStage;
    private final Set clickDragSlots = Sets.newHashSet();
    protected List listeners = Lists.newArrayList();
    private Set restrictedPlayers = Sets.newHashSet();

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
        ArrayList var1 = Lists.newArrayList();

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
        if (var3 == 5) {
            int var7 = this.clickDragStage;
            this.clickDragStage = unpackClickDragStage(var2);
            if ((var7 != 1 || this.clickDragStage != 2) && var7 != this.clickDragStage) {
                this.dropClickDragging();
            } else if (var6.getCursorItem() == null) {
                this.dropClickDragging();
            } else if (this.clickDragStage == 0) {
                this.clickDragMode = unpackClickDragMode(var2);
                if (isValidClickDragMode(this.clickDragMode, var4)) {
                    this.clickDragStage = 1;
                    this.clickDragSlots.clear();
                } else {
                    this.dropClickDragging();
                }
            } else if (this.clickDragStage == 1) {
                InventorySlot var8 = (InventorySlot)this.slots.get(var1);
                if (var8 != null
                    && canClickDragInto(var8, var6.getCursorItem(), true)
                    && var8.isItemAllowed(var6.getCursorItem())
                    && var6.getCursorItem().size > this.clickDragSlots.size()
                    && this.canClickDragInto(var8)) {
                    this.clickDragSlots.add(var8);
                }
            } else if (this.clickDragStage == 2) {
                if (!this.clickDragSlots.isEmpty()) {
                    ItemStack var22 = var6.getCursorItem().copy();
                    int var9 = var6.getCursorItem().size;

                    for (InventorySlot var11 : this.clickDragSlots) {
                        if (var11 != null
                            && canClickDragInto(var11, var6.getCursorItem(), true)
                            && var11.isItemAllowed(var6.getCursorItem())
                            && var6.getCursorItem().size >= this.clickDragSlots.size()
                            && this.canClickDragInto(var11)) {
                            ItemStack var12 = var22.copy();
                            int var13 = var11.hasItem() ? var11.getItem().size : 0;
                            updateClickDragStackSize(this.clickDragSlots, this.clickDragMode, var12, var13);
                            if (var12.size > var12.getMaxSize()) {
                                var12.size = var12.getMaxSize();
                            }

                            if (var12.size > var11.getMaxStackSize(var12)) {
                                var12.size = var11.getMaxStackSize(var12);
                            }

                            var9 -= var12.size - var13;
                            var11.setItem(var12);
                        }
                    }

                    var22.size = var9;
                    if (var22.size <= 0) {
                        var22 = null;
                    }

                    var6.setCursorItem(var22);
                }

                this.dropClickDragging();
            } else {
                this.dropClickDragging();
            }
        } else if (this.clickDragStage != 0) {
            this.dropClickDragging();
        } else if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
            if (var1 == -999) {
                if (var6.getCursorItem() != null) {
                    if (var2 == 0) {
                        var4.dropItem(var6.getCursorItem(), true);
                        var6.setCursorItem(null);
                    }

                    if (var2 == 1) {
                        var4.dropItem(var6.getCursorItem().split(1), true);
                        if (var6.getCursorItem().size == 0) {
                            var6.setCursorItem(null);
                        }
                    }
                }
            } else if (var3 == 1) {
                if (var1 < 0) {
                    return null;
                }

                InventorySlot var20 = (InventorySlot)this.slots.get(var1);
                if (var20 != null && var20.canPickUp(var4)) {
                    ItemStack var27 = this.quickMoveItem(var4, var1);
                    if (var27 != null) {
                        Item var32 = var27.getItem();
                        var5 = var27.copy();
                        if (var20.getItem() != null && var20.getItem().getItem() == var32) {
                            this.clickSlot(var1, var2, true, var4);
                        }
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                InventorySlot var21 = (InventorySlot)this.slots.get(var1);
                if (var21 != null) {
                    ItemStack var28 = var21.getItem();
                    ItemStack var33 = var6.getCursorItem();
                    if (var28 != null) {
                        var5 = var28.copy();
                    }

                    if (var28 == null) {
                        if (var33 != null && var21.isItemAllowed(var33)) {
                            int var39 = var2 == 0 ? var33.size : 1;
                            if (var39 > var21.getMaxStackSize(var33)) {
                                var39 = var21.getMaxStackSize(var33);
                            }

                            if (var33.size >= var39) {
                                var21.setItem(var33.split(var39));
                            }

                            if (var33.size == 0) {
                                var6.setCursorItem(null);
                            }
                        }
                    } else if (var21.canPickUp(var4)) {
                        if (var33 == null) {
                            int var38 = var2 == 0 ? var28.size : (var28.size + 1) / 2;
                            ItemStack var42 = var21.removeItem(var38);
                            var6.setCursorItem(var42);
                            if (var28.size == 0) {
                                var21.setItem(null);
                            }

                            var21.onItemRemoved(var4, var6.getCursorItem());
                        } else if (var21.isItemAllowed(var33)) {
                            if (var28.getItem() == var33.getItem() && var28.getMetadata() == var33.getMetadata() && ItemStack.matchesNbt(var28, var33)) {
                                int var37 = var2 == 0 ? var33.size : 1;
                                if (var37 > var21.getMaxStackSize(var33) - var28.size) {
                                    var37 = var21.getMaxStackSize(var33) - var28.size;
                                }

                                if (var37 > var33.getMaxSize() - var28.size) {
                                    var37 = var33.getMaxSize() - var28.size;
                                }

                                var33.split(var37);
                                if (var33.size == 0) {
                                    var6.setCursorItem(null);
                                }

                                var28.size += var37;
                            } else if (var33.size <= var21.getMaxStackSize(var33)) {
                                var21.setItem(var33);
                                var6.setCursorItem(var28);
                            }
                        } else if (var28.getItem() == var33.getItem()
                            && var33.getMaxSize() > 1
                            && (!var28.hasCustomData() || var28.getMetadata() == var33.getMetadata())
                            && ItemStack.matchesNbt(var28, var33)) {
                            int var36 = var28.size;
                            if (var36 > 0 && var36 + var33.size <= var33.getMaxSize()) {
                                var33.size += var36;
                                var28 = var21.removeItem(var36);
                                if (var28.size == 0) {
                                    var21.setItem(null);
                                }

                                var21.onItemRemoved(var4, var6.getCursorItem());
                            }
                        }
                    }

                    var21.markDirty();
                }
            }
        } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
            InventorySlot var19 = (InventorySlot)this.slots.get(var1);
            if (var19.canPickUp(var4)) {
                ItemStack var26 = var6.getItem(var2);
                boolean var31 = var26 == null || var19.inventory == var6 && var19.isItemAllowed(var26);
                int var35 = -1;
                if (!var31) {
                    var35 = var6.getEmptySlot();
                    var31 |= var35 > -1;
                }

                if (var19.hasItem() && var31) {
                    ItemStack var41 = var19.getItem();
                    var6.setItem(var2, var41.copy());
                    if ((var19.inventory != var6 || !var19.isItemAllowed(var26)) && var26 != null) {
                        if (var35 > -1) {
                            var6.addItem(var26);
                            var19.removeItem(var41.size);
                            var19.setItem(null);
                            var19.onItemRemoved(var4, var41);
                        }
                    } else {
                        var19.removeItem(var41.size);
                        var19.setItem(var26);
                        var19.onItemRemoved(var4, var41);
                    }
                } else if (!var19.hasItem() && var26 != null && var19.isItemAllowed(var26)) {
                    var6.setItem(var2, null);
                    var19.setItem(var26);
                }
            }
        } else if (var3 == 3 && var4.abilities.creativeMode && var6.getCursorItem() == null && var1 >= 0) {
            InventorySlot var18 = (InventorySlot)this.slots.get(var1);
            if (var18 != null && var18.hasItem()) {
                ItemStack var25 = var18.getItem().copy();
                var25.size = var25.getMaxSize();
                var6.setCursorItem(var25);
            }
        } else if (var3 == 4 && var6.getCursorItem() == null && var1 >= 0) {
            InventorySlot var17 = (InventorySlot)this.slots.get(var1);
            if (var17 != null && var17.hasItem() && var17.canPickUp(var4)) {
                ItemStack var24 = var17.removeItem(var2 == 0 ? 1 : var17.getItem().size);
                var17.onItemRemoved(var4, var24);
                var4.dropItem(var24, true);
            }
        } else if (var3 == 6 && var1 >= 0) {
            InventorySlot var16 = (InventorySlot)this.slots.get(var1);
            ItemStack var23 = var6.getCursorItem();
            if (var23 != null && (var16 == null || !var16.hasItem() || !var16.canPickUp(var4))) {
                int var30 = var2 == 0 ? 0 : this.slots.size() - 1;
                int var34 = var2 == 0 ? 1 : -1;

                for (int var40 = 0; var40 < 2; var40++) {
                    for (int var43 = var30; var43 >= 0 && var43 < this.slots.size() && var23.size < var23.getMaxSize(); var43 += var34) {
                        InventorySlot var44 = (InventorySlot)this.slots.get(var43);
                        if (var44.hasItem()
                            && canClickDragInto(var44, var23, true)
                            && var44.canPickUp(var4)
                            && this.canRemoveForPickupAll(var23, var44)
                            && (var40 != 0 || var44.getItem().size != var44.getItem().getMaxSize())) {
                            int var14 = Math.min(var23.getMaxSize() - var23.size, var44.getItem().size);
                            ItemStack var15 = var44.removeItem(var14);
                            var23.size += var14;
                            if (var15.size <= 0) {
                                var44.setItem(null);
                            }

                            var44.onItemRemoved(var4, var15);
                        }
                    }
                }
            }

            this.updateListeners();
        }

        return var5;
    }

    public boolean canRemoveForPickupAll(ItemStack var1, InventorySlot var2) {
        return true;
    }

    protected void clickSlot(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.onClickSlot(var1, var2, 1, var4);
    }

    public void close(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;
        if (var2.getCursorItem() != null) {
            var1.dropItem(var2.getCursorItem(), false);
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
                    && var8.getItem() == var1.getItem()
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

    public static int unpackClickDragMode(int var0) {
        return var0 >> 2 & 3;
    }

    public static int unpackClickDragStage(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    public static int packClickData(int var0, int var1) {
        return var0 & 3 | (var1 & 3) << 2;
    }

    public static boolean isValidClickDragMode(int var0, PlayerEntity var1) {
        if (var0 == 0) {
            return true;
        } else {
            return var0 == 1 ? true : var0 == 2 && var1.abilities.creativeMode;
        }
    }

    protected void dropClickDragging() {
        this.clickDragStage = 0;
        this.clickDragSlots.clear();
    }

    public static boolean canClickDragInto(InventorySlot var0, ItemStack var1, boolean var2) {
        boolean var3 = var0 == null || !var0.hasItem();
        if (var0 != null && var0.hasItem() && var1 != null && var1.matchesItem(var0.getItem()) && ItemStack.matchesNbt(var0.getItem(), var1)) {
            int var10002 = var2 ? 0 : var1.size;
            var3 |= var0.getItem().size + var10002 <= var1.getMaxSize();
        }

        return var3;
    }

    public static void updateClickDragStackSize(Set var0, int var1, ItemStack var2, int var3) {
        switch (var1) {
            case 0:
                var2.size = MathHelper.floor((float)var2.size / var0.size());
                break;
            case 1:
                var2.size = 1;
                break;
            case 2:
                var2.size = var2.getItem().getMaxStackSize();
        }

        var2.size += var3;
    }

    public boolean canClickDragInto(InventorySlot var1) {
        return true;
    }

    public static int getAnalogSignal(BlockEntity var0) {
        return var0 instanceof Inventory ? getAnalogSignal((Inventory)var0) : 0;
    }

    public static int getAnalogSignal(Inventory var0) {
        if (var0 == null) {
            return 0;
        }

        int var1 = 0;
        float var2 = 0.0F;

        for (int var3 = 0; var3 < var0.getSize(); var3++) {
            ItemStack var4 = var0.getItem(var3);
            if (var4 != null) {
                var2 += (float)var4.size / Math.min(var0.getMaxStackSize(), var4.getMaxSize());
                var1++;
            }
        }

        var2 /= var0.getSize();
        return MathHelper.floor(var2 * 14.0F) + (var1 > 0 ? 1 : 0);
    }
}


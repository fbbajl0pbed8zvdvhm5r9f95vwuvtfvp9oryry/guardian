package net.minecraft.screen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public abstract class ScreenHandler {
    public List trackedStacks = new ArrayList();
    public List slots = new ArrayList();
    public int syncId = 0;
    private short actionId = 0;
    protected List listeners = new ArrayList();
    private Set restrictedPlayers = new HashSet();

    protected Slot addSlot(Slot var1) {
        var1.id = this.slots.size();
        this.slots.add(var1);
        this.trackedStacks.add(null);
        return var1;
    }

    public void addListener(ScreenHandlerListener var1) {
        if (this.listeners.contains(var1)) {
            throw new IllegalArgumentException("Listener already listening");
        }

        this.listeners.add(var1);
        var1.updateScreenHandler(this, this.getStacks());
        this.sendContentUpdates();
    }

    public List getStacks() {
        ArrayList var1 = new ArrayList();

        for (Slot var3 : this.slots) {
            var1.add(var3.getStack());
        }

        return var1;
    }

    /**
     * Sends updates to listeners if any properties or slot stacks have changed.
     */
    public void sendContentUpdates() {
        for (int var1 = 0; var1 < this.slots.size(); var1++) {
            ItemStack var2 = ((Slot)this.slots.get(var1)).getStack();
            ItemStack var3 = (ItemStack)this.trackedStacks.get(var1);
            if (!ItemStack.equalsAll(var3, var2)) {
                var3 = var2 == null ? null : var2.copy();
                this.trackedStacks.set(var1, var3);

                for (ScreenHandlerListener var5 : this.listeners) {
                    var5.onScreenHandlerSlotUpdate(this, var1, var3);
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity var1, int var2) {
        return false;
    }

    public Slot getSlot(Inventory var1, int var2) {
        for (Slot var4 : this.slots) {
            if (var4.equals(var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    public Slot getSlot(int var1) {
        return (Slot)this.slots.get(var1);
    }

    public ItemStack method_3265(int var1) {
        Slot var2 = (Slot)this.slots.get(var1);
        return var2 != null ? var2.getStack() : null;
    }

    public ItemStack method_3252(int var1, int var2, boolean var3, PlayerEntity var4) {
        ItemStack var5 = null;
        if (var2 > 1) {
            return null;
        }

        if (var2 == 0 || var2 == 1) {
            PlayerInventory var6 = var4.inventory;
            if (var1 == -999) {
                if (var6.getCursorStack() != null && var1 == -999) {
                    if (var2 == 0) {
                        var4.dropStack(var6.getCursorStack());
                        var6.setCursorStack(null);
                    }

                    if (var2 == 1) {
                        var4.dropStack(var6.getCursorStack().split(1));
                        if (var6.getCursorStack().count == 0) {
                            var6.setCursorStack(null);
                        }
                    }
                }
            } else if (var3) {
                ItemStack var7 = this.method_3265(var1);
                if (var7 != null) {
                    int var8 = var7.id;
                    var5 = var7.copy();
                    Slot var9 = (Slot)this.slots.get(var1);
                    if (var9 != null && var9.getStack() != null && var9.getStack().id == var8) {
                        this.onSlotClick(var1, var2, var3, var4);
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                Slot var12 = (Slot)this.slots.get(var1);
                if (var12 != null) {
                    ItemStack var13 = var12.getStack();
                    ItemStack var15 = var6.getCursorStack();
                    if (var13 != null) {
                        var5 = var13.copy();
                    }

                    if (var13 == null) {
                        if (var15 != null && var12.canInsert(var15)) {
                            int var18 = var2 == 0 ? var15.count : 1;
                            if (var18 > var12.getMaxStackAmount()) {
                                var18 = var12.getMaxStackAmount();
                            }

                            var12.setStack(var15.split(var18));
                            if (var15.count == 0) {
                                var6.setCursorStack(null);
                            }
                        }
                    } else if (var15 == null) {
                        int var17 = var2 == 0 ? var13.count : (var13.count + 1) / 2;
                        ItemStack var11 = var12.takeStack(var17);
                        var6.setCursorStack(var11);
                        if (var13.count == 0) {
                            var12.setStack(null);
                        }

                        var12.method_3298(var6.getCursorStack());
                    } else if (!var12.canInsert(var15)) {
                        if (var13.id == var15.id
                            && var15.getMaxCount() > 1
                            && (!var13.isUnbreakable() || var13.getData() == var15.getData())
                            && ItemStack.equalsIgnoreDamage(var13, var15)) {
                            int var16 = var13.count;
                            if (var16 > 0 && var16 + var15.count <= var15.getMaxCount()) {
                                var15.count += var16;
                                var13 = var12.takeStack(var16);
                                if (var13.count == 0) {
                                    var12.setStack(null);
                                }

                                var12.method_3298(var6.getCursorStack());
                            }
                        }
                    } else if (var13.id == var15.id
                        && (!var13.isUnbreakable() || var13.getData() == var15.getData())
                        && ItemStack.equalsIgnoreDamage(var13, var15)) {
                        int var10 = var2 == 0 ? var15.count : 1;
                        if (var10 > var12.getMaxStackAmount() - var13.count) {
                            var10 = var12.getMaxStackAmount() - var13.count;
                        }

                        if (var10 > var15.getMaxCount() - var13.count) {
                            var10 = var15.getMaxCount() - var13.count;
                        }

                        var15.split(var10);
                        if (var15.count == 0) {
                            var6.setCursorStack(null);
                        }

                        var13.count += var10;
                    } else if (var15.count <= var12.getMaxStackAmount()) {
                        var12.setStack(var15);
                        var6.setCursorStack(var13);
                    }

                    var12.markDirty();
                }
            }
        }

        return var5;
    }

    protected void onSlotClick(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.method_3252(var1, var2, var3, var4);
    }

    public void close(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;
        if (var2.getCursorStack() != null) {
            var1.dropStack(var2.getCursorStack());
            var2.setCursorStack(null);
        }
    }

    public void onContentChanged(Inventory var1) {
        this.sendContentUpdates();
    }

    public void setStackInSlot(int var1, ItemStack var2) {
        this.getSlot(var1).setStack(var2);
    }

    @Environment(EnvType.CLIENT)
    public void updateSlotStacks(ItemStack[] var1) {
        for (int var2 = 0; var2 < var1.length; var2++) {
            this.getSlot(var2).setStack(var1[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public void setProperty(int var1, int var2) {
    }

    @Environment(EnvType.CLIENT)
    public short getNextActionId(PlayerInventory var1) {
        this.actionId++;
        return this.actionId;
    }

    public boolean isNotRestricted(PlayerEntity var1) {
        return !this.restrictedPlayers.contains(var1);
    }

    public void setPlayerRestriction(PlayerEntity var1, boolean var2) {
        if (var2) {
            this.restrictedPlayers.remove(var1);
        } else {
            this.restrictedPlayers.add(var1);
        }
    }

    public abstract boolean canUse(PlayerEntity player);

    protected boolean insertItem(ItemStack var1, int var2, int var3, boolean var4) {
        boolean var5 = false;
        int var6 = var2;
        if (var4) {
            var6 = var3 - 1;
        }

        if (var1.isStackable()) {
            while (var1.count > 0 && (!var4 && var6 < var3 || var4 && var6 >= var2)) {
                Slot var7 = (Slot)this.slots.get(var6);
                ItemStack var8 = var7.getStack();
                if (var8 != null
                    && var8.id == var1.id
                    && (!var1.isUnbreakable() || var1.getData() == var8.getData())
                    && ItemStack.equalsIgnoreDamage(var1, var8)) {
                    int var9 = var8.count + var1.count;
                    if (var9 <= var1.getMaxCount()) {
                        var1.count = 0;
                        var8.count = var9;
                        var7.markDirty();
                        var5 = true;
                    } else if (var8.count < var1.getMaxCount()) {
                        var1.count = var1.count - (var1.getMaxCount() - var8.count);
                        var8.count = var1.getMaxCount();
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

        if (var1.count > 0) {
            if (var4) {
                var6 = var3 - 1;
            } else {
                var6 = var2;
            }

            while (!var4 && var6 < var3 || var4 && var6 >= var2) {
                Slot var11 = (Slot)this.slots.get(var6);
                ItemStack var12 = var11.getStack();
                if (var12 == null) {
                    var11.setStack(var1.copy());
                    var11.markDirty();
                    var1.count = 0;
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


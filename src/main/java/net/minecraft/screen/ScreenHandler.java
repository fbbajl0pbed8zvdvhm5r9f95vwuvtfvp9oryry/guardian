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

    @Environment(EnvType.CLIENT)
    public void removeListener(ScreenHandlerListener var1) {
        this.listeners.remove(var1);
    }

    public List getStacks() {
        ArrayList var1 = new ArrayList();

        for (int var2 = 0; var2 < this.slots.size(); var2++) {
            var1.add(((Slot)this.slots.get(var2)).getStack());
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

                for (int var4 = 0; var4 < this.listeners.size(); var4++) {
                    ((ScreenHandlerListener)this.listeners.get(var4)).onScreenHandlerSlotUpdate(this, var1, var3);
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity var1, int var2) {
        return false;
    }

    public Slot getSlot(Inventory var1, int var2) {
        for (int var3 = 0; var3 < this.slots.size(); var3++) {
            Slot var4 = (Slot)this.slots.get(var3);
            if (var4.equals(var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    public Slot getSlot(int var1) {
        return (Slot)this.slots.get(var1);
    }

    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        Slot var3 = (Slot)this.slots.get(var2);
        return var3 != null ? var3.getStack() : null;
    }

    public ItemStack onSlotClick(int var1, int var2, int var3, PlayerEntity var4) {
        ItemStack var5 = null;
        PlayerInventory var6 = var4.inventory;
        if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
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
            } else if (var3 == 1) {
                Slot var13 = (Slot)this.slots.get(var1);
                if (var13 != null && var13.canTakeItems(var4)) {
                    ItemStack var16 = this.transferSlot(var4, var1);
                    if (var16 != null) {
                        int var19 = var16.id;
                        var5 = var16.copy();
                        if (var13 != null && var13.getStack() != null && var13.getStack().id == var19) {
                            this.onSlotClick(var1, var2, true, var4);
                        }
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                Slot var14 = (Slot)this.slots.get(var1);
                if (var14 != null) {
                    ItemStack var17 = var14.getStack();
                    ItemStack var20 = var6.getCursorStack();
                    if (var17 != null) {
                        var5 = var17.copy();
                    }

                    if (var17 == null) {
                        if (var20 != null && var14.canInsert(var20)) {
                            int var24 = var2 == 0 ? var20.count : 1;
                            if (var24 > var14.getMaxStackAmount()) {
                                var24 = var14.getMaxStackAmount();
                            }

                            var14.setStack(var20.split(var24));
                            if (var20.count == 0) {
                                var6.setCursorStack(null);
                            }
                        }
                    } else if (var14.canTakeItems(var4)) {
                        if (var20 == null) {
                            int var23 = var2 == 0 ? var17.count : (var17.count + 1) / 2;
                            ItemStack var25 = var14.takeStack(var23);
                            var6.setCursorStack(var25);
                            if (var17.count == 0) {
                                var14.setStack(null);
                            }

                            var14.onTakeItem(var4, var6.getCursorStack());
                        } else if (var14.canInsert(var20)) {
                            if (var17.id == var20.id && var17.getData() == var20.getData() && ItemStack.equalsIgnoreDamage(var17, var20)) {
                                int var22 = var2 == 0 ? var20.count : 1;
                                if (var22 > var14.getMaxStackAmount() - var17.count) {
                                    var22 = var14.getMaxStackAmount() - var17.count;
                                }

                                if (var22 > var20.getMaxCount() - var17.count) {
                                    var22 = var20.getMaxCount() - var17.count;
                                }

                                var20.split(var22);
                                if (var20.count == 0) {
                                    var6.setCursorStack(null);
                                }

                                var17.count += var22;
                            } else if (var20.count <= var14.getMaxStackAmount()) {
                                var14.setStack(var20);
                                var6.setCursorStack(var17);
                            }
                        } else if (var17.id == var20.id
                            && var20.getMaxCount() > 1
                            && (!var17.isUnbreakable() || var17.getData() == var20.getData())
                            && ItemStack.equalsIgnoreDamage(var17, var20)) {
                            int var21 = var17.count;
                            if (var21 > 0 && var21 + var20.count <= var20.getMaxCount()) {
                                var20.count += var21;
                                var17 = var14.takeStack(var21);
                                if (var17.count == 0) {
                                    var14.setStack(null);
                                }

                                var14.onTakeItem(var4, var6.getCursorStack());
                            }
                        }
                    }

                    var14.markDirty();
                }
            }
        } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
            Slot var12 = (Slot)this.slots.get(var1);
            if (var12.canTakeItems(var4)) {
                ItemStack var15 = var6.getInvStack(var2);
                boolean var9 = var15 == null || var12.inventory == var6 && var12.canInsert(var15);
                int var10 = -1;
                if (!var9) {
                    var10 = var6.getEmptySlot();
                    var9 |= var10 > -1;
                }

                if (var12.hasStack() && var9) {
                    ItemStack var11 = var12.getStack();
                    var6.setInvStack(var2, var11);
                    if ((var12.inventory != var6 || !var12.canInsert(var15)) && var15 != null) {
                        if (var10 > -1) {
                            var6.insertStack(var15);
                            var12.takeStack(var11.count);
                            var12.setStack(null);
                            var12.onTakeItem(var4, var11);
                        }
                    } else {
                        var12.takeStack(var11.count);
                        var12.setStack(var15);
                        var12.onTakeItem(var4, var11);
                    }
                } else if (!var12.hasStack() && var15 != null && var12.canInsert(var15)) {
                    var6.setInvStack(var2, null);
                    var12.setStack(var15);
                }
            }
        } else if (var3 == 3 && var4.abilities.creativeMode && var6.getCursorStack() == null && var1 >= 0) {
            Slot var7 = (Slot)this.slots.get(var1);
            if (var7 != null && var7.hasStack()) {
                ItemStack var8 = var7.getStack().copy();
                var8.count = var8.getMaxCount();
                var6.setCursorStack(var8);
            }
        }

        return var5;
    }

    protected void onSlotClick(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.onSlotClick(var1, var2, 1, var4);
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

    public boolean isNotRestricted(PlayerEntity var1) {
        return !this.restrictedPlayers.contains(var1);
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


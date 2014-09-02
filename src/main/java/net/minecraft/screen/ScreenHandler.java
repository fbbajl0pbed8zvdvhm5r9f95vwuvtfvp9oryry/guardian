package net.minecraft.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public abstract class ScreenHandler {
    public List trackedStacks = Lists.newArrayList();
    public List slots = Lists.newArrayList();
    public int syncId;
    @Environment(EnvType.CLIENT)
    private short actionId;
    private int quickCraftStage = -1;
    private int quickCraftButton;
    private final Set quickCraftSlots = Sets.newHashSet();
    protected List listeners = Lists.newArrayList();
    private Set restrictedPlayers = Sets.newHashSet();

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
        ArrayList var1 = Lists.newArrayList();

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
        if (var3 == 5) {
            int var7 = this.quickCraftButton;
            this.quickCraftButton = unpackButtonId(var2);
            if ((var7 != 1 || this.quickCraftButton != 2) && var7 != this.quickCraftButton) {
                this.endQuickCraft();
            } else if (var6.getCursorStack() == null) {
                this.endQuickCraft();
            } else if (this.quickCraftButton == 0) {
                this.quickCraftStage = unpackQuickCraftStage(var2);
                if (shouldQuickCraftContinue(this.quickCraftStage, var4)) {
                    this.quickCraftButton = 1;
                    this.quickCraftSlots.clear();
                } else {
                    this.endQuickCraft();
                }
            } else if (this.quickCraftButton == 1) {
                Slot var8 = (Slot)this.slots.get(var1);
                if (var8 != null
                    && canInsertItemIntoSlot(var8, var6.getCursorStack(), true)
                    && var8.canInsert(var6.getCursorStack())
                    && var6.getCursorStack().count > this.quickCraftSlots.size()
                    && this.canInsertIntoSlot(var8)) {
                    this.quickCraftSlots.add(var8);
                }
            } else if (this.quickCraftButton == 2) {
                if (!this.quickCraftSlots.isEmpty()) {
                    ItemStack var22 = var6.getCursorStack().copy();
                    int var9 = var6.getCursorStack().count;

                    for (Slot var11 : this.quickCraftSlots) {
                        if (var11 != null
                            && canInsertItemIntoSlot(var11, var6.getCursorStack(), true)
                            && var11.canInsert(var6.getCursorStack())
                            && var6.getCursorStack().count >= this.quickCraftSlots.size()
                            && this.canInsertIntoSlot(var11)) {
                            ItemStack var12 = var22.copy();
                            int var13 = var11.hasStack() ? var11.getStack().count : 0;
                            calculateStackSize(this.quickCraftSlots, this.quickCraftStage, var12, var13);
                            if (var12.count > var12.getMaxCount()) {
                                var12.count = var12.getMaxCount();
                            }

                            if (var12.count > var11.getMaxStackAmount(var12)) {
                                var12.count = var11.getMaxStackAmount(var12);
                            }

                            var9 -= var12.count - var13;
                            var11.setStack(var12);
                        }
                    }

                    var22.count = var9;
                    if (var22.count <= 0) {
                        var22 = null;
                    }

                    var6.setCursorStack(var22);
                }

                this.endQuickCraft();
            } else {
                this.endQuickCraft();
            }
        } else if (this.quickCraftButton != 0) {
            this.endQuickCraft();
        } else if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
            if (var1 == -999) {
                if (var6.getCursorStack() != null) {
                    if (var2 == 0) {
                        var4.dropItem(var6.getCursorStack(), true);
                        var6.setCursorStack(null);
                    }

                    if (var2 == 1) {
                        var4.dropItem(var6.getCursorStack().split(1), true);
                        if (var6.getCursorStack().count == 0) {
                            var6.setCursorStack(null);
                        }
                    }
                }
            } else if (var3 == 1) {
                if (var1 < 0) {
                    return null;
                }

                Slot var20 = (Slot)this.slots.get(var1);
                if (var20 != null && var20.canTakeItems(var4)) {
                    ItemStack var27 = this.transferSlot(var4, var1);
                    if (var27 != null) {
                        Item var32 = var27.getItem();
                        var5 = var27.copy();
                        if (var20.getStack() != null && var20.getStack().getItem() == var32) {
                            this.onSlotClick(var1, var2, true, var4);
                        }
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                Slot var21 = (Slot)this.slots.get(var1);
                if (var21 != null) {
                    ItemStack var28 = var21.getStack();
                    ItemStack var33 = var6.getCursorStack();
                    if (var28 != null) {
                        var5 = var28.copy();
                    }

                    if (var28 == null) {
                        if (var33 != null && var21.canInsert(var33)) {
                            int var39 = var2 == 0 ? var33.count : 1;
                            if (var39 > var21.getMaxStackAmount(var33)) {
                                var39 = var21.getMaxStackAmount(var33);
                            }

                            if (var33.count >= var39) {
                                var21.setStack(var33.split(var39));
                            }

                            if (var33.count == 0) {
                                var6.setCursorStack(null);
                            }
                        }
                    } else if (var21.canTakeItems(var4)) {
                        if (var33 == null) {
                            int var38 = var2 == 0 ? var28.count : (var28.count + 1) / 2;
                            ItemStack var42 = var21.takeStack(var38);
                            var6.setCursorStack(var42);
                            if (var28.count == 0) {
                                var21.setStack(null);
                            }

                            var21.onTakeItem(var4, var6.getCursorStack());
                        } else if (var21.canInsert(var33)) {
                            if (var28.getItem() == var33.getItem() && var28.getData() == var33.getData() && ItemStack.equalsIgnoreDamage(var28, var33)) {
                                int var37 = var2 == 0 ? var33.count : 1;
                                if (var37 > var21.getMaxStackAmount(var33) - var28.count) {
                                    var37 = var21.getMaxStackAmount(var33) - var28.count;
                                }

                                if (var37 > var33.getMaxCount() - var28.count) {
                                    var37 = var33.getMaxCount() - var28.count;
                                }

                                var33.split(var37);
                                if (var33.count == 0) {
                                    var6.setCursorStack(null);
                                }

                                var28.count += var37;
                            } else if (var33.count <= var21.getMaxStackAmount(var33)) {
                                var21.setStack(var33);
                                var6.setCursorStack(var28);
                            }
                        } else if (var28.getItem() == var33.getItem()
                            && var33.getMaxCount() > 1
                            && (!var28.isUnbreakable() || var28.getData() == var33.getData())
                            && ItemStack.equalsIgnoreDamage(var28, var33)) {
                            int var36 = var28.count;
                            if (var36 > 0 && var36 + var33.count <= var33.getMaxCount()) {
                                var33.count += var36;
                                var28 = var21.takeStack(var36);
                                if (var28.count == 0) {
                                    var21.setStack(null);
                                }

                                var21.onTakeItem(var4, var6.getCursorStack());
                            }
                        }
                    }

                    var21.markDirty();
                }
            }
        } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
            Slot var19 = (Slot)this.slots.get(var1);
            if (var19.canTakeItems(var4)) {
                ItemStack var26 = var6.getInvStack(var2);
                boolean var31 = var26 == null || var19.inventory == var6 && var19.canInsert(var26);
                int var35 = -1;
                if (!var31) {
                    var35 = var6.getEmptySlot();
                    var31 |= var35 > -1;
                }

                if (var19.hasStack() && var31) {
                    ItemStack var41 = var19.getStack();
                    var6.setInvStack(var2, var41.copy());
                    if ((var19.inventory != var6 || !var19.canInsert(var26)) && var26 != null) {
                        if (var35 > -1) {
                            var6.insertStack(var26);
                            var19.takeStack(var41.count);
                            var19.setStack(null);
                            var19.onTakeItem(var4, var41);
                        }
                    } else {
                        var19.takeStack(var41.count);
                        var19.setStack(var26);
                        var19.onTakeItem(var4, var41);
                    }
                } else if (!var19.hasStack() && var26 != null && var19.canInsert(var26)) {
                    var6.setInvStack(var2, null);
                    var19.setStack(var26);
                }
            }
        } else if (var3 == 3 && var4.abilities.creativeMode && var6.getCursorStack() == null && var1 >= 0) {
            Slot var18 = (Slot)this.slots.get(var1);
            if (var18 != null && var18.hasStack()) {
                ItemStack var25 = var18.getStack().copy();
                var25.count = var25.getMaxCount();
                var6.setCursorStack(var25);
            }
        } else if (var3 == 4 && var6.getCursorStack() == null && var1 >= 0) {
            Slot var17 = (Slot)this.slots.get(var1);
            if (var17 != null && var17.hasStack() && var17.canTakeItems(var4)) {
                ItemStack var24 = var17.takeStack(var2 == 0 ? 1 : var17.getStack().count);
                var17.onTakeItem(var4, var24);
                var4.dropItem(var24, true);
            }
        } else if (var3 == 6 && var1 >= 0) {
            Slot var16 = (Slot)this.slots.get(var1);
            ItemStack var23 = var6.getCursorStack();
            if (var23 != null && (var16 == null || !var16.hasStack() || !var16.canTakeItems(var4))) {
                int var30 = var2 == 0 ? 0 : this.slots.size() - 1;
                int var34 = var2 == 0 ? 1 : -1;

                for (int var40 = 0; var40 < 2; var40++) {
                    for (int var43 = var30; var43 >= 0 && var43 < this.slots.size() && var23.count < var23.getMaxCount(); var43 += var34) {
                        Slot var44 = (Slot)this.slots.get(var43);
                        if (var44.hasStack()
                            && canInsertItemIntoSlot(var44, var23, true)
                            && var44.canTakeItems(var4)
                            && this.canInsertIntoSlot(var23, var44)
                            && (var40 != 0 || var44.getStack().count != var44.getStack().getMaxCount())) {
                            int var14 = Math.min(var23.getMaxCount() - var23.count, var44.getStack().count);
                            ItemStack var15 = var44.takeStack(var14);
                            var23.count += var14;
                            if (var15.count <= 0) {
                                var44.setStack(null);
                            }

                            var44.onTakeItem(var4, var15);
                        }
                    }
                }
            }

            this.sendContentUpdates();
        }

        return var5;
    }

    public boolean canInsertIntoSlot(ItemStack var1, Slot var2) {
        return true;
    }

    protected void onSlotClick(int var1, int var2, boolean var3, PlayerEntity var4) {
        this.onSlotClick(var1, var2, 1, var4);
    }

    public void close(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;
        if (var2.getCursorStack() != null) {
            var1.dropItem(var2.getCursorStack(), false);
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
                    && var8.getItem() == var1.getItem()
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

    public static int unpackQuickCraftStage(int var0) {
        return var0 >> 2 & 3;
    }

    public static int unpackButtonId(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    public static int packClickData(int var0, int var1) {
        return var0 & 3 | (var1 & 3) << 2;
    }

    public static boolean shouldQuickCraftContinue(int var0, PlayerEntity var1) {
        if (var0 == 0) {
            return true;
        } else {
            return var0 == 1 ? true : var0 == 2 && var1.abilities.creativeMode;
        }
    }

    protected void endQuickCraft() {
        this.quickCraftButton = 0;
        this.quickCraftSlots.clear();
    }

    public static boolean canInsertItemIntoSlot(Slot var0, ItemStack var1, boolean var2) {
        boolean var3 = var0 == null || !var0.hasStack();
        if (var0 != null && var0.hasStack() && var1 != null && var1.equalsIgnoreNbt(var0.getStack()) && ItemStack.equalsIgnoreDamage(var0.getStack(), var1)) {
            int var10002 = var2 ? 0 : var1.count;
            var3 |= var0.getStack().count + var10002 <= var1.getMaxCount();
        }

        return var3;
    }

    public static void calculateStackSize(Set var0, int var1, ItemStack var2, int var3) {
        switch (var1) {
            case 0:
                var2.count = MathHelper.floor((float)var2.count / var0.size());
                break;
            case 1:
                var2.count = 1;
                break;
            case 2:
                var2.count = var2.getItem().getMaxCount();
        }

        var2.count += var3;
    }

    public boolean canInsertIntoSlot(Slot var1) {
        return true;
    }

    public static int calculateComparatorOutput(BlockEntity var0) {
        return var0 instanceof Inventory ? calculateComparatorOutput((Inventory)var0) : 0;
    }

    public static int calculateComparatorOutput(Inventory var0) {
        if (var0 == null) {
            return 0;
        }

        int var1 = 0;
        float var2 = 0.0F;

        for (int var3 = 0; var3 < var0.getInvSize(); var3++) {
            ItemStack var4 = var0.getInvStack(var3);
            if (var4 != null) {
                var2 += (float)var4.count / Math.min(var0.getInvMaxStackAmount(), var4.getMaxCount());
                var1++;
            }
        }

        var2 /= var0.getInvSize();
        return MathHelper.floor(var2 * 14.0F) + (var1 > 0 ? 1 : 0);
    }
}


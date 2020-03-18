package net.minecraft.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class ScreenHandler {
    /**
     * A list of item stacks that is used for tracking changes in {@link #sendContentUpdates()}.
     */
    private final DefaultedList<ItemStack> trackedStacks = DefaultedList.of();
    public final List<Slot> slots = Lists.newArrayList();
    private final List<Property> properties = Lists.newArrayList();
    @Nullable
    private final ScreenHandlerType<?> type;
    public final int syncId;
    @Environment(EnvType.CLIENT)
    private short actionId;
    private int quickCraftStage = -1;
    private int quickCraftButton;
    private final Set<Slot> quickCraftSlots = Sets.newHashSet();
    private final List<ScreenHandlerListener> listeners = Lists.newArrayList();
    private final Set<PlayerEntity> restrictedPlayers = Sets.newHashSet();

    protected ScreenHandler(@Nullable ScreenHandlerType<?> type, int syncId) {
        this.type = type;
        this.syncId = syncId;
    }

    protected static boolean canUse(ScreenHandlerContext context, PlayerEntity player, Block block) {
        return context.run(
            (world, blockPos) -> world.getBlockState(blockPos).getBlock() != block
                ? false
                : player.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
            true
        );
    }

    public ScreenHandlerType<?> getType() {
        if (this.type == null) {
            throw new UnsupportedOperationException("Unable to construct this menu by type");
        } else {
            return this.type;
        }
    }

    /**
     * Checks that the size of the provided inventory is at least as large as the {@code expectedSize}.
     * 
     * @throws IllegalArgumentException if the inventory size is smaller than {@code exceptedSize}
     */
    protected static void checkSize(Inventory inventory, int expectedSize) {
        int i = inventory.getInvSize();
        if (i < expectedSize) {
            throw new IllegalArgumentException("Container size " + i + " is smaller than expected " + expectedSize);
        }
    }

    /**
     * Checks that the size of the {@code data} is at least as large as the {@code exceptedCount}.
     * 
     * @throws IllegalArgumentException if the {@code data} has a smaller size than {@code exceptedCount}
     */
    protected static void checkDataCount(PropertyDelegate data, int expectedCount) {
        int i = data.size();
        if (i < expectedCount) {
            throw new IllegalArgumentException("Container data count " + i + " is smaller than expected " + expectedCount);
        }
    }

    protected Slot addSlot(Slot slot) {
        slot.id = this.slots.size();
        this.slots.add(slot);
        this.trackedStacks.add(ItemStack.EMPTY);
        return slot;
    }

    protected Property addProperty(Property property) {
        this.properties.add(property);
        return property;
    }

    protected void addProperties(PropertyDelegate propertyDelegate) {
        for (int i = 0; i < propertyDelegate.size(); i++) {
            this.addProperty(Property.create(propertyDelegate, i));
        }
    }

    public void addListener(ScreenHandlerListener listener) {
        if (!this.listeners.contains(listener)) {
            this.listeners.add(listener);
            listener.onHandlerRegistered(this, this.getStacks());
            this.sendContentUpdates();
        }
    }

    @Environment(EnvType.CLIENT)
    public void removeListener(ScreenHandlerListener listener) {
        this.listeners.remove(listener);
    }

    public DefaultedList<ItemStack> getStacks() {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of();

        for (int i = 0; i < this.slots.size(); i++) {
            defaultedList.add(this.slots.get(i).getStack());
        }

        return defaultedList;
    }

    /**
     * Sends updates to listeners if any properties or slot stacks have changed.
     */
    public void sendContentUpdates() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack itemStack = this.slots.get(i).getStack();
            ItemStack itemStack2 = this.trackedStacks.get(i);
            if (!ItemStack.areEqual(itemStack2, itemStack)) {
                ItemStack itemStack3 = itemStack.copy();
                this.trackedStacks.set(i, itemStack3);

                for (ScreenHandlerListener screenHandlerListener : this.listeners) {
                    screenHandlerListener.onSlotUpdate(this, i, itemStack3);
                }
            }
        }

        for (int j = 0; j < this.properties.size(); j++) {
            Property property = this.properties.get(j);
            if (property.hasChanged()) {
                for (ScreenHandlerListener screenHandlerListener2 : this.listeners) {
                    screenHandlerListener2.onPropertyUpdate(this, j, property.get());
                }
            }
        }
    }

    public boolean onButtonClick(PlayerEntity player, int id) {
        return false;
    }

    public Slot getSlot(int index) {
        return this.slots.get(index);
    }

    public ItemStack transferSlot(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        return slot != null ? slot.getStack() : ItemStack.EMPTY;
    }

    /**
     * Performs a slot click. This can behave in many different ways depending mainly on the action type.
     * @return The stack that was clicked on before anything changed, used mostly for verifying that the client and server are in sync
     * 
     * @param slotId The ID of the slot clicked on. -999 is a special value used for the cursor stack
     * @param clickData Metadata for the click. Usually equal to the button ID, but can have different meanings depending on the action type. Check the docs for each SlotActionType value
     * @param actionType The type of slot click. Check the docs for each SlotActionType value for details
     * @param player The player
     */
    public ItemStack onSlotClick(int slotId, int clickData, SlotActionType actionType, PlayerEntity player) {
        ItemStack itemStack = ItemStack.EMPTY;
        PlayerInventory playerInventory = player.inventory;
        if (actionType == SlotActionType.QUICK_CRAFT) {
            int i = this.quickCraftButton;
            this.quickCraftButton = unpackQuickCraftStage(clickData);
            if ((i != 1 || this.quickCraftButton != 2) && i != this.quickCraftButton) {
                this.endQuickCraft();
            } else if (playerInventory.getCursorStack().isEmpty()) {
                this.endQuickCraft();
            } else if (this.quickCraftButton == 0) {
                this.quickCraftStage = unpackQuickCraftButton(clickData);
                if (shouldQuickCraftContinue(this.quickCraftStage, player)) {
                    this.quickCraftButton = 1;
                    this.quickCraftSlots.clear();
                } else {
                    this.endQuickCraft();
                }
            } else if (this.quickCraftButton == 1) {
                Slot slot = this.slots.get(slotId);
                ItemStack itemStack2 = playerInventory.getCursorStack();
                if (slot != null
                    && canInsertItemIntoSlot(slot, itemStack2, true)
                    && slot.canInsert(itemStack2)
                    && (this.quickCraftStage == 2 || itemStack2.getCount() > this.quickCraftSlots.size())
                    && this.canInsertIntoSlot(slot)) {
                    this.quickCraftSlots.add(slot);
                }
            } else if (this.quickCraftButton == 2) {
                if (!this.quickCraftSlots.isEmpty()) {
                    ItemStack itemStack3 = playerInventory.getCursorStack().copy();
                    int j = playerInventory.getCursorStack().getCount();

                    for (Slot slot2 : this.quickCraftSlots) {
                        ItemStack itemStack4 = playerInventory.getCursorStack();
                        if (slot2 != null
                            && canInsertItemIntoSlot(slot2, itemStack4, true)
                            && slot2.canInsert(itemStack4)
                            && (this.quickCraftStage == 2 || itemStack4.getCount() >= this.quickCraftSlots.size())
                            && this.canInsertIntoSlot(slot2)) {
                            ItemStack itemStack5 = itemStack3.copy();
                            int k = slot2.hasStack() ? slot2.getStack().getCount() : 0;
                            calculateStackSize(this.quickCraftSlots, this.quickCraftStage, itemStack5, k);
                            int l = Math.min(itemStack5.getMaxCount(), slot2.getMaxStackAmount(itemStack5));
                            if (itemStack5.getCount() > l) {
                                itemStack5.setCount(l);
                            }

                            j -= itemStack5.getCount() - k;
                            slot2.setStack(itemStack5);
                        }
                    }

                    itemStack3.setCount(j);
                    playerInventory.setCursorStack(itemStack3);
                }

                this.endQuickCraft();
            } else {
                this.endQuickCraft();
            }
        } else if (this.quickCraftButton != 0) {
            this.endQuickCraft();
        } else if ((actionType == SlotActionType.PICKUP || actionType == SlotActionType.QUICK_MOVE) && (clickData == 0 || clickData == 1)) {
            if (slotId == -999) {
                if (!playerInventory.getCursorStack().isEmpty()) {
                    if (clickData == 0) {
                        player.dropItem(playerInventory.getCursorStack(), true);
                        playerInventory.setCursorStack(ItemStack.EMPTY);
                    }

                    if (clickData == 1) {
                        player.dropItem(playerInventory.getCursorStack().split(1), true);
                    }
                }
            } else if (actionType == SlotActionType.QUICK_MOVE) {
                if (slotId < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot3 = this.slots.get(slotId);
                if (slot3 == null || !slot3.canTakeItems(player)) {
                    return ItemStack.EMPTY;
                }

                for (ItemStack itemStack6 = this.transferSlot(player, slotId);
                    !itemStack6.isEmpty() && ItemStack.areItemsEqualIgnoreDamage(slot3.getStack(), itemStack6);
                    itemStack6 = this.transferSlot(player, slotId)
                ) {
                    itemStack = itemStack6.copy();
                }
            } else {
                if (slotId < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot4 = this.slots.get(slotId);
                if (slot4 != null) {
                    ItemStack itemStack7 = slot4.getStack();
                    ItemStack itemStack8 = playerInventory.getCursorStack();
                    if (!itemStack7.isEmpty()) {
                        itemStack = itemStack7.copy();
                    }

                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty() && slot4.canInsert(itemStack8)) {
                            int m = clickData == 0 ? itemStack8.getCount() : 1;
                            if (m > slot4.getMaxStackAmount(itemStack8)) {
                                m = slot4.getMaxStackAmount(itemStack8);
                            }

                            slot4.setStack(itemStack8.split(m));
                        }
                    } else if (slot4.canTakeItems(player)) {
                        if (itemStack8.isEmpty()) {
                            if (itemStack7.isEmpty()) {
                                slot4.setStack(ItemStack.EMPTY);
                                playerInventory.setCursorStack(ItemStack.EMPTY);
                            } else {
                                int n = clickData == 0 ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                                playerInventory.setCursorStack(slot4.takeStack(n));
                                if (itemStack7.isEmpty()) {
                                    slot4.setStack(ItemStack.EMPTY);
                                }

                                slot4.onTakeItem(player, playerInventory.getCursorStack());
                            }
                        } else if (slot4.canInsert(itemStack8)) {
                            if (canStacksCombine(itemStack7, itemStack8)) {
                                int o = clickData == 0 ? itemStack8.getCount() : 1;
                                if (o > slot4.getMaxStackAmount(itemStack8) - itemStack7.getCount()) {
                                    o = slot4.getMaxStackAmount(itemStack8) - itemStack7.getCount();
                                }

                                if (o > itemStack8.getMaxCount() - itemStack7.getCount()) {
                                    o = itemStack8.getMaxCount() - itemStack7.getCount();
                                }

                                itemStack8.decrement(o);
                                itemStack7.increment(o);
                            } else if (itemStack8.getCount() <= slot4.getMaxStackAmount(itemStack8)) {
                                slot4.setStack(itemStack8);
                                playerInventory.setCursorStack(itemStack7);
                            }
                        } else if (itemStack8.getMaxCount() > 1 && canStacksCombine(itemStack7, itemStack8) && !itemStack7.isEmpty()) {
                            int p = itemStack7.getCount();
                            if (p + itemStack8.getCount() <= itemStack8.getMaxCount()) {
                                itemStack8.increment(p);
                                itemStack7 = slot4.takeStack(p);
                                if (itemStack7.isEmpty()) {
                                    slot4.setStack(ItemStack.EMPTY);
                                }

                                slot4.onTakeItem(player, playerInventory.getCursorStack());
                            }
                        }
                    }

                    slot4.markDirty();
                }
            }
        } else if (actionType == SlotActionType.SWAP && clickData >= 0 && clickData < 9) {
            Slot slot5 = this.slots.get(slotId);
            ItemStack itemStack9 = playerInventory.getInvStack(clickData);
            ItemStack itemStack10 = slot5.getStack();
            if (!itemStack9.isEmpty() || !itemStack10.isEmpty()) {
                if (itemStack9.isEmpty()) {
                    if (slot5.canTakeItems(player)) {
                        playerInventory.setInvStack(clickData, itemStack10);
                        slot5.onTake(itemStack10.getCount());
                        slot5.setStack(ItemStack.EMPTY);
                        slot5.onTakeItem(player, itemStack10);
                    }
                } else if (itemStack10.isEmpty()) {
                    if (slot5.canInsert(itemStack9)) {
                        int q = slot5.getMaxStackAmount(itemStack9);
                        if (itemStack9.getCount() > q) {
                            slot5.setStack(itemStack9.split(q));
                        } else {
                            slot5.setStack(itemStack9);
                            playerInventory.setInvStack(clickData, ItemStack.EMPTY);
                        }
                    }
                } else if (slot5.canTakeItems(player) && slot5.canInsert(itemStack9)) {
                    int r = slot5.getMaxStackAmount(itemStack9);
                    if (itemStack9.getCount() > r) {
                        slot5.setStack(itemStack9.split(r));
                        slot5.onTakeItem(player, itemStack10);
                        if (!playerInventory.insertStack(itemStack10)) {
                            player.dropItem(itemStack10, true);
                        }
                    } else {
                        slot5.setStack(itemStack9);
                        playerInventory.setInvStack(clickData, itemStack10);
                        slot5.onTakeItem(player, itemStack10);
                    }
                }
            }
        } else if (actionType == SlotActionType.CLONE && player.abilities.creativeMode && playerInventory.getCursorStack().isEmpty() && slotId >= 0) {
            Slot slot6 = this.slots.get(slotId);
            if (slot6 != null && slot6.hasStack()) {
                ItemStack itemStack11 = slot6.getStack().copy();
                itemStack11.setCount(itemStack11.getMaxCount());
                playerInventory.setCursorStack(itemStack11);
            }
        } else if (actionType == SlotActionType.THROW && playerInventory.getCursorStack().isEmpty() && slotId >= 0) {
            Slot slot7 = this.slots.get(slotId);
            if (slot7 != null && slot7.hasStack() && slot7.canTakeItems(player)) {
                ItemStack itemStack12 = slot7.takeStack(clickData == 0 ? 1 : slot7.getStack().getCount());
                slot7.onTakeItem(player, itemStack12);
                player.dropItem(itemStack12, true);
            }
        } else if (actionType == SlotActionType.PICKUP_ALL && slotId >= 0) {
            Slot slot8 = this.slots.get(slotId);
            ItemStack itemStack13 = playerInventory.getCursorStack();
            if (!itemStack13.isEmpty() && (slot8 == null || !slot8.hasStack() || !slot8.canTakeItems(player))) {
                int s = clickData == 0 ? 0 : this.slots.size() - 1;
                int t = clickData == 0 ? 1 : -1;

                for (int u = 0; u < 2; u++) {
                    for (int v = s; v >= 0 && v < this.slots.size() && itemStack13.getCount() < itemStack13.getMaxCount(); v += t) {
                        Slot slot9 = this.slots.get(v);
                        if (slot9.hasStack()
                            && canInsertItemIntoSlot(slot9, itemStack13, true)
                            && slot9.canTakeItems(player)
                            && this.canInsertIntoSlot(itemStack13, slot9)) {
                            ItemStack itemStack14 = slot9.getStack();
                            if (u != 0 || itemStack14.getCount() != itemStack14.getMaxCount()) {
                                int w = Math.min(itemStack13.getMaxCount() - itemStack13.getCount(), itemStack14.getCount());
                                ItemStack itemStack15 = slot9.takeStack(w);
                                itemStack13.increment(w);
                                if (itemStack15.isEmpty()) {
                                    slot9.setStack(ItemStack.EMPTY);
                                }

                                slot9.onTakeItem(player, itemStack15);
                            }
                        }
                    }
                }
            }

            this.sendContentUpdates();
        }

        return itemStack;
    }

    public static boolean canStacksCombine(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem() && ItemStack.areTagsEqual(first, second);
    }

    public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
        return true;
    }

    public void close(PlayerEntity player) {
        PlayerInventory playerInventory = player.inventory;
        if (!playerInventory.getCursorStack().isEmpty()) {
            player.dropItem(playerInventory.getCursorStack(), false);
            playerInventory.setCursorStack(ItemStack.EMPTY);
        }
    }

    protected void dropInventory(PlayerEntity player, World world, Inventory inventory) {
        if (!player.isAlive() || player instanceof ServerPlayerEntity && ((ServerPlayerEntity)player).method_14239()) {
            for (int i = 0; i < inventory.getInvSize(); i++) {
                player.dropItem(inventory.removeInvStack(i), false);
            }
        } else {
            for (int j = 0; j < inventory.getInvSize(); j++) {
                player.inventory.offerOrDrop(world, inventory.removeInvStack(j));
            }
        }
    }

    public void onContentChanged(Inventory inventory) {
        this.sendContentUpdates();
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        this.getSlot(slot).setStack(stack);
    }

    @Environment(EnvType.CLIENT)
    public void updateSlotStacks(List<ItemStack> stacks) {
        for (int i = 0; i < stacks.size(); i++) {
            this.getSlot(i).setStack(stacks.get(i));
        }
    }

    public void setProperty(int id, int value) {
        this.properties.get(id).set(value);
    }

    public boolean isNotRestricted(PlayerEntity player) {
        return !this.restrictedPlayers.contains(player);
    }

    @Environment(EnvType.CLIENT)
    public short getNextActionId(PlayerInventory playerInventory) {
        this.actionId++;
        return this.actionId;
    }

    public void setPlayerRestriction(PlayerEntity player, boolean unrestricted) {
        if (unrestricted) {
            this.restrictedPlayers.remove(player);
        } else {
            this.restrictedPlayers.add(player);
        }
    }

    public abstract boolean canUse(PlayerEntity player);

    protected boolean insertItem(ItemStack stack, int startIndex, int endIndex, boolean fromLast) {
        boolean bl = false;
        int i = startIndex;
        if (fromLast) {
            i = endIndex - 1;
        }

        if (stack.isStackable()) {
            while (!stack.isEmpty() && (fromLast ? i >= startIndex : i < endIndex)) {
                Slot slot = this.slots.get(i);
                ItemStack itemStack = slot.getStack();
                if (!itemStack.isEmpty() && canStacksCombine(stack, itemStack)) {
                    int j = itemStack.getCount() + stack.getCount();
                    if (j <= stack.getMaxCount()) {
                        stack.setCount(0);
                        itemStack.setCount(j);
                        slot.markDirty();
                        bl = true;
                    } else if (itemStack.getCount() < stack.getMaxCount()) {
                        stack.decrement(stack.getMaxCount() - itemStack.getCount());
                        itemStack.setCount(stack.getMaxCount());
                        slot.markDirty();
                        bl = true;
                    }
                }

                if (fromLast) {
                    i--;
                } else {
                    i++;
                }
            }
        }

        if (!stack.isEmpty()) {
            if (fromLast) {
                i = endIndex - 1;
            } else {
                i = startIndex;
            }

            while (fromLast ? i >= startIndex : i < endIndex) {
                Slot slot2 = this.slots.get(i);
                ItemStack itemStack2 = slot2.getStack();
                if (itemStack2.isEmpty() && slot2.canInsert(stack)) {
                    if (stack.getCount() > slot2.getMaxStackAmount()) {
                        slot2.setStack(stack.split(slot2.getMaxStackAmount()));
                    } else {
                        slot2.setStack(stack.split(stack.getCount()));
                    }

                    slot2.markDirty();
                    bl = true;
                    break;
                }

                if (fromLast) {
                    i--;
                } else {
                    i++;
                }
            }
        }

        return bl;
    }

    public static int unpackQuickCraftButton(int quickCraftData) {
        return quickCraftData >> 2 & 3;
    }

    public static int unpackQuickCraftStage(int quickCraftData) {
        return quickCraftData & 3;
    }

    public static boolean shouldQuickCraftContinue(int stage, PlayerEntity player) {
        if (stage == 0) {
            return true;
        } else {
            return stage == 1 ? true : stage == 2 && player.abilities.creativeMode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static int packQuickCraftData(int quickCraftStage, int buttonId) {
        return quickCraftStage & 3 | (buttonId & 3) << 2;
    }

    protected void endQuickCraft() {
        this.quickCraftButton = 0;
        this.quickCraftSlots.clear();
    }

    public static boolean canInsertItemIntoSlot(@Nullable Slot slot, ItemStack stack, boolean allowOverflow) {
        boolean bl = slot == null || !slot.hasStack();
        return !bl && stack.isItemEqualIgnoreDamage(slot.getStack()) && ItemStack.areTagsEqual(slot.getStack(), stack)
            ? slot.getStack().getCount() + (allowOverflow ? 0 : stack.getCount()) <= stack.getMaxCount()
            : bl;
    }

    public static void calculateStackSize(Set<Slot> slots, int rmode, ItemStack stack, int stackSize) {
        switch (rmode) {
            case 0:
                stack.setCount(MathHelper.floor((float)stack.getCount() / slots.size()));
                break;
            case 1:
                stack.setCount(1);
                break;
            case 2:
                stack.setCount(stack.getItem().getMaxCount());
        }

        stack.increment(stackSize);
    }

    public boolean canInsertIntoSlot(Slot slot) {
        return true;
    }

    public static int calculateComparatorOutput(@Nullable BlockEntity entity) {
        return entity instanceof Inventory ? calculateComparatorOutput((Inventory)entity) : 0;
    }

    public static int calculateComparatorOutput(@Nullable Inventory inventory) {
        if (inventory == null) {
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < inventory.getInvSize(); j++) {
            ItemStack itemStack = inventory.getInvStack(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getCount() / Math.min(inventory.getInvMaxStackAmount(), itemStack.getMaxCount());
                i++;
            }
        }

        f /= inventory.getInvSize();
        return MathHelper.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


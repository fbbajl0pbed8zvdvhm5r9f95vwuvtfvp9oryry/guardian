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
import net.minecraft.util.ClickType;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;

public abstract class ScreenHandler {
    /**
     * A list of item stacks that is used for tracking changes in {@link #sendContentUpdates()}.
     */
    private final DefaultedList<ItemStack> trackedStacks = DefaultedList.of();
    public final DefaultedList<Slot> slots = DefaultedList.of();
    private final List<Property> properties = Lists.newArrayList();
    @Nullable
    private final ScreenHandlerType<?> type;
    public final int syncId;
    @Environment(EnvType.CLIENT)
    private short actionId;
    private int quickCraftButton = -1;
    private int quickCraftStage;
    private final Set<Slot> quickCraftSlots = Sets.newHashSet();
    private final List<ScreenHandlerListener> listeners = Lists.newArrayList();
    private final Set<PlayerEntity> restrictedPlayers = Sets.newHashSet();

    protected ScreenHandler(@Nullable ScreenHandlerType<?> type, int syncId) {
        this.type = type;
        this.syncId = syncId;
    }

    protected static boolean canUse(ScreenHandlerContext context, PlayerEntity player, Block block) {
        return context.run(
            (world, pos) -> !world.getBlockState(pos).isOf(block)
                ? false
                : player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0,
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
     * @throws IllegalArgumentException if the inventory size is smaller than {@code expectedSize}
     */
    protected static void checkSize(Inventory inventory, int expectedSize) {
        int i = inventory.size();
        if (i < expectedSize) {
            throw new IllegalArgumentException("Container size " + i + " is smaller than expected " + expectedSize);
        }
    }

    /**
     * Checks that the size of the {@code data} is at least as large as the {@code expectedCount}.
     * 
     * @throws IllegalArgumentException if the {@code data} has a smaller size than {@code expectedCount}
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
        return this.slots.get(index).getStack();
    }

    /**
     * Performs a slot click. This can behave in many different ways depending mainly on the action type.
     * @return The stack that was clicked on before anything changed, used mostly for verifying that the client and server are in sync
     * 
     * @param actionType The type of slot click. Check the docs for each SlotActionType value for details
     */
    public ItemStack onSlotClick(int slotIndex, int clickData, SlotActionType actionType, PlayerEntity player) {
        try {
            return this.internalOnSlotClick(slotIndex, clickData, actionType, player);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.create(exception, "Container click");
            CrashReportSection crashReportSection = crashReport.addElement("Click info");
            crashReportSection.add("Menu Type", () -> this.type != null ? Registry.SCREEN_HANDLER.getId(this.type).toString() : "<no type>");
            crashReportSection.add("Menu Class", () -> this.getClass().getCanonicalName());
            crashReportSection.add("Slot Count", this.slots.size());
            crashReportSection.add("Slot", slotIndex);
            crashReportSection.add("Button", clickData);
            crashReportSection.add("Type", actionType);
            throw new CrashException(crashReport);
        }
    }

    /**
     * The actual logic that handles a slot click. Called by {@link #onSlotClick
     * (int, int, SlotActionType, PlayerEntity)} in a try-catch block that wraps
     * exceptions from this method into a crash report.
     */
    private ItemStack internalOnSlotClick(int slotIndex, int clickData, SlotActionType actionType, PlayerEntity player) {
        ItemStack itemStack = ItemStack.EMPTY;
        PlayerInventory playerInventory = player.getInventory();
        if (actionType == SlotActionType.QUICK_CRAFT) {
            int i = this.quickCraftStage;
            this.quickCraftStage = unpackQuickCraftStage(clickData);
            if ((i != 1 || this.quickCraftStage != 2) && i != this.quickCraftStage) {
                this.endQuickCraft();
            } else if (playerInventory.getCursorStack().isEmpty()) {
                this.endQuickCraft();
            } else if (this.quickCraftStage == 0) {
                this.quickCraftButton = unpackQuickCraftButton(clickData);
                if (shouldQuickCraftContinue(this.quickCraftButton, player)) {
                    this.quickCraftStage = 1;
                    this.quickCraftSlots.clear();
                } else {
                    this.endQuickCraft();
                }
            } else if (this.quickCraftStage == 1) {
                Slot slot = this.slots.get(slotIndex);
                ItemStack itemStack2 = playerInventory.getCursorStack();
                if (canInsertItemIntoSlot(slot, itemStack2, true)
                    && slot.canInsert(itemStack2)
                    && (this.quickCraftButton == 2 || itemStack2.getCount() > this.quickCraftSlots.size())
                    && this.canInsertIntoSlot(slot)) {
                    this.quickCraftSlots.add(slot);
                }
            } else if (this.quickCraftStage == 2) {
                if (!this.quickCraftSlots.isEmpty()) {
                    if (this.quickCraftSlots.size() == 1) {
                        int j = this.quickCraftSlots.iterator().next().id;
                        this.endQuickCraft();
                        return this.internalOnSlotClick(j, this.quickCraftButton, SlotActionType.PICKUP, player);
                    }

                    ItemStack itemStack3 = playerInventory.getCursorStack().copy();
                    int k = playerInventory.getCursorStack().getCount();

                    for (Slot slot2 : this.quickCraftSlots) {
                        ItemStack itemStack4 = playerInventory.getCursorStack();
                        if (slot2 != null
                            && canInsertItemIntoSlot(slot2, itemStack4, true)
                            && slot2.canInsert(itemStack4)
                            && (this.quickCraftButton == 2 || itemStack4.getCount() >= this.quickCraftSlots.size())
                            && this.canInsertIntoSlot(slot2)) {
                            ItemStack itemStack5 = itemStack3.copy();
                            int l = slot2.hasStack() ? slot2.getStack().getCount() : 0;
                            calculateStackSize(this.quickCraftSlots, this.quickCraftButton, itemStack5, l);
                            int m = Math.min(itemStack5.getMaxCount(), slot2.getMaxItemCount(itemStack5));
                            if (itemStack5.getCount() > m) {
                                itemStack5.setCount(m);
                            }

                            k -= itemStack5.getCount() - l;
                            slot2.setStack(itemStack5);
                        }
                    }

                    itemStack3.setCount(k);
                    playerInventory.setCursorStack(itemStack3);
                }

                this.endQuickCraft();
            } else {
                this.endQuickCraft();
            }
        } else if (this.quickCraftStage != 0) {
            this.endQuickCraft();
        } else if ((actionType == SlotActionType.PICKUP || actionType == SlotActionType.QUICK_MOVE) && (clickData == 0 || clickData == 1)) {
            ClickType clickType = clickData == 0 ? ClickType.LEFT : ClickType.RIGHT;
            if (slotIndex == -999) {
                if (!playerInventory.getCursorStack().isEmpty()) {
                    if (clickType == ClickType.LEFT) {
                        player.dropItem(playerInventory.getCursorStack(), true);
                        playerInventory.setCursorStack(ItemStack.EMPTY);
                    } else {
                        player.dropItem(playerInventory.getCursorStack().split(1), true);
                    }
                }
            } else if (actionType == SlotActionType.QUICK_MOVE) {
                if (slotIndex < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot3 = this.slots.get(slotIndex);
                if (!slot3.canTakeItems(player)) {
                    return ItemStack.EMPTY;
                }

                for (ItemStack itemStack6 = this.transferSlot(player, slotIndex);
                    !itemStack6.isEmpty() && ItemStack.areItemsEqualIgnoreDamage(slot3.getStack(), itemStack6);
                    itemStack6 = this.transferSlot(player, slotIndex)
                ) {
                    itemStack = itemStack6.copy();
                }
            } else {
                if (slotIndex < 0) {
                    return ItemStack.EMPTY;
                }

                Slot slot4 = this.slots.get(slotIndex);
                ItemStack itemStack7 = slot4.getStack();
                ItemStack itemStack8 = playerInventory.getCursorStack();
                if (!itemStack7.isEmpty()) {
                    itemStack = itemStack7.copy();
                }

                player.onPickupSlotClick(itemStack8, slot4.getStack(), clickType);
                if (!itemStack8.onStackClicked(slot4, clickType, playerInventory) && !itemStack7.onClicked(itemStack8, slot4, clickType, playerInventory)) {
                    if (itemStack7.isEmpty()) {
                        if (!itemStack8.isEmpty()) {
                            int n = clickType == ClickType.LEFT ? itemStack8.getCount() : 1;
                            playerInventory.setCursorStack(slot4.method_32755(itemStack8, n));
                        }
                    } else if (slot4.canTakeItems(player)) {
                        if (itemStack8.isEmpty()) {
                            int o = clickType == ClickType.LEFT ? itemStack7.getCount() : (itemStack7.getCount() + 1) / 2;
                            playerInventory.setCursorStack(slot4.method_32753(o, Integer.MAX_VALUE, player));
                        } else if (slot4.canInsert(itemStack8)) {
                            if (ItemStack.canCombine(itemStack7, itemStack8)) {
                                int p = clickType == ClickType.LEFT ? itemStack8.getCount() : 1;
                                playerInventory.setCursorStack(slot4.method_32755(itemStack8, p));
                            } else if (itemStack8.getCount() <= slot4.getMaxItemCount(itemStack8)) {
                                slot4.setStack(itemStack8);
                                playerInventory.setCursorStack(itemStack7);
                            }
                        } else if (ItemStack.canCombine(itemStack7, itemStack8)) {
                            ItemStack itemStack9 = slot4.method_32753(itemStack7.getCount(), itemStack8.getMaxCount() - itemStack8.getCount(), player);
                            itemStack8.increment(itemStack9.getCount());
                        }
                    }
                }

                slot4.markDirty();
            }
        } else if (actionType == SlotActionType.SWAP) {
            Slot slot5 = this.slots.get(slotIndex);
            ItemStack itemStack10 = playerInventory.getStack(clickData);
            ItemStack itemStack11 = slot5.getStack();
            if (!itemStack10.isEmpty() || !itemStack11.isEmpty()) {
                if (itemStack10.isEmpty()) {
                    if (slot5.canTakeItems(player)) {
                        playerInventory.setStack(clickData, itemStack11);
                        slot5.onTake(itemStack11.getCount());
                        slot5.setStack(ItemStack.EMPTY);
                        slot5.onTakeItem(player, itemStack11);
                    }
                } else if (itemStack11.isEmpty()) {
                    if (slot5.canInsert(itemStack10)) {
                        int q = slot5.getMaxItemCount(itemStack10);
                        if (itemStack10.getCount() > q) {
                            slot5.setStack(itemStack10.split(q));
                        } else {
                            slot5.setStack(itemStack10);
                            playerInventory.setStack(clickData, ItemStack.EMPTY);
                        }
                    }
                } else if (slot5.canTakeItems(player) && slot5.canInsert(itemStack10)) {
                    int r = slot5.getMaxItemCount(itemStack10);
                    if (itemStack10.getCount() > r) {
                        slot5.setStack(itemStack10.split(r));
                        slot5.onTakeItem(player, itemStack11);
                        if (!playerInventory.insertStack(itemStack11)) {
                            player.dropItem(itemStack11, true);
                        }
                    } else {
                        slot5.setStack(itemStack10);
                        playerInventory.setStack(clickData, itemStack11);
                        slot5.onTakeItem(player, itemStack11);
                    }
                }
            }
        } else if (actionType == SlotActionType.CLONE && player.getAbilities().creativeMode && playerInventory.getCursorStack().isEmpty() && slotIndex >= 0) {
            Slot slot6 = this.slots.get(slotIndex);
            if (slot6.hasStack()) {
                ItemStack itemStack12 = slot6.getStack().copy();
                itemStack12.setCount(itemStack12.getMaxCount());
                playerInventory.setCursorStack(itemStack12);
            }
        } else if (actionType == SlotActionType.THROW && playerInventory.getCursorStack().isEmpty() && slotIndex >= 0) {
            Slot slot7 = this.slots.get(slotIndex);
            int s = clickData == 0 ? 1 : slot7.getStack().getCount();
            ItemStack itemStack13 = slot7.method_32753(s, Integer.MAX_VALUE, player);
            player.dropItem(itemStack13, true);
        } else if (actionType == SlotActionType.PICKUP_ALL && slotIndex >= 0) {
            Slot slot8 = this.slots.get(slotIndex);
            ItemStack itemStack14 = playerInventory.getCursorStack();
            if (!itemStack14.isEmpty() && (!slot8.hasStack() || !slot8.canTakeItems(player))) {
                int t = clickData == 0 ? 0 : this.slots.size() - 1;
                int u = clickData == 0 ? 1 : -1;

                for (int v = 0; v < 2; v++) {
                    for (int w = t; w >= 0 && w < this.slots.size() && itemStack14.getCount() < itemStack14.getMaxCount(); w += u) {
                        Slot slot9 = this.slots.get(w);
                        if (slot9.hasStack()
                            && canInsertItemIntoSlot(slot9, itemStack14, true)
                            && slot9.canTakeItems(player)
                            && this.canInsertIntoSlot(itemStack14, slot9)) {
                            ItemStack itemStack15 = slot9.getStack();
                            if (v != 0 || itemStack15.getCount() != itemStack15.getMaxCount()) {
                                ItemStack itemStack16 = slot9.method_32753(itemStack15.getCount(), itemStack14.getMaxCount() - itemStack14.getCount(), player);
                                itemStack14.increment(itemStack16.getCount());
                            }
                        }
                    }
                }
            }

            this.sendContentUpdates();
        }

        return itemStack;
    }

    public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
        return true;
    }

    public void close(PlayerEntity player) {
        PlayerInventory playerInventory = player.getInventory();
        if (!playerInventory.getCursorStack().isEmpty()) {
            player.dropItem(playerInventory.getCursorStack(), false);
            playerInventory.setCursorStack(ItemStack.EMPTY);
        }
    }

    protected void dropInventory(PlayerEntity player, Inventory inventory) {
        if (!player.isAlive() || player instanceof ServerPlayerEntity && ((ServerPlayerEntity)player).isDisconnected()) {
            for (int i = 0; i < inventory.size(); i++) {
                player.dropItem(inventory.removeStack(i), false);
            }
        } else {
            for (int j = 0; j < inventory.size(); j++) {
                PlayerInventory playerInventory = player.getInventory();
                if (playerInventory.player instanceof ServerPlayerEntity) {
                    playerInventory.offerOrDrop(inventory.removeStack(j));
                }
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
                if (!itemStack.isEmpty() && ItemStack.canCombine(stack, itemStack)) {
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
                    if (stack.getCount() > slot2.getMaxItemCount()) {
                        slot2.setStack(stack.split(slot2.getMaxItemCount()));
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
            return stage == 1 ? true : stage == 2 && player.getAbilities().creativeMode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static int packQuickCraftData(int quickCraftStage, int buttonId) {
        return quickCraftStage & 3 | (buttonId & 3) << 2;
    }

    protected void endQuickCraft() {
        this.quickCraftStage = 0;
        this.quickCraftSlots.clear();
    }

    public static boolean canInsertItemIntoSlot(@Nullable Slot slot, ItemStack stack, boolean allowOverflow) {
        boolean bl = slot == null || !slot.hasStack();
        return !bl && ItemStack.canCombine(stack, slot.getStack())
            ? slot.getStack().getCount() + (allowOverflow ? 0 : stack.getCount()) <= stack.getMaxCount()
            : bl;
    }

    public static void calculateStackSize(Set<Slot> slots, int mode, ItemStack stack, int stackSize) {
        switch (mode) {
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

        for (int j = 0; j < inventory.size(); j++) {
            ItemStack itemStack = inventory.getStack(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getCount() / Math.min(inventory.getMaxCountPerStack(), itemStack.getMaxCount());
                i++;
            }
        }

        f /= inventory.size();
        return MathHelper.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}


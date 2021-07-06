package net.minecraft.world.entity.player;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class Inventory implements Container, Nameable {
    public static final int POP_TIME_DURATION = 5;
    public static final int INVENTORY_SIZE = 36;
    private static final int SELECTION_SIZE = 9;
    public static final int SLOT_OFFHAND = 40;
    public static final int NOT_FOUND_INDEX = -1;
    public static final int[] ALL_ARMOR_SLOTS = new int[]{0, 1, 2, 3};
    public static final int[] HELMET_SLOT_ONLY = new int[]{3};
    public final NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
    public final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);
    public final NonNullList<ItemStack> offhand = NonNullList.withSize(1, ItemStack.EMPTY);
    private final List<NonNullList<ItemStack>> compartments = ImmutableList.of(this.items, this.armor, this.offhand);
    public int selected;
    public final Player player;
    private int timesChanged;

    public Inventory(Player player) {
        this.player = player;
    }

    /**
     * Returns the item stack currently held by the player.
     */
    public ItemStack getSelected() {
        return isHotbarSlot(this.selected) ? this.items.get(this.selected) : ItemStack.EMPTY;
    }

    /**
     * Get the size of the player hotbar inventory
     */
    public static int getSelectionSize() {
        return 9;
    }

    private boolean hasRemainingSpaceForItem(ItemStack stack1, ItemStack stack2) {
        return !stack1.isEmpty()
            && ItemStack.isSameItemSameTags(stack1, stack2)
            && stack1.isStackable()
            && stack1.getCount() < stack1.getMaxStackSize()
            && stack1.getCount() < this.getMaxStackSize();
    }

    /**
     * Returns the first item stack that is empty.
     */
    public int getFreeSlot() {
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    public void setPickedItem(ItemStack stack) {
        int i = this.findSlotMatchingItem(stack);
        if (isHotbarSlot(i)) {
            this.selected = i;
        } else {
            if (i == -1) {
                this.selected = this.getSuitableHotbarSlot();
                if (!this.items.get(this.selected).isEmpty()) {
                    int j = this.getFreeSlot();
                    if (j != -1) {
                        this.items.set(j, this.items.get(this.selected));
                    }
                }

                this.items.set(this.selected, stack);
            } else {
                this.pickSlot(i);
            }
        }
    }

    public void pickSlot(int index) {
        this.selected = this.getSuitableHotbarSlot();
        ItemStack itemStack = this.items.get(this.selected);
        this.items.set(this.selected, this.items.get(index));
        this.items.set(index, itemStack);
    }

    public static boolean isHotbarSlot(int index) {
        return index >= 0 && index < 9;
    }

    /**
     * Finds the stack or an equivalent one in the main inventory
     */
    public int findSlotMatchingItem(ItemStack stack) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty() && ItemStack.isSameItemSameTags(stack, this.items.get(i))) {
                return i;
            }
        }

        return -1;
    }

    public int findSlotMatchingUnusedItem(ItemStack itemStack) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack itemStack2 = this.items.get(i);
            if (!this.items.get(i).isEmpty()
                && ItemStack.isSameItemSameTags(itemStack, this.items.get(i))
                && !this.items.get(i).isDamaged()
                && !itemStack2.isEnchanted()
                && !itemStack2.hasCustomHoverName()) {
                return i;
            }
        }

        return -1;
    }

    public int getSuitableHotbarSlot() {
        for (int i = 0; i < 9; i++) {
            int j = (this.selected + i) % 9;
            if (this.items.get(j).isEmpty()) {
                return j;
            }
        }

        for (int k = 0; k < 9; k++) {
            int l = (this.selected + k) % 9;
            if (!this.items.get(l).isEnchanted()) {
                return l;
            }
        }

        return this.selected;
    }

    public void swapPaint(double direction) {
        if (direction > 0.0) {
            direction = 1.0;
        }

        if (direction < 0.0) {
            direction = -1.0;
        }

        this.selected = (int)(this.selected - direction);

        while (this.selected < 0) {
            this.selected += 9;
        }

        while (this.selected >= 9) {
            this.selected -= 9;
        }
    }

    public int clearOrCountMatchingItems(Predicate<ItemStack> predicate, int i, Container container) {
        int j = 0;
        boolean bl = i == 0;
        j += ContainerHelper.clearOrCountMatchingItems(this, predicate, i - j, bl);
        j += ContainerHelper.clearOrCountMatchingItems(container, predicate, i - j, bl);
        ItemStack itemStack = this.player.containerMenu.getCarried();
        j += ContainerHelper.clearOrCountMatchingItems(itemStack, predicate, i - j, bl);
        if (itemStack.isEmpty()) {
            this.player.containerMenu.setCarried(ItemStack.EMPTY);
        }

        return j;
    }

    /**
     * This function stores as many items of an ItemStack as possible in a matching slot and returns the quantity of left over items.
     */
    private int addResource(ItemStack itemStack) {
        int i = this.getSlotWithRemainingSpace(itemStack);
        if (i == -1) {
            i = this.getFreeSlot();
        }

        return i == -1 ? itemStack.getCount() : this.addResource(i, itemStack);
    }

    private int addResource(int i, ItemStack itemStack) {
        Item item = itemStack.getItem();
        int j = itemStack.getCount();
        ItemStack itemStack2 = this.getItem(i);
        if (itemStack2.isEmpty()) {
            itemStack2 = new ItemStack(item, 0);
            if (itemStack.hasTag()) {
                itemStack2.setTag(itemStack.getTag().copy());
            }

            this.setItem(i, itemStack2);
        }

        int k = j;
        if (k > itemStack2.getMaxStackSize() - itemStack2.getCount()) {
            k = itemStack2.getMaxStackSize() - itemStack2.getCount();
        }

        if (k > this.getMaxStackSize() - itemStack2.getCount()) {
            k = this.getMaxStackSize() - itemStack2.getCount();
        }

        if (k == 0) {
            return j;
        }

        j -= k;
        itemStack2.grow(k);
        itemStack2.setPopTime(5);
        return j;
    }

    /**
     * Stores a stack in the player's inventory. It first tries to place it in the selected slot in the player's hotbar, then the offhand slot, then any available/empty slot in the player's inventory.
     */
    public int getSlotWithRemainingSpace(ItemStack itemStack) {
        if (this.hasRemainingSpaceForItem(this.getItem(this.selected), itemStack)) {
            return this.selected;
        }

        if (this.hasRemainingSpaceForItem(this.getItem(40), itemStack)) {
            return 40;
        }

        for (int i = 0; i < this.items.size(); i++) {
            if (this.hasRemainingSpaceForItem(this.items.get(i), itemStack)) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Decrement the number of animations remaining. Only called on client side. This is used to handle the animation of receiving a block.
     */
    public void tick() {
        for (NonNullList<ItemStack> nonNullList : this.compartments) {
            for (int i = 0; i < nonNullList.size(); i++) {
                if (!nonNullList.get(i).isEmpty()) {
                    nonNullList.get(i).inventoryTick(this.player.level, this.player, i, this.selected == i);
                }
            }
        }
    }

    /**
     * Adds the stack to the first empty slot in the player's inventory. Returns {@code false} if it's not possible to place the entire stack in the inventory.
     */
    public boolean add(ItemStack itemStack) {
        return this.add(-1, itemStack);
    }

    /**
     * Adds the stack to the specified slot in the player's inventory. Returns {@code false} if it's not possible to place the entire stack in the inventory.
     */
    public boolean add(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        try {
            if (stack.isDamaged()) {
                if (slot == -1) {
                    slot = this.getFreeSlot();
                }

                if (slot >= 0) {
                    this.items.set(slot, stack.copy());
                    this.items.get(slot).setPopTime(5);
                    stack.setCount(0);
                    return true;
                } else if (this.player.getAbilities().instabuild) {
                    stack.setCount(0);
                    return true;
                } else {
                    return false;
                }
            } else {
                int i;
                do {
                    i = stack.getCount();
                    if (slot == -1) {
                        stack.setCount(this.addResource(stack));
                    } else {
                        stack.setCount(this.addResource(slot, stack));
                    }
                } while (!stack.isEmpty() && stack.getCount() < i);

                if (stack.getCount() == i && this.player.getAbilities().instabuild) {
                    stack.setCount(0);
                    return true;
                } else {
                    return stack.getCount() < i;
                }
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Adding item to inventory");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Item being added");
            crashReportCategory.setDetail("Item ID", Item.getId(stack.getItem()));
            crashReportCategory.setDetail("Item data", stack.getDamageValue());
            crashReportCategory.setDetail("Item name", () -> stack.getHoverName().getString());
            throw new ReportedException(crashReport);
        }
    }

    public void placeItemBackInInventory(ItemStack itemStack) {
        this.placeItemBackInInventory(itemStack, true);
    }

    public void placeItemBackInInventory(ItemStack itemStack, boolean bl) {
        while (!itemStack.isEmpty()) {
            int i = this.getSlotWithRemainingSpace(itemStack);
            if (i == -1) {
                i = this.getFreeSlot();
            }

            if (i == -1) {
                this.player.drop(itemStack, false);
                break;
            }

            int j = itemStack.getMaxStackSize() - this.getItem(i).getCount();
            if (this.add(i, itemStack.split(j)) && bl && this.player instanceof ServerPlayer) {
                ((ServerPlayer)this.player).connection.send(new ClientboundContainerSetSlotPacket(-2, 0, i, this.getItem(i)));
            }
        }
    }

    /**
     * Removes up to a specified number of items from an inventory slot and returns them in a new stack.
     */
    @Override
    public ItemStack removeItem(int index, int count) {
        List<ItemStack> list = null;

        for (NonNullList<ItemStack> nonNullList : this.compartments) {
            if (index < nonNullList.size()) {
                list = nonNullList;
                break;
            }

            index -= nonNullList.size();
        }

        return list != null && !list.get(index).isEmpty() ? ContainerHelper.removeItem(list, index, count) : ItemStack.EMPTY;
    }

    public void removeItem(ItemStack stack) {
        for (NonNullList<ItemStack> nonNullList : this.compartments) {
            for (int i = 0; i < nonNullList.size(); i++) {
                if (nonNullList.get(i) == stack) {
                    nonNullList.set(i, ItemStack.EMPTY);
                    break;
                }
            }
        }
    }

    /**
     * Removes a stack from the given slot and returns it.
     */
    @Override
    public ItemStack removeItemNoUpdate(int index) {
        NonNullList<ItemStack> nonNullList = null;

        for (NonNullList<ItemStack> nonNullList2 : this.compartments) {
            if (index < nonNullList2.size()) {
                nonNullList = nonNullList2;
                break;
            }

            index -= nonNullList2.size();
        }

        if (nonNullList != null && !nonNullList.get(index).isEmpty()) {
            ItemStack itemStack = nonNullList.get(index);
            nonNullList.set(index, ItemStack.EMPTY);
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    /**
     * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
     */
    @Override
    public void setItem(int index, ItemStack stack) {
        NonNullList<ItemStack> nonNullList = null;

        for (NonNullList<ItemStack> nonNullList2 : this.compartments) {
            if (index < nonNullList2.size()) {
                nonNullList = nonNullList2;
                break;
            }

            index -= nonNullList2.size();
        }

        if (nonNullList != null) {
            nonNullList.set(index, stack);
        }
    }

    public float getDestroySpeed(BlockState state) {
        return this.items.get(this.selected).getDestroySpeed(state);
    }

    /**
     * Writes the inventory out as a list of compound tags. This is where the slot indices are used (+100 for armor, +80 for crafting).
     */
    public ListTag save(ListTag nbtTagList) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty()) {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putByte("Slot", (byte)i);
                this.items.get(i).save(compoundTag);
                nbtTagList.add(compoundTag);
            }
        }

        for (int j = 0; j < this.armor.size(); j++) {
            if (!this.armor.get(j).isEmpty()) {
                CompoundTag compoundTag2 = new CompoundTag();
                compoundTag2.putByte("Slot", (byte)(j + 100));
                this.armor.get(j).save(compoundTag2);
                nbtTagList.add(compoundTag2);
            }
        }

        for (int k = 0; k < this.offhand.size(); k++) {
            if (!this.offhand.get(k).isEmpty()) {
                CompoundTag compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Slot", (byte)(k + 150));
                this.offhand.get(k).save(compoundTag3);
                nbtTagList.add(compoundTag3);
            }
        }

        return nbtTagList;
    }

    /**
     * Reads from the given tag list and fills the slots in the inventory with the correct items.
     */
    public void load(ListTag nbtTagList) {
        this.items.clear();
        this.armor.clear();
        this.offhand.clear();

        for (int i = 0; i < nbtTagList.size(); i++) {
            CompoundTag compoundTag = nbtTagList.getCompound(i);
            int j = compoundTag.getByte("Slot") & 255;
            ItemStack itemStack = ItemStack.of(compoundTag);
            if (!itemStack.isEmpty()) {
                if (j >= 0 && j < this.items.size()) {
                    this.items.set(j, itemStack);
                } else if (j >= 100 && j < this.armor.size() + 100) {
                    this.armor.set(j - 100, itemStack);
                } else if (j >= 150 && j < this.offhand.size() + 150) {
                    this.offhand.set(j - 150, itemStack);
                }
            }
        }
    }

    /**
     * Returns the number of slots in the inventory.
     */
    @Override
    public int getContainerSize() {
        return this.items.size() + this.armor.size() + this.offhand.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        for (ItemStack itemStack2 : this.armor) {
            if (!itemStack2.isEmpty()) {
                return false;
            }
        }

        for (ItemStack itemStack3 : this.offhand) {
            if (!itemStack3.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns the stack in the given slot.
     */
    @Override
    public ItemStack getItem(int index) {
        List<ItemStack> list = null;

        for (NonNullList<ItemStack> nonNullList : this.compartments) {
            if (index < nonNullList.size()) {
                list = nonNullList;
                break;
            }

            index -= nonNullList.size();
        }

        return list == null ? ItemStack.EMPTY : list.get(index);
    }

    @Override
    public Component getName() {
        return new TranslatableComponent("container.inventory");
    }

    /**
     * returns a player armor item (as itemstack) contained in specified armor slot.
     */
    public ItemStack getArmor(int slot) {
        return this.armor.get(slot);
    }

    public void hurtArmor(DamageSource damageSource, float f, int[] is) {
        if (!(f <= 0.0F)) {
            f /= 4.0F;
            if (f < 1.0F) {
                f = 1.0F;
            }

            for (int i : is) {
                ItemStack itemStack = this.armor.get(i);
                if ((!damageSource.isFire() || !itemStack.getItem().isFireResistant()) && itemStack.getItem() instanceof ArmorItem) {
                    itemStack.hurtAndBreak((int)f, this.player, player -> player.broadcastBreakEvent(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, i)));
                }
            }
        }
    }

    /**
     * Drop all armor and main inventory items.
     */
    public void dropAll() {
        for (List<ItemStack> list : this.compartments) {
            for (int i = 0; i < list.size(); i++) {
                ItemStack itemStack = list.get(i);
                if (!itemStack.isEmpty()) {
                    this.player.drop(itemStack, true, false);
                    list.set(i, ItemStack.EMPTY);
                }
            }
        }
    }

    /**
     * For tile entities, ensures the chunk containing the tile entity is saved to disk later - the game won't think it hasn't changed and skip it.
     */
    @Override
    public void setChanged() {
        this.timesChanged++;
    }

    public int getTimesChanged() {
        return this.timesChanged;
    }

    /**
     * Don't rename this method to canInteractWith due to conflicts with Container
     */
    @Override
    public boolean stillValid(Player player) {
        return this.player.isRemoved() ? false : !(player.distanceToSqr(this.player) > 64.0);
    }

    /**
     * Returns true if the specified ItemStack exists in the inventory.
     */
    public boolean contains(ItemStack itemStack) {
        for (List<ItemStack> list : this.compartments) {
            for (ItemStack itemStack2 : list) {
                if (!itemStack2.isEmpty() && itemStack2.sameItem(itemStack)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean contains(Tag<Item> itemTag) {
        for (List<ItemStack> list : this.compartments) {
            for (ItemStack itemStack : list) {
                if (!itemStack.isEmpty() && itemStack.is(itemTag)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Copy the ItemStack contents from another InventoryPlayer instance
     */
    public void replaceWith(Inventory playerInventory) {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.setItem(i, playerInventory.getItem(i));
        }

        this.selected = playerInventory.selected;
    }

    @Override
    public void clearContent() {
        for (List<ItemStack> list : this.compartments) {
            list.clear();
        }
    }

    public void fillStackedContents(StackedContents stackedContents) {
        for (ItemStack itemStack : this.items) {
            stackedContents.accountSimpleStack(itemStack);
        }
    }

    public ItemStack removeFromSelected(boolean bl) {
        ItemStack itemStack = this.getSelected();
        return itemStack.isEmpty() ? ItemStack.EMPTY : this.removeItem(this.selected, bl ? itemStack.getCount() : 1);
    }
}


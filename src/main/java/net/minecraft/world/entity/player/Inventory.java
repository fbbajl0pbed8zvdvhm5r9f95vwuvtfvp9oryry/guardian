package net.minecraft.world.entity.player;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Inventory implements Container, Nameable {
    public final NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
    public final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);
    public final NonNullList<ItemStack> offhand = NonNullList.withSize(1, ItemStack.EMPTY);
    private final List<NonNullList<ItemStack>> compartments = ImmutableList.of(this.items, this.armor, this.offhand);
    public int selected;
    public final Player player;
    private ItemStack carried = ItemStack.EMPTY;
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

    private boolean hasRemainingSpaceForItem(ItemStack destination, ItemStack origin) {
        return !destination.isEmpty()
            && this.isSameItem(destination, origin)
            && destination.isStackable()
            && destination.getCount() < destination.getMaxStackSize()
            && destination.getCount() < this.getMaxStackSize();
    }

    private boolean isSameItem(ItemStack destination, ItemStack origin) {
        return destination.getItem() == origin.getItem() && ItemStack.tagMatches(destination, origin);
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

    @Environment(EnvType.CLIENT)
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
    @Environment(EnvType.CLIENT)
    public int findSlotMatchingItem(ItemStack stack) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty() && this.isSameItem(stack, this.items.get(i))) {
                return i;
            }
        }

        return -1;
    }

    public int findSlotMatchingUnusedItem(ItemStack stack) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack itemStack = this.items.get(i);
            if (!this.items.get(i).isEmpty()
                && this.isSameItem(stack, this.items.get(i))
                && !this.items.get(i).isDamaged()
                && !itemStack.isEnchanted()
                && !itemStack.hasCustomHoverName()) {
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

    /**
     * Change the selected item in the hotbar after a mouse scroll. Select the slot to the left if {@code direction} is positive, or to the right if negative.
     */
    @Environment(EnvType.CLIENT)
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

    public int clearOrCountMatchingItems(Predicate<ItemStack> stackPredicate, int maxCount, Container inventory) {
        int i = 0;
        boolean bl = maxCount == 0;
        i += ContainerHelper.clearOrCountMatchingItems(this, stackPredicate, maxCount - i, bl);
        i += ContainerHelper.clearOrCountMatchingItems(inventory, stackPredicate, maxCount - i, bl);
        i += ContainerHelper.clearOrCountMatchingItems(this.carried, stackPredicate, maxCount - i, bl);
        if (this.carried.isEmpty()) {
            this.carried = ItemStack.EMPTY;
        }

        return i;
    }

    /**
     * This function stores as many items of an ItemStack as possible in a matching slot and returns the quantity of left over items.
     */
    private int addResource(ItemStack stack) {
        int i = this.getSlotWithRemainingSpace(stack);
        if (i == -1) {
            i = this.getFreeSlot();
        }

        return i == -1 ? stack.getCount() : this.addResource(i, stack);
    }

    private int addResource(int slot, ItemStack stack) {
        Item item = stack.getItem();
        int i = stack.getCount();
        ItemStack itemStack = this.getItem(slot);
        if (itemStack.isEmpty()) {
            itemStack = new ItemStack(item, 0);
            if (stack.hasTag()) {
                itemStack.setTag(stack.getTag().copy());
            }

            this.setItem(slot, itemStack);
        }

        int j = i;
        if (j > itemStack.getMaxStackSize() - itemStack.getCount()) {
            j = itemStack.getMaxStackSize() - itemStack.getCount();
        }

        if (j > this.getMaxStackSize() - itemStack.getCount()) {
            j = this.getMaxStackSize() - itemStack.getCount();
        }

        if (j == 0) {
            return i;
        }

        i -= j;
        itemStack.grow(j);
        itemStack.setPopTime(5);
        return i;
    }

    /**
     * Stores a stack in the player's inventory. It first tries to place it in the selected slot in the player's hotbar, then the offhand slot, then any available/empty slot in the player's inventory.
     */
    public int getSlotWithRemainingSpace(ItemStack stack) {
        if (this.hasRemainingSpaceForItem(this.getItem(this.selected), stack)) {
            return this.selected;
        }

        if (this.hasRemainingSpaceForItem(this.getItem(40), stack)) {
            return 40;
        }

        for (int i = 0; i < this.items.size(); i++) {
            if (this.hasRemainingSpaceForItem(this.items.get(i), stack)) {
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
    public boolean add(ItemStack stack) {
        return this.add(-1, stack);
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
                } else if (this.player.abilities.instabuild) {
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

                if (stack.getCount() == i && this.player.abilities.instabuild) {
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

    public void placeItemBackInInventory(Level level, ItemStack stack) {
        if (!level.isClientSide) {
            while (!stack.isEmpty()) {
                int i = this.getSlotWithRemainingSpace(stack);
                if (i == -1) {
                    i = this.getFreeSlot();
                }

                if (i == -1) {
                    this.player.drop(stack, false);
                    break;
                }

                int j = stack.getMaxStackSize() - this.getItem(i).getCount();
                if (this.add(i, stack.split(j))) {
                    ((ServerPlayer)this.player).connection.send(new ClientboundContainerSetSlotPacket(-2, i, this.getItem(i)));
                }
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
    public ListTag save(ListTag listTag) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty()) {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putByte("Slot", (byte)i);
                this.items.get(i).save(compoundTag);
                listTag.add(compoundTag);
            }
        }

        for (int j = 0; j < this.armor.size(); j++) {
            if (!this.armor.get(j).isEmpty()) {
                CompoundTag compoundTag2 = new CompoundTag();
                compoundTag2.putByte("Slot", (byte)(j + 100));
                this.armor.get(j).save(compoundTag2);
                listTag.add(compoundTag2);
            }
        }

        for (int k = 0; k < this.offhand.size(); k++) {
            if (!this.offhand.get(k).isEmpty()) {
                CompoundTag compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Slot", (byte)(k + 150));
                this.offhand.get(k).save(compoundTag3);
                listTag.add(compoundTag3);
            }
        }

        return listTag;
    }

    /**
     * Reads from the given tag list and fills the slots in the inventory with the correct items.
     */
    public void load(ListTag listTag) {
        this.items.clear();
        this.armor.clear();
        this.offhand.clear();

        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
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

    public void hurtArmor(DamageSource damageSource, float damageAmount) {
        if (!(damageAmount <= 0.0F)) {
            damageAmount /= 4.0F;
            if (damageAmount < 1.0F) {
                damageAmount = 1.0F;
            }

            for (int i = 0; i < this.armor.size(); i++) {
                ItemStack itemStack = this.armor.get(i);
                if ((!damageSource.isFire() || !itemStack.getItem().isFireResistant()) && itemStack.getItem() instanceof ArmorItem) {
                    int j = i;
                    itemStack.hurtAndBreak(
                        (int)damageAmount, this.player, entity -> entity.broadcastBreakEvent(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, j))
                    );
                }
            }
        }
    }

    /**
     * returns a player armor item (as itemstack) contained in specified armor slot.
     */
    @Environment(EnvType.CLIENT)
    public ItemStack getArmor(int slot) {
        return this.armor.get(slot);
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

    @Environment(EnvType.CLIENT)
    public int getTimesChanged() {
        return this.timesChanged;
    }

    public void setCarried(ItemStack carried) {
        this.carried = carried;
    }

    public ItemStack getCarried() {
        return this.carried;
    }

    /**
     * Don't rename this method to canInteractWith due to conflicts with Container
     */
    @Override
    public boolean stillValid(Player player) {
        return this.player.removed ? false : !(player.distanceToSqr(this.player) > 64.0);
    }

    /**
     * Returns true if the specified ItemStack exists in the inventory.
     */
    public boolean contains(ItemStack stack) {
        for (List<ItemStack> list : this.compartments) {
            for (ItemStack itemStack : list) {
                if (!itemStack.isEmpty() && itemStack.sameItem(stack)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean contains(Tag<Item> itemTag) {
        for (List<ItemStack> list : this.compartments) {
            for (ItemStack itemStack : list) {
                if (!itemStack.isEmpty() && itemTag.contains(itemStack.getItem())) {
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

    public void fillStackedContents(StackedContents stackedContent) {
        for (ItemStack itemStack : this.items) {
            stackedContent.accountSimpleStack(itemStack);
        }
    }
}


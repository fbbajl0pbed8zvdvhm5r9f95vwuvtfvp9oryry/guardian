package net.minecraft.entity.living.player;

import java.util.Arrays;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public class PlayerInventory implements Inventory {
    public final ItemStack[] items = new ItemStack[36];
    public final ItemStack[] armor = new ItemStack[4];
    public final ItemStack[] offhand = new ItemStack[1];
    private final ItemStack[][] compartments = new ItemStack[][]{this.items, this.armor, this.offhand};
    public int selectedSlot;
    public PlayerEntity player;
    private ItemStack cursorItem;
    public boolean dirty;

    public PlayerInventory(PlayerEntity playerEntity) {
        this.player = playerEntity;
    }

    public ItemStack getSelectedItem() {
        return this.isValidSlot(this.selectedSlot) ? this.items[this.selectedSlot] : null;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private boolean canCombineItems(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack != null
            && this.areItemsTheSame(itemStack, itemStack2)
            && itemStack.isStackable()
            && itemStack.size < itemStack.getMaxSize()
            && itemStack.size < this.getMaxStackSize();
    }

    private boolean areItemsTheSame(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem()
            && (!itemStack.hasCustomData() || itemStack.getMetadata() == itemStack2.getMetadata())
            && ItemStack.matchesNbt(itemStack, itemStack2);
    }

    public int getEmptySlot() {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] == null) {
                return i;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void selectSlot(ItemStack itemStack, boolean bl) {
        int i = this.getSlot(itemStack);
        if (this.isValidSlot(i)) {
            this.selectedSlot = i;
        } else {
            if (this.isValidSlot(i) || i != -1) {
                this.selectedSlot = this.getSwappableHotbarSlot();
                ItemStack itemStack2 = this.items[this.selectedSlot];
                this.items[this.selectedSlot] = this.items[i];
                this.items[i] = itemStack2;
            } else if (bl) {
                this.selectedSlot = this.getSwappableHotbarSlot();
                if (this.items[this.selectedSlot] != null) {
                    int j = this.getEmptySlot();
                    if (j != -1) {
                        this.items[j] = this.items[this.selectedSlot];
                    }
                }

                this.items[this.selectedSlot] = itemStack;
            }
        }
    }

    private boolean isValidSlot(int i) {
        return i >= 0 && i < 9;
    }

    public int removeAll(Item item, int i, int j, NbtCompound nbtCompound) {
        int k = 0;

        for (int l = 0; l < this.getSize(); l++) {
            ItemStack itemStack = this.getItem(l);
            if (itemStack != null
                && (item == null || itemStack.getItem() == item)
                && (i <= -1 || itemStack.getMetadata() == i)
                && (nbtCompound == null || NbtUtils.matches(nbtCompound, itemStack.getNbt(), true))) {
                int m = j <= 0 ? itemStack.size : Math.min(j - k, itemStack.size);
                k += m;
                if (j != 0) {
                    itemStack.size -= m;
                    if (itemStack.size == 0) {
                        this.setItem(l, null);
                    }

                    if (j > 0 && k >= j) {
                        return k;
                    }
                }
            }
        }

        if (this.cursorItem != null) {
            if (item != null && this.cursorItem.getItem() != item) {
                return k;
            }

            if (i > -1 && this.cursorItem.getMetadata() != i) {
                return k;
            }

            if (nbtCompound != null && !NbtUtils.matches(nbtCompound, this.cursorItem.getNbt(), true)) {
                return k;
            }

            int n = j <= 0 ? this.cursorItem.size : Math.min(j - k, this.cursorItem.size);
            k += n;
            if (j != 0) {
                this.cursorItem.size -= n;
                if (this.cursorItem.size == 0) {
                    this.cursorItem = null;
                }

                if (j > 0 && k >= j) {
                    return k;
                }
            }
        }

        return k;
    }

    @Environment(EnvType.CLIENT)
    private int getSlot(ItemStack itemStack) {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null && this.areItemsTheSame(itemStack, this.items[i])) {
                return i;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    private int getSwappableHotbarSlot() {
        for (int i = 0; i < 9; i++) {
            int j = (this.selectedSlot + i) % 9;
            if (this.items[j] == null) {
                return j;
            }
        }

        for (int k = 0; k < 9; k++) {
            int l = (this.selectedSlot + k) % 9;
            if (!this.items[l].hasEnchantments()) {
                return l;
            }
        }

        return this.selectedSlot;
    }

    @Environment(EnvType.CLIENT)
    public void scrollInHotbar(int i) {
        if (i > 0) {
            i = 1;
        }

        if (i < 0) {
            i = -1;
        }

        this.selectedSlot -= i;

        while (this.selectedSlot < 0) {
            this.selectedSlot += 9;
        }

        while (this.selectedSlot >= 9) {
            this.selectedSlot -= 9;
        }
    }

    private int addItemStack(ItemStack itemStack) {
        Item item = itemStack.getItem();
        int i = itemStack.size;
        int j = this.getSlotWithSpace(itemStack);
        if (j == -1) {
            j = this.getEmptySlot();
        }

        if (j == -1) {
            return i;
        }

        ItemStack itemStack2 = this.getItem(j);
        if (itemStack2 == null) {
            itemStack2 = new ItemStack(item, 0, itemStack.getMetadata());
            if (itemStack.hasNbt()) {
                itemStack2.setNbt((NbtCompound)itemStack.getNbt().copy());
            }

            this.setItem(j, itemStack2);
        }

        int k = i;
        if (k > itemStack2.getMaxSize() - itemStack2.size) {
            k = itemStack2.getMaxSize() - itemStack2.size;
        }

        if (k > this.getMaxStackSize() - itemStack2.size) {
            k = this.getMaxStackSize() - itemStack2.size;
        }

        if (k == 0) {
            return i;
        }

        i -= k;
        itemStack2.size += k;
        itemStack2.popAnimationTime = 5;
        return i;
    }

    private int getSlotWithSpace(ItemStack itemStack) {
        if (this.canCombineItems(this.getItem(this.selectedSlot), itemStack)) {
            return this.selectedSlot;
        }

        if (this.canCombineItems(this.getItem(40), itemStack)) {
            return 40;
        }

        for (int i = 0; i < this.items.length; i++) {
            if (this.canCombineItems(this.items[i], itemStack)) {
                return i;
            }
        }

        return -1;
    }

    public void tick() {
        for (int i = 0; i < this.compartments.length; i++) {
            ItemStack[] itemStacks = this.compartments[i];

            for (int j = 0; j < itemStacks.length; j++) {
                if (itemStacks[j] != null) {
                    itemStacks[j].tick(this.player.world, this.player, j, this.selectedSlot == j);
                }
            }
        }
    }

    public boolean addItem(final ItemStack itemStack) {
        if (itemStack != null && itemStack.size != 0 && itemStack.getItem() != null) {
            try {
                if (itemStack.isDamaged()) {
                    int j = this.getEmptySlot();
                    if (j >= 0) {
                        this.items[j] = ItemStack.copyOf(itemStack);
                        this.items[j].popAnimationTime = 5;
                        itemStack.size = 0;
                        return true;
                    } else if (this.player.abilities.creativeMode) {
                        itemStack.size = 0;
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int i;
                    do {
                        i = itemStack.size;
                        itemStack.size = this.addItemStack(itemStack);
                    } while (itemStack.size > 0 && itemStack.size < i);

                    if (itemStack.size == i && this.player.abilities.creativeMode) {
                        itemStack.size = 0;
                        return true;
                    } else {
                        return itemStack.size < i;
                    }
                }
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Adding item to inventory");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being added");
                crashReportCategory.add("Item ID", Item.getId(itemStack.getItem()));
                crashReportCategory.add("Item data", itemStack.getMetadata());
                crashReportCategory.add("Item name", new Callable<String>() {
                    public String call() throws Exception {
                        return itemStack.getHoverName();
                    }
                });
                throw new CrashException(crashReport);
            }
        } else {
            return false;
        }
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        ItemStack[] itemStacks = null;

        for (ItemStack[] itemStacks3 : this.compartments) {
            if (i < itemStacks3.length) {
                itemStacks = itemStacks3;
                break;
            }

            i -= itemStacks3.length;
        }

        if (itemStacks == null || itemStacks[i] == null) {
            return null;
        }

        if (itemStacks[i].size <= j) {
            ItemStack itemStack = itemStacks[i];
            itemStacks[i] = null;
            return itemStack;
        }

        ItemStack itemStack2 = itemStacks[i].split(j);
        if (itemStacks[i].size == 0) {
            itemStacks[i] = null;
        }

        return itemStack2;
    }

    public void removeItem(ItemStack itemStack) {
        for (ItemStack[] itemStacks2 : this.compartments) {
            for (int k = 0; k < itemStacks2.length; k++) {
                if (itemStacks2[k] == itemStack) {
                    itemStacks2[k] = null;
                    break;
                }
            }
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        ItemStack[] itemStacks = null;

        for (ItemStack[] itemStacks3 : this.compartments) {
            if (i < itemStacks3.length) {
                itemStacks = itemStacks3;
                break;
            }

            i -= itemStacks3.length;
        }

        if (itemStacks != null && itemStacks[i] != null) {
            ItemStack itemStack = itemStacks[i];
            itemStacks[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        ItemStack[] itemStacks = null;

        for (ItemStack[] itemStacks3 : this.compartments) {
            if (i < itemStacks3.length) {
                itemStacks = itemStacks3;
                break;
            }

            i -= itemStacks3.length;
        }

        if (itemStacks != null) {
            itemStacks[i] = itemStack;
        }
    }

    public float getMiningSpeed(BlockState blockState) {
        float f = 1.0F;
        if (this.items[this.selectedSlot] != null) {
            f *= this.items[this.selectedSlot].getMiningSpeed(blockState);
        }

        return f;
    }

    public NbtList writeNbt(NbtList nbtList) {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Slot", (byte)i);
                this.items[i].writeNbt(nbtCompound);
                nbtList.addElement(nbtCompound);
            }
        }

        for (int j = 0; j < this.armor.length; j++) {
            if (this.armor[j] != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)(j + 100));
                this.armor[j].writeNbt(nbtCompound2);
                nbtList.addElement(nbtCompound2);
            }
        }

        for (int k = 0; k < this.offhand.length; k++) {
            if (this.offhand[k] != null) {
                NbtCompound nbtCompound3 = new NbtCompound();
                nbtCompound3.putByte("Slot", (byte)(k + 150));
                this.offhand[k].writeNbt(nbtCompound3);
                nbtList.addElement(nbtCompound3);
            }
        }

        return nbtList;
    }

    public void readNbt(NbtList nbtList) {
        Arrays.fill(this.items, null);
        Arrays.fill(this.armor, null);
        Arrays.fill(this.offhand, null);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            int j = nbtCompound.getByte("Slot") & 255;
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound);
            if (itemStack != null) {
                if (j >= 0 && j < this.items.length) {
                    this.items[j] = itemStack;
                } else if (j >= 100 && j < this.armor.length + 100) {
                    this.armor[j - 100] = itemStack;
                } else if (j >= 150 && j < this.offhand.length + 150) {
                    this.offhand[j - 150] = itemStack;
                }
            }
        }
    }

    @Override
    public int getSize() {
        return this.items.length + this.armor.length + this.offhand.length;
    }

    @Override
    public ItemStack getItem(int i) {
        ItemStack[] itemStacks = null;

        for (ItemStack[] itemStacks3 : this.compartments) {
            if (i < itemStacks3.length) {
                itemStacks = itemStacks3;
                break;
            }

            i -= itemStacks3.length;
        }

        return itemStacks == null ? null : itemStacks[i];
    }

    @Override
    public String getName() {
        return "container.inventory";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean canMineBlock(Block block) {
        if (block.defaultState().getMaterial().isToolNotRequired()) {
            return true;
        }

        ItemStack itemStack = this.getItem(this.selectedSlot);
        return itemStack != null ? itemStack.canMineBlock(block) : false;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getArmor(int i) {
        return this.armor[i];
    }

    public void damageArmor(float f) {
        f /= 4.0F;
        if (f < 1.0F) {
            f = 1.0F;
        }

        for (int i = 0; i < this.armor.length; i++) {
            if (this.armor[i] != null && this.armor[i].getItem() instanceof ArmorItem) {
                this.armor[i].takeDamageAndBreak((int)f, this.player);
                if (this.armor[i].size == 0) {
                    this.armor[i] = null;
                }
            }
        }
    }

    public void dropAll() {
        for (ItemStack[] itemStacks2 : this.compartments) {
            for (int k = 0; k < itemStacks2.length; k++) {
                if (itemStacks2[k] != null) {
                    this.player.dropItem(itemStacks2[k], true, false);
                    itemStacks2[k] = null;
                }
            }
        }
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    public void setCursorItem(ItemStack itemStack) {
        this.cursorItem = itemStack;
    }

    public ItemStack getCursorItem() {
        return this.cursorItem;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.player.removed ? false : !(playerEntity.squaredDistanceTo(this.player) > 64.0);
    }

    public boolean contains(ItemStack itemStack) {
        for (ItemStack[] itemStacks2 : this.compartments) {
            for (int k = 0; k < itemStacks2.length; k++) {
                if (itemStacks2[k] != null && itemStacks2[k].matchesItem(itemStack)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    public void copy(PlayerInventory playerInventory) {
        for (int i = 0; i < this.getSize(); i++) {
            this.setItem(i, playerInventory.getItem(i));
        }

        this.selectedSlot = playerInventory.selectedSlot;
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (ItemStack[] itemStacks2 : this.compartments) {
            for (int k = 0; k < itemStacks2.length; k++) {
                itemStacks2[k] = null;
            }
        }
    }
}


package net.minecraft.entity.living.player;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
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
    public ItemStack[] items = new ItemStack[36];
    public ItemStack[] armor = new ItemStack[4];
    public int selectedSlot;
    public PlayerEntity player;
    private ItemStack cursorItem;
    public boolean dirty;

    public PlayerInventory(PlayerEntity playerEntity) {
        this.player = playerEntity;
    }

    public ItemStack getSelectedItem() {
        return this.selectedSlot < 9 && this.selectedSlot >= 0 ? this.items[this.selectedSlot] : null;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private int getSlot(Item item) {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null && this.items[i].getItem() == item) {
                return i;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    private int getSlot(Item item, int i) {
        for (int j = 0; j < this.items.length; j++) {
            if (this.items[j] != null && this.items[j].getItem() == item && this.items[j].getMetadata() == i) {
                return j;
            }
        }

        return -1;
    }

    private int getSlotWithSpace(ItemStack itemStack) {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null
                && this.items[i].getItem() == itemStack.getItem()
                && this.items[i].isStackable()
                && this.items[i].size < this.items[i].getMaxSize()
                && this.items[i].size < this.getMaxStackSize()
                && (!this.items[i].hasCustomData() || this.items[i].getMetadata() == itemStack.getMetadata())
                && ItemStack.matchesNbt(this.items[i], itemStack)) {
                return i;
            }
        }

        return -1;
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
    public void selectSlot(Item item, int i, boolean bl, boolean bl2) {
        ItemStack itemStack = this.getSelectedItem();
        int j = bl ? this.getSlot(item, i) : this.getSlot(item);
        if (j >= 0 && j < 9) {
            this.selectedSlot = j;
        } else if (bl2 && item != null) {
            int k = this.getEmptySlot();
            if (k >= 0 && k < 9) {
                this.selectedSlot = k;
            }

            if (itemStack == null || !itemStack.isEnchantable() || this.getSlot(itemStack.getItem(), itemStack.getDamage()) != this.selectedSlot) {
                int l = this.getSlot(item, i);
                int m;
                if (l >= 0) {
                    m = this.items[l].size;
                    this.items[l] = this.items[this.selectedSlot];
                } else {
                    m = 1;
                }

                this.items[this.selectedSlot] = new ItemStack(item, m, i);
            }
        }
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

    public int removeAll(Item item, int i, int j, NbtCompound nbtCompound) {
        int k = 0;

        for (int l = 0; l < this.items.length; l++) {
            ItemStack itemStack = this.items[l];
            if (itemStack != null
                && (item == null || itemStack.getItem() == item)
                && (i <= -1 || itemStack.getMetadata() == i)
                && (nbtCompound == null || NbtUtils.matches(nbtCompound, itemStack.getNbt(), true))) {
                int m = j <= 0 ? itemStack.size : Math.min(j - k, itemStack.size);
                k += m;
                if (j != 0) {
                    this.items[l].size -= m;
                    if (this.items[l].size == 0) {
                        this.items[l] = null;
                    }

                    if (j > 0 && k >= j) {
                        return k;
                    }
                }
            }
        }

        for (int n = 0; n < this.armor.length; n++) {
            ItemStack itemStack2 = this.armor[n];
            if (itemStack2 != null
                && (item == null || itemStack2.getItem() == item)
                && (i <= -1 || itemStack2.getMetadata() == i)
                && (nbtCompound == null || NbtUtils.matches(nbtCompound, itemStack2.getNbt(), false))) {
                int o = j <= 0 ? itemStack2.size : Math.min(j - k, itemStack2.size);
                k += o;
                if (j != 0) {
                    this.armor[n].size -= o;
                    if (this.armor[n].size == 0) {
                        this.armor[n] = null;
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

            if (nbtCompound != null && !NbtUtils.matches(nbtCompound, this.cursorItem.getNbt(), false)) {
                return k;
            }

            int p = j <= 0 ? this.cursorItem.size : Math.min(j - k, this.cursorItem.size);
            k += p;
            if (j != 0) {
                this.cursorItem.size -= p;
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

    private int addItemStack(ItemStack itemStack) {
        Item item = itemStack.getItem();
        int i = itemStack.size;
        int j = this.getSlotWithSpace(itemStack);
        if (j < 0) {
            j = this.getEmptySlot();
        }

        if (j < 0) {
            return i;
        }

        if (this.items[j] == null) {
            this.items[j] = new ItemStack(item, 0, itemStack.getMetadata());
            if (itemStack.hasNbt()) {
                this.items[j].setNbt((NbtCompound)itemStack.getNbt().copy());
            }
        }

        int k = i;
        if (k > this.items[j].getMaxSize() - this.items[j].size) {
            k = this.items[j].getMaxSize() - this.items[j].size;
        }

        if (k > this.getMaxStackSize() - this.items[j].size) {
            k = this.getMaxStackSize() - this.items[j].size;
        }

        if (k == 0) {
            return i;
        }

        i -= k;
        this.items[j].size += k;
        this.items[j].popAnimationTime = 5;
        return i;
    }

    public void tick() {
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null) {
                this.items[i].tick(this.player.world, this.player, i, this.selectedSlot == i);
            }
        }
    }

    public boolean removeOne(Item item) {
        int i = this.getSlot(item);
        if (i < 0) {
            return false;
        }

        if (--this.items[i].size <= 0) {
            this.items[i] = null;
        }

        return true;
    }

    public boolean contains(Item item) {
        int i = this.getSlot(item);
        return i >= 0;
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
        ItemStack[] itemStacks = this.items;
        if (i >= this.items.length) {
            itemStacks = this.armor;
            i -= this.items.length;
        }

        if (itemStacks[i] != null) {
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
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        ItemStack[] itemStacks = this.items;
        if (i >= this.items.length) {
            itemStacks = this.armor;
            i -= this.items.length;
        }

        if (itemStacks[i] != null) {
            ItemStack itemStack = itemStacks[i];
            itemStacks[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        ItemStack[] itemStacks = this.items;
        if (i >= itemStacks.length) {
            i -= itemStacks.length;
            itemStacks = this.armor;
        }

        itemStacks[i] = itemStack;
    }

    public float getMiningSpeed(Block block) {
        float f = 1.0F;
        if (this.items[this.selectedSlot] != null) {
            f *= this.items[this.selectedSlot].getMiningSpeed(block);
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

        return nbtList;
    }

    public void readNbt(NbtList nbtList) {
        this.items = new ItemStack[36];
        this.armor = new ItemStack[4];

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            int j = nbtCompound.getByte("Slot") & 255;
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound);
            if (itemStack != null) {
                if (j >= 0 && j < this.items.length) {
                    this.items[j] = itemStack;
                }

                if (j >= 100 && j < this.armor.length + 100) {
                    this.armor[j - 100] = itemStack;
                }
            }
        }
    }

    @Override
    public int getSize() {
        return this.items.length + 4;
    }

    @Override
    public ItemStack getItem(int i) {
        ItemStack[] itemStacks = this.items;
        if (i >= itemStacks.length) {
            i -= itemStacks.length;
            itemStacks = this.armor;
        }

        return itemStacks[i];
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
        if (block.getMaterial().isToolNotRequired()) {
            return true;
        }

        ItemStack itemStack = this.getItem(this.selectedSlot);
        return itemStack != null ? itemStack.canMineBlock(block) : false;
    }

    public ItemStack getArmor(int i) {
        return this.armor[i];
    }

    public int getArmorProtection() {
        int i = 0;

        for (int j = 0; j < this.armor.length; j++) {
            if (this.armor[j] != null && this.armor[j].getItem() instanceof ArmorItem) {
                int k = ((ArmorItem)this.armor[j].getItem()).protection;
                i += k;
            }
        }

        return i;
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
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null) {
                this.player.dropItem(this.items[i], true, false);
                this.items[i] = null;
            }
        }

        for (int j = 0; j < this.armor.length; j++) {
            if (this.armor[j] != null) {
                this.player.dropItem(this.armor[j], true, false);
                this.armor[j] = null;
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
        for (int i = 0; i < this.armor.length; i++) {
            if (this.armor[i] != null && this.armor[i].matchesItem(itemStack)) {
                return true;
            }
        }

        for (int j = 0; j < this.items.length; j++) {
            if (this.items[j] != null && this.items[j].matchesItem(itemStack)) {
                return true;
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
        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = ItemStack.copyOf(playerInventory.items[i]);
        }

        for (int j = 0; j < this.armor.length; j++) {
            this.armor[j] = ItemStack.copyOf(playerInventory.armor[j]);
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
        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = null;
        }

        for (int j = 0; j < this.armor.length; j++) {
            this.armor[j] = null;
        }
    }
}


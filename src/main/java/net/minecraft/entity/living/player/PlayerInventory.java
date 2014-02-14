package net.minecraft.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.command.TestForBlockCommand;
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
    @Environment(EnvType.CLIENT)
    private ItemStack prevSelectedItem;
    public PlayerEntity player;
    private ItemStack cursorItem;
    public boolean dirty;

    public PlayerInventory(PlayerEntity var1) {
        this.player = var1;
    }

    public ItemStack getSelectedItem() {
        return this.selectedSlot < 9 && this.selectedSlot >= 0 ? this.items[this.selectedSlot] : null;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private int getSlot(Item var1) {
        for (int var2 = 0; var2 < this.items.length; var2++) {
            if (this.items[var2] != null && this.items[var2].getItem() == var1) {
                return var2;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    private int getSlot(Item var1, int var2) {
        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null && this.items[var3].getItem() == var1 && this.items[var3].getMetadata() == var2) {
                return var3;
            }
        }

        return -1;
    }

    private int getSlotWithSpace(ItemStack var1) {
        for (int var2 = 0; var2 < this.items.length; var2++) {
            if (this.items[var2] != null
                && this.items[var2].getItem() == var1.getItem()
                && this.items[var2].isStackable()
                && this.items[var2].size < this.items[var2].getMaxSize()
                && this.items[var2].size < this.getMaxStackSize()
                && (!this.items[var2].hasCustomData() || this.items[var2].getMetadata() == var1.getMetadata())
                && ItemStack.matchesNbt(this.items[var2], var1)) {
                return var2;
            }
        }

        return -1;
    }

    public int getEmptySlot() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            if (this.items[var1] == null) {
                return var1;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void selectSlot(Item var1, int var2, boolean var3, boolean var4) {
        int var5 = -1;
        this.prevSelectedItem = this.getSelectedItem();
        if (var3) {
            var5 = this.getSlot(var1, var2);
        } else {
            var5 = this.getSlot(var1);
        }

        if (var5 >= 0 && var5 < 9) {
            this.selectedSlot = var5;
        } else {
            if (var4 && var1 != null) {
                int var6 = this.getEmptySlot();
                if (var6 >= 0 && var6 < 9) {
                    this.selectedSlot = var6;
                }

                this.creativePickItem(var1, var2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void scrollInHotbar(int var1) {
        if (var1 > 0) {
            var1 = 1;
        }

        if (var1 < 0) {
            var1 = -1;
        }

        this.selectedSlot -= var1;

        while (this.selectedSlot < 0) {
            this.selectedSlot += 9;
        }

        while (this.selectedSlot >= 9) {
            this.selectedSlot -= 9;
        }
    }

    public int removeAll(Item var1, int var2, int var3, NbtCompound var4) {
        int var5 = 0;

        for (int var6 = 0; var6 < this.items.length; var6++) {
            ItemStack var7 = this.items[var6];
            if (var7 != null
                && (var1 == null || var7.getItem() == var1)
                && (var2 <= -1 || var7.getMetadata() == var2)
                && (var4 == null || TestForBlockCommand.matchesNbt(var4, var7.getNbt(), true))) {
                int var8 = var3 <= 0 ? var7.size : Math.min(var3 - var5, var7.size);
                var5 += var8;
                if (var3 != 0) {
                    this.items[var6].size -= var8;
                    if (this.items[var6].size == 0) {
                        this.items[var6] = null;
                    }

                    if (var3 > 0 && var5 >= var3) {
                        return var5;
                    }
                }
            }
        }

        for (int var9 = 0; var9 < this.armor.length; var9++) {
            ItemStack var11 = this.armor[var9];
            if (var11 != null
                && (var1 == null || var11.getItem() == var1)
                && (var2 <= -1 || var11.getMetadata() == var2)
                && (var4 == null || TestForBlockCommand.matchesNbt(var4, var11.getNbt(), false))) {
                int var12 = var3 <= 0 ? var11.size : Math.min(var3 - var5, var11.size);
                var5 += var12;
                if (var3 != 0) {
                    this.armor[var9].size -= var12;
                    if (this.armor[var9].size == 0) {
                        this.armor[var9] = null;
                    }

                    if (var3 > 0 && var5 >= var3) {
                        return var5;
                    }
                }
            }
        }

        if (this.cursorItem != null) {
            if (var1 != null && this.cursorItem.getItem() != var1) {
                return var5;
            }

            if (var2 > -1 && this.cursorItem.getMetadata() != var2) {
                return var5;
            }

            if (var4 != null && !TestForBlockCommand.matchesNbt(var4, this.cursorItem.getNbt(), false)) {
                return var5;
            }

            int var10 = var3 <= 0 ? this.cursorItem.size : Math.min(var3 - var5, this.cursorItem.size);
            var5 += var10;
            if (var3 != 0) {
                this.cursorItem.size -= var10;
                if (this.cursorItem.size == 0) {
                    this.cursorItem = null;
                }

                if (var3 > 0 && var5 >= var3) {
                    return var5;
                }
            }
        }

        return var5;
    }

    private int addItemStack(ItemStack var1) {
        Item var2 = var1.getItem();
        int var3 = var1.size;
        if (var1.getMaxSize() == 1) {
            int var7 = this.getEmptySlot();
            if (var7 < 0) {
                return var3;
            }

            if (this.items[var7] == null) {
                this.items[var7] = ItemStack.copyOf(var1);
            }

            return 0;
        } else {
            int var4 = this.getSlotWithSpace(var1);
            if (var4 < 0) {
                var4 = this.getEmptySlot();
            }

            if (var4 < 0) {
                return var3;
            }

            if (this.items[var4] == null) {
                this.items[var4] = new ItemStack(var2, 0, var1.getMetadata());
                if (var1.hasNbt()) {
                    this.items[var4].setNbt((NbtCompound)var1.getNbt().copy());
                }
            }

            int var5 = var3;
            if (var5 > this.items[var4].getMaxSize() - this.items[var4].size) {
                var5 = this.items[var4].getMaxSize() - this.items[var4].size;
            }

            if (var5 > this.getMaxStackSize() - this.items[var4].size) {
                var5 = this.getMaxStackSize() - this.items[var4].size;
            }

            if (var5 == 0) {
                return var3;
            }

            var3 -= var5;
            this.items[var4].size += var5;
            this.items[var4].popAnimationTime = 5;
            return var3;
        }
    }

    @Environment(EnvType.CLIENT)
    public void creativePickItem(Item var1, int var2) {
        if (var1 != null) {
            if (this.prevSelectedItem != null
                && this.prevSelectedItem.isEnchantable()
                && this.getSlot(this.prevSelectedItem.getItem(), this.prevSelectedItem.getDamage()) == this.selectedSlot) {
                return;
            }

            int var3 = this.getSlot(var1, var2);
            if (var3 >= 0) {
                int var4 = this.items[var3].size;
                this.items[var3] = this.items[this.selectedSlot];
                this.items[this.selectedSlot] = new ItemStack(var1, var4, var2);
            } else {
                this.items[this.selectedSlot] = new ItemStack(var1, 1, var2);
            }
        }
    }

    public void tick() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            if (this.items[var1] != null) {
                this.items[var1].tick(this.player.world, this.player, var1, this.selectedSlot == var1);
            }
        }
    }

    public boolean removeOne(Item var1) {
        int var2 = this.getSlot(var1);
        if (var2 < 0) {
            return false;
        }

        if (--this.items[var2].size <= 0) {
            this.items[var2] = null;
        }

        return true;
    }

    public boolean contains(Item var1) {
        int var2 = this.getSlot(var1);
        return var2 >= 0;
    }

    public boolean addItem(ItemStack var1) {
        if (var1 != null && var1.size != 0 && var1.getItem() != null) {
            try {
                if (var1.isDamaged()) {
                    int var6 = this.getEmptySlot();
                    if (var6 >= 0) {
                        this.items[var6] = ItemStack.copyOf(var1);
                        this.items[var6].popAnimationTime = 5;
                        var1.size = 0;
                        return true;
                    } else if (this.player.abilities.creativeMode) {
                        var1.size = 0;
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int var2;
                    do {
                        var2 = var1.size;
                        var1.size = this.addItemStack(var1);
                    } while (var1.size > 0 && var1.size < var2);

                    if (var1.size == var2 && this.player.abilities.creativeMode) {
                        var1.size = 0;
                        return true;
                    } else {
                        return var1.size < var2;
                    }
                }
            } catch (Throwable var5) {
                CrashReport var3 = CrashReport.of(var5, "Adding item to inventory");
                CrashReportCategory var4 = var3.addCategory("Item being added");
                var4.add("Item ID", Item.getId(var1.getItem()));
                var4.add("Item data", var1.getMetadata());
                var4.add("Item name", new PlayerInventory__35042002(this, var1));
                throw new CrashException(var3);
            }
        } else {
            return false;
        }
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        ItemStack[] var3 = this.items;
        if (var1 >= this.items.length) {
            var3 = this.armor;
            var1 -= this.items.length;
        }

        if (var3[var1] != null) {
            if (var3[var1].size <= var2) {
                ItemStack var5 = var3[var1];
                var3[var1] = null;
                return var5;
            }

            ItemStack var4 = var3[var1].split(var2);
            if (var3[var1].size == 0) {
                var3[var1] = null;
            }

            return var4;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        ItemStack[] var2 = this.items;
        if (var1 >= this.items.length) {
            var2 = this.armor;
            var1 -= this.items.length;
        }

        if (var2[var1] != null) {
            ItemStack var3 = var2[var1];
            var2[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        ItemStack[] var3 = this.items;
        if (var1 >= var3.length) {
            var1 -= var3.length;
            var3 = this.armor;
        }

        var3[var1] = var2;
    }

    public float getMiningSpeed(Block var1) {
        float var2 = 1.0F;
        if (this.items[this.selectedSlot] != null) {
            var2 *= this.items[this.selectedSlot].getMiningSpeed(var1);
        }

        return var2;
    }

    public NbtList writeNbt(NbtList var1) {
        for (int var2 = 0; var2 < this.items.length; var2++) {
            if (this.items[var2] != null) {
                NbtCompound var3 = new NbtCompound();
                var3.putByte("Slot", (byte)var2);
                this.items[var2].writeNbt(var3);
                var1.addElement(var3);
            }
        }

        for (int var4 = 0; var4 < this.armor.length; var4++) {
            if (this.armor[var4] != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putByte("Slot", (byte)(var4 + 100));
                this.armor[var4].writeNbt(var5);
                var1.addElement(var5);
            }
        }

        return var1;
    }

    public void readNbt(NbtList var1) {
        this.items = new ItemStack[36];
        this.armor = new ItemStack[4];

        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            int var4 = var3.getByte("Slot") & 255;
            ItemStack var5 = ItemStack.fromNbt(var3);
            if (var5 != null) {
                if (var4 >= 0 && var4 < this.items.length) {
                    this.items[var4] = var5;
                }

                if (var4 >= 100 && var4 < this.armor.length + 100) {
                    this.armor[var4 - 100] = var5;
                }
            }
        }
    }

    @Override
    public int getSize() {
        return this.items.length + 4;
    }

    @Override
    public ItemStack getItem(int var1) {
        ItemStack[] var2 = this.items;
        if (var1 >= var2.length) {
            var1 -= var2.length;
            var2 = this.armor;
        }

        return var2[var1];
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

    public boolean canMineBlock(Block var1) {
        if (var1.getMaterial().isToolNotRequired()) {
            return true;
        }

        ItemStack var2 = this.getItem(this.selectedSlot);
        return var2 != null ? var2.canMineBlock(var1) : false;
    }

    public ItemStack getArmor(int var1) {
        return this.armor[var1];
    }

    public int getArmorProtection() {
        int var1 = 0;

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null && this.armor[var2].getItem() instanceof ArmorItem) {
                int var3 = ((ArmorItem)this.armor[var2].getItem()).protection;
                var1 += var3;
            }
        }

        return var1;
    }

    public void damageArmor(float var1) {
        var1 /= 4.0F;
        if (var1 < 1.0F) {
            var1 = 1.0F;
        }

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null && this.armor[var2].getItem() instanceof ArmorItem) {
                this.armor[var2].takeDamageAndBreak((int)var1, this.player);
                if (this.armor[var2].size == 0) {
                    this.armor[var2] = null;
                }
            }
        }
    }

    public void dropAll() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            if (this.items[var1] != null) {
                this.player.dropItem(this.items[var1], true, false);
                this.items[var1] = null;
            }
        }

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null) {
                this.player.dropItem(this.armor[var2], true, false);
                this.armor[var2] = null;
            }
        }
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    public void setCursorItem(ItemStack var1) {
        this.cursorItem = var1;
    }

    public ItemStack getCursorItem() {
        return this.cursorItem;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.player.removed ? false : !(var1.squaredDistanceTo(this.player) > 64.0);
    }

    public boolean contains(ItemStack var1) {
        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null && this.armor[var2].matchesItem(var1)) {
                return true;
            }
        }

        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null && this.items[var3].matchesItem(var1)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    public void copy(PlayerInventory var1) {
        for (int var2 = 0; var2 < this.items.length; var2++) {
            this.items[var2] = ItemStack.copyOf(var1.items[var2]);
        }

        for (int var3 = 0; var3 < this.armor.length; var3++) {
            this.armor[var3] = ItemStack.copyOf(var1.armor[var3]);
        }

        this.selectedSlot = var1.selectedSlot;
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            this.armor[var2] = null;
        }
    }
}


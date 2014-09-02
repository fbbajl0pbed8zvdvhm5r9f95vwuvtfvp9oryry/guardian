package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4547;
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
import net.minecraft.util.crash.CrashReportSection;

public class PlayerInventory implements Inventory {
    public ItemStack[] main = new ItemStack[36];
    public ItemStack[] armor = new ItemStack[4];
    public int selectedSlot;
    public PlayerEntity player;
    private ItemStack cursorStack;
    public boolean dirty;

    public PlayerInventory(PlayerEntity var1) {
        this.player = var1;
    }

    public ItemStack getMainHandStack() {
        return this.selectedSlot < 9 && this.selectedSlot >= 0 ? this.main[this.selectedSlot] : null;
    }

    public static int getHotbarSize() {
        return 9;
    }

    private int getSlotWithItem(Item var1) {
        for (int var2 = 0; var2 < this.main.length; var2++) {
            if (this.main[var2] != null && this.main[var2].getItem() == var1) {
                return var2;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    private int getSlotWithItem(Item var1, int var2) {
        for (int var3 = 0; var3 < this.main.length; var3++) {
            if (this.main[var3] != null && this.main[var3].getItem() == var1 && this.main[var3].getData() == var2) {
                return var3;
            }
        }

        return -1;
    }

    private int getSlotWithItemStack(ItemStack var1) {
        for (int var2 = 0; var2 < this.main.length; var2++) {
            if (this.main[var2] != null
                && this.main[var2].getItem() == var1.getItem()
                && this.main[var2].isStackable()
                && this.main[var2].count < this.main[var2].getMaxCount()
                && this.main[var2].count < this.getInvMaxStackAmount()
                && (!this.main[var2].isUnbreakable() || this.main[var2].getData() == var1.getData())
                && ItemStack.equalsIgnoreDamage(this.main[var2], var1)) {
                return var2;
            }
        }

        return -1;
    }

    public int getEmptySlot() {
        for (int var1 = 0; var1 < this.main.length; var1++) {
            if (this.main[var1] == null) {
                return var1;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void addPickBlock(Item var1, int var2, boolean var3, boolean var4) {
        ItemStack var5 = this.getMainHandStack();
        int var6 = var3 ? this.getSlotWithItem(var1, var2) : this.getSlotWithItem(var1);
        if (var6 >= 0 && var6 < 9) {
            this.selectedSlot = var6;
        } else if (var4 && var1 != null) {
            int var7 = this.getEmptySlot();
            if (var7 >= 0 && var7 < 9) {
                this.selectedSlot = var7;
            }

            if (var5 == null || !var5.isEnchantable() || this.getSlotWithItem(var5.getItem(), var5.getDamage()) != this.selectedSlot) {
                int var8 = this.getSlotWithItem(var1, var2);
                int var9;
                if (var8 >= 0) {
                    var9 = this.main[var8].count;
                    this.main[var8] = this.main[this.selectedSlot];
                } else {
                    var9 = 1;
                }

                this.main[this.selectedSlot] = new ItemStack(var1, var9, var2);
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

    public int method_11232(Item var1, int var2, int var3, NbtCompound var4) {
        int var5 = 0;

        for (int var6 = 0; var6 < this.main.length; var6++) {
            ItemStack var7 = this.main[var6];
            if (var7 != null
                && (var1 == null || var7.getItem() == var1)
                && (var2 <= -1 || var7.getData() == var2)
                && (var4 == null || TestForBlockCommand.method_21830(var4, var7.getNbt(), true))) {
                int var8 = var3 <= 0 ? var7.count : Math.min(var3 - var5, var7.count);
                var5 += var8;
                if (var3 != 0) {
                    this.main[var6].count -= var8;
                    if (this.main[var6].count == 0) {
                        this.main[var6] = null;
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
                && (var2 <= -1 || var11.getData() == var2)
                && (var4 == null || TestForBlockCommand.method_21830(var4, var11.getNbt(), false))) {
                int var12 = var3 <= 0 ? var11.count : Math.min(var3 - var5, var11.count);
                var5 += var12;
                if (var3 != 0) {
                    this.armor[var9].count -= var12;
                    if (this.armor[var9].count == 0) {
                        this.armor[var9] = null;
                    }

                    if (var3 > 0 && var5 >= var3) {
                        return var5;
                    }
                }
            }
        }

        if (this.cursorStack != null) {
            if (var1 != null && this.cursorStack.getItem() != var1) {
                return var5;
            }

            if (var2 > -1 && this.cursorStack.getData() != var2) {
                return var5;
            }

            if (var4 != null && !TestForBlockCommand.method_21830(var4, this.cursorStack.getNbt(), false)) {
                return var5;
            }

            int var10 = var3 <= 0 ? this.cursorStack.count : Math.min(var3 - var5, this.cursorStack.count);
            var5 += var10;
            if (var3 != 0) {
                this.cursorStack.count -= var10;
                if (this.cursorStack.count == 0) {
                    this.cursorStack = null;
                }

                if (var3 > 0 && var5 >= var3) {
                    return var5;
                }
            }
        }

        return var5;
    }

    private int method_3140(ItemStack var1) {
        Item var2 = var1.getItem();
        int var3 = var1.count;
        int var4 = this.getSlotWithItemStack(var1);
        if (var4 < 0) {
            var4 = this.getEmptySlot();
        }

        if (var4 < 0) {
            return var3;
        }

        if (this.main[var4] == null) {
            this.main[var4] = new ItemStack(var2, 0, var1.getData());
            if (var1.hasNbt()) {
                this.main[var4].setNbt((NbtCompound)var1.getNbt().copy());
            }
        }

        int var5 = var3;
        if (var5 > this.main[var4].getMaxCount() - this.main[var4].count) {
            var5 = this.main[var4].getMaxCount() - this.main[var4].count;
        }

        if (var5 > this.getInvMaxStackAmount() - this.main[var4].count) {
            var5 = this.getInvMaxStackAmount() - this.main[var4].count;
        }

        if (var5 == 0) {
            return var3;
        }

        var3 -= var5;
        this.main[var4].count += var5;
        this.main[var4].pickupTick = 5;
        return var3;
    }

    public void updateItems() {
        for (int var1 = 0; var1 < this.main.length; var1++) {
            if (this.main[var1] != null) {
                this.main[var1].inventoryTick(this.player.world, this.player, var1, this.selectedSlot == var1);
            }
        }
    }

    public boolean useItem(Item var1) {
        int var2 = this.getSlotWithItem(var1);
        if (var2 < 0) {
            return false;
        }

        if (--this.main[var2].count <= 0) {
            this.main[var2] = null;
        }

        return true;
    }

    public boolean containsItem(Item var1) {
        int var2 = this.getSlotWithItem(var1);
        return var2 >= 0;
    }

    public boolean insertStack(ItemStack var1) {
        if (var1 != null && var1.count != 0 && var1.getItem() != null) {
            try {
                if (var1.isDamaged()) {
                    int var6 = this.getEmptySlot();
                    if (var6 >= 0) {
                        this.main[var6] = ItemStack.copyOf(var1);
                        this.main[var6].pickupTick = 5;
                        var1.count = 0;
                        return true;
                    } else if (this.player.abilities.creativeMode) {
                        var1.count = 0;
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int var2;
                    do {
                        var2 = var1.count;
                        var1.count = this.method_3140(var1);
                    } while (var1.count > 0 && var1.count < var2);

                    if (var1.count == var2 && this.player.abilities.creativeMode) {
                        var1.count = 0;
                        return true;
                    } else {
                        return var1.count < var2;
                    }
                }
            } catch (Throwable var5) {
                CrashReport var3 = CrashReport.create(var5, "Adding item to inventory");
                CrashReportSection var4 = var3.addElement("Item being added");
                var4.add("Item ID", Item.getRawId(var1.getItem()));
                var4.add("Item data", var1.getData());
                var4.add("Item name", new class_4547(this, var1));
                throw new CrashException(var3);
            }
        } else {
            return false;
        }
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        ItemStack[] var3 = this.main;
        if (var1 >= this.main.length) {
            var3 = this.armor;
            var1 -= this.main.length;
        }

        if (var3[var1] != null) {
            if (var3[var1].count <= var2) {
                ItemStack var5 = var3[var1];
                var3[var1] = null;
                return var5;
            }

            ItemStack var4 = var3[var1].split(var2);
            if (var3[var1].count == 0) {
                var3[var1] = null;
            }

            return var4;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        ItemStack[] var2 = this.main;
        if (var1 >= this.main.length) {
            var2 = this.armor;
            var1 -= this.main.length;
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
    public void setInvStack(int var1, ItemStack var2) {
        ItemStack[] var3 = this.main;
        if (var1 >= var3.length) {
            var1 -= var3.length;
            var3 = this.armor;
        }

        var3[var1] = var2;
    }

    public float getMiningSpeed(Block var1) {
        float var2 = 1.0F;
        if (this.main[this.selectedSlot] != null) {
            var2 *= this.main[this.selectedSlot].getMiningSpeedMultiplier(var1);
        }

        return var2;
    }

    public NbtList serialize(NbtList var1) {
        for (int var2 = 0; var2 < this.main.length; var2++) {
            if (this.main[var2] != null) {
                NbtCompound var3 = new NbtCompound();
                var3.putByte("Slot", (byte)var2);
                this.main[var2].toNbt(var3);
                var1.add(var3);
            }
        }

        for (int var4 = 0; var4 < this.armor.length; var4++) {
            if (this.armor[var4] != null) {
                NbtCompound var5 = new NbtCompound();
                var5.putByte("Slot", (byte)(var4 + 100));
                this.armor[var4].toNbt(var5);
                var1.add(var5);
            }
        }

        return var1;
    }

    public void deserialize(NbtList var1) {
        this.main = new ItemStack[36];
        this.armor = new ItemStack[4];

        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtCompound var3 = var1.getCompound(var2);
            int var4 = var3.getByte("Slot") & 255;
            ItemStack var5 = ItemStack.fromNbt(var3);
            if (var5 != null) {
                if (var4 >= 0 && var4 < this.main.length) {
                    this.main[var4] = var5;
                }

                if (var4 >= 100 && var4 < this.armor.length + 100) {
                    this.armor[var4 - 100] = var5;
                }
            }
        }
    }

    @Override
    public int getInvSize() {
        return this.main.length + 4;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        ItemStack[] var2 = this.main;
        if (var1 >= var2.length) {
            var1 -= var2.length;
            var2 = this.armor;
        }

        return var2[var1];
    }

    @Override
    public String getTranslationKey() {
        return "container.inventory";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    public boolean canToolBreak(Block var1) {
        if (var1.getMaterial().doesBlockMovement()) {
            return true;
        }

        ItemStack var2 = this.getInvStack(this.selectedSlot);
        return var2 != null ? var2.isEffectiveOn(var1) : false;
    }

    public ItemStack getArmor(int var1) {
        return this.armor[var1];
    }

    public int getArmorProtectionValue() {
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
                this.armor[var2].damage((int)var1, this.player);
                if (this.armor[var2].count == 0) {
                    this.armor[var2] = null;
                }
            }
        }
    }

    public void dropAll() {
        for (int var1 = 0; var1 < this.main.length; var1++) {
            if (this.main[var1] != null) {
                this.player.dropStack(this.main[var1], true, false);
                this.main[var1] = null;
            }
        }

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null) {
                this.player.dropStack(this.armor[var2], true, false);
                this.armor[var2] = null;
            }
        }
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    public void setCursorStack(ItemStack var1) {
        this.cursorStack = var1;
    }

    public ItemStack getCursorStack() {
        return this.cursorStack;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.player.removed ? false : !(var1.squaredDistanceTo(this.player) > 64.0);
    }

    public boolean contains(ItemStack var1) {
        for (int var2 = 0; var2 < this.armor.length; var2++) {
            if (this.armor[var2] != null && this.armor[var2].equalsIgnoreNbt(var1)) {
                return true;
            }
        }

        for (int var3 = 0; var3 < this.main.length; var3++) {
            if (this.main[var3] != null && this.main[var3].equalsIgnoreNbt(var1)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    public void copy(PlayerInventory var1) {
        for (int var2 = 0; var2 < this.main.length; var2++) {
            this.main[var2] = ItemStack.copyOf(var1.main[var2]);
        }

        for (int var3 = 0; var3 < this.armor.length; var3++) {
            this.armor[var3] = ItemStack.copyOf(var1.armor[var3]);
        }

        this.selectedSlot = var1.selectedSlot;
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.main.length; var1++) {
            this.main[var1] = null;
        }

        for (int var2 = 0; var2 < this.armor.length; var2++) {
            this.armor[var2] = null;
        }
    }
}


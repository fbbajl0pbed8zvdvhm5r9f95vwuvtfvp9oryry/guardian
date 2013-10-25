package net.minecraft.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class BrewingStandBlockEntity extends BlockEntity implements SidedInventory {
    private static final int[] inputs = new int[]{3};
    private static final int[] outputs = new int[]{0, 1, 2};
    private ItemStack[] stacks = new ItemStack[4];
    private int brewTime;
    private int field_515;
    private Item itemBrewing;
    private String customName;

    @Override
    public String getInvName() {
        return this.hasCustomName() ? this.customName : "container.brewing";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public int getInvSize() {
        return this.stacks.length;
    }

    @Override
    public void method_545() {
        if (this.brewTime > 0) {
            this.brewTime--;
            if (this.brewTime == 0) {
                this.brew();
                this.markDirty();
            } else if (!this.canBrew()) {
                this.brewTime = 0;
                this.markDirty();
            } else if (this.itemBrewing != this.stacks[3].getItem()) {
                this.brewTime = 0;
                this.markDirty();
            }
        } else if (this.canBrew()) {
            this.brewTime = 400;
            this.itemBrewing = this.stacks[3].getItem();
        }

        int var1 = this.method_507();
        if (var1 != this.field_515) {
            this.field_515 = var1;
            this.world.method_4718(this.x, this.y, this.z, var1, 2);
        }

        super.method_545();
    }

    public int getBrewTime() {
        return this.brewTime;
    }

    private boolean canBrew() {
        if (this.stacks[3] != null && this.stacks[3].count > 0) {
            ItemStack var1 = this.stacks[3];
            if (!var1.getItem().hasStatusEffectString(var1)) {
                return false;
            }

            boolean var2 = false;

            for (int var3 = 0; var3 < 3; var3++) {
                if (this.stacks[var3] != null && this.stacks[var3].getItem() == Items.POTION) {
                    int var4 = this.stacks[var3].getData();
                    int var5 = this.getBrewEffectData(var4, var1);
                    if (!PotionItem.isThrowable(var4) && PotionItem.isThrowable(var5)) {
                        var2 = true;
                        break;
                    }

                    List var6 = Items.POTION.getPotionEffects(var4);
                    List var7 = Items.POTION.getPotionEffects(var5);
                    if ((var4 <= 0 || var6 != var7) && (var6 == null || !var6.equals(var7) && var7 != null) && var4 != var5) {
                        var2 = true;
                        break;
                    }
                }
            }

            return var2;
        } else {
            return false;
        }
    }

    private void brew() {
        if (this.canBrew()) {
            ItemStack var1 = this.stacks[3];

            for (int var2 = 0; var2 < 3; var2++) {
                if (this.stacks[var2] != null && this.stacks[var2].getItem() == Items.POTION) {
                    int var3 = this.stacks[var2].getData();
                    int var4 = this.getBrewEffectData(var3, var1);
                    List var5 = Items.POTION.getPotionEffects(var3);
                    List var6 = Items.POTION.getPotionEffects(var4);
                    if (var3 > 0 && var5 == var6 || var5 != null && (var5.equals(var6) || var6 == null)) {
                        if (!PotionItem.isThrowable(var3) && PotionItem.isThrowable(var4)) {
                            this.stacks[var2].setDamage(var4);
                        }
                    } else if (var3 != var4) {
                        this.stacks[var2].setDamage(var4);
                    }
                }
            }

            if (var1.getItem().isFood()) {
                this.stacks[3] = new ItemStack(var1.getItem().getRecipeRemainder());
            } else {
                this.stacks[3].count--;
                if (this.stacks[3].count <= 0) {
                    this.stacks[3] = null;
                }
            }
        }
    }

    private int getBrewEffectData(int var1, ItemStack var2) {
        if (var2 == null) {
            return var1;
        } else {
            return var2.getItem().hasStatusEffectString(var2)
                ? StatusEffectStrings.getStatusEffectData(var1, var2.getItem().getStatusEffectString(var2))
                : var1;
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.stacks = new ItemStack[this.getInvSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.stacks.length) {
                this.stacks[var5] = ItemStack.fromNbt(var4);
            }
        }

        this.brewTime = var1.getShort("BrewTime");
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putShort("BrewTime", (short)this.brewTime);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.stacks.length; var3++) {
            if (this.stacks[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.stacks[var3].toNbt(var4);
                var2.add(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= 0 && var1 < this.stacks.length ? this.stacks[var1] : null;
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (var1 >= 0 && var1 < this.stacks.length) {
            ItemStack var3 = this.stacks[var1];
            this.stacks[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (var1 >= 0 && var1 < this.stacks.length) {
            ItemStack var2 = this.stacks[var1];
            this.stacks[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        if (var1 >= 0 && var1 < this.stacks.length) {
            this.stacks[var1] = var2;
        }
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return var1 == 3 ? var2.getItem().hasStatusEffectString(var2) : var2.getItem() == Items.POTION || var2.getItem() == Items.GLASS_BOTTLE;
    }

    @Environment(EnvType.CLIENT)
    public void method_506(int var1) {
        this.brewTime = var1;
    }

    public int method_507() {
        int var1 = 0;

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.stacks[var2] != null) {
                var1 |= 1 << var2;
            }
        }

        return var1;
    }

    @Override
    public int[] method_5355(int var1) {
        return var1 == 1 ? inputs : outputs;
    }

    @Override
    public boolean method_5353(int var1, ItemStack var2, int var3) {
        return this.isValidInvStack(var1, var2);
    }

    @Override
    public boolean method_5354(int var1, ItemStack var2, int var3) {
        return true;
    }
}


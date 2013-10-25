package net.minecraft.village;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class TradeOffer {
    private ItemStack stack1;
    private ItemStack stack2;
    private ItemStack result;
    private int uses;
    private int maxUses;

    public TradeOffer(NbtCompound var1) {
        this.readNbt(var1);
    }

    public TradeOffer(ItemStack var1, ItemStack var2, ItemStack var3) {
        this.stack1 = var1;
        this.stack2 = var2;
        this.result = var3;
        this.maxUses = 7;
    }

    public TradeOffer(ItemStack var1, ItemStack var2) {
        this(var1, null, var2);
    }

    public TradeOffer(ItemStack var1, Item var2) {
        this(var1, new ItemStack(var2));
    }

    public ItemStack getFirstStack() {
        return this.stack1;
    }

    public ItemStack getSecondStack() {
        return this.stack2;
    }

    public boolean hasSecondStack() {
        return this.stack2 != null;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public boolean method_6391(TradeOffer var1) {
        return this.stack1.getItem() == var1.stack1.getItem() && this.result.getItem() == var1.result.getItem()
            ? this.stack2 == null && var1.stack2 == null || this.stack2 != null && var1.stack2 != null && this.stack2.getItem() == var1.stack2.getItem()
            : false;
    }

    public boolean method_3551(TradeOffer var1) {
        return this.method_6391(var1) && (this.stack1.count < var1.stack1.count || this.stack2 != null && this.stack2.count < var1.stack2.count);
    }

    public void use() {
        this.uses++;
    }

    public void increaseSpecialPrice(int var1) {
        this.maxUses += var1;
    }

    public boolean isDisabled() {
        return this.uses >= this.maxUses;
    }

    @Environment(EnvType.CLIENT)
    public void clearUses() {
        this.uses = this.maxUses;
    }

    public void readNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("buy");
        this.stack1 = ItemStack.fromNbt(var2);
        NbtCompound var3 = var1.getCompound("sell");
        this.result = ItemStack.fromNbt(var3);
        if (var1.contains("buyB", 10)) {
            this.stack2 = ItemStack.fromNbt(var1.getCompound("buyB"));
        }

        if (var1.contains("uses", 99)) {
            this.uses = var1.getInt("uses");
        }

        if (var1.contains("maxUses", 99)) {
            this.maxUses = var1.getInt("maxUses");
        } else {
            this.maxUses = 7;
        }
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.put("buy", this.stack1.toNbt(new NbtCompound()));
        var1.put("sell", this.result.toNbt(new NbtCompound()));
        if (this.stack2 != null) {
            var1.put("buyB", this.stack2.toNbt(new NbtCompound()));
        }

        var1.putInt("uses", this.uses);
        var1.putInt("maxUses", this.maxUses);
        return var1;
    }
}


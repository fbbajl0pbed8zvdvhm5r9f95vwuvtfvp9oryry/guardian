package net.minecraft.world.village.trade;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class TradeOffer {
    private ItemStack primaryPayment;
    private ItemStack secondaryPayment;
    private ItemStack result;
    private int uses;
    private int maxUses;

    public TradeOffer(NbtCompound var1) {
        this.readNbt(var1);
    }

    public TradeOffer(ItemStack var1, ItemStack var2, ItemStack var3) {
        this.primaryPayment = var1;
        this.secondaryPayment = var2;
        this.result = var3;
        this.maxUses = 7;
    }

    public TradeOffer(ItemStack var1, ItemStack var2) {
        this(var1, null, var2);
    }

    public TradeOffer(ItemStack var1, Item var2) {
        this(var1, new ItemStack(var2));
    }

    public ItemStack getPrimaryPayment() {
        return this.primaryPayment;
    }

    public ItemStack getSecondaryPayment() {
        return this.secondaryPayment;
    }

    public boolean hasSecondaryPayment() {
        return this.secondaryPayment != null;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public boolean matchesPaymentItems(TradeOffer var1) {
        return this.primaryPayment.getItem() == var1.primaryPayment.getItem() && this.result.getItem() == var1.result.getItem()
            ? this.secondaryPayment == null && var1.secondaryPayment == null
                || this.secondaryPayment != null && var1.secondaryPayment != null && this.secondaryPayment.getItem() == var1.secondaryPayment.getItem()
            : false;
    }

    public boolean isCheaperThan(TradeOffer var1) {
        return this.matchesPaymentItems(var1)
            && (this.primaryPayment.size < var1.primaryPayment.size || this.secondaryPayment != null && this.secondaryPayment.size < var1.secondaryPayment.size);
    }

    public void use() {
        this.uses++;
    }

    public void increaseMaxUses(int var1) {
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
        this.primaryPayment = ItemStack.fromNbt(var2);
        NbtCompound var3 = var1.getCompound("sell");
        this.result = ItemStack.fromNbt(var3);
        if (var1.contains("buyB", 8)) {
            this.secondaryPayment = ItemStack.fromNbt(var1.getCompound("buyB"));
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
        var1.putCompound("buy", this.primaryPayment.writeNbt(new NbtCompound("buy")));
        var1.putCompound("sell", this.result.writeNbt(new NbtCompound("sell")));
        if (this.secondaryPayment != null) {
            var1.putCompound("buyB", this.secondaryPayment.writeNbt(new NbtCompound("buyB")));
        }

        var1.putInt("uses", this.uses);
        var1.putInt("maxUses", this.maxUses);
        return var1;
    }
}


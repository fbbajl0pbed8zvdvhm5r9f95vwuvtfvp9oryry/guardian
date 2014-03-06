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
    private boolean rewardXp;

    public TradeOffer(NbtCompound var1) {
        this.readNbt(var1);
    }

    public TradeOffer(ItemStack var1, ItemStack var2, ItemStack var3) {
        this(var1, var2, var3, 0, 7);
    }

    public TradeOffer(ItemStack var1, ItemStack var2, ItemStack var3, int var4, int var5) {
        this.primaryPayment = var1;
        this.secondaryPayment = var2;
        this.result = var3;
        this.uses = var4;
        this.maxUses = var5;
        this.rewardXp = true;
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

    public int getUses() {
        return this.uses;
    }

    public int getMaxUses() {
        return this.maxUses;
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

    public boolean rewardXp() {
        return this.rewardXp;
    }

    public void readNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("buy");
        this.primaryPayment = ItemStack.fromNbt(var2);
        NbtCompound var3 = var1.getCompound("sell");
        this.result = ItemStack.fromNbt(var3);
        if (var1.contains("buyB", 10)) {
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

        if (var1.contains("rewardExp", 1)) {
            this.rewardXp = var1.getBoolean("rewardExp");
        } else {
            this.rewardXp = true;
        }
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.put("buy", this.primaryPayment.writeNbt(new NbtCompound()));
        var1.put("sell", this.result.writeNbt(new NbtCompound()));
        if (this.secondaryPayment != null) {
            var1.put("buyB", this.secondaryPayment.writeNbt(new NbtCompound()));
        }

        var1.putInt("uses", this.uses);
        var1.putInt("maxUses", this.maxUses);
        var1.putBoolean("rewardExp", this.rewardXp);
        return var1;
    }
}


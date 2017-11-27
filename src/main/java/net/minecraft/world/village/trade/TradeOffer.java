package net.minecraft.world.village.trade;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class TradeOffer {
    private ItemStack primaryPayment = ItemStack.EMPTY;
    private ItemStack secondaryPayment = ItemStack.EMPTY;
    private ItemStack result = ItemStack.EMPTY;
    private int uses;
    private int maxUses;
    private boolean rewardXp;

    public TradeOffer(NbtCompound nbtCompound) {
        this.readNbt(nbtCompound);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3) {
        this(itemStack, itemStack2, itemStack3, 0, 7);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j) {
        this.primaryPayment = itemStack;
        this.secondaryPayment = itemStack2;
        this.result = itemStack3;
        this.uses = i;
        this.maxUses = j;
        this.rewardXp = true;
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2) {
        this(itemStack, ItemStack.EMPTY, itemStack2);
    }

    public TradeOffer(ItemStack itemStack, Item item) {
        this(itemStack, new ItemStack(item));
    }

    public ItemStack getPrimaryPayment() {
        return this.primaryPayment;
    }

    public ItemStack getSecondaryPayment() {
        return this.secondaryPayment;
    }

    public boolean hasSecondaryPayment() {
        return !this.secondaryPayment.isEmpty();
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

    public void increaseMaxUses(int i) {
        this.maxUses += i;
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

    public void readNbt(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("buy");
        this.primaryPayment = ItemStack.fromNbt(nbtCompound2);
        NbtCompound nbtCompound3 = nbtCompound.getCompound("sell");
        this.result = ItemStack.fromNbt(nbtCompound3);
        if (nbtCompound.contains("buyB", 10)) {
            this.secondaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buyB"));
        }

        if (nbtCompound.contains("uses", 99)) {
            this.uses = nbtCompound.getInt("uses");
        }

        if (nbtCompound.contains("maxUses", 99)) {
            this.maxUses = nbtCompound.getInt("maxUses");
        } else {
            this.maxUses = 7;
        }

        if (nbtCompound.contains("rewardExp", 1)) {
            this.rewardXp = nbtCompound.getBoolean("rewardExp");
        } else {
            this.rewardXp = true;
        }
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("buy", this.primaryPayment.writeNbt(new NbtCompound()));
        nbtCompound.put("sell", this.result.writeNbt(new NbtCompound()));
        if (!this.secondaryPayment.isEmpty()) {
            nbtCompound.put("buyB", this.secondaryPayment.writeNbt(new NbtCompound()));
        }

        nbtCompound.putInt("uses", this.uses);
        nbtCompound.putInt("maxUses", this.maxUses);
        nbtCompound.putBoolean("rewardExp", this.rewardXp);
        return nbtCompound;
    }
}


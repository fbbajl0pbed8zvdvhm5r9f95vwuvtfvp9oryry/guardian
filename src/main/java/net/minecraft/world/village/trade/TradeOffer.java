package net.minecraft.world.village.trade;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;

public class TradeOffer {
    private final ItemStack primaryPayment;
    private final ItemStack secondaryPayment;
    private final ItemStack result;
    private int uses;
    private int maxUses = 7;
    private boolean rewardXp = true;

    public TradeOffer(NbtCompound nbtCompound) {
        this.primaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buy"));
        this.secondaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buyB"));
        this.result = ItemStack.fromNbt(nbtCompound.getCompound("sell"));
        this.uses = nbtCompound.getInt("uses");
        if (nbtCompound.contains("maxUses", 99)) {
            this.maxUses = nbtCompound.getInt("maxUses");
        }

        if (nbtCompound.contains("rewardExp", 1)) {
            this.rewardXp = nbtCompound.getBoolean("rewardExp");
        }
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2) {
        this(itemStack, ItemStack.EMPTY, itemStack2);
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
    }

    public ItemStack getPrimaryPayment() {
        return this.primaryPayment;
    }

    public ItemStack getSecondaryPayment() {
        return this.secondaryPayment;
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

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("buy", this.primaryPayment.writeNbt(new NbtCompound()));
        nbtCompound.put("sell", this.result.writeNbt(new NbtCompound()));
        nbtCompound.put("buyB", this.secondaryPayment.writeNbt(new NbtCompound()));
        nbtCompound.putInt("uses", this.uses);
        nbtCompound.putInt("maxUses", this.maxUses);
        nbtCompound.putBoolean("rewardExp", this.rewardXp);
        return nbtCompound;
    }

    public boolean m_50372240(ItemStack itemStack, ItemStack itemStack2) {
        return this.m_90666336(itemStack, this.primaryPayment)
            && itemStack.getSize() >= this.primaryPayment.getSize()
            && this.m_90666336(itemStack2, this.secondaryPayment)
            && itemStack2.getSize() >= this.secondaryPayment.getSize();
    }

    private boolean m_90666336(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack2.isEmpty() && itemStack.isEmpty()) {
            return true;
        }

        ItemStack itemStack3 = itemStack.copy();
        if (itemStack3.getItem().isDamageable()) {
            itemStack3.setDamage(itemStack3.getDamage());
        }

        return ItemStack.matchesItem(itemStack3, itemStack2)
            && (!itemStack2.hasNbt() || itemStack3.hasNbt() && NbtUtils.matches(itemStack2.getNbt(), itemStack3.getNbt(), false));
    }

    public boolean m_09649776(ItemStack itemStack, ItemStack itemStack2) {
        if (!this.m_50372240(itemStack, itemStack2)) {
            return false;
        }

        itemStack.decrease(this.getPrimaryPayment().getSize());
        if (!this.getSecondaryPayment().isEmpty()) {
            itemStack2.decrease(this.getSecondaryPayment().getSize());
        }

        return true;
    }
}


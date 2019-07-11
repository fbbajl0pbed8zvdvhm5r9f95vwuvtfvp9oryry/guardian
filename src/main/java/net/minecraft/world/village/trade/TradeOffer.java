package net.minecraft.world.village.trade;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.MathHelper;

public class TradeOffer {
    private final ItemStack primaryPayment;
    private final ItemStack secondaryPayment;
    private final ItemStack result;
    private int uses;
    private final int maxUses;
    private boolean rewardXp = true;
    private int f_38974499;
    private int f_04868124;
    private float f_06471473;
    private int f_95584886 = 1;

    public TradeOffer(NbtCompound nbtCompound) {
        this.primaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buy"));
        this.secondaryPayment = ItemStack.fromNbt(nbtCompound.getCompound("buyB"));
        this.result = ItemStack.fromNbt(nbtCompound.getCompound("sell"));
        this.uses = nbtCompound.getInt("uses");
        if (nbtCompound.contains("maxUses", 99)) {
            this.maxUses = nbtCompound.getInt("maxUses");
        } else {
            this.maxUses = 4;
        }

        if (nbtCompound.contains("rewardExp", 1)) {
            this.rewardXp = nbtCompound.getBoolean("rewardExp");
        }

        if (nbtCompound.contains("xp", 3)) {
            this.f_95584886 = nbtCompound.getInt("xp");
        }

        if (nbtCompound.contains("priceMultiplier", 5)) {
            this.f_06471473 = nbtCompound.getFloat("priceMultiplier");
        }

        this.f_38974499 = nbtCompound.getInt("specialPrice");
        this.f_04868124 = nbtCompound.getInt("demand");
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, int i, int j, float f) {
        this(itemStack, ItemStack.EMPTY, itemStack2, i, j, f);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, float f) {
        this(itemStack, itemStack2, itemStack3, 0, i, j, f);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, int k, float f) {
        this(itemStack, itemStack2, itemStack3, i, j, k, f, 0);
    }

    public TradeOffer(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, int i, int j, int k, float f, int l) {
        this.primaryPayment = itemStack;
        this.secondaryPayment = itemStack2;
        this.result = itemStack3;
        this.uses = i;
        this.maxUses = j;
        this.f_95584886 = k;
        this.f_06471473 = f;
        this.f_04868124 = l;
    }

    public ItemStack getPrimaryPayment() {
        return this.primaryPayment;
    }

    public ItemStack m_41068099() {
        int i = this.primaryPayment.getSize();
        ItemStack itemStack = this.primaryPayment.copy();
        int j = Math.max(0, MathHelper.floor(i * this.f_04868124 * this.f_06471473));
        itemStack.setSize(MathHelper.clamp(i + j + this.f_38974499, 1, this.primaryPayment.getItem().getMaxStackSize()));
        return itemStack;
    }

    public ItemStack getSecondaryPayment() {
        return this.secondaryPayment;
    }

    public ItemStack getResult() {
        return this.result;
    }

    public void m_64086097() {
        this.f_04868124 = this.f_04868124 + this.uses - (this.maxUses - this.uses);
    }

    public ItemStack m_15976445() {
        return this.result.copy();
    }

    public int getUses() {
        return this.uses;
    }

    public void m_93071611() {
        this.uses = 0;
    }

    public int getMaxUses() {
        return this.maxUses;
    }

    public void use() {
        this.uses++;
    }

    public int m_36271262() {
        return this.f_04868124;
    }

    public void increaseMaxUses(int i) {
        this.f_38974499 += i;
    }

    public void m_15782594() {
        this.f_38974499 = 0;
    }

    public int m_38016539() {
        return this.f_38974499;
    }

    public void m_75197814(int i) {
        this.f_38974499 = i;
    }

    public float m_95281353() {
        return this.f_06471473;
    }

    public int m_38277586() {
        return this.f_95584886;
    }

    public boolean isDisabled() {
        return this.uses >= this.maxUses;
    }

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
        nbtCompound.putInt("xp", this.f_95584886);
        nbtCompound.putFloat("priceMultiplier", this.f_06471473);
        nbtCompound.putInt("specialPrice", this.f_38974499);
        nbtCompound.putInt("demand", this.f_04868124);
        return nbtCompound;
    }

    public boolean m_50372240(ItemStack itemStack, ItemStack itemStack2) {
        return this.m_90666336(itemStack, this.m_41068099())
            && itemStack.getSize() >= this.m_41068099().getSize()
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

        itemStack.decrease(this.m_41068099().getSize());
        if (!this.getSecondaryPayment().isEmpty()) {
            itemStack2.decrease(this.getSecondaryPayment().getSize());
        }

        return true;
    }
}


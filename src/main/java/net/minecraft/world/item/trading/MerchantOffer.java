package net.minecraft.world.item.trading;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class MerchantOffer {
    /**
     * The first input for this offer.
     */
    private final ItemStack baseCostA;
    /**
     * The second input for this offer.
     */
    private final ItemStack costB;
    /**
     * The output of this offer.
     */
    private final ItemStack result;
    private int uses;
    private final int maxUses;
    private boolean rewardExp = true;
    private int specialPriceDiff;
    private int demand;
    private float priceMultiplier;
    private int xp = 1;

    public MerchantOffer(CompoundTag compoundTag) {
        this.baseCostA = ItemStack.of(compoundTag.getCompound("buy"));
        this.costB = ItemStack.of(compoundTag.getCompound("buyB"));
        this.result = ItemStack.of(compoundTag.getCompound("sell"));
        this.uses = compoundTag.getInt("uses");
        if (compoundTag.contains("maxUses", 99)) {
            this.maxUses = compoundTag.getInt("maxUses");
        } else {
            this.maxUses = 4;
        }

        if (compoundTag.contains("rewardExp", 1)) {
            this.rewardExp = compoundTag.getBoolean("rewardExp");
        }

        if (compoundTag.contains("xp", 3)) {
            this.xp = compoundTag.getInt("xp");
        }

        if (compoundTag.contains("priceMultiplier", 5)) {
            this.priceMultiplier = compoundTag.getFloat("priceMultiplier");
        }

        this.specialPriceDiff = compoundTag.getInt("specialPrice");
        this.demand = compoundTag.getInt("demand");
    }

    public MerchantOffer(ItemStack baseCostA, ItemStack result, int maxUses, int xp, float priceMultiplier) {
        this(baseCostA, ItemStack.EMPTY, result, maxUses, xp, priceMultiplier);
    }

    public MerchantOffer(ItemStack baseCostA, ItemStack costB, ItemStack result, int maxUses, int xp, float priceMultiplier) {
        this(baseCostA, costB, result, 0, maxUses, xp, priceMultiplier);
    }

    public MerchantOffer(ItemStack baseCostA, ItemStack costB, ItemStack result, int uses, int maxUses, int xp, float priceMultiplier) {
        this(baseCostA, costB, result, uses, maxUses, xp, priceMultiplier, 0);
    }

    public MerchantOffer(ItemStack baseCostA, ItemStack costB, ItemStack result, int uses, int maxUses, int xp, float priceMultiplier, int demand) {
        this.baseCostA = baseCostA;
        this.costB = costB;
        this.result = result;
        this.uses = uses;
        this.maxUses = maxUses;
        this.xp = xp;
        this.priceMultiplier = priceMultiplier;
        this.demand = demand;
    }

    private MerchantOffer(MerchantOffer other) {
        this.baseCostA = other.baseCostA.copy();
        this.costB = other.costB.copy();
        this.result = other.result.copy();
        this.uses = other.uses;
        this.maxUses = other.maxUses;
        this.rewardExp = other.rewardExp;
        this.specialPriceDiff = other.specialPriceDiff;
        this.demand = other.demand;
        this.priceMultiplier = other.priceMultiplier;
        this.xp = other.xp;
    }

    public ItemStack getBaseCostA() {
        return this.baseCostA;
    }

    public ItemStack getCostA() {
        if (this.baseCostA.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int i = this.baseCostA.getCount();
        int j = Math.max(0, Mth.floor(i * this.demand * this.priceMultiplier));
        return this.baseCostA.copyWithCount(Mth.clamp(i + j + this.specialPriceDiff, 1, this.baseCostA.getItem().getMaxStackSize()));
    }

    public ItemStack getCostB() {
        return this.costB;
    }

    public ItemStack getResult() {
        return this.result;
    }

    /**
     * Calculates the demand with following formula: demand = demand + uses - maxUses - uses
     */
    public void updateDemand() {
        this.demand = this.demand + this.uses - (this.maxUses - this.uses);
    }

    public ItemStack assemble() {
        return this.result.copy();
    }

    public int getUses() {
        return this.uses;
    }

    public void resetUses() {
        this.uses = 0;
    }

    public int getMaxUses() {
        return this.maxUses;
    }

    public void increaseUses() {
        this.uses++;
    }

    public int getDemand() {
        return this.demand;
    }

    public void addToSpecialPriceDiff(int add) {
        this.specialPriceDiff += add;
    }

    public void resetSpecialPriceDiff() {
        this.specialPriceDiff = 0;
    }

    public int getSpecialPriceDiff() {
        return this.specialPriceDiff;
    }

    public void setSpecialPriceDiff(int price) {
        this.specialPriceDiff = price;
    }

    public float getPriceMultiplier() {
        return this.priceMultiplier;
    }

    public int getXp() {
        return this.xp;
    }

    public boolean isOutOfStock() {
        return this.uses >= this.maxUses;
    }

    public void setToOutOfStock() {
        this.uses = this.maxUses;
    }

    public boolean needsRestock() {
        return this.uses > 0;
    }

    public boolean shouldRewardExp() {
        return this.rewardExp;
    }

    public CompoundTag createTag() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.put("buy", this.baseCostA.save(new CompoundTag()));
        compoundTag.put("sell", this.result.save(new CompoundTag()));
        compoundTag.put("buyB", this.costB.save(new CompoundTag()));
        compoundTag.putInt("uses", this.uses);
        compoundTag.putInt("maxUses", this.maxUses);
        compoundTag.putBoolean("rewardExp", this.rewardExp);
        compoundTag.putInt("xp", this.xp);
        compoundTag.putFloat("priceMultiplier", this.priceMultiplier);
        compoundTag.putInt("specialPrice", this.specialPriceDiff);
        compoundTag.putInt("demand", this.demand);
        return compoundTag;
    }

    public boolean satisfiedBy(ItemStack playerOfferA, ItemStack playerOfferB) {
        return this.isRequiredItem(playerOfferA, this.getCostA())
            && playerOfferA.getCount() >= this.getCostA().getCount()
            && this.isRequiredItem(playerOfferB, this.costB)
            && playerOfferB.getCount() >= this.costB.getCount();
    }

    private boolean isRequiredItem(ItemStack offer, ItemStack cost) {
        if (cost.isEmpty() && offer.isEmpty()) {
            return true;
        }

        ItemStack itemStack = offer.copy();
        if (itemStack.getItem().canBeDepleted()) {
            itemStack.setDamageValue(itemStack.getDamageValue());
        }

        return ItemStack.isSameItem(itemStack, cost) && (!cost.hasTag() || itemStack.hasTag() && NbtUtils.compareNbt(cost.getTag(), itemStack.getTag(), false));
    }

    public boolean take(ItemStack playerOfferA, ItemStack playerOfferB) {
        if (!this.satisfiedBy(playerOfferA, playerOfferB)) {
            return false;
        }

        playerOfferA.shrink(this.getCostA().getCount());
        if (!this.getCostB().isEmpty()) {
            playerOfferB.shrink(this.getCostB().getCount());
        }

        return true;
    }

    public MerchantOffer copy() {
        return new MerchantOffer(this);
    }
}


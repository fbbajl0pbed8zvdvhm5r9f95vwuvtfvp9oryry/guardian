package net.minecraft.item;

public class ToolItem extends Item {
    private final Tier tier;

    public ToolItem(Tier tier, Item.Properties properties) {
        super(properties.maxDamage(tier.getDurability()));
        this.tier = tier;
    }

    public Tier getTier() {
        return this.tier;
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return this.tier.getRepairIngredient().test(itemStack2) || super.isRepairable(itemStack, itemStack2);
    }
}


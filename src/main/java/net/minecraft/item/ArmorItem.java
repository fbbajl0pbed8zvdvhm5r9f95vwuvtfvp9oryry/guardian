package net.minecraft.item;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    public final int slot;
    public final int protection;
    public final int material;
    private final ArmorItem__Tier tier;

    public ArmorItem(int var1, ArmorItem__Tier var2, int var3, int var4) {
        super(var1);
        this.tier = var2;
        this.slot = var4;
        this.material = var3;
        this.protection = var2.getProtection(var4);
        this.setMaxDamage(var2.getDurability(var4));
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }
}


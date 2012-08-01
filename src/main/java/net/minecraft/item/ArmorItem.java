package net.minecraft.item;

import net.minecraft.item.itemgroup.ItemGroup;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{11, 16, 15, 13};
    public final int slot;
    public final int protection;
    public final int materialId;
    private final ArmorMaterial material;

    public ArmorItem(int var1, ArmorMaterial var2, int var3, int var4) {
        super(var1);
        this.material = var2;
        this.slot = var4;
        this.materialId = var3;
        this.protection = var2.method_3307(var4);
        this.setMaxDamage(var2.method_3306(var4));
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.COMBAT);
    }

    @Override
    public int getEnchantability() {
        return this.material.method_3305();
    }
}


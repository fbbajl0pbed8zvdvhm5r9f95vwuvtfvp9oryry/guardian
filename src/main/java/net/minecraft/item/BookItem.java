package net.minecraft.item;

public class BookItem extends Item {
    @Override
    public boolean isEnchantable(ItemStack var1) {
        return var1.count == 1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}


package net.minecraft.item;

public class BookItem extends Item {
    public BookItem(int var1) {
        super(var1);
    }

    @Override
    public boolean isEnchantable(ItemStack var1) {
        return var1.count == 1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}


package net.minecraft.item;

public class BookItem extends Item {
    @Override
    public boolean isEnchantable(ItemStack itemStack) {
        return itemStack.getSize() == 1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}


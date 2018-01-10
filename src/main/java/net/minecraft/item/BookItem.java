package net.minecraft.item;

public class BookItem extends Item {
    public BookItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isEnchantable(ItemStack itemStack) {
        return itemStack.getSize() == 1;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}


package net.minecraft.world.item;

public class BookItem extends Item {
    public BookItem(Item.Properties properties) {
        super(properties);
    }

    public boolean isEnchantable(ItemStack itemStack) {
        return itemStack.getCount() == 1;
    }

    public int getEnchantmentValue() {
        return 1;
    }
}


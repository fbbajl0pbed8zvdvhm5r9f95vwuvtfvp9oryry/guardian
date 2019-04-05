package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.ItemTags;
import net.minecraft.world.InteractionHand;

public abstract class C_6060177 extends Item {
    public static final Predicate<ItemStack> f_7036152 = itemStack -> itemStack.getItem().is(ItemTags.f_9811178);
    public static final Predicate<ItemStack> f_7724846 = f_7036152.or(itemStack -> itemStack.getItem() == Items.FIREWORKS);

    public C_6060177(Item.Properties properties) {
        super(properties);
    }

    public Predicate<ItemStack> m_8054346() {
        return this.m_9169282();
    }

    public abstract Predicate<ItemStack> m_9169282();

    public static ItemStack m_8583833(LivingEntity livingEntity, Predicate<ItemStack> predicate) {
        if (predicate.test(livingEntity.getItemInHand(InteractionHand.OFF_HAND))) {
            return livingEntity.getItemInHand(InteractionHand.OFF_HAND);
        } else {
            return predicate.test(livingEntity.getItemInHand(InteractionHand.MAIN_HAND))
                ? livingEntity.getItemInHand(InteractionHand.MAIN_HAND)
                : ItemStack.EMPTY;
        }
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}


package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.ItemTags;
import net.minecraft.world.InteractionHand;

public abstract class C_61943377 extends Item {
    public static final Predicate<ItemStack> f_08708715 = itemStack -> itemStack.getItem().is(ItemTags.ARROWS);
    public static final Predicate<ItemStack> f_76695998 = f_08708715.or(itemStack -> itemStack.getItem() == Items.FIREWORKS);

    public C_61943377(Item.Properties properties) {
        super(properties);
    }

    public Predicate<ItemStack> m_31455315() {
        return this.m_08494918();
    }

    public abstract Predicate<ItemStack> m_08494918();

    public static ItemStack m_57582019(LivingEntity livingEntity, Predicate<ItemStack> predicate) {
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


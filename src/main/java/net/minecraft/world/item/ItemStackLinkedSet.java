package net.minecraft.world.item;

import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenCustomHashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;

public class ItemStackLinkedSet {
    private static final Strategy<? super ItemStack> TYPE_AND_TAG = new Strategy<ItemStack>() {
        public int hashCode(@Nullable ItemStack stack) {
            return ItemStackLinkedSet.hashStackAndTag(stack);
        }

        public boolean equals(@Nullable ItemStack first, @Nullable ItemStack second) {
            return first == second || first != null && second != null && first.isEmpty() == second.isEmpty() && ItemStack.isSameItemSameTags(first, second);
        }
    };

    static int hashStackAndTag(@Nullable ItemStack stack) {
        if (stack != null) {
            CompoundTag compoundTag = stack.getTag();
            int i = 31 + stack.getItem().hashCode();
            return 31 * i + (compoundTag == null ? 0 : compoundTag.hashCode());
        } else {
            return 0;
        }
    }

    public static Set<ItemStack> createTypeAndTagSet() {
        return new ObjectLinkedOpenCustomHashSet<>(TYPE_AND_TAG);
    }
}


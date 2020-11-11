package net.minecraft.world.entity;

import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public interface SlotAccess {
    SlotAccess NULL = new SlotAccess() {
        public ItemStack get() {
            return ItemStack.EMPTY;
        }

        public boolean set(ItemStack itemStack) {
            return false;
        }
    };

    static SlotAccess forContainer(final Container container, final int i, final Predicate<ItemStack> predicate) {
        return new SlotAccess() {
            public ItemStack get() {
                return container.getItem(i);
            }

            public boolean set(ItemStack itemStack) {
                if (!predicate.test(itemStack)) {
                    return false;
                } else {
                    container.setItem(i, itemStack);
                    return true;
                }
            }
        };
    }

    static SlotAccess forContainer(Container container, int i) {
        return forContainer(container, i, (itemStack) -> {
            return true;
        });
    }

    static SlotAccess forEquipmentSlot(final LivingEntity livingEntity, final EquipmentSlot equipmentSlot, final Predicate<ItemStack> predicate) {
        return new SlotAccess() {
            public ItemStack get() {
                return livingEntity.getItemBySlot(equipmentSlot);
            }

            public boolean set(ItemStack itemStack) {
                if (!predicate.test(itemStack)) {
                    return false;
                } else {
                    livingEntity.setItemSlot(equipmentSlot, itemStack);
                    return true;
                }
            }
        };
    }

    static SlotAccess forEquipmentSlot(LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        return forEquipmentSlot(livingEntity, equipmentSlot, (itemStack) -> {
            return true;
        });
    }

    ItemStack get();

    boolean set(ItemStack var1);
}


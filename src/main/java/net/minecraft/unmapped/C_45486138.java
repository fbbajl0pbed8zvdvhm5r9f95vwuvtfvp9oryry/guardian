package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.InteractionHand;

public class C_45486138<T extends MobEntity> extends Goal {
    private final T f_04985998;
    private final ItemStack f_84855925;
    private final Predicate<? super T> f_76618378;

    public C_45486138(T mobEntity, ItemStack itemStack, Predicate<? super T> predicate) {
        this.f_04985998 = mobEntity;
        this.f_84855925 = itemStack;
        this.f_76618378 = predicate;
    }

    @Override
    public boolean canStart() {
        return this.f_76618378.test(this.f_04985998);
    }

    @Override
    public boolean shouldContinue() {
        return this.f_04985998.isUsingItem();
    }

    @Override
    public void start() {
        this.f_04985998.setEquipment(EquipmentSlot.MAIN_HAND, this.f_84855925.copy());
        this.f_04985998.setHandInUse(InteractionHand.MAIN_HAND);
    }

    @Override
    public void stop() {
        this.f_04985998.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
    }
}


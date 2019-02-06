package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.InteractionHand;

public class C_8364613<T extends MobEntity> extends Goal {
    private final T f_8826887;
    private final ItemStack f_5334911;
    private final Predicate<? super T> f_4233137;

    public C_8364613(T mobEntity, ItemStack itemStack, Predicate<? super T> predicate) {
        this.f_8826887 = mobEntity;
        this.f_5334911 = itemStack;
        this.f_4233137 = predicate;
    }

    @Override
    public boolean canStart() {
        return this.f_4233137.test(this.f_8826887);
    }

    @Override
    public boolean shouldContinue() {
        return this.f_8826887.isUsingItem();
    }

    @Override
    public void start() {
        this.f_8826887.setEquipment(EquipmentSlot.MAIN_HAND, this.f_5334911.copy());
        this.f_8826887.setHandInUse(InteractionHand.MAIN_HAND);
    }

    @Override
    public void stop() {
        this.f_8826887.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
    }
}


package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class FormCaravanGoal extends Goal {
    private VillagerEntity villager;
    private MobEntity field_3585;
    private float field_3586;
    private int counter;

    public FormCaravanGoal(VillagerEntity var1, float var2) {
        this.villager = var1;
        this.field_3586 = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.villager.age() >= 0) {
            return false;
        }

        if (this.villager.method_2618().nextInt(400) != 0) {
            return false;
        }

        List var1 = this.villager.world.getEntitiesInBox(VillagerEntity.class, this.villager.boundingBox.expand(6.0, 3.0, 6.0));
        double var2 = Double.MAX_VALUE;

        for (VillagerEntity var5 : var1) {
            if (var5 != this.villager && !var5.method_3117() && var5.age() < 0) {
                double var6 = var5.squaredDistanceTo(this.villager);
                if (!(var6 > var2)) {
                    var2 = var6;
                    this.field_3585 = var5;
                }
            }
        }

        if (this.field_3585 == null) {
            Vec3d var8 = RandomVectorGenerator.method_2799(this.villager, 16, 3);
            if (var8 == null) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.counter > 0;
    }

    @Override
    public void start() {
        if (this.field_3585 != null) {
            this.villager.method_3114(true);
        }

        this.counter = 1000;
    }

    @Override
    public void stop() {
        this.villager.method_3114(false);
        this.field_3585 = null;
    }

    @Override
    public void tick() {
        this.counter--;
        if (this.field_3585 != null) {
            if (this.villager.squaredDistanceTo(this.field_3585) > 4.0) {
                this.villager.getNavigation().method_2779(this.field_3585, this.field_3586);
            }
        } else if (this.villager.getNavigation().isIdle()) {
            Vec3d var1 = RandomVectorGenerator.method_2799(this.villager, 16, 3);
            if (var1 == null) {
                return;
            }

            this.villager.getNavigation().method_2773(var1.x, var1.y, var1.z, this.field_3586);
        }
    }
}


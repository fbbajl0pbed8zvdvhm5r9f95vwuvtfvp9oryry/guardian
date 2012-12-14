package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class VillagerMatingGoal extends Goal {
    private VillagerEntity villager;
    private VillagerEntity mate;
    private World world;
    private int timer = 0;
    Village village;

    public VillagerMatingGoal(VillagerEntity var1) {
        this.villager = var1;
        this.world = var1.world;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        if (this.villager.age() != 0) {
            return false;
        }

        if (this.villager.method_2618().nextInt(500) != 0) {
            return false;
        }

        this.village = this.world
            .villageState
            .method_2841(MathHelper.floor(this.villager.x), MathHelper.floor(this.villager.y), MathHelper.floor(this.villager.z), 0);
        if (this.village == null) {
            return false;
        }

        if (!this.method_2758()) {
            return false;
        }

        Entity var1 = this.world.getEntitiesByClass(VillagerEntity.class, this.villager.boundingBox.expand(8.0, 3.0, 8.0), this.villager);
        if (var1 == null) {
            return false;
        }

        this.mate = (VillagerEntity)var1;
        return this.mate.age() == 0;
    }

    @Override
    public void start() {
        this.timer = 300;
        this.villager.method_3113(true);
    }

    @Override
    public void stop() {
        this.village = null;
        this.mate = null;
        this.villager.method_3113(false);
    }

    @Override
    public boolean shouldContinue() {
        return this.timer >= 0 && this.method_2758() && this.villager.age() == 0;
    }

    @Override
    public void tick() {
        this.timer--;
        this.villager.getLookControl().lookAt(this.mate, 10.0F, 30.0F);
        if (this.villager.squaredDistanceTo(this.mate) > 2.25) {
            this.villager.getNavigation().method_2779(this.mate, 0.25F);
        } else if (this.timer == 0 && this.mate.method_3116()) {
            this.method_2759();
        }

        if (this.villager.method_2618().nextInt(35) == 0) {
            this.world.sendEntityStatus(this.villager, (byte)12);
        }
    }

    private boolean method_2758() {
        if (!this.village.method_4512()) {
            return false;
        }

        int var1 = (int)(this.village.getDoorsAmount() * 0.35);
        return this.village.getPopulationSize() < var1;
    }

    private void method_2759() {
        VillagerEntity var1 = this.villager.breed(this.mate);
        this.mate.setAge(6000);
        this.villager.setAge(6000);
        var1.setAge(-24000);
        var1.setProfession(this.villager.method_2618().nextInt(5));
        var1.refreshPositionAndAngles(this.villager.x, this.villager.y, this.villager.z, 0.0F, 0.0F);
        this.world.spawnEntity(var1);
        this.world.sendEntityStatus(var1, (byte)12);
    }
}


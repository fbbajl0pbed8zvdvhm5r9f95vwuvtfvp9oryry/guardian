package net.minecraft.entity.mob.monster;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class GiantEntity extends MonsterEntity {
    public GiantEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.walkSpeed = 0.5F;
        this.eyeHeight *= 6.0F;
        this.setSize(this.width * 6.0F, this.height * 6.0F);
    }

    @Override
    public int getMaxHealth() {
        return 100;
    }

    @Override
    public float getPathfindingFavor(int var1, int var2, int var3) {
        return this.world.getBrightness(var1, var2, var3) - 0.5F;
    }

    @Override
    public int getAttackDamage(Entity var1) {
        return 50;
    }
}


package net.minecraft.entity.projectile;

import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ExperienceBottleEntity extends ThrownEntity {
    public ExperienceBottleEntity(World var1) {
        super(var1);
    }

    public ExperienceBottleEntity(World var1, LivingEntity var2) {
        super(var1, var2);
    }

    public ExperienceBottleEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected float getGravity() {
        return 0.07F;
    }

    @Override
    protected float getPower() {
        return 0.7F;
    }

    @Override
    protected float getStartPitchOffset() {
        return -20.0F;
    }

    @Override
    protected void onCollision(HitResult var1) {
        if (!this.world.isMultiplayer) {
            this.world.doEvent(2002, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), 0);
            int var2 = 3 + this.world.random.nextInt(5) + this.world.random.nextInt(5);

            while (var2 > 0) {
                int var3 = ExperienceOrbEntity.roundSize(var2);
                var2 -= var3;
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var3));
            }

            this.remove();
        }
    }
}


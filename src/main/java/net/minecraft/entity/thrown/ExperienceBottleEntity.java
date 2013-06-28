package net.minecraft.entity.thrown;

import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class ExperienceBottleEntity extends ThrowableEntity {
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
    protected float method_3234() {
        return 0.7F;
    }

    @Override
    protected float method_3235() {
        return -20.0F;
    }

    @Override
    protected void onCollision(BlockHitResult var1) {
        if (!this.world.isClient) {
            this.world.dispatchEvent(2002, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), 0);
            int var2 = 3 + this.world.random.nextInt(5) + this.world.random.nextInt(5);

            while (var2 > 0) {
                int var3 = ExperienceOrbEntity.roundToOrbSize(var2);
                var2 -= var3;
                this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var3));
            }

            this.remove();
        }
    }
}


package net.minecraft.entity.projectile;

import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ExperienceBottleEntity extends ThrownEntity {
    public ExperienceBottleEntity(World world) {
        super(world);
    }

    public ExperienceBottleEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public ExperienceBottleEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ThrownEntity.registerSchema(dataFixerUpper, "ThrowableExpBottle");
    }

    @Override
    protected float getGravity() {
        return 0.07F;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            this.world.doEvent(2002, new BlockPos(this), PotionUtils.getColor(Potions.WATER));
            int i = 3 + this.world.random.nextInt(5) + this.world.random.nextInt(5);

            while (i > 0) {
                int j = ExperienceOrbEntity.roundSize(i);
                i -= j;
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
            }

            this.remove();
        }
    }
}


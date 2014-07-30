package net.minecraft.entity.projectile;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EggEntity extends ThrownEntity {
    public EggEntity(World var1) {
        super(var1);
    }

    public EggEntity(World var1, LivingEntity var2) {
        super(var1, var2);
    }

    public EggEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void onCollision(HitResult var1) {
        if (var1.entity != null) {
            var1.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), 0.0F);
        }

        if (!this.world.isClient && this.random.nextInt(8) == 0) {
            byte var2 = 1;
            if (this.random.nextInt(32) == 0) {
                var2 = 4;
            }

            for (int var3 = 0; var3 < var2; var3++) {
                ChickenEntity var4 = new ChickenEntity(this.world);
                var4.setBreedingAge(-24000);
                var4.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                this.world.addEntity(var4);
            }
        }

        double var5 = 0.08;

        for (int var6 = 0; var6 < 8; var6++) {
            this.world
                .addParticle(
                    ParticleType.ITEM_CRACK,
                    this.x,
                    this.y,
                    this.z,
                    (this.random.nextFloat() - 0.5) * 0.08,
                    (this.random.nextFloat() - 0.5) * 0.08,
                    (this.random.nextFloat() - 0.5) * 0.08,
                    Item.getId(Items.EGG)
                );
        }

        if (!this.world.isClient) {
            this.remove();
        }
    }
}


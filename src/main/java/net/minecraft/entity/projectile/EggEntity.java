package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EggEntity extends ThrownEntity {
    public EggEntity(World world) {
        super(world);
    }

    public EggEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public EggEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ThrownEntity.registerSchema(dataFixerUpper, "ThrownEgg");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 3) {
            double d = 0.08;

            for (int i = 0; i < 8; i++) {
                this.world
                    .addParticle(
                        new ItemParticleOptions(ParticleTypes.ICONCRACK, new ItemStack(Items.EGG)),
                        this.x,
                        this.y,
                        this.z,
                        (this.random.nextFloat() - 0.5) * 0.08,
                        (this.random.nextFloat() - 0.5) * 0.08,
                        (this.random.nextFloat() - 0.5) * 0.08
                    );
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (hitResult.entity != null) {
            hitResult.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), 0.0F);
        }

        if (!this.world.isClient) {
            if (this.random.nextInt(8) == 0) {
                int i = 1;
                if (this.random.nextInt(32) == 0) {
                    i = 4;
                }

                for (int j = 0; j < i; j++) {
                    ChickenEntity chickenEntity = new ChickenEntity(this.world);
                    chickenEntity.setBreedingAge(-24000);
                    chickenEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    this.world.addEntity(chickenEntity);
                }
            }

            this.world.doEntityEvent(this, (byte)3);
            this.remove();
        }
    }
}


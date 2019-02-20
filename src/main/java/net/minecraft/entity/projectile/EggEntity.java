package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_17999321;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EggEntity extends C_17999321 {
    public EggEntity(EntityType<? extends EggEntity> entityType, World world) {
        super(entityType, world);
    }

    public EggEntity(World world, LivingEntity livingEntity) {
        super(EntityType.EGG, livingEntity, world);
    }

    public EggEntity(World world, double d, double e, double f) {
        super(EntityType.EGG, d, e, f, world);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 3) {
            double d = 0.08;

            for (int i = 0; i < 8; i++) {
                this.world
                    .addParticle(
                        new ItemParticleOptions(ParticleTypes.ITEM, this.getStatusEffect()),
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
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            ((EntityHitResult)hitResult).getEntity().takeDamage(DamageSource.thrown(this, this.getThrower()), 0.0F);
        }

        if (!this.world.isClient) {
            if (this.random.nextInt(8) == 0) {
                int i = 1;
                if (this.random.nextInt(32) == 0) {
                    i = 4;
                }

                for (int j = 0; j < i; j++) {
                    ChickenEntity chickenEntity = EntityType.CHICKEN.create(this.world);
                    chickenEntity.setBreedingAge(-24000);
                    chickenEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    this.world.addEntity(chickenEntity);
                }
            }

            this.world.doEntityEvent(this, (byte)3);
            this.remove();
        }
    }

    @Override
    protected Item m_05314140() {
        return Items.EGG;
    }
}


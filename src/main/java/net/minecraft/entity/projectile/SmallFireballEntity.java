package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SmallFireballEntity extends ProjectileEntity {
    public SmallFireballEntity(World world) {
        super(EntityType.SMALL_FIREBALL, world, 0.3125F, 0.3125F);
    }

    public SmallFireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.SMALL_FIREBALL, livingEntity, d, e, f, world, 0.3125F, 0.3125F);
    }

    public SmallFireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.SMALL_FIREBALL, d, e, f, g, h, i, world, 0.3125F, 0.3125F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ProjectileEntity.registerSchema(dataFixerUpper, "SmallFireball");
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.entity != null) {
                if (!hitResult.entity.isImmuneToFire()) {
                    boolean bl = hitResult.entity.takeDamage(DamageSource.fireball(this, this.shooter), 5.0F);
                    if (bl) {
                        this.damageEntity(this.shooter, hitResult.entity);
                        hitResult.entity.setOnFireFor(5);
                    }
                }
            } else {
                boolean bl2 = true;
                if (this.shooter != null && this.shooter instanceof MobEntity) {
                    bl2 = this.world.getGameRules().getBoolean("mobGriefing");
                }

                if (bl2) {
                    BlockPos blockPos = hitResult.getPos().offset(hitResult.face);
                    if (this.world.isAir(blockPos)) {
                        this.world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                    }
                }
            }

            this.remove();
        }
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return false;
    }
}


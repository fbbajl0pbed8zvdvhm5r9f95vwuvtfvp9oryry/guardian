package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class WitherSkullEntity extends ProjectileEntity {
    private static final DataAttribute<Boolean> CHARGED = SyncedData.registerSerializer(WitherSkullEntity.class, DataSerializers.BOOLEAN);

    public WitherSkullEntity(EntityType<? extends WitherSkullEntity> entityType, World world) {
        super(entityType, world);
    }

    public WitherSkullEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.WITHER_SKULL, livingEntity, d, e, f, world);
    }

    @Environment(EnvType.CLIENT)
    public WitherSkullEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.WITHER_SKULL, d, e, f, g, h, i, world);
    }

    @Override
    protected float getDrag() {
        return this.isCharged() ? 0.73F : super.getDrag();
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public float getBlastResistance(Explosion explosion, BlockView blockView, BlockPos blockPos, BlockState blockState, FluidState fluidState, float f) {
        return this.isCharged() && WitherEntity.canDestroy(blockState) ? Math.min(0.8F, f) : f;
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.getType() == HitResult.Type.ENTITY) {
                Entity entity = ((EntityHitResult)hitResult).getEntity();
                if (this.shooter != null) {
                    if (entity.takeDamage(DamageSource.mob(this.shooter), 8.0F)) {
                        if (entity.isAlive()) {
                            this.damageEntity(this.shooter, entity);
                        } else {
                            this.shooter.heal(5.0F);
                        }
                    }
                } else {
                    entity.takeDamage(DamageSource.MAGIC, 5.0F);
                }

                if (entity instanceof LivingEntity) {
                    int i = 0;
                    if (this.world.getDifficulty() == Difficulty.NORMAL) {
                        i = 10;
                    } else if (this.world.getDifficulty() == Difficulty.HARD) {
                        i = 40;
                    }

                    if (i > 0) {
                        ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 20 * i, 1));
                    }
                }
            }

            Explosion.C_0195050 c_0195050 = this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)
                ? Explosion.C_0195050.f_5680471
                : Explosion.C_0195050.f_7485344;
            this.world.explode(this, this.x, this.y, this.z, 1.0F, false, c_0195050);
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

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(CHARGED, false);
    }

    public boolean isCharged() {
        return this.syncedData.get(CHARGED);
    }

    public void setCharged(boolean bl) {
        this.syncedData.set(CHARGED, bl);
    }

    @Override
    protected boolean isBurning() {
        return false;
    }
}


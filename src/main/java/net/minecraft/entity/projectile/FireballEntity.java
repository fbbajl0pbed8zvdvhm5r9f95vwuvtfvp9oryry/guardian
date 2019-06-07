package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_3448969;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class FireballEntity extends C_3448969 {
    public int explosionPower = 1;

    public FireballEntity(EntityType<? extends FireballEntity> entityType, World world) {
        super(entityType, world);
    }

    @Environment(EnvType.CLIENT)
    public FireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.FIREBALL, d, e, f, g, h, i, world);
    }

    public FireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.FIREBALL, livingEntity, d, e, f, world);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.getType() == HitResult.Type.ENTITY) {
                Entity entity = ((EntityHitResult)hitResult).getEntity();
                entity.takeDamage(DamageSource.fireball(this, this.shooter), 6.0F);
                this.damageEntity(this.shooter, entity);
            }

            boolean bl = this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING);
            this.world.explode(null, this.x, this.y, this.z, this.explosionPower, bl, bl ? Explosion.C_0195050.f_5680471 : Explosion.C_0195050.f_7485344);
            this.remove();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("ExplosionPower", this.explosionPower);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("ExplosionPower", 99)) {
            this.explosionPower = nbtCompound.getInt("ExplosionPower");
        }
    }
}


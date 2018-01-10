package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FireballEntity extends ProjectileEntity {
    public int explosionPower = 1;

    public FireballEntity(World world) {
        super(EntityType.FIREBALL, world, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public FireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.FIREBALL, d, e, f, g, h, i, world, 1.0F, 1.0F);
    }

    public FireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.FIREBALL, livingEntity, d, e, f, world, 1.0F, 1.0F);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.entity != null) {
                hitResult.entity.takeDamage(DamageSource.fireball(this, this.shooter), 6.0F);
                this.damageEntity(this.shooter, hitResult.entity);
            }

            boolean bl = this.world.getGameRules().getBoolean("mobGriefing");
            this.world.explode(null, this.x, this.y, this.z, this.explosionPower, bl, bl);
            this.remove();
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ProjectileEntity.registerSchema(dataFixerUpper, "Fireball");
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


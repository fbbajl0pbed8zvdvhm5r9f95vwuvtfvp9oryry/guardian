package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FireballEntity extends ProjectileEntity {
    public int explosionPower = 1;

    public FireballEntity(World var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    public FireballEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
    }

    public FireballEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
    }

    @Override
    protected void onHit(HitResult var1) {
        if (!this.world.isClient) {
            if (var1.entity != null) {
                var1.entity.takeDamage(DamageSource.fireball(this, this.shooter), 6.0F);
                this.damageEntity(this.shooter, var1.entity);
            }

            boolean var2 = this.world.getGameRules().getBoolean("mobGriefing");
            this.world.explode(null, this.x, this.y, this.z, this.explosionPower, var2, var2);
            this.remove();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("ExplosionPower", this.explosionPower);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("ExplosionPower", 99)) {
            this.explosionPower = var1.getInt("ExplosionPower");
        }
    }
}


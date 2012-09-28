package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FireballEntity extends ProjectileEntity {
    public FireballEntity(World var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    public FireballEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
    }

    public FireballEntity(World var1, MobEntity var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
    }

    @Override
    protected void onHit(HitResult var1) {
        if (!this.world.isMultiplayer) {
            if (var1.entity != null) {
                var1.entity.takeDamage(DamageSource.fireball(this, this.shooter), 6);
            }

            this.world.explode(null, this.x, this.y, this.z, 1.0F, true, this.world.getGameRules().getBoolean("mobGriefing"));
            this.remove();
        }
    }
}


package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EnderPearlEntity extends ThrownEntity {
    public EnderPearlEntity(World var1) {
        super(var1);
    }

    public EnderPearlEntity(World var1, LivingEntity var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public EnderPearlEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void onCollision(HitResult var1) {
        LivingEntity var2 = this.getThrower();
        if (var1.entity != null) {
            var1.entity.takeDamage(DamageSource.thrown(this, var2), 0.0F);
        }

        for (int var3 = 0; var3 < 32; var3++) {
            this.world
                .addParticle(
                    ParticleType.PORTAL, this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian()
                );
        }

        if (!this.world.isClient) {
            if (var2 instanceof ServerPlayerEntity) {
                ServerPlayerEntity var5 = (ServerPlayerEntity)var2;
                if (var5.networkHandler.getConnection().isConnected() && var5.world == this.world && !var5.isSleeping()) {
                    if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean("doMobSpawning")) {
                        EndermiteEntity var4 = new EndermiteEntity(this.world);
                        var4.setPlayerSpawned(true);
                        var4.setPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
                        this.world.addEntity(var4);
                    }

                    if (var2.isRiding()) {
                        var2.startRiding(null);
                    }

                    var2.teleport(this.x, this.y, this.z);
                    var2.fallDistance = 0.0F;
                    var2.takeDamage(DamageSource.FALL, 5.0F);
                }
            }

            this.remove();
        }
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.getThrower();
        if (var1 != null && var1 instanceof PlayerEntity && !var1.isAlive()) {
            this.remove();
        } else {
            super.tick();
        }
    }
}


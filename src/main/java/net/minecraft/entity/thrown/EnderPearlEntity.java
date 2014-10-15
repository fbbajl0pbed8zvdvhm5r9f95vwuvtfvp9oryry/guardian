package net.minecraft.entity.thrown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class EnderPearlEntity extends ThrowableEntity {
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
    protected void onCollision(BlockHitResult var1) {
        LivingEntity var2 = this.getOwner();
        if (var1.entity != null) {
            var1.entity.damage(DamageSource.thrownProjectile(this, var2), 0.0F);
        }

        for (int var3 = 0; var3 < 32; var3++) {
            this.world
                .addParticle(
                    ParticleType.NETHER_PORTAL,
                    this.x,
                    this.y + this.random.nextDouble() * 2.0,
                    this.z,
                    this.random.nextGaussian(),
                    0.0,
                    this.random.nextGaussian()
                );
        }

        if (!this.world.isClient) {
            if (var2 instanceof ServerPlayerEntity) {
                ServerPlayerEntity var5 = (ServerPlayerEntity)var2;
                if (var5.networkHandler.getConnection().isOpen() && var5.world == this.world && !var5.isSleeping()) {
                    if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean("doMobSpawning")) {
                        EndermiteEntity var4 = new EndermiteEntity(this.world);
                        var4.setPlayerSpawned(true);
                        var4.refreshPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
                        this.world.spawnEntity(var4);
                    }

                    if (var2.hasVehicle()) {
                        var2.startRiding(null);
                    }

                    var2.refreshPositionAfterTeleport(this.x, this.y, this.z);
                    var2.fallDistance = 0.0F;
                    var2.damage(DamageSource.FALL, 5.0F);
                }
            }

            this.remove();
        }
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.getOwner();
        if (var1 != null && var1 instanceof PlayerEntity && !var1.isAlive()) {
            this.remove();
        } else {
            super.tick();
        }
    }
}


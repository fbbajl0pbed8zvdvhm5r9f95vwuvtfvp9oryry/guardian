package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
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
        if (var1.entity != null) {
            var1.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), 0.0F);
        }

        for (int var2 = 0; var2 < 32; var2++) {
            this.world
                .addParticle("portal", this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian());
        }

        if (!this.world.isMultiplayer) {
            if (this.getThrower() != null && this.getThrower() instanceof ServerPlayerEntity) {
                ServerPlayerEntity var3 = (ServerPlayerEntity)this.getThrower();
                if (var3.networkHandler.getConnection().isConnected() && var3.world == this.world) {
                    if (this.getThrower().isRiding()) {
                        this.getThrower().startRiding(null);
                    }

                    this.getThrower().teleport(this.x, this.y, this.z);
                    this.getThrower().fallDistance = 0.0F;
                    this.getThrower().takeDamage(DamageSource.FALL, 5.0F);
                }
            }

            this.remove();
        }
    }
}


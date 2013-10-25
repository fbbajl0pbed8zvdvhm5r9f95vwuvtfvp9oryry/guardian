package net.minecraft.entity.thrown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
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
        if (var1.entity != null) {
            var1.entity.damage(DamageSource.thrownProjectile(this, this.getOwner()), 0.0F);
        }

        for (int var2 = 0; var2 < 32; var2++) {
            this.world
                .spawnParticle("portal", this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian());
        }

        if (!this.world.isClient) {
            if (this.getOwner() != null && this.getOwner() instanceof ServerPlayerEntity) {
                ServerPlayerEntity var3 = (ServerPlayerEntity)this.getOwner();
                if (var3.networkHandler.getConnection().isOpen() && var3.world == this.world) {
                    if (this.getOwner().hasVehicle()) {
                        this.getOwner().startRiding(null);
                    }

                    this.getOwner().method_2577(this.x, this.y, this.z);
                    this.getOwner().fallDistance = 0.0F;
                    this.getOwner().damage(DamageSource.FALL, 5.0F);
                }
            }

            this.remove();
        }
    }
}


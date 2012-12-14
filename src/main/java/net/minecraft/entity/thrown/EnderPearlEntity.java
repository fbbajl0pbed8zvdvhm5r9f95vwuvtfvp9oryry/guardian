package net.minecraft.entity.thrown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class EnderPearlEntity extends ThrowableEntity {
    public EnderPearlEntity(World var1) {
        super(var1);
    }

    public EnderPearlEntity(World var1, MobEntity var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public EnderPearlEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void onCollision(BlockHitResult var1) {
        if (var1.entity != null) {
            var1.entity.damage(DamageSource.thrownProjectile(this, this.method_4585()), 0);
        }

        for (int var2 = 0; var2 < 32; var2++) {
            this.world
                .spawnParticle("portal", this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian());
        }

        if (!this.world.isClient) {
            if (this.method_4585() != null && this.method_4585() instanceof ServerPlayerEntity) {
                ServerPlayerEntity var3 = (ServerPlayerEntity)this.method_4585();
                if (!var3.field_2823.field_2895 && var3.world == this.world) {
                    this.method_4585().setPosition(this.x, this.y, this.z);
                    this.method_4585().fallDistance = 0.0F;
                    this.method_4585().damage(DamageSource.FALL, 5);
                }
            }

            this.remove();
        }
    }
}


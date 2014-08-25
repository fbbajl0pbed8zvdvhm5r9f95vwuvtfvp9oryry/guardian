package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class WitherSkullEntity extends ProjectileEntity {
    public WitherSkullEntity(World var1) {
        super(var1);
        this.setSize(0.3125F, 0.3125F);
    }

    public WitherSkullEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
        this.setSize(0.3125F, 0.3125F);
    }

    @Override
    protected float getDrag() {
        return this.isCharged() ? 0.73F : super.getDrag();
    }

    @Environment(EnvType.CLIENT)
    public WitherSkullEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.setSize(0.3125F, 0.3125F);
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public float getBlastResistance(Explosion var1, World var2, BlockPos var3, BlockState var4) {
        float var5 = super.getBlastResistance(var1, var2, var3, var4);
        if (this.isCharged()
            && var4.getBlock() != Blocks.BEDROCK
            && var4.getBlock() != Blocks.END_PORTAL
            && var4.getBlock() != Blocks.END_PORTAL_FRAME
            && var4.getBlock() != Blocks.COMMAND_BLOCK) {
            var5 = Math.min(0.8F, var5);
        }

        return var5;
    }

    @Override
    protected void onHit(HitResult var1) {
        if (!this.world.isClient) {
            if (var1.entity != null) {
                if (this.shooter != null) {
                    if (var1.entity.takeDamage(DamageSource.mob(this.shooter), 8.0F)) {
                        if (!var1.entity.isAlive()) {
                            this.shooter.heal(5.0F);
                        } else {
                            this.damageEntity(this.shooter, var1.entity);
                        }
                    }
                } else {
                    var1.entity.takeDamage(DamageSource.MAGIC, 5.0F);
                }

                if (var1.entity instanceof LivingEntity) {
                    byte var2 = 0;
                    if (this.world.getDifficulty() == Difficulty.NORMAL) {
                        var2 = 10;
                    } else if (this.world.getDifficulty() == Difficulty.HARD) {
                        var2 = 40;
                    }

                    if (var2 > 0) {
                        ((LivingEntity)var1.entity).addStatusEffect(new StatusEffectInstance(StatusEffect.WITHER.id, 20 * var2, 1));
                    }
                }
            }

            this.world.explode(this, this.x, this.y, this.z, 1.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
            this.remove();
        }
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(10, (byte)0);
    }

    public boolean isCharged() {
        return this.syncedData.getByte(10) == 1;
    }

    public void setCharged(boolean var1) {
        this.syncedData.update(10, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }
}


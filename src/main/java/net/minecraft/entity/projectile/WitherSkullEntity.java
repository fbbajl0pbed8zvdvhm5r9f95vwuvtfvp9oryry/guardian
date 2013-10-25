package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class WitherSkullEntity extends ExplosiveProjectileEntity {
    public WitherSkullEntity(World var1) {
        super(var1);
        this.setBounds(0.3125F, 0.3125F);
    }

    public WitherSkullEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
        this.setBounds(0.3125F, 0.3125F);
    }

    @Override
    protected float getDrag() {
        return this.isCharged() ? 0.73F : super.getDrag();
    }

    @Environment(EnvType.CLIENT)
    public WitherSkullEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.setBounds(0.3125F, 0.3125F);
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public float method_4444(Explosion var1, World var2, int var3, int var4, int var5, Block var6) {
        float var7 = super.method_4444(var1, var2, var3, var4, var5, var6);
        if (this.isCharged() && var6 != Blocks.BEDROCK && var6 != Blocks.END_PORTAL && var6 != Blocks.END_PORTAL_FRAME && var6 != Blocks.COMMAND_BLOCK) {
            var7 = Math.min(0.8F, var7);
        }

        return var7;
    }

    @Override
    protected void onEntityHit(BlockHitResult var1) {
        if (!this.world.isClient) {
            if (var1.entity != null) {
                if (this.target != null) {
                    if (var1.entity.damage(DamageSource.mob(this.target), 8.0F) && !var1.entity.isAlive()) {
                        this.target.heal(5.0F);
                    }
                } else {
                    var1.entity.damage(DamageSource.MAGIC, 5.0F);
                }

                if (var1.entity instanceof LivingEntity) {
                    byte var2 = 0;
                    if (this.world.difficulty == Difficulty.NORMAL) {
                        var2 = 10;
                    } else if (this.world.difficulty == Difficulty.HARD) {
                        var2 = 40;
                    }

                    if (var2 > 0) {
                        ((LivingEntity)var1.entity).addStatusEffect(new StatusEffectInstance(StatusEffect.WITHER.id, 20 * var2, 1));
                    }
                }
            }

            this.world.createExplosion(this, this.x, this.y, this.z, 1.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
            this.remove();
        }
    }

    @Override
    public boolean collides() {
        return false;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(10, (byte)0);
    }

    public boolean isCharged() {
        return this.dataTracker.getByte(10) == 1;
    }

    public void setCharged(boolean var1) {
        this.dataTracker.setProperty(10, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }
}


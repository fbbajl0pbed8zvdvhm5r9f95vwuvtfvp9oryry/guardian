package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SmallFireballEntity extends ExplosiveProjectileEntity {
    public SmallFireballEntity(World var1) {
        super(var1);
        this.setBounds(0.3125F, 0.3125F);
    }

    public SmallFireballEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
        this.setBounds(0.3125F, 0.3125F);
    }

    public SmallFireballEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.setBounds(0.3125F, 0.3125F);
    }

    @Override
    protected void onEntityHit(BlockHitResult var1) {
        if (!this.world.isClient) {
            if (var1.entity != null) {
                boolean var2 = var1.entity.damage(DamageSource.fire(this, this.target), 5.0F);
                if (var2) {
                    this.dealDamage(this.target, var1.entity);
                    if (!var1.entity.isFireImmune()) {
                        var1.entity.setOnFireFor(5);
                    }
                }
            } else {
                boolean var4 = true;
                if (this.target != null && this.target instanceof MobEntity) {
                    var4 = this.world.getGameRules().getBoolean("mobGriefing");
                }

                if (var4) {
                    BlockPos var3 = var1.getBlockPos().offset(var1.direction);
                    if (this.world.isAir(var3)) {
                        this.world.setBlockState(var3, Blocks.FIRE.getDefaultState());
                    }
                }
            }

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
}


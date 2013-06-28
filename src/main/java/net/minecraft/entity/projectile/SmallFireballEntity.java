package net.minecraft.entity.projectile;

import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.hit.BlockHitResult;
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
                if (!var1.entity.isFireImmune() && var1.entity.damage(DamageSource.fire(this, this.target), 5.0F)) {
                    var1.entity.setOnFireFor(5);
                }
            } else {
                int var2 = var1.x;
                int var3 = var1.y;
                int var4 = var1.z;
                switch (var1.side) {
                    case 0:
                        var3--;
                        break;
                    case 1:
                        var3++;
                        break;
                    case 2:
                        var4--;
                        break;
                    case 3:
                        var4++;
                        break;
                    case 4:
                        var2--;
                        break;
                    case 5:
                        var2++;
                }

                if (this.world.isAir(var2, var3, var4)) {
                    this.world.method_4719(var2, var3, var4, Block.FIRE.id);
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


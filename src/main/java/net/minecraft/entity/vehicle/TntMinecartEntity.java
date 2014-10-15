package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntMinecartEntity extends MinecartEntity {
    private int fuseTicks = -1;

    public TntMinecartEntity(World var1) {
        super(var1);
    }

    public TntMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.TNT;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.TNT.defaultState();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuseTicks > 0) {
            this.fuseTicks--;
            this.world.addParticle(ParticleType.SMOKE_NORMAL, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        } else if (this.fuseTicks == 0) {
            this.explode(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        }

        if (this.collidingHorizontally) {
            double var1 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
            if (var1 >= 0.01F) {
                this.explode(var1);
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        Entity var3 = var1.getSource();
        if (var3 instanceof ArrowEntity) {
            ArrowEntity var4 = (ArrowEntity)var3;
            if (var4.isOnFire()) {
                this.explode(var4.velocityX * var4.velocityX + var4.velocityY * var4.velocityY + var4.velocityZ * var4.velocityZ);
            }
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        double var2 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
        if (!var1.isExplosive() && this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(new ItemStack(Blocks.TNT, 1), 0.0F);
        }

        if (var1.isFire() || var1.isExplosive() || var2 >= 0.01F) {
            this.explode(var2);
        }
    }

    protected void explode(double var1) {
        if (!this.world.isClient) {
            double var3 = Math.sqrt(var1);
            if (var3 > 5.0) {
                var3 = 5.0;
            }

            this.world.explode(this, this.x, this.y, this.z, (float)(4.0 + this.random.nextDouble() * 1.5 * var3), true);
            this.remove();
        }
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        if (var1 >= 3.0F) {
            float var3 = var1 / 10.0F;
            this.explode(var3 * var3);
        }

        super.takeFallDamage(var1, var2);
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.fuseTicks < 0) {
            this.prime();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 10) {
            this.prime();
        } else {
            super.doEvent(var1);
        }
    }

    public void prime() {
        this.fuseTicks = 80;
        if (!this.world.isClient) {
            this.world.doEntityEvent(this, (byte)10);
            if (!this.isSilent()) {
                this.world.playSound(this, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    public boolean isPrimed() {
        return this.fuseTicks > -1;
    }

    @Environment(EnvType.CLIENT)
    public int getFuseTicks() {
        return this.fuseTicks;
    }

    @Override
    public float getBlastResistance(Explosion var1, World var2, BlockPos var3, BlockState var4) {
        return !this.isPrimed() || !AbstractRailBlock.isRail(var4) && !AbstractRailBlock.isRail(var2, var3.up())
            ? super.getBlastResistance(var1, var2, var3, var4)
            : 0.0F;
    }

    @Override
    public boolean canExplodeBlock(Explosion var1, World var2, BlockPos var3, BlockState var4, float var5) {
        return !this.isPrimed() || !AbstractRailBlock.isRail(var4) && !AbstractRailBlock.isRail(var2, var3.up())
            ? super.canExplodeBlock(var1, var2, var3, var4, var5)
            : false;
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("TNTFuse", 99)) {
            this.fuseTicks = var1.getInt("TNTFuse");
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("TNTFuse", this.fuseTicks);
    }
}


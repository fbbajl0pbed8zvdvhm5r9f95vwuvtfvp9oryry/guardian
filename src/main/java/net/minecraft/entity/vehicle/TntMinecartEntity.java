package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntMinecartEntity extends AbstractMinecartEntity {
    private int fuseTicks = -1;

    public TntMinecartEntity(World var1) {
        super(var1);
    }

    public TntMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public int method_5417() {
        return 3;
    }

    @Override
    public Block method_5421() {
        return Blocks.TNT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuseTicks > 0) {
            this.fuseTicks--;
            this.world.spawnParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        } else if (this.fuseTicks == 0) {
            this.explode(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        }

        if (this.horizontalCollision) {
            double var1 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
            if (var1 >= 0.01F) {
                this.explode(var1);
            }
        }
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        double var2 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
        if (!var1.isExplosive()) {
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

            this.world.createExplosion(this, this.x, this.y, this.z, (float)(4.0 + this.random.nextDouble() * 1.5 * var3), true);
            this.remove();
        }
    }

    @Override
    protected void method_2490(float var1) {
        if (var1 >= 3.0F) {
            float var2 = var1 / 10.0F;
            this.explode(var2 * var2);
        }

        super.method_2490(var1);
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.fuseTicks < 0) {
            this.prime();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 10) {
            this.prime();
        } else {
            super.handleStatus(var1);
        }
    }

    public void prime() {
        this.fuseTicks = 80;
        if (!this.world.isClient) {
            this.world.sendEntityStatus(this, (byte)10);
            this.world.playSound(this, "game.tnt.primed", 1.0F, 1.0F);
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
    public float method_4444(Explosion var1, World var2, int var3, int var4, int var5, Block var6) {
        return !this.isPrimed() || !AbstractRailBlock.isRail(var6) && !AbstractRailBlock.isRail(var2, var3, var4 + 1, var5)
            ? super.method_4444(var1, var2, var3, var4, var5, var6)
            : 0.0F;
    }

    @Override
    public boolean method_5379(Explosion var1, World var2, int var3, int var4, int var5, Block var6, float var7) {
        return !this.isPrimed() || !AbstractRailBlock.isRail(var6) && !AbstractRailBlock.isRail(var2, var3, var4 + 1, var5)
            ? super.method_5379(var1, var2, var3, var4, var5, var6, var7)
            : false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("TNTFuse", 99)) {
            this.fuseTicks = var1.getInt("TNTFuse");
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("TNTFuse", this.fuseTicks);
    }
}


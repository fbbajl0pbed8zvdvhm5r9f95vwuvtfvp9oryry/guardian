package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TntMinecartEntity extends MinecartEntity {
    private int fuseTicks = -1;

    public TntMinecartEntity(World var1) {
        super(var1);
    }

    public TntMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public int getMinecartType() {
        return 3;
    }

    @Override
    public Block getDefaultDisplayBlock() {
        return Block.TNT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuseTicks > 0) {
            this.fuseTicks--;
            this.world.addParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        } else if (this.fuseTicks == 0) {
            this.explode(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        }

        if (this.colliding) {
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
            this.dropItem(new ItemStack(Block.TNT, 1), 0.0F);
        }

        if (var1.isFire() || var1.isExplosive() || var2 >= 0.01F) {
            this.explode(var2);
        }
    }

    protected void explode(double var1) {
        if (!this.world.isMultiplayer) {
            this.world.explode(this, this.x, this.y, this.z, (float)(4.0 + this.random.nextDouble() * 1.5 * Math.sqrt(var1)), true);
            this.remove();
        }
    }

    @Override
    protected void moveOffRail(double var1) {
        if (this.onGround) {
            double var3 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
            if (var3 >= 0.1F) {
                this.explode(var3);
            }
        }

        super.moveOffRail(var1);
    }

    @Override
    protected void moveOnRail(int var1, int var2, int var3, double var4, double var6, int var8, int var9) {
        super.moveOnRail(var1, var2, var3, var4, var6, var8, var9);
        if (var8 == Block.ACTIVATOR_RAIL.id && (var9 & 8) != 0 && this.fuseTicks < 0) {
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
        if (!this.world.isMultiplayer) {
            this.world.doEntityEvent(this, (byte)10);
            this.world.playSound(this, "random.fuse", 1.0F, 1.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getFuseTicks() {
        return this.fuseTicks;
    }
}


package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class TntEntity extends Entity {
    public int fuseTimer = 0;
    private MobEntity field_6154;

    public TntEntity(World var1) {
        super(var1);
        this.inanimate = true;
        this.setBounds(0.98F, 0.98F);
        this.heightOffset = this.height / 2.0F;
    }

    public TntEntity(World var1, double var2, double var4, double var6, MobEntity var8) {
        this(var1);
        this.updatePosition(var2, var4, var6);
        float var9 = (float)(Math.random() * (float) Math.PI * 2.0);
        this.velocityX = -((float)Math.sin(var9)) * 0.02F;
        this.velocityY = 0.2F;
        this.velocityZ = -((float)Math.cos(var9)) * 0.02F;
        this.fuseTimer = 80;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
        this.field_6154 = var8;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.velocityY -= 0.04F;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
            this.velocityY *= -0.5;
        }

        if (this.fuseTimer-- <= 0) {
            this.remove();
            if (!this.world.isClient) {
                this.explode();
            }
        } else {
            this.world.spawnParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        }
    }

    private void explode() {
        float var1 = 4.0F;
        this.world.createExplosion(this, this.x, this.y, this.z, var1, true);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        var1.putByte("Fuse", (byte)this.fuseTimer);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        this.fuseTimer = var1.getByte("Fuse");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    public MobEntity method_5440() {
        return this.field_6154;
    }
}


package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class PrimedTntEntity extends Entity {
    public int fuseTimer = 0;
    private LivingEntity igniter;

    public PrimedTntEntity(World var1) {
        super(var1);
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.98F);
        this.eyeHeight = this.height / 2.0F;
    }

    public PrimedTntEntity(World var1, double var2, double var4, double var6, LivingEntity var8) {
        this(var1);
        this.setPosition(var2, var4, var6);
        float var9 = (float)(Math.random() * (float) Math.PI * 2.0);
        this.velocityX = -((float)Math.sin(var9)) * 0.02F;
        this.velocityY = 0.2F;
        this.velocityZ = -((float)Math.cos(var9)) * 0.02F;
        this.fuseTimer = 80;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
        this.igniter = var8;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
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
            if (!this.world.isMultiplayer) {
                this.explode();
            }
        } else {
            this.world.addParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        }
    }

    private void explode() {
        float var1 = 4.0F;
        this.world.explode(this, this.x, this.y, this.z, var1, true);
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        var1.putByte("Fuse", (byte)this.fuseTimer);
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        this.fuseTimer = var1.getByte("Fuse");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    public LivingEntity getIgniter() {
        return this.igniter;
    }
}


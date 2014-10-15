package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FireworkRocketEntity extends Entity {
    private int life;
    private int lifeTime;

    public FireworkRocketEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.addEntry(8, 5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        return var1 < 4096.0;
    }

    public FireworkRocketEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1);
        this.life = 0;
        this.setBounds(0.25F, 0.25F);
        this.updatePosition(var2, var4, var6);
        byte var9 = 1;
        if (var8 != null && var8.hasNbt()) {
            this.dataTracker.setProperty(8, var8);
            NbtCompound var10 = var8.getNbt();
            NbtCompound var11 = var10.getCompound("Fireworks");
            if (var11 != null) {
                var9 += var11.getByte("Flight");
            }
        }

        this.velocityX = this.random.nextGaussian() * 0.001;
        this.velocityZ = this.random.nextGaussian() * 0.001;
        this.velocityY = 0.05;
        this.lifeTime = 10 * var9 + this.random.nextInt(6) + this.random.nextInt(7);
    }

    @Override
    public void tick() {
        this.prevTickX = this.x;
        this.prevTickY = this.y;
        this.prevTickZ = this.z;
        super.tick();
        this.velocityX *= 1.15;
        this.velocityZ *= 1.15;
        this.velocityY += 0.04;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(MathHelper.atan2(this.velocityY, var1) * 180.0 / (float) Math.PI);

        while (this.pitch - this.prevPitch < -180.0F) {
            this.prevPitch -= 360.0F;
        }

        while (this.pitch - this.prevPitch >= 180.0F) {
            this.prevPitch += 360.0F;
        }

        while (this.yaw - this.prevYaw < -180.0F) {
            this.prevYaw -= 360.0F;
        }

        while (this.yaw - this.prevYaw >= 180.0F) {
            this.prevYaw += 360.0F;
        }

        this.pitch = this.prevPitch + (this.pitch - this.prevPitch) * 0.2F;
        this.yaw = this.prevYaw + (this.yaw - this.prevYaw) * 0.2F;
        if (this.life == 0 && !this.isSilent()) {
            this.world.playSound(this, "fireworks.launch", 3.0F, 1.0F);
        }

        this.life++;
        if (this.world.isClient && this.life % 2 < 2) {
            this.world
                .addParticle(
                    ParticleType.FIREWORK_SPARK,
                    this.x,
                    this.y - 0.3,
                    this.z,
                    this.random.nextGaussian() * 0.05,
                    -this.velocityY * 0.5,
                    this.random.nextGaussian() * 0.05
                );
        }

        if (!this.world.isClient && this.life > this.lifeTime) {
            this.world.sendEntityStatus(this, (byte)17);
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.prevPitch == 0.0F && this.prevYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 17 && this.world.isClient) {
            ItemStack var2 = this.dataTracker.getStack(8);
            NbtCompound var3 = null;
            if (var2 != null && var2.hasNbt()) {
                var3 = var2.getNbt().getCompound("Fireworks");
            }

            this.world.addFireworkParticle(this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ, var3);
        }

        super.handleStatus(var1);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putInt("Life", this.life);
        var1.putInt("LifeTime", this.lifeTime);
        ItemStack var2 = this.dataTracker.getStack(8);
        if (var2 != null) {
            NbtCompound var3 = new NbtCompound();
            var2.toNbt(var3);
            var1.put("FireworksItem", var3);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.life = var1.getInt("Life");
        this.lifeTime = var1.getInt("LifeTime");
        NbtCompound var2 = var1.getCompound("FireworksItem");
        if (var2 != null) {
            ItemStack var3 = ItemStack.fromNbt(var2);
            if (var3 != null) {
                this.dataTracker.setProperty(8, var3);
            }
        }
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return super.getBrightnessAtEyes(var1);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return super.getLightmapCoordinates(var1);
    }
}


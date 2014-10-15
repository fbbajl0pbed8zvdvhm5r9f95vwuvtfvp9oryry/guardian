package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FireworksEntity extends Entity {
    private int age;
    private int maxAge;

    public FireworksEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.add(8, 5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        return var1 < 4096.0;
    }

    public FireworksEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1);
        this.age = 0;
        this.setSize(0.25F, 0.25F);
        this.setPosition(var2, var4, var6);
        byte var9 = 1;
        if (var8 != null && var8.hasNbt()) {
            this.syncedData.update(8, var8);
            NbtCompound var10 = var8.getNbt();
            NbtCompound var11 = var10.getCompound("Fireworks");
            if (var11 != null) {
                var9 += var11.getByte("Flight");
            }
        }

        this.velocityX = this.random.nextGaussian() * 0.001;
        this.velocityZ = this.random.nextGaussian() * 0.001;
        this.velocityY = 0.05;
        this.maxAge = 10 * var9 + this.random.nextInt(6) + this.random.nextInt(7);
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        this.velocityX *= 1.15;
        this.velocityZ *= 1.15;
        this.velocityY += 0.04;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, var1) * 180.0 / (float) Math.PI);

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
        this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
        if (this.age == 0 && !this.isSilent()) {
            this.world.playSound(this, "fireworks.launch", 3.0F, 1.0F);
        }

        this.age++;
        if (this.world.isClient && this.age % 2 < 2) {
            this.world
                .addParticle(
                    ParticleType.FIREWORKS_SPARK,
                    this.x,
                    this.y - 0.3,
                    this.z,
                    this.random.nextGaussian() * 0.05,
                    -this.velocityY * 0.5,
                    this.random.nextGaussian() * 0.05
                );
        }

        if (!this.world.isClient && this.age > this.maxAge) {
            this.world.doEntityEvent(this, (byte)17);
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(var1, var5) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 17 && this.world.isClient) {
            ItemStack var2 = this.syncedData.getItem(8);
            NbtCompound var3 = null;
            if (var2 != null && var2.hasNbt()) {
                var3 = var2.getNbt().getCompound("Fireworks");
            }

            this.world.addFireworksParticle(this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ, var3);
        }

        super.doEvent(var1);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putInt("Life", this.age);
        var1.putInt("LifeTime", this.maxAge);
        ItemStack var2 = this.syncedData.getItem(8);
        if (var2 != null) {
            NbtCompound var3 = new NbtCompound();
            var2.writeNbt(var3);
            var1.put("FireworksItem", var3);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.age = var1.getInt("Life");
        this.maxAge = var1.getInt("LifeTime");
        NbtCompound var2 = var1.getCompound("FireworksItem");
        if (var2 != null) {
            ItemStack var3 = ItemStack.fromNbt(var2);
            if (var3 != null) {
                this.syncedData.update(8, var3);
            }
        }
    }

    @Override
    public float getBrightness(float var1) {
        return super.getBrightness(var1);
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return super.getLightLevel(var1);
    }
}


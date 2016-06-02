package net.minecraft.entity;

import com.google.common.base.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FireworksEntity extends Entity {
    private static final DataAttribute<Optional<ItemStack>> FIREWORKS_ITEM = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.ITEM_STACK);
    private int age;
    private int maxAge;

    public FireworksEntity(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(FIREWORKS_ITEM, Optional.absent());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return d < 4096.0;
    }

    public FireworksEntity(World world, double d, double e, double f, @Nullable ItemStack itemStack) {
        super(world);
        this.age = 0;
        this.setSize(0.25F, 0.25F);
        this.setPosition(d, e, f);
        int i = 1;
        if (itemStack != null && itemStack.hasNbt()) {
            this.syncedData.set(FIREWORKS_ITEM, Optional.of(itemStack));
            NbtCompound nbtCompound = itemStack.getNbt();
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Fireworks");
            i += nbtCompound2.getByte("Flight");
        }

        this.velocityX = this.random.nextGaussian() * 0.001;
        this.velocityZ = this.random.nextGaussian() * 0.001;
        this.velocityY = 0.05;
        this.maxAge = 10 * i + this.random.nextInt(6) + this.random.nextInt(7);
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
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);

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
            this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_FIREWORK_LAUNCH, SoundCategory.AMBIENT, 3.0F, 1.0F);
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
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 17 && this.world.isClient) {
            ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM).orNull();
            NbtCompound nbtCompound = null;
            if (itemStack != null && itemStack.hasNbt()) {
                nbtCompound = itemStack.getNbt().getCompound("Fireworks");
            }

            this.world.addFireworksParticle(this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ, nbtCompound);
        }

        super.doEvent(b);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("FireworksRocketEntity", "FireworksItem"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Life", this.age);
        nbtCompound.putInt("LifeTime", this.maxAge);
        ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM).orNull();
        if (itemStack != null) {
            nbtCompound.put("FireworksItem", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.age = nbtCompound.getInt("Life");
        this.maxAge = nbtCompound.getInt("LifeTime");
        NbtCompound nbtCompound2 = nbtCompound.getCompound("FireworksItem");
        if (nbtCompound2 != null) {
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound2);
            if (itemStack != null) {
                this.syncedData.set(FIREWORKS_ITEM, Optional.of(itemStack));
            }
        }
    }

    @Override
    public float getBrightness(float f) {
        return super.getBrightness(f);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float f) {
        return super.getLightLevel(f);
    }

    @Override
    public boolean canBePunched() {
        return false;
    }
}


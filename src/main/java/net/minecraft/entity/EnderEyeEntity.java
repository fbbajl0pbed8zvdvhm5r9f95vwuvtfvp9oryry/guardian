package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_18206840;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public class EnderEyeEntity extends Entity implements C_18206840 {
    private static final DataAttribute<ItemStack> f_67914134 = SyncedData.registerSerializer(EnderEyeEntity.class, DataSerializers.ITEM_STACK);
    private double targetX;
    private double targetY;
    private double targetZ;
    private int lifespan;
    private boolean dropsItem;

    public EnderEyeEntity(EntityType<? extends EnderEyeEntity> entityType, World world) {
        super(entityType, world);
    }

    public EnderEyeEntity(World world, double d, double e, double f) {
        this(EntityType.EYE_OF_ENDER_SIGNAL, world);
        this.lifespan = 0;
        this.setPosition(d, e, f);
    }

    public void m_85121498(ItemStack itemStack) {
        if (itemStack.getItem() != Items.ENDER_EYE || itemStack.hasNbt()) {
            this.getSyncedData().set(f_67914134, Utils.make(itemStack.copy(), itemStackx -> itemStackx.setSize(1)));
        }
    }

    private ItemStack m_82064545() {
        return this.getSyncedData().get(f_67914134);
    }

    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.m_82064545();
        return itemStack.isEmpty() ? new ItemStack(Items.ENDER_EYE) : itemStack;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(f_67914134, ItemStack.EMPTY);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(e)) {
            e = 4.0;
        }

        e *= 64.0;
        return d < e * e;
    }

    public void setTarget(BlockPos blockPos) {
        double d = blockPos.getX();
        int i = blockPos.getY();
        double e = blockPos.getZ();
        double f = d - this.x;
        double g = e - this.z;
        float h = MathHelper.sqrt(f * f + g * g);
        if (h > 12.0F) {
            this.targetX = this.x + f / h * 12.0;
            this.targetZ = this.z + g / h * 12.0;
            this.targetY = this.y + 8.0;
        } else {
            this.targetX = d;
            this.targetY = i;
            this.targetZ = e;
        }

        this.lifespan = 0;
        this.dropsItem = this.random.nextInt(5) > 0;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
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

        this.pitch = MathHelper.m_59757993(0.2F, this.lastPitch, this.pitch);
        this.yaw = MathHelper.m_59757993(0.2F, this.lastYaw, this.yaw);
        if (!this.world.isClient) {
            double d = this.targetX - this.x;
            double e = this.targetZ - this.z;
            float g = (float)Math.sqrt(d * d + e * e);
            float h = (float)MathHelper.fastAtan2(e, d);
            double i = MathHelper.m_23874002(0.0025, f, g);
            if (g < 1.0F) {
                i *= 0.8;
                this.velocityY *= 0.8;
            }

            this.velocityX = Math.cos(h) * i;
            this.velocityZ = Math.sin(h) * i;
            if (this.y < this.targetY) {
                this.velocityY = this.velocityY + (1.0 - this.velocityY) * 0.015F;
            } else {
                this.velocityY = this.velocityY + (-1.0 - this.velocityY) * 0.015F;
            }
        }

        float j = 0.25F;
        if (this.isInWater()) {
            for (int k = 0; k < 4; k++) {
                this.world
                    .addParticle(
                        ParticleTypes.BUBBLE,
                        this.x - this.velocityX * 0.25,
                        this.y - this.velocityY * 0.25,
                        this.z - this.velocityZ * 0.25,
                        this.velocityX,
                        this.velocityY,
                        this.velocityZ
                    );
            }
        } else {
            this.world
                .addParticle(
                    ParticleTypes.PORTAL,
                    this.x - this.velocityX * 0.25 + this.random.nextDouble() * 0.6 - 0.3,
                    this.y - this.velocityY * 0.25 - 0.5,
                    this.z - this.velocityZ * 0.25 + this.random.nextDouble() * 0.6 - 0.3,
                    this.velocityX,
                    this.velocityY,
                    this.velocityZ
                );
        }

        if (!this.world.isClient) {
            this.setPosition(this.x, this.y, this.z);
            this.lifespan++;
            if (this.lifespan > 80 && !this.world.isClient) {
                this.playSound(SoundEvents.ENTITY_ENDEREYE_DEATH, 1.0F, 1.0F);
                this.remove();
                if (this.dropsItem) {
                    this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, this.getStatusEffect()));
                } else {
                    this.world.doEvent(2003, new BlockPos(this), 0);
                }
            }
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

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        ItemStack itemStack = this.m_82064545();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Item", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        this.m_85121498(itemStack);
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}


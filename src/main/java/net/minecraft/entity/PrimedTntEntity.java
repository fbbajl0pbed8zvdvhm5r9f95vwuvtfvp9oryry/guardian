package net.minecraft.entity;

import javax.annotation.Nullable;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.world.World;

public class PrimedTntEntity extends Entity {
    private static final DataAttribute<Integer> fuseTimer = SyncedData.registerSerializer(PrimedTntEntity.class, DataSerializers.INTEGER);
    @Nullable
    private LivingEntity igniter;
    private int fuse = 80;

    public PrimedTntEntity(EntityType<? extends PrimedTntEntity> entityType, World world) {
        super(entityType, world);
        this.blocksBuilding = true;
        this.immuneToFire = true;
    }

    public PrimedTntEntity(World world, double d, double e, double f, @Nullable LivingEntity livingEntity) {
        this(EntityType.TNT, world);
        this.setPosition(d, e, f);
        float g = (float)(Math.random() * (float) (Math.PI * 2));
        this.velocityX = -((float)Math.sin(g)) * 0.02F;
        this.velocityY = 0.2F;
        this.velocityZ = -((float)Math.cos(g)) * 0.02F;
        this.setFuseTimer(80);
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
        this.igniter = livingEntity;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(fuseTimer, 80);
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
        if (!this.isNoGravity()) {
            this.velocityY -= 0.04F;
        }

        this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
            this.velocityY *= -0.5;
        }

        this.fuse--;
        if (this.fuse <= 0) {
            this.remove();
            if (!this.world.isClient) {
                this.explode();
            }
        } else {
            this.checkWaterState();
            this.world.addParticle(ParticleTypes.SMOKE, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        }
    }

    private void explode() {
        float f = 4.0F;
        this.world.explode(this, this.x, this.y + this.m_94915055() / 16.0F, this.z, 4.0F, true);
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("Fuse", (short)this.getFuse());
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        this.setFuseTimer(nbtCompound.getShort("Fuse"));
    }

    @Nullable
    public LivingEntity getIgniter() {
        return this.igniter;
    }

    @Override
    protected float m_42089492(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.0F;
    }

    public void setFuseTimer(int i) {
        this.syncedData.set(fuseTimer, i);
        this.fuse = i;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (fuseTimer.equals(dataAttribute)) {
            this.fuse = this.getFuseTimer();
        }
    }

    public int getFuseTimer() {
        return this.syncedData.get(fuseTimer);
    }

    public int getFuse() {
        return this.fuse;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}


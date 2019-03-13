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
import net.minecraft.unmapped.C_7147563;
import net.minecraft.unmapped.C_9864909;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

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
        double g = world.random.nextDouble() * (float) (Math.PI * 2);
        this.m_3016726(-Math.sin(g) * 0.02, 0.2F, -Math.cos(g) * 0.02);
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
            this.m_5189207(this.m_9899189().add(0.0, -0.04, 0.0));
        }

        this.move(MoverType.SELF, this.m_9899189());
        this.m_5189207(this.m_9899189().scale(0.98));
        if (this.onGround) {
            this.m_5189207(this.m_9899189().m_7068480(0.7, -0.5, 0.7));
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
        this.world.explode(this, this.x, this.y + this.m_1368493() / 16.0F, this.z, 4.0F, Explosion.C_0195050.f_5989350);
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
    protected float m_8288492(C_7147563 c_7147563, C_9864909 c_9864909) {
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
    public Packet<?> m_6528338() {
        return new AddEntityS2CPacket(this);
    }
}


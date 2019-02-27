package net.minecraft.entity;

import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_18206840;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public class FireworksEntity extends Entity implements C_18206840, Dispensable {
    private static final DataAttribute<ItemStack> FIREWORKS_ITEM = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.ITEM_STACK);
    private static final DataAttribute<OptionalInt> ATTACHED_ENTITY_ID = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.f_81145490);
    private static final DataAttribute<Boolean> f_07002958 = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.BOOLEAN);
    private int age;
    private int maxAge;
    private LivingEntity attachedEntity;

    public FireworksEntity(EntityType<? extends FireworksEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(FIREWORKS_ITEM, ItemStack.EMPTY);
        this.syncedData.register(ATTACHED_ENTITY_ID, OptionalInt.empty());
        this.syncedData.register(f_07002958, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return d < 4096.0 && !this.isAttachedToEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d, double e, double f) {
        return super.shouldRender(d, e, f) && !this.isAttachedToEntity();
    }

    public FireworksEntity(World world, double d, double e, double f, ItemStack itemStack) {
        super(EntityType.FIREWORKS_ROCKET, world);
        this.age = 0;
        this.setPosition(d, e, f);
        int i = 1;
        if (!itemStack.isEmpty() && itemStack.hasNbt()) {
            this.syncedData.set(FIREWORKS_ITEM, itemStack.copy());
            i += itemStack.getOrCreateNbt("Fireworks").getByte("Flight");
        }

        this.m_32166403(this.random.nextGaussian() * 0.001, 0.05, this.random.nextGaussian() * 0.001);
        this.maxAge = 10 * i + this.random.nextInt(6) + this.random.nextInt(7);
    }

    public FireworksEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        this(world, livingEntity.x, livingEntity.y, livingEntity.z, itemStack);
        this.syncedData.set(ATTACHED_ENTITY_ID, OptionalInt.of(livingEntity.getNetworkId()));
        this.attachedEntity = livingEntity;
    }

    public FireworksEntity(World world, ItemStack itemStack, double d, double e, double f, boolean bl) {
        this(world, d, e, f, itemStack);
        this.syncedData.set(f_07002958, bl);
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        if (this.isAttachedToEntity()) {
            if (this.attachedEntity == null) {
                this.syncedData.get(ATTACHED_ENTITY_ID).ifPresent(i -> {
                    Entity entity = this.world.getEntity(i);
                    if (entity instanceof LivingEntity) {
                        this.attachedEntity = (LivingEntity)entity;
                    }
                });
            }

            if (this.attachedEntity != null) {
                if (this.attachedEntity.isFallFlying()) {
                    Vec3d vec3d = this.attachedEntity.getLookVector();
                    double d = 1.5;
                    double e = 0.1;
                    Vec3d vec3d2 = this.attachedEntity.m_94091929();
                    this.attachedEntity
                        .m_28162558(
                            vec3d2.add(
                                vec3d.x * 0.1 + (vec3d.x * 1.5 - vec3d2.x) * 0.5,
                                vec3d.y * 0.1 + (vec3d.y * 1.5 - vec3d2.y) * 0.5,
                                vec3d.z * 0.1 + (vec3d.z * 1.5 - vec3d2.z) * 0.5
                            )
                        );
                }

                this.setPosition(this.attachedEntity.x, this.attachedEntity.y, this.attachedEntity.z);
                this.m_28162558(this.attachedEntity.m_94091929());
            }
        } else {
            if (!this.m_56927515()) {
                this.m_28162558(this.m_94091929().m_17023014(1.15, 1.0, 1.15).add(0.0, 0.04, 0.0));
            }

            this.move(MoverType.SELF, this.m_94091929());
        }

        Vec3d vec3d3 = this.m_94091929();
        HitResult hitResult = ProjectileUtils.m_00548717(
            this,
            this.getShape().m_78709828(vec3d3).expand(1.0),
            entity -> !entity.isSpectator() && entity.isAlive() && entity.hasCollision(),
            C_17247191.C_72602206.COLLIDER,
            true
        );
        if (!this.noClip) {
            this.m_79790225(hitResult);
            this.velocityDirty = true;
        }

        float f = MathHelper.sqrt(m_23572928(vec3d3));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d3.x, vec3d3.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d3.y, f) * 180.0F / (float)Math.PI);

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
        if (this.age == 0 && !this.isSilent()) {
            this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_FIREWORK_LAUNCH, SoundCategory.AMBIENT, 3.0F, 1.0F);
        }

        this.age++;
        if (this.world.isClient && this.age % 2 < 2) {
            this.world
                .addParticle(
                    ParticleTypes.FIREWORK,
                    this.x,
                    this.y - 0.3,
                    this.z,
                    this.random.nextGaussian() * 0.05,
                    -this.m_94091929().y * 0.5,
                    this.random.nextGaussian() * 0.05
                );
        }

        if (!this.world.isClient && this.age > this.maxAge) {
            this.m_30191994();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.m_32166403(d, e, f);
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }
    }

    private void m_30191994() {
        this.world.doEntityEvent(this, (byte)17);
        this.explode();
        this.remove();
    }

    protected void m_79790225(HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY && !this.world.isClient) {
            this.m_30191994();
        } else if (this.colliding) {
            BlockPos blockPos;
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                blockPos = new BlockPos(((BlockHitResult)hitResult).getPos());
            } else {
                blockPos = new BlockPos(this);
            }

            this.world.getBlockState(blockPos).onEntityCollision(this.world, blockPos, this);
            this.m_30191994();
        }
    }

    private void explode() {
        float f = 0.0F;
        ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
        NbtCompound nbtCompound = itemStack.isEmpty() ? null : itemStack.getNbt("Fireworks");
        NbtList nbtList = nbtCompound != null ? nbtCompound.getList("Explosions", 10) : null;
        if (nbtList != null && !nbtList.isEmpty()) {
            f = 5.0F + nbtList.size() * 2;
        }

        if (f > 0.0F) {
            if (this.attachedEntity != null) {
                this.attachedEntity.takeDamage(DamageSource.FIREWORKS, 5.0F + nbtList.size() * 2);
            }

            double d = 5.0;
            Vec3d vec3d = new Vec3d(this.x, this.y, this.z);

            for (LivingEntity livingEntity : this.world.m_64906942(LivingEntity.class, this.getShape().expand(5.0))) {
                if (livingEntity != this.attachedEntity && !(this.squaredDistanceTo(livingEntity) > 25.0)) {
                    boolean bl = false;

                    for (int i = 0; i < 2; i++) {
                        Vec3d vec3d2 = new Vec3d(livingEntity.x, livingEntity.y + livingEntity.m_94915055() * 0.5 * i, livingEntity.z);
                        HitResult hitResult = this.world
                            .m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this));
                        if (hitResult.getType() == HitResult.Type.MISS) {
                            bl = true;
                            break;
                        }
                    }

                    if (bl) {
                        float g = f * (float)Math.sqrt((5.0 - this.distanceTo(livingEntity)) / 5.0);
                        livingEntity.takeDamage(DamageSource.FIREWORKS, g);
                    }
                }
            }
        }
    }

    private boolean isAttachedToEntity() {
        return this.syncedData.get(ATTACHED_ENTITY_ID).isPresent();
    }

    public boolean m_56927515() {
        return this.syncedData.get(f_07002958);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Life", this.age);
        nbtCompound.putInt("LifeTime", this.maxAge);
        ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
        if (!itemStack.isEmpty()) {
            nbtCompound.put("FireworksItem", itemStack.writeNbt(new NbtCompound()));
        }

        nbtCompound.putBoolean("ShotAtAngle", this.syncedData.get(f_07002958));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 17 && this.world.isClient) {
            ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
            NbtCompound nbtCompound = itemStack.isEmpty() ? null : itemStack.getNbt("Fireworks");
            Vec3d vec3d = this.m_94091929();
            this.world.addFireworksParticle(this.x, this.y, this.z, vec3d.x, vec3d.y, vec3d.z, nbtCompound);
        }

        super.doEvent(b);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.age = nbtCompound.getInt("Life");
        this.maxAge = nbtCompound.getInt("LifeTime");
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("FireworksItem"));
        if (!itemStack.isEmpty()) {
            this.syncedData.set(FIREWORKS_ITEM, itemStack);
        }

        if (nbtCompound.contains("ShotAtAngle")) {
            this.syncedData.set(f_07002958, nbtCompound.getBoolean("ShotAtAngle"));
        }
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
        return itemStack.isEmpty() ? new ItemStack(Items.FIREWORKS) : itemStack;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        float i = MathHelper.sqrt(d * d + e * e + f * f);
        d /= i;
        e /= i;
        f /= i;
        d += this.random.nextGaussian() * 0.0075F * h;
        e += this.random.nextGaussian() * 0.0075F * h;
        f += this.random.nextGaussian() * 0.0075F * h;
        d *= g;
        e *= g;
        f *= g;
        this.m_32166403(d, e, f);
    }

    @Override
    public void setVelocity(Entity entity, float f, float g, float h, float i, float j) {
        Vec3d vec3d = new Vec3d(
                -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0)),
                -MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0)),
                MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0))
            )
            .normalize()
            .add(this.random.nextGaussian() * 0.0075F * j, this.random.nextGaussian() * 0.0075F * j, this.random.nextGaussian() * 0.0075F * j);
        float k = MathHelper.sqrt(m_23572928(vec3d));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, k) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.age = 0;
        this.m_28162558(vec3d.add(entity.m_94091929()));
    }
}


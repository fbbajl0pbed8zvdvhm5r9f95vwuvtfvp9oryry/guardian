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
import net.minecraft.unmapped.C_5517963;
import net.minecraft.unmapped.C_8075157;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_5517963.class))
public class FireworksEntity extends Entity implements C_5517963, Dispensable {
    private static final DataAttribute<ItemStack> FIREWORKS_ITEM = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.ITEM_STACK);
    private static final DataAttribute<OptionalInt> ATTACHED_ENTITY_ID = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.f_3791518);
    private static final DataAttribute<Boolean> f_7887902 = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.BOOLEAN);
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
        this.syncedData.register(f_7887902, false);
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

        this.m_3016726(this.random.nextGaussian() * 0.001, 0.05, this.random.nextGaussian() * 0.001);
        this.maxAge = 10 * i + this.random.nextInt(6) + this.random.nextInt(7);
    }

    public FireworksEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        this(world, livingEntity.x, livingEntity.y, livingEntity.z, itemStack);
        this.syncedData.set(ATTACHED_ENTITY_ID, OptionalInt.of(livingEntity.getNetworkId()));
        this.attachedEntity = livingEntity;
    }

    public FireworksEntity(World world, ItemStack itemStack, double d, double e, double f, boolean bl) {
        this(world, d, e, f, itemStack);
        this.syncedData.set(f_7887902, bl);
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
                    Vec3d vec3d2 = this.attachedEntity.m_9899189();
                    this.attachedEntity
                        .m_5189207(
                            vec3d2.add(
                                vec3d.x * 0.1 + (vec3d.x * 1.5 - vec3d2.x) * 0.5,
                                vec3d.y * 0.1 + (vec3d.y * 1.5 - vec3d2.y) * 0.5,
                                vec3d.z * 0.1 + (vec3d.z * 1.5 - vec3d2.z) * 0.5
                            )
                        );
                }

                this.setPosition(this.attachedEntity.x, this.attachedEntity.y, this.attachedEntity.z);
                this.m_5189207(this.attachedEntity.m_9899189());
            }
        } else {
            if (!this.m_2132494()) {
                this.m_5189207(this.m_9899189().m_7068480(1.15, 1.0, 1.15).add(0.0, 0.04, 0.0));
            }

            this.move(MoverType.SELF, this.m_9899189());
        }

        Vec3d vec3d3 = this.m_9899189();
        HitResult hitResult = ProjectileUtils.m_3682976(
            this,
            this.getShape().m_1908384(vec3d3).expand(1.0),
            entity -> !entity.isSpectator() && entity.isAlive() && entity.hasCollision(),
            C_8075157.C_9353126.f_6681734,
            true
        );
        if (!this.noClip) {
            this.m_2140751(hitResult);
            this.velocityDirty = true;
        }

        float f = MathHelper.sqrt(m_5371521(vec3d3));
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

        this.pitch = MathHelper.m_0266501(0.2F, this.lastPitch, this.pitch);
        this.yaw = MathHelper.m_0266501(0.2F, this.lastYaw, this.yaw);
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
                    -this.m_9899189().y * 0.5,
                    this.random.nextGaussian() * 0.05
                );
        }

        if (!this.world.isClient && this.age > this.maxAge) {
            this.m_7240504();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.m_3016726(d, e, f);
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }
    }

    private void m_7240504() {
        this.world.doEntityEvent(this, (byte)17);
        this.explode();
        this.remove();
    }

    protected void m_2140751(HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY && !this.world.isClient) {
            this.m_7240504();
        } else if (this.colliding) {
            BlockPos blockPos;
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                blockPos = new BlockPos(((BlockHitResult)hitResult).getPos());
            } else {
                blockPos = new BlockPos(this);
            }

            this.world.getBlockState(blockPos).onEntityCollision(this.world, blockPos, this);
            this.m_7240504();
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

            for (LivingEntity livingEntity : this.world.m_8025410(LivingEntity.class, this.getShape().expand(5.0))) {
                if (livingEntity != this.attachedEntity && !(this.squaredDistanceTo(livingEntity) > 25.0)) {
                    boolean bl = false;

                    for (int i = 0; i < 2; i++) {
                        Vec3d vec3d2 = new Vec3d(livingEntity.x, livingEntity.y + livingEntity.m_1368493() * 0.5 * i, livingEntity.z);
                        HitResult hitResult = this.world
                            .m_0211792(new C_8075157(vec3d, vec3d2, C_8075157.C_9353126.f_6681734, C_8075157.C_2235948.f_9620361, this));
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

    public boolean m_2132494() {
        return this.syncedData.get(f_7887902);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Life", this.age);
        nbtCompound.putInt("LifeTime", this.maxAge);
        ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
        if (!itemStack.isEmpty()) {
            nbtCompound.put("FireworksItem", itemStack.writeNbt(new NbtCompound()));
        }

        nbtCompound.putBoolean("ShotAtAngle", this.syncedData.get(f_7887902));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 17 && this.world.isClient) {
            ItemStack itemStack = this.syncedData.get(FIREWORKS_ITEM);
            NbtCompound nbtCompound = itemStack.isEmpty() ? null : itemStack.getNbt("Fireworks");
            Vec3d vec3d = this.m_9899189();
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
            this.syncedData.set(f_7887902, nbtCompound.getBoolean("ShotAtAngle"));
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
    public Packet<?> m_6528338() {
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
        this.m_3016726(d, e, f);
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
        float k = MathHelper.sqrt(m_5371521(vec3d));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, k) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.age = 0;
        this.m_5189207(vec3d.add(entity.m_9899189()));
    }
}


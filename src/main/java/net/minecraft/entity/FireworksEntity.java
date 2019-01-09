package net.minecraft.entity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_18206840;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public class FireworksEntity extends Entity implements C_18206840 {
    private static final DataAttribute<ItemStack> FIREWORKS_ITEM = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.ITEM_STACK);
    private static final DataAttribute<Optional<UUID>> ATTACHED_ENTITY_ID = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.UUID);
    private static final DataAttribute<Boolean> f_07002958 = SyncedData.registerSerializer(FireworksEntity.class, DataSerializers.BOOLEAN);
    private static final Predicate<Entity> f_77573722 = EntityFilter.NOT_SPECTATOR.and(EntityFilter.ALIVE.and(Entity::hasCollision));
    private int age;
    private int maxAge;
    private LivingEntity attachedEntity;

    public FireworksEntity(World world) {
        super(EntityType.FIREWORKS_ROCKET, world);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(FIREWORKS_ITEM, ItemStack.EMPTY);
        this.syncedData.register(ATTACHED_ENTITY_ID, Optional.empty());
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
        this.setSize(0.25F, 0.25F);
        this.setPosition(d, e, f);
        int i = 1;
        if (!itemStack.isEmpty() && itemStack.hasNbt()) {
            this.syncedData.set(FIREWORKS_ITEM, itemStack.copy());
            i += itemStack.getOrCreateNbt("Fireworks").getByte("Flight");
        }

        this.velocityX = this.random.nextGaussian() * 0.001;
        this.velocityZ = this.random.nextGaussian() * 0.001;
        this.velocityY = 0.05;
        this.maxAge = 10 * i + this.random.nextInt(6) + this.random.nextInt(7);
    }

    public FireworksEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        this(world, livingEntity.x, livingEntity.y, livingEntity.z, itemStack);
        this.syncedData.set(ATTACHED_ENTITY_ID, Optional.of(livingEntity.getUuid()));
        this.attachedEntity = livingEntity;
    }

    public FireworksEntity(World world, ItemStack itemStack, double d, double e, double f, boolean bl) {
        this(world, d, e, f, itemStack);
        this.syncedData.set(f_07002958, bl);
    }

    public void m_69656500(Entity entity, float f, float g) {
        float h = -MathHelper.sin(f * (float) (Math.PI / 180.0)) * MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0));
        float i = -MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0));
        float j = MathHelper.cos(f * (float) (Math.PI / 180.0)) * MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0));
        float k = MathHelper.sqrt(h * h + i * i + j * j);
        h /= k;
        i /= k;
        j /= k;
        h = (float)(h + this.random.nextGaussian() * 0.0075F * g);
        i = (float)(i + this.random.nextGaussian() * 0.0075F * g);
        j = (float)(j + this.random.nextGaussian() * 0.0075F * g);
        this.velocityX = h;
        this.velocityY = i;
        this.velocityZ = j;
        float l = MathHelper.sqrt(h * h + j * j);
        this.yaw = (float)(MathHelper.fastAtan2(h, j) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(i, l) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.age = 0;
        this.velocityX = this.velocityX + entity.velocityX;
        this.velocityY = this.velocityY + entity.velocityY;
        this.velocityZ = this.velocityZ + entity.velocityZ;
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
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        if (this.isAttachedToEntity()) {
            if (this.attachedEntity == null) {
                UUID uUID = this.syncedData.get(ATTACHED_ENTITY_ID).orElse(null);
                Entity entity = this.world.getEntity(uUID);
                if (entity instanceof LivingEntity) {
                    this.attachedEntity = (LivingEntity)entity;
                }
            }

            if (this.attachedEntity != null) {
                if (this.attachedEntity.isFallFlying()) {
                    Vec3d vec3d = this.attachedEntity.getLookVector();
                    double d = 1.5;
                    double e = 0.1;
                    this.attachedEntity.velocityX = this.attachedEntity.velocityX + (vec3d.x * 0.1 + (vec3d.x * 1.5 - this.attachedEntity.velocityX) * 0.5);
                    this.attachedEntity.velocityY = this.attachedEntity.velocityY + (vec3d.y * 0.1 + (vec3d.y * 1.5 - this.attachedEntity.velocityY) * 0.5);
                    this.attachedEntity.velocityZ = this.attachedEntity.velocityZ + (vec3d.z * 0.1 + (vec3d.z * 1.5 - this.attachedEntity.velocityZ) * 0.5);
                }

                this.setPosition(this.attachedEntity.x, this.attachedEntity.y, this.attachedEntity.z);
                this.velocityX = this.attachedEntity.velocityX;
                this.velocityY = this.attachedEntity.velocityY;
                this.velocityZ = this.attachedEntity.velocityZ;
            }
        } else {
            if (!this.m_56927515()) {
                this.velocityX *= 1.15;
                this.velocityZ *= 1.15;
                this.velocityY += 0.04;
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
        }

        Vec3d vec3d2 = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d3 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.rayTrace(vec3d2, vec3d3, RayTraceFluidContext.NEVER, true, false);
        vec3d2 = new Vec3d(this.x, this.y, this.z);
        vec3d3 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (hitResult != null) {
            vec3d3 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
        }

        Entity entity2 = this.m_09326273(vec3d2, vec3d3);
        if (entity2 != null) {
            hitResult = new HitResult(entity2);
        }

        if (!this.noClip) {
            this.m_79790225(hitResult);
            this.velocityDirty = true;
        }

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
                    -this.velocityY * 0.5,
                    this.random.nextGaussian() * 0.05
                );
        }

        if (!this.world.isClient && this.age > this.maxAge) {
            this.m_30191994();
        }
    }

    private void m_30191994() {
        this.world.doEntityEvent(this, (byte)17);
        this.explode();
        this.remove();
    }

    protected void m_79790225(@Nullable HitResult hitResult) {
        if (hitResult != null && hitResult.entity != null && !this.world.isClient) {
            this.m_30191994();
        } else if (this.colliding) {
            BlockPos blockPos;
            if (hitResult != null) {
                blockPos = hitResult.getPos();
            } else {
                blockPos = new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y) + 0.2F, MathHelper.floor(this.z));
            }

            BlockState blockState = this.world.getBlockState(blockPos);
            if (!blockState.isAir()) {
                blockState.onEntityCollision(this.world, blockPos, this);
            }

            this.m_30191994();
        }
    }

    @Nullable
    protected Entity m_09326273(Vec3d vec3d, Vec3d vec3d2) {
        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0), f_77573722);
        double d = 0.0;

        for (Entity entity2 : list) {
            Box box = entity2.getShape().expand(0.3F);
            HitResult hitResult = box.clip(vec3d, vec3d2);
            if (hitResult != null) {
                double e = vec3d.squaredDistanceTo(hitResult.facePos);
                if (e < d || d == 0.0) {
                    entity = entity2;
                    d = e;
                }
            }
        }

        return entity;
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

            for (LivingEntity livingEntity : this.world.getEntities(LivingEntity.class, this.getShape().expand(5.0))) {
                if (livingEntity != this.attachedEntity && !(this.squaredDistanceTo(livingEntity) > 25.0)) {
                    boolean bl = false;

                    for (int i = 0; i < 2; i++) {
                        HitResult hitResult = this.world
                            .rayTrace(
                                vec3d,
                                new Vec3d(livingEntity.x, livingEntity.y + livingEntity.height * 0.5 * i, livingEntity.z),
                                RayTraceFluidContext.NEVER,
                                true,
                                false
                            );
                        if (hitResult == null || hitResult.type == HitResult.Type.MISS) {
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
        return this.syncedData.get(ATTACHED_ENTITY_ID).orElse(null) != null;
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
            this.world.addFireworksParticle(this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ, nbtCompound);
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
}


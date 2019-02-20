package net.minecraft.entity.projectile;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ShulkerBulletEntity extends Entity {
    private LivingEntity owner;
    private Entity target;
    @Nullable
    private Direction direction;
    private int steps;
    private double targetXDelta;
    private double targetYDelta;
    private double targetZDelta;
    @Nullable
    private UUID ownerUuid;
    private BlockPos ownerPos;
    @Nullable
    private UUID targetUuid;
    private BlockPos targetPos;

    public ShulkerBulletEntity(EntityType<? extends ShulkerBulletEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
    }

    @Environment(EnvType.CLIENT)
    public ShulkerBulletEntity(World world, double d, double e, double f, double g, double h, double i) {
        this(EntityType.SHULKER_BULLET, world);
        this.setPositionAndAngles(d, e, f, this.yaw, this.pitch);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
    }

    public ShulkerBulletEntity(World world, LivingEntity livingEntity, Entity entity, Direction.Axis axis) {
        this(EntityType.SHULKER_BULLET, world);
        this.owner = livingEntity;
        BlockPos blockPos = new BlockPos(livingEntity);
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getY() + 0.5;
        double f = blockPos.getZ() + 0.5;
        this.setPositionAndAngles(d, e, f, this.yaw, this.pitch);
        this.target = entity;
        this.direction = Direction.UP;
        this.chooseDirectionAxis(axis);
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        if (this.owner != null) {
            BlockPos blockPos = new BlockPos(this.owner);
            NbtCompound nbtCompound2 = NbtUtils.writeUuid(this.owner.getUuid());
            nbtCompound2.putInt("X", blockPos.getX());
            nbtCompound2.putInt("Y", blockPos.getY());
            nbtCompound2.putInt("Z", blockPos.getZ());
            nbtCompound.put("Owner", nbtCompound2);
        }

        if (this.target != null) {
            BlockPos blockPos2 = new BlockPos(this.target);
            NbtCompound nbtCompound3 = NbtUtils.writeUuid(this.target.getUuid());
            nbtCompound3.putInt("X", blockPos2.getX());
            nbtCompound3.putInt("Y", blockPos2.getY());
            nbtCompound3.putInt("Z", blockPos2.getZ());
            nbtCompound.put("Target", nbtCompound3);
        }

        if (this.direction != null) {
            nbtCompound.putInt("Dir", this.direction.getId());
        }

        nbtCompound.putInt("Steps", this.steps);
        nbtCompound.putDouble("TXD", this.targetXDelta);
        nbtCompound.putDouble("TYD", this.targetYDelta);
        nbtCompound.putDouble("TZD", this.targetZDelta);
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        this.steps = nbtCompound.getInt("Steps");
        this.targetXDelta = nbtCompound.getDouble("TXD");
        this.targetYDelta = nbtCompound.getDouble("TYD");
        this.targetZDelta = nbtCompound.getDouble("TZD");
        if (nbtCompound.contains("Dir", 99)) {
            this.direction = Direction.byId(nbtCompound.getInt("Dir"));
        }

        if (nbtCompound.contains("Owner", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Owner");
            this.ownerUuid = NbtUtils.readUuid(nbtCompound2);
            this.ownerPos = new BlockPos(nbtCompound2.getInt("X"), nbtCompound2.getInt("Y"), nbtCompound2.getInt("Z"));
        }

        if (nbtCompound.contains("Target", 10)) {
            NbtCompound nbtCompound3 = nbtCompound.getCompound("Target");
            this.targetUuid = NbtUtils.readUuid(nbtCompound3);
            this.targetPos = new BlockPos(nbtCompound3.getInt("X"), nbtCompound3.getInt("Y"), nbtCompound3.getInt("Z"));
        }
    }

    @Override
    protected void registerSyncedData() {
    }

    private void setDirection(@Nullable Direction direction) {
        this.direction = direction;
    }

    private void chooseDirectionAxis(@Nullable Direction.Axis axis) {
        double d = 0.5;
        BlockPos blockPos;
        if (this.target == null) {
            blockPos = new BlockPos(this).down();
        } else {
            d = this.target.m_94915055() * 0.5;
            blockPos = new BlockPos(this.target.x, this.target.y + d, this.target.z);
        }

        double e = blockPos.getX() + 0.5;
        double f = blockPos.getY() + d;
        double g = blockPos.getZ() + 0.5;
        Direction direction = null;
        if (blockPos.squaredDistanceToCenter(this.x, this.y, this.z) >= 4.0) {
            BlockPos blockPos3 = new BlockPos(this);
            List<Direction> list = Lists.newArrayList();
            if (axis != Direction.Axis.X) {
                if (blockPos3.getX() < blockPos.getX() && this.world.isAir(blockPos3.east())) {
                    list.add(Direction.EAST);
                } else if (blockPos3.getX() > blockPos.getX() && this.world.isAir(blockPos3.west())) {
                    list.add(Direction.WEST);
                }
            }

            if (axis != Direction.Axis.Y) {
                if (blockPos3.getY() < blockPos.getY() && this.world.isAir(blockPos3.up())) {
                    list.add(Direction.UP);
                } else if (blockPos3.getY() > blockPos.getY() && this.world.isAir(blockPos3.down())) {
                    list.add(Direction.DOWN);
                }
            }

            if (axis != Direction.Axis.Z) {
                if (blockPos3.getZ() < blockPos.getZ() && this.world.isAir(blockPos3.south())) {
                    list.add(Direction.SOUTH);
                } else if (blockPos3.getZ() > blockPos.getZ() && this.world.isAir(blockPos3.north())) {
                    list.add(Direction.NORTH);
                }
            }

            direction = Direction.pick(this.random);
            if (list.isEmpty()) {
                for (int i = 5; !this.world.isAir(blockPos3.offset(direction)) && i > 0; i--) {
                    direction = Direction.pick(this.random);
                }
            } else {
                direction = list.get(this.random.nextInt(list.size()));
            }

            e = this.x + direction.getOffsetX();
            f = this.y + direction.getOffsetY();
            g = this.z + direction.getOffsetZ();
        }

        this.setDirection(direction);
        double h = e - this.x;
        double j = f - this.y;
        double k = g - this.z;
        double l = MathHelper.sqrt(h * h + j * j + k * k);
        if (l == 0.0) {
            this.targetXDelta = 0.0;
            this.targetYDelta = 0.0;
            this.targetZDelta = 0.0;
        } else {
            this.targetXDelta = h / l * 0.15;
            this.targetYDelta = j / l * 0.15;
            this.targetZDelta = k / l * 0.15;
        }

        this.velocityDirty = true;
        this.steps = 10 + this.random.nextInt(5) * 10;
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        } else {
            super.tick();
            if (!this.world.isClient) {
                if (this.target == null && this.targetUuid != null) {
                    for (LivingEntity livingEntity : this.world
                        .m_64906942(LivingEntity.class, new Box(this.targetPos.add(-2, -2, -2), this.targetPos.add(2, 2, 2)))) {
                        if (livingEntity.getUuid().equals(this.targetUuid)) {
                            this.target = livingEntity;
                            break;
                        }
                    }

                    this.targetUuid = null;
                }

                if (this.owner == null && this.ownerUuid != null) {
                    for (LivingEntity livingEntity2 : this.world
                        .m_64906942(LivingEntity.class, new Box(this.ownerPos.add(-2, -2, -2), this.ownerPos.add(2, 2, 2)))) {
                        if (livingEntity2.getUuid().equals(this.ownerUuid)) {
                            this.owner = livingEntity2;
                            break;
                        }
                    }

                    this.ownerUuid = null;
                }

                if (this.target == null || !this.target.isAlive() || this.target instanceof PlayerEntity && ((PlayerEntity)this.target).isSpectator()) {
                    if (!this.isNoGravity()) {
                        this.velocityY -= 0.04;
                    }
                } else {
                    this.targetXDelta = MathHelper.clamp(this.targetXDelta * 1.025, -1.0, 1.0);
                    this.targetYDelta = MathHelper.clamp(this.targetYDelta * 1.025, -1.0, 1.0);
                    this.targetZDelta = MathHelper.clamp(this.targetZDelta * 1.025, -1.0, 1.0);
                    this.velocityX = this.velocityX + (this.targetXDelta - this.velocityX) * 0.2;
                    this.velocityY = this.velocityY + (this.targetYDelta - this.velocityY) * 0.2;
                    this.velocityZ = this.velocityZ + (this.targetZDelta - this.velocityZ) * 0.2;
                }

                HitResult hitResult = ProjectileUtils.m_95380894(this, true, false, this.owner, C_17247191.C_72602206.COLLIDER);
                if (hitResult.getType() != HitResult.Type.MISS) {
                    this.hitTarget(hitResult);
                }
            }

            this.setPosition(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            ProjectileUtils.rotateTowardsMovement(this, 0.5F);
            if (this.world.isClient) {
                this.world.addParticle(ParticleTypes.END_ROD, this.x - this.velocityX, this.y - this.velocityY + 0.15, this.z - this.velocityZ, 0.0, 0.0, 0.0);
            } else if (this.target != null && !this.target.removed) {
                if (this.steps > 0) {
                    this.steps--;
                    if (this.steps == 0) {
                        this.chooseDirectionAxis(this.direction == null ? null : this.direction.getAxis());
                    }
                }

                if (this.direction != null) {
                    BlockPos blockPos = new BlockPos(this);
                    Direction.Axis axis = this.direction.getAxis();
                    if (this.world.isSolidBlockingCube(blockPos.offset(this.direction))) {
                        this.chooseDirectionAxis(axis);
                    } else {
                        BlockPos blockPos2 = new BlockPos(this.target);
                        if (axis == Direction.Axis.X && blockPos.getX() == blockPos2.getX()
                            || axis == Direction.Axis.Z && blockPos.getZ() == blockPos2.getZ()
                            || axis == Direction.Axis.Y && blockPos.getY() == blockPos2.getY()) {
                            this.chooseDirectionAxis(axis);
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return d < 16384.0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    protected void hitTarget(HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            Entity entity = ((EntityHitResult)hitResult).getEntity();
            boolean bl = entity.takeDamage(DamageSource.projectile(this, this.owner).setProjectile(), 4.0F);
            if (bl) {
                this.damageEntity(this.owner, entity);
                if (entity instanceof LivingEntity) {
                    ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 200));
                }
            }
        } else {
            ((ServerWorld)this.world).addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 2, 0.2, 0.2, 0.2, 0.0);
            this.playSound(SoundEvents.ENTITY_SHULKER_BULLET_HIT, 1.0F, 1.0F);
        }

        this.remove();
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (!this.world.isClient) {
            this.playSound(SoundEvents.ENTITY_SHULKER_BULLET_HURT, 1.0F, 1.0F);
            ((ServerWorld)this.world).addParticle(ParticleTypes.CRIT, this.x, this.y, this.z, 15, 0.2, 0.2, 0.2, 0.0);
            this.remove();
        }

        return true;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}


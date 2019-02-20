package net.minecraft.entity.living.mob.monster.illager;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class EvokerFangsEntity extends Entity {
    private int warmupTicks;
    private boolean startedAttack;
    private int despawnTicks = 22;
    private boolean playingAnimation;
    private LivingEntity owner;
    private UUID ownerUuid;

    public EvokerFangsEntity(EntityType<? extends EvokerFangsEntity> entityType, World world) {
        super(entityType, world);
    }

    public EvokerFangsEntity(World world, double d, double e, double f, float g, int i, LivingEntity livingEntity) {
        this(EntityType.EVOCATION_FANGS, world);
        this.warmupTicks = i;
        this.setOwner(livingEntity);
        this.yaw = g * (180.0F / (float)Math.PI);
        this.setPosition(d, e, f);
    }

    @Override
    protected void registerSyncedData() {
    }

    public void setOwner(@Nullable LivingEntity livingEntity) {
        this.owner = livingEntity;
        this.ownerUuid = livingEntity == null ? null : livingEntity.getUuid();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUuid != null && this.world instanceof ServerWorld) {
            Entity entity = ((ServerWorld)this.world).getEntity(this.ownerUuid);
            if (entity instanceof LivingEntity) {
                this.owner = (LivingEntity)entity;
            }
        }

        return this.owner;
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        this.warmupTicks = nbtCompound.getInt("Warmup");
        if (nbtCompound.hasUuid("OwnerUUID")) {
            this.ownerUuid = nbtCompound.getUuid("OwnerUUID");
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Warmup", this.warmupTicks);
        if (this.ownerUuid != null) {
            nbtCompound.putUuid("OwnerUUID", this.ownerUuid);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            if (this.playingAnimation) {
                this.despawnTicks--;
                if (this.despawnTicks == 14) {
                    for (int i = 0; i < 12; i++) {
                        double d = this.x + (this.random.nextDouble() * 2.0 - 1.0) * this.m_64705399() * 0.5;
                        double e = this.y + 0.05 + this.random.nextDouble();
                        double f = this.z + (this.random.nextDouble() * 2.0 - 1.0) * this.m_64705399() * 0.5;
                        double g = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
                        double h = 0.3 + this.random.nextDouble() * 0.3;
                        double j = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
                        this.world.addParticle(ParticleTypes.CRIT, d, e + 1.0, f, g, h, j);
                    }
                }
            }
        } else if (--this.warmupTicks < 0) {
            if (this.warmupTicks == -8) {
                for (LivingEntity livingEntity : this.world.m_64906942(LivingEntity.class, this.getShape().grown(0.2, 0.0, 0.2))) {
                    this.damage(livingEntity);
                }
            }

            if (!this.startedAttack) {
                this.world.doEntityEvent(this, (byte)4);
                this.startedAttack = true;
            }

            if (--this.despawnTicks < 0) {
                this.remove();
            }
        }
    }

    private void damage(LivingEntity livingEntity) {
        LivingEntity livingEntity2 = this.getOwner();
        if (livingEntity.isAlive() && !livingEntity.isInvulnerable() && livingEntity != livingEntity2) {
            if (livingEntity2 == null) {
                livingEntity.takeDamage(DamageSource.MAGIC, 6.0F);
            } else {
                if (livingEntity2.isAlliedTo(livingEntity)) {
                    return;
                }

                livingEntity.takeDamage(DamageSource.magic(this, livingEntity2), 6.0F);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        super.doEvent(b);
        if (b == 4) {
            this.playingAnimation = true;
            if (!this.isSilent()) {
                this.world
                    .playSound(
                        this.x,
                        this.y,
                        this.z,
                        SoundEvents.ENTITY_EVOCATION_FANGS_ATTACK,
                        this.getSoundCategory(),
                        1.0F,
                        this.random.nextFloat() * 0.2F + 0.85F,
                        false
                    );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getAnimationProgress(float f) {
        if (!this.playingAnimation) {
            return 0.0F;
        }

        int i = this.despawnTicks - 2;
        return i <= 0 ? 1.0F : 1.0F - (i - f) / 20.0F;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}


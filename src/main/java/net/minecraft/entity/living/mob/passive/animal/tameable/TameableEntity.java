package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.UserConverter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public abstract class TameableEntity extends AnimalEntity {
    protected static final DataAttribute<Byte> TAMEABLE_FLAGS = SyncedData.registerSerializer(TameableEntity.class, DataSerializers.BYTE);
    protected static final DataAttribute<Optional<UUID>> OWNER_UUID = SyncedData.registerSerializer(TameableEntity.class, DataSerializers.UUID);
    protected SitGoal sitGoal;

    protected TameableEntity(EntityType<? extends TameableEntity> entityType, World world) {
        super(entityType, world);
        this.onTamedChanged();
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TAMEABLE_FLAGS, (byte)0);
        this.syncedData.register(OWNER_UUID, Optional.empty());
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.getOwnerUuid() == null) {
            nbtCompound.putString("OwnerUUID", "");
        } else {
            nbtCompound.putString("OwnerUUID", this.getOwnerUuid().toString());
        }

        nbtCompound.putBoolean("Sitting", this.isSitting());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        String string;
        if (nbtCompound.contains("OwnerUUID", 8)) {
            string = nbtCompound.getString("OwnerUUID");
        } else {
            String string2 = nbtCompound.getString("Owner");
            string = UserConverter.convertMobOwner(this.getServer(), string2);
        }

        if (!string.isEmpty()) {
            try {
                this.setOwnerUuid(UUID.fromString(string));
                this.setTamed(true);
            } catch (Throwable throwable) {
                this.setTamed(false);
            }
        }

        if (this.sitGoal != null) {
            this.sitGoal.setEnabledWithOwner(nbtCompound.getBoolean("Sitting"));
        }

        this.setSitting(nbtCompound.getBoolean("Sitting"));
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return !this.isLeashed();
    }

    protected void addTamingParticles(boolean bl) {
        ParticleOptions particleOptions = ParticleTypes.HEART;
        if (!bl) {
            particleOptions = ParticleTypes.SMOKE;
        }

        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    this.y + 0.5 + this.random.nextFloat() * this.m_94915055(),
                    this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    d,
                    e,
                    f
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 7) {
            this.addTamingParticles(true);
        } else if (b == 6) {
            this.addTamingParticles(false);
        } else {
            super.doEvent(b);
        }
    }

    public boolean isTamed() {
        return (this.syncedData.get(TAMEABLE_FLAGS) & 4) != 0;
    }

    public void setTamed(boolean bl) {
        byte b = this.syncedData.get(TAMEABLE_FLAGS);
        if (bl) {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b | 4));
        } else {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b & -5));
        }

        this.onTamedChanged();
    }

    protected void onTamedChanged() {
    }

    public boolean isSitting() {
        return (this.syncedData.get(TAMEABLE_FLAGS) & 1) != 0;
    }

    public void setSitting(boolean bl) {
        byte b = this.syncedData.get(TAMEABLE_FLAGS);
        if (bl) {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b | 1));
        } else {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b & -2));
        }
    }

    @Nullable
    public UUID getOwnerUuid() {
        return this.syncedData.get(OWNER_UUID).orElse(null);
    }

    public void setOwnerUuid(@Nullable UUID uUID) {
        this.syncedData.set(OWNER_UUID, Optional.ofNullable(uUID));
    }

    public void setOwner(PlayerEntity playerEntity) {
        this.setTamed(true);
        this.setOwnerUuid(playerEntity.getUuid());
        if (playerEntity instanceof ServerPlayerEntity) {
            CriterionTriggers.TAME_ANIMAL.run((ServerPlayerEntity)playerEntity, this);
        }
    }

    @Nullable
    public LivingEntity getOwner() {
        try {
            UUID uUID = this.getOwnerUuid();
            return uUID == null ? null : this.world.getPlayer(uUID);
        } catch (IllegalArgumentException illegalArgumentException) {
            return null;
        }
    }

    @Override
    public boolean m_86340949(LivingEntity livingEntity) {
        return this.isOwner(livingEntity) ? false : super.m_86340949(livingEntity);
    }

    public boolean isOwner(LivingEntity livingEntity) {
        return livingEntity == this.getOwner();
    }

    public SitGoal getSitGoal() {
        return this.sitGoal;
    }

    public boolean shouldAttack(LivingEntity livingEntity, LivingEntity livingEntity2) {
        return true;
    }

    @Override
    public AbstractTeam getTeam() {
        if (this.isTamed()) {
            LivingEntity livingEntity = this.getOwner();
            if (livingEntity != null) {
                return livingEntity.getTeam();
            }
        }

        return super.getTeam();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.isTamed()) {
            LivingEntity livingEntity = this.getOwner();
            if (entity == livingEntity) {
                return true;
            }

            if (livingEntity != null) {
                return livingEntity.isAlliedTo(entity);
            }
        }

        return super.isAlliedTo(entity);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.world.isClient && this.world.getGameRules().getBoolean(GameRules.SHOW_DEATH_MESSAGES) && this.getOwner() instanceof ServerPlayerEntity) {
            this.getOwner().sendMessage(this.getDamageTracker().getDeathMessage());
        }

        super.die(damageSource);
    }
}


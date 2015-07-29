package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.UserConverter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

public abstract class TameableEntity extends AnimalEntity implements Tameable {
    protected static final int TAMEABLE_FLAGS = SyncedData.registerEntity(TameableEntity.class);
    protected static final int OWNER_UUID = SyncedData.registerEntity(TameableEntity.class);
    protected SitGoal sitGoal = new SitGoal(this);

    public TameableEntity(World world) {
        super(world);
        this.onTamedChanged();
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TAMEABLE_FLAGS, Byte.valueOf((byte)0));
        this.syncedData.register(OWNER_UUID, "");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.getOwnerName() == null) {
            nbtCompound.putString("OwnerUUID", "");
        } else {
            nbtCompound.putString("OwnerUUID", this.getOwnerName());
        }

        nbtCompound.putBoolean("Sitting", this.isSitting());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        String string = "";
        if (nbtCompound.contains("OwnerUUID", 8)) {
            string = nbtCompound.getString("OwnerUUID");
        } else {
            String string2 = nbtCompound.getString("Owner");
            string = UserConverter.convertMobOwner(string2);
        }

        if (!string.isEmpty()) {
            this.setOwnerName(string);
            this.setTamed(true);
        }

        this.sitGoal.setEnabledWithOwner(nbtCompound.getBoolean("Sitting"));
        this.setSitting(nbtCompound.getBoolean("Sitting"));
    }

    protected void addTamingParticles(boolean bl) {
        ParticleType particleType = ParticleType.HEART;
        if (!bl) {
            particleType = ParticleType.SMOKE_NORMAL;
        }

        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleType,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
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
        return (this.syncedData.getByte(TAMEABLE_FLAGS) & 4) != 0;
    }

    public void setTamed(boolean bl) {
        byte b = this.syncedData.getByte(TAMEABLE_FLAGS);
        if (bl) {
            this.syncedData.update(TAMEABLE_FLAGS, (byte)(b | 4));
        } else {
            this.syncedData.update(TAMEABLE_FLAGS, (byte)(b & -5));
        }

        this.onTamedChanged();
    }

    protected void onTamedChanged() {
    }

    public boolean isSitting() {
        return (this.syncedData.getByte(TAMEABLE_FLAGS) & 1) != 0;
    }

    public void setSitting(boolean bl) {
        byte b = this.syncedData.getByte(TAMEABLE_FLAGS);
        if (bl) {
            this.syncedData.update(TAMEABLE_FLAGS, (byte)(b | 1));
        } else {
            this.syncedData.update(TAMEABLE_FLAGS, (byte)(b & -2));
        }
    }

    @Override
    public String getOwnerName() {
        return this.syncedData.getString(OWNER_UUID);
    }

    public void setOwnerName(String string) {
        this.syncedData.update(OWNER_UUID, string);
    }

    public LivingEntity getOwner() {
        try {
            UUID uUID = UUID.fromString(this.getOwnerName());
            return uUID == null ? null : this.world.getPlayer(uUID);
        } catch (IllegalArgumentException illegalArgumentException) {
            return null;
        }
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
    public AbstractTeam getScoreboardTeam() {
        if (this.isTamed()) {
            LivingEntity livingEntity = this.getOwner();
            if (livingEntity != null) {
                return livingEntity.getScoreboardTeam();
            }
        }

        return super.getScoreboardTeam();
    }

    @Override
    public boolean isInSameTeam(LivingEntity livingEntity) {
        if (this.isTamed()) {
            LivingEntity livingEntity2 = this.getOwner();
            if (livingEntity == livingEntity2) {
                return true;
            }

            if (livingEntity2 != null) {
                return livingEntity2.isInSameTeam(livingEntity);
            }
        }

        return super.isInSameTeam(livingEntity);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.world.isClient
            && this.world.getGameRules().getBoolean("showDeathMessages")
            && this.hasCustomName()
            && this.getOwner() instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.getOwner()).sendMessage(this.getDamageTracker().getDeathMessage());
        }

        super.die(damageSource);
    }
}


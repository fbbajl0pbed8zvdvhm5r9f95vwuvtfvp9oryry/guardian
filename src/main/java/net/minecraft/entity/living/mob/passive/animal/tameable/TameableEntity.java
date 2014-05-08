package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.UserConverter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

public abstract class TameableEntity extends AnimalEntity implements Tameable {
    protected SitGoal sitGoal = new SitGoal(this);

    public TameableEntity(World var1) {
        super(var1);
        this.onTamedChanged();
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)0);
        this.syncedData.register(17, "");
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        if (this.getOwnerName() == null) {
            var1.putString("OwnerUUID", "");
        } else {
            var1.putString("OwnerUUID", this.getOwnerName());
        }

        var1.putBoolean("Sitting", this.isSitting());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        String var2 = "";
        if (var1.contains("OwnerUUID", 8)) {
            var2 = var1.getString("OwnerUUID");
        } else {
            String var3 = var1.getString("Owner");
            var2 = UserConverter.convertMobOwner(var3);
        }

        if (var2.length() > 0) {
            this.setOwnerName(var2);
            this.setTamed(true);
        }

        this.sitGoal.setEnabledWithOwner(var1.getBoolean("Sitting"));
        this.setSitting(var1.getBoolean("Sitting"));
    }

    protected void addTamingParticles(boolean var1) {
        ParticleType var2 = ParticleType.HEART;
        if (!var1) {
            var2 = ParticleType.SMOKE_NORMAL;
        }

        for (int var3 = 0; var3 < 7; var3++) {
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    var2,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    var4,
                    var6,
                    var8
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 7) {
            this.addTamingParticles(true);
        } else if (var1 == 6) {
            this.addTamingParticles(false);
        } else {
            super.doEvent(var1);
        }
    }

    public boolean isTamed() {
        return (this.syncedData.getByte(16) & 4) != 0;
    }

    public void setTamed(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 4));
        } else {
            this.syncedData.update(16, (byte)(var2 & -5));
        }

        this.onTamedChanged();
    }

    protected void onTamedChanged() {
    }

    public boolean isSitting() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setSitting(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 1));
        } else {
            this.syncedData.update(16, (byte)(var2 & -2));
        }
    }

    @Override
    public String getOwnerName() {
        return this.syncedData.getString(17);
    }

    public void setOwnerName(String var1) {
        this.syncedData.update(17, var1);
    }

    public LivingEntity getOwner() {
        try {
            UUID var1 = UUID.fromString(this.getOwnerName());
            return var1 == null ? null : this.world.getPlayer(var1);
        } catch (IllegalArgumentException var2) {
            return null;
        }
    }

    public boolean isOwner(LivingEntity var1) {
        return var1 == this.getOwner();
    }

    public SitGoal getSitGoal() {
        return this.sitGoal;
    }

    public boolean shouldAttack(LivingEntity var1, LivingEntity var2) {
        return true;
    }

    @Override
    public AbstractTeam getScoreboardTeam() {
        if (this.isTamed()) {
            LivingEntity var1 = this.getOwner();
            if (var1 != null) {
                return var1.getScoreboardTeam();
            }
        }

        return super.getScoreboardTeam();
    }

    @Override
    public boolean isInSameTeam(LivingEntity var1) {
        if (this.isTamed()) {
            LivingEntity var2 = this.getOwner();
            if (var1 == var2) {
                return true;
            }

            if (var2 != null) {
                return var2.isInSameTeam(var1);
            }
        }

        return super.isInSameTeam(var1);
    }

    @Override
    public void die(DamageSource var1) {
        if (!this.world.isClient
            && this.world.getGameRules().getBoolean("showDeathMessages")
            && this.hasCustomName()
            && this.getOwner() instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.getOwner()).sendMessage(this.getDamageTracker().getDeathMessage());
        }

        super.die(var1);
    }
}


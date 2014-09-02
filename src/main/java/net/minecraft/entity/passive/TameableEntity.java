package net.minecraft.entity.passive;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.world.World;

public abstract class TameableEntity extends AnimalEntity implements Tameable {
    protected SitGoal sitGoal = new SitGoal(this);

    public TameableEntity(World var1) {
        super(var1);
        this.onTamedChanged();
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
        this.dataTracker.track(17, "");
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.getOwnerId() == null) {
            var1.putString("OwnerUUID", "");
        } else {
            var1.putString("OwnerUUID", this.getOwnerId());
        }

        var1.putBoolean("Sitting", this.isSitting());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        String var2 = "";
        if (var1.contains("OwnerUUID", 8)) {
            var2 = var1.getString("OwnerUUID");
        } else {
            String var3 = var1.getString("Owner");
            var2 = ServerConfigHandler.getPlayerUuidByName(var3);
        }

        if (var2.length() > 0) {
            this.method_2713(var2);
            this.setTamed(true);
        }

        this.sitGoal.setEnabledWithOwner(var1.getBoolean("Sitting"));
        this.setSitting(var1.getBoolean("Sitting"));
    }

    protected void showEmoteParticle(boolean var1) {
        ParticleType var2 = ParticleType.HEART;
        if (!var1) {
            var2 = ParticleType.SMOKE;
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
    public void handleStatus(byte var1) {
        if (var1 == 7) {
            this.showEmoteParticle(true);
        } else if (var1 == 6) {
            this.showEmoteParticle(false);
        } else {
            super.handleStatus(var1);
        }
    }

    public boolean isTamed() {
        return (this.dataTracker.getByte(16) & 4) != 0;
    }

    public void setTamed(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 4));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -5));
        }

        this.onTamedChanged();
    }

    protected void onTamedChanged() {
    }

    public boolean isSitting() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setSitting(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -2));
        }
    }

    @Override
    public String getOwnerId() {
        return this.dataTracker.getString(17);
    }

    public void method_2713(String var1) {
        this.dataTracker.setProperty(17, var1);
    }

    public LivingEntity getOwner() {
        try {
            UUID var1 = UUID.fromString(this.getOwnerId());
            return var1 == null ? null : this.world.getPlayerByUuid(var1);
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

    public boolean canAttackWithOwner(LivingEntity var1, LivingEntity var2) {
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
    public void onKilled(DamageSource var1) {
        if (!this.world.isClient
            && this.world.getGameRules().getBoolean("showDeathMessages")
            && this.hasCustomName()
            && this.getOwner() instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.getOwner()).sendMessage(this.getDamageTracker().getDeathMessage());
        }

        super.onKilled(var1);
    }
}


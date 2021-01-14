package net.minecraft.world.entity;

import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public interface NeutralMob {
    int getRemainingPersistentAngerTime();

    void setRemainingPersistentAngerTime(int remainingPersistentAngerTime);

    @Nullable
    UUID getPersistentAngerTarget();

    void setPersistentAngerTarget(@Nullable UUID persistentAngerTarget);

    void startPersistentAngerTimer();

    default void addPersistentAngerSaveData(CompoundTag nbt) {
        nbt.putInt("AngerTime", this.getRemainingPersistentAngerTime());
        if (this.getPersistentAngerTarget() != null) {
            nbt.putUUID("AngryAt", this.getPersistentAngerTarget());
        }
    }

    default void readPersistentAngerSaveData(ServerLevel serverLevel, CompoundTag compound) {
        this.setRemainingPersistentAngerTime(compound.getInt("AngerTime"));
        if (!compound.hasUUID("AngryAt")) {
            this.setPersistentAngerTarget(null);
        } else {
            UUID uUID = compound.getUUID("AngryAt");
            this.setPersistentAngerTarget(uUID);
            Entity entity = serverLevel.getEntity(uUID);
            if (entity != null) {
                if (entity instanceof Mob) {
                    this.setLastHurtByMob((Mob)entity);
                }

                if (entity.getType() == EntityType.PLAYER) {
                    this.setLastHurtByPlayer((Player)entity);
                }
            }
        }
    }

    default void updatePersistentAnger(ServerLevel serverLevel, boolean updateAnger) {
        LivingEntity livingEntity = this.getTarget();
        UUID uUID = this.getPersistentAngerTarget();
        if ((livingEntity == null || livingEntity.isDeadOrDying()) && uUID != null && serverLevel.getEntity(uUID) instanceof Mob) {
            this.stopBeingAngry();
        } else {
            if (livingEntity != null && !Objects.equals(uUID, livingEntity.getUUID())) {
                this.setPersistentAngerTarget(livingEntity.getUUID());
                this.startPersistentAngerTimer();
            }

            if (this.getRemainingPersistentAngerTime() > 0 && (livingEntity == null || livingEntity.getType() != EntityType.PLAYER || !updateAnger)) {
                this.setRemainingPersistentAngerTime(this.getRemainingPersistentAngerTime() - 1);
                if (this.getRemainingPersistentAngerTime() == 0) {
                    this.stopBeingAngry();
                }
            }
        }
    }

    default boolean isAngryAt(LivingEntity target) {
        if (!EntitySelector.ATTACK_ALLOWED.test(target)) {
            return false;
        } else {
            return target.getType() == EntityType.PLAYER && this.isAngryAtAllPlayers(target.level)
                ? true
                : target.getUUID().equals(this.getPersistentAngerTarget());
        }
    }

    default boolean isAngryAtAllPlayers(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER) && this.isAngry() && this.getPersistentAngerTarget() == null;
    }

    default boolean isAngry() {
        return this.getRemainingPersistentAngerTime() > 0;
    }

    default void playerDied(Player player) {
        if (player.level.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)) {
            if (player.getUUID().equals(this.getPersistentAngerTarget())) {
                this.stopBeingAngry();
            }
        }
    }

    default void forgetCurrentTargetAndRefreshUniversalAnger() {
        this.stopBeingAngry();
        this.startPersistentAngerTimer();
    }

    default void stopBeingAngry() {
        this.setLastHurtByMob(null);
        this.setPersistentAngerTarget(null);
        this.setTarget(null);
        this.setRemainingPersistentAngerTime(0);
    }

    /**
     * Hint to AI tasks that we were attacked by the passed EntityLivingBase and should retaliate. Is not guaranteed to change our actual active target (for example if we are currently busy attacking someone else)
     */
    void setLastHurtByMob(@Nullable LivingEntity livingEntity);

    void setLastHurtByPlayer(@Nullable Player player);

    /**
     * Sets the active target the Task system uses for tracking
     */
    void setTarget(@Nullable LivingEntity livingEntity);

    /**
     * Gets the active target the Task system uses for tracking
     */
    @Nullable
    LivingEntity getTarget();
}


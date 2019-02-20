package net.minecraft.entity.living.mob.monster;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ElderGuardianEntity extends GuardianEntity {
    public static final float f_71597251 = EntityType.ELDER_GUARDIAN.m_20079164() / EntityType.GUARDIAN.m_20079164();

    public ElderGuardianEntity(EntityType<? extends ElderGuardianEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent();
        if (this.wanderGoal != null) {
            this.wanderGoal.setInterval(400);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(8.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(80.0);
    }

    @Override
    public int getAttackChargeTime() {
        return 60;
    }

    @Environment(EnvType.CLIENT)
    public void setElderGhost() {
        this.spikesExtension = 1.0F;
        this.prevSpikesExtension = this.spikesExtension;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT : SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_ELDER_GUARDIAN_HURT : SoundEvents.ENTITY_ELDER_GUARDIAN_HURT_LAND;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH : SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH_LAND;
    }

    @Override
    protected SoundEvent getFlopSoundEvent() {
        return SoundEvents.ENTITY_ELDER_GUARDIAN_FLOP;
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        int i = 1200;
        if ((this.ticks + this.getNetworkId()) % 1200 == 0) {
            StatusEffect statusEffect = StatusEffects.MINING_FATIGUE;
            List<ServerPlayerEntity> list = ((ServerWorld)this.world)
                .m_18156285(serverPlayerEntityx -> this.squaredDistanceTo(serverPlayerEntityx) < 2500.0 && serverPlayerEntityx.interactionManager.isSurvival());
            int j = 2;
            int k = 6000;
            int l = 1200;

            for (ServerPlayerEntity serverPlayerEntity : list) {
                if (!serverPlayerEntity.hasStatusEffect(statusEffect)
                    || serverPlayerEntity.getEffectInstance(statusEffect).getAmplifier() < 2
                    || serverPlayerEntity.getEffectInstance(statusEffect).getDuration() < 1200) {
                    serverPlayerEntity.networkHandler.sendPacket(new GameEventS2CPacket(10, 0.0F));
                    serverPlayerEntity.addStatusEffect(new StatusEffectInstance(statusEffect, 6000, 2));
                }
            }
        }

        if (!this.m_75982436()) {
            this.m_31609154(new BlockPos(this), 16);
        }
    }
}


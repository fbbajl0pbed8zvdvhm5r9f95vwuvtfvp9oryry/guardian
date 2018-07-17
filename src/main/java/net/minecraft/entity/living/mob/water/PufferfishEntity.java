package net.minecraft.entity.living.mob.water;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class PufferfishEntity extends FishEntity {
    private static final DataAttribute<Integer> PUFF_STATE = SyncedData.registerSerializer(PufferfishEntity.class, DataSerializers.INTEGER);
    private int f_73618368;
    private int f_09480562;
    private static final Predicate<LivingEntity> TRIGGERS_DAMAGE = livingEntity -> {
        if (livingEntity == null) {
            return false;
        } else {
            return !(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).isSpectator() && !((PlayerEntity)livingEntity).isCreative()
                ? livingEntity.getMobType() != MobType.WATER
                : false;
        }
    };
    private float width = -1.0F;
    private float height;

    public PufferfishEntity(World world) {
        super(EntityType.PUFFERFISH, world);
        this.setSize(0.7F, 0.7F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(PUFF_STATE, 0);
    }

    public int getPuffState() {
        return this.syncedData.get(PUFF_STATE);
    }

    public void setPuffState(int i) {
        this.syncedData.set(PUFF_STATE, i);
        this.m_24774888(i);
    }

    private void m_24774888(int i) {
        float f = 1.0F;
        if (i == 1) {
            f = 0.7F;
        } else if (i == 0) {
            f = 0.5F;
        }

        this.m_74343228(f);
    }

    @Override
    protected final void setSize(float f, float g) {
        boolean bl = this.width > 0.0F;
        this.width = f;
        this.height = g;
        if (!bl) {
            this.m_74343228(1.0F);
        }
    }

    private void m_74343228(float f) {
        super.setSize(this.width * f, this.height * f);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        this.m_24774888(this.getPuffState());
        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("PuffState", this.getPuffState());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setPuffState(nbtCompound.getInt("PuffState"));
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.PUFFERFISH;
    }

    @Override
    protected ItemStack getBucketItem() {
        return new ItemStack(Items.PUFFERFISH_BUCKET);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(1, new PufferfishEntity.DamageNearbyEntitiesGoal(this));
    }

    @Override
    public void tick() {
        if (this.isAlive() && !this.world.isClient) {
            if (this.f_73618368 > 0) {
                if (this.getPuffState() == 0) {
                    this.playSound(SoundEvents.ENTITY_PUFFER_FISH_BLOW_UP, this.getSoundVolume(), this.getSoundPitch());
                    this.setPuffState(1);
                } else if (this.f_73618368 > 40 && this.getPuffState() == 1) {
                    this.playSound(SoundEvents.ENTITY_PUFFER_FISH_BLOW_UP, this.getSoundVolume(), this.getSoundPitch());
                    this.setPuffState(2);
                }

                this.f_73618368++;
            } else if (this.getPuffState() != 0) {
                if (this.f_09480562 > 60 && this.getPuffState() == 2) {
                    this.playSound(SoundEvents.ENTITY_PUFFER_FISH_BLOW_OUT, this.getSoundVolume(), this.getSoundPitch());
                    this.setPuffState(1);
                } else if (this.f_09480562 > 100 && this.getPuffState() == 1) {
                    this.playSound(SoundEvents.ENTITY_PUFFER_FISH_BLOW_OUT, this.getSoundVolume(), this.getSoundPitch());
                    this.setPuffState(0);
                }

                this.f_09480562++;
            }
        }

        super.tick();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.getPuffState() > 0) {
            for (MobEntity mobEntity : this.world.getEntitiesOfType(MobEntity.class, this.getShape().expand(0.3), TRIGGERS_DAMAGE)) {
                if (mobEntity.isAlive()) {
                    this.m_65936419(mobEntity);
                }
            }
        }
    }

    private void m_65936419(MobEntity mobEntity) {
        int i = this.getPuffState();
        if (mobEntity.takeDamage(DamageSource.mob(this), 1 + i)) {
            mobEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60 * i, 0));
            this.playSound(SoundEvents.ENTITY_PUFFER_FISH_STING, 1.0F, 1.0F);
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        int i = this.getPuffState();
        if (playerEntity instanceof ServerPlayerEntity && i > 0 && playerEntity.takeDamage(DamageSource.mob(this), 1 + i)) {
            ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new GameEventS2CPacket(9, 0.0F));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60 * i, 0));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PUFFER_FISH_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PUFFER_FISH_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_PUFFER_FISH_HURT;
    }

    @Override
    protected SoundEvent getFlopSOund() {
        return SoundEvents.ENTITY_PUFFER_FISH_FLOP;
    }

    static class DamageNearbyEntitiesGoal extends Goal {
        private final PufferfishEntity pufferfish;

        public DamageNearbyEntitiesGoal(PufferfishEntity pufferfishEntity) {
            this.pufferfish = pufferfishEntity;
        }

        @Override
        public boolean canStart() {
            List<LivingEntity> list = this.pufferfish
                .world
                .getEntitiesOfType(LivingEntity.class, this.pufferfish.getShape().expand(2.0), PufferfishEntity.TRIGGERS_DAMAGE);
            return !list.isEmpty();
        }

        @Override
        public void start() {
            this.pufferfish.f_73618368 = 1;
            this.pufferfish.f_09480562 = 0;
        }

        @Override
        public void stop() {
            this.pufferfish.f_73618368 = 0;
        }

        @Override
        public boolean shouldContinue() {
            List<LivingEntity> list = this.pufferfish
                .world
                .getEntitiesOfType(LivingEntity.class, this.pufferfish.getShape().expand(2.0), PufferfishEntity.TRIGGERS_DAMAGE);
            return !list.isEmpty();
        }
    }
}


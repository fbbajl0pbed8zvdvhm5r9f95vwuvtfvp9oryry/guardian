package net.minecraft.entity.living.mob.water;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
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
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (playerEntity instanceof ServerPlayerEntity && this.getPuffState() > 0) {
            if (playerEntity.takeDamage(DamageSource.mob(this), 3.0F)) {
                ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new GameEventS2CPacket(9, 0.0F));
            }

            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 140, 0));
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
        private PufferfishEntity pufferfish;

        public DamageNearbyEntitiesGoal(PufferfishEntity pufferfishEntity) {
            this.pufferfish = pufferfishEntity;
        }

        @Override
        public boolean canStart() {
            double d = 2.0;
            List<PlayerEntity> list = this.pufferfish
                .world
                .getEntitiesOfType(PlayerEntity.class, this.pufferfish.getShape().grown(2.0, 2.0, 2.0), EntityFilter.ALIVE);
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
            double d = 2.0;
            List<PlayerEntity> list = this.pufferfish
                .world
                .getEntitiesOfType(PlayerEntity.class, this.pufferfish.getShape().grown(2.0, 2.0, 2.0), EntityFilter.ALIVE);
            return !list.isEmpty();
        }
    }
}


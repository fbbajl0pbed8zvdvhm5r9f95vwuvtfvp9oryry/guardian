package net.minecraft.entity.living.mob.monster;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ZombieVillagerEntity extends ZombieEntity {
    private static final DataAttribute<Boolean> CONVERTING = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> PROFESSION = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.INTEGER);
    private int conversionTicks;
    private UUID converter;

    public ZombieVillagerEntity(World world) {
        super(EntityType.ZOMBIE_VILLAGER, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CONVERTING, false);
        this.syncedData.register(PROFESSION, 0);
    }

    public void setProfession(int i) {
        this.syncedData.set(PROFESSION, i);
    }

    public int getProfession() {
        return Math.max(this.syncedData.get(PROFESSION) % 6, 0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "zombie_villager");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Profession", this.getProfession());
        nbtCompound.putInt("ConversionTime", this.isConverting() ? this.conversionTicks : -1);
        if (this.converter != null) {
            nbtCompound.putUuid("ConversionPlayer", this.converter);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setProfession(nbtCompound.getInt("Profession"));
        if (nbtCompound.contains("ConversionTime", 99) && nbtCompound.getInt("ConversionTime") > -1) {
            this.startConverting(nbtCompound.hasUuid("ConversionPlayer") ? nbtCompound.getUuid("ConversionPlayer") : null, nbtCompound.getInt("ConversionTime"));
        }
    }

    @Override
    protected void initMoveGoals() {
        super.initMoveGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable ItemStack itemStack) {
        this.setProfession(this.world.random.nextInt(6));
        return super.initialize(localDifficulty, entityData, itemStack);
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.isConverting()) {
            int i = this.getConversionRate();
            this.conversionTicks -= i;
            if (this.conversionTicks <= 0) {
                this.finishConversion();
            }
        }

        super.tick();
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.GOLDEN_APPLE && this.hasStatusEffect(StatusEffects.WEAKNESS)) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            if (!this.world.isClient) {
                this.startConverting(playerEntity.getUuid(), this.random.nextInt(2401) + 3600);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected boolean canConvertInWater() {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return !this.isConverting();
    }

    public boolean isConverting() {
        return this.getSyncedData().get(CONVERTING);
    }

    protected void startConverting(@Nullable UUID uUID, int i) {
        this.converter = uUID;
        this.conversionTicks = i;
        this.getSyncedData().set(CONVERTING, true);
        this.removeStatusEffect(StatusEffects.WEAKNESS);
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, i, Math.min(this.world.getDifficulty().getId() - 1, 0)));
        this.world.doEntityEvent(this, (byte)16);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 16) {
            if (!this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5,
                        this.y + 0.5,
                        this.z + 0.5,
                        SoundEvents.ENTITY_ZOMBIE_VILLAGER_CURE,
                        this.getSoundCategory(),
                        1.0F + this.random.nextFloat(),
                        this.random.nextFloat() * 0.7F + 0.3F,
                        false
                    );
            }
        } else {
            super.doEvent(b);
        }
    }

    protected void finishConversion() {
        VillagerEntity villagerEntity = new VillagerEntity(this.world);
        villagerEntity.copyPositionAndRotationFrom(this);
        villagerEntity.setProfession(this.getProfession());
        villagerEntity.initialize(this.world.getLocalDifficulty(new BlockPos(villagerEntity)), null, null, false);
        villagerEntity.setConvertedZombie();
        if (this.isBaby()) {
            villagerEntity.setBreedingAge(-24000);
        }

        this.world.removeEntity(this);
        villagerEntity.setNoAi(this.isNoAi());
        if (this.hasCustomName()) {
            villagerEntity.setCustomName(this.getCustomName());
            villagerEntity.setCustomNameVisible(this.isCustomNameVisible());
        }

        this.world.addEntity(villagerEntity);
        if (this.converter != null) {
            PlayerEntity playerEntity = this.world.getPlayer(this.converter);
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.CURED_ZOMBIE_VILLAGER.run((ServerPlayerEntity)playerEntity, this, villagerEntity);
            }
        }

        villagerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
        this.world.doEvent(null, 1027, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
    }

    protected int getConversionRate() {
        int i = 1;
        if (this.random.nextFloat() < 0.01F) {
            int j = 0;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = (int)this.x - 4; k < (int)this.x + 4 && j < 14; k++) {
                for (int l = (int)this.y - 4; l < (int)this.y + 4 && j < 14; l++) {
                    for (int m = (int)this.z - 4; m < (int)this.z + 4 && j < 14; m++) {
                        Block block = this.world.getBlockState(mutable.set(k, l, m)).getBlock();
                        if (block == Blocks.IRON_BARS || block instanceof BedBlock) {
                            if (this.random.nextFloat() < 0.3F) {
                                i++;
                            }

                            j++;
                        }
                    }
                }
            }
        }

        return i;
    }

    @Override
    protected float getSoundPitch() {
        return this.isBaby()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 2.0F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_HURT;
    }

    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_DEATH;
    }

    @Override
    public SoundEvent getWalkingSound() {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_STEP;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.VILLAGER;
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return false;
    }
}


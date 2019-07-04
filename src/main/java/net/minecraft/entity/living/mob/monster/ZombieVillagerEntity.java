package net.minecraft.entity.living.mob.monster;

import com.mojang.datafixers.Dynamic;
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
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_0999955;
import net.minecraft.unmapped.C_2686800;
import net.minecraft.unmapped.C_5665176;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_7594746;
import net.minecraft.unmapped.C_8673367;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.village.trade.TradeOffers;

public class ZombieVillagerEntity extends ZombieEntity implements C_5665176 {
    private static final DataAttribute<Boolean> CONVERTING = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<C_8673367> PROFESSION = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.f_9230179);
    private int conversionTicks;
    private UUID converter;
    private NbtElement f_2855236;
    private NbtCompound f_1336985;
    private int f_6455419;

    public ZombieVillagerEntity(EntityType<? extends ZombieVillagerEntity> entityType, World world) {
        super(entityType, world);
        this.setProfession(this.m_4252004().m_7252422(Registry.f_6709405.pick(this.random)));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CONVERTING, false);
        this.syncedData.register(PROFESSION, new C_8673367(C_7594746.f_6284939, C_2686800.f_1799754, 1));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("VillagerData", this.m_4252004().m_6809710(NbtOps.INSTANCE));
        if (this.f_1336985 != null) {
            nbtCompound.put("Offers", this.f_1336985);
        }

        if (this.f_2855236 != null) {
            nbtCompound.put("Gossips", this.f_2855236);
        }

        nbtCompound.putInt("ConversionTime", this.isConverting() ? this.conversionTicks : -1);
        if (this.converter != null) {
            nbtCompound.putUuid("ConversionPlayer", this.converter);
        }

        nbtCompound.putInt("Xp", this.f_6455419);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("VillagerData", 10)) {
            this.setProfession(new C_8673367(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("VillagerData"))));
        }

        if (nbtCompound.contains("Offers", 10)) {
            this.f_1336985 = nbtCompound.getCompound("Offers");
        }

        if (nbtCompound.contains("Gossips", 10)) {
            this.f_2855236 = nbtCompound.getList("Gossips", 10);
        }

        if (nbtCompound.contains("ConversionTime", 99) && nbtCompound.getInt("ConversionTime") > -1) {
            this.startConverting(nbtCompound.hasUuid("ConversionPlayer") ? nbtCompound.getUuid("ConversionPlayer") : null, nbtCompound.getInt("ConversionTime"));
        }

        if (nbtCompound.contains("Xp", 3)) {
            this.f_6455419 = nbtCompound.getInt("Xp");
        }
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.isAlive() && this.isConverting()) {
            int i = this.getConversionRate();
            this.conversionTicks -= i;
            if (this.conversionTicks <= 0) {
                this.finishConversion((ServerWorld)this.world);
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
    public boolean canDespawn(double d) {
        return !this.isConverting();
    }

    public boolean isConverting() {
        return this.getSyncedData().get(CONVERTING);
    }

    private void startConverting(@Nullable UUID uUID, int i) {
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

    private void finishConversion(ServerWorld serverWorld) {
        VillagerEntity villagerEntity = EntityType.VILLAGER.create(serverWorld);
        villagerEntity.copyPositionAndRotationFrom(this);
        villagerEntity.setProfession(this.m_4252004());
        if (this.f_2855236 != null) {
            villagerEntity.m_7856005(this.f_2855236);
        }

        if (this.f_1336985 != null) {
            villagerEntity.m_3484943(new TradeOffers(this.f_1336985));
        }

        villagerEntity.m_1304220(this.f_6455419);
        villagerEntity.initialize(serverWorld, serverWorld.getLocalDifficulty(new BlockPos(villagerEntity)), C_6558498.f_8644224, null, null);
        if (this.isBaby()) {
            villagerEntity.setBreedingAge(-24000);
        }

        this.remove();
        villagerEntity.setNoAi(this.isNoAi());
        if (this.m_4298313()) {
            villagerEntity.setCustomName(this.getCustomName());
            villagerEntity.setCustomNameVisible(this.isCustomNameVisible());
        }

        serverWorld.addEntity(villagerEntity);
        if (this.converter != null) {
            PlayerEntity playerEntity = serverWorld.getPlayer(this.converter);
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.CURED_ZOMBIE_VILLAGER.run((ServerPlayerEntity)playerEntity, this, villagerEntity);
                serverWorld.m_5683213(C_0999955.f_1820506, playerEntity, villagerEntity);
            }
        }

        villagerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
        serverWorld.m_7298518(null, 1027, new BlockPos(this), 0);
    }

    private int getConversionRate() {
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

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    public void m_8881185(NbtCompound nbtCompound) {
        this.f_1336985 = nbtCompound;
    }

    public void m_9529831(NbtElement nbtElement) {
        this.f_2855236 = nbtElement;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.setProfession(this.m_4252004().m_1177841(C_7594746.m_9411193(worldAccess.getBiome(new BlockPos(this)))));
        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    public void setProfession(C_8673367 c_8673367) {
        C_8673367 c_86733672 = this.m_4252004();
        if (c_86733672.m_9965113() != c_8673367.m_9965113()) {
            this.f_1336985 = null;
        }

        this.syncedData.set(PROFESSION, c_8673367);
    }

    @Override
    public C_8673367 m_4252004() {
        return this.syncedData.get(PROFESSION);
    }

    public void m_0484701(int i) {
        this.f_6455419 = i;
    }
}


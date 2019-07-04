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
import net.minecraft.unmapped.C_12106340;
import net.minecraft.unmapped.C_21963375;
import net.minecraft.unmapped.C_29700699;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_56505508;
import net.minecraft.unmapped.C_79834421;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.village.trade.TradeOffers;

public class ZombieVillagerEntity extends ZombieEntity implements C_79834421 {
    private static final DataAttribute<Boolean> CONVERTING = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<C_56505508> PROFESSION = SyncedData.registerSerializer(ZombieVillagerEntity.class, DataSerializers.f_86631518);
    private int conversionTicks;
    private UUID converter;
    private NbtElement f_11129507;
    private NbtCompound f_16247873;
    private int f_21812849;

    public ZombieVillagerEntity(EntityType<? extends ZombieVillagerEntity> entityType, World world) {
        super(entityType, world);
        this.setProfession(this.m_18826860().m_68879866(Registry.VILLAGER_PROFESSION.pick(this.random)));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CONVERTING, false);
        this.syncedData.register(PROFESSION, new C_56505508(C_21963375.PLAINS, C_12106340.NONE, 1));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("VillagerData", this.m_18826860().m_87239259(NbtOps.INSTANCE));
        if (this.f_16247873 != null) {
            nbtCompound.put("Offers", this.f_16247873);
        }

        if (this.f_11129507 != null) {
            nbtCompound.put("Gossips", this.f_11129507);
        }

        nbtCompound.putInt("ConversionTime", this.isConverting() ? this.conversionTicks : -1);
        if (this.converter != null) {
            nbtCompound.putUuid("ConversionPlayer", this.converter);
        }

        nbtCompound.putInt("Xp", this.f_21812849);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("VillagerData", 10)) {
            this.setProfession(new C_56505508(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("VillagerData"))));
        }

        if (nbtCompound.contains("Offers", 10)) {
            this.f_16247873 = nbtCompound.getCompound("Offers");
        }

        if (nbtCompound.contains("Gossips", 10)) {
            this.f_11129507 = nbtCompound.getList("Gossips", 10);
        }

        if (nbtCompound.contains("ConversionTime", 99) && nbtCompound.getInt("ConversionTime") > -1) {
            this.startConverting(nbtCompound.hasUuid("ConversionPlayer") ? nbtCompound.getUuid("ConversionPlayer") : null, nbtCompound.getInt("ConversionTime"));
        }

        if (nbtCompound.contains("Xp", 3)) {
            this.f_21812849 = nbtCompound.getInt("Xp");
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
        villagerEntity.setProfession(this.m_18826860());
        if (this.f_11129507 != null) {
            villagerEntity.m_09473800(this.f_11129507);
        }

        if (this.f_16247873 != null) {
            villagerEntity.m_12349712(new TradeOffers(this.f_16247873));
        }

        villagerEntity.m_10473145(this.f_21812849);
        villagerEntity.initialize(serverWorld, serverWorld.getLocalDifficulty(new BlockPos(villagerEntity)), C_31453009.CONVERSION, null, null);
        if (this.isBaby()) {
            villagerEntity.setBreedingAge(-24000);
        }

        this.remove();
        villagerEntity.setNoAi(this.isNoAi());
        if (this.m_60429993()) {
            villagerEntity.setCustomName(this.getCustomName());
            villagerEntity.setCustomNameVisible(this.isCustomNameVisible());
        }

        serverWorld.addEntity(villagerEntity);
        if (this.converter != null) {
            PlayerEntity playerEntity = serverWorld.getPlayer(this.converter);
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.CURED_ZOMBIE_VILLAGER.run((ServerPlayerEntity)playerEntity, this, villagerEntity);
                serverWorld.m_13262732(C_29700699.ZOMBIE_VILLAGER_CURED, playerEntity, villagerEntity);
            }
        }

        villagerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
        serverWorld.m_92696259(null, 1027, new BlockPos(this), 0);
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

    public void m_61091289(NbtCompound nbtCompound) {
        this.f_16247873 = nbtCompound;
    }

    public void m_20295460(NbtElement nbtElement) {
        this.f_11129507 = nbtElement;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.setProfession(this.m_18826860().m_58774715(C_21963375.m_63439179(worldAccess.getBiome(new BlockPos(this)))));
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    public void setProfession(C_56505508 c_56505508) {
        C_56505508 c_565055082 = this.m_18826860();
        if (c_565055082.m_90064816() != c_56505508.m_90064816()) {
            this.f_16247873 = null;
        }

        this.syncedData.set(PROFESSION, c_56505508);
    }

    @Override
    public C_56505508 m_18826860() {
        return this.syncedData.get(PROFESSION);
    }

    public void m_15522834(int i) {
        this.f_21812849 = i;
    }
}


package net.minecraft.entity.living.mob.passive;

import com.mojang.datafixers.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowGolemGoal;
import net.minecraft.entity.ai.goal.FormCaravanGoal;
import net.minecraft.entity.ai.goal.GoToEntityGoal;
import net.minecraft.entity.ai.goal.LongDoorInteractGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RestrictOpenDoorGoal;
import net.minecraft.entity.ai.goal.StayIndoorsGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TradeWithVillagerGoal;
import net.minecraft.entity.ai.goal.VillagerFarmGoal;
import net.minecraft.entity.ai.goal.VillagerMatingGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_1227692;
import net.minecraft.unmapped.C_2686800;
import net.minecraft.unmapped.C_3178861;
import net.minecraft.unmapped.C_3677393;
import net.minecraft.unmapped.C_3982444;
import net.minecraft.unmapped.C_5466985;
import net.minecraft.unmapped.C_5665176;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_7594746;
import net.minecraft.unmapped.C_8673367;
import net.minecraft.unmapped.C_8688443;
import net.minecraft.unmapped.C_9609197;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_5665176.class))
public class VillagerEntity extends C_3178861 implements C_3677393, C_5665176 {
    private static final DataAttribute<C_8673367> VILLAGER_DATA = SyncedData.registerSerializer(VillagerEntity.class, DataSerializers.f_9230179);
    private static final C_8688443 f_3359542 = new C_8688443().m_6070274(16.0);
    private int profession;
    private int levelUpCountdown;
    private boolean levelUp;
    private String lastSuccessfulTradeCustomer;
    private boolean willing;
    private boolean mating;
    private boolean inCaravan;
    private Village village;
    private boolean convertedZombie;
    private boolean hasAgeDependentGoals;

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world) {
        this(entityType, world, C_7594746.f_6284939);
    }

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world, C_7594746 c_7594746) {
        super(entityType, world);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.setCanPickupLoot(true);
        this.setProfession(this.m_4252004().m_7252422(Registry.f_6709405.pick(this.random)));
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, ZombieEntity.class, 8.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, EvokerEntity.class, 12.0F, 0.8, 0.8));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VindicatorEntity.class, 8.0F, 0.8, 0.8));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VexEntity.class, 8.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, C_5466985.class, 15.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, IllusionerEntity.class, 12.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, C_9609197.class, 12.0F, 0.8, 0.8));
        this.goalSelector.addGoal(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.addGoal(1, new LookAtCustomerGoal(this));
        this.goalSelector.addGoal(2, new StayIndoorsGoal(this));
        this.goalSelector.addGoal(3, new RestrictOpenDoorGoal(this));
        this.goalSelector.addGoal(4, new LongDoorInteractGoal(this, true));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 0.6));
        this.goalSelector.addGoal(6, new VillagerMatingGoal(this));
        this.goalSelector.addGoal(7, new FollowGolemGoal(this));
        this.goalSelector.addGoal(9, new GoToEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(9, new TradeWithVillagerGoal(this));
        this.goalSelector.addGoal(9, new WaterAvoidingWanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    private void registerAgeDependentGoals() {
        if (!this.hasAgeDependentGoals) {
            this.hasAgeDependentGoals = true;
            if (this.isBaby()) {
                this.goalSelector.addGoal(8, new FormCaravanGoal(this, 0.32));
            } else if (this.m_4252004().m_9965113() == C_2686800.f_8752463) {
                this.goalSelector.addGoal(6, new VillagerFarmGoal(this, 0.6));
            }
        }
    }

    @Override
    protected void onGrowUp() {
        if (this.m_4252004().m_9965113() == C_2686800.f_8752463) {
            this.goalSelector.addGoal(8, new VillagerFarmGoal(this, 0.6));
        }

        super.onGrowUp();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
    }

    @Override
    protected void mobAiTick() {
        if (--this.profession <= 0) {
            BlockPos blockPos = new BlockPos(this);
            this.world.getVillages().markForUpdate(blockPos);
            this.profession = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(blockPos, 32);
            if (this.village == null) {
                this.m_8279466();
            } else {
                BlockPos blockPos2 = this.village.getCenter();
                this.m_0826963(blockPos2, this.village.getRadius());
                if (this.convertedZombie) {
                    this.convertedZombie = false;
                    this.village.updateAllReputations(5);
                }
            }
        }

        if (!this.m_5865958() && this.levelUpCountdown > 0) {
            this.levelUpCountdown--;
            if (this.levelUpCountdown <= 0) {
                if (this.levelUp) {
                    for (TradeOffer tradeOffer : this.getOffers()) {
                        if (tradeOffer.isDisabled()) {
                            tradeOffer.increaseMaxUses(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                        }
                    }

                    this.m_8823794();
                    this.levelUp = false;
                    if (this.village != null && this.lastSuccessfulTradeCustomer != null) {
                        this.world.doEntityEvent(this, (byte)14);
                        this.village.updateReputation(this.lastSuccessfulTradeCustomer, 1);
                    }
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0));
            }
        }

        super.mobAiTick();
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = itemStack.getItem() == Items.NAME_TAG;
        if (bl) {
            itemStack.interact(playerEntity, this, interactionHand);
            return true;
        }

        if (itemStack.getItem() != Items.VILLAGER_SPAWN_EGG && this.isAlive() && !this.m_5865958() && !this.isBaby()) {
            if (interactionHand == InteractionHand.MAIN_HAND) {
                playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
            }

            if (this.getOffers().isEmpty()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            if (!this.world.isClient && !this.f_3190629.isEmpty()) {
                if (this.village != null && this.village.m_4758922() != null && this.village.m_4758922().m_2915035()) {
                    this.world.doEntityEvent(this, (byte)42);
                } else {
                    this.setCustomer(playerEntity);
                    this.m_2251918(playerEntity, this.getDisplayName());
                }
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VILLAGER_DATA, new C_8673367(C_7594746.f_6284939, C_2686800.f_1799754, 1));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("VillagerData", this.m_4252004().m_6809710(NbtOps.INSTANCE));
        nbtCompound.putBoolean("Willing", this.willing);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("VillagerData", 10)) {
            this.setProfession(new C_8673367(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("VillagerData"))));
        }

        if (nbtCompound.contains("Offers", 10)) {
            this.f_3190629 = new TradeOffers(nbtCompound.getCompound("Offers"));
        }

        this.willing = nbtCompound.getBoolean("Willing");
        this.setCanPickupLoot(true);
        this.registerAgeDependentGoals();
    }

    @Override
    public boolean canDespawn(double d) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.m_5865958() ? SoundEvents.ENTITY_VILLAGER_TRADING : SoundEvents.ENTITY_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VILLAGER_DEATH;
    }

    public void setProfession(C_8673367 c_8673367) {
        C_8673367 c_86733672 = this.m_4252004();
        if (c_86733672.m_9965113() != c_8673367.m_9965113()) {
            this.f_3190629 = null;
        }

        this.syncedData.set(VILLAGER_DATA, c_8673367);
    }

    @Override
    public C_8673367 m_4252004() {
        return this.syncedData.get(VILLAGER_DATA);
    }

    @Override
    protected void m_5390423(TradeOffer tradeOffer) {
        int i = 3 + this.random.nextInt(4);
        if (tradeOffer.getUses() == 1 || this.random.nextInt(5) == 0) {
            this.levelUpCountdown = 40;
            this.levelUp = true;
            this.willing = true;
            this.lastSuccessfulTradeCustomer = this.getCustomer() == null ? null : this.getCustomer().getGameProfile().getName();
            i += 5;
        }

        if (tradeOffer.rewardXp()) {
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }
    }

    public boolean getMating() {
        return this.mating;
    }

    public void setMating(boolean bl) {
        this.mating = bl;
    }

    public void setInCaravan(boolean bl) {
        this.inCaravan = bl;
    }

    public boolean getInCaravan() {
        return this.inCaravan;
    }

    @Nullable
    @Override
    public Village m_4423549() {
        return this.village;
    }

    @Override
    public void setAttacker(@Nullable LivingEntity livingEntity) {
        super.setAttacker(livingEntity);
        if (this.village != null && livingEntity != null) {
            this.village.addOrUpdateAttacker(livingEntity);
            if (livingEntity instanceof PlayerEntity) {
                int i = -1;
                if (this.isBaby()) {
                    i = -3;
                }

                this.village.updateReputation(((PlayerEntity)livingEntity).getGameProfile().getName(), i);
                if (this.isAlive()) {
                    this.world.doEntityEvent(this, (byte)13);
                }
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.village != null) {
            Entity entity = damageSource.getAttacker();
            if (entity != null) {
                if (entity instanceof PlayerEntity) {
                    this.village.updateReputation(((PlayerEntity)entity).getGameProfile().getName(), -2);
                } else if (entity instanceof Monster) {
                    this.village.stopMating();
                }
            } else {
                PlayerEntity playerEntity = this.world.m_2756170(f_3359542, this);
                if (playerEntity != null) {
                    this.village.stopMating();
                }
            }
        }

        super.die(damageSource);
    }

    public boolean consumeAvailableFood(boolean bl) {
        if (!this.willing && bl && this.hasExcessFood()) {
            boolean bl2 = false;

            for (int i = 0; i < this.m_7778622().getSize(); i++) {
                ItemStack itemStack = this.m_7778622().getItem(i);
                if (!itemStack.isEmpty()) {
                    if (itemStack.getItem() == Items.BREAD && itemStack.getSize() >= 3) {
                        bl2 = true;
                        this.m_7778622().removeItem(i, 3);
                    } else if ((itemStack.getItem() == Items.POTATO || itemStack.getItem() == Items.CARROT) && itemStack.getSize() >= 12) {
                        bl2 = true;
                        this.m_7778622().removeItem(i, 12);
                    }
                }

                if (bl2) {
                    this.world.doEntityEvent(this, (byte)18);
                    this.willing = true;
                    break;
                }
            }
        }

        return this.willing;
    }

    public void setWilling(boolean bl) {
        this.willing = bl;
    }

    public void m_3484943(TradeOffers tradeOffers) {
        this.f_3190629 = tradeOffers;
    }

    private void m_8823794() {
        this.setProfession(this.m_4252004().m_2962569(this.m_4252004().m_2418892() + 1));
        this.levelUp();
    }

    @Override
    public Text getDisplayName() {
        AbstractTeam abstractTeam = this.getTeam();
        Text text = this.getCustomName();
        if (text != null) {
            return Team.getMemberDisplayName(abstractTeam, text)
                .withStyle(style -> style.setHoverEvent(this.getHoverEvent()).setInsertion(this.getUuidString()));
        }

        C_2686800 c_2686800 = this.m_4252004().m_9965113();
        Text text2 = new TranslatableText(this.getType().getTranslationKey() + '.' + Registry.f_6709405.getKey(c_2686800).getPath())
            .withStyle(style -> style.setHoverEvent(this.getHoverEvent()).setInsertion(this.getUuidString()));
        if (abstractTeam != null) {
            text2.setFormatting(abstractTeam.getColor());
        }

        return text2;
    }

    @Nullable
    @Override
    public C_1227692 m_4732038() {
        return this.village != null ? this.village.m_4758922() : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 12) {
            this.m_3282040(ParticleTypes.HEART);
        } else if (b == 13) {
            this.m_3282040(ParticleTypes.ANGRY_VILLAGER);
        } else if (b == 14) {
            this.m_3282040(ParticleTypes.HAPPY_VILLAGER);
        } else if (b == 42) {
            this.m_3282040(ParticleTypes.SPLASH);
        } else {
            super.doEvent(b);
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.registerAgeDependentGoals();
        if (c_6558498 == C_6558498.f_5980952) {
            this.setProfession(this.m_4252004().m_7252422(Registry.f_6709405.pick(worldAccess.getRandom())));
        }

        if (c_6558498 == C_6558498.f_5005073 || c_6558498 == C_6558498.f_4580564 || c_6558498 == C_6558498.f_3372839) {
            this.setProfession(this.m_4252004().m_1177841(C_7594746.m_9411193(worldAccess.getBiome(new BlockPos(this)))));
        }

        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    public void setConvertedZombie() {
        this.convertedZombie = true;
    }

    public VillagerEntity makeChild(PassiveEntity passiveEntity) {
        double d = this.random.nextDouble();
        C_7594746 c_7594746;
        if (d < 0.5) {
            c_7594746 = C_7594746.m_9411193(this.world.getBiome(new BlockPos(this)));
        } else if (d < 0.75) {
            c_7594746 = this.m_4252004().m_8333445();
        } else {
            c_7594746 = ((VillagerEntity)passiveEntity).m_4252004().m_8333445();
        }

        VillagerEntity villagerEntity = new VillagerEntity(EntityType.VILLAGER, this.world, c_7594746);
        villagerEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(villagerEntity)), C_6558498.f_5980952, null, null);
        return villagerEntity;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        if (!this.world.isClient && !this.removed) {
            WitchEntity witchEntity = EntityType.WITCH.create(this.world);
            witchEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            witchEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(witchEntity)), C_6558498.f_8644224, null, null);
            witchEntity.setNoAi(this.isNoAi());
            if (this.m_4298313()) {
                witchEntity.setCustomName(this.getCustomName());
                witchEntity.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(witchEntity);
            this.remove();
        }
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        Item item = itemStack.getItem();
        if (this.isFood(item)) {
            ItemStack itemStack2 = this.m_7778622().addItem(itemStack);
            if (itemStack2.isEmpty()) {
                itemEntity.remove();
            } else {
                itemStack.setSize(itemStack2.getSize());
            }
        }
    }

    private boolean isFood(Item item) {
        return item == Items.BREAD
            || item == Items.POTATO
            || item == Items.CARROT
            || item == Items.WHEAT
            || item == Items.WHEAT_SEEDS
            || item == Items.BEETROOT
            || item == Items.BEETROOT_SEEDS;
    }

    public boolean hasExcessFood() {
        return this.hasFoodPoints(1);
    }

    public boolean wantsMoreFood() {
        return this.hasFoodPoints(2);
    }

    public boolean hasRoomForHarvest() {
        boolean bl = this.m_4252004().m_9965113() == C_2686800.f_8752463;
        return bl ? !this.hasFoodPoints(5) : !this.hasFoodPoints(1);
    }

    private boolean hasFoodPoints(int i) {
        boolean bl = this.m_4252004().m_9965113() == C_2686800.f_8752463;

        for (int j = 0; j < this.m_7778622().getSize(); j++) {
            ItemStack itemStack = this.m_7778622().getItem(j);
            Item item = itemStack.getItem();
            int k = itemStack.getSize();
            if (item == Items.BREAD && k >= 3 * i
                || item == Items.POTATO && k >= 12 * i
                || item == Items.CARROT && k >= 12 * i
                || item == Items.BEETROOT && k >= 12 * i) {
                return true;
            }

            if (bl && item == Items.WHEAT && k >= 9 * i) {
                return true;
            }
        }

        return false;
    }

    public boolean hasPlantableItems() {
        for (int i = 0; i < this.m_7778622().getSize(); i++) {
            Item item = this.m_7778622().getItem(i).getItem();
            if (item == Items.WHEAT_SEEDS || item == Items.POTATO || item == Items.CARROT || item == Items.BEETROOT_SEEDS) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected void levelUp() {
        C_8673367 c_8673367 = this.m_4252004();
        Int2ObjectMap<C_3982444.C_6431897[]> int2ObjectMap = C_3982444.f_5072398.get(c_8673367.m_9965113());
        if (int2ObjectMap != null && !int2ObjectMap.isEmpty()) {
            C_3982444.C_6431897[] c_6431897s = int2ObjectMap.get(c_8673367.m_2418892());
            if (c_6431897s != null) {
                TradeOffers tradeOffers = this.getOffers();

                for (C_3982444.C_6431897 c_6431897 : c_6431897s) {
                    TradeOffer tradeOffer = c_6431897.m_0112619(this, this.random);
                    if (tradeOffer != null) {
                        tradeOffers.add(tradeOffer);
                    }
                }
            }
        }
    }
}


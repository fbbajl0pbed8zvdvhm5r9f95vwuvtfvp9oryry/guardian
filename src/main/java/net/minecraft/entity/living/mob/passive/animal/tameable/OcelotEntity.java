package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.OcelotSitOnBlockGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_09303273;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;

public class OcelotEntity extends TameableEntity {
    private static final Ingredient TAMING_INGREDIENT = Ingredient.of(Items.COD, Items.SALMON);
    private static final DataAttribute<Integer> COLLAR_COLOR = SyncedData.registerSerializer(OcelotEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> f_82624566 = SyncedData.registerSerializer(OcelotEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> f_12743537 = SyncedData.registerSerializer(OcelotEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> f_82358942 = SyncedData.registerSerializer(OcelotEntity.class, DataSerializers.INTEGER);
    public static final Map<Integer, Identifier> f_31436623 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(0, new Identifier("textures/entity/cat/tabby.png"));
        hashMap.put(1, new Identifier("textures/entity/cat/black.png"));
        hashMap.put(2, new Identifier("textures/entity/cat/red.png"));
        hashMap.put(3, new Identifier("textures/entity/cat/siamese.png"));
        hashMap.put(4, new Identifier("textures/entity/cat/british_shorthair.png"));
        hashMap.put(5, new Identifier("textures/entity/cat/calico.png"));
        hashMap.put(6, new Identifier("textures/entity/cat/persian.png"));
        hashMap.put(7, new Identifier("textures/entity/cat/ragdoll.png"));
        hashMap.put(8, new Identifier("textures/entity/cat/white.png"));
        hashMap.put(9, new Identifier("textures/entity/cat/jellie.png"));
        hashMap.put(10, new Identifier("textures/entity/cat/all_black.png"));
    });
    private OcelotEntity.C_52952048<PlayerEntity> fleeGoal;
    private TemptGoal temptGoal;
    private float f_05841298;
    private float f_30217124;
    private float f_34607564;
    private float f_53315406;
    private float f_87824738;
    private float f_46211003;

    public OcelotEntity(EntityType<? extends OcelotEntity> entityType, World world) {
        super(entityType, world);
    }

    public Identifier m_24382210() {
        return f_31436623.get(this.getVariant());
    }

    @Override
    protected void initGoals() {
        this.sitGoal = new SitGoal(this);
        this.temptGoal = new OcelotEntity.C_10573482(this, 0.6, TAMING_INGREDIENT, true);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(1, new OcelotEntity.C_27375718(this));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(3, this.temptGoal);
        this.goalSelector.addGoal(5, new C_09303273(this, 1.1, 8));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
        this.goalSelector.addGoal(7, new OcelotSitOnBlockGoal(this, 0.8));
        this.goalSelector.addGoal(8, new PounceAtTargetGoal(this, 0.3F));
        this.goalSelector.addGoal(9, new AttackGoal(this));
        this.goalSelector.addGoal(10, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(11, new WaterAvoidingWanderAroundGoal(this, 0.8, 1.0000001E-5F));
        this.goalSelector.addGoal(12, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.targetSelector.addGoal(1, new UntamedActiveTargetGoal<>(this, RabbitEntity.class, false, null));
        this.targetSelector.addGoal(1, new UntamedActiveTargetGoal<>(this, TurtleEntity.class, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    public int getVariant() {
        return this.syncedData.get(COLLAR_COLOR);
    }

    public void setCatVariant(int i) {
        this.syncedData.set(COLLAR_COLOR, i);
    }

    public void m_55288459(boolean bl) {
        this.syncedData.set(f_82624566, bl);
    }

    public boolean m_45950047() {
        return this.syncedData.get(f_82624566);
    }

    public void m_06044271(boolean bl) {
        this.syncedData.set(f_12743537, bl);
    }

    public boolean m_69776396() {
        return this.syncedData.get(f_12743537);
    }

    public DyeColor m_21864498() {
        return DyeColor.byId(this.syncedData.get(f_82358942));
    }

    public void m_45452559(DyeColor dyeColor) {
        this.syncedData.set(f_82358942, dyeColor.getId());
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(COLLAR_COLOR, 1);
        this.syncedData.register(f_82624566, false);
        this.syncedData.register(f_12743537, false);
        this.syncedData.register(f_82358942, DyeColor.RED.getId());
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("CatType", this.getVariant());
        nbtCompound.putByte("CollarColor", (byte)this.m_21864498().getId());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setCatVariant(nbtCompound.getInt("CatType"));
        if (nbtCompound.contains("CollarColor", 99)) {
            this.m_45452559(DyeColor.byId(nbtCompound.getInt("CollarColor")));
        }
    }

    @Override
    public void mobAiTick() {
        if (this.getMovementControl().isMoving()) {
            double d = this.getMovementControl().getSpeed();
            if (d == 0.6) {
                this.setSneaking(true);
                this.setSprinting(false);
            } else if (d == 1.33) {
                this.setSneaking(false);
                this.setSprinting(true);
            } else {
                this.setSneaking(false);
                this.setSprinting(false);
            }
        } else {
            this.setSneaking(false);
            this.setSprinting(false);
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isTamed()) {
            if (this.isInLove()) {
                return SoundEvents.ENTITY_CAT_PURR;
            } else {
                return this.random.nextInt(4) == 0 ? SoundEvents.ENTITY_CAT_PURREOW : SoundEvents.ENTITY_CAT_AMBIENT;
            }
        } else {
            return SoundEvents.ENTITY_CAT_STRAY_AMBIENT;
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    public void m_10574102() {
        this.playSound(SoundEvents.ENTITY_CAT_HISS, this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_CAT_DEATH;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void eat(PlayerEntity playerEntity, ItemStack itemStack) {
        if (this.isBreedingItem(itemStack)) {
            this.playSound(SoundEvents.ENTITY_CAT_EAT, 1.0F, 1.0F);
        }

        super.eat(playerEntity, itemStack);
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return entity.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.temptGoal != null && this.temptGoal.isActive() && !this.isTamed() && this.ticks % 100 == 0) {
            this.playSound(SoundEvents.ENTITY_CAT_BEG_FOR_FOOD, 1.0F, 1.0F);
        }

        this.m_49609336();
    }

    private void m_49609336() {
        if ((this.m_45950047() || this.m_69776396()) && this.ticks % 5 == 0) {
            this.playSound(SoundEvents.ENTITY_CAT_PURR, 0.6F + 0.4F * (this.random.nextFloat() - this.random.nextFloat()), 1.0F);
        }

        this.m_34621144();
        this.m_79535189();
    }

    private void m_34621144() {
        this.f_30217124 = this.f_05841298;
        this.f_53315406 = this.f_34607564;
        if (this.m_45950047()) {
            this.f_05841298 = Math.min(1.0F, this.f_05841298 + 0.15F);
            this.f_34607564 = Math.min(1.0F, this.f_34607564 + 0.08F);
        } else {
            this.f_05841298 = Math.max(0.0F, this.f_05841298 - 0.22F);
            this.f_34607564 = Math.max(0.0F, this.f_34607564 - 0.13F);
        }
    }

    private void m_79535189() {
        this.f_46211003 = this.f_87824738;
        if (this.m_69776396()) {
            this.f_87824738 = Math.min(1.0F, this.f_87824738 + 0.1F);
        } else {
            this.f_87824738 = Math.max(0.0F, this.f_87824738 - 0.13F);
        }
    }

    @Environment(EnvType.CLIENT)
    public float m_06523084(float f) {
        return MathHelper.m_59757993(f, this.f_30217124, this.f_05841298);
    }

    @Environment(EnvType.CLIENT)
    public float m_33401177(float f) {
        return MathHelper.m_59757993(f, this.f_53315406, this.f_34607564);
    }

    @Environment(EnvType.CLIENT)
    public float m_12470971(float f) {
        return MathHelper.m_59757993(f, this.f_46211003, this.f_87824738);
    }

    public OcelotEntity makeChild(PassiveEntity passiveEntity) {
        OcelotEntity ocelotEntity = EntityType.CAT.create(this.world);
        if (passiveEntity instanceof OcelotEntity) {
            if (this.random.nextBoolean()) {
                ocelotEntity.setCatVariant(this.getVariant());
            } else {
                ocelotEntity.setCatVariant(((OcelotEntity)passiveEntity).getVariant());
            }

            if (this.isTamed()) {
                ocelotEntity.setOwnerUuid(this.getOwnerUuid());
                ocelotEntity.setTamed(true);
                if (this.random.nextBoolean()) {
                    ocelotEntity.m_45452559(this.m_21864498());
                } else {
                    ocelotEntity.m_45452559(((OcelotEntity)passiveEntity).m_21864498());
                }
            }
        }

        return ocelotEntity;
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (!this.isTamed()) {
            return false;
        }

        if (!(animalEntity instanceof OcelotEntity)) {
            return false;
        }

        OcelotEntity ocelotEntity = (OcelotEntity)animalEntity;
        return ocelotEntity.isTamed() && super.canBreedWith(animalEntity);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        if (worldAccess.getMoonSize() > 0.9F) {
            this.setCatVariant(this.random.nextInt(11));
        } else {
            this.setCatVariant(this.random.nextInt(10));
        }

        if (Feature.WITCH_HUT.isValid(worldAccess, new BlockPos(this))) {
            this.setCatVariant(10);
            this.setPersistent();
        }

        return entityData;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        if (this.isTamed()) {
            if (this.isOwner(playerEntity)) {
                if (item instanceof DyeItem) {
                    DyeColor dyeColor = ((DyeItem)item).getColor();
                    if (dyeColor != this.m_21864498()) {
                        this.m_45452559(dyeColor);
                        if (!playerEntity.abilities.creativeMode) {
                            itemStack.decrease(1);
                        }

                        this.setPersistent();
                        return true;
                    }
                } else if (this.isBreedingItem(itemStack)) {
                    if (this.getHealth() < this.getMaxHealth() && item instanceof FoodItem) {
                        this.eat(playerEntity, itemStack);
                        FoodItem foodItem = (FoodItem)item;
                        this.heal(foodItem.getHungerPoints(itemStack));
                        return true;
                    }
                } else if (!this.world.isClient) {
                    this.sitGoal.setEnabledWithOwner(!this.isSitting());
                }
            }
        } else if (this.isBreedingItem(itemStack)) {
            this.eat(playerEntity, itemStack);
            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setOwner(playerEntity);
                    this.addTamingParticles(true);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            this.setPersistent();
            return true;
        }

        boolean bl = super.interactMob(playerEntity, interactionHand);
        if (bl) {
            this.setPersistent();
        }

        return bl;
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return TAMING_INGREDIENT.test(itemStack);
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.5F;
    }

    @Override
    public boolean canDespawn(double d) {
        return !this.isTamed() && this.ticks > 2400;
    }

    @Override
    protected void onTamedChanged() {
        if (this.fleeGoal == null) {
            this.fleeGoal = new OcelotEntity.C_52952048<>(this, PlayerEntity.class, 16.0F, 0.8, 1.33);
        }

        this.goalSelector.removeGoal(this.fleeGoal);
        if (!this.isTamed()) {
            this.goalSelector.addGoal(4, this.fleeGoal);
        }
    }

    static class C_10573482 extends TemptGoal {
        @Nullable
        private PlayerEntity f_70448685;
        private OcelotEntity f_45479437;

        public C_10573482(OcelotEntity ocelotEntity, double d, Ingredient ingredient, boolean bl) {
            super(ocelotEntity, d, ingredient, bl);
            this.f_45479437 = ocelotEntity;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.f_70448685 == null && this.mob.getRandom().nextInt(600) == 0) {
                this.f_70448685 = this.player;
            } else if (this.mob.getRandom().nextInt(500) == 0) {
                this.f_70448685 = null;
            }
        }

        @Override
        protected boolean m_21349728() {
            return this.f_70448685 != null && this.f_70448685.equals(this.player) ? false : super.m_21349728();
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !this.f_45479437.isTamed();
        }
    }

    static class C_27375718 extends Goal {
        private final OcelotEntity f_49230918;
        private PlayerEntity f_12402855;
        private BlockPos f_18193105;
        private int f_20842784;

        public C_27375718(OcelotEntity ocelotEntity) {
            this.f_49230918 = ocelotEntity;
        }

        @Override
        public boolean canStart() {
            if (!this.f_49230918.isTamed()) {
                return false;
            }

            if (this.f_49230918.isSitting()) {
                return false;
            }

            LivingEntity livingEntity = this.f_49230918.getOwner();
            if (livingEntity instanceof PlayerEntity) {
                this.f_12402855 = (PlayerEntity)livingEntity;
                if (!livingEntity.isSleeping()) {
                    return false;
                }

                if (this.f_49230918.squaredDistanceTo(this.f_12402855) > 100.0) {
                    return false;
                }

                BlockPos blockPos = new BlockPos(this.f_12402855);
                BlockState blockState = this.f_49230918.world.getBlockState(blockPos);
                if (blockState.getBlock().is(BlockTags.BEDS)) {
                    Direction direction = blockState.get(BedBlock.FACING);
                    this.f_18193105 = new BlockPos(blockPos.getX() - direction.getOffsetX(), blockPos.getY(), blockPos.getZ() - direction.getOffsetZ());
                    return !this.m_95295104();
                }
            }

            return false;
        }

        private boolean m_95295104() {
            for (OcelotEntity ocelotEntity : this.f_49230918.world.m_64906942(OcelotEntity.class, new Box(this.f_18193105).expand(2.0))) {
                if (ocelotEntity != this.f_49230918 && (ocelotEntity.m_45950047() || ocelotEntity.m_69776396())) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public boolean shouldContinue() {
            return this.f_49230918.isTamed()
                && !this.f_49230918.isSitting()
                && this.f_12402855 != null
                && this.f_12402855.isSleeping()
                && this.f_18193105 != null
                && !this.m_95295104();
        }

        @Override
        public void start() {
            if (this.f_18193105 != null) {
                this.f_49230918.getSitGoal().setEnabledWithOwner(false);
                this.f_49230918.getNavigation().moveTo(this.f_18193105.getX(), this.f_18193105.getY(), this.f_18193105.getZ(), 1.1F);
            }
        }

        @Override
        public void stop() {
            this.f_49230918.m_55288459(false);
            float f = this.f_49230918.world.getTimeOfDay(1.0F);
            if (this.f_12402855.getSleepingTime() >= 100 && f > 0.77 && f < 0.8 && this.f_49230918.world.getRandom().nextFloat() < 0.7) {
                this.m_01432934();
            }

            this.f_20842784 = 0;
            this.f_49230918.m_06044271(false);
            this.f_49230918.getNavigation().stop();
        }

        private void m_01432934() {
            Random random = this.f_49230918.getRandom();
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            mutable.set(this.f_49230918);
            this.f_49230918
                .tryTeleport(mutable.getX() + random.nextInt(11) - 5, mutable.getY() + random.nextInt(5) - 2, mutable.getZ() + random.nextInt(11) - 5, false);
            mutable.set(this.f_49230918);
            LootTable lootTable = this.f_49230918.world.getServer().getLootTables().get(BuiltInLootTables.CAT_MORNING_GIFT_GAMEPLAY);
            LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.f_49230918.world)
                .setParameter(LootContextParameters.POSITION, mutable)
                .setParameter(LootContextParameters.THIS_ENTITY, this.f_49230918)
                .setRandom(random);

            for (ItemStack itemStack : lootTable.m_91464349(builder.build(C_70034155.f_33940570))) {
                this.f_49230918
                    .world
                    .addEntity(
                        new ItemEntity(
                            this.f_49230918.world,
                            mutable.getX() - MathHelper.sin(this.f_49230918.bodyYaw * (float) (Math.PI / 180.0)),
                            mutable.getY(),
                            mutable.getZ() + MathHelper.cos(this.f_49230918.bodyYaw * (float) (Math.PI / 180.0)),
                            itemStack
                        )
                    );
            }
        }

        @Override
        public void tick() {
            if (this.f_12402855 != null && this.f_18193105 != null) {
                this.f_49230918.getSitGoal().setEnabledWithOwner(false);
                this.f_49230918.getNavigation().moveTo(this.f_18193105.getX(), this.f_18193105.getY(), this.f_18193105.getZ(), 1.1F);
                if (this.f_49230918.squaredDistanceTo(this.f_12402855) < 2.5) {
                    this.f_20842784++;
                    if (this.f_20842784 > 16) {
                        this.f_49230918.m_55288459(true);
                        this.f_49230918.m_06044271(false);
                    } else {
                        this.f_49230918.lookAt(this.f_12402855, 45.0F, 45.0F);
                        this.f_49230918.m_06044271(true);
                    }
                } else {
                    this.f_49230918.m_55288459(false);
                }
            }
        }
    }

    static class C_52952048<T extends LivingEntity> extends FleeEntityGoal<T> {
        private final OcelotEntity f_38616511;

        public C_52952048(OcelotEntity ocelotEntity, Class<T> class_, float f, double d, double e) {
            super(ocelotEntity, class_, f, d, e, EntityFilter.NOT_SPECTATOR_NOT_CREATIVE::test);
            this.f_38616511 = ocelotEntity;
        }

        @Override
        public boolean canStart() {
            return !this.f_38616511.isTamed() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_38616511.isTamed() && super.shouldContinue();
        }
    }
}


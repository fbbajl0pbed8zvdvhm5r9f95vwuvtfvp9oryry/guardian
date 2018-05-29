package net.minecraft.entity.living.mob.passive.animal.tameable;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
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
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class OcelotEntity extends TameableEntity {
    private static final Ingredient TAMING_INGREDIENT = Ingredient.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH);
    private static final DataAttribute<Integer> COLLAR_COLOR = SyncedData.registerSerializer(OcelotEntity.class, DataSerializers.INTEGER);
    private static final Identifier ID = new Identifier("cat");
    private FleeEntityGoal<PlayerEntity> fleeGoal;
    private TemptGoal temptGoal;

    public OcelotEntity(World world) {
        super(EntityType.OCELOT, world);
        this.setSize(0.6F, 0.7F);
    }

    @Override
    protected void initGoals() {
        this.sitGoal = new SitGoal(this);
        this.temptGoal = new TemptGoal(this, 0.6, TAMING_INGREDIENT, true);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(3, this.temptGoal);
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
        this.goalSelector.addGoal(6, new OcelotSitOnBlockGoal(this, 0.8));
        this.goalSelector.addGoal(7, new PounceAtTargetGoal(this, 0.3F));
        this.goalSelector.addGoal(8, new AttackGoal(this));
        this.goalSelector.addGoal(9, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(10, new WaterAvoidingWanderAroundGoal(this, 0.8, 1.0000001E-5F));
        this.goalSelector.addGoal(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.targetSelector.addGoal(1, new UntamedActiveTargetGoal<>(this, ChickenEntity.class, false, null));
        this.targetSelector.addGoal(1, new UntamedActiveTargetGoal<>(this, TurtleEntity.class, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(COLLAR_COLOR, 0);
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

    @Override
    protected boolean canDespawn() {
        return !this.isTamed() && this.ticks > 2400;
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
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("CatType", this.getVariant());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setCatVariant(nbtCompound.getInt("CatType"));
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
            return null;
        }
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
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return entity.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.sitGoal != null) {
            this.sitGoal.setEnabledWithOwner(false);
        }

        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.OCELOT;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (this.isTamed()) {
            if (this.isOwner(playerEntity) && !this.world.isClient && !this.isBreedingItem(itemStack)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
            }
        } else if ((this.temptGoal == null || this.temptGoal.isActive()) && TAMING_INGREDIENT.test(itemStack) && playerEntity.squaredDistanceTo(this) < 9.0) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setOwner(playerEntity);
                    this.setCatVariant(1 + this.world.random.nextInt(3));
                    this.addTamingParticles(true);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    public OcelotEntity makeChild(PassiveEntity passiveEntity) {
        OcelotEntity ocelotEntity = new OcelotEntity(this.world);
        if (this.isTamed()) {
            ocelotEntity.setOwnerUuid(this.getOwnerUuid());
            ocelotEntity.setTamed(true);
            ocelotEntity.setCatVariant(this.getVariant());
        }

        return ocelotEntity;
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return TAMING_INGREDIENT.test(itemStack);
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        }

        if (!this.isTamed()) {
            return false;
        }

        if (!(animalEntity instanceof OcelotEntity)) {
            return false;
        }

        OcelotEntity ocelotEntity = (OcelotEntity)animalEntity;
        return !ocelotEntity.isTamed() ? false : this.isInLove() && ocelotEntity.isInLove();
    }

    public int getVariant() {
        return this.syncedData.get(COLLAR_COLOR);
    }

    public void setCatVariant(int i) {
        this.syncedData.set(COLLAR_COLOR, i);
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        return this.random.nextInt(3) != 0;
    }

    @Override
    public HeightMap.Type m_46407113() {
        return HeightMap.Type.MOTION_BLOCKING;
    }

    @Override
    public boolean m_08099621(BlockState blockState) {
        Block block = blockState.getBlock();
        return block.is(BlockTags.LEAVES) || super.m_08099621(blockState);
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        if (worldView.isUnobstructed(this, this.getShape()) && worldView.hasNoCollisions(this, this.getShape()) && !worldView.containsFluid(this.getShape())) {
            BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
            if (blockPos.getY() < worldView.getSeaLevel()) {
                return false;
            }

            BlockState blockState = worldView.getBlockState(blockPos.down());
            Block block = blockState.getBlock();
            if (block == Blocks.GRASS_BLOCK || blockState.is(BlockTags.LEAVES)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        if (text != null) {
            return text;
        } else {
            return this.isTamed() ? new TranslatableText(Utils.makeTranslationKey("entity", ID)) : super.getName();
        }
    }

    @Override
    protected void onTamedChanged() {
        if (this.fleeGoal == null) {
            this.fleeGoal = new FleeEntityGoal<>(this, PlayerEntity.class, 16.0F, 0.8, 1.33);
        }

        this.goalSelector.removeGoal(this.fleeGoal);
        if (!this.isTamed()) {
            this.goalSelector.addGoal(4, this.fleeGoal);
        }
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound) {
        entityData = super.initialize(localDifficulty, entityData, nbtCompound);
        if (this.getVariant() == 0 && this.world.random.nextInt(7) == 0) {
            for (int i = 0; i < 2; i++) {
                OcelotEntity ocelotEntity = new OcelotEntity(this.world);
                ocelotEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                ocelotEntity.setBreedingAge(-24000);
                this.world.addEntity(ocelotEntity);
            }
        }

        return entityData;
    }
}


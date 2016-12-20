package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class PigEntity extends AnimalEntity {
    private static final DataAttribute<Boolean> SADDLED = SyncedData.registerSerializer(PigEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> BOOST_TIME = SyncedData.registerSerializer(PigEntity.class, DataSerializers.INTEGER);
    private static final Set<Item> BREEDING_INGREDIENT = Sets.newHashSet(Items.CARROT, Items.POTATO, Items.BEETROOT);
    private boolean boosted;
    private int boostedTime;
    private int boostTime;

    public PigEntity(World world) {
        super(world);
        this.setSize(0.9F, 0.9F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(3, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Items.CARROT_ON_A_STICK, false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, false, BREEDING_INGREDIENT));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Override
    public boolean canBeControlledByRider() {
        Entity entity = this.getControllingPassenger();
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }

        PlayerEntity playerEntity = (PlayerEntity)entity;
        return playerEntity.getItemInMainHand().getItem() == Items.CARROT_ON_A_STICK || playerEntity.getItemInOffHand().getItem() == Items.CARROT_ON_A_STICK;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (BOOST_TIME.equals(dataAttribute) && this.world.isClient) {
            this.boosted = true;
            this.boostedTime = 0;
            this.boostTime = this.syncedData.get(BOOST_TIME);
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SADDLED, false);
        this.syncedData.register(BOOST_TIME, 0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, PigEntity.class);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Saddle", this.isSaddled());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setSaddled(nbtCompound.getBoolean("Saddle"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PIG_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_PIG_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (!super.interactMob(playerEntity, interactionHand)) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (itemStack.getItem() == Items.NAME_TAG) {
                itemStack.interact(playerEntity, this, interactionHand);
                return true;
            }

            if (this.isSaddled() && !this.hasPassengers()) {
                if (!this.world.isClient) {
                    playerEntity.startRiding(this);
                }

                return true;
            } else if (itemStack.getItem() == Items.SADDLE) {
                itemStack.interact(playerEntity, this, interactionHand);
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.world.isClient) {
            if (this.isSaddled()) {
                this.dropItem(Items.SADDLE, 1);
            }
        }
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.PIG;
    }

    public boolean isSaddled() {
        return this.syncedData.get(SADDLED);
    }

    public void setSaddled(boolean bl) {
        if (bl) {
            this.syncedData.set(SADDLED, true);
        } else {
            this.syncedData.set(SADDLED, false);
        }
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        if (!this.world.isClient && !this.removed) {
            ZombiePigmanEntity zombiePigmanEntity = new ZombiePigmanEntity(this.world);
            zombiePigmanEntity.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.GOLDEN_SWORD));
            zombiePigmanEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            zombiePigmanEntity.setNoAi(this.isNoAi());
            if (this.hasCustomName()) {
                zombiePigmanEntity.setCustomName(this.getCustomName());
                zombiePigmanEntity.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(zombiePigmanEntity);
            this.remove();
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        super.takeFallDamage(f, g);
        if (f > 5.0F) {
            for (PlayerEntity playerEntity : this.getAllUniquePassengersOfType(PlayerEntity.class)) {
                playerEntity.incrementStat(Achievements.RIDE_PIG_OFF_CLIFF);
            }
        }
    }

    @Override
    public void moveRelative(float f, float g) {
        Entity entity = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
        if (this.hasPassengers() && this.canBeControlledByRider()) {
            this.yaw = entity.yaw;
            this.lastYaw = this.yaw;
            this.pitch = entity.pitch * 0.5F;
            this.setRotation(this.yaw, this.pitch);
            this.bodyYaw = this.yaw;
            this.headYaw = this.yaw;
            this.stepHeight = 1.0F;
            this.flyingSpeed = this.getSpeed() * 0.1F;
            if (this.boosted && this.boostedTime++ > this.boostTime) {
                this.boosted = false;
            }

            if (this.isLogicalSideForUpdatingMovement()) {
                float h = (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get() * 0.225F;
                if (this.boosted) {
                    h += h * 1.15F * MathHelper.sin((float)this.boostedTime / this.boostTime * (float) Math.PI);
                }

                this.setSpeed(h);
                super.moveRelative(0.0F, 1.0F);
            } else {
                this.velocityX = 0.0;
                this.velocityY = 0.0;
                this.velocityZ = 0.0;
            }

            this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
            double d = this.x - this.lastX;
            double e = this.z - this.lastZ;
            float i = MathHelper.sqrt(d * d + e * e) * 4.0F;
            if (i > 1.0F) {
                i = 1.0F;
            }

            this.walkAnimationSpeed = this.walkAnimationSpeed + (i - this.walkAnimationSpeed) * 0.4F;
            this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
        } else {
            this.stepHeight = 0.5F;
            this.flyingSpeed = 0.02F;
            super.moveRelative(f, g);
        }
    }

    public boolean boost() {
        if (this.boosted) {
            return false;
        }

        this.boosted = true;
        this.boostedTime = 0;
        this.boostTime = this.getRandom().nextInt(841) + 140;
        this.getSyncedData().set(BOOST_TIME, this.boostTime);
        return true;
    }

    public PigEntity makeChild(PassiveEntity passiveEntity) {
        return new PigEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return BREEDING_INGREDIENT.contains(itemStack.getItem());
    }
}


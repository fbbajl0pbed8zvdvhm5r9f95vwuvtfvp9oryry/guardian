package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ChickenEntity extends AnimalEntity {
    private static final Ingredient BREEDING_INGREDIENT = Ingredient.of(Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS);
    public float flapProgress;
    public float flapSpeed;
    public float lastFlapSpeed;
    public float lastFlapProgress;
    public float flapping = 1.0F;
    public int layEggCooldown = this.random.nextInt(6000) + 6000;
    public boolean hasJockey;

    public ChickenEntity(EntityType<? extends ChickenEntity> entityType, World world) {
        super(entityType, world);
        this.setPathfindingPenalty(PathBlockingType.WATER, 0.0F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.4));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, false, BREEDING_INGREDIENT));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookAroundGoal(this));
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return this.isBaby() ? c_40419101.f_84971353 * 0.85F : c_40419101.f_84971353 * 0.92F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(4.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.lastFlapProgress = this.flapProgress;
        this.lastFlapSpeed = this.flapSpeed;
        this.flapSpeed = (float)(this.flapSpeed + (this.onGround ? -1 : 4) * 0.3);
        this.flapSpeed = MathHelper.clamp(this.flapSpeed, 0.0F, 1.0F);
        if (!this.onGround && this.flapping < 1.0F) {
            this.flapping = 1.0F;
        }

        this.flapping = (float)(this.flapping * 0.9);
        Vec3d vec3d = this.m_94091929();
        if (!this.onGround && vec3d.y < 0.0) {
            this.m_28162558(vec3d.m_17023014(1.0, 0.6, 1.0));
        }

        this.flapProgress = this.flapProgress + this.flapping * 2.0F;
        if (!this.world.isClient && this.isAlive() && !this.isBaby() && !this.hasJockey() && --this.layEggCooldown <= 0) {
            this.playSound(SoundEvents.ENTITY_CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.dropItem(Items.EGG);
            this.layEggCooldown = this.random.nextInt(6000) + 6000;
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_CHICKEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_CHICKEN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_CHICKEN_STEP, 0.15F, 1.0F);
    }

    public ChickenEntity makeChild(PassiveEntity passiveEntity) {
        return EntityType.CHICKEN.create(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return BREEDING_INGREDIENT.test(itemStack);
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        return this.hasJockey() ? 10 : super.getXpDrop(playerEntity);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.hasJockey = nbtCompound.getBoolean("IsChickenJockey");
        if (nbtCompound.contains("EggLayTime")) {
            this.layEggCooldown = nbtCompound.getInt("EggLayTime");
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("IsChickenJockey", this.hasJockey);
        nbtCompound.putInt("EggLayTime", this.layEggCooldown);
    }

    @Override
    public boolean canDespawn(double d) {
        return this.hasJockey() && !this.hasPassengers();
    }

    @Override
    public void updateRiderPositon(Entity entity) {
        super.updateRiderPositon(entity);
        float f = MathHelper.sin(this.bodyYaw * (float) (Math.PI / 180.0));
        float g = MathHelper.cos(this.bodyYaw * (float) (Math.PI / 180.0));
        float h = 0.1F;
        float i = 0.0F;
        entity.setPosition(this.x + 0.1F * f, this.y + this.m_94915055() * 0.5F + entity.getRideHeight() + 0.0, this.z - 0.1F * g);
        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).bodyYaw = this.bodyYaw;
        }
    }

    public boolean hasJockey() {
        return this.hasJockey;
    }

    public void setHasJockey(boolean bl) {
        this.hasJockey = bl;
    }
}


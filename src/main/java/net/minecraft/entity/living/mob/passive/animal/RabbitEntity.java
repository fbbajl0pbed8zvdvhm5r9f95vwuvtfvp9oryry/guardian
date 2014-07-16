package net.minecraft.entity.living.mob.passive.animal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class RabbitEntity extends TameableEntity {
    private RabbitEntity__FleeEntityGoal fleeWolfGoal;
    private int jumpTicks = 0;
    private int jumpDuration = 0;
    private boolean jumping = false;
    private TemptGoal temptGoal;
    private final float f_21125136 = 4.0F;
    private boolean lastOnGround = false;
    private boolean attacking = false;
    private int jumpDelayTicks = 0;
    private RabbitEntity__Action nextAction = RabbitEntity__Action.NONE;
    private RabbitEntity__Action action = RabbitEntity__Action.HOP;
    private RabbitEntity__Action attackAction = RabbitEntity__Action.HOP;
    private int ticksBeforeHungry = 0;
    private PlayerEntity attackTarget = null;

    public RabbitEntity(World var1) {
        super(var1);
        this.setSize(0.6F, 0.7F);
        this.jumpControl = new RabbitEntity__JumpControl(this, this);
        this.movementControl = new RabbitEntity__MovementControl(this);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.entityNavigation.setOffset(2.5F);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, this.temptGoal = new TemptGoal(this, 0.6, Items.CARROT, true));
        this.goalSelector.addGoal(3, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(5, new RabbitEntity__RaidFarmGoal(this));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 0.0));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
        this.goalSelector.addGoal(11, new RabbitEntity__RabbitLookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.setSpeed(0.0);
        this.setVariant(var1.random.nextInt(6));
        if (var1.random.nextInt(2500) == 0 && var1.getDifficulty() != Difficulty.PEACEFUL) {
            this.setVariant(99);
            this.setCustomName("entity.KillerBunny.name");
        }
    }

    @Override
    protected float getJumpStrength() {
        return this.nextAction.getJumpStrength();
    }

    public void setAction(RabbitEntity__Action var1) {
        this.action = var1;
    }

    @Environment(EnvType.CLIENT)
    public float getJumpProgress() {
        return this.syncedData.getFloat(19);
    }

    private void setJumpProgress(float var1) {
        this.syncedData.update(19, var1);
    }

    public void setSpeed(double var1) {
        this.getNavigation().setSpeed(var1);
        this.movementControl.update(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ(), var1);
    }

    public void startAction(boolean var1, RabbitEntity__Action var2) {
        super.setJumping(var1);
        if (!var1) {
            this.setSpeed(0.0);
            if (this.action == RabbitEntity__Action.ATTACK) {
                this.action = this.attackAction;
            }
        } else {
            this.setSpeed(1.5 * var2.getSpeed());
            String var3 = this.getJumpSound();
            if (var3 != null) {
                this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
            }
        }

        this.nextAction = var2;
        this.jumping = var1;
    }

    public void startJumping(RabbitEntity__Action var1) {
        this.startAction(true, var1);
        this.jumpDuration = var1.getJumpDuration();
        this.jumpTicks = 0;
    }

    public boolean isJumping() {
        return this.jumping;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(18, (byte)0);
        this.syncedData.register(19, 0.0F);
    }

    @Override
    public void mobAiTick() {
        if (this.getMovementControl().isMoving()) {
            double var1 = this.getMovementControl().getSpeed();
            if (var1 == 0.6) {
                this.setSneaking(true);
                this.setSprinting(false);
            } else if (var1 == 1.33) {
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

        if (this.jumpDelayTicks > 0) {
            this.jumpDelayTicks--;
        }

        if (this.ticksBeforeHungry > 0) {
            this.ticksBeforeHungry = this.ticksBeforeHungry - this.random.nextInt(3);
            if (this.ticksBeforeHungry < 0) {
                this.ticksBeforeHungry = 0;
            }
        }

        if (this.onGround) {
            if (!this.attacking) {
                this.startAction(false, RabbitEntity__Action.NONE);
                this.checkLandingDelay();
            }

            if (this.getSkin() == 99 && this.jumpDelayTicks == 0) {
                PlayerEntity var4 = this.world.getNearestPlayer(this, 4.0);
                if (var4 != null && this.squaredDistanceTo(var4) < 16.0) {
                    this.attackTarget = var4;
                    this.lookTowards(var4.x, var4.z);
                    this.startJumping(RabbitEntity__Action.ATTACK);
                    this.attacking = true;
                    return;
                }

                this.attackTarget = null;
            }

            RabbitEntity__JumpControl var5 = (RabbitEntity__JumpControl)this.jumpControl;
            if (!var5.isActive()) {
                if (this.movementControl.isMoving() && this.jumpDelayTicks == 0) {
                    Path var2 = this.entityNavigation.getPath();
                    Vec3d var3 = new Vec3d(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ());
                    if (var2 != null && var2.getCurrentIndex() < var2.length()) {
                        var3 = var2.getCurrentPos(this);
                    }

                    this.lookTowards(var3.x, var3.z);
                    this.startJumping(this.action);
                }
            } else if (!var5.canJump()) {
                this.enableJumping();
            }
        } else if (this.isJumping()) {
            if (this.attackTarget != null) {
                this.lookTowards(this.attackTarget.x, this.attackTarget.z);
            }

            if (!this.lastOnGround) {
                this.lastOnGround = this.entityNavigation.isDone();
            }
        }

        this.attacking = this.onGround;
    }

    private void lookTowards(double var1, double var3) {
        this.yaw = (float)(Math.atan2(var3 - this.z, var1 - this.x) * 180.0 / (float) Math.PI) - 90.0F;
    }

    private void enableJumping() {
        ((RabbitEntity__JumpControl)this.jumpControl).setCanJump(true);
    }

    private void disableJumping() {
        ((RabbitEntity__JumpControl)this.jumpControl).setCanJump(false);
    }

    private void setLandingDelay() {
        this.jumpDelayTicks = this.getJumpDelay();
    }

    private void checkLandingDelay() {
        this.setLandingDelay();
        this.disableJumping();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.jumpTicks != this.jumpDuration) {
            this.jumpTicks++;
            this.setJumpProgress((float)this.jumpTicks / this.jumpDuration);
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            this.setJumpProgress(0.0F);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("RabbitType", this.getSkin());
        var1.putInt("MoreCarrotTicks", this.ticksBeforeHungry);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setVariant(var1.getInt("RabbitType"));
        this.ticksBeforeHungry = var1.getInt("MoreCarrotTicks");
    }

    @Override
    protected String getAmbientSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public boolean tryDamage(Entity var1) {
        return var1.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return this.isInvulnerable(var1) ? false : super.takeDamage(var1, var2);
    }

    @Override
    protected void dropRareItem() {
        this.dropItem(new ItemStack(Items.RABBIT_FOOT, 1), 0.0F);
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(2) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.RABBIT_HIDE, 1);
        }

        var3 = this.random.nextInt(2);

        for (int var6 = 0; var6 < var3; var6++) {
            if (this.isOnFire()) {
                this.dropItem(Items.COOKED_RABBIT, 1);
            } else {
                this.dropItem(Items.RABBIT, 1);
            }
        }
    }

    private boolean isTempting(Item var1) {
        return var1 == Items.CARROT || var1 == Items.GOLDEN_CARROT || var1 == Item.byBlock(Blocks.YELLOW_FLOWER);
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (this.isJumping() && this.nextAction == RabbitEntity__Action.ATTACK && var1.takeDamage(DamageSource.mob(this), 8.0F)) {
            this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (!this.isTamed() && this.temptGoal.isActive() && var2 != null && this.isTempting(var2.getItem()) && var1.squaredDistanceTo(this) < 9.0) {
            if (!var1.abilities.creativeMode) {
                var2.size--;
            }

            if (var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.setOwnerName(var1.getUuid().toString());
                    this.addTamingParticles(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        } else {
            return super.interactMob(var1);
        }
    }

    public RabbitEntity makeChild(PassiveEntity var1) {
        RabbitEntity var2 = new RabbitEntity(this.world);
        if (this.isTamed()) {
            var2.setOwnerName(this.getOwnerName());
            var2.setTamed(true);
            var2.setVariant(this.getSkin());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && this.isTempting(var1.getItem());
    }

    @Override
    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (!this.isTamed()) {
            return false;
        }

        if (!(var1 instanceof RabbitEntity)) {
            return false;
        }

        RabbitEntity var2 = (RabbitEntity)var1;
        return !var2.isTamed() ? false : this.isInLove() && var2.isInLove();
    }

    public int getSkin() {
        return this.syncedData.getByte(18);
    }

    public void setVariant(int var1) {
        this.syncedData.update(18, (byte)var1);
        this.onTamedChanged();
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        } else {
            return this.isTamed() ? I18n.translate("entity.Rabbit.name") : super.getName();
        }
    }

    @Override
    public void setTamed(boolean var1) {
        super.setTamed(var1);
    }

    @Override
    protected void onTamedChanged() {
        if (this.getSkin() == 99) {
            if (this.fleeWolfGoal != null) {
                this.goalSelector.removeGoal(this.fleeWolfGoal);
            }

            this.fleeWolfGoal = null;
        } else {
            if (this.fleeWolfGoal == null) {
                this.fleeWolfGoal = new RabbitEntity__FleeEntityGoal(this, new RabbitEntity__20905053(this), 16.0F, 0.8, 1.33);
            }

            this.goalSelector.removeGoal(this.fleeWolfGoal);
            if (!this.isTamed()) {
                this.goalSelector.addGoal(4, this.fleeWolfGoal);
            }
        }
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        if (this.world.random.nextInt(7) == 0) {
            for (int var3 = 0; var3 < 2; var3++) {
                RabbitEntity var4 = new RabbitEntity(this.world);
                var4.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                this.world.addEntity(var4);
            }
        }

        return var2;
    }

    private boolean isHungry() {
        return this.ticksBeforeHungry == 0;
    }

    protected int getJumpDelay() {
        return this.action.getJumpDelay();
    }

    protected String getJumpSound() {
        return "mob.rabbit.hop";
    }

    protected void onEatFromGarden() {
        this.world
            .addParticle(
                ParticleType.BLOCK_DUST,
                this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                this.y + 0.5 + this.random.nextFloat() * this.height,
                this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                0.0,
                0.0,
                0.0,
                Block.serialize(Blocks.CARROTS.getStateFromMetadata(7))
            );
        this.ticksBeforeHungry = 100;
    }
}


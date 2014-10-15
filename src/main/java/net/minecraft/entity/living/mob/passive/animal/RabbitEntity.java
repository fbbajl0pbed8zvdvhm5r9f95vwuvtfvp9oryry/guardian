package net.minecraft.entity.living.mob.passive.animal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class RabbitEntity extends AnimalEntity {
    private RabbitEntity__FleeEntityGoal fleeWolfGoal;
    private int jumpTicks = 0;
    private int jumpDuration = 0;
    private boolean jumping = false;
    private boolean lastOnGround = false;
    private int jumpDelayTicks = 0;
    private RabbitEntity__Action action = RabbitEntity__Action.HOP;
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
        this.goalSelector.addGoal(1, new RabbitEntity__PanicGoal(this, 1.33));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.0, Items.CARROT, false));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.0, Items.GOLDEN_CARROT, false));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.0, Item.byBlock(Blocks.YELLOW_FLOWER), false));
        this.goalSelector.addGoal(3, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(5, new RabbitEntity__RaidFarmGoal(this));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.fleeWolfGoal = new RabbitEntity__FleeEntityGoal(this, WolfEntity.class, 16.0F, 1.33, 1.33);
        this.goalSelector.addGoal(4, this.fleeWolfGoal);
        this.setSpeed(0.0);
    }

    @Override
    protected float getJumpStrength() {
        return this.movementControl.isMoving() && this.movementControl.getY() > this.y + 0.5 ? 0.5F : this.action.getJumpStrength();
    }

    public void setAction(RabbitEntity__Action var1) {
        this.action = var1;
    }

    @Environment(EnvType.CLIENT)
    public float getJumpCompletion(float var1) {
        return this.jumpDuration == 0 ? 0.0F : (this.jumpTicks + var1) / this.jumpDuration;
    }

    public void setSpeed(double var1) {
        this.getNavigation().setSpeed(var1);
        this.movementControl.update(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ(), var1);
    }

    public void startAction(boolean var1, RabbitEntity__Action var2) {
        super.setJumping(var1);
        if (!var1) {
            if (this.action == RabbitEntity__Action.ATTACK) {
                this.action = RabbitEntity__Action.HOP;
            }
        } else {
            this.setSpeed(1.5 * var2.getSpeed());
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        }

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
    }

    @Override
    public void mobAiTick() {
        if (this.movementControl.getSpeed() > 0.8) {
            this.setAction(RabbitEntity__Action.SPRINT);
        } else if (this.action != RabbitEntity__Action.ATTACK) {
            this.setAction(RabbitEntity__Action.HOP);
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
            if (!this.lastOnGround) {
                this.startAction(false, RabbitEntity__Action.NONE);
                this.checkLandingDelay();
            }

            if (this.getSkin() == 99 && this.jumpDelayTicks == 0) {
                LivingEntity var1 = this.getAttackTarget();
                if (var1 != null && this.squaredDistanceTo(var1) < 16.0) {
                    this.lookTowards(var1.x, var1.z);
                    this.movementControl.update(var1.x, var1.y, var1.z, this.movementControl.getSpeed());
                    this.startJumping(RabbitEntity__Action.ATTACK);
                    this.lastOnGround = true;
                }
            }

            RabbitEntity__JumpControl var4 = (RabbitEntity__JumpControl)this.jumpControl;
            if (!var4.isActive()) {
                if (this.movementControl.isMoving() && this.jumpDelayTicks == 0) {
                    Path var2 = this.entityNavigation.getPath();
                    Vec3d var3 = new Vec3d(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ());
                    if (var2 != null && var2.getCurrentIndex() < var2.length()) {
                        var3 = var2.getCurrentPos(this);
                    }

                    this.lookTowards(var3.x, var3.z);
                    this.startJumping(this.action);
                }
            } else if (!var4.canJump()) {
                this.enableJumping();
            }
        }

        this.lastOnGround = this.onGround;
    }

    @Override
    public void tickSprintingEffect() {
    }

    private void lookTowards(double var1, double var3) {
        this.yaw = (float)(MathHelper.fastAtan2(var3 - this.z, var1 - this.x) * 180.0 / (float) Math.PI) - 90.0F;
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
            if (this.jumpTicks == 0 && !this.world.isClient) {
                this.world.doEntityEvent(this, (byte)1);
            }

            this.jumpTicks++;
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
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

    protected String getJumpSound() {
        return "mob.rabbit.hop";
    }

    @Override
    protected String getAmbientSound() {
        return "mob.rabbit.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.rabbit.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.rabbit.death";
    }

    @Override
    public boolean tryDamage(Entity var1) {
        if (this.getSkin() == 99) {
            this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            return var1.takeDamage(DamageSource.mob(this), 8.0F);
        } else {
            return var1.takeDamage(DamageSource.mob(this), 3.0F);
        }
    }

    @Override
    public int getArmorProtection() {
        return this.getSkin() == 99 ? 8 : super.getArmorProtection();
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

    public RabbitEntity makeChild(PassiveEntity var1) {
        RabbitEntity var2 = new RabbitEntity(this.world);
        if (var1 instanceof RabbitEntity) {
            var2.setVariant(this.random.nextBoolean() ? this.getSkin() : ((RabbitEntity)var1).getSkin());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && this.isTempting(var1.getItem());
    }

    public int getSkin() {
        return this.syncedData.getByte(18);
    }

    public void setVariant(int var1) {
        if (var1 == 99) {
            this.goalSelector.removeGoal(this.fleeWolfGoal);
            this.goalSelector.addGoal(4, new RabbitEntity__EvilAttackGoal(this));
            this.targetSelector.addGoal(1, new RevengeGoal(this, false));
            this.targetSelector.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
            this.targetSelector.addGoal(2, new ActiveTargetGoal(this, WolfEntity.class, true));
            if (!this.hasCustomName()) {
                this.setCustomName(I18n.translate("entity.KillerBunny.name"));
            }
        }

        this.syncedData.update(18, (byte)var1);
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        int var3 = this.random.nextInt(6);
        boolean var4 = false;
        if (var2 instanceof RabbitEntity__Data) {
            var3 = ((RabbitEntity__Data)var2).variant;
            var4 = true;
        } else {
            var2 = new RabbitEntity__Data(var3);
        }

        this.setVariant(var3);
        if (var4) {
            this.setBreedingAge(-24000);
        }

        return var2;
    }

    private boolean isHungry() {
        return this.ticksBeforeHungry == 0;
    }

    protected int getJumpDelay() {
        return this.action.getJumpDelay();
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

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 1) {
            this.doSprintingEffect();
            this.jumpDuration = 10;
            this.jumpTicks = 0;
        } else {
            super.doEvent(var1);
        }
    }
}


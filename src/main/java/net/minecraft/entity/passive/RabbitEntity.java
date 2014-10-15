package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2624;
import net.minecraft.class_2625;
import net.minecraft.class_2626;
import net.minecraft.class_2627;
import net.minecraft.class_2628;
import net.minecraft.class_2629;
import net.minecraft.class_2630;
import net.minecraft.class_2631;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class RabbitEntity extends AnimalEntity {
    private class_2626 field_11977;
    private int jumpTicks = 0;
    private int jumpDuration = 0;
    private boolean field_11980 = false;
    private boolean lastOnGround = false;
    private int ticksUntilJump = 0;
    private class_2625 field_11983 = class_2625.HOP;
    private int moreCarrotTicks = 0;
    private PlayerEntity field_11985 = null;

    public RabbitEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 0.7F);
        this.jumpControl = new class_2628(this, this);
        this.entityMotionHelper = new class_2629(this);
        ((MobNavigation)this.getNavigation()).method_11027(true);
        this.navigation.method_11038(2.5F);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(1, new class_2630(this, 1.33));
        this.goals.add(2, new TemptGoal(this, 1.0, Items.CARROT, false));
        this.goals.add(2, new TemptGoal(this, 1.0, Items.GOLDEN_CARROT, false));
        this.goals.add(2, new TemptGoal(this, 1.0, Item.fromBlock(Blocks.YELLOW_FLOWER), false));
        this.goals.add(3, new BreedGoal(this, 0.8));
        this.goals.add(5, new class_2631(this));
        this.goals.add(5, new WanderAroundGoal(this, 0.6));
        this.goals.add(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.field_11977 = new class_2626(this, WolfEntity.class, 16.0F, 1.33, 1.33);
        this.goals.add(4, this.field_11977);
        this.setSpeed(0.0);
    }

    @Override
    protected float getJumpVelocity() {
        return this.entityMotionHelper.isMoving() && this.entityMotionHelper.getTargetY() > this.y + 0.5 ? 0.5F : this.field_11983.method_11094();
    }

    public void method_11074(class_2625 var1) {
        this.field_11983 = var1;
    }

    @Environment(EnvType.CLIENT)
    public float getJumpProgress(float var1) {
        return this.jumpDuration == 0 ? 0.0F : (this.jumpTicks + var1) / this.jumpDuration;
    }

    public void setSpeed(double var1) {
        this.getNavigation().setSpeed(var1);
        this.entityMotionHelper.moveTo(this.entityMotionHelper.getTargetX(), this.entityMotionHelper.getTargetY(), this.entityMotionHelper.getTargetZ(), var1);
    }

    public void method_11077(boolean var1, class_2625 var2) {
        super.setJumping(var1);
        if (!var1) {
            if (this.field_11983 == class_2625.ATTACK) {
                this.field_11983 = class_2625.HOP;
            }
        } else {
            this.setSpeed(1.5 * var2.method_11093());
            this.playSound(this.getHopSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        }

        this.field_11980 = var1;
    }

    public void method_11080(class_2625 var1) {
        this.method_11077(true, var1);
        this.jumpDuration = var1.method_11096();
        this.jumpTicks = 0;
    }

    public boolean method_11081() {
        return this.field_11980;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(18, (byte)0);
    }

    @Override
    public void creatureTick() {
        if (this.entityMotionHelper.getSpeed() > 0.8) {
            this.method_11074(class_2625.SPRINT);
        } else if (this.field_11983 != class_2625.ATTACK) {
            this.method_11074(class_2625.HOP);
        }

        if (this.ticksUntilJump > 0) {
            this.ticksUntilJump--;
        }

        if (this.moreCarrotTicks > 0) {
            this.moreCarrotTicks = this.moreCarrotTicks - this.random.nextInt(3);
            if (this.moreCarrotTicks < 0) {
                this.moreCarrotTicks = 0;
            }
        }

        if (this.onGround) {
            if (!this.lastOnGround) {
                this.method_11077(false, class_2625.NONE);
                this.method_11089();
            }

            if (this.getRabbitType() == 99 && this.ticksUntilJump == 0) {
                LivingEntity var1 = this.getTarget();
                if (var1 != null && this.squaredDistanceTo(var1) < 16.0) {
                    this.lookTowards(var1.x, var1.z);
                    this.entityMotionHelper.moveTo(var1.x, var1.y, var1.z, this.entityMotionHelper.getSpeed());
                    this.method_11080(class_2625.ATTACK);
                    this.lastOnGround = true;
                }
            }

            class_2628 var4 = (class_2628)this.jumpControl;
            if (!var4.method_11098()) {
                if (this.entityMotionHelper.isMoving() && this.ticksUntilJump == 0) {
                    Path var2 = this.navigation.getCurrentPath();
                    Vec3d var3 = new Vec3d(this.entityMotionHelper.getTargetX(), this.entityMotionHelper.getTargetY(), this.entityMotionHelper.getTargetZ());
                    if (var2 != null && var2.getCurrentNode() < var2.getNodeCount()) {
                        var3 = var2.getCurrentPosition(this);
                    }

                    this.lookTowards(var3.x, var3.z);
                    this.method_11080(this.field_11983);
                }
            } else if (!var4.method_11099()) {
                this.method_11086();
            }
        }

        this.lastOnGround = this.onGround;
    }

    @Override
    public void attemptSprintingParticles() {
    }

    private void lookTowards(double var1, double var3) {
        this.yaw = (float)(MathHelper.atan2(var3 - this.z, var1 - this.x) * 180.0 / (float) Math.PI) - 90.0F;
    }

    private void method_11086() {
        ((class_2628)this.jumpControl).method_11097(true);
    }

    private void method_11087() {
        ((class_2628)this.jumpControl).method_11097(false);
    }

    private void method_11088() {
        this.ticksUntilJump = this.method_11084();
    }

    private void method_11089() {
        this.method_11088();
        this.method_11087();
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.jumpTicks != this.jumpDuration) {
            if (this.jumpTicks == 0 && !this.world.isClient) {
                this.world.sendEntityStatus(this, (byte)1);
            }

            this.jumpTicks++;
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
        }
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(10.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("RabbitType", this.getRabbitType());
        var1.putInt("MoreCarrotTicks", this.moreCarrotTicks);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setRabbitType(var1.getInt("RabbitType"));
        this.moreCarrotTicks = var1.getInt("MoreCarrotTicks");
    }

    protected String getHopSound() {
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
    public boolean tryAttack(Entity var1) {
        if (this.getRabbitType() == 99) {
            this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            return var1.damage(DamageSource.mob(this), 8.0F);
        } else {
            return var1.damage(DamageSource.mob(this), 3.0F);
        }
    }

    @Override
    public int getArmorProtectionValue() {
        return this.getRabbitType() == 99 ? 8 : super.getArmorProtectionValue();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return this.isInvulnerableTo(var1) ? false : super.damage(var1, var2);
    }

    @Override
    protected void method_4473() {
        this.dropItem(new ItemStack(Items.RABBIT_FOOT, 1), 0.0F);
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(2) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.RABBIT_HIDE, 1);
        }

        var3 = this.random.nextInt(2);

        for (int var6 = 0; var6 < var3; var6++) {
            if (this.isOnFire()) {
                this.dropItem(Items.COOKED_RABBIT, 1);
            } else {
                this.dropItem(Items.RAW_RABBIT, 1);
            }
        }
    }

    private boolean method_11076(Item var1) {
        return var1 == Items.CARROT || var1 == Items.GOLDEN_CARROT || var1 == Item.fromBlock(Blocks.YELLOW_FLOWER);
    }

    public RabbitEntity breed(PassiveEntity var1) {
        RabbitEntity var2 = new RabbitEntity(this.world);
        if (var1 instanceof RabbitEntity) {
            var2.setRabbitType(this.random.nextBoolean() ? this.getRabbitType() : ((RabbitEntity)var1).getRabbitType());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && this.method_11076(var1.getItem());
    }

    public int getRabbitType() {
        return this.dataTracker.getByte(18);
    }

    public void setRabbitType(int var1) {
        if (var1 == 99) {
            this.goals.method_4497(this.field_11977);
            this.goals.add(4, new class_2624(this));
            this.attackGoals.add(1, new RevengeGoal(this, false));
            this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
            this.attackGoals.add(2, new FollowTargetGoal(this, WolfEntity.class, true));
            if (!this.hasCustomName()) {
                this.setCustomName(CommonI18n.translate("entity.KillerBunny.name"));
            }
        }

        this.dataTracker.setProperty(18, (byte)var1);
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        int var3 = this.random.nextInt(6);
        boolean var4 = false;
        if (var2 instanceof class_2627) {
            var3 = ((class_2627)var2).field_11997;
            var4 = true;
        } else {
            var2 = new class_2627(var3);
        }

        this.setRabbitType(var3);
        if (var4) {
            this.setAge(-24000);
        }

        return var2;
    }

    private boolean wantsCarrots() {
        return this.moreCarrotTicks == 0;
    }

    protected int method_11084() {
        return this.field_11983.method_11095();
    }

    protected void method_11085() {
        this.world
            .addParticle(
                ParticleType.BLOCK_DUST,
                this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                this.y + 0.5 + this.random.nextFloat() * this.height,
                this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                0.0,
                0.0,
                0.0,
                Block.getByBlockState(Blocks.CARROTS.stateFromData(7))
            );
        this.moreCarrotTicks = 100;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 1) {
            this.spawnSprintingParticles();
            this.jumpDuration = 10;
            this.jumpTicks = 0;
        } else {
            super.handleStatus(var1);
        }
    }
}


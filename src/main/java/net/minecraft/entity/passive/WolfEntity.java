package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4537;
import net.minecraft.block.Block;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.FollowTargetIfTamedGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WolfBegGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WolfEntity extends TameableEntity {
    private float field_3727;
    private float field_3728;
    private boolean field_3729;
    private boolean field_3730;
    private float field_3731;
    private float field_3732;

    public WolfEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 0.8F);
        ((MobNavigation)this.getNavigation()).method_11027(true);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, this.sitGoal);
        this.goals.add(3, new PounceAtTargetGoal(this, 0.4F));
        this.goals.add(4, new MeleeAttackGoal(this, 1.0, true));
        this.goals.add(5, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
        this.goals.add(6, new BreedGoal(this, 1.0));
        this.goals.add(7, new WanderAroundGoal(this, 1.0));
        this.goals.add(8, new WolfBegGoal(this, 8.0F));
        this.goals.add(9, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(9, new LookAroundGoal(this));
        this.attackGoals.add(1, new TrackOwnerAttackerGoal(this));
        this.attackGoals.add(2, new AttackWithOwnerGoal(this));
        this.attackGoals.add(3, new RevengeGoal(this, true));
        this.attackGoals.add(4, new FollowTargetIfTamedGoal(this, AnimalEntity.class, false, new class_4537(this)));
        this.attackGoals.add(5, new FollowTargetGoal(this, SkeletonEntity.class, false));
        this.setTamed(false);
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
        if (this.isTamed()) {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        } else {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        }

        this.getAttributeContainer().register(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(2.0);
    }

    @Override
    public void setTarget(LivingEntity var1) {
        super.setTarget(var1);
        if (var1 == null) {
            this.updateAnger(false);
        } else if (!this.isTamed()) {
            this.updateAnger(true);
        }
    }

    @Override
    protected void creatureTick() {
        this.dataTracker.setProperty(18, this.getHealth());
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(18, new Float(this.getHealth()));
        this.dataTracker.track(19, new Byte((byte)0));
        this.dataTracker.track(20, new Byte((byte)DyeColor.RED.getId()));
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.wolf.step", 0.15F, 1.0F);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("Angry", this.isAngry());
        var1.putByte("CollarColor", (byte)this.getCollarColor().getSwappedId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.updateAnger(var1.getBoolean("Angry"));
        if (var1.contains("CollarColor", 99)) {
            this.setCollarColor(DyeColor.getById(var1.getByte("CollarColor")));
        }
    }

    @Override
    protected String getAmbientSound() {
        if (this.isAngry()) {
            return "mob.wolf.growl";
        } else if (this.random.nextInt(3) == 0) {
            return this.isTamed() && this.dataTracker.getFloat(18) < 10.0F ? "mob.wolf.whine" : "mob.wolf.panting";
        } else {
            return "mob.wolf.bark";
        }
    }

    @Override
    protected String getHurtSound() {
        return "mob.wolf.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.wolf.death";
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected Item getDefaultDrop() {
        return Item.byRawId(-1);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.world.isClient && this.field_3729 && !this.field_3730 && !this.shouldContinue() && this.onGround) {
            this.field_3730 = true;
            this.field_3731 = 0.0F;
            this.field_3732 = 0.0F;
            this.world.sendEntityStatus(this, (byte)8);
        }

        if (!this.world.isClient && this.getTarget() == null && this.isAngry()) {
            this.updateAnger(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.field_3728 = this.field_3727;
        if (this.method_2875()) {
            this.field_3727 = this.field_3727 + (1.0F - this.field_3727) * 0.4F;
        } else {
            this.field_3727 = this.field_3727 + (0.0F - this.field_3727) * 0.4F;
        }

        if (this.tickFire()) {
            this.field_3729 = true;
            this.field_3730 = false;
            this.field_3731 = 0.0F;
            this.field_3732 = 0.0F;
        } else if ((this.field_3729 || this.field_3730) && this.field_3730) {
            if (this.field_3731 == 0.0F) {
                this.playSound("mob.wolf.shake", this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.field_3732 = this.field_3731;
            this.field_3731 += 0.05F;
            if (this.field_3732 >= 2.0F) {
                this.field_3729 = false;
                this.field_3730 = false;
                this.field_3732 = 0.0F;
                this.field_3731 = 0.0F;
            }

            if (this.field_3731 > 0.4F) {
                float var1 = (float)this.getBoundingBox().minY;
                int var2 = (int)(MathHelper.sin((this.field_3731 - 0.4F) * (float) Math.PI) * 7.0F);

                for (int var3 = 0; var3 < var2; var3++) {
                    float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width * 0.5F;
                    float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width * 0.5F;
                    this.world.addParticle(ParticleType.WATER, this.x + var4, var1 + 0.8F, this.z + var5, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean method_2881() {
        return this.field_3729;
    }

    @Environment(EnvType.CLIENT)
    public float method_2879(float var1) {
        return 0.75F + (this.field_3732 + (this.field_3731 - this.field_3732) * var1) / 2.0F * 0.25F;
    }

    @Environment(EnvType.CLIENT)
    public float method_2876(float var1, float var2) {
        float var3 = (this.field_3732 + (this.field_3731 - this.field_3732) * var1 + var2) / 1.8F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        } else if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return MathHelper.sin(var3 * (float) Math.PI) * MathHelper.sin(var3 * (float) Math.PI * 11.0F) * 0.15F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float method_2880(float var1) {
        return (this.field_3728 + (this.field_3727 - this.field_3728) * var1) * 0.15F * (float) Math.PI;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.8F;
    }

    @Override
    public int getLookPitchSpeed() {
        return this.isSitting() ? 20 : super.getLookPitchSpeed();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        this.sitGoal.setEnabledWithOwner(false);
        if (var3 != null && !(var3 instanceof PlayerEntity) && !(var3 instanceof AbstractArrowEntity)) {
            var2 = (var2 + 1.0F) / 2.0F;
        }

        return super.damage(var1, var2);
    }

    @Override
    public boolean tryAttack(Entity var1) {
        boolean var2 = var1.damage(DamageSource.mob(this), (int)this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).getValue());
        if (var2) {
            this.dealDamage(this, var1);
        }

        return var2;
    }

    @Override
    public void setTamed(boolean var1) {
        super.setTamed(var1);
        if (var1) {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        } else {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        }

        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(4.0);
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (this.isTamed()) {
            if (var2 != null) {
                if (var2.getItem() instanceof FoodItem) {
                    FoodItem var3 = (FoodItem)var2.getItem();
                    if (var3.isMeat() && this.dataTracker.getFloat(18) < 20.0F) {
                        if (!var1.abilities.creativeMode) {
                            var2.count--;
                        }

                        this.heal(var3.getHungerPoints(var2));
                        if (var2.count <= 0) {
                            var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                        }

                        return true;
                    }
                } else if (var2.getItem() == Items.DYE) {
                    DyeColor var4 = DyeColor.getById(var2.getData());
                    if (var4 != this.getCollarColor()) {
                        this.setCollarColor(var4);
                        if (!var1.abilities.creativeMode && --var2.count <= 0) {
                            var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                        }

                        return true;
                    }
                }
            }

            if (this.isOwner(var1) && !this.world.isClient && !this.isBreedingItem(var2)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
        } else if (var2 != null && var2.getItem() == Items.BONE && !this.isAngry()) {
            if (!var1.abilities.creativeMode) {
                var2.count--;
            }

            if (var2.count <= 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.navigation.stop();
                    this.setTarget(null);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.setHealth(20.0F);
                    this.method_2713(var1.getUuid().toString());
                    this.showEmoteParticle(true);
                    this.world.sendEntityStatus(this, (byte)7);
                } else {
                    this.showEmoteParticle(false);
                    this.world.sendEntityStatus(this, (byte)6);
                }
            }

            return true;
        }

        return super.method_2537(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 8) {
            this.field_3730 = true;
            this.field_3731 = 0.0F;
            this.field_3732 = 0.0F;
        } else {
            super.handleStatus(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float method_2882() {
        if (this.isAngry()) {
            return 1.5393804F;
        } else {
            return this.isTamed() ? (0.55F - (20.0F - this.dataTracker.getFloat(18)) * 0.02F) * (float) Math.PI : (float) (Math.PI / 5);
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        if (var1 == null) {
            return false;
        } else {
            return !(var1.getItem() instanceof FoodItem) ? false : ((FoodItem)var1.getItem()).isMeat();
        }
    }

    @Override
    public int getLimitPerChunk() {
        return 8;
    }

    public boolean isAngry() {
        return (this.dataTracker.getByte(16) & 2) != 0;
    }

    public void updateAnger(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 2));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -3));
        }
    }

    public DyeColor getCollarColor() {
        return DyeColor.getById(this.dataTracker.getByte(20) & 15);
    }

    public void setCollarColor(DyeColor var1) {
        this.dataTracker.setProperty(20, (byte)(var1.getSwappedId() & 15));
    }

    public WolfEntity breed(PassiveEntity var1) {
        WolfEntity var2 = new WolfEntity(this.world);
        String var3 = this.getOwnerId();
        if (var3 != null && var3.trim().length() > 0) {
            var2.method_2713(var3);
            var2.setTamed(true);
        }

        return var2;
    }

    public void setBegging(boolean var1) {
        if (var1) {
            this.dataTracker.setProperty(19, (byte)1);
        } else {
            this.dataTracker.setProperty(19, (byte)0);
        }
    }

    @Override
    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        } else if (!this.isTamed()) {
            return false;
        } else if (!(var1 instanceof WolfEntity)) {
            return false;
        } else {
            WolfEntity var2 = (WolfEntity)var1;
            if (!var2.isTamed()) {
                return false;
            } else {
                return var2.isSitting() ? false : this.isInLove() && var2.isInLove();
            }
        }
    }

    public boolean method_2875() {
        return this.dataTracker.getByte(19) == 1;
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return !this.isTamed() && this.ticksAlive > 2400;
    }

    @Override
    public boolean canAttackWithOwner(LivingEntity var1, LivingEntity var2) {
        if (!(var1 instanceof CreeperEntity) && !(var1 instanceof GhastEntity)) {
            if (var1 instanceof WolfEntity) {
                WolfEntity var3 = (WolfEntity)var1;
                if (var3.isTamed() && var3.getOwner() == var2) {
                    return false;
                }
            }

            return var1 instanceof PlayerEntity && var2 instanceof PlayerEntity && !((PlayerEntity)var2).shouldDamagePlayer((PlayerEntity)var1)
                ? false
                : !(var1 instanceof HorseBaseEntity) || !((HorseBaseEntity)var1).isTame();
        } else {
            return false;
        }
    }

    @Override
    public boolean isTameable() {
        return !this.isAngry() && super.isTameable();
    }
}


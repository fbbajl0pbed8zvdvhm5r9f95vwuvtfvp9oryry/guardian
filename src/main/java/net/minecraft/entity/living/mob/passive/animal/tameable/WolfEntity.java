package net.minecraft.entity.living.mob.passive.animal.tameable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.OwnerHurtGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WolfBegGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WolfEntity extends TameableEntity {
    private float headRollAngle;
    private float lastHeadRollAngle;
    private boolean wet;
    private boolean shaking;
    private float shakeProgress;
    private float lastShakeProgress;

    public WolfEntity(World var1) {
        super(var1);
        this.setSize(0.6F, 0.8F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(3, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
        this.goalSelector.addGoal(6, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new WolfBegGoal(this, 8.0F));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(9, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new AttackWithOwnerGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtGoal(this));
        this.targetSelector.addGoal(3, new RevengeGoal(this, true));
        this.targetSelector.addGoal(4, new UntamedActiveTargetGoal(this, AnimalEntity.class, false, new WolfEntity__00124176(this)));
        this.targetSelector.addGoal(5, new ActiveTargetGoal(this, SkeletonEntity.class, false));
        this.setTamed(false);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        if (this.isTamed()) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(20.0);
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        }

        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(2.0);
    }

    @Override
    public void setAttackTarget(LivingEntity var1) {
        super.setAttackTarget(var1);
        if (var1 == null) {
            this.setAngry(false);
        } else if (!this.isTamed()) {
            this.setAngry(true);
        }
    }

    @Override
    protected void mobAiTick() {
        this.syncedData.update(18, this.getHealth());
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(18, new Float(this.getHealth()));
        this.syncedData.register(19, new Byte((byte)0));
        this.syncedData.register(20, new Byte((byte)DyeColor.RED.getId()));
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.wolf.step", 0.15F, 1.0F);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("Angry", this.isAngry());
        var1.putByte("CollarColor", (byte)this.getCollarColor().getMetadata());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setAngry(var1.getBoolean("Angry"));
        if (var1.contains("CollarColor", 99)) {
            this.setCollarColor(DyeColor.byMetadata(var1.getByte("CollarColor")));
        }
    }

    @Override
    protected String getAmbientSound() {
        if (this.isAngry()) {
            return "mob.wolf.growl";
        } else if (this.random.nextInt(3) == 0) {
            return this.isTamed() && this.syncedData.getFloat(18) < 10.0F ? "mob.wolf.whine" : "mob.wolf.panting";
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
    protected Item getDropItem() {
        return Item.byId(-1);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (!this.world.isClient && this.wet && !this.shaking && !this.isNavigating() && this.onGround) {
            this.shaking = true;
            this.shakeProgress = 0.0F;
            this.lastShakeProgress = 0.0F;
            this.world.doEntityEvent(this, (byte)8);
        }

        if (!this.world.isClient && this.getAttackTarget() == null && this.isAngry()) {
            this.setAngry(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.lastHeadRollAngle = this.headRollAngle;
        if (this.isBegging()) {
            this.headRollAngle = this.headRollAngle + (1.0F - this.headRollAngle) * 0.4F;
        } else {
            this.headRollAngle = this.headRollAngle + (0.0F - this.headRollAngle) * 0.4F;
        }

        if (this.isInWaterOrRain()) {
            this.wet = true;
            this.shaking = false;
            this.shakeProgress = 0.0F;
            this.lastShakeProgress = 0.0F;
        } else if ((this.wet || this.shaking) && this.shaking) {
            if (this.shakeProgress == 0.0F) {
                this.playSound("mob.wolf.shake", this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.lastShakeProgress = this.shakeProgress;
            this.shakeProgress += 0.05F;
            if (this.lastShakeProgress >= 2.0F) {
                this.wet = false;
                this.shaking = false;
                this.lastShakeProgress = 0.0F;
                this.shakeProgress = 0.0F;
            }

            if (this.shakeProgress > 0.4F) {
                float var1 = (float)this.getShape().minY;
                int var2 = (int)(MathHelper.sin((this.shakeProgress - 0.4F) * (float) Math.PI) * 7.0F);

                for (int var3 = 0; var3 < var2; var3++) {
                    float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width * 0.5F;
                    float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width * 0.5F;
                    this.world
                        .addParticle(ParticleType.WATER_SPLASH, this.x + var4, var1 + 0.8F, this.z + var5, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean isWet() {
        return this.wet;
    }

    @Environment(EnvType.CLIENT)
    public float getShakeProgress(float var1) {
        return 0.75F + (this.lastShakeProgress + (this.shakeProgress - this.lastShakeProgress) * var1) / 2.0F * 0.25F;
    }

    @Environment(EnvType.CLIENT)
    public float getShakeAngle(float var1, float var2) {
        float var3 = (this.lastShakeProgress + (this.shakeProgress - this.lastShakeProgress) * var1 + var2) / 1.8F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        } else if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return MathHelper.sin(var3 * (float) Math.PI) * MathHelper.sin(var3 * (float) Math.PI * 11.0F) * 0.15F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float getHeadRollAngle(float var1) {
        return (this.lastHeadRollAngle + (this.headRollAngle - this.lastHeadRollAngle) * var1) * 0.15F * (float) Math.PI;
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
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        this.sitGoal.setEnabledWithOwner(false);
        if (var3 != null && !(var3 instanceof PlayerEntity) && !(var3 instanceof ArrowEntity)) {
            var2 = (var2 + 1.0F) / 2.0F;
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    public boolean tryDamage(Entity var1) {
        boolean var2 = var1.takeDamage(DamageSource.mob(this), (int)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
        if (var2) {
            this.damageEntity(this, var1);
        }

        return var2;
    }

    @Override
    public void setTamed(boolean var1) {
        super.setTamed(var1);
        if (var1) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(20.0);
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        }

        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (this.isTamed()) {
            if (var2 != null) {
                if (var2.getItem() instanceof FoodItem) {
                    FoodItem var3 = (FoodItem)var2.getItem();
                    if (var3.canBeCooked() && this.syncedData.getFloat(18) < 20.0F) {
                        if (!var1.abilities.creativeMode) {
                            var2.size--;
                        }

                        this.heal(var3.getHungerPoints(var2));
                        if (var2.size <= 0) {
                            var1.inventory.setItem(var1.inventory.selectedSlot, null);
                        }

                        return true;
                    }
                } else if (var2.getItem() == Items.DYE) {
                    DyeColor var4 = DyeColor.byMetadata(var2.getMetadata());
                    if (var4 != this.getCollarColor()) {
                        this.setCollarColor(var4);
                        if (!var1.abilities.creativeMode && --var2.size <= 0) {
                            var1.inventory.setItem(var1.inventory.selectedSlot, null);
                        }

                        return true;
                    }
                }
            }

            if (this.isOwner(var1) && !this.world.isClient && !this.isBreedingItem(var2)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
                this.jumping = false;
                this.entityNavigation.stop();
                this.setAttackTarget(null);
            }
        } else if (var2 != null && var2.getItem() == Items.BONE && !this.isAngry()) {
            if (!var1.abilities.creativeMode) {
                var2.size--;
            }

            if (var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.entityNavigation.stop();
                    this.setAttackTarget(null);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.setHealth(20.0F);
                    this.setOwnerName(var1.getUuid().toString());
                    this.addTamingParticles(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        }

        return super.interactMob(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 8) {
            this.shaking = true;
            this.shakeProgress = 0.0F;
            this.lastShakeProgress = 0.0F;
        } else {
            super.doEvent(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getTailBob() {
        if (this.isAngry()) {
            return 1.5393804F;
        } else {
            return this.isTamed() ? (0.55F - (20.0F - this.syncedData.getFloat(18)) * 0.02F) * (float) Math.PI : (float) (Math.PI / 5);
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        if (var1 == null) {
            return false;
        } else {
            return !(var1.getItem() instanceof FoodItem) ? false : ((FoodItem)var1.getItem()).canBeCooked();
        }
    }

    @Override
    public int getLimitPerChunk() {
        return 8;
    }

    public boolean isAngry() {
        return (this.syncedData.getByte(16) & 2) != 0;
    }

    public void setAngry(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 2));
        } else {
            this.syncedData.update(16, (byte)(var2 & -3));
        }
    }

    public DyeColor getCollarColor() {
        return DyeColor.byMetadata(this.syncedData.getByte(20) & 15);
    }

    public void setCollarColor(DyeColor var1) {
        this.syncedData.update(20, (byte)(var1.getMetadata() & 15));
    }

    public WolfEntity makeChild(PassiveEntity var1) {
        WolfEntity var2 = new WolfEntity(this.world);
        String var3 = this.getOwnerName();
        if (var3 != null && var3.trim().length() > 0) {
            var2.setOwnerName(var3);
            var2.setTamed(true);
        }

        return var2;
    }

    public void setBegging(boolean var1) {
        if (var1) {
            this.syncedData.update(19, (byte)1);
        } else {
            this.syncedData.update(19, (byte)0);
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

    public boolean isBegging() {
        return this.syncedData.getByte(19) == 1;
    }

    @Override
    protected boolean canDespawn() {
        return !this.isTamed() && this.ticks > 2400;
    }

    @Override
    public boolean shouldAttack(LivingEntity var1, LivingEntity var2) {
        if (!(var1 instanceof CreeperEntity) && !(var1 instanceof GhastEntity)) {
            if (var1 instanceof WolfEntity) {
                WolfEntity var3 = (WolfEntity)var1;
                if (var3.isTamed() && var3.getOwner() == var2) {
                    return false;
                }
            }

            return var1 instanceof PlayerEntity && var2 instanceof PlayerEntity && !((PlayerEntity)var2).canAttack((PlayerEntity)var1)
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


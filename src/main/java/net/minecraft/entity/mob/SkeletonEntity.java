package net.minecraft.entity.mob;

import java.util.Calendar;
import net.minecraft.class_4993;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheNetherDimension;

public class SkeletonEntity extends HostileEntity implements RangedAttackMob {
    private ProjectileAttackGoal projectileAttackGoal = new ProjectileAttackGoal(this, 1.0, 20, 60, 15.0F);
    private MeleeAttackGoal meleeAttackGoal = new MeleeAttackGoal(this, PlayerEntity.class, 1.2, false);

    public SkeletonEntity(World var1) {
        super(var1);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new AvoidSunlightGoal(this));
        this.goals.add(2, this.field_22424);
        this.goals.add(3, new EscapeSunlightGoal(this, 1.0));
        this.goals.add(3, new FleeEntityGoal(this, new class_4993(this), 6.0F, 1.0, 1.2));
        this.goals.add(4, new WanderAroundGoal(this, 1.0));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
        this.attackGoals.add(3, new FollowTargetGoal(this, IronGolemEntity.class, true));
        if (var1 != null && !var1.isClient) {
            this.updateAttackType();
        }
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(13, new Byte((byte)0));
    }

    @Override
    protected String getAmbientSound() {
        return "mob.skeleton.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.skeleton.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.skeleton.death";
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.skeleton.step", 0.15F, 1.0F);
    }

    @Override
    public boolean tryAttack(Entity var1) {
        if (super.tryAttack(var1)) {
            if (this.getType() == 1 && var1 instanceof LivingEntity) {
                ((LivingEntity)var1).addStatusEffect(new StatusEffectInstance(StatusEffect.WITHER.id, 200));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.UNDEAD;
    }

    @Override
    public void tickMovement() {
        if (this.world.isDay() && !this.world.isClient) {
            float var1 = this.getBrightnessAtEyes(1.0F);
            BlockPos var2 = new BlockPos(this.x, Math.round(this.y), this.z);
            if (var1 > 0.5F && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.world.hasDirectSunlight(var2)) {
                boolean var3 = true;
                ItemStack var4 = this.getMainSlot(4);
                if (var4 != null) {
                    if (var4.isDamageable()) {
                        var4.setDamage(var4.getDamage() + this.random.nextInt(2));
                        if (var4.getDamage() >= var4.getMaxDamage()) {
                            this.method_6111(var4);
                            this.setArmorSlot(4, null);
                        }
                    }

                    var3 = false;
                }

                if (var3) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.world.isClient && this.getType() == 1) {
            this.setBounds(0.72F, 2.535F);
        }

        super.tickMovement();
    }

    @Override
    public void tickRiding() {
        super.tickRiding();
        if (this.vehicle instanceof PathAwareEntity) {
            PathAwareEntity var1 = (PathAwareEntity)this.vehicle;
            this.bodyYaw = var1.bodyYaw;
        }
    }

    @Override
    public void onKilled(DamageSource var1) {
        super.onKilled(var1);
        if (var1.getSource() instanceof AbstractArrowEntity && var1.getAttacker() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)var1.getAttacker();
            double var3 = var2.x - this.x;
            double var5 = var2.z - this.z;
            if (var3 * var3 + var5 * var5 >= 2500.0) {
                var2.incrementStat(AchievementsAndCriterions.SNIPE_SKELETON);
            }
        } else if (var1.getAttacker() instanceof CreeperEntity
            && ((CreeperEntity)var1.getAttacker()).method_3074()
            && ((CreeperEntity)var1.getAttacker()).shouldDropHead()) {
            ((CreeperEntity)var1.getAttacker()).onHeadDropped();
            this.dropItem(new ItemStack(Items.SKULL, 1, this.getType() == 1 ? 1 : 0), 0.0F);
        }
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.ARROW;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        if (this.getType() == 1) {
            int var3 = this.random.nextInt(3 + var2) - 1;

            for (int var4 = 0; var4 < var3; var4++) {
                this.dropItem(Items.COAL, 1);
            }
        } else {
            int var5 = this.random.nextInt(3 + var2);

            for (int var7 = 0; var7 < var5; var7++) {
                this.dropItem(Items.ARROW, 1);
            }
        }

        int var6 = this.random.nextInt(3 + var2);

        for (int var8 = 0; var8 < var6; var8++) {
            this.dropItem(Items.BONE, 1);
        }
    }

    @Override
    protected void method_4473() {
        if (this.getType() == 1) {
            this.dropItem(new ItemStack(Items.SKULL, 1, 1), 0.0F);
        }
    }

    @Override
    protected void initEquipment(LocalDifficulty var1) {
        super.initEquipment(var1);
        this.setArmorSlot(0, new ItemStack(Items.BOW));
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        if (this.world.dimension instanceof TheNetherDimension && this.getRandom().nextInt(5) > 0) {
            this.goals.add(4, this.meleeAttackGoal);
            this.setType(1);
            this.setArmorSlot(0, new ItemStack(Items.STONE_SWORD));
            this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(4.0);
        } else {
            this.goals.add(4, this.projectileAttackGoal);
            this.initEquipment(var1);
            this.updateEnchantments(var1);
        }

        this.setCanPickUpLoot(this.random.nextFloat() < 0.55F * var1.getClampedLocalDifficulty());
        if (this.getMainSlot(4) == null) {
            Calendar var3 = this.world.getCalenderInstance();
            if (var3.get(2) + 1 == 10 && var3.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setArmorSlot(4, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.PUMPKIN));
                this.armorDropChances[4] = 0.0F;
            }
        }

        return var2;
    }

    public void updateAttackType() {
        this.goals.method_4497(this.meleeAttackGoal);
        this.goals.method_4497(this.projectileAttackGoal);
        ItemStack var1 = this.getStackInHand();
        if (var1 != null && var1.getItem() == Items.BOW) {
            this.goals.add(4, this.projectileAttackGoal);
        } else {
            this.goals.add(4, this.meleeAttackGoal);
        }
    }

    @Override
    public void rangedAttack(LivingEntity var1, float var2) {
        AbstractArrowEntity var3 = new AbstractArrowEntity(this.world, this, var1, 1.6F, 14 - this.world.getGlobalDifficulty().getId() * 4);
        int var4 = EnchantmentHelper.getLevel(Enchantment.POWER.id, this.getStackInHand());
        int var5 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, this.getStackInHand());
        var3.setDamage(var2 * 2.0F + (this.random.nextGaussian() * 0.25 + this.world.getGlobalDifficulty().getId() * 0.11F));
        if (var4 > 0) {
            var3.setDamage(var3.getDamage() + var4 * 0.5 + 0.5);
        }

        if (var5 > 0) {
            var3.setPunch(var5);
        }

        if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, this.getStackInHand()) > 0 || this.getType() == 1) {
            var3.setOnFireFor(100);
        }

        this.playSound("random.bow", 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(var3);
    }

    public int getType() {
        return this.dataTracker.getByte(13);
    }

    public void setType(int var1) {
        this.dataTracker.setProperty(13, (byte)var1);
        this.isFireImmune = var1 == 1;
        if (var1 == 1) {
            this.setBounds(0.72F, 2.535F);
        } else {
            this.setBounds(0.6F, 1.95F);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("SkeletonType", 99)) {
            byte var2 = var1.getByte("SkeletonType");
            this.setType(var2);
        }

        this.updateAttackType();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putByte("SkeletonType", (byte)this.getType());
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        super.setArmorSlot(var1, var2);
        if (!this.world.isClient && var1 == 0) {
            this.updateAttackType();
        }
    }

    @Override
    public float getEyeHeight() {
        return this.getType() == 1 ? super.getEyeHeight() : 1.74F;
    }

    @Override
    public double getHeightOffset() {
        return super.getHeightOffset() - 0.5;
    }
}


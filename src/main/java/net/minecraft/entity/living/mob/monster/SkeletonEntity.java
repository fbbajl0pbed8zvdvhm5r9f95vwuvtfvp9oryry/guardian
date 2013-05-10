package net.minecraft.entity.living.mob.monster;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.dimension.NetherDimension;

public class SkeletonEntity extends MonsterEntity implements RangedAttackMob {
    private ProjectileAttackGoal rangeAttackGoal = new ProjectileAttackGoal(this, 1.0, 20, 60, 15.0F);
    private MeleeAttackGoal meleeAttackGoal = new MeleeAttackGoal(this, PlayerEntity.class, 1.2, false);

    public SkeletonEntity(World var1) {
        super(var1);
        this.texture = "mob/skeleton.png";
        this.movementSpeed = 0.25F;
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new AvoidSunlightGoal(this));
        this.goalSelector.addGoal(3, new EscapeSunlightGoal(this, 1.0));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        if (var1 != null && !var1.isMultiplayer) {
            this.updateAttackType();
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(13, new Byte((byte)0));
    }

    @Override
    public boolean aiEnabled() {
        return true;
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
    protected void playStepSound(int var1, int var2, int var3, int var4) {
        this.playSound("mob.skeleton.step", 0.15F, 1.0F);
    }

    @Override
    public boolean tryDamage(Entity var1) {
        if (super.tryDamage(var1)) {
            if (this.getType() == 1 && var1 instanceof LivingEntity) {
                ((LivingEntity)var1).addStatusEffect(new StatusEffectInstance(StatusEffect.WITHER.id, 200));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public int getAttackDamage(Entity var1) {
        if (this.getType() == 1) {
            ItemStack var2 = this.getDisplayItemInHand();
            int var3 = 4;
            if (var2 != null) {
                var3 = (int)(var3 + var2.getAttackDamage(this));
            }

            return var3;
        } else {
            return super.getAttackDamage(var1);
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void mobTick() {
        if (this.world.isSunny() && !this.world.isMultiplayer) {
            float var1 = this.getBrightness(1.0F);
            if (var1 > 0.5F
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F
                && this.world.hasSkyAccess(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))) {
                boolean var2 = true;
                ItemStack var3 = this.getEquipment(4);
                if (var3 != null) {
                    if (var3.isDamageable()) {
                        var3.setDamage(var3.getDamage() + this.random.nextInt(2));
                        if (var3.getDamage() >= var3.getMaxDamage()) {
                            this.onBrokenItem(var3);
                            this.setEquipment(4, null);
                        }
                    }

                    var2 = false;
                }

                if (var2) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.world.isMultiplayer && this.getType() == 1) {
            this.setSize(0.72F, 2.34F);
        }

        super.mobTick();
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (this.vehicle instanceof PathFinderMobEntity) {
            PathFinderMobEntity var1 = (PathFinderMobEntity)this.vehicle;
            this.bodyYaw = var1.bodyYaw;
        }
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        if (var1.getSource() instanceof ArrowEntity && var1.getAttacker() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)var1.getAttacker();
            double var3 = var2.x - this.x;
            double var5 = var2.z - this.z;
            if (var3 * var3 + var5 * var5 >= 2500.0) {
                var2.incrementStat(Achievements.KILL_SKELETON_FROM_DISTANCE);
            }
        }
    }

    @Override
    protected int getDropItem() {
        return Item.ARROW.id;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        if (this.getType() == 1) {
            int var3 = this.random.nextInt(3 + var2) - 1;

            for (int var4 = 0; var4 < var3; var4++) {
                this.dropItem(Item.COAL.id, 1);
            }
        } else {
            int var5 = this.random.nextInt(3 + var2);

            for (int var7 = 0; var7 < var5; var7++) {
                this.dropItem(Item.ARROW.id, 1);
            }
        }

        int var6 = this.random.nextInt(3 + var2);

        for (int var8 = 0; var8 < var6; var8++) {
            this.dropItem(Item.BONE.id, 1);
        }
    }

    @Override
    protected void dropRareItem(int var1) {
        if (this.getType() == 1) {
            this.dropItem(new ItemStack(Item.SKULL.id, 1, 1), 0.0F);
        }
    }

    @Override
    protected void addRandomEquipment() {
        super.addRandomEquipment();
        this.setEquipment(0, new ItemStack(Item.BOW));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.getType() == 1 ? "mob/skeleton_wither.png" : super.getTexture();
    }

    @Override
    public EntityData initialize(EntityData var1) {
        super.initialize(var1);
        if (this.world.dimension instanceof NetherDimension && this.getRandom().nextInt(5) > 0) {
            this.goalSelector.addGoal(4, this.meleeAttackGoal);
            this.setType(1);
            this.setEquipment(0, new ItemStack(Item.STONE_SWORD));
        } else {
            this.goalSelector.addGoal(4, this.rangeAttackGoal);
            this.addRandomEquipment();
            this.enchantEquipment();
        }

        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * this.world.getLocalDifficulty(this.x, this.y, this.z));
        if (this.getEquipment(4) == null) {
            Calendar var2 = this.world.getCalendar();
            if (var2.get(2) + 1 == 10 && var2.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(4, new ItemStack(this.random.nextFloat() < 0.1F ? Block.LIT_PUMPKIN : Block.PUMPKIN));
                this.inventoryDropChances[4] = 0.0F;
            }
        }

        return var1;
    }

    public void updateAttackType() {
        this.goalSelector.removeGoal(this.meleeAttackGoal);
        this.goalSelector.removeGoal(this.rangeAttackGoal);
        ItemStack var1 = this.getDisplayItemInHand();
        if (var1 != null && var1.id == Item.BOW.id) {
            this.goalSelector.addGoal(4, this.rangeAttackGoal);
        } else {
            this.goalSelector.addGoal(4, this.meleeAttackGoal);
        }
    }

    @Override
    public void doRangedAttack(LivingEntity var1, float var2) {
        ArrowEntity var3 = new ArrowEntity(this.world, this, var1, 1.6F, 14 - this.world.difficulty * 4);
        int var4 = EnchantmentHelper.getLevel(Enchantment.POWER.id, this.getDisplayItemInHand());
        int var5 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, this.getDisplayItemInHand());
        var3.setDamage(var2 * 2.0F + (this.random.nextGaussian() * 0.25 + this.world.difficulty * 0.11F));
        if (var4 > 0) {
            var3.setDamage(var3.getDamage() + var4 * 0.5 + 0.5);
        }

        if (var5 > 0) {
            var3.setPunchLevel(var5);
        }

        if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, this.getDisplayItemInHand()) > 0 || this.getType() == 1) {
            var3.setOnFireFor(100);
        }

        this.playSound("random.bow", 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(var3);
    }

    public int getType() {
        return this.syncedData.getByte(13);
    }

    public void setType(int var1) {
        this.syncedData.update(13, (byte)var1);
        this.immuneToFire = var1 == 1;
        if (var1 == 1) {
            this.setSize(0.72F, 2.34F);
        } else {
            this.setSize(0.6F, 1.8F);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("SkeletonType")) {
            byte var2 = var1.getByte("SkeletonType");
            this.setType(var2);
        }

        this.updateAttackType();
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putByte("SkeletonType", (byte)this.getType());
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
        super.setEquipment(var1, var2);
        if (!this.world.isMultiplayer && var1 == 0) {
            this.updateAttackType();
        }
    }

    @Override
    public double getRideHeight() {
        return super.getRideHeight() - 0.5;
    }
}


package net.minecraft.entity.mob.monster;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkeletonEntity extends MonsterEntity implements RangedAttackMob {
    public SkeletonEntity(World var1) {
        super(var1);
        this.texture = "/mob/skeleton.png";
        this.walkSpeed = 0.25F;
        this.goals.addGoal(1, new SwimGoal(this));
        this.goals.addGoal(2, new AvoidSunlightGoal(this));
        this.goals.addGoal(3, new EscapeSunlightGoal(this, this.walkSpeed));
        this.goals.addGoal(4, new ProjectileAttackGoal(this, this.walkSpeed, 60, 10.0F));
        this.goals.addGoal(5, new WanderAroundGoal(this, this.walkSpeed));
        this.goals.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.addGoal(6, new LookAroundGoal(this));
        this.targetGoals.addGoal(1, new RevengeGoal(this, false));
        this.targetGoals.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
    }

    @Override
    public boolean aiEnabled() {
        return true;
    }

    @Override
    public int getMaxHealth() {
        return 20;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.skeleton";
    }

    @Override
    protected String getHurtSound() {
        return "mob.skeletonhurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.skeletonhurt";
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

        super.mobTick();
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
        int var3 = this.random.nextInt(3 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Item.ARROW.id, 1);
        }

        var3 = this.random.nextInt(3 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.dropItem(Item.BONE.id, 1);
        }
    }

    @Override
    protected void addRandomEquipment() {
        super.addRandomEquipment();
        this.setEquipment(0, new ItemStack(Item.BOW));
    }

    @Override
    public void setEntityVariety() {
        this.capPickUpLoot = this.random.nextFloat() < INVENTORY_DROP_CHANCE[this.world.difficulty];
        this.addRandomEquipment();
        this.enchantWeaponsAndArmor();
    }

    @Override
    public void doRangedAttack(MobEntity var1) {
        ArrowEntity var2 = new ArrowEntity(this.world, this, var1, 1.6F, 12.0F);
        int var3 = EnchantmentHelper.getLevel(Enchantment.POWER.id, this.getDisplayItemInHand());
        int var4 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, this.getDisplayItemInHand());
        if (var3 > 0) {
            var2.setDamage(var2.getDamage() + var3 * 0.5 + 0.5);
        }

        if (var4 > 0) {
            var2.setPunchLevel(var4);
        }

        if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, this.getDisplayItemInHand()) > 0) {
            var2.setOnFireFor(100);
        }

        this.world.playSound(this, "random.bow", 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(var2);
    }
}


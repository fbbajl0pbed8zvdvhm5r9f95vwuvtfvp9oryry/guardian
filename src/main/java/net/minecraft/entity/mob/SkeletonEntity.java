package net.minecraft.entity.mob;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheNetherDimension;

public class SkeletonEntity extends HostileEntity implements RangedAttackMob {
    private ProjectileAttackGoal projectileAttackGoal = new ProjectileAttackGoal(this, 0.25F, 20, 60, 15.0F);
    private MeleeAttackGoal meleeAttackGoal = new MeleeAttackGoal(this, PlayerEntity.class, 0.31F, false);

    public SkeletonEntity(World var1) {
        super(var1);
        this.texture = "/mob/skeleton.png";
        this.field_3352 = 0.25F;
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new AvoidSunlightGoal(this));
        this.goals.add(3, new EscapeSunlightGoal(this, this.field_3352));
        this.goals.add(5, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        if (var1 != null && !var1.isClient) {
            this.updateAttackType();
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(13, new Byte((byte)0));
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
        return 20;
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
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.playSound("mob.skeleton.step", 0.15F, 1.0F);
    }

    @Override
    public boolean method_2671(Entity var1) {
        if (super.method_2671(var1)) {
            if (this.getType() == 1 && var1 instanceof MobEntity) {
                ((MobEntity)var1).method_2654(new StatusEffectInstance(StatusEffect.WITHER.id, 200));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public int method_4551(Entity var1) {
        if (this.getType() == 1) {
            ItemStack var2 = this.method_2640();
            int var3 = 4;
            if (var2 != null) {
                var3 += var2.method_3410(this);
            }

            return var3;
        } else {
            return super.method_4551(var1);
        }
    }

    @Override
    public EntityGroup getEntityGroup() {
        return EntityGroup.UNDEAD;
    }

    @Override
    public void method_2651() {
        if (this.world.isDay() && !this.world.isClient) {
            float var1 = this.getBrightnessAtEyes(1.0F);
            if (var1 > 0.5F
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))) {
                boolean var2 = true;
                ItemStack var3 = this.method_4484(4);
                if (var3 != null) {
                    if (var3.isDamageable()) {
                        var3.setDamage(var3.getDamage() + this.random.nextInt(2));
                        if (var3.getDamage() >= var3.getMaxDamage()) {
                            this.method_2586(var3);
                            this.setArmorSlot(4, null);
                        }
                    }

                    var2 = false;
                }

                if (var2) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.world.isClient && this.getType() == 1) {
            this.setBounds(0.72F, 2.34F);
        }

        super.method_2651();
    }

    @Override
    public void dropInventory(DamageSource var1) {
        super.dropInventory(var1);
        if (var1.getSource() instanceof AbstractArrowEntity && var1.getAttacker() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)var1.getAttacker();
            double var3 = var2.x - this.x;
            double var5 = var2.z - this.z;
            if (var3 * var3 + var5 * var5 >= 2500.0) {
                var2.incrementStat(AchievementsAndCriterions.SNIPE_SKELETON);
            }
        }
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.ARROW.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        if (this.getType() == 1) {
            int var3 = this.random.nextInt(3 + var2) - 1;

            for (int var4 = 0; var4 < var3; var4++) {
                this.method_2526(Item.COAL.id, 1);
            }
        } else {
            int var5 = this.random.nextInt(3 + var2);

            for (int var7 = 0; var7 < var5; var7++) {
                this.method_2526(Item.ARROW.id, 1);
            }
        }

        int var6 = this.random.nextInt(3 + var2);

        for (int var8 = 0; var8 < var6; var8++) {
            this.method_2526(Item.BONE.id, 1);
        }
    }

    @Override
    protected void dropRandomItem(int var1) {
        if (this.getType() == 1) {
            this.dropItem(new ItemStack(Item.SKULL.id, 1, 1), 0.0F);
        }
    }

    @Override
    protected void method_4473() {
        super.method_4473();
        this.setArmorSlot(0, new ItemStack(Item.BOW));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.getType() == 1 ? "/mob/skeleton_wither.png" : super.getTexture();
    }

    @Override
    public void method_4475() {
        if (this.world.dimension instanceof TheNetherDimension && this.method_2618().nextInt(5) > 0) {
            this.goals.add(4, this.meleeAttackGoal);
            this.setType(1);
            this.setArmorSlot(0, new ItemStack(Item.STONE_SWORD));
        } else {
            this.goals.add(4, this.projectileAttackGoal);
            this.method_4473();
            this.method_4474();
        }

        this.setCanPickUpLoot(this.random.nextFloat() < field_5334[this.world.difficulty]);
        if (this.method_4484(4) == null) {
            Calendar var1 = this.world.getCalenderInstance();
            if (var1.get(2) + 1 == 10 && var1.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setArmorSlot(4, new ItemStack(this.random.nextFloat() < 0.1F ? Block.JACK_O_LANTERN : Block.PUMPKIN));
                this.armorDropChances[4] = 0.0F;
            }
        }
    }

    public void updateAttackType() {
        this.goals.method_4497(this.meleeAttackGoal);
        this.goals.method_4497(this.projectileAttackGoal);
        ItemStack var1 = this.method_2640();
        if (var1 != null && var1.id == Item.BOW.id) {
            this.goals.add(4, this.projectileAttackGoal);
        } else {
            this.goals.add(4, this.meleeAttackGoal);
        }
    }

    @Override
    public void method_4552(MobEntity var1, float var2) {
        AbstractArrowEntity var3 = new AbstractArrowEntity(this.world, this, var1, 1.6F, 14 - this.world.difficulty * 4);
        int var4 = EnchantmentHelper.getLevel(Enchantment.POWER.id, this.method_2640());
        int var5 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, this.method_2640());
        var3.setDamage(var2 * 2.0F + (this.random.nextGaussian() * 0.25 + this.world.difficulty * 0.11F));
        if (var4 > 0) {
            var3.setDamage(var3.getDamage() + var4 * 0.5 + 0.5);
        }

        if (var5 > 0) {
            var3.setPunch(var5);
        }

        if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, this.method_2640()) > 0 || this.getType() == 1) {
            var3.setOnFireFor(100);
        }

        this.playSound("random.bow", 1.0F, 1.0F / (this.method_2618().nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(var3);
    }

    public int getType() {
        return this.dataTracker.getByte(13);
    }

    public void setType(int var1) {
        this.dataTracker.setProperty(13, (byte)var1);
        this.isFireImmune = var1 == 1;
        if (var1 == 1) {
            this.setBounds(0.72F, 2.34F);
        } else {
            this.setBounds(0.6F, 1.8F);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("SkeletonType")) {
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
}


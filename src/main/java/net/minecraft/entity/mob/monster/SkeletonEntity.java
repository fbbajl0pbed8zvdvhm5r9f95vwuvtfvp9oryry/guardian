package net.minecraft.entity.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkeletonEntity extends MonsterEntity {
    private static final ItemStack BOW = new ItemStack(Item.BOW, 1);

    public SkeletonEntity(World var1) {
        super(var1);
        this.texture = "/mob/skeleton.png";
        this.walkSpeed = 0.25F;
        this.goals.addGoal(1, new SwimGoal(this));
        this.goals.addGoal(2, new AvoidSunlightGoal(this));
        this.goals.addGoal(3, new EscapeSunlightGoal(this, this.walkSpeed));
        this.goals.addGoal(4, new ProjectileAttackGoal(this, this.walkSpeed, 1, 60));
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

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getDisplayItemInHand() {
        return BOW;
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
                && this.world.hasSkyAccess(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
                this.setOnFireFor(8);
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
    protected void dropRareItem(int var1) {
        if (var1 > 0) {
            ItemStack var2 = new ItemStack(Item.BOW);
            EnchantmentHelper.addRandomEnchantment(this.random, var2, 5);
            this.dropItem(var2, 0.0F);
        } else {
            this.dropItem(Item.BOW.id, 1);
        }
    }
}


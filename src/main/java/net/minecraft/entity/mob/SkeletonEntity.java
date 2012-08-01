package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SkeletonEntity extends HostileEntity {
    private static final ItemStack field_3935 = new ItemStack(Item.field_4349, 1);

    public SkeletonEntity(World var1) {
        super(var1);
        this.texture = "/mob/skeleton.png";
        this.field_3352 = 0.25F;
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new AvoidSunlightGoal(this));
        this.goals.add(3, new EscapeSunlightGoal(this, this.field_3352));
        this.goals.add(4, new ProjectileAttackGoal(this, this.field_3352, 1, 60));
        this.goals.add(5, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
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
    public ItemStack method_2640() {
        return field_3935;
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
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
                this.setOnFireFor(8);
            }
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
        int var3 = this.random.nextInt(3 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.method_2526(Item.ARROW.id, 1);
        }

        var3 = this.random.nextInt(3 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.method_2526(Item.BONE.id, 1);
        }
    }

    @Override
    protected void dropRandomItem(int var1) {
        if (var1 > 0) {
            ItemStack var2 = new ItemStack(Item.field_4349);
            EnchantmentHelper.method_3522(this.random, var2, 5);
            this.dropItem(var2, 0.0F);
        } else {
            this.method_2526(Item.field_4349.id, 1);
        }
    }
}


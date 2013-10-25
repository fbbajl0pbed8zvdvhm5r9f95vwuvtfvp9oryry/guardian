package net.minecraft.entity.passive;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SnowGolemEntity extends GolemEntity implements RangedAttackMob {
    public SnowGolemEntity(World var1) {
        super(var1);
        this.setBounds(0.4F, 1.8F);
        this.getNavigation().method_2780(true);
        this.goals.add(1, new ProjectileAttackGoal(this, 1.25, 20, 10.0F));
        this.goals.add(2, new WanderAroundGoal(this, 1.0));
        this.goals.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(4, new LookAroundGoal(this));
        this.attackGoals.add(1, new FollowTargetGoal(this, MobEntity.class, 0, true, false, Monster.field_5388));
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(4.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.2F);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y);
        int var3 = MathHelper.floor(this.z);
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1.0F);
        }

        if (this.world.getBiome(var1, var3).method_6418(var1, var2, var3) > 1.0F) {
            this.damage(DamageSource.ON_FIRE, 1.0F);
        }

        for (int var4 = 0; var4 < 4; var4++) {
            var1 = MathHelper.floor(this.x + (var4 % 2 * 2 - 1) * 0.25F);
            var2 = MathHelper.floor(this.y);
            var3 = MathHelper.floor(this.z + (var4 / 2 % 2 * 2 - 1) * 0.25F);
            if (this.world.getBlock(var1, var2, var3).getMaterial() == Material.AIR
                && this.world.getBiome(var1, var3).method_6418(var1, var2, var3) < 0.8F
                && Blocks.SNOW_LAYER.canPlaceBlockAt(this.world, var1, var2, var3)) {
                this.world.method_4719(var1, var2, var3, Blocks.SNOW_LAYER);
            }
        }
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.SNOWBALL;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(16);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.SNOWBALL, 1);
        }
    }

    @Override
    public void rangedAttack(LivingEntity var1, float var2) {
        SnowballEntity var3 = new SnowballEntity(this.world, this);
        double var4 = var1.x - this.x;
        double var6 = var1.y + var1.getEyeHeight() - 1.1F - var3.y;
        double var8 = var1.z - this.z;
        float var10 = MathHelper.sqrt(var4 * var4 + var8 * var8) * 0.2F;
        var3.setVelocity(var4, var6 + var10, var8, 1.6F, 12.0F);
        this.playSound("random.bow", 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(var3);
    }
}


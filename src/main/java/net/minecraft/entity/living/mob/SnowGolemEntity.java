package net.minecraft.entity.living.mob;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SnowGolemEntity extends GolemEntity implements RangedAttackMob {
    public SnowGolemEntity(World var1) {
        super(var1);
        this.setSize(0.4F, 1.8F);
        this.getNavigation().setCanFloat(true);
        this.goalSelector.addGoal(1, new ProjectileAttackGoal(this, 1.25, 20, 10.0F));
        this.goalSelector.addGoal(2, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(4, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new ActiveTargetGoal(this, MobEntity.class, 0, true, false, Monster.FILTER));
    }

    @Override
    public boolean aiEnabled() {
        return true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(4.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.isInWaterOrRain()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y);
        int var3 = MathHelper.floor(this.z);
        if (this.world.getBiome(var1, var3).getTemperature(var1, var2, var3) > 1.0F) {
            this.takeDamage(DamageSource.ON_FIRE, 1.0F);
        }

        for (int var5 = 0; var5 < 4; var5++) {
            var2 = MathHelper.floor(this.x + (var5 % 2 * 2 - 1) * 0.25F);
            var3 = MathHelper.floor(this.y);
            int var4 = MathHelper.floor(this.z + (var5 / 2 % 2 * 2 - 1) * 0.25F);
            if (this.world.getBlock(var2, var3, var4).getMaterial() == Material.AIR
                && this.world.getBiome(var2, var4).getTemperature(var2, var3, var4) < 0.8F
                && Blocks.SNOW_LAYER.canBePlaced(this.world, var2, var3, var4)) {
                this.world.setBlock(var2, var3, var4, Blocks.SNOW_LAYER);
            }
        }
    }

    @Override
    protected Item getDropItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(16);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.SNOWBALL, 1);
        }
    }

    @Override
    public void doRangedAttack(LivingEntity var1, float var2) {
        SnowballEntity var3 = new SnowballEntity(this.world, this);
        double var4 = var1.x - this.x;
        double var6 = var1.y + var1.getEyeHeight() - 1.1F - var3.y;
        double var8 = var1.z - this.z;
        float var10 = MathHelper.sqrt(var4 * var4 + var8 * var8) * 0.2F;
        var3.dispense(var4, var6 + var10, var8, 1.6F, 12.0F);
        this.playSound("random.bow", 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(var3);
    }
}


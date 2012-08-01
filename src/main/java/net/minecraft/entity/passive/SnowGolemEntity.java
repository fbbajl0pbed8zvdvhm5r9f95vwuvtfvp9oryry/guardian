package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SnowGolemEntity extends GolemEntity {
    public SnowGolemEntity(World var1) {
        super(var1);
        this.texture = "/mob/snowman.png";
        this.setBounds(0.4F, 1.8F);
        this.getNavigation().method_2780(true);
        this.goals.add(1, new ProjectileAttackGoal(this, 0.25F, 2, 20));
        this.goals.add(2, new WanderAroundGoal(this, 0.2F));
        this.goals.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(4, new LookAroundGoal(this));
        this.attackGoals.add(1, new FollowTargetGoal(this, HostileEntity.class, 16.0F, 0, true));
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
        return 4;
    }

    @Override
    public void method_2651() {
        super.method_2651();
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1);
        }

        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.z);
        if (this.world.getBiome(var1, var2).getTemperatureValue() > 1.0F) {
            this.damage(DamageSource.ON_FIRE, 1);
        }

        for (int var5 = 0; var5 < 4; var5++) {
            var2 = MathHelper.floor(this.x + (var5 % 2 * 2 - 1) * 0.25F);
            int var3 = MathHelper.floor(this.y);
            int var4 = MathHelper.floor(this.z + (var5 / 2 % 2 * 2 - 1) * 0.25F);
            if (this.world.getBlock(var2, var3, var4) == 0
                && this.world.getBiome(var2, var4).getTemperatureValue() < 0.8F
                && Block.SNOW_LAYER.canPlaceBlockAt(this.world, var2, var3, var4)) {
                this.world.method_3690(var2, var3, var4, Block.SNOW_LAYER.id);
            }
        }
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.SNOWBALL.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.random.nextInt(16);

        for (int var4 = 0; var4 < var3; var4++) {
            this.method_2526(Item.SNOWBALL.id, 1);
        }
    }
}


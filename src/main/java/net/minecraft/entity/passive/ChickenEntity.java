package net.minecraft.entity.passive;

import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SeedItem;
import net.minecraft.world.World;

public class ChickenEntity extends AnimalEntity {
    public boolean field_3698 = false;
    public float flapProgress = 0.0F;
    public float maxWingDeviation = 0.0F;
    public float prevMaxWingDeviation;
    public float prevFlapProgress;
    public float flapSpeed = 1.0F;
    public int eggLayTime;

    public ChickenEntity(World var1) {
        super(var1);
        this.texture = "/mob/chicken.png";
        this.setBounds(0.3F, 0.7F);
        this.eggLayTime = this.random.nextInt(6000) + 6000;
        float var2 = 0.25F;
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new EscapeDangerGoal(this, 0.38F));
        this.goals.add(2, new BreedGoal(this, var2));
        this.goals.add(3, new TemptGoal(this, 0.25F, Item.WHEAT_SEEDS.id, false));
        this.goals.add(4, new FollowParentGoal(this, 0.28F));
        this.goals.add(5, new WanderAroundGoal(this, var2));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(7, new LookAroundGoal(this));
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
        this.prevFlapProgress = this.flapProgress;
        this.prevMaxWingDeviation = this.maxWingDeviation;
        this.maxWingDeviation = (float)(this.maxWingDeviation + (this.onGround ? -1 : 4) * 0.3);
        if (this.maxWingDeviation < 0.0F) {
            this.maxWingDeviation = 0.0F;
        }

        if (this.maxWingDeviation > 1.0F) {
            this.maxWingDeviation = 1.0F;
        }

        if (!this.onGround && this.flapSpeed < 1.0F) {
            this.flapSpeed = 1.0F;
        }

        this.flapSpeed = (float)(this.flapSpeed * 0.9);
        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        this.flapProgress = this.flapProgress + this.flapSpeed * 2.0F;
        if (!this.method_2662() && !this.world.isClient && --this.eggLayTime <= 0) {
            this.world.playSound(this, "mob.chicken.plop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.method_2526(Item.EGG.id, 1);
            this.eggLayTime = this.random.nextInt(6000) + 6000;
        }
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    protected String getAmbientSound() {
        return "mob.chicken.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.chicken.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.chicken.hurt";
    }

    @Override
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.world.playSound(this, "mob.chicken.step", 0.15F, 1.0F);
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.FEATHER.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.method_2526(Item.FEATHER.id, 1);
        }

        if (this.isOnFire()) {
            this.method_2526(Item.CHICKEN_COOKED.id, 1);
        } else {
            this.method_2526(Item.CHICKEN.id, 1);
        }
    }

    @Override
    public AnimalEntity method_22516(AnimalEntity var1) {
        return new ChickenEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.getItem() instanceof SeedItem;
    }
}


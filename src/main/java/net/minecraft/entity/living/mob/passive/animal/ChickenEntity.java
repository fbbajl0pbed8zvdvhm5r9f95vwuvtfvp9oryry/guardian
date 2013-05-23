package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WheatSeedsItem;
import net.minecraft.world.World;

public class ChickenEntity extends AnimalEntity {
    public boolean sheared = false;
    public float flapProgress = 0.0F;
    public float flapSpeed = 0.0F;
    public float lastFlapSpeed;
    public float lastFlapProgress;
    public float flapping = 1.0F;
    public int layEggCooldown;

    public ChickenEntity(World var1) {
        super(var1);
        this.texture = "mob/chicken.png";
        this.setSize(0.3F, 0.7F);
        this.layEggCooldown = this.random.nextInt(6000) + 6000;
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.4));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, Item.WHEAT_SEEDS.id, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookAroundGoal(this));
    }

    @Override
    public boolean aiEnabled() {
        return true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(4.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.lastFlapProgress = this.flapProgress;
        this.lastFlapSpeed = this.flapSpeed;
        this.flapSpeed = (float)(this.flapSpeed + (this.onGround ? -1 : 4) * 0.3);
        if (this.flapSpeed < 0.0F) {
            this.flapSpeed = 0.0F;
        }

        if (this.flapSpeed > 1.0F) {
            this.flapSpeed = 1.0F;
        }

        if (!this.onGround && this.flapping < 1.0F) {
            this.flapping = 1.0F;
        }

        this.flapping = (float)(this.flapping * 0.9);
        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        this.flapProgress = this.flapProgress + this.flapping * 2.0F;
        if (!this.isBaby() && !this.world.isMultiplayer && --this.layEggCooldown <= 0) {
            this.playSound("mob.chicken.plop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.dropItem(Item.EGG.id, 1);
            this.layEggCooldown = this.random.nextInt(6000) + 6000;
        }
    }

    @Override
    protected void takeFallDamage(float var1) {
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
    protected void playStepSound(int var1, int var2, int var3, int var4) {
        this.playSound("mob.chicken.step", 0.15F, 1.0F);
    }

    @Override
    protected int getDropItem() {
        return Item.FEATHER.id;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Item.FEATHER.id, 1);
        }

        if (this.isOnFire()) {
            this.dropItem(Item.COOKED_CHICKEN.id, 1);
        } else {
            this.dropItem(Item.CHICKEN.id, 1);
        }
    }

    public ChickenEntity makeChild(PassiveEntity var1) {
        return new ChickenEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.getItem() instanceof WheatSeedsItem;
    }
}


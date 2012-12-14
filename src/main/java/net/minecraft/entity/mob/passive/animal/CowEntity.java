package net.minecraft.entity.mob.passive.animal;

import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.mob.passive.PassiveEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CowEntity extends AnimalEntity {
    public CowEntity(World var1) {
        super(var1);
        this.texture = "/mob/cow.png";
        this.setSize(0.9F, 1.3F);
        this.getPathNavigation().setCanFloat(true);
        this.goals.addGoal(0, new SwimGoal(this));
        this.goals.addGoal(1, new EscapeDangerGoal(this, 0.38F));
        this.goals.addGoal(2, new AnimalBreedGoal(this, 0.2F));
        this.goals.addGoal(3, new TemptGoal(this, 0.25F, Item.WHEAT.id, false));
        this.goals.addGoal(4, new FollowParentGoal(this, 0.25F));
        this.goals.addGoal(5, new WanderAroundGoal(this, 0.2F));
        this.goals.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.addGoal(7, new LookAroundGoal(this));
    }

    @Override
    public boolean aiEnabled() {
        return true;
    }

    @Override
    public int getMaxHealth() {
        return 10;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.cow.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.cow.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.cow.hurt";
    }

    @Override
    protected void playStepSound(int var1, int var2, int var3, int var4) {
        this.playSound("mob.cow.step", 0.15F, 1.0F);
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected int getDropItem() {
        return Item.LEATHER.id;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Item.LEATHER.id, 1);
        }

        var3 = this.random.nextInt(3) + 1 + this.random.nextInt(1 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            if (this.isOnFire()) {
                this.dropItem(Item.COOKED_BEEF.id, 1);
            } else {
                this.dropItem(Item.BEEF.id, 1);
            }
        }
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.id == Item.BUCKET.id) {
            if (--var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, new ItemStack(Item.MILK_BUCKET));
            } else if (!var1.inventory.addItem(new ItemStack(Item.MILK_BUCKET))) {
                var1.dropItem(new ItemStack(Item.MILK_BUCKET.id, 1, 0));
            }

            return true;
        } else {
            return super.interact(var1);
        }
    }

    public CowEntity makeChild(PassiveEntity var1) {
        return new CowEntity(this.world);
    }
}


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
import net.minecraft.world.World;

public class CowEntity extends AnimalEntity {
    public CowEntity(World var1) {
        super(var1);
        this.texture = "mob/cow.png";
        this.setSize(0.9F, 1.3F);
        this.getNavigation().setCanFloat(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 2.0));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, Item.WHEAT.id, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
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
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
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
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.id == Item.BUCKET.id && !var1.abilities.creativeMode) {
            if (var2.size-- == 1) {
                var1.inventory.setItem(var1.inventory.selectedSlot, new ItemStack(Item.MILK_BUCKET));
            } else if (!var1.inventory.addItem(new ItemStack(Item.MILK_BUCKET))) {
                var1.dropItem(new ItemStack(Item.MILK_BUCKET.id, 1, 0));
            }

            return true;
        } else {
            return super.interactMob(var1);
        }
    }

    public CowEntity makeChild(PassiveEntity var1) {
        return new CowEntity(this.world);
    }
}


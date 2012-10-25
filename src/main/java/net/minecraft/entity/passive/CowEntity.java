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
import net.minecraft.world.World;

public class CowEntity extends AnimalEntity {
    public CowEntity(World var1) {
        super(var1);
        this.texture = "/mob/cow.png";
        this.setBounds(0.9F, 1.3F);
        this.getNavigation().method_2780(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new EscapeDangerGoal(this, 0.38F));
        this.goals.add(2, new BreedGoal(this, 0.2F));
        this.goals.add(3, new TemptGoal(this, 0.25F, Item.WHEAT.id, false));
        this.goals.add(4, new FollowParentGoal(this, 0.25F));
        this.goals.add(5, new WanderAroundGoal(this, 0.2F));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(7, new LookAroundGoal(this));
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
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
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.world.playSound(this, "mob.cow.step", 0.15F, 1.0F);
    }

    @Override
    protected float method_2602() {
        return 0.4F;
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.LEATHER.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.method_2526(Item.LEATHER.id, 1);
        }

        var3 = this.random.nextInt(3) + 1 + this.random.nextInt(1 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            if (this.isOnFire()) {
                this.method_2526(Item.STEAK.id, 1);
            } else {
                this.method_2526(Item.MEAT.id, 1);
            }
        }
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.id == Item.BUCKET.id) {
            if (--var2.count <= 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, new ItemStack(Item.MILK_BUCKET));
            } else if (!var1.inventory.insertStack(new ItemStack(Item.MILK_BUCKET))) {
                var1.dropStack(new ItemStack(Item.MILK_BUCKET.id, 1, 0));
            }

            return true;
        } else {
            return super.method_2537(var1);
        }
    }

    @Override
    public AnimalEntity method_22516(AnimalEntity var1) {
        return new CowEntity(this.world);
    }
}


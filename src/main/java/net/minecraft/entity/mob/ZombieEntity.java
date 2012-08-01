package net.minecraft.entity.mob;

import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ZombieEntity extends HostileEntity {
    public ZombieEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.field_3352 = 0.23F;
        this.field_3930 = 4;
        this.getNavigation().method_2782(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new BreakDoorGoal(this));
        this.goals.add(2, new MeleeAttackGoal(this, PlayerEntity.class, this.field_3352, false));
        this.goals.add(3, new MeleeAttackGoal(this, VillagerEntity.class, this.field_3352, true));
        this.goals.add(4, new GoToWalkTargetGoal(this, this.field_3352));
        this.goals.add(5, new MoveThroughVillageGoal(this, this.field_3352, false));
        this.goals.add(6, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(7, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, VillagerEntity.class, 16.0F, 0, false));
    }

    @Override
    public int method_2599() {
        return 20;
    }

    @Override
    public int method_2601() {
        return 2;
    }

    @Override
    protected boolean method_2608() {
        return true;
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
    protected String getAmbientSound() {
        return "mob.zombie";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombiehurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombiedeath";
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    public EntityGroup getEntityGroup() {
        return EntityGroup.UNDEAD;
    }

    @Override
    protected void dropRandomItem(int var1) {
        switch (this.random.nextInt(4)) {
            case 0:
                this.method_2526(Item.IRON_SWORD.id, 1);
                break;
            case 1:
                this.method_2526(Item.HELMET_IRON.id, 1);
                break;
            case 2:
                this.method_2526(Item.IRON_INGOT.id, 1);
                break;
            case 3:
                this.method_2526(Item.IRON_SHOVEL.id, 1);
        }
    }
}


package net.minecraft.entity.mob.monster;

import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.mob.passive.VillagerEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ZombieEntity extends MonsterEntity {
    public ZombieEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.walkSpeed = 0.23F;
        this.attackDamage = 4;
        this.getPathNavigation().setCanOpenDoors(true);
        this.goals.addGoal(0, new SwimGoal(this));
        this.goals.addGoal(1, new BreakDoorGoal(this));
        this.goals.addGoal(2, new MeleeAttackGoal(this, PlayerEntity.class, this.walkSpeed, false));
        this.goals.addGoal(3, new MeleeAttackGoal(this, VillagerEntity.class, this.walkSpeed, true));
        this.goals.addGoal(4, new WanderThroughVillageGoal(this, this.walkSpeed));
        this.goals.addGoal(5, new WanderThroughVillageAtNightGoal(this, this.walkSpeed, false));
        this.goals.addGoal(6, new WanderAroundGoal(this, this.walkSpeed));
        this.goals.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.addGoal(7, new LookAroundGoal(this));
        this.targetGoals.addGoal(1, new RevengeGoal(this, false));
        this.targetGoals.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        this.targetGoals.addGoal(2, new ActiveTargetGoal(this, VillagerEntity.class, 16.0F, 0, false));
    }

    @Override
    public int getMaxHealth() {
        return 20;
    }

    @Override
    public int getArmorProtection() {
        return 2;
    }

    @Override
    protected boolean aiEnabled() {
        return true;
    }

    @Override
    public void mobTick() {
        if (this.world.isSunny() && !this.world.isMultiplayer) {
            float var1 = this.getBrightness(1.0F);
            if (var1 > 0.5F
                && this.world.hasSkyAccess(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
                this.setOnFireFor(8);
            }
        }

        super.mobTick();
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
    protected int getDropItem() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected void dropRareItem(int var1) {
        switch (this.random.nextInt(4)) {
            case 0:
                this.dropItem(Item.IRON_SWORD.id, 1);
                break;
            case 1:
                this.dropItem(Item.IRON_HELMET.id, 1);
                break;
            case 2:
                this.dropItem(Item.IRON_INGOT.id, 1);
                break;
            case 3:
                this.dropItem(Item.IRON_SHOVEL.id, 1);
        }
    }
}


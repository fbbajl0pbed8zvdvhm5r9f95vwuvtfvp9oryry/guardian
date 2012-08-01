package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.ai.goal.CreeperIgniteGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class CreeperEntity extends HostileEntity {
    int currentFuseTime;
    int lastFuseTime;

    public CreeperEntity(World var1) {
        super(var1);
        this.texture = "/mob/creeper.png";
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new CreeperIgniteGoal(this));
        this.goals.add(3, new FleeEntityGoal(this, OcelotEntity.class, 6.0F, 0.25F, 0.3F));
        this.goals.add(4, new MeleeAttackGoal(this, 0.25F, false));
        this.goals.add(5, new WanderAroundGoal(this, 0.2F));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        this.attackGoals.add(2, new RevengeGoal(this, false));
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
        return 20;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)-1);
        this.dataTracker.track(17, (byte)0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.dataTracker.getByte(17) == 1) {
            var1.putBoolean("powered", true);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.dataTracker.setProperty(17, (byte)(var1.getBoolean("powered") ? 1 : 0));
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastFuseTime = this.currentFuseTime;
            int var1 = this.getFuseSpeed();
            if (var1 > 0 && this.currentFuseTime == 0) {
                this.world.playSound(this, "random.fuse", 1.0F, 0.5F);
            }

            this.currentFuseTime += var1;
            if (this.currentFuseTime < 0) {
                this.currentFuseTime = 0;
            }

            if (this.currentFuseTime >= 30) {
                this.currentFuseTime = 30;
                if (!this.world.isClient) {
                    if (this.method_3074()) {
                        this.world.method_3629(this, this.x, this.y, this.z, 6.0F);
                    } else {
                        this.world.method_3629(this, this.x, this.y, this.z, 3.0F);
                    }

                    this.remove();
                }
            }
        }

        super.tick();
    }

    @Override
    protected String getHurtSound() {
        return "mob.creeper";
    }

    @Override
    protected String getDeathSound() {
        return "mob.creeperdeath";
    }

    @Override
    public void dropInventory(DamageSource var1) {
        super.dropInventory(var1);
        if (var1.getAttacker() instanceof SkeletonEntity) {
            this.method_2526(Item.RECORD_13.id + this.random.nextInt(10), 1);
        }
    }

    @Override
    public boolean method_2671(Entity var1) {
        return true;
    }

    public boolean method_3074() {
        return this.dataTracker.getByte(17) == 1;
    }

    @Environment(EnvType.CLIENT)
    public float getClientFuseTime(float var1) {
        return (this.lastFuseTime + (this.currentFuseTime - this.lastFuseTime) * var1) / 28.0F;
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.GUNPOWDER.id;
    }

    public int getFuseSpeed() {
        return this.dataTracker.getByte(16);
    }

    public void setFuseSpeed(int var1) {
        this.dataTracker.setProperty(16, (byte)var1);
    }

    @Override
    public void onLightningStrike(LightningBoltEntity var1) {
        super.onLightningStrike(var1);
        this.dataTracker.setProperty(17, (byte)1);
    }
}


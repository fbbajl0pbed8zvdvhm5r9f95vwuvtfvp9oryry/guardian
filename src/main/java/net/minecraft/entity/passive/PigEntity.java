package net.minecraft.entity.passive;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PlayerControlGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class PigEntity extends AnimalEntity {
    private final PlayerControlGoal playerControlGoal;

    public PigEntity(World var1) {
        super(var1);
        this.texture = "/mob/pig.png";
        this.setBounds(0.9F, 0.9F);
        this.getNavigation().method_2780(true);
        float var2 = 0.25F;
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new EscapeDangerGoal(this, 0.38F));
        this.goals.add(2, this.playerControlGoal = new PlayerControlGoal(this, 0.34F));
        this.goals.add(3, new BreedGoal(this, var2));
        this.goals.add(4, new TemptGoal(this, 0.3F, Item.CARROT_ON_A_STICK.id, false));
        this.goals.add(4, new TemptGoal(this, 0.3F, Item.CARROTS.id, false));
        this.goals.add(5, new FollowParentGoal(this, 0.28F));
        this.goals.add(6, new WanderAroundGoal(this, var2));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(8, new LookAroundGoal(this));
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
    protected void creatureTick() {
        super.creatureTick();
    }

    @Override
    public boolean canBeControlledByRider() {
        ItemStack var1 = ((PlayerEntity)this.rider).method_2640();
        return var1 != null && var1.id == Item.CARROT_ON_A_STICK.id;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("Saddle", this.isSaddled());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setSaddled(var1.getBoolean("Saddle"));
    }

    @Override
    protected String getAmbientSound() {
        return "mob.pig.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.pig.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.pig.death";
    }

    @Override
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.world.playSound(this, "mob.pig.step", 0.15F, 1.0F);
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        if (super.method_2537(var1)) {
            return true;
        }

        if (!this.isSaddled() || this.world.isClient || this.rider != null && this.rider != var1) {
            return false;
        }

        var1.startRiding(this);
        return true;
    }

    @Override
    protected int dropOnDeathItemId() {
        return this.isOnFire() ? Item.COOKED_PORKCHOP.id : Item.PORKCHOP.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + 1 + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            if (this.isOnFire()) {
                this.method_2526(Item.COOKED_PORKCHOP.id, 1);
            } else {
                this.method_2526(Item.PORKCHOP.id, 1);
            }
        }

        if (this.isSaddled()) {
            this.method_2526(Item.SADDLE.id, 1);
        }
    }

    public boolean isSaddled() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setSaddled(boolean var1) {
        if (var1) {
            this.dataTracker.setProperty(16, (byte)1);
        } else {
            this.dataTracker.setProperty(16, (byte)0);
        }
    }

    @Override
    public void onLightningStrike(LightningBoltEntity var1) {
        if (!this.world.isClient) {
            ZombiePigmanEntity var2 = new ZombiePigmanEntity(this.world);
            var2.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            this.world.spawnEntity(var2);
            this.remove();
        }
    }

    @Override
    protected void method_2490(float var1) {
        super.method_2490(var1);
        if (var1 > 5.0F && this.rider instanceof PlayerEntity) {
            ((PlayerEntity)this.rider).incrementStat(AchievementsAndCriterions.FLY_PIG);
        }
    }

    @Override
    public AnimalEntity method_22516(AnimalEntity var1) {
        return new PigEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.id == Item.CARROTS.id;
    }

    public PlayerControlGoal getPlayerControlGoal() {
        return this.playerControlGoal;
    }
}


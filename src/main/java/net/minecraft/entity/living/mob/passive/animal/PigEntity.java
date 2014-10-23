package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PlayerControlGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PigEntity extends AnimalEntity {
    private final PlayerControlGoal playerControlGoal;

    public PigEntity(World var1) {
        super(var1);
        this.setSize(0.9F, 0.9F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, this.playerControlGoal = new PlayerControlGoal(this, 0.3F));
        this.goalSelector.addGoal(3, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Items.CARROT_ON_A_STICK, false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, Items.CARROT, false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public boolean canBeControlledByRider() {
        ItemStack var1 = ((PlayerEntity)this.rider).getDisplayItemInHand();
        return var1 != null && var1.getItem() == Items.CARROT_ON_A_STICK;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)0);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("Saddle", this.isSaddled());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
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
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.pig.step", 0.15F, 1.0F);
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        if (super.interactMob(var1)) {
            return true;
        }

        if (!this.isSaddled() || this.world.isClient || this.rider != null && this.rider != var1) {
            return false;
        }

        var1.startRiding(this);
        return true;
    }

    @Override
    protected Item getDropItem() {
        return this.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + 1 + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            if (this.isOnFire()) {
                this.dropItem(Items.COOKED_PORKCHOP, 1);
            } else {
                this.dropItem(Items.PORKCHOP, 1);
            }
        }

        if (this.isSaddled()) {
            this.dropItem(Items.SADDLE, 1);
        }
    }

    public boolean isSaddled() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setSaddled(boolean var1) {
        if (var1) {
            this.syncedData.update(16, (byte)1);
        } else {
            this.syncedData.update(16, (byte)0);
        }
    }

    @Override
    public void struckByLightning(LightningBoltEntity var1) {
        if (!this.world.isClient && !this.removed) {
            ZombiePigmanEntity var2 = new ZombiePigmanEntity(this.world);
            var2.setEquipment(0, new ItemStack(Items.GOLDEN_SWORD));
            var2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            var2.setNoAi(this.isNoAi());
            if (this.hasCustomName()) {
                var2.setCustomName(this.getCustomName());
                var2.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(var2);
            this.remove();
        }
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        super.takeFallDamage(var1, var2);
        if (var1 > 5.0F && this.rider instanceof PlayerEntity) {
            ((PlayerEntity)this.rider).incrementStat(Achievements.RIDE_PIG_OFF_CLIFF);
        }
    }

    public PigEntity makeChild(PassiveEntity var1) {
        return new PigEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.getItem() == Items.CARROT;
    }

    public PlayerControlGoal getPlayerControlGoal() {
        return this.playerControlGoal;
    }
}


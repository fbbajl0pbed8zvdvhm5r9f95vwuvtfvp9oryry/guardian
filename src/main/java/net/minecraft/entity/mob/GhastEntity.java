package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2644;
import net.minecraft.class_2645;
import net.minecraft.class_2646;
import net.minecraft.class_2647;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.ai.goal.FindPlayerGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class GhastEntity extends FlyingEntity implements Monster {
    private int fireballStrength = 1;

    public GhastEntity(World var1) {
        super(var1);
        this.setBounds(4.0F, 4.0F);
        this.isFireImmune = true;
        this.experiencePoints = 5;
        this.entityMotionHelper = new class_2645(this);
        this.goals.add(5, new class_2647(this));
        this.goals.add(7, new class_2644(this));
        this.goals.add(7, new class_2646(this));
        this.attackGoals.add(1, new FindPlayerGoal(this));
    }

    @Environment(EnvType.CLIENT)
    public boolean isShooting() {
        return this.dataTracker.getByte(16) != 0;
    }

    public void setShooting(boolean var1) {
        this.dataTracker.setProperty(16, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public int getFireballStrength() {
        return this.fireballStrength;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getGlobalDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        } else if ("fireball".equals(var1.getName()) && var1.getAttacker() instanceof PlayerEntity) {
            super.damage(var1, 1000.0F);
            ((PlayerEntity)var1.getAttacker()).incrementStat(AchievementsAndCriterions.GHAST);
            return true;
        } else {
            return super.damage(var1, var2);
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(10.0);
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(100.0);
    }

    @Override
    protected String getAmbientSound() {
        return "mob.ghast.moan";
    }

    @Override
    protected String getHurtSound() {
        return "mob.ghast.scream";
    }

    @Override
    protected String getDeathSound() {
        return "mob.ghast.death";
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.GUNPOWDER;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(2) + this.random.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.GHAST_TEAR, 1);
        }

        var3 = this.random.nextInt(3) + this.random.nextInt(1 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.dropItem(Items.GUNPOWDER, 1);
        }
    }

    @Override
    protected float getSoundVolume() {
        return 10.0F;
    }

    @Override
    public boolean canSpawn() {
        return this.random.nextInt(20) == 0 && super.canSpawn() && this.world.getGlobalDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public int getLimitPerChunk() {
        return 1;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("ExplosionPower", this.fireballStrength);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("ExplosionPower", 99)) {
            this.fireballStrength = var1.getInt("ExplosionPower");
        }
    }

    @Override
    public float getEyeHeight() {
        return 2.6F;
    }
}


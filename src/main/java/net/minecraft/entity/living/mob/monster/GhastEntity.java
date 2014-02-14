package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.goal.MobEntityPlayerTargetGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.FlyingMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class GhastEntity extends FlyingMobEntity implements Monster {
    private int fireballStrength = 1;

    public GhastEntity(World var1) {
        super(var1);
        this.setSize(4.0F, 4.0F);
        this.immuneToFire = true;
        this.xpDrop = 5;
        this.movementControl = new GhastEntity__MovementControl(this);
        this.goalSelector.addGoal(5, new GhastEntity__MoveAroundGoal(this));
        this.goalSelector.addGoal(7, new GhastEntity__LookAroundGoal(this));
        this.goalSelector.addGoal(7, new GhastEntity__ShootFireballGoal(this));
        this.targetSelector.addGoal(1, new MobEntityPlayerTargetGoal(this));
    }

    @Environment(EnvType.CLIENT)
    public boolean isCharging() {
        return this.syncedData.getByte(16) != 0;
    }

    public void setCharging(boolean var1) {
        this.syncedData.update(16, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public int getFireballStrength() {
        return this.fireballStrength;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        } else if ("fireball".equals(var1.getName()) && var1.getAttacker() instanceof PlayerEntity) {
            super.takeDamage(var1, 1000.0F);
            ((PlayerEntity)var1.getAttacker()).incrementStat(Achievements.KILL_GHAST_WITH_FIREBALL);
            return true;
        } else {
            return super.takeDamage(var1, var2);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)0);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(100.0);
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
    protected Item getDropItem() {
        return Items.GUNPOWDER;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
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
        return this.random.nextInt(20) == 0 && super.canSpawn() && this.world.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public int getLimitPerChunk() {
        return 1;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("ExplosionPower", this.fireballStrength);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("ExplosionPower", 99)) {
            this.fireballStrength = var1.getInt("ExplosionPower");
        }
    }

    @Override
    public float getEyeHeight() {
        return 2.6F;
    }
}


package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.FlyingMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class GhastEntity extends FlyingMobEntity implements Monster {
    public int collisionCheckCooldown;
    public double floatTargetX;
    public double floatTargetY;
    public double floatTargetZ;
    private Entity target;
    private int findTargetTimer;
    public int lastChargeTicks;
    public int chargeTicks;
    private int fireballStrength = 1;

    public GhastEntity(World var1) {
        super(var1);
        this.setSize(4.0F, 4.0F);
        this.immuneToFire = true;
        this.xpDrop = 5;
    }

    @Environment(EnvType.CLIENT)
    public boolean isCharging() {
        return this.syncedData.getByte(16) != 0;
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
    }

    @Override
    protected void aiTick() {
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }

        this.checkDespawn();
        this.lastChargeTicks = this.chargeTicks;
        double var1 = this.floatTargetX - this.x;
        double var3 = this.floatTargetY - this.y;
        double var5 = this.floatTargetZ - this.z;
        double var7 = var1 * var1 + var3 * var3 + var5 * var5;
        if (var7 < 1.0 || var7 > 3600.0) {
            this.floatTargetX = this.x + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.floatTargetY = this.y + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.floatTargetZ = this.z + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
        }

        if (this.collisionCheckCooldown-- <= 0) {
            this.collisionCheckCooldown = this.collisionCheckCooldown + this.random.nextInt(5) + 2;
            var7 = MathHelper.sqrt(var7);
            if (this.canReachTarget(this.floatTargetX, this.floatTargetY, this.floatTargetZ, var7)) {
                this.velocityX += var1 / var7 * 0.1;
                this.velocityY += var3 / var7 * 0.1;
                this.velocityZ += var5 / var7 * 0.1;
            } else {
                this.floatTargetX = this.x;
                this.floatTargetY = this.y;
                this.floatTargetZ = this.z;
            }
        }

        if (this.target != null && this.target.removed) {
            this.target = null;
        }

        if (this.target == null || this.findTargetTimer-- <= 0) {
            this.target = this.world.getNearestPlayerToAttack(this, 100.0);
            if (this.target != null) {
                this.findTargetTimer = 20;
            }
        }

        double var9 = 64.0;
        if (this.target != null && this.target.squaredDistanceTo(this) < var9 * var9) {
            double var11 = this.target.x - this.x;
            double var13 = this.target.shape.minY + this.target.height / 2.0F - (this.y + this.height / 2.0F);
            double var15 = this.target.z - this.z;
            this.bodyYaw = this.yaw = -((float)Math.atan2(var11, var15)) * 180.0F / (float) Math.PI;
            if (this.canSee(this.target)) {
                if (this.chargeTicks == 10) {
                    this.world.doEvent(null, 1007, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
                }

                this.chargeTicks++;
                if (this.chargeTicks == 20) {
                    this.world.doEvent(null, 1008, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
                    FireballEntity var17 = new FireballEntity(this.world, this, var11, var13, var15);
                    var17.explosionPower = this.fireballStrength;
                    double var18 = 4.0;
                    Vec3d var20 = this.getRotationVec(1.0F);
                    var17.x = this.x + var20.x * var18;
                    var17.y = this.y + this.height / 2.0F + 0.5;
                    var17.z = this.z + var20.z * var18;
                    this.world.addEntity(var17);
                    this.chargeTicks = -40;
                }
            } else if (this.chargeTicks > 0) {
                this.chargeTicks--;
            }
        } else {
            this.bodyYaw = this.yaw = -((float)Math.atan2(this.velocityX, this.velocityZ)) * 180.0F / (float) Math.PI;
            if (this.chargeTicks > 0) {
                this.chargeTicks--;
            }
        }

        if (!this.world.isClient) {
            byte var22 = this.syncedData.getByte(16);
            byte var12 = (byte)(this.chargeTicks > 10 ? 1 : 0);
            if (var22 != var12) {
                this.syncedData.update(16, var12);
            }
        }
    }

    private boolean canReachTarget(double var1, double var3, double var5, double var7) {
        double var9 = (this.floatTargetX - this.x) / var7;
        double var11 = (this.floatTargetY - this.y) / var7;
        double var13 = (this.floatTargetZ - this.z) / var7;
        Box var15 = this.shape;

        for (int var16 = 1; var16 < var7; var16++) {
            var15 = var15.moved(var9, var11, var13);
            if (!this.world.getCollisions(this, var15).isEmpty()) {
                return false;
            }
        }

        return true;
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
}


package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class GhastEntity extends FlyingEntity implements Monster {
    public int field_3922;
    public double field_3923;
    public double field_3924;
    public double field_3925;
    private Entity field_3928;
    private int field_3929;
    public int field_3926;
    public int field_3927;
    private int fireballStrength = 1;

    public GhastEntity(World var1) {
        super(var1);
        this.setBounds(4.0F, 4.0F);
        this.isFireImmune = true;
        this.experiencePoints = 5;
    }

    @Environment(EnvType.CLIENT)
    public boolean isShooting() {
        return this.dataTracker.getByte(16) != 0;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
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
    }

    @Override
    protected void tickNewAi() {
        if (!this.world.isClient && this.world.difficulty == Difficulty.PEACEFUL) {
            this.remove();
        }

        this.checkDespawn();
        this.field_3926 = this.field_3927;
        double var1 = this.field_3923 - this.x;
        double var3 = this.field_3924 - this.y;
        double var5 = this.field_3925 - this.z;
        double var7 = var1 * var1 + var3 * var3 + var5 * var5;
        if (var7 < 1.0 || var7 > 3600.0) {
            this.field_3923 = this.x + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.field_3924 = this.y + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.field_3925 = this.z + (this.random.nextFloat() * 2.0F - 1.0F) * 16.0F;
        }

        if (this.field_3922-- <= 0) {
            this.field_3922 = this.field_3922 + this.random.nextInt(5) + 2;
            var7 = MathHelper.sqrt(var7);
            if (this.method_3086(this.field_3923, this.field_3924, this.field_3925, var7)) {
                this.velocityX += var1 / var7 * 0.1;
                this.velocityY += var3 / var7 * 0.1;
                this.velocityZ += var5 / var7 * 0.1;
            } else {
                this.field_3923 = this.x;
                this.field_3924 = this.y;
                this.field_3925 = this.z;
            }
        }

        if (this.field_3928 != null && this.field_3928.removed) {
            this.field_3928 = null;
        }

        if (this.field_3928 == null || this.field_3929-- <= 0) {
            this.field_3928 = this.world.getClosestVisiblePlayer(this, 100.0);
            if (this.field_3928 != null) {
                this.field_3929 = 20;
            }
        }

        double var9 = 64.0;
        if (this.field_3928 != null && this.field_3928.squaredDistanceTo(this) < var9 * var9) {
            double var11 = this.field_3928.x - this.x;
            double var13 = this.field_3928.boundingBox.minY + this.field_3928.height / 2.0F - (this.y + this.height / 2.0F);
            double var15 = this.field_3928.z - this.z;
            this.bodyYaw = this.yaw = -((float)Math.atan2(var11, var15)) * 180.0F / (float) Math.PI;
            if (this.canSee(this.field_3928)) {
                if (this.field_3927 == 10) {
                    this.world.dispatchEvent(null, 1007, (int)this.x, (int)this.y, (int)this.z, 0);
                }

                this.field_3927++;
                if (this.field_3927 == 20) {
                    this.world.dispatchEvent(null, 1008, (int)this.x, (int)this.y, (int)this.z, 0);
                    FireballEntity var17 = new FireballEntity(this.world, this, var11, var13, var15);
                    var17.explosionPower = this.fireballStrength;
                    double var18 = 4.0;
                    Vec3d var20 = this.method_6146(1.0F);
                    var17.x = this.x + var20.x * var18;
                    var17.y = this.y + this.height / 2.0F + 0.5;
                    var17.z = this.z + var20.z * var18;
                    this.world.spawnEntity(var17);
                    this.field_3927 = -40;
                }
            } else if (this.field_3927 > 0) {
                this.field_3927--;
            }
        } else {
            this.bodyYaw = this.yaw = -((float)Math.atan2(this.velocityX, this.velocityZ)) * 180.0F / (float) Math.PI;
            if (this.field_3927 > 0) {
                this.field_3927--;
            }
        }

        if (!this.world.isClient) {
            byte var22 = this.dataTracker.getByte(16);
            byte var12 = (byte)(this.field_3927 > 10 ? 1 : 0);
            if (var22 != var12) {
                this.dataTracker.setProperty(16, var12);
            }
        }
    }

    private boolean method_3086(double var1, double var3, double var5, double var7) {
        double var9 = (this.field_3923 - this.x) / var7;
        double var11 = (this.field_3924 - this.y) / var7;
        double var13 = (this.field_3925 - this.z) / var7;
        Box var15 = this.boundingBox.method_591();

        for (int var16 = 1; var16 < var7; var16++) {
            var15.offset(var9, var11, var13);
            if (!this.world.doesBoxCollide(this, var15).isEmpty()) {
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
        return this.random.nextInt(20) == 0 && super.canSpawn() && this.world.difficulty != Difficulty.PEACEFUL;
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
}


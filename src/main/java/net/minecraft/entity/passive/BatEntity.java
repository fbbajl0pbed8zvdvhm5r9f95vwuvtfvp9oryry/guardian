package net.minecraft.entity.passive;

import java.util.Calendar;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BatEntity extends AmbientEntity {
    private BlockPos field_5365;

    public BatEntity(World var1) {
        super(var1);
        this.setBounds(0.5F, 0.9F);
        this.setRoosting(true);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    protected float getSoundPitch() {
        return super.getSoundPitch() * 0.95F;
    }

    @Override
    protected String getAmbientSound() {
        return this.isRoosting() && this.random.nextInt(4) != 0 ? null : "mob.bat.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.bat.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.bat.death";
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity var1) {
    }

    @Override
    protected void tickCramming() {
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(6.0);
    }

    public boolean isRoosting() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setRoosting(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -2));
        }
    }

    @Override
    protected boolean method_2608() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRoosting()) {
            this.velocityX = this.velocityY = this.velocityZ = 0.0;
            this.y = MathHelper.floor(this.y) + 1.0 - this.height;
        } else {
            this.velocityY *= 0.6F;
        }
    }

    @Override
    protected void creatureTick() {
        super.creatureTick();
        if (this.isRoosting()) {
            if (!this.world.getBlock(MathHelper.floor(this.x), (int)this.y + 1, MathHelper.floor(this.z)).isFullCube()) {
                this.setRoosting(false);
                this.world.dispatchEvent(null, 1015, (int)this.x, (int)this.y, (int)this.z, 0);
            } else {
                if (this.random.nextInt(200) == 0) {
                    this.headYaw = this.random.nextInt(360);
                }

                if (this.world.getClosestPlayer(this, 4.0) != null) {
                    this.setRoosting(false);
                    this.world.dispatchEvent(null, 1015, (int)this.x, (int)this.y, (int)this.z, 0);
                }
            }
        } else {
            if (this.field_5365 != null && (!this.world.isAir(this.field_5365.x, this.field_5365.y, this.field_5365.z) || this.field_5365.y < 1)) {
                this.field_5365 = null;
            }

            if (this.field_5365 == null || this.random.nextInt(30) == 0 || this.field_5365.squaredDistanceTo((int)this.x, (int)this.y, (int)this.z) < 4.0F) {
                this.field_5365 = new BlockPos(
                    (int)this.x + this.random.nextInt(7) - this.random.nextInt(7),
                    (int)this.y + this.random.nextInt(6) - 2,
                    (int)this.z + this.random.nextInt(7) - this.random.nextInt(7)
                );
            }

            double var1 = this.field_5365.x + 0.5 - this.x;
            double var3 = this.field_5365.y + 0.1 - this.y;
            double var5 = this.field_5365.z + 0.5 - this.z;
            this.velocityX = this.velocityX + (Math.signum(var1) * 0.5 - this.velocityX) * 0.1F;
            this.velocityY = this.velocityY + (Math.signum(var3) * 0.7F - this.velocityY) * 0.1F;
            this.velocityZ = this.velocityZ + (Math.signum(var5) * 0.5 - this.velocityZ) * 0.1F;
            float var7 = (float)(Math.atan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) - 90.0F;
            float var8 = MathHelper.wrapDegrees(var7 - this.yaw);
            this.forwardSpeed = 0.5F;
            this.yaw += var8;
            if (this.random.nextInt(100) == 0 && this.world.getBlock(MathHelper.floor(this.x), (int)this.y + 1, MathHelper.floor(this.z)).isFullCube()) {
                this.setRoosting(true);
            }
        }
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        if (!this.world.isClient && this.isRoosting()) {
            this.setRoosting(false);
        }

        return super.damage(var1, var2);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.dataTracker.setProperty(16, var1.getByte("BatFlags"));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putByte("BatFlags", this.dataTracker.getByte(16));
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.boundingBox.minY);
        if (var1 >= 63) {
            return false;
        }

        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        int var4 = this.world.method_3720(var2, var1, var3);
        byte var5 = 4;
        Calendar var6 = this.world.getCalenderInstance();
        if ((var6.get(2) + 1 != 10 || var6.get(5) < 20) && (var6.get(2) + 1 != 11 || var6.get(5) > 3)) {
            if (this.random.nextBoolean()) {
                return false;
            }
        } else {
            var5 = 7;
        }

        return var4 > this.random.nextInt(var5) ? false : super.canSpawn();
    }
}


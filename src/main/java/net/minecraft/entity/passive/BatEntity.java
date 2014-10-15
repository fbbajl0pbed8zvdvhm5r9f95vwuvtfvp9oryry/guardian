package net.minecraft.entity.passive;

import java.util.Calendar;
import net.minecraft.block.Block;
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
        BlockPos var1 = new BlockPos(this);
        BlockPos var2 = var1.up();
        if (this.isRoosting()) {
            if (!this.world.getBlockState(var2).getBlock().isFullCube()) {
                this.setRoosting(false);
                this.world.syncWorldEvent(null, 1015, var1, 0);
            } else {
                if (this.random.nextInt(200) == 0) {
                    this.headYaw = this.random.nextInt(360);
                }

                if (this.world.getClosestPlayer(this, 4.0) != null) {
                    this.setRoosting(false);
                    this.world.syncWorldEvent(null, 1015, var1, 0);
                }
            }
        } else {
            if (this.field_5365 != null && (!this.world.isAir(this.field_5365) || this.field_5365.getY() < 1)) {
                this.field_5365 = null;
            }

            if (this.field_5365 == null || this.random.nextInt(30) == 0 || this.field_5365.squaredDistanceTo((int)this.x, (int)this.y, (int)this.z) < 4.0) {
                this.field_5365 = new BlockPos(
                    (int)this.x + this.random.nextInt(7) - this.random.nextInt(7),
                    (int)this.y + this.random.nextInt(6) - 2,
                    (int)this.z + this.random.nextInt(7) - this.random.nextInt(7)
                );
            }

            double var3 = this.field_5365.getX() + 0.5 - this.x;
            double var5 = this.field_5365.getY() + 0.1 - this.y;
            double var7 = this.field_5365.getZ() + 0.5 - this.z;
            this.velocityX = this.velocityX + (Math.signum(var3) * 0.5 - this.velocityX) * 0.1F;
            this.velocityY = this.velocityY + (Math.signum(var5) * 0.7F - this.velocityY) * 0.1F;
            this.velocityZ = this.velocityZ + (Math.signum(var7) * 0.5 - this.velocityZ) * 0.1F;
            float var9 = (float)(MathHelper.atan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) - 90.0F;
            float var10 = MathHelper.wrapDegrees(var9 - this.yaw);
            this.forwardSpeed = 0.5F;
            this.yaw += var10;
            if (this.random.nextInt(100) == 0 && this.world.getBlockState(var2).getBlock().isFullCube()) {
                this.setRoosting(true);
            }
        }
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
    }

    @Override
    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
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
        BlockPos var1 = new BlockPos(this.x, this.getBoundingBox().minY, this.z);
        if (var1.getY() >= 63) {
            return false;
        }

        int var2 = this.world.getLightLevelWithNeighbours(var1);
        byte var3 = 4;
        if (this.method_11069(this.world.getCalenderInstance())) {
            var3 = 7;
        } else if (this.random.nextBoolean()) {
            return false;
        }

        return var2 > this.random.nextInt(var3) ? false : super.canSpawn();
    }

    private boolean method_11069(Calendar var1) {
        return var1.get(2) + 1 == 10 && var1.get(5) >= 20 || var1.get(2) + 1 == 11 && var1.get(5) <= 3;
    }

    @Override
    public float getEyeHeight() {
        return this.height / 2.0F;
    }
}


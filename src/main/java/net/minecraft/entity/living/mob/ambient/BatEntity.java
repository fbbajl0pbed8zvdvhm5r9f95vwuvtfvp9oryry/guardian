package net.minecraft.entity.living.mob.ambient;

import java.util.Calendar;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class BatEntity extends AmbientMobEntity {
    private Vec3i hangPos;

    public BatEntity(World var1) {
        super(var1);
        this.texture = "/mob/bat.png";
        this.setSize(0.5F, 0.9F);
        this.setRoosting(true);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Byte((byte)0));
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
    protected void pushAwayCollidingEntities() {
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().get(EntityAttributes.MAX_HEALTH).setBase(6.0);
    }

    public boolean isRoosting() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setRoosting(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 1));
        } else {
            this.syncedData.update(16, (byte)(var2 & -2));
        }
    }

    @Override
    protected boolean aiEnabled() {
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
    protected void serverTickAi() {
        super.serverTickAi();
        if (this.isRoosting()) {
            if (!this.world.isSolidBlock(MathHelper.floor(this.x), (int)this.y + 1, MathHelper.floor(this.z))) {
                this.setRoosting(false);
                this.world.doEvent(null, 1015, (int)this.x, (int)this.y, (int)this.z, 0);
            } else {
                if (this.random.nextInt(200) == 0) {
                    this.headYaw = this.random.nextInt(360);
                }

                if (this.world.getNearestPlayer(this, 4.0) != null) {
                    this.setRoosting(false);
                    this.world.doEvent(null, 1015, (int)this.x, (int)this.y, (int)this.z, 0);
                }
            }
        } else {
            if (this.hangPos != null && (!this.world.isAir(this.hangPos.x, this.hangPos.y, this.hangPos.z) || this.hangPos.y < 1)) {
                this.hangPos = null;
            }

            if (this.hangPos == null || this.random.nextInt(30) == 0 || this.hangPos.squaredDistanceTo((int)this.x, (int)this.y, (int)this.z) < 4.0F) {
                this.hangPos = new Vec3i(
                    (int)this.x + this.random.nextInt(7) - this.random.nextInt(7),
                    (int)this.y + this.random.nextInt(6) - 2,
                    (int)this.z + this.random.nextInt(7) - this.random.nextInt(7)
                );
            }

            double var1 = this.hangPos.x + 0.5 - this.x;
            double var3 = this.hangPos.y + 0.1 - this.y;
            double var5 = this.hangPos.z + 0.5 - this.z;
            this.velocityX = this.velocityX + (Math.signum(var1) * 0.5 - this.velocityX) * 0.1F;
            this.velocityY = this.velocityY + (Math.signum(var3) * 0.7F - this.velocityY) * 0.1F;
            this.velocityZ = this.velocityZ + (Math.signum(var5) * 0.5 - this.velocityZ) * 0.1F;
            float var7 = (float)(Math.atan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) - 90.0F;
            float var8 = MathHelper.wrapDegrees(var7 - this.yaw);
            this.forwardSpeed = 0.5F;
            this.yaw += var8;
            if (this.random.nextInt(100) == 0 && this.world.isSolidBlock(MathHelper.floor(this.x), (int)this.y + 1, MathHelper.floor(this.z))) {
                this.setRoosting(true);
            }
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void takeFallDamage(float var1) {
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3) {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (!this.world.isMultiplayer && this.isRoosting()) {
            this.setRoosting(false);
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.syncedData.update(16, var1.getByte("BatFlags"));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putByte("BatFlags", this.syncedData.getByte(16));
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.shape.minY);
        if (var1 >= 63) {
            return false;
        }

        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        int var4 = this.world.getRawBrightness(var2, var1, var3);
        byte var5 = 4;
        Calendar var6 = this.world.getCalendar();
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


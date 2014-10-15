package net.minecraft.entity.living.mob.ambient;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BatEntity extends AmbientMobEntity {
    private BlockPos hangPos;

    public BatEntity(World var1) {
        super(var1);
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
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(6.0);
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
    protected void mobAiTick() {
        super.mobAiTick();
        BlockPos var1 = new BlockPos(this);
        BlockPos var2 = var1.up();
        if (this.isRoosting()) {
            if (!this.world.getBlockState(var2).getBlock().isSolid()) {
                this.setRoosting(false);
                this.world.doEvent(null, 1015, var1, 0);
            } else {
                if (this.random.nextInt(200) == 0) {
                    this.headYaw = this.random.nextInt(360);
                }

                if (this.world.getNearestPlayer(this, 4.0) != null) {
                    this.setRoosting(false);
                    this.world.doEvent(null, 1015, var1, 0);
                }
            }
        } else {
            if (this.hangPos != null && (!this.world.isAir(this.hangPos) || this.hangPos.getY() < 1)) {
                this.hangPos = null;
            }

            if (this.hangPos == null || this.random.nextInt(30) == 0 || this.hangPos.squaredDistanceTo((int)this.x, (int)this.y, (int)this.z) < 4.0) {
                this.hangPos = new BlockPos(
                    (int)this.x + this.random.nextInt(7) - this.random.nextInt(7),
                    (int)this.y + this.random.nextInt(6) - 2,
                    (int)this.z + this.random.nextInt(7) - this.random.nextInt(7)
                );
            }

            double var3 = this.hangPos.getX() + 0.5 - this.x;
            double var5 = this.hangPos.getY() + 0.1 - this.y;
            double var7 = this.hangPos.getZ() + 0.5 - this.z;
            this.velocityX = this.velocityX + (Math.signum(var3) * 0.5 - this.velocityX) * 0.1F;
            this.velocityY = this.velocityY + (Math.signum(var5) * 0.7F - this.velocityY) * 0.1F;
            this.velocityZ = this.velocityZ + (Math.signum(var7) * 0.5 - this.velocityZ) * 0.1F;
            float var9 = (float)(MathHelper.fastAtan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) - 90.0F;
            float var10 = MathHelper.wrapDegrees(var9 - this.yaw);
            this.forwardSpeed = 0.5F;
            this.yaw += var10;
            if (this.random.nextInt(100) == 0 && this.world.getBlockState(var2).getBlock().isSolid()) {
                this.setRoosting(true);
            }
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3, Block var4, BlockPos var5) {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (!this.world.isClient && this.isRoosting()) {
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
        BlockPos var1 = new BlockPos(this.x, this.getShape().minY, this.z);
        if (var1.getY() >= 63) {
            return false;
        }

        int var2 = this.world.getRawBrightness(var1);
        byte var3 = 4;
        if (this.isTodayAroundHalloween(this.world.getCalendar())) {
            var3 = 7;
        } else if (this.random.nextBoolean()) {
            return false;
        }

        return var2 > this.random.nextInt(var3) ? false : super.canSpawn();
    }

    private boolean isTodayAroundHalloween(Calendar var1) {
        return var1.get(2) + 1 == 10 && var1.get(5) >= 20 || var1.get(2) + 1 == 11 && var1.get(5) <= 3;
    }

    @Override
    public float getEyeHeight() {
        return this.height / 2.0F;
    }
}


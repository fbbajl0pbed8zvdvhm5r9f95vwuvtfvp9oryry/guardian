package net.minecraft.entity.living.mob.ambient;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class BatEntity extends AmbientMobEntity {
    private static final DataAttribute<Byte> SHARED_FLAGS = SyncedData.registerSerializer(BatEntity.class, DataSerializers.BYTE);
    private BlockPos hangPos;

    public BatEntity(World world) {
        super(EntityType.BAT, world);
        this.setSize(0.5F, 0.9F);
        this.setRoosting(true);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SHARED_FLAGS, (byte)0);
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    protected float getSoundPitch() {
        return super.getSoundPitch() * 0.95F;
    }

    @Nullable
    @Override
    public SoundEvent getAmbientSound() {
        return this.isRoosting() && this.random.nextInt(4) != 0 ? null : SoundEvents.ENTITY_BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_BAT_DEATH;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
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
        return (this.syncedData.get(SHARED_FLAGS) & 1) != 0;
    }

    public void setRoosting(boolean bl) {
        byte b = this.syncedData.get(SHARED_FLAGS);
        if (bl) {
            this.syncedData.set(SHARED_FLAGS, (byte)(b | 1));
        } else {
            this.syncedData.set(SHARED_FLAGS, (byte)(b & -2));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRoosting()) {
            this.velocityX = 0.0;
            this.velocityY = 0.0;
            this.velocityZ = 0.0;
            this.y = MathHelper.floor(this.y) + 1.0 - this.height;
        } else {
            this.velocityY *= 0.6F;
        }
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        BlockPos blockPos = new BlockPos(this);
        BlockPos blockPos2 = blockPos.up();
        if (this.isRoosting()) {
            if (this.world.getBlockState(blockPos2).isSolid()) {
                if (this.random.nextInt(200) == 0) {
                    this.headYaw = this.random.nextInt(360);
                }

                if (this.world.getNearestNonCreativePlayer(this, 4.0) != null) {
                    this.setRoosting(false);
                    this.world.doEvent(null, 1025, blockPos, 0);
                }
            } else {
                this.setRoosting(false);
                this.world.doEvent(null, 1025, blockPos, 0);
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

            double d = this.hangPos.getX() + 0.5 - this.x;
            double e = this.hangPos.getY() + 0.1 - this.y;
            double f = this.hangPos.getZ() + 0.5 - this.z;
            this.velocityX = this.velocityX + (Math.signum(d) * 0.5 - this.velocityX) * 0.1F;
            this.velocityY = this.velocityY + (Math.signum(e) * 0.7F - this.velocityY) * 0.1F;
            this.velocityZ = this.velocityZ + (Math.signum(f) * 0.5 - this.velocityZ) * 0.1F;
            float g = (float)(MathHelper.fastAtan2(this.velocityZ, this.velocityX) * 180.0F / (float)Math.PI) - 90.0F;
            float h = MathHelper.wrapDegrees(g - this.yaw);
            this.forwardSpeed = 0.5F;
            this.yaw += h;
            if (this.random.nextInt(100) == 0 && this.world.getBlockState(blockPos2).isSolid()) {
                this.setRoosting(true);
            }
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!this.world.isClient && this.isRoosting()) {
            this.setRoosting(false);
        }

        return super.takeDamage(damageSource, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "bat");
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.syncedData.set(SHARED_FLAGS, nbtCompound.getByte("BatFlags"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putByte("BatFlags", this.syncedData.get(SHARED_FLAGS));
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
        if (blockPos.getY() >= worldAccess.getSeaLevel()) {
            return false;
        }

        int i = worldAccess.getRawBrightness(blockPos);
        int j = 4;
        if (this.isTodayAroundHalloween()) {
            j = 7;
        } else if (this.random.nextBoolean()) {
            return false;
        }

        return i > this.random.nextInt(j) ? false : super.m_73413713(worldAccess);
    }

    private boolean isTodayAroundHalloween() {
        LocalDate localDate = LocalDate.now();
        int i = localDate.get(ChronoField.DAY_OF_MONTH);
        int j = localDate.get(ChronoField.MONTH_OF_YEAR);
        return j == 10 && i >= 20 || j == 11 && i <= 3;
    }

    @Override
    public float getEyeHeight() {
        return this.height / 2.0F;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.BAT;
    }
}


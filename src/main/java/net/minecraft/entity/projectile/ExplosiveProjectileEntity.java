package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class ExplosiveProjectileEntity extends Entity {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    private boolean inGround;
    public LivingEntity target;
    private int life;
    private int field_4041;
    public double powerX;
    public double powerY;
    public double powerZ;

    public ExplosiveProjectileEntity(World var1) {
        super(var1);
        this.setBounds(1.0F, 1.0F);
    }

    @Override
    protected void initDataTracker() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.getBoundingBox().getAverage() * 4.0;
        if (Double.isNaN(var3)) {
            var3 = 4.0;
        }

        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public ExplosiveProjectileEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1);
        this.setBounds(1.0F, 1.0F);
        this.refreshPositionAndAngles(var2, var4, var6, this.yaw, this.pitch);
        this.updatePosition(var2, var4, var6);
        double var14 = MathHelper.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
        this.powerX = var8 / var14 * 0.1;
        this.powerY = var10 / var14 * 0.1;
        this.powerZ = var12 / var14 * 0.1;
    }

    public ExplosiveProjectileEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1);
        this.target = var2;
        this.setBounds(1.0F, 1.0F);
        this.refreshPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.updatePosition(this.x, this.y, this.z);
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        var3 += this.random.nextGaussian() * 0.4;
        var5 += this.random.nextGaussian() * 0.4;
        var7 += this.random.nextGaussian() * 0.4;
        double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
        this.powerX = var3 / var9 * 0.1;
        this.powerY = var5 / var9 * 0.1;
        this.powerZ = var7 / var9 * 0.1;
    }

    @Override
    public void tick() {
        if (this.world.isClient || (this.target == null || !this.target.removed) && this.world.blockExists(new BlockPos(this))) {
            super.tick();
            this.setOnFireFor(1);
            if (this.inGround) {
                if (this.world.getBlockState(new BlockPos(this.blockX, this.blockY, this.blockZ)).getBlock() == this.inBlock) {
                    this.life++;
                    if (this.life == 600) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.life = 0;
                this.field_4041 = 0;
            } else {
                this.field_4041++;
            }

            Vec3d var1 = new Vec3d(this.x, this.y, this.z);
            Vec3d var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            BlockHitResult var3 = this.world.rayTrace(var1, var2);
            var1 = new Vec3d(this.x, this.y, this.z);
            var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = new Vec3d(var3.pos.x, var3.pos.y, var3.pos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntitiesIn(this, this.getBoundingBox().stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.collides() && (!var9.isPartOf(this.target) || this.field_4041 >= 25)) {
                    float var10 = 0.3F;
                    Box var11 = var9.getBoundingBox().expand(var10, var10, var10);
                    BlockHitResult var12 = var11.method_585(var1, var2);
                    if (var12 != null) {
                        double var13 = var1.squaredDistanceTo(var12.pos);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new BlockHitResult(var4);
            }

            if (var3 != null) {
                this.onEntityHit(var3);
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float var17 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.atan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) + 90.0F;
            this.pitch = (float)(MathHelper.atan2(var17, this.velocityY) * 180.0 / (float) Math.PI) - 90.0F;

            while (this.pitch - this.prevPitch < -180.0F) {
                this.prevPitch -= 360.0F;
            }

            while (this.pitch - this.prevPitch >= 180.0F) {
                this.prevPitch += 360.0F;
            }

            while (this.yaw - this.prevYaw < -180.0F) {
                this.prevYaw -= 360.0F;
            }

            while (this.yaw - this.prevYaw >= 180.0F) {
                this.prevYaw += 360.0F;
            }

            this.pitch = this.prevPitch + (this.pitch - this.prevPitch) * 0.2F;
            this.yaw = this.prevYaw + (this.yaw - this.prevYaw) * 0.2F;
            float var18 = this.getDrag();
            if (this.isTouchingWater()) {
                for (int var19 = 0; var19 < 4; var19++) {
                    float var20 = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.BUBBLE,
                            this.x - this.velocityX * var20,
                            this.y - this.velocityY * var20,
                            this.z - this.velocityZ * var20,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                var18 = 0.8F;
            }

            this.velocityX = this.velocityX + this.powerX;
            this.velocityY = this.velocityY + this.powerY;
            this.velocityZ = this.velocityZ + this.powerZ;
            this.velocityX *= var18;
            this.velocityY *= var18;
            this.velocityZ *= var18;
            this.world.addParticle(ParticleType.SMOKE, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
            this.updatePosition(this.x, this.y, this.z);
        } else {
            this.remove();
        }
    }

    protected float getDrag() {
        return 0.95F;
    }

    protected abstract void onEntityHit(BlockHitResult hitResult);

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        Identifier var2 = (Identifier)Block.REGISTRY.getIdentifier(this.inBlock);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.put("direction", this.toListNbt(this.velocityX, this.velocityY, this.velocityZ));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        if (var1.contains("inTile", 8)) {
            this.inBlock = Block.get(var1.getString("inTile"));
        } else {
            this.inBlock = Block.getById(var1.getByte("inTile") & 255);
        }

        this.inGround = var1.getByte("inGround") == 1;
        if (var1.contains("direction", 9)) {
            NbtList var2 = var1.getList("direction", 6);
            this.velocityX = var2.getDouble(0);
            this.velocityY = var2.getDouble(1);
            this.velocityZ = var2.getDouble(2);
        } else {
            this.remove();
        }
    }

    @Override
    public boolean collides() {
        return true;
    }

    @Override
    public float getTargetingMargin() {
        return 1.0F;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        this.scheduleVelocityUpdate();
        if (var1.getAttacker() != null) {
            Vec3d var3 = var1.getAttacker().getRotation();
            if (var3 != null) {
                this.velocityX = var3.x;
                this.velocityY = var3.y;
                this.velocityZ = var3.z;
                this.powerX = this.velocityX * 0.1;
                this.powerY = this.velocityY * 0.1;
                this.powerZ = this.velocityZ * 0.1;
            }

            if (var1.getAttacker() instanceof LivingEntity) {
                this.target = (LivingEntity)var1.getAttacker();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }
}


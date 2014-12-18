package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public abstract class ThrownEntity extends Entity implements Dispensable {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    protected boolean inGround;
    public int shake;
    private LivingEntity thrower;
    private String throwerName;
    private int ticksInBlock;
    private int ticksInAir;

    public ThrownEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(var3)) {
            var3 = 4.0;
        }

        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public ThrownEntity(World var1, LivingEntity var2) {
        super(var1);
        this.thrower = var2;
        this.setSize(0.25F, 0.25F);
        this.setPositionAndAngles(var2.x, var2.y + var2.getEyeHeight(), var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        float var3 = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityY = -MathHelper.sin((this.pitch + this.getStartPitchOffset()) / 180.0F * (float) Math.PI) * var3;
        this.dispense(this.velocityX, this.velocityY, this.velocityZ, this.getPower(), 1.0F);
    }

    public ThrownEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.ticksInBlock = 0;
        this.setSize(0.25F, 0.25F);
        this.setPosition(var2, var4, var6);
    }

    protected float getPower() {
        return 1.5F;
    }

    protected float getStartPitchOffset() {
        return 0.0F;
    }

    @Override
    public void dispense(double var1, double var3, double var5, float var7, float var8) {
        float var9 = MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5);
        var1 /= var9;
        var3 /= var9;
        var5 /= var9;
        var1 += this.random.nextGaussian() * 0.0075F * var8;
        var3 += this.random.nextGaussian() * 0.0075F * var8;
        var5 += this.random.nextGaussian() * 0.0075F * var8;
        var1 *= var7;
        var3 *= var7;
        var5 *= var7;
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        float var10 = MathHelper.sqrt(var1 * var1 + var5 * var5);
        this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(var1, var5) * 180.0 / (float) Math.PI);
        this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(var3, var10) * 180.0 / (float) Math.PI);
        this.ticksInBlock = 0;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            if (this.world.getBlockState(new BlockPos(this.blockX, this.blockY, this.blockZ)).getBlock() == this.inBlock) {
                this.ticksInBlock++;
                if (this.ticksInBlock == 1200) {
                    this.remove();
                }

                return;
            }

            this.inGround = false;
            this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
            this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
            this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
            this.ticksInBlock = 0;
            this.ticksInAir = 0;
        } else {
            this.ticksInAir++;
        }

        Vec3d var1 = new Vec3d(this.x, this.y, this.z);
        Vec3d var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult var3 = this.world.rayTrace(var1, var2);
        var1 = new Vec3d(this.x, this.y, this.z);
        var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (var3 != null) {
            var2 = new Vec3d(var3.facePos.x, var3.facePos.y, var3.facePos.z);
        }

        if (!this.world.isClient) {
            Entity var4 = null;
            List var5 = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double var6 = 0.0;
            LivingEntity var8 = this.getThrower();

            for (int var9 = 0; var9 < var5.size(); var9++) {
                Entity var10 = (Entity)var5.get(var9);
                if (var10.hasCollision() && (var10 != var8 || this.ticksInAir >= 5)) {
                    float var11 = 0.3F;
                    Box var12 = var10.getShape().grown(var11, var11, var11);
                    HitResult var13 = var12.clip(var1, var2);
                    if (var13 != null) {
                        double var14 = var1.squaredDistanceTo(var13.facePos);
                        if (var14 < var6 || var6 == 0.0) {
                            var4 = var10;
                            var6 = var14;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new HitResult(var4);
            }
        }

        if (var3 != null) {
            if (var3.type == HitResult__Type.BLOCK && this.world.getBlockState(var3.getPos()).getBlock() == Blocks.NETHER_PORTAL) {
                this.onPortalCollision(var3.getPos());
            } else {
                this.onCollision(var3);
            }
        }

        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, var18) * 180.0 / (float) Math.PI);

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
        this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
        float var19 = 0.99F;
        float var20 = this.getGravity();
        if (this.isInWater()) {
            for (int var7 = 0; var7 < 4; var7++) {
                float var21 = 0.25F;
                this.world
                    .addParticle(
                        ParticleType.WATER_BUBBLE,
                        this.x - this.velocityX * var21,
                        this.y - this.velocityY * var21,
                        this.z - this.velocityZ * var21,
                        this.velocityX,
                        this.velocityY,
                        this.velocityZ
                    );
            }

            var19 = 0.8F;
        }

        this.velocityX *= var19;
        this.velocityY *= var19;
        this.velocityZ *= var19;
        this.velocityY -= var20;
        this.setPosition(this.x, this.y, this.z);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(var1, var5) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    protected float getGravity() {
        return 0.03F;
    }

    protected abstract void onCollision(HitResult hitResult);

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        Identifier var2 = (Identifier)Block.REGISTRY.getKey(this.inBlock);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower instanceof PlayerEntity) {
            this.throwerName = this.thrower.getName();
        }

        var1.putString("ownerName", this.throwerName == null ? "" : this.throwerName);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        if (var1.contains("inTile", 8)) {
            this.inBlock = Block.byKey(var1.getString("inTile"));
        } else {
            this.inBlock = Block.byId(var1.getByte("inTile") & 255);
        }

        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
        this.throwerName = var1.getString("ownerName");
        if (this.throwerName != null && this.throwerName.length() == 0) {
            this.throwerName = null;
        }
    }

    public LivingEntity getThrower() {
        if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
            this.thrower = this.world.getPlayer(this.throwerName);
        }

        return this.thrower;
    }
}


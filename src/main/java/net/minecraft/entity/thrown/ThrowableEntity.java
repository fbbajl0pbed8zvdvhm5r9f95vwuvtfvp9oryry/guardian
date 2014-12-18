package net.minecraft.entity.thrown;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class ThrowableEntity extends Entity implements Projectile {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    protected boolean inGround;
    public int shake;
    private LivingEntity field_6932;
    private String ownerName;
    private int inGroundTime;
    private int field_4079;

    public ThrowableEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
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

    public ThrowableEntity(World var1, LivingEntity var2) {
        super(var1);
        this.field_6932 = var2;
        this.setBounds(0.25F, 0.25F);
        this.refreshPositionAndAngles(var2.x, var2.y + var2.getEyeHeight(), var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.updatePosition(this.x, this.y, this.z);
        float var3 = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityY = -MathHelper.sin((this.pitch + this.method_3235()) / 180.0F * (float) Math.PI) * var3;
        this.setVelocity(this.velocityX, this.velocityY, this.velocityZ, this.method_3234(), 1.0F);
    }

    public ThrowableEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.inGroundTime = 0;
        this.setBounds(0.25F, 0.25F);
        this.updatePosition(var2, var4, var6);
    }

    protected float method_3234() {
        return 1.5F;
    }

    protected float method_3235() {
        return 0.0F;
    }

    @Override
    public void setVelocity(double var1, double var3, double var5, float var7, float var8) {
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
        this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.inGroundTime = 0;
    }

    @Override
    public void tick() {
        this.prevTickX = this.x;
        this.prevTickY = this.y;
        this.prevTickZ = this.z;
        super.tick();
        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            if (this.world.getBlockState(new BlockPos(this.blockX, this.blockY, this.blockZ)).getBlock() == this.inBlock) {
                this.inGroundTime++;
                if (this.inGroundTime == 1200) {
                    this.remove();
                }

                return;
            }

            this.inGround = false;
            this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
            this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
            this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
            this.inGroundTime = 0;
            this.field_4079 = 0;
        } else {
            this.field_4079++;
        }

        Vec3d var1 = new Vec3d(this.x, this.y, this.z);
        Vec3d var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        BlockHitResult var3 = this.world.rayTrace(var1, var2);
        var1 = new Vec3d(this.x, this.y, this.z);
        var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (var3 != null) {
            var2 = new Vec3d(var3.pos.x, var3.pos.y, var3.pos.z);
        }

        if (!this.world.isClient) {
            Entity var4 = null;
            List var5 = this.world.getEntitiesIn(this, this.getBoundingBox().stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var6 = 0.0;
            LivingEntity var8 = this.getOwner();

            for (int var9 = 0; var9 < var5.size(); var9++) {
                Entity var10 = (Entity)var5.get(var9);
                if (var10.collides() && (var10 != var8 || this.field_4079 >= 5)) {
                    float var11 = 0.3F;
                    Box var12 = var10.getBoundingBox().expand(var11, var11, var11);
                    BlockHitResult var13 = var12.method_585(var1, var2);
                    if (var13 != null) {
                        double var14 = var1.squaredDistanceTo(var13.pos);
                        if (var14 < var6 || var6 == 0.0) {
                            var4 = var10;
                            var6 = var14;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new BlockHitResult(var4);
            }
        }

        if (var3 != null) {
            if (var3.hitResult == HitResultType.BLOCK && this.world.getBlockState(var3.getBlockPos()).getBlock() == Blocks.NETHER_PORTAL) {
                this.setInNetherPortal(var3.getBlockPos());
            } else {
                this.onCollision(var3);
            }
        }

        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(MathHelper.atan2(this.velocityY, var18) * 180.0 / (float) Math.PI);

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
        float var19 = 0.99F;
        float var20 = this.getGravity();
        if (this.isTouchingWater()) {
            for (int var7 = 0; var7 < 4; var7++) {
                float var21 = 0.25F;
                this.world
                    .addParticle(
                        ParticleType.BUBBLE,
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
        this.updatePosition(this.x, this.y, this.z);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.prevPitch == 0.0F && this.prevYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    protected float getGravity() {
        return 0.03F;
    }

    protected abstract void onCollision(BlockHitResult result);

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        Identifier var2 = (Identifier)Block.REGISTRY.getIdentifier(this.inBlock);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        if ((this.ownerName == null || this.ownerName.length() == 0) && this.field_6932 instanceof PlayerEntity) {
            this.ownerName = this.field_6932.getTranslationKey();
        }

        var1.putString("ownerName", this.ownerName == null ? "" : this.ownerName);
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

        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
        this.ownerName = var1.getString("ownerName");
        if (this.ownerName != null && this.ownerName.length() == 0) {
            this.ownerName = null;
        }
    }

    public LivingEntity getOwner() {
        if (this.field_6932 == null && this.ownerName != null && this.ownerName.length() > 0) {
            this.field_6932 = this.world.getPlayerByName(this.ownerName);
        }

        return this.field_6932;
    }
}


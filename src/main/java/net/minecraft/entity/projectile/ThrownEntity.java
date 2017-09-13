package net.minecraft.entity.projectile;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class ThrownEntity extends Entity implements Dispensable {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    protected boolean inGround;
    public int shake;
    protected LivingEntity thrower;
    private String throwerName;
    private int ticksInBlock;
    private int ticksInAir;
    public Entity collidedEntity;
    private int collidedEntityTime;

    public ThrownEntity(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
    }

    public ThrownEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
    }

    public ThrownEntity(World world, LivingEntity livingEntity) {
        this(world, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() - 0.1F, livingEntity.z);
        this.thrower = livingEntity;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(e)) {
            e = 4.0;
        }

        e *= 64.0;
        return d < e * e;
    }

    public void thrown(Entity entity, float f, float g, float h, float i, float j) {
        float k = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        float l = -MathHelper.sin((f + h) * (float) (Math.PI / 180.0));
        float m = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        this.dispense(k, l, m, i, j);
        this.velocityX = this.velocityX + entity.velocityX;
        this.velocityZ = this.velocityZ + entity.velocityZ;
        if (!entity.onGround) {
            this.velocityY = this.velocityY + entity.velocityY;
        }
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        float i = MathHelper.sqrt(d * d + e * e + f * f);
        d /= i;
        e /= i;
        f /= i;
        d += this.random.nextGaussian() * 0.0075F * h;
        e += this.random.nextGaussian() * 0.0075F * h;
        f += this.random.nextGaussian() * 0.0075F * h;
        d *= g;
        e *= g;
        f *= g;
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        float j = MathHelper.sqrt(d * d + f * f);
        this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(e, j) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.ticksInBlock = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }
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

        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.rayTrace(vec3d, vec3d2);
        vec3d = new Vec3d(this.x, this.y, this.z);
        vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (hitResult != null) {
            vec3d2 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
        }

        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0));
        double d = 0.0;
        boolean bl = false;

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (entity2.hasCollision()) {
                if (entity2 == this.collidedEntity) {
                    bl = true;
                } else if (this.thrower != null && this.ticks < 2 && this.collidedEntity == null) {
                    this.collidedEntity = entity2;
                    bl = true;
                } else {
                    bl = false;
                    Box box = entity2.getShape().expand(0.3F);
                    HitResult hitResult2 = box.clip(vec3d, vec3d2);
                    if (hitResult2 != null) {
                        double e = vec3d.squaredDistanceTo(hitResult2.facePos);
                        if (e < d || d == 0.0) {
                            entity = entity2;
                            d = e;
                        }
                    }
                }
            }
        }

        if (this.collidedEntity != null) {
            if (bl) {
                this.collidedEntityTime = 2;
            } else if (this.collidedEntityTime-- <= 0) {
                this.collidedEntity = null;
            }
        }

        if (entity != null) {
            hitResult = new HitResult(entity);
        }

        if (hitResult != null) {
            if (hitResult.type == HitResult.Type.BLOCK && this.world.getBlockState(hitResult.getPos()).getBlock() == Blocks.NETHER_PORTAL) {
                this.onPortalCollision(hitResult.getPos());
            } else {
                this.onCollision(hitResult);
            }
        }

        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);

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
        float g = 0.99F;
        float h = this.getGravity();
        if (this.isInWater()) {
            for (int j = 0; j < 4; j++) {
                float k = 0.25F;
                this.world
                    .addParticle(
                        ParticleType.WATER_BUBBLE,
                        this.x - this.velocityX * 0.25,
                        this.y - this.velocityY * 0.25,
                        this.z - this.velocityZ * 0.25,
                        this.velocityX,
                        this.velocityY,
                        this.velocityZ
                    );
            }

            g = 0.8F;
        }

        this.velocityX *= g;
        this.velocityY *= g;
        this.velocityZ *= g;
        if (!this.isNoGravity()) {
            this.velocityY -= h;
        }

        this.setPosition(this.x, this.y, this.z);
    }

    protected float getGravity() {
        return 0.03F;
    }

    protected abstract void onCollision(HitResult hitResult);

    public static void registerSchema(DataFixerUpper dataFixerUpper, String string) {
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockX);
        nbtCompound.putInt("yTile", this.blockY);
        nbtCompound.putInt("zTile", this.blockZ);
        Identifier identifier = Block.REGISTRY.getKey(this.inBlock);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("shake", (byte)this.shake);
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        if ((this.throwerName == null || this.throwerName.isEmpty()) && this.thrower instanceof PlayerEntity) {
            this.throwerName = this.thrower.getName();
        }

        nbtCompound.putString("ownerName", this.throwerName == null ? "" : this.throwerName);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getInt("xTile");
        this.blockY = nbtCompound.getInt("yTile");
        this.blockZ = nbtCompound.getInt("zTile");
        if (nbtCompound.contains("inTile", 8)) {
            this.inBlock = Block.byKey(nbtCompound.getString("inTile"));
        } else {
            this.inBlock = Block.byId(nbtCompound.getByte("inTile") & 255);
        }

        this.shake = nbtCompound.getByte("shake") & 255;
        this.inGround = nbtCompound.getByte("inGround") == 1;
        this.thrower = null;
        this.throwerName = nbtCompound.getString("ownerName");
        if (this.throwerName != null && this.throwerName.isEmpty()) {
            this.throwerName = null;
        }

        this.thrower = this.getThrower();
    }

    @Nullable
    public LivingEntity getThrower() {
        if (this.thrower == null && this.throwerName != null && !this.throwerName.isEmpty()) {
            this.thrower = this.world.getPlayer(this.throwerName);
            if (this.thrower == null && this.world instanceof ServerWorld) {
                try {
                    Entity entity = ((ServerWorld)this.world).getEntity(UUID.fromString(this.throwerName));
                    if (entity instanceof LivingEntity) {
                        this.thrower = (LivingEntity)entity;
                    }
                } catch (Throwable throwable) {
                    this.thrower = null;
                }
            }
        }

        return this.thrower;
    }
}


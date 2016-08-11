package net.minecraft.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;

public class FishingBobberEntity extends Entity {
    private static final DataAttribute<Integer> HOOKED_ENTITY = SyncedData.registerSerializer(FishingBobberEntity.class, DataSerializers.INTEGER);
    private BlockPos blockPos = new BlockPos(-1, -1, -1);
    private Block inBlock;
    private boolean inGround;
    @Nullable
    public PlayerEntity thrower;
    private int inBlockTicks;
    private int inAirTicks;
    private int selfHitTimer;
    private int catchTimer;
    private int fishTravelTimer;
    private float fishAngle;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityX;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityY;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityZ;
    public Entity hookedEntity;

    public FishingBobberEntity(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.ignoreCameraFrustum = true;
    }

    @Environment(EnvType.CLIENT)
    public FishingBobberEntity(World world, double d, double e, double f, PlayerEntity playerEntity) {
        this(world);
        this.setPosition(d, e, f);
        this.ignoreCameraFrustum = true;
        this.thrower = playerEntity;
        playerEntity.fishingBobber = this;
    }

    public FishingBobberEntity(World world, PlayerEntity playerEntity) {
        super(world);
        this.ignoreCameraFrustum = true;
        this.thrower = playerEntity;
        this.thrower.fishingBobber = this;
        this.setSize(0.25F, 0.25F);
        this.setPositionAndAngles(playerEntity.x, playerEntity.y + playerEntity.getEyeHeight(), playerEntity.z, playerEntity.yaw, playerEntity.pitch);
        this.x = this.x - MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        float f = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * 0.4F;
        this.velocityZ = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * 0.4F;
        this.velocityY = -MathHelper.sin(this.pitch * (float) (Math.PI / 180.0)) * 0.4F;
        this.thrown(this.velocityX, this.velocityY, this.velocityZ, 1.5F, 1.0F);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(HOOKED_ENTITY, 0);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (HOOKED_ENTITY.equals(dataAttribute)) {
            int i = this.getSyncedData().get(HOOKED_ENTITY);
            if (i > 0 && this.hookedEntity != null) {
                this.hookedEntity = null;
            }
        }

        super.onDataValueChanged(dataAttribute);
    }

    public void thrown(double d, double e, double f, float g, float h) {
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
        this.inBlockTicks = 0;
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

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
        this.velocityX = this.lerpVelocityX;
        this.velocityY = this.lerpVelocityY;
        this.velocityZ = this.lerpVelocityZ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        this.lerpVelocityX = this.velocityX;
        this.lerpVelocityY = this.velocityY;
        this.lerpVelocityZ = this.velocityZ;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            int i = this.getSyncedData().get(HOOKED_ENTITY);
            if (i > 0 && this.hookedEntity == null) {
                this.hookedEntity = this.world.getEntity(i - 1);
            }
        } else if (this.thrower != null) {
            ItemStack itemStack = this.thrower.getItemInMainHand();
            ItemStack itemStack2 = this.thrower.getItemInOffHand();
            boolean bl = itemStack.getItem() == Items.FISHING_ROD;
            boolean bl2 = itemStack2.getItem() == Items.FISHING_ROD;
            if (this.thrower.removed || !this.thrower.isAlive() || !bl && !bl2 || this.squaredDistanceTo(this.thrower) > 1024.0) {
                this.remove();
                this.thrower.fishingBobber = null;
                return;
            }
        }

        if (this.hookedEntity != null) {
            if (!this.hookedEntity.removed) {
                this.x = this.hookedEntity.x;
                double var10002 = this.hookedEntity.height;
                this.y = this.hookedEntity.getShape().minY + var10002 * 0.8;
                this.z = this.hookedEntity.z;
                return;
            }

            this.hookedEntity = null;
        }

        if (this.lerpSteps > 0) {
            double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        } else {
            if (this.inGround) {
                if (this.world.getBlockState(this.blockPos).getBlock() == this.inBlock) {
                    this.inBlockTicks++;
                    if (this.inBlockTicks == 1200) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.inAirTicks++;
            }

            if (!this.world.isClient) {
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
                double h = 0.0;

                for (int j = 0; j < list.size(); j++) {
                    Entity entity2 = list.get(j);
                    if (this.canHitEntity(entity2) && (entity2 != this.thrower || this.inAirTicks >= 5)) {
                        Box box = entity2.getShape().expand(0.3F);
                        HitResult hitResult2 = box.clip(vec3d, vec3d2);
                        if (hitResult2 != null) {
                            double k = vec3d.squaredDistanceTo(hitResult2.facePos);
                            if (k < h || h == 0.0) {
                                entity = entity2;
                                h = k;
                            }
                        }
                    }
                }

                if (entity != null) {
                    hitResult = new HitResult(entity);
                }

                if (hitResult != null) {
                    if (hitResult.entity != null) {
                        this.hookedEntity = hitResult.entity;
                        this.getSyncedData().set(HOOKED_ENTITY, this.hookedEntity.getNetworkId() + 1);
                    } else {
                        this.inGround = true;
                    }
                }
            }

            if (!this.inGround) {
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                float l = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
                this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, l) * 180.0F / (float)Math.PI);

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
                float m = 0.92F;
                if (this.onGround || this.collidingHorizontally) {
                    m = 0.5F;
                }

                int n = 5;
                double o = 0.0;

                for (int p = 0; p < 5; p++) {
                    Box box2 = this.getShape();
                    double q = box2.maxY - box2.minY;
                    double r = box2.minY + q * p / 5.0;
                    double s = box2.minY + q * (p + 1) / 5.0;
                    Box box3 = new Box(box2.minX, r, box2.minZ, box2.maxX, s, box2.maxZ);
                    if (this.world.containsLiquid(box3, Material.WATER)) {
                        o += 0.2;
                    }
                }

                if (!this.world.isClient && o > 0.0) {
                    ServerWorld serverWorld = (ServerWorld)this.world;
                    int t = 1;
                    BlockPos blockPos = new BlockPos(this).up();
                    if (this.random.nextFloat() < 0.25F && this.world.isRaining(blockPos)) {
                        t = 2;
                    }

                    if (this.random.nextFloat() < 0.5F && !this.world.hasSkyAccess(blockPos)) {
                        t--;
                    }

                    if (this.selfHitTimer > 0) {
                        this.selfHitTimer--;
                        if (this.selfHitTimer <= 0) {
                            this.catchTimer = 0;
                            this.fishTravelTimer = 0;
                        }
                    } else if (this.fishTravelTimer > 0) {
                        this.fishTravelTimer -= t;
                        if (this.fishTravelTimer <= 0) {
                            this.velocityY -= 0.2F;
                            this.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float u = MathHelper.floor(this.getShape().minY);
                            serverWorld.addParticle(
                                ParticleType.WATER_BUBBLE, this.x, u + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            serverWorld.addParticle(
                                ParticleType.WATER_WAKE, this.x, u + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            this.selfHitTimer = MathHelper.nextInt(this.random, 10, 30);
                        } else {
                            this.fishAngle = (float)(this.fishAngle + this.random.nextGaussian() * 4.0);
                            float v = this.fishAngle * (float) (Math.PI / 180.0);
                            float w = MathHelper.sin(v);
                            float x = MathHelper.cos(v);
                            double y = this.x + w * this.fishTravelTimer * 0.1F;
                            double z = MathHelper.floor(this.getShape().minY) + 1.0F;
                            double ab = this.z + x * this.fishTravelTimer * 0.1F;
                            Block block = serverWorld.getBlockState(new BlockPos((int)y, (int)z - 1, (int)ab)).getBlock();
                            if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                                if (this.random.nextFloat() < 0.15F) {
                                    serverWorld.addParticle(ParticleType.WATER_BUBBLE, y, z - 0.1F, ab, 1, w, 0.1, x, 0.0);
                                }

                                float bb = w * 0.04F;
                                float cb = x * 0.04F;
                                serverWorld.addParticle(ParticleType.WATER_WAKE, y, z, ab, 0, cb, 0.01, -bb, 1.0);
                                serverWorld.addParticle(ParticleType.WATER_WAKE, y, z, ab, 0, -cb, 0.01, bb, 1.0);
                            }
                        }
                    } else if (this.catchTimer > 0) {
                        this.catchTimer -= t;
                        float db = 0.15F;
                        if (this.catchTimer < 20) {
                            db = (float)(db + (20 - this.catchTimer) * 0.05);
                        } else if (this.catchTimer < 40) {
                            db = (float)(db + (40 - this.catchTimer) * 0.02);
                        } else if (this.catchTimer < 60) {
                            db = (float)(db + (60 - this.catchTimer) * 0.01);
                        }

                        if (this.random.nextFloat() < db) {
                            float eb = MathHelper.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                            float fb = MathHelper.nextFloat(this.random, 25.0F, 60.0F);
                            double gb = this.x + MathHelper.sin(eb) * fb * 0.1F;
                            double hb = MathHelper.floor(this.getShape().minY) + 1.0F;
                            double ib = this.z + MathHelper.cos(eb) * fb * 0.1F;
                            Block block2 = serverWorld.getBlockState(new BlockPos((int)gb, (int)hb - 1, (int)ib)).getBlock();
                            if (block2 == Blocks.WATER || block2 == Blocks.FLOWING_WATER) {
                                serverWorld.addParticle(ParticleType.WATER_SPLASH, gb, hb, ib, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                            }
                        }

                        if (this.catchTimer <= 0) {
                            this.fishAngle = MathHelper.nextFloat(this.random, 0.0F, 360.0F);
                            this.fishTravelTimer = MathHelper.nextInt(this.random, 20, 80);
                        }
                    } else {
                        this.catchTimer = MathHelper.nextInt(this.random, 100, 900);
                        this.catchTimer = this.catchTimer - EnchantmentHelper.getLureLevel(this.thrower) * 20 * 5;
                    }

                    if (this.selfHitTimer > 0) {
                        this.velocityY = this.velocityY - this.random.nextFloat() * this.random.nextFloat() * this.random.nextFloat() * 0.2;
                    }
                }

                double jb = o * 2.0 - 1.0;
                this.velocityY += 0.04F * jb;
                if (o > 0.0) {
                    m = (float)(m * 0.9);
                    this.velocityY *= 0.8;
                }

                this.velocityX *= m;
                this.velocityY *= m;
                this.velocityZ *= m;
                this.setPosition(this.x, this.y, this.z);
            }
        }
    }

    protected boolean canHitEntity(Entity entity) {
        return entity.hasCollision() || entity instanceof ItemEntity;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockPos.getX());
        nbtCompound.putInt("yTile", this.blockPos.getY());
        nbtCompound.putInt("zTile", this.blockPos.getZ());
        Identifier identifier = Block.REGISTRY.getKey(this.inBlock);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockPos = new BlockPos(nbtCompound.getInt("xTile"), nbtCompound.getInt("yTile"), nbtCompound.getInt("zTile"));
        if (nbtCompound.contains("inTile", 8)) {
            this.inBlock = Block.byKey(nbtCompound.getString("inTile"));
        } else {
            this.inBlock = Block.byId(nbtCompound.getByte("inTile") & 255);
        }

        this.inGround = nbtCompound.getByte("inGround") == 1;
    }

    public int retrieve() {
        if (!this.world.isClient && this.thrower != null) {
            int i = 0;
            if (this.hookedEntity != null) {
                this.pullHookedEntity();
                this.world.doEntityEvent(this, (byte)31);
                i = this.hookedEntity instanceof ItemEntity ? 3 : 5;
            } else if (this.selfHitTimer > 0) {
                LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world);
                builder.setLuck(EnchantmentHelper.hasSilkTouch(this.thrower) + this.thrower.getLuck());

                for (ItemStack itemStack : this.world.getLootTables().get(BuiltInLootTables.FISHING_GAMEPLAY).getRandomItems(this.random, builder.build())) {
                    ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, itemStack);
                    double d = this.thrower.x - this.x;
                    double e = this.thrower.y - this.y;
                    double f = this.thrower.z - this.z;
                    double g = MathHelper.sqrt(d * d + e * e + f * f);
                    double h = 0.1;
                    itemEntity.velocityX = d * 0.1;
                    itemEntity.velocityY = e * 0.1 + MathHelper.sqrt(g) * 0.08;
                    itemEntity.velocityZ = f * 0.1;
                    this.world.addEntity(itemEntity);
                    this.thrower
                        .world
                        .addEntity(
                            new ExperienceOrbEntity(this.thrower.world, this.thrower.x, this.thrower.y + 0.5, this.thrower.z + 0.5, this.random.nextInt(6) + 1)
                        );
                }

                i = 1;
            }

            if (this.inGround) {
                i = 2;
            }

            this.remove();
            this.thrower.fishingBobber = null;
            return i;
        } else {
            return 0;
        }
    }

    protected void pullHookedEntity() {
        if (this.thrower != null) {
            double d = this.thrower.x - this.x;
            double e = this.thrower.y - this.y;
            double f = this.thrower.z - this.z;
            double g = MathHelper.sqrt(d * d + e * e + f * f);
            double h = 0.1;
            this.hookedEntity.velocityX += d * 0.1;
            this.hookedEntity.velocityY = this.hookedEntity.velocityY + (e * 0.1 + MathHelper.sqrt(g) * 0.08);
            this.hookedEntity.velocityZ += f * 0.1;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 31 && this.world.isClient && this.hookedEntity instanceof PlayerEntity && ((PlayerEntity)this.hookedEntity).isLocal()) {
            this.pullHookedEntity();
        }

        super.doEvent(b);
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishingBobber = null;
        }
    }
}


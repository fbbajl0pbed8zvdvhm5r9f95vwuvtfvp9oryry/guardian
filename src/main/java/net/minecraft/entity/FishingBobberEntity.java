package net.minecraft.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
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
    private PlayerEntity thrower;
    private int inAirTicks;
    private int selfHitTimer;
    private int catchTimer;
    private int fishTravelTimer;
    private float fishAngle;
    public Entity hookedEntity;
    private FishingBobberEntity.HookState hookState = FishingBobberEntity.HookState.FLYING;

    public FishingBobberEntity(World world, PlayerEntity playerEntity) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.ignoreCameraFrustum = true;
        this.thrower = playerEntity;
        this.thrower.fishingBobber = this;
    }

    public void thrown() {
        float f = this.thrower.lastPitch + (this.thrower.pitch - this.thrower.lastPitch);
        float g = this.thrower.lastYaw + (this.thrower.yaw - this.thrower.lastYaw);
        float h = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float k = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        double d = this.thrower.lastX + (this.thrower.x - this.thrower.lastX);
        double e = this.thrower.lastY + (this.thrower.y - this.thrower.lastY) + this.thrower.getEyeHeight();
        double l = this.thrower.lastZ + (this.thrower.z - this.thrower.lastZ);
        d -= i * 0.4;
        e -= 0.1;
        l -= h * 0.4;
        this.setPositionAndAngles(d, e, l, g, f);
        this.velocityX = -i;
        this.velocityY = -(k / j);
        this.velocityZ = -h;
        float m = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
        this.velocityX = this.velocityX * (0.6 / m + 0.5 + this.random.nextGaussian() * 0.0045);
        this.velocityY = this.velocityY * (0.6 / m + 0.5 + this.random.nextGaussian() * 0.0045);
        this.velocityZ = this.velocityZ * (0.6 / m + 0.5 + this.random.nextGaussian() * 0.0045);
        float n = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, n) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(HOOKED_ENTITY, 0);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (HOOKED_ENTITY.equals(dataAttribute)) {
            int i = this.getSyncedData().get(HOOKED_ENTITY);
            this.hookedEntity = i > 0 ? this.world.getEntity(i - 1) : null;
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = 64.0;
        return d < e * e;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.thrower == null) {
            this.remove();
        } else {
            float f = 0.0F;
            BlockPos blockPos = new BlockPos(this);
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getMaterial() == Material.WATER) {
                f = LiquidBlock.getHeight(blockState, this.world, blockPos);
            }

            if (this.hookState == FishingBobberEntity.HookState.FLYING) {
                if (!this.world.isClient) {
                    ItemStack itemStack = this.thrower.getItemInMainHand();
                    ItemStack itemStack2 = this.thrower.getItemInOffHand();
                    boolean bl = itemStack.getItem() == Items.FISHING_ROD;
                    boolean bl2 = itemStack2.getItem() == Items.FISHING_ROD;
                    if (this.thrower.removed || !this.thrower.isAlive() || !bl && !bl2 || this.squaredDistanceTo(this.thrower) > 1024.0) {
                        this.remove();
                        return;
                    }
                }

                if (this.hookedEntity != null) {
                    this.hookState = FishingBobberEntity.HookState.HOOKED_IN_ENTITY;
                    return;
                }

                if (f > 0.0F) {
                    this.velocityX *= 0.3;
                    this.velocityY *= 0.2;
                    this.velocityZ *= 0.3;
                    this.hookState = FishingBobberEntity.HookState.BOBBING;
                    return;
                }

                if (!this.world.isClient) {
                    this.checkCollision();
                }

                if (!this.inGround && !this.onGround && !this.collidingHorizontally) {
                    this.inAirTicks++;
                } else {
                    this.inAirTicks = 0;
                    this.velocityX = 0.0;
                    this.velocityY = 0.0;
                    this.velocityZ = 0.0;
                }
            } else {
                if (this.hookState == FishingBobberEntity.HookState.HOOKED_IN_ENTITY) {
                    if (this.hookedEntity != null) {
                        if (this.hookedEntity.removed) {
                            this.hookedEntity = null;
                        } else {
                            this.x = this.hookedEntity.x;
                            double var10002 = this.hookedEntity.height;
                            this.y = this.hookedEntity.getShape().minY + var10002 * 0.8;
                            this.z = this.hookedEntity.z;
                            this.setPosition(this.x, this.y, this.z);
                        }
                    }

                    return;
                }

                if (this.hookState == FishingBobberEntity.HookState.BOBBING) {
                    this.velocityX *= 0.9;
                    this.velocityZ *= 0.9;
                    double d = this.y + this.velocityY - blockPos.getY() - f;
                    if (Math.abs(d) < 0.01) {
                        d += Math.signum(d) * 0.1;
                    }

                    this.velocityY = this.velocityY - d * this.random.nextFloat() * 0.2;
                    if (!this.world.isClient && f > 0.0F) {
                        this.catchFish(blockPos);
                    }
                }
            }

            if (blockState.getMaterial() != Material.WATER) {
                this.velocityY -= 0.03;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.updateRotation();
            double e = 0.92;
            this.velocityX *= 0.92;
            this.velocityY *= 0.92;
            this.velocityZ *= 0.92;
            this.setPosition(this.x, this.y, this.z);
        }
    }

    private void updateRotation() {
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.pitch - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.pitch - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
        this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
    }

    private void checkCollision() {
        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.rayTrace(vec3d, vec3d2, false, true, false);
        vec3d = new Vec3d(this.x, this.y, this.z);
        vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (hitResult != null) {
            vec3d2 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
        }

        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0));
        double d = 0.0;

        for (Entity entity2 : list) {
            if (this.canHitEntity(entity2) && (entity2 != this.thrower || this.inAirTicks >= 5)) {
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

        if (entity != null) {
            hitResult = new HitResult(entity);
        }

        if (hitResult != null && hitResult.type != HitResult.Type.MISS) {
            if (hitResult.type == HitResult.Type.ENTITY) {
                this.hookedEntity = hitResult.entity;
                this.setHookedEntity();
            } else {
                this.inGround = true;
            }
        }
    }

    private void setHookedEntity() {
        this.getSyncedData().set(HOOKED_ENTITY, this.hookedEntity.getNetworkId() + 1);
    }

    private void catchFish(BlockPos blockPos) {
        ServerWorld serverWorld = (ServerWorld)this.world;
        int i = 1;
        BlockPos blockPos2 = blockPos.up();
        if (this.random.nextFloat() < 0.25F && this.world.isRaining(blockPos2)) {
            i++;
        }

        if (this.random.nextFloat() < 0.5F && !this.world.hasSkyAccess(blockPos2)) {
            i--;
        }

        if (this.selfHitTimer > 0) {
            this.selfHitTimer--;
            if (this.selfHitTimer <= 0) {
                this.catchTimer = 0;
                this.fishTravelTimer = 0;
            } else {
                this.velocityY = this.velocityY - 0.2 * this.random.nextFloat() * this.random.nextFloat();
            }
        } else if (this.fishTravelTimer > 0) {
            this.fishTravelTimer -= i;
            if (this.fishTravelTimer > 0) {
                this.fishAngle = (float)(this.fishAngle + this.random.nextGaussian() * 4.0);
                float f = this.fishAngle * (float) (Math.PI / 180.0);
                float g = MathHelper.sin(f);
                float h = MathHelper.cos(f);
                double d = this.x + g * this.fishTravelTimer * 0.1F;
                double e = MathHelper.floor(this.getShape().minY) + 1.0F;
                double j = this.z + h * this.fishTravelTimer * 0.1F;
                Block block = serverWorld.getBlockState(new BlockPos(d, e - 1.0, j)).getBlock();
                if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                    if (this.random.nextFloat() < 0.15F) {
                        serverWorld.addParticle(ParticleType.WATER_BUBBLE, d, e - 0.1F, j, 1, g, 0.1, h, 0.0);
                    }

                    float k = g * 0.04F;
                    float l = h * 0.04F;
                    serverWorld.addParticle(ParticleType.WATER_WAKE, d, e, j, 0, l, 0.01, -k, 1.0);
                    serverWorld.addParticle(ParticleType.WATER_WAKE, d, e, j, 0, -l, 0.01, k, 1.0);
                }
            } else {
                this.velocityY = -0.4F * MathHelper.nextFloat(this.random, 0.6F, 1.0F);
                this.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                double m = this.getShape().minY + 0.5;
                serverWorld.addParticle(ParticleType.WATER_BUBBLE, this.x, m, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F);
                serverWorld.addParticle(ParticleType.WATER_WAKE, this.x, m, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F);
                this.selfHitTimer = MathHelper.nextInt(this.random, 20, 40);
            }
        } else if (this.catchTimer > 0) {
            this.catchTimer -= i;
            float n = 0.15F;
            if (this.catchTimer < 20) {
                n = (float)(n + (20 - this.catchTimer) * 0.05);
            } else if (this.catchTimer < 40) {
                n = (float)(n + (40 - this.catchTimer) * 0.02);
            } else if (this.catchTimer < 60) {
                n = (float)(n + (60 - this.catchTimer) * 0.01);
            }

            if (this.random.nextFloat() < n) {
                float o = MathHelper.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                float p = MathHelper.nextFloat(this.random, 25.0F, 60.0F);
                double q = this.x + MathHelper.sin(o) * p * 0.1F;
                double r = MathHelper.floor(this.getShape().minY) + 1.0F;
                double s = this.z + MathHelper.cos(o) * p * 0.1F;
                Block block2 = serverWorld.getBlockState(new BlockPos((int)q, (int)r - 1, (int)s)).getBlock();
                if (block2 == Blocks.WATER || block2 == Blocks.FLOWING_WATER) {
                    serverWorld.addParticle(ParticleType.WATER_SPLASH, q, r, s, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                }
            }

            if (this.catchTimer <= 0) {
                this.fishAngle = MathHelper.nextFloat(this.random, 0.0F, 360.0F);
                this.fishTravelTimer = MathHelper.nextInt(this.random, 20, 80);
            }
        } else {
            this.catchTimer = MathHelper.nextInt(this.random, 100, 600);
            this.catchTimer = this.catchTimer - EnchantmentHelper.getLureLevel(this.thrower) * 20 * 5;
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
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishingBobber = null;
        }
    }

    public PlayerEntity getOwner() {
        return this.thrower;
    }

    enum HookState {
        FLYING,
        HOOKED_IN_ENTITY,
        BOBBING;
    }
}


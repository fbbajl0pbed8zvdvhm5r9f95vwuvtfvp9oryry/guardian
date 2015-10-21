package net.minecraft.entity;

import java.util.Arrays;
import java.util.List;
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
import net.minecraft.item.DyeColor;
import net.minecraft.item.FishItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FishingBobberEntity extends Entity {
    private static final List<FishingLootEntry> JUNK_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Items.LEATHER_BOOTS), 10).setDamage(0.9F),
        new FishingLootEntry(new ItemStack(Items.LEATHER), 10),
        new FishingLootEntry(new ItemStack(Items.BONE), 10),
        new FishingLootEntry(new ItemStack(Items.POTION), 10),
        new FishingLootEntry(new ItemStack(Items.STRING), 5),
        new FishingLootEntry(new ItemStack(Items.FISHING_ROD), 2).setDamage(0.9F),
        new FishingLootEntry(new ItemStack(Items.BOWL), 10),
        new FishingLootEntry(new ItemStack(Items.STICK), 5),
        new FishingLootEntry(new ItemStack(Items.DYE, 10, DyeColor.BLACK.getMetadata()), 1),
        new FishingLootEntry(new ItemStack(Blocks.TRIPWIRE_HOOK), 10),
        new FishingLootEntry(new ItemStack(Items.ROTTEN_FLESH), 10)
    );
    private static final List<FishingLootEntry> TREASURE_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Blocks.LILY_PAD), 1),
        new FishingLootEntry(new ItemStack(Items.NAME_TAG), 1),
        new FishingLootEntry(new ItemStack(Items.SADDLE), 1),
        new FishingLootEntry(new ItemStack(Items.BOW), 1).setDamage(0.25F).setEnchantable(),
        new FishingLootEntry(new ItemStack(Items.FISHING_ROD), 1).setDamage(0.25F).setEnchantable(),
        new FishingLootEntry(new ItemStack(Items.BOOK), 1).setEnchantable()
    );
    private static final List<FishingLootEntry> FISH_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem.Type.COD.getId()), 60),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem.Type.SALMON.getId()), 25),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem.Type.CLOWNFISH.getId()), 2),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem.Type.PUFFERFISH.getId()), 13)
    );
    private static final DataAttribute<Integer> HOOKED_ENTITY = SyncedData.registerSerializer(FishingBobberEntity.class, DataSerializers.INTEGER);
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    private boolean inGround;
    public PlayerEntity thrower;
    private int inBlockTicks;
    private int inAirTicks;
    private int selfHitTimer;
    private int catchTimer;
    private int fishTravelTimer;
    private float fishAngle;
    public Entity hookedEntity;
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

    public static List<FishingLootEntry> getFishLoot() {
        return FISH_LOOT;
    }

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
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        float f = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * f;
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * f;
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * f;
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
        this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0 / (float) Math.PI);
        this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(e, j) * 180.0 / (float) Math.PI);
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
        this.lerpVelocityX = this.velocityX = d;
        this.lerpVelocityY = this.velocityY = e;
        this.lerpVelocityZ = this.velocityZ = f;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            int i = this.getSyncedData().get(HOOKED_ENTITY);
            if (i > 0 && this.hookedEntity == null) {
                this.hookedEntity = this.world.getEntity(i - 1);
            }
        } else {
            ItemStack itemStack = this.thrower.getItemInMainHand();
            if (this.thrower.removed
                || !this.thrower.isAlive()
                || itemStack == null
                || itemStack.getItem() != Items.FISHING_ROD
                || this.squaredDistanceTo(this.thrower) > 1024.0) {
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
                if (this.world.getBlockState(new BlockPos(this.blockX, this.blockY, this.blockZ)).getBlock() == this.inBlock) {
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
                List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
                double h = 0.0;

                for (int j = 0; j < list.size(); j++) {
                    Entity entity2 = list.get(j);
                    if (entity2.hasCollision() && (entity2 != this.thrower || this.inAirTicks >= 5)) {
                        float k = 0.3F;
                        Box box = entity2.getShape().grown(k, k, k);
                        HitResult hitResult2 = box.clip(vec3d, vec3d2);
                        if (hitResult2 != null) {
                            double l = vec3d.squaredDistanceTo(hitResult2.facePos);
                            if (l < h || h == 0.0) {
                                entity = entity2;
                                h = l;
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
                float m = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
                this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, m) * 180.0 / (float) Math.PI);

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
                float n = 0.92F;
                if (this.onGround || this.collidingHorizontally) {
                    n = 0.5F;
                }

                int o = 5;
                double p = 0.0;

                for (int q = 0; q < o; q++) {
                    Box box2 = this.getShape();
                    double r = box2.maxY - box2.minY;
                    double s = box2.minY + r * q / o;
                    double t = box2.minY + r * (q + 1) / o;
                    Box box3 = new Box(box2.minX, s, box2.minZ, box2.maxX, t, box2.maxZ);
                    if (this.world.containsLiquid(box3, Material.WATER)) {
                        p += 1.0 / o;
                    }
                }

                if (!this.world.isClient && p > 0.0) {
                    ServerWorld serverWorld = (ServerWorld)this.world;
                    int u = 1;
                    BlockPos blockPos = new BlockPos(this).up();
                    if (this.random.nextFloat() < 0.25F && this.world.isRaining(blockPos)) {
                        u = 2;
                    }

                    if (this.random.nextFloat() < 0.5F && !this.world.hasSkyAccess(blockPos)) {
                        u--;
                    }

                    if (this.selfHitTimer > 0) {
                        this.selfHitTimer--;
                        if (this.selfHitTimer <= 0) {
                            this.catchTimer = 0;
                            this.fishTravelTimer = 0;
                        }
                    } else if (this.fishTravelTimer > 0) {
                        this.fishTravelTimer -= u;
                        if (this.fishTravelTimer <= 0) {
                            this.velocityY -= 0.2F;
                            this.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float v = MathHelper.floor(this.getShape().minY);
                            serverWorld.addParticle(
                                ParticleType.WATER_BUBBLE, this.x, v + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            serverWorld.addParticle(
                                ParticleType.WATER_WAKE, this.x, v + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            this.selfHitTimer = MathHelper.nextInt(this.random, 10, 30);
                        } else {
                            this.fishAngle = (float)(this.fishAngle + this.random.nextGaussian() * 4.0);
                            float w = this.fishAngle * (float) (Math.PI / 180.0);
                            float x = MathHelper.sin(w);
                            float y = MathHelper.cos(w);
                            double z = this.x + x * this.fishTravelTimer * 0.1F;
                            double ab = MathHelper.floor(this.getShape().minY) + 1.0F;
                            double bb = this.z + y * this.fishTravelTimer * 0.1F;
                            Block block = serverWorld.getBlockState(new BlockPos((int)z, (int)ab - 1, (int)bb)).getBlock();
                            if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                                if (this.random.nextFloat() < 0.15F) {
                                    serverWorld.addParticle(ParticleType.WATER_BUBBLE, z, ab - 0.1F, bb, 1, x, 0.1, y, 0.0);
                                }

                                float cb = x * 0.04F;
                                float db = y * 0.04F;
                                serverWorld.addParticle(ParticleType.WATER_WAKE, z, ab, bb, 0, db, 0.01, -cb, 1.0);
                                serverWorld.addParticle(ParticleType.WATER_WAKE, z, ab, bb, 0, -db, 0.01, cb, 1.0);
                            }
                        }
                    } else if (this.catchTimer > 0) {
                        this.catchTimer -= u;
                        float eb = 0.15F;
                        if (this.catchTimer < 20) {
                            eb = (float)(eb + (20 - this.catchTimer) * 0.05);
                        } else if (this.catchTimer < 40) {
                            eb = (float)(eb + (40 - this.catchTimer) * 0.02);
                        } else if (this.catchTimer < 60) {
                            eb = (float)(eb + (60 - this.catchTimer) * 0.01);
                        }

                        if (this.random.nextFloat() < eb) {
                            float fb = MathHelper.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                            float gb = MathHelper.nextFloat(this.random, 25.0F, 60.0F);
                            double hb = this.x + MathHelper.sin(fb) * gb * 0.1F;
                            double ib = MathHelper.floor(this.getShape().minY) + 1.0F;
                            double jb = this.z + MathHelper.cos(fb) * gb * 0.1F;
                            Block block2 = serverWorld.getBlockState(new BlockPos((int)hb, (int)ib - 1, (int)jb)).getBlock();
                            if (block2 == Blocks.WATER || block2 == Blocks.FLOWING_WATER) {
                                serverWorld.addParticle(ParticleType.WATER_SPLASH, hb, ib, jb, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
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

                double kb = p * 2.0 - 1.0;
                this.velocityY += 0.04F * kb;
                if (p > 0.0) {
                    n = (float)(n * 0.9);
                    this.velocityY *= 0.8;
                }

                this.velocityX *= n;
                this.velocityY *= n;
                this.velocityZ *= n;
                this.setPosition(this.x, this.y, this.z);
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockX);
        nbtCompound.putInt("yTile", this.blockY);
        nbtCompound.putInt("zTile", this.blockZ);
        Identifier identifier = Block.REGISTRY.getKey(this.inBlock);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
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

        this.inGround = nbtCompound.getByte("inGround") == 1;
    }

    public int retrieve() {
        if (this.world.isClient) {
            return 0;
        }

        int i = 0;
        if (this.hookedEntity != null) {
            this.pullHookedEntity();
            this.world.doEntityEvent(this, (byte)31);
            i = this.hookedEntity instanceof ItemEntity ? 3 : 5;
        } else if (this.selfHitTimer > 0) {
            ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, this.getResult());
            double d = this.thrower.x - this.x;
            double e = this.thrower.y - this.y;
            double f = this.thrower.z - this.z;
            double g = MathHelper.sqrt(d * d + e * e + f * f);
            double h = 0.1;
            itemEntity.velocityX = d * h;
            itemEntity.velocityY = e * h + MathHelper.sqrt(g) * 0.08;
            itemEntity.velocityZ = f * h;
            this.world.addEntity(itemEntity);
            this.thrower
                .world
                .addEntity(new ExperienceOrbEntity(this.thrower.world, this.thrower.x, this.thrower.y + 0.5, this.thrower.z + 0.5, this.random.nextInt(6) + 1));
            i = 1;
        }

        if (this.inGround) {
            i = 2;
        }

        this.remove();
        this.thrower.fishingBobber = null;
        return i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 31 && this.world.isClient && this.hookedEntity instanceof PlayerEntity && ((PlayerEntity)this.hookedEntity).isLocal()) {
            this.pullHookedEntity();
        }

        super.doEvent(b);
    }

    protected void pullHookedEntity() {
        double d = this.thrower.x - this.x;
        double e = this.thrower.y - this.y;
        double f = this.thrower.z - this.z;
        double g = MathHelper.sqrt(d * d + e * e + f * f);
        double h = 0.1;
        this.hookedEntity.velocityX += d * h;
        this.hookedEntity.velocityY = this.hookedEntity.velocityY + (e * h + MathHelper.sqrt(g) * 0.08);
        this.hookedEntity.velocityZ += f * h;
    }

    private ItemStack getResult() {
        float f = this.world.random.nextFloat();
        int i = EnchantmentHelper.hasSilkTouch(this.thrower);
        int j = EnchantmentHelper.getLureLevel(this.thrower);
        float g = 0.1F - i * 0.025F - j * 0.01F;
        float h = 0.05F + i * 0.01F - j * 0.01F;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        if (f < g) {
            this.thrower.incrementStat(Stats.JUNK_FISHED);
            return WeightedPicker.pick(this.random, JUNK_LOOT).getItem(this.random);
        } else {
            f -= g;
            if (f < h) {
                this.thrower.incrementStat(Stats.TREASURE_FISHED);
                return WeightedPicker.pick(this.random, TREASURE_LOOT).getItem(this.random);
            } else {
                f -= h;
                this.thrower.incrementStat(Stats.FISH_CAUGHT);
                return WeightedPicker.pick(this.random, FISH_LOOT).getItem(this.random);
            }
        }
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishingBobber = null;
        }
    }
}


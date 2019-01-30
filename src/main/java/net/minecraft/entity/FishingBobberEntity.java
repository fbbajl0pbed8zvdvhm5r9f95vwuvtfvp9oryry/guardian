package net.minecraft.entity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;

public class FishingBobberEntity extends Entity {
    private static final DataAttribute<Integer> HOOKED_ENTITY = SyncedData.registerSerializer(FishingBobberEntity.class, DataSerializers.INTEGER);
    private boolean inGround;
    private int life;
    @Nullable
    private PlayerEntity owner;
    private int inAirTicks;
    private int selfHitTimer;
    private int catchTimer;
    private int fishTravelTimer;
    private float fishAngle;
    public Entity hookedEntity;
    private FishingBobberEntity.HookState hookState = FishingBobberEntity.HookState.FLYING;
    private int luck;
    private int lureSpeed;

    private FishingBobberEntity(World world) {
        super(EntityType.FISHING_BOBBER, world);
    }

    @Environment(EnvType.CLIENT)
    public FishingBobberEntity(World world, PlayerEntity playerEntity, double d, double e, double f) {
        this(world);
        this.setOwner(playerEntity);
        this.setPosition(d, e, f);
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
    }

    public FishingBobberEntity(World world, PlayerEntity playerEntity) {
        this(world);
        this.setOwner(playerEntity);
        this.thrown();
    }

    private void setOwner(PlayerEntity playerEntity) {
        this.ignoreCameraFrustum = true;
        this.owner = playerEntity;
        this.owner.fishingBobber = this;
    }

    public void setLureSpeed(int i) {
        this.lureSpeed = i;
    }

    public void setLuck(int i) {
        this.luck = i;
    }

    private void thrown() {
        float f = this.owner.pitch;
        float g = this.owner.yaw;
        float h = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float k = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        double d = this.owner.x - i * 0.3;
        double e = this.owner.y + this.owner.getEyeHeight();
        double l = this.owner.z - h * 0.3;
        this.setPositionAndAngles(d, e, l, g, f);
        this.velocityX = -i;
        this.velocityY = MathHelper.clamp(-(k / j), -5.0F, 5.0F);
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

    @Override
    public void tick() {
        super.tick();
        if (this.owner == null) {
            this.remove();
        } else if (this.world.isClient || !this.shouldStopFishing()) {
            if (this.inGround) {
                this.life++;
                if (this.life >= 1200) {
                    this.remove();
                    return;
                }
            }

            float f = 0.0F;
            BlockPos blockPos = new BlockPos(this);
            FluidState fluidState = this.world.getFluidState(blockPos);
            if (fluidState.is(FluidTags.WATER)) {
                f = fluidState.getHeight(this.world, blockPos);
            }

            if (this.hookState == FishingBobberEntity.HookState.FLYING) {
                if (this.hookedEntity != null) {
                    this.velocityX = 0.0;
                    this.velocityY = 0.0;
                    this.velocityZ = 0.0;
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
                            this.hookState = FishingBobberEntity.HookState.FLYING;
                        } else {
                            this.x = this.hookedEntity.x;
                            this.y = this.hookedEntity.getShape().minY + this.hookedEntity.m_94915055() * 0.8;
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

            if (!fluidState.is(FluidTags.WATER)) {
                this.velocityY -= 0.03;
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.updateRotation();
            double e = 0.92;
            this.velocityX *= 0.92;
            this.velocityY *= 0.92;
            this.velocityZ *= 0.92;
            this.setPosition(this.x, this.y, this.z);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = 64.0;
        return d < 4096.0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
    }

    private boolean shouldStopFishing() {
        ItemStack itemStack = this.owner.getItemInMainHand();
        ItemStack itemStack2 = this.owner.getItemInOffHand();
        boolean bl = itemStack.getItem() == Items.FISHING_ROD;
        boolean bl2 = itemStack2.getItem() == Items.FISHING_ROD;
        if (!this.owner.removed && this.owner.isAlive() && (bl || bl2) && !(this.squaredDistanceTo(this.owner) > 1024.0)) {
            return false;
        }

        this.remove();
        return true;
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

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = MathHelper.m_59757993(0.2F, this.lastPitch, this.pitch);
        this.yaw = MathHelper.m_59757993(0.2F, this.lastYaw, this.yaw);
    }

    private void checkCollision() {
        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this));
        vec3d = new Vec3d(this.x, this.y, this.z);
        vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (hitResult.getType() != HitResult.Type.MISS) {
            vec3d2 = hitResult.getFacePos();
        }

        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0));
        double d = 0.0;

        for (Entity entity2 : list) {
            if (this.canHitEntity(entity2) && (entity2 != this.owner || this.inAirTicks >= 5)) {
                Box box = entity2.getShape().expand(0.3F);
                Optional<Vec3d> optional = box.clip(vec3d, vec3d2);
                if (optional.isPresent()) {
                    double e = vec3d.squaredDistanceTo(optional.get());
                    if (e < d || d == 0.0) {
                        entity = entity2;
                        d = e;
                    }
                }
            }
        }

        if (entity != null) {
            hitResult = new EntityHitResult(entity);
        }

        if (hitResult.getType() != HitResult.Type.MISS) {
            if (hitResult.getType() == HitResult.Type.ENTITY) {
                this.hookedEntity = ((EntityHitResult)hitResult).getEntity();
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
                if (block == Blocks.WATER) {
                    if (this.random.nextFloat() < 0.15F) {
                        serverWorld.addParticle(ParticleTypes.BUBBLE, d, e - 0.1F, j, 1, g, 0.1, h, 0.0);
                    }

                    float k = g * 0.04F;
                    float l = h * 0.04F;
                    serverWorld.addParticle(ParticleTypes.FISHING, d, e, j, 0, l, 0.01, -k, 1.0);
                    serverWorld.addParticle(ParticleTypes.FISHING, d, e, j, 0, -l, 0.01, k, 1.0);
                }
            } else {
                this.velocityY = -0.4F * MathHelper.nextFloat(this.random, 0.6F, 1.0F);
                this.playSound(SoundEvents.ENTITY_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                double m = this.getShape().minY + 0.5;
                serverWorld.addParticle(
                    ParticleTypes.BUBBLE, this.x, m, this.z, (int)(1.0F + this.m_64705399() * 20.0F), this.m_64705399(), 0.0, this.m_64705399(), 0.2F
                );
                serverWorld.addParticle(
                    ParticleTypes.FISHING, this.x, m, this.z, (int)(1.0F + this.m_64705399() * 20.0F), this.m_64705399(), 0.0, this.m_64705399(), 0.2F
                );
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
                if (block2 == Blocks.WATER) {
                    serverWorld.addParticle(ParticleTypes.SPLASH, q, r, s, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                }
            }

            if (this.catchTimer <= 0) {
                this.fishAngle = MathHelper.nextFloat(this.random, 0.0F, 360.0F);
                this.fishTravelTimer = MathHelper.nextInt(this.random, 20, 80);
            }
        } else {
            this.catchTimer = MathHelper.nextInt(this.random, 100, 600);
            this.catchTimer = this.catchTimer - this.lureSpeed * 20 * 5;
        }
    }

    protected boolean canHitEntity(Entity entity) {
        return entity.hasCollision() || entity instanceof ItemEntity;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
    }

    public int retrieve(ItemStack itemStack) {
        if (!this.world.isClient && this.owner != null) {
            int i = 0;
            if (this.hookedEntity != null) {
                this.pullHookedEntity();
                CriterionTriggers.FISHING_ROD_HOOKED.run((ServerPlayerEntity)this.owner, itemStack, this, Collections.emptyList());
                this.world.doEntityEvent(this, (byte)31);
                i = this.hookedEntity instanceof ItemEntity ? 3 : 5;
            } else if (this.selfHitTimer > 0) {
                LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world)
                    .setParameter(LootContextParameters.POSITION, new BlockPos(this))
                    .setParameter(LootContextParameters.TOOL, itemStack)
                    .setRandom(this.random)
                    .setLuck(this.luck + this.owner.getLuck());
                LootTable lootTable = this.world.getServer().getLootTables().get(BuiltInLootTables.FISHING_GAMEPLAY);
                List<ItemStack> list = lootTable.m_91464349(builder.build(C_70034155.f_13568358));
                CriterionTriggers.FISHING_ROD_HOOKED.run((ServerPlayerEntity)this.owner, itemStack, this, list);

                for (ItemStack itemStack2 : list) {
                    ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, itemStack2);
                    double d = this.owner.x - this.x;
                    double e = this.owner.y - this.y;
                    double f = this.owner.z - this.z;
                    double g = MathHelper.sqrt(d * d + e * e + f * f);
                    double h = 0.1;
                    itemEntity.velocityX = d * 0.1;
                    itemEntity.velocityY = e * 0.1 + MathHelper.sqrt(g) * 0.08;
                    itemEntity.velocityZ = f * 0.1;
                    this.world.addEntity(itemEntity);
                    this.owner
                        .world
                        .addEntity(new ExperienceOrbEntity(this.owner.world, this.owner.x, this.owner.y + 0.5, this.owner.z + 0.5, this.random.nextInt(6) + 1));
                    if (itemStack2.getItem().is(ItemTags.FISHES)) {
                        this.owner.incrementStat(Stats.FISH_CAUGHT, 1);
                    }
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
        if (this.owner != null) {
            double d = this.owner.x - this.x;
            double e = this.owner.y - this.y;
            double f = this.owner.z - this.z;
            double g = 0.1;
            this.hookedEntity.velocityX += d * 0.1;
            this.hookedEntity.velocityY += e * 0.1;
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
        if (this.owner != null) {
            this.owner.fishingBobber = null;
        }
    }

    @Nullable
    public PlayerEntity getOwner() {
        return this.owner;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public Packet<?> m_00781305() {
        Entity entity = this.getOwner();
        return new AddEntityS2CPacket(this, entity == null ? this.getNetworkId() : entity.getNetworkId());
    }

    enum HookState {
        FLYING,
        HOOKED_IN_ENTITY,
        BOBBING;
    }
}


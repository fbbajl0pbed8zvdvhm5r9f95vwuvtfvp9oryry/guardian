package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BoatEntity extends Entity {
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_TICKS = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_SIDE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float> DAMAGE_WOBBLE_STRENGTH = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT);
    private boolean empty = true;
    private double speedBoost = 0.07;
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

    public BoatEntity(World world) {
        super(world);
        this.blocksBuilding = true;
        this.setSize(1.5F, 0.6F);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(DAMAGE_WOBBLE_TICKS, 0);
        this.syncedData.register(DAMAGE_WOBBLE_SIDE, 1);
        this.syncedData.register(DAMAGE_WOBBLE_STRENGTH, 0.0F);
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.getShape();
    }

    @Override
    public Box getCollisionShape() {
        return this.getShape();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public BoatEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
    }

    @Override
    public double getMountHeight() {
        return -0.3;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!this.world.isClient && !this.removed) {
            if (this.rider != null && this.rider == damageSource.getAttacker() && damageSource instanceof ProjectileDamageSource) {
                return false;
            }

            this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
            this.setDamagedTimer(10);
            this.setDamage(this.getDamage() + f * 10.0F);
            this.markDamaged();
            boolean bl = damageSource.getAttacker() instanceof PlayerEntity && ((PlayerEntity)damageSource.getAttacker()).abilities.creativeMode;
            if (bl || this.getDamage() > 40.0F) {
                if (this.rider != null) {
                    this.rider.startRiding(this);
                }

                if (!bl && this.world.getGameRules().getBoolean("doEntityDrops")) {
                    this.dropItem(Items.BOAT, 1, 0.0F);
                }

                this.remove();
            }

            return true;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() * 11.0F);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public Direction getMovementDirection() {
        return this.getHorizontalFacing().clockwiseY();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        if (bl && this.rider != null) {
            this.lastX = this.x = d;
            this.lastY = this.y = e;
            this.lastZ = this.z = f;
            this.yaw = g;
            this.pitch = h;
            this.lerpSteps = 0;
            this.setPosition(d, e, f);
            this.velocityX = this.lerpVelocityX = 0.0;
            this.velocityY = this.lerpVelocityY = 0.0;
            this.velocityZ = this.lerpVelocityZ = 0.0;
        } else {
            if (this.empty) {
                this.lerpSteps = i + 5;
            } else {
                double j = d - this.x;
                double k = e - this.y;
                double l = f - this.z;
                double m = j * j + k * k + l * l;
                if (!(m > 1.0)) {
                    return;
                }

                this.lerpSteps = 3;
            }

            this.lerpX = d;
            this.lerpY = e;
            this.lerpZ = f;
            this.lerpYaw = g;
            this.lerpPitch = h;
            this.velocityX = this.lerpVelocityX;
            this.velocityY = this.lerpVelocityY;
            this.velocityZ = this.lerpVelocityZ;
        }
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
        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        int i = 5;
        double d = 0.0;

        for (int j = 0; j < i; j++) {
            Box box = this.getShape();
            double e = box.minY + (box.maxY - box.minY) * (j + 0) / i - 0.125;
            double f = box.minY + (box.maxY - box.minY) * (j + 1) / i - 0.125;
            Box box2 = new Box(box.minX, e, box.minZ, box.maxX, f, box.maxZ);
            if (this.world.containsLiquid(box2, Material.WATER)) {
                d += 1.0 / i;
            }
        }

        double g = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (g > 0.2975) {
            double h = Math.cos(this.yaw * Math.PI / 180.0);
            double k = Math.sin(this.yaw * Math.PI / 180.0);

            for (int l = 0; l < 1.0 + g * 60.0; l++) {
                double m = this.random.nextFloat() * 2.0F - 1.0F;
                double n = (this.random.nextInt(2) * 2 - 1) * 0.7;
                if (this.random.nextBoolean()) {
                    double o = this.x - h * m * 0.8 + k * n;
                    double p = this.z - k * m * 0.8 - h * n;
                    this.world.addParticle(ParticleType.WATER_SPLASH, o, this.y - 0.125, p, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double q = this.x + h + k * m * 0.7;
                    double r = this.z + k - h * m * 0.7;
                    this.world.addParticle(ParticleType.WATER_SPLASH, q, this.y - 0.125, r, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }

        if (this.world.isClient && this.empty) {
            if (this.lerpSteps > 0) {
                double s = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double t = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double u = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double v = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + v / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(s, t, u);
                this.setRotation(this.yaw, this.pitch);
            } else {
                double w = this.x + this.velocityX;
                double x = this.y + this.velocityY;
                double y = this.z + this.velocityZ;
                this.setPosition(w, x, y);
                if (this.onGround) {
                    this.velocityX *= 0.5;
                    this.velocityY *= 0.5;
                    this.velocityZ *= 0.5;
                }

                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            }
        } else {
            if (d < 1.0) {
                double z = d * 2.0 - 1.0;
                this.velocityY += 0.04F * z;
            } else {
                if (this.velocityY < 0.0) {
                    this.velocityY /= 2.0;
                }

                this.velocityY += 0.007F;
            }

            if (this.rider instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)this.rider;
                float ab = this.rider.yaw + -livingEntity.sidewaysSpeed * 90.0F;
                this.velocityX = this.velocityX + -Math.sin(ab * (float) Math.PI / 180.0F) * this.speedBoost * livingEntity.forwardSpeed * 0.05F;
                this.velocityZ = this.velocityZ + Math.cos(ab * (float) Math.PI / 180.0F) * this.speedBoost * livingEntity.forwardSpeed * 0.05F;
            }

            double bb = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (bb > 0.35) {
                double cb = 0.35 / bb;
                this.velocityX *= cb;
                this.velocityZ *= cb;
                bb = 0.35;
            }

            if (bb > g && this.speedBoost < 0.35) {
                this.speedBoost = this.speedBoost + (0.35 - this.speedBoost) / 35.0;
                if (this.speedBoost > 0.35) {
                    this.speedBoost = 0.35;
                }
            } else {
                this.speedBoost = this.speedBoost - (this.speedBoost - 0.07) / 35.0;
                if (this.speedBoost < 0.07) {
                    this.speedBoost = 0.07;
                }
            }

            for (int db = 0; db < 4; db++) {
                int eb = MathHelper.floor(this.x + (db % 2 - 0.5) * 0.8);
                int fb = MathHelper.floor(this.z + (db / 2 - 0.5) * 0.8);

                for (int gb = 0; gb < 2; gb++) {
                    int hb = MathHelper.floor(this.y) + gb;
                    BlockPos blockPos = new BlockPos(eb, hb, fb);
                    Block block = this.world.getBlockState(blockPos).getBlock();
                    if (block == Blocks.SNOW_LAYER) {
                        this.world.removeBlock(blockPos);
                        this.collidingHorizontally = false;
                    } else if (block == Blocks.LILY_PAD) {
                        this.world.breakBlock(blockPos, true);
                        this.collidingHorizontally = false;
                    }
                }
            }

            if (this.onGround) {
                this.velocityX *= 0.5;
                this.velocityY *= 0.5;
                this.velocityZ *= 0.5;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.collidingHorizontally || !(g > 0.2975)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isClient && !this.removed) {
                this.remove();
                if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                    for (int ib = 0; ib < 3; ib++) {
                        this.dropItem(Item.byBlock(Blocks.PLANKS), 1, 0.0F);
                    }

                    for (int jb = 0; jb < 2; jb++) {
                        this.dropItem(Items.STICK, 1, 0.0F);
                    }
                }
            }

            this.pitch = 0.0F;
            double kb = this.yaw;
            double lb = this.lastX - this.x;
            double mb = this.lastZ - this.z;
            if (lb * lb + mb * mb > 0.001) {
                kb = (float)(MathHelper.fastAtan2(mb, lb) * 180.0 / Math.PI);
            }

            double nb = MathHelper.wrapDegrees(kb - this.yaw);
            if (nb > 20.0) {
                nb = 20.0;
            }

            if (nb < -20.0) {
                nb = -20.0;
            }

            this.yaw = (float)(this.yaw + nb);
            this.setRotation(this.yaw, this.pitch);
            if (!this.world.isClient) {
                List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F));
                if (list != null && !list.isEmpty()) {
                    for (int ob = 0; ob < list.size(); ob++) {
                        Entity entity = list.get(ob);
                        if (entity != this.rider && entity.isPushable() && entity instanceof BoatEntity) {
                            entity.push(this);
                        }
                    }
                }

                if (this.rider != null && this.rider.removed) {
                    this.rider = null;
                }
            }
        }
    }

    @Override
    public void updateRiderPositon() {
        if (this.rider != null) {
            double d = Math.cos(this.yaw * Math.PI / 180.0) * 0.4;
            double e = Math.sin(this.yaw * Math.PI / 180.0) * 0.4;
            this.rider.setPosition(this.x + d, this.y + this.getMountHeight() + this.rider.getRideHeight(), this.z + e);
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != playerEntity) {
            return true;
        }

        if (!this.world.isClient) {
            playerEntity.startRiding(this);
        }

        return true;
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        if (bl) {
            if (this.fallDistance > 3.0F) {
                this.takeFallDamage(this.fallDistance, 1.0F);
                if (!this.world.isClient && !this.removed) {
                    this.remove();
                    if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                        for (int i = 0; i < 3; i++) {
                            this.dropItem(Item.byBlock(Blocks.PLANKS), 1, 0.0F);
                        }

                        for (int j = 0; j < 2; j++) {
                            this.dropItem(Items.STICK, 1, 0.0F);
                        }
                    }
                }

                this.fallDistance = 0.0F;
            }
        } else if (this.world.getBlockState(new BlockPos(this).down()).getMaterial() != Material.WATER && d < 0.0) {
            this.fallDistance = (float)(this.fallDistance - d);
        }
    }

    public void setDamage(float f) {
        this.syncedData.set(DAMAGE_WOBBLE_STRENGTH, f);
    }

    public float getDamage() {
        return this.syncedData.get(DAMAGE_WOBBLE_STRENGTH);
    }

    public void setDamagedTimer(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_TICKS, i);
    }

    public int getDamagedTimer() {
        return this.syncedData.get(DAMAGE_WOBBLE_TICKS);
    }

    public void setDamagedSwingDirection(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_SIDE, i);
    }

    public int getDamagedSwingDirection() {
        return this.syncedData.get(DAMAGE_WOBBLE_SIDE);
    }

    @Environment(EnvType.CLIENT)
    public void setEmpty(boolean bl) {
        this.empty = bl;
    }
}


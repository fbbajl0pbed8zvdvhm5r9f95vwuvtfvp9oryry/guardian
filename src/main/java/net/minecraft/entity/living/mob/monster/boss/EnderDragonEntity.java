package net.minecraft.entity.living.mob.monster.boss;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.pathing.BinaryHeap;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.boss.dragon.EnderDragonPhase;
import net.minecraft.entity.living.mob.monster.boss.dragon.EnderDragonPhaseInstance;
import net.minecraft.entity.living.mob.monster.boss.dragon.EnderDragonPhaseManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;
import net.minecraft.world.gen.feature.EndExitPortalFeature;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnderDragonEntity extends MobEntity implements EnderDragon, Monster {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final DataAttribute<Integer> PHASE_TYPE = SyncedData.registerSerializer(EnderDragonEntity.class, DataSerializers.INTEGER);
    public double[][] circularSegmentBuffer = new double[64][3];
    public int latestSegment = -1;
    public EnderDragonPart[] parts;
    public EnderDragonPart head;
    public EnderDragonPart neck;
    public EnderDragonPart body;
    public EnderDragonPart tailBase;
    public EnderDragonPart tailMiddle;
    public EnderDragonPart tailEnd;
    public EnderDragonPart rightWing;
    public EnderDragonPart leftWing;
    public float lastWingPosition;
    public float wingPosition;
    public boolean restrictMovement;
    public int ticksSinceDeath;
    public EnderCrystalEntity connectedCrystal;
    private final DragonFight fight;
    private final EnderDragonPhaseManager phaseManager;
    private int ticksUntilNextGrowl = 200;
    private int damageDuringSitting;
    private final PathNode[] pathNodes = new PathNode[24];
    private final int[] pathNodeConnections = new int[24];
    private final BinaryHeap pathHeap = new BinaryHeap();

    public EnderDragonEntity(World world) {
        super(EntityType.ENDER_DRAGON, world);
        this.head = new EnderDragonPart(this, "head", 6.0F, 6.0F);
        this.neck = new EnderDragonPart(this, "neck", 6.0F, 6.0F);
        this.body = new EnderDragonPart(this, "body", 8.0F, 8.0F);
        this.tailBase = new EnderDragonPart(this, "tail", 4.0F, 4.0F);
        this.tailMiddle = new EnderDragonPart(this, "tail", 4.0F, 4.0F);
        this.tailEnd = new EnderDragonPart(this, "tail", 4.0F, 4.0F);
        this.rightWing = new EnderDragonPart(this, "wing", 4.0F, 4.0F);
        this.leftWing = new EnderDragonPart(this, "wing", 4.0F, 4.0F);
        this.parts = new EnderDragonPart[]{this.head, this.neck, this.body, this.tailBase, this.tailMiddle, this.tailEnd, this.rightWing, this.leftWing};
        this.setHealth(this.getMaxHealth());
        this.setSize(16.0F, 8.0F);
        this.noClip = true;
        this.immuneToFire = true;
        this.ticksUntilNextGrowl = 100;
        this.ignoreCameraFrustum = true;
        if (!world.isClient && world.dimension instanceof TheEndDimension) {
            this.fight = ((TheEndDimension)world.dimension).getDragonFight();
        } else {
            this.fight = null;
        }

        this.phaseManager = new EnderDragonPhaseManager(this);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(200.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(PHASE_TYPE, EnderDragonPhase.HOVER.getId());
    }

    public double[] getSegmentProperties(int i, float f) {
        if (this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        f = 1.0F - f;
        int j = this.latestSegment - i & 63;
        int k = this.latestSegment - i - 1 & 63;
        double[] ds = new double[3];
        double d = this.circularSegmentBuffer[j][0];
        double e = MathHelper.wrapDegrees(this.circularSegmentBuffer[k][0] - d);
        ds[0] = d + e * f;
        d = this.circularSegmentBuffer[j][1];
        e = this.circularSegmentBuffer[k][1] - d;
        ds[1] = d + e * f;
        ds[2] = this.circularSegmentBuffer[j][2] + (this.circularSegmentBuffer[k][2] - this.circularSegmentBuffer[j][2]) * f;
        return ds;
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            this.setHealth(this.getHealth());
            if (!this.isSilent()) {
                float f = MathHelper.cos(this.wingPosition * (float) (Math.PI * 2));
                float g = MathHelper.cos(this.lastWingPosition * (float) (Math.PI * 2));
                if (g <= -0.3F && f >= -0.3F) {
                    this.world
                        .playSound(
                            this.x,
                            this.y,
                            this.z,
                            SoundEvents.ENTITY_ENDERDRAGON_FLAP,
                            this.getSoundCategory(),
                            5.0F,
                            0.8F + this.random.nextFloat() * 0.3F,
                            false
                        );
                }

                if (!this.phaseManager.getCurrentPhase().isSitting() && --this.ticksUntilNextGrowl < 0) {
                    this.world
                        .playSound(
                            this.x,
                            this.y,
                            this.z,
                            SoundEvents.ENTITY_ENDERDRAGON_GROWL,
                            this.getSoundCategory(),
                            2.5F,
                            0.8F + this.random.nextFloat() * 0.3F,
                            false
                        );
                    this.ticksUntilNextGrowl = 200 + this.random.nextInt(200);
                }
            }
        }

        this.lastWingPosition = this.wingPosition;
        if (this.getHealth() <= 0.0F) {
            float h = (this.random.nextFloat() - 0.5F) * 8.0F;
            float i = (this.random.nextFloat() - 0.5F) * 4.0F;
            float j = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x + h, this.y + 2.0 + i, this.z + j, 0.0, 0.0, 0.0);
        } else {
            this.tickEndCrystalInteraction();
            float k = 0.2F / (MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 10.0F + 1.0F);
            k *= (float)Math.pow(2.0, this.velocityY);
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.wingPosition += 0.1F;
            } else if (this.restrictMovement) {
                this.wingPosition += k * 0.5F;
            } else {
                this.wingPosition += k;
            }

            this.yaw = MathHelper.wrapDegrees(this.yaw);
            if (this.isNoAi()) {
                this.wingPosition = 0.5F;
            } else {
                if (this.latestSegment < 0) {
                    for (int l = 0; l < this.circularSegmentBuffer.length; l++) {
                        this.circularSegmentBuffer[l][0] = this.yaw;
                        this.circularSegmentBuffer[l][1] = this.y;
                    }
                }

                if (++this.latestSegment == this.circularSegmentBuffer.length) {
                    this.latestSegment = 0;
                }

                this.circularSegmentBuffer[this.latestSegment][0] = this.yaw;
                this.circularSegmentBuffer[this.latestSegment][1] = this.y;
                if (this.world.isClient) {
                    if (this.lerpSteps > 0) {
                        double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
                        double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
                        double m = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                        double n = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                        this.yaw = (float)(this.yaw + n / this.lerpSteps);
                        this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                        this.lerpSteps--;
                        this.setPosition(d, e, m);
                        this.setRotation(this.yaw, this.pitch);
                    }

                    this.phaseManager.getCurrentPhase().clientTick();
                } else {
                    EnderDragonPhaseInstance enderDragonPhaseInstance = this.phaseManager.getCurrentPhase();
                    enderDragonPhaseInstance.serverTick();
                    if (this.phaseManager.getCurrentPhase() != enderDragonPhaseInstance) {
                        enderDragonPhaseInstance = this.phaseManager.getCurrentPhase();
                        enderDragonPhaseInstance.serverTick();
                    }

                    Vec3d vec3d = enderDragonPhaseInstance.getTarget();
                    if (vec3d != null) {
                        double o = vec3d.x - this.x;
                        double p = vec3d.y - this.y;
                        double q = vec3d.z - this.z;
                        double r = o * o + p * p + q * q;
                        float s = enderDragonPhaseInstance.getFlightSpeed();
                        p = MathHelper.clamp(p / MathHelper.sqrt(o * o + q * q), -s, s);
                        this.velocityY += p * 0.1F;
                        this.yaw = MathHelper.wrapDegrees(this.yaw);
                        double t = MathHelper.clamp(
                            MathHelper.wrapDegrees(180.0 - MathHelper.fastAtan2(o, q) * 180.0F / (float)Math.PI - this.yaw), -50.0, 50.0
                        );
                        Vec3d vec3d2 = new Vec3d(vec3d.x - this.x, vec3d.y - this.y, vec3d.z - this.z).normalize();
                        Vec3d vec3d3 = new Vec3d(
                                MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)), this.velocityY, -MathHelper.cos(this.yaw * (float) (Math.PI / 180.0))
                            )
                            .normalize();
                        float u = Math.max(((float)vec3d3.dot(vec3d2) + 0.5F) / 1.5F, 0.0F);
                        this.rotationSpeed *= 0.8F;
                        this.rotationSpeed = (float)(this.rotationSpeed + t * enderDragonPhaseInstance.getTurningSpeed());
                        this.yaw = this.yaw + this.rotationSpeed * 0.1F;
                        float v = (float)(2.0 / (r + 1.0));
                        float w = 0.06F;
                        this.updateVelocity(0.0F, 0.0F, -1.0F, 0.06F * (u * v + (1.0F - v)));
                        if (this.restrictMovement) {
                            this.move(MoverType.SELF, this.velocityX * 0.8F, this.velocityY * 0.8F, this.velocityZ * 0.8F);
                        } else {
                            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
                        }

                        Vec3d vec3d4 = new Vec3d(this.velocityX, this.velocityY, this.velocityZ).normalize();
                        float x = ((float)vec3d4.dot(vec3d3) + 1.0F) / 2.0F;
                        x = 0.8F + 0.15F * x;
                        this.velocityX *= x;
                        this.velocityZ *= x;
                        this.velocityY *= 0.91F;
                    }
                }

                this.bodyYaw = this.yaw;
                this.head.width = 1.0F;
                this.head.height = 1.0F;
                this.neck.width = 3.0F;
                this.neck.height = 3.0F;
                this.tailBase.width = 2.0F;
                this.tailBase.height = 2.0F;
                this.tailMiddle.width = 2.0F;
                this.tailMiddle.height = 2.0F;
                this.tailEnd.width = 2.0F;
                this.tailEnd.height = 2.0F;
                this.body.height = 3.0F;
                this.body.width = 5.0F;
                this.rightWing.height = 2.0F;
                this.rightWing.width = 4.0F;
                this.leftWing.height = 3.0F;
                this.leftWing.width = 4.0F;
                Vec3d[] vec3ds = new Vec3d[this.parts.length];

                for (int y = 0; y < this.parts.length; y++) {
                    vec3ds[y] = new Vec3d(this.parts[y].x, this.parts[y].y, this.parts[y].z);
                }

                float z = (float)(this.getSegmentProperties(5, 1.0F)[1] - this.getSegmentProperties(10, 1.0F)[1]) * 10.0F * (float) (Math.PI / 180.0);
                float ab = MathHelper.cos(z);
                float bb = MathHelper.sin(z);
                float cb = this.yaw * (float) (Math.PI / 180.0);
                float db = MathHelper.sin(cb);
                float eb = MathHelper.cos(cb);
                this.body.tick();
                this.body.setPositionAndAngles(this.x + db * 0.5F, this.y, this.z - eb * 0.5F, 0.0F, 0.0F);
                this.rightWing.tick();
                this.rightWing.setPositionAndAngles(this.x + eb * 4.5F, this.y + 2.0, this.z + db * 4.5F, 0.0F, 0.0F);
                this.leftWing.tick();
                this.leftWing.setPositionAndAngles(this.x - eb * 4.5F, this.y + 2.0, this.z - db * 4.5F, 0.0F, 0.0F);
                if (!this.world.isClient && this.damagedTimer == 0) {
                    this.flingMobs(this.world.getEntities(this, this.rightWing.getShape().grown(4.0, 2.0, 4.0).moved(0.0, -2.0, 0.0)));
                    this.flingMobs(this.world.getEntities(this, this.leftWing.getShape().grown(4.0, 2.0, 4.0).moved(0.0, -2.0, 0.0)));
                    this.damageMobs(this.world.getEntities(this, this.head.getShape().expand(1.0)));
                    this.damageMobs(this.world.getEntities(this, this.neck.getShape().expand(1.0)));
                }

                double[] ds = this.getSegmentProperties(5, 1.0F);
                float fb = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0) - this.rotationSpeed * 0.01F);
                float gb = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0) - this.rotationSpeed * 0.01F);
                this.head.tick();
                this.neck.tick();
                float hb = this.getHeadY(1.0F);
                this.head.setPositionAndAngles(this.x + fb * 6.5F * ab, this.y + hb + bb * 6.5F, this.z - gb * 6.5F * ab, 0.0F, 0.0F);
                this.neck.setPositionAndAngles(this.x + fb * 5.5F * ab, this.y + hb + bb * 5.5F, this.z - gb * 5.5F * ab, 0.0F, 0.0F);

                for (int ib = 0; ib < 3; ib++) {
                    EnderDragonPart enderDragonPart = null;
                    if (ib == 0) {
                        enderDragonPart = this.tailBase;
                    }

                    if (ib == 1) {
                        enderDragonPart = this.tailMiddle;
                    }

                    if (ib == 2) {
                        enderDragonPart = this.tailEnd;
                    }

                    double[] es = this.getSegmentProperties(12 + ib * 2, 1.0F);
                    float jb = this.yaw * (float) (Math.PI / 180.0) + this.wrapAngle(es[0] - ds[0]) * (float) (Math.PI / 180.0);
                    float kb = MathHelper.sin(jb);
                    float lb = MathHelper.cos(jb);
                    float mb = 1.5F;
                    float nb = (ib + 1) * 2.0F;
                    enderDragonPart.tick();
                    enderDragonPart.setPositionAndAngles(
                        this.x - (db * 1.5F + kb * nb) * ab, this.y + (es[1] - ds[1]) - (nb + 1.5F) * bb + 1.5, this.z + (eb * 1.5F + lb * nb) * ab, 0.0F, 0.0F
                    );
                }

                if (!this.world.isClient) {
                    this.restrictMovement = this.destroyBlocks(this.head.getShape())
                        | this.destroyBlocks(this.neck.getShape())
                        | this.destroyBlocks(this.body.getShape());
                    if (this.fight != null) {
                        this.fight.updateBossEvent(this);
                    }
                }

                for (int ob = 0; ob < this.parts.length; ob++) {
                    this.parts[ob].lastX = vec3ds[ob].x;
                    this.parts[ob].lastY = vec3ds[ob].y;
                    this.parts[ob].lastZ = vec3ds[ob].z;
                }
            }
        }
    }

    private float getHeadY(float f) {
        double d;
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            d = -1.0;
        } else {
            double[] ds = this.getSegmentProperties(5, 1.0F);
            double[] es = this.getSegmentProperties(0, 1.0F);
            d = ds[1] - es[1];
        }

        return (float)d;
    }

    private void tickEndCrystalInteraction() {
        if (this.connectedCrystal != null) {
            if (this.connectedCrystal.removed) {
                this.connectedCrystal = null;
            } else if (this.ticks % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0F);
            }
        }

        if (this.random.nextInt(10) == 0) {
            List<EnderCrystalEntity> list = this.world.getEntitiesOfType(EnderCrystalEntity.class, this.getShape().expand(32.0));
            EnderCrystalEntity enderCrystalEntity = null;
            double d = Double.MAX_VALUE;

            for (EnderCrystalEntity enderCrystalEntity2 : list) {
                double e = enderCrystalEntity2.squaredDistanceTo(this);
                if (e < d) {
                    d = e;
                    enderCrystalEntity = enderCrystalEntity2;
                }
            }

            this.connectedCrystal = enderCrystalEntity;
        }
    }

    private void flingMobs(List<Entity> list) {
        double d = (this.body.getShape().minX + this.body.getShape().maxX) / 2.0;
        double e = (this.body.getShape().minZ + this.body.getShape().maxZ) / 2.0;

        for (Entity entity : list) {
            if (entity instanceof LivingEntity) {
                double f = entity.x - d;
                double g = entity.z - e;
                double h = f * f + g * g;
                entity.addVelocity(f / h * 4.0, 0.2F, g / h * 4.0);
                if (!this.phaseManager.getCurrentPhase().isSitting() && ((LivingEntity)entity).getLastAttackedTime() < entity.ticks - 2) {
                    entity.takeDamage(DamageSource.mob(this), 5.0F);
                    this.damageEntity(this, entity);
                }
            }
        }
    }

    private void damageMobs(List<Entity> list) {
        for (int i = 0; i < list.size(); i++) {
            Entity entity = list.get(i);
            if (entity instanceof LivingEntity) {
                entity.takeDamage(DamageSource.mob(this), 10.0F);
                this.damageEntity(this, entity);
            }
        }
    }

    private float wrapAngle(double d) {
        return (float)MathHelper.wrapDegrees(d);
    }

    private boolean destroyBlocks(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.minY);
        int k = MathHelper.floor(box.minZ);
        int l = MathHelper.floor(box.maxX);
        int m = MathHelper.floor(box.maxY);
        int n = MathHelper.floor(box.maxZ);
        boolean bl = false;
        boolean bl2 = false;

        for (int o = i; o <= l; o++) {
            for (int p = j; p <= m; p++) {
                for (int q = k; q <= n; q++) {
                    BlockPos blockPos = new BlockPos(o, p, q);
                    BlockState blockState = this.world.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    if (!blockState.isAir() && blockState.getMaterial() != Material.FIRE) {
                        if (!this.world.getGameRules().getBoolean("mobGriefing")) {
                            bl = true;
                        } else if (block == Blocks.BARRIER
                            || block == Blocks.OBSIDIAN
                            || block == Blocks.END_STONE
                            || block == Blocks.BEDROCK
                            || block == Blocks.END_PORTAL
                            || block == Blocks.END_PORTAL_FRAME) {
                            bl = true;
                        } else if (block != Blocks.COMMAND_BLOCK
                            && block != Blocks.REPEATING_COMMAND_BLOCK
                            && block != Blocks.CHAIN_COMMAND_BLOCK
                            && block != Blocks.IRON_BARS
                            && block != Blocks.END_GATEWAY) {
                            bl2 = this.world.refreshFluidState(blockPos) || bl2;
                        } else {
                            bl = true;
                        }
                    }
                }
            }
        }

        if (bl2) {
            double d = box.minX + (box.maxX - box.minX) * this.random.nextFloat();
            double e = box.minY + (box.maxY - box.minY) * this.random.nextFloat();
            double f = box.minZ + (box.maxZ - box.minZ) * this.random.nextFloat();
            this.world.addParticle(ParticleTypes.EXPLOSION, d, e, f, 0.0, 0.0, 0.0);
        }

        return bl;
    }

    @Override
    public boolean takeDamage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f) {
        f = this.phaseManager.getCurrentPhase().damage(enderDragonPart, damageSource, f);
        if (enderDragonPart != this.head) {
            f = f / 4.0F + Math.min(f, 1.0F);
        }

        if (f < 0.01F) {
            return false;
        }

        if (damageSource.getAttacker() instanceof PlayerEntity || damageSource.isExplosive()) {
            float g = this.getHealth();
            this.damageDragon(damageSource, f);
            if (this.getHealth() <= 0.0F && !this.phaseManager.getCurrentPhase().isSitting()) {
                this.setHealth(1.0F);
                this.phaseManager.setPhase(EnderDragonPhase.DYING);
            }

            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.damageDuringSitting = (int)(this.damageDuringSitting + (g - this.getHealth()));
                if (this.damageDuringSitting > 0.25F * this.getMaxHealth()) {
                    this.damageDuringSitting = 0;
                    this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
                }
            }
        }

        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (damageSource instanceof EntityDamageSource && ((EntityDamageSource)damageSource).hasThorns()) {
            this.takeDamage(this.body, damageSource, f);
        }

        return false;
    }

    protected boolean damageDragon(DamageSource damageSource, float f) {
        return super.takeDamage(damageSource, f);
    }

    @Override
    public void discard() {
        this.remove();
        if (this.fight != null) {
            this.fight.updateBossEvent(this);
            this.fight.onDragonKilled(this);
        }
    }

    @Override
    protected void tickPostDeath() {
        if (this.fight != null) {
            this.fight.updateBossEvent(this);
        }

        this.ticksSinceDeath++;
        if (this.ticksSinceDeath >= 180 && this.ticksSinceDeath <= 200) {
            float f = (this.random.nextFloat() - 0.5F) * 8.0F;
            float g = (this.random.nextFloat() - 0.5F) * 4.0F;
            float h = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.x + f, this.y + 2.0 + g, this.z + h, 0.0, 0.0, 0.0);
        }

        boolean bl = this.world.getGameRules().getBoolean("doMobLoot");
        int i = 500;
        if (this.fight != null && !this.fight.wasPreviouslyKilled()) {
            i = 12000;
        }

        if (!this.world.isClient) {
            if (this.ticksSinceDeath > 150 && this.ticksSinceDeath % 5 == 0 && bl) {
                this.spawnXPOrb(MathHelper.floor(i * 0.08F));
            }

            if (this.ticksSinceDeath == 1) {
                this.world.doGlobalEvent(1028, new BlockPos(this), 0);
            }
        }

        this.move(MoverType.SELF, 0.0, 0.1F, 0.0);
        this.yaw += 20.0F;
        this.bodyYaw = this.yaw;
        if (this.ticksSinceDeath == 200 && !this.world.isClient) {
            if (bl) {
                this.spawnXPOrb(MathHelper.floor(i * 0.2F));
            }

            if (this.fight != null) {
                this.fight.onDragonKilled(this);
            }

            this.remove();
        }
    }

    private void spawnXPOrb(int i) {
        while (i > 0) {
            int j = ExperienceOrbEntity.roundSize(i);
            i -= j;
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
        }
    }

    public int getNearestPathNodeIndex() {
        if (this.pathNodes[0] == null) {
            for (int i = 0; i < 24; i++) {
                int j = 5;
                int k = i;
                int l;
                int m;
                if (i < 12) {
                    l = (int)(60.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * k)));
                    m = (int)(60.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * k)));
                } else if (i < 20) {
                    k -= 12;
                    l = (int)(40.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * k)));
                    m = (int)(40.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * k)));
                    j += 10;
                } else {
                    k -= 20;
                    l = (int)(20.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * k)));
                    m = (int)(20.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * k)));
                }

                int r = Math.max(this.world.getSeaLevel() + 10, this.world.getSurfaceHeight(new BlockPos(l, 0, m)).getY() + j);
                this.pathNodes[i] = new PathNode(l, r, m);
            }

            this.pathNodeConnections[0] = 6146;
            this.pathNodeConnections[1] = 8197;
            this.pathNodeConnections[2] = 8202;
            this.pathNodeConnections[3] = 16404;
            this.pathNodeConnections[4] = 32808;
            this.pathNodeConnections[5] = 32848;
            this.pathNodeConnections[6] = 65696;
            this.pathNodeConnections[7] = 131392;
            this.pathNodeConnections[8] = 131712;
            this.pathNodeConnections[9] = 263424;
            this.pathNodeConnections[10] = 526848;
            this.pathNodeConnections[11] = 525313;
            this.pathNodeConnections[12] = 1581057;
            this.pathNodeConnections[13] = 3166214;
            this.pathNodeConnections[14] = 2138120;
            this.pathNodeConnections[15] = 6373424;
            this.pathNodeConnections[16] = 4358208;
            this.pathNodeConnections[17] = 12910976;
            this.pathNodeConnections[18] = 9044480;
            this.pathNodeConnections[19] = 9706496;
            this.pathNodeConnections[20] = 15216640;
            this.pathNodeConnections[21] = 13688832;
            this.pathNodeConnections[22] = 11763712;
            this.pathNodeConnections[23] = 8257536;
        }

        return this.getNearestPathNodeIndex(this.x, this.y, this.z);
    }

    public int getNearestPathNodeIndex(double d, double e, double f) {
        float g = 10000.0F;
        int i = 0;
        PathNode pathNode = new PathNode(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        int j = 0;
        if (this.fight == null || this.fight.getAliveCrystalCount() == 0) {
            j = 12;
        }

        for (int k = j; k < 24; k++) {
            if (this.pathNodes[k] != null) {
                float h = this.pathNodes[k].squaredDistanceTo(pathNode);
                if (h < g) {
                    g = h;
                    i = k;
                }
            }
        }

        return i;
    }

    @Nullable
    public Path findPath(int i, int j, @Nullable PathNode pathNode) {
        for (int k = 0; k < 24; k++) {
            PathNode pathNode2 = this.pathNodes[k];
            pathNode2.visited = false;
            pathNode2.weight = 0.0F;
            pathNode2.distanceFromStart = 0.0F;
            pathNode2.distanceToTarget = 0.0F;
            pathNode2.prev = null;
            pathNode2.heapIndex = -1;
        }

        PathNode pathNode3 = this.pathNodes[i];
        PathNode pathNode4 = this.pathNodes[j];
        pathNode3.distanceFromStart = 0.0F;
        pathNode3.distanceToTarget = pathNode3.distanceTo(pathNode4);
        pathNode3.weight = pathNode3.distanceToTarget;
        this.pathHeap.clear();
        this.pathHeap.insert(pathNode3);
        PathNode pathNode5 = pathNode3;
        int l = 0;
        if (this.fight == null || this.fight.getAliveCrystalCount() == 0) {
            l = 12;
        }

        while (!this.pathHeap.isEmpty()) {
            PathNode pathNode6 = this.pathHeap.pop();
            if (pathNode6.equals(pathNode4)) {
                if (pathNode != null) {
                    pathNode.prev = pathNode4;
                    pathNode4 = pathNode;
                }

                return this.getPathOfAllPredecessors(pathNode3, pathNode4);
            }

            if (pathNode6.distanceTo(pathNode4) < pathNode5.distanceTo(pathNode4)) {
                pathNode5 = pathNode6;
            }

            pathNode6.visited = true;
            int m = 0;

            for (int n = 0; n < 24; n++) {
                if (this.pathNodes[n] == pathNode6) {
                    m = n;
                    break;
                }
            }

            for (int o = l; o < 24; o++) {
                if ((this.pathNodeConnections[m] & 1 << o) > 0) {
                    PathNode pathNode7 = this.pathNodes[o];
                    if (!pathNode7.visited) {
                        float f = pathNode6.distanceFromStart + pathNode6.distanceTo(pathNode7);
                        if (!pathNode7.isInHeap() || f < pathNode7.distanceFromStart) {
                            pathNode7.prev = pathNode6;
                            pathNode7.distanceFromStart = f;
                            pathNode7.distanceToTarget = pathNode7.distanceTo(pathNode4);
                            if (pathNode7.isInHeap()) {
                                this.pathHeap.setWeight(pathNode7, pathNode7.distanceFromStart + pathNode7.distanceToTarget);
                            } else {
                                pathNode7.weight = pathNode7.distanceFromStart + pathNode7.distanceToTarget;
                                this.pathHeap.insert(pathNode7);
                            }
                        }
                    }
                }
            }
        }

        if (pathNode5 == pathNode3) {
            return null;
        }

        LOGGER.debug("Failed to find path from {} to {}", i, j);
        if (pathNode != null) {
            pathNode.prev = pathNode5;
            pathNode5 = pathNode;
        }

        return this.getPathOfAllPredecessors(pathNode3, pathNode5);
    }

    private Path getPathOfAllPredecessors(PathNode pathNode, PathNode pathNode2) {
        int i = 1;

        for (PathNode pathNode3 = pathNode2; pathNode3.prev != null; pathNode3 = pathNode3.prev) {
            i++;
        }

        PathNode[] pathNodes = new PathNode[i];
        PathNode var7 = pathNode2;

        for (pathNodes[--i] = var7; var7.prev != null; pathNodes[--i] = var7) {
            var7 = var7.prev;
        }

        return new Path(pathNodes);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "ender_dragon");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DragonPhase", this.phaseManager.getCurrentPhase().getPhase().getId());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("DragonPhase")) {
            this.phaseManager.setPhase(EnderDragonPhase.byId(nbtCompound.getInt("DragonPhase")));
        }
    }

    @Override
    protected void checkDespawn() {
    }

    @Override
    public Entity[] getParts() {
        return this.parts;
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ENDERDRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ENDERDRAGON_HURT;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ENDER_DRAGON;
    }

    @Environment(EnvType.CLIENT)
    public float getChangeInNeckPitch(int i, double[] ds, double[] es) {
        EnderDragonPhaseInstance enderDragonPhaseInstance = this.phaseManager.getCurrentPhase();
        EnderDragonPhase<? extends EnderDragonPhaseInstance> enderDragonPhase = enderDragonPhaseInstance.getPhase();
        double d;
        if (enderDragonPhase == EnderDragonPhase.LANDING || enderDragonPhase == EnderDragonPhase.TAKEOFF) {
            BlockPos blockPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
            float f = Math.max(MathHelper.sqrt(this.getSquaredDistanceToCenter(blockPos)) / 4.0F, 1.0F);
            d = i / f;
        } else if (enderDragonPhaseInstance.isSitting()) {
            d = i;
        } else if (i == 6) {
            d = 0.0;
        } else {
            d = es[1] - ds[1];
        }

        return (float)d;
    }

    public Vec3d getRotationVectorFromPhase(float f) {
        EnderDragonPhaseInstance enderDragonPhaseInstance = this.phaseManager.getCurrentPhase();
        EnderDragonPhase<? extends EnderDragonPhaseInstance> enderDragonPhase = enderDragonPhaseInstance.getPhase();
        Vec3d vec3d;
        if (enderDragonPhase == EnderDragonPhase.LANDING || enderDragonPhase == EnderDragonPhase.TAKEOFF) {
            BlockPos blockPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
            float g = Math.max(MathHelper.sqrt(this.getSquaredDistanceToCenter(blockPos)) / 4.0F, 1.0F);
            float h = 6.0F / g;
            float i = this.pitch;
            float j = 1.5F;
            this.pitch = -h * 1.5F * 5.0F;
            vec3d = this.getRotationVec(f);
            this.pitch = i;
        } else if (enderDragonPhaseInstance.isSitting()) {
            float k = this.pitch;
            float l = 1.5F;
            this.pitch = -45.0F;
            vec3d = this.getRotationVec(f);
            this.pitch = k;
        } else {
            vec3d = this.getRotationVec(f);
        }

        return vec3d;
    }

    public void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, BlockPos blockPos, DamageSource damageSource) {
        PlayerEntity playerEntity;
        if (damageSource.getAttacker() instanceof PlayerEntity) {
            playerEntity = (PlayerEntity)damageSource.getAttacker();
        } else {
            playerEntity = this.world.getNearestPlayer(blockPos, 64.0, 64.0);
        }

        if (enderCrystalEntity == this.connectedCrystal) {
            this.takeDamage(this.head, DamageSource.explosion(playerEntity), 10.0F);
        }

        this.phaseManager.getCurrentPhase().onCrystalDestroyed(enderCrystalEntity, blockPos, damageSource, playerEntity);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (PHASE_TYPE.equals(dataAttribute) && this.world.isClient) {
            this.phaseManager.setPhase(EnderDragonPhase.byId(this.getSyncedData().get(PHASE_TYPE)));
        }

        super.onDataValueChanged(dataAttribute);
    }

    public EnderDragonPhaseManager getPhaseManager() {
        return this.phaseManager;
    }

    @Nullable
    public DragonFight getFight() {
        return this.fight;
    }

    @Override
    public boolean addStatusEffect(StatusEffectInstance statusEffectInstance) {
        return false;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }
}


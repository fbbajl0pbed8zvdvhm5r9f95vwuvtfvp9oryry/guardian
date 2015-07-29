package net.minecraft.entity.living.mob.monster.boss;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ai.pathing.BinaryHeap;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.boss.dragon.EnderDragonPhase;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;
import net.minecraft.world.gen.feature.EndExitPortalFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnderDragonEntity extends MobEntity implements EnderDragon, Monster {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int PHASE_TYPE = SyncedData.registerEntity(EnderDragonEntity.class);
    public double targetX;
    public double targetY;
    public double targetZ;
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
    public boolean needsNewTarget;
    public boolean restrictMovement;
    private Entity target;
    public int ticksSinceDeath;
    public EnderCrystalEntity connectedCrystal;
    private final DragonFight fight;
    private int ticksUntilNextGrowl = 200;
    private int f_18258198;
    private boolean f_36653677;
    private int f_70182478;
    private int damageDuringSitting;
    private int f_91322077;
    private Box f_66069065 = new Box(-4.0, -10.0, -3.0, 6.0, 3.0, 3.0);
    private final PathNode[] pathNodes = new PathNode[24];
    private final int[] pathNodeConnections = new int[24];
    private final BinaryHeap pathHeap = new BinaryHeap();
    private Path f_86304793;

    public EnderDragonEntity(World world) {
        super(world);
        this.parts = new EnderDragonPart[]{
            this.head = new EnderDragonPart(this, "head", 6.0F, 6.0F),
            this.neck = new EnderDragonPart(this, "neck", 6.0F, 6.0F),
            this.body = new EnderDragonPart(this, "body", 8.0F, 8.0F),
            this.tailBase = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.tailMiddle = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.tailEnd = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.rightWing = new EnderDragonPart(this, "wing", 4.0F, 4.0F),
            this.leftWing = new EnderDragonPart(this, "wing", 4.0F, 4.0F)
        };
        this.setHealth(this.getMaxHealth());
        this.setSize(16.0F, 8.0F);
        this.noClip = true;
        this.immuneToFire = true;
        this.targetY = 100.0;
        this.ticksUntilNextGrowl = 100;
        this.ignoreCameraFrustum = true;
        if (!world.isClient && world.dimension instanceof TheEndDimension) {
            this.fight = ((TheEndDimension)world.dimension).getDragonFight();
        } else {
            this.fight = null;
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(200.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(PHASE_TYPE, Byte.valueOf((byte)EnderDragonPhase.HOLDING_PATTERN.m_48471741()));
    }

    public EnderDragonPhase m_90247749() {
        return EnderDragonPhase.byId(this.getSyncedData().getByte(PHASE_TYPE));
    }

    public boolean m_73235785(EnderDragonPhase enderDragonPhase) {
        return this.m_22100797(enderDragonPhase, false);
    }

    public boolean m_22100797(EnderDragonPhase enderDragonPhase, boolean bl) {
        boolean bl2;
        bl2 = false;
        label51:
        switch (this.m_90247749()) {
            case STRAFE_PLAYER:
                switch (enderDragonPhase) {
                    case LANDING_APPROACH:
                    case HOLDING_PATTERN:
                        bl2 = true;
                    default:
                        break label51;
                }
            case LANDING_APPROACH:
                switch (enderDragonPhase) {
                    case LANDING:
                        bl2 = true;
                    default:
                        break label51;
                }
            case HOLDING_PATTERN:
                switch (enderDragonPhase) {
                    case STRAFE_PLAYER:
                    case LANDING_APPROACH:
                        bl2 = true;
                    default:
                        break label51;
                }
            case LANDING:
                switch (enderDragonPhase) {
                    case SITTING_FLAMING:
                    case SITTING_SCANNING:
                        bl2 = true;
                    default:
                        break label51;
                }
            case SITTING_FLAMING:
                switch (enderDragonPhase) {
                    case SITTING_SCANNING:
                    case SITTING_ATTACKING:
                    case TAKEOFF:
                        bl2 = true;
                    default:
                        break label51;
                }
            case SITTING_SCANNING:
                switch (enderDragonPhase) {
                    case SITTING_FLAMING:
                    case SITTING_ATTACKING:
                    case TAKEOFF:
                        bl2 = true;
                    case SITTING_SCANNING:
                    default:
                        break label51;
                }
            case SITTING_ATTACKING:
                switch (enderDragonPhase) {
                    case SITTING_FLAMING:
                    case SITTING_SCANNING:
                    case TAKEOFF:
                        bl2 = true;
                    case SITTING_ATTACKING:
                    default:
                        break label51;
                }
            case TAKEOFF:
                switch (enderDragonPhase) {
                    case HOLDING_PATTERN:
                        bl2 = true;
                }
        }

        if (!bl && !bl2) {
            LOGGER.debug("Couldn't transition dragon into phase " + enderDragonPhase + " from " + this.m_90247749());
            return false;
        } else {
            LOGGER.debug("Dragon phase is now " + enderDragonPhase + " (from " + this.m_90247749() + ")");
            this.getSyncedData().update(PHASE_TYPE, (byte)enderDragonPhase.m_48471741());
            return true;
        }
    }

    public double[] getSegmentProperties(int i, float f) {
        if (this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        f = 1.0F - f;
        int j = this.latestSegment - i * 1 & 63;
        int k = this.latestSegment - i * 1 - 1 & 63;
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
        EnderDragonPhase enderDragonPhase = this.m_90247749();
        if (this.world.isClient) {
            this.setHealth(this.getHealth());
            if (!this.isSilent()) {
                float f = MathHelper.cos(this.wingPosition * (float) Math.PI * 2.0F);
                float g = MathHelper.cos(this.lastWingPosition * (float) Math.PI * 2.0F);
                if (g <= -0.3F && f >= -0.3F) {
                    this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.wings", 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false);
                }

                if (!enderDragonPhase.m_51960293() && --this.ticksUntilNextGrowl < 0) {
                    this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.growl", 2.5F, 0.8F + this.random.nextFloat() * 0.3F, false);
                    this.ticksUntilNextGrowl = 200 + this.random.nextInt(200);
                }
            }
        }

        this.lastWingPosition = this.wingPosition;
        if (this.getHealth() <= 0.0F) {
            float h = (this.random.nextFloat() - 0.5F) * 8.0F;
            float i = (this.random.nextFloat() - 0.5F) * 4.0F;
            float j = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle(ParticleType.EXPLOSION_LARGE, this.x + h, this.y + 2.0 + i, this.z + j, 0.0, 0.0, 0.0);
        } else {
            this.tickEndCrystalInteraction();
            float k = 0.2F / (MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 10.0F + 1.0F);
            k *= (float)Math.pow(2.0, this.velocityY);
            if (enderDragonPhase.m_51960293()) {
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

                    if (enderDragonPhase == EnderDragonPhase.SITTING_FLAMING) {
                        float o = 0.08F;
                        Vec3d vec3d = this.getRotationVectorFromPhase(1.0F).normalize();
                        vec3d.rotateY((float) (-Math.PI / 4));

                        for (int p = 0; p < 8; p++) {
                            double q = MathHelper.nextDouble(this.random, this.f_66069065.minX, this.f_66069065.maxX);
                            double r = MathHelper.nextDouble(this.random, this.f_66069065.minY, this.f_66069065.maxY);
                            double s = MathHelper.nextDouble(this.random, this.f_66069065.minZ, this.f_66069065.maxZ);
                            float t = 0.3F;
                            this.world
                                .addParticle(
                                    ParticleType.DRAGON_BREATH,
                                    q,
                                    r,
                                    s,
                                    -vec3d.x * o + this.velocityX,
                                    -vec3d.y * t + this.velocityY,
                                    -vec3d.z * o + this.velocityZ
                                );
                        }
                    }

                    if (enderDragonPhase == EnderDragonPhase.LANDING || enderDragonPhase == EnderDragonPhase.SITTING_FLAMING && this.ticks % 2 == 0) {
                        float u = 0.08F;
                        Vec3d vec3d2 = this.getRotationVectorFromPhase(1.0F).normalize();
                        vec3d2.rotateY((float) (-Math.PI / 4));
                        double v = this.head.x;
                        double w = this.head.y + this.head.height / 2.0F;
                        double x = this.head.z;

                        for (int y = 0; y < 8; y++) {
                            double z = v + this.random.nextGaussian() / 2.0;
                            double ab = w + this.random.nextGaussian() / 2.0;
                            double bb = x + this.random.nextGaussian() / 2.0;
                            if (enderDragonPhase == EnderDragonPhase.LANDING) {
                                float cb = 0.3F;
                                this.world
                                    .addParticle(
                                        ParticleType.DRAGON_BREATH,
                                        z,
                                        ab,
                                        bb,
                                        -vec3d2.x * u + this.velocityX,
                                        -vec3d2.y * cb + this.velocityY,
                                        -vec3d2.z * u + this.velocityZ
                                    );
                            } else {
                                float db = 0.6F;

                                for (int eb = 0; eb < 6; eb++) {
                                    this.world.addParticle(ParticleType.DRAGON_BREATH, z, ab, bb, -vec3d2.x * u * eb, -vec3d2.y * db, -vec3d2.z * u * eb);
                                }
                            }

                            vec3d2.rotateY((float) (Math.PI / 16));
                        }
                    } else if (enderDragonPhase == EnderDragonPhase.SITTING_ATTACKING) {
                        this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.growl", 2.5F, 0.8F + this.random.nextFloat() * 0.3F, false);
                    }
                } else {
                    double fb = this.targetX - this.x;
                    double gb = this.targetY - this.y;
                    double hb = this.targetZ - this.z;
                    double ib = fb * fb + gb * gb + hb * hb;
                    if (enderDragonPhase == EnderDragonPhase.SITTING_FLAMING) {
                        if (--this.f_70182478 <= 0) {
                            if (this.f_91322077 >= 4) {
                                this.m_73235785(EnderDragonPhase.TAKEOFF);
                                this.needsNewTarget = true;
                            } else {
                                this.m_73235785(EnderDragonPhase.SITTING_SCANNING);
                                this.target = this.world.getNearestPlayer(this, 20.0, 10.0);
                            }
                        }
                    } else if (enderDragonPhase == EnderDragonPhase.SITTING_SCANNING) {
                        this.target = this.world.getNearestPlayer(this, 20.0, 10.0);
                        this.f_70182478++;
                        if (this.target != null) {
                            if (this.f_70182478 > 25) {
                                this.m_73235785(EnderDragonPhase.SITTING_ATTACKING);
                                this.f_70182478 = 40;
                            }
                        } else if (this.f_70182478 >= 100) {
                            this.m_73235785(EnderDragonPhase.TAKEOFF);
                            this.needsNewTarget = true;
                        }
                    } else if (enderDragonPhase == EnderDragonPhase.SITTING_ATTACKING) {
                        if (--this.f_70182478 <= 0) {
                            this.f_91322077++;
                            this.m_73235785(EnderDragonPhase.SITTING_FLAMING);
                            this.target = this.world.getNearestPlayer(this, 20.0, 10.0);
                            this.f_70182478 = 60;
                        }
                    } else if (!this.needsNewTarget && enderDragonPhase == EnderDragonPhase.TAKEOFF) {
                        BlockPos blockPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
                        double jb = this.getSquaredDistanceToCenter(blockPos);
                        if (jb > 100.0) {
                            this.m_73235785(EnderDragonPhase.HOLDING_PATTERN);
                        }
                    } else if (this.needsNewTarget
                        || enderDragonPhase != EnderDragonPhase.LANDING && ib < 100.0
                        || ib < 1.0
                        || ib > 22500.0
                        || this.collidingHorizontally
                        || this.collidingVertically) {
                        this.chooseTarget();
                    }

                    enderDragonPhase = this.m_90247749();
                    if ((enderDragonPhase == EnderDragonPhase.SITTING_FLAMING || enderDragonPhase == EnderDragonPhase.LANDING) && this.f_70182478 < 50) {
                        List<LivingEntity> list = this.world.getEntitiesOfType(LivingEntity.class, this.f_66069065, EntityFilter.NOT_SPECTATOR);
                        if (!list.isEmpty()) {
                            for (LivingEntity livingEntity : list) {
                                livingEntity.takeDamage(DamageSource.magic(this, this), 2.0F);
                            }
                        }
                    }

                    if (enderDragonPhase != EnderDragonPhase.SITTING_FLAMING) {
                        if (enderDragonPhase == EnderDragonPhase.SITTING_SCANNING) {
                            if (this.target != null) {
                                Vec3d vec3d3 = new Vec3d(this.target.x - this.x, 0.0, this.target.z - this.z).normalize();
                                Vec3d vec3d4 = new Vec3d(
                                        MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), 0.0, -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F)
                                    )
                                    .normalize();
                                float kb = (float)vec3d4.dot(vec3d3);
                                float lb = (float)(Math.acos(kb) * 180.0 / (float) Math.PI) + 0.5F;
                                if (lb < 0.0F || lb > 10.0F) {
                                    double mb = this.target.x - this.head.x;
                                    double nb = this.target.z - this.head.z;
                                    double ob = MathHelper.clamp(
                                        MathHelper.wrapDegrees(180.0 - MathHelper.fastAtan2(mb, nb) * 180.0 / (float) Math.PI - this.yaw), -50.0, 50.0
                                    );
                                    double pb = this.targetX - this.x;
                                    double qb = this.targetZ - this.z;
                                    this.rotationSpeed *= 0.8F;
                                    float rb = MathHelper.sqrt(pb * pb + qb * qb) * 1.0F + 1.0F;
                                    float sb = rb;
                                    if (rb > 40.0F) {
                                        rb = 40.0F;
                                    }

                                    this.rotationSpeed = (float)(this.rotationSpeed + ob * (0.7F / rb / sb));
                                    this.yaw = this.yaw + this.rotationSpeed;
                                }
                            }
                        } else if (enderDragonPhase != EnderDragonPhase.SITTING_ATTACKING) {
                            if (enderDragonPhase == EnderDragonPhase.STRAFE_PLAYER
                                && this.target != null
                                && this.f_86304793 != null
                                && this.f_86304793.isDone()) {
                                this.targetX = this.target.x;
                                this.targetZ = this.target.z;
                                double tb = this.targetX - this.x;
                                double ub = this.targetZ - this.z;
                                double vb = MathHelper.sqrt(tb * tb + ub * ub);
                                double wb = Math.min(0.4F + vb / 80.0 - 1.0, 10.0);
                                this.targetY = this.target.y + wb;
                            }

                            float xb = enderDragonPhase == EnderDragonPhase.LANDING ? 1.5F : 0.6F;
                            gb = MathHelper.clamp(gb / MathHelper.sqrt(fb * fb + hb * hb), -xb, xb);
                            this.velocityY += gb * 0.1F;
                            this.yaw = MathHelper.wrapDegrees(this.yaw);
                            double yb = MathHelper.clamp(
                                MathHelper.wrapDegrees(180.0 - MathHelper.fastAtan2(fb, hb) * 180.0 / (float) Math.PI - this.yaw), -50.0, 50.0
                            );
                            Vec3d vec3d5 = new Vec3d(this.targetX - this.x, this.targetY - this.y, this.targetZ - this.z).normalize();
                            Vec3d vec3d6 = new Vec3d(
                                    MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), this.velocityY, -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F)
                                )
                                .normalize();
                            float zb = Math.max(((float)vec3d6.dot(vec3d5) + 0.5F) / 1.5F, 0.0F);
                            this.rotationSpeed *= 0.8F;
                            float ac = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0F + 1.0F;
                            float bc = ac;
                            if (ac > 40.0F) {
                                ac = 40.0F;
                            }

                            if (enderDragonPhase == EnderDragonPhase.LANDING) {
                                this.rotationSpeed = (float)(this.rotationSpeed + yb * (ac / bc));
                            } else {
                                this.rotationSpeed = (float)(this.rotationSpeed + yb * (0.7F / ac / bc));
                            }

                            this.yaw = this.yaw + this.rotationSpeed * 0.1F;
                            float cc = (float)(2.0 / (ib + 1.0));
                            float dc = 0.06F;
                            this.updateVelocity(0.0F, -1.0F, dc * (zb * cc + (1.0F - cc)));
                            if (this.restrictMovement) {
                                this.move(this.velocityX * 0.8F, this.velocityY * 0.8F, this.velocityZ * 0.8F);
                            } else {
                                this.move(this.velocityX, this.velocityY, this.velocityZ);
                            }

                            Vec3d vec3d7 = new Vec3d(this.velocityX, this.velocityY, this.velocityZ).normalize();
                            float ec = ((float)vec3d7.dot(vec3d6) + 1.0F) / 2.0F;
                            ec = 0.8F + 0.15F * ec;
                            this.velocityX *= ec;
                            this.velocityZ *= ec;
                            this.velocityY *= 0.91F;
                        }
                    }
                }

                this.bodyYaw = this.yaw;
                this.head.width = this.head.height = 1.0F;
                this.neck.width = this.neck.height = 3.0F;
                this.tailBase.width = this.tailBase.height = 2.0F;
                this.tailMiddle.width = this.tailMiddle.height = 2.0F;
                this.tailEnd.width = this.tailEnd.height = 2.0F;
                this.body.height = 3.0F;
                this.body.width = 5.0F;
                this.rightWing.height = 2.0F;
                this.rightWing.width = 4.0F;
                this.leftWing.height = 3.0F;
                this.leftWing.width = 4.0F;
                float fc = (float)(this.getSegmentProperties(5, 1.0F)[1] - this.getSegmentProperties(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
                float gc = MathHelper.cos(fc);
                float hc = MathHelper.sin(fc);
                float ic = this.yaw * (float) Math.PI / 180.0F;
                float jc = MathHelper.sin(ic);
                float kc = MathHelper.cos(ic);
                this.body.tick();
                this.body.setPositionAndAngles(this.x + jc * 0.5F, this.y, this.z - kc * 0.5F, 0.0F, 0.0F);
                this.rightWing.tick();
                this.rightWing.setPositionAndAngles(this.x + kc * 4.5F, this.y + 2.0, this.z + jc * 4.5F, 0.0F, 0.0F);
                this.leftWing.tick();
                this.leftWing.setPositionAndAngles(this.x - kc * 4.5F, this.y + 2.0, this.z - jc * 4.5F, 0.0F, 0.0F);
                if (!this.world.isClient && this.damagedTimer == 0) {
                    this.flingMobs(this.world.getEntities(this, this.rightWing.getShape().grown(4.0, 2.0, 4.0).moved(0.0, -2.0, 0.0)));
                    this.flingMobs(this.world.getEntities(this, this.leftWing.getShape().grown(4.0, 2.0, 4.0).moved(0.0, -2.0, 0.0)));
                    this.damageMobs(this.world.getEntities(this, this.head.getShape().grown(1.0, 1.0, 1.0)));
                    this.damageMobs(this.world.getEntities(this, this.neck.getShape().grown(1.0, 1.0, 1.0)));
                }

                double[] ds = this.getSegmentProperties(5, 1.0F);
                float lc = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F - this.rotationSpeed * 0.01F);
                float mc = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F - this.rotationSpeed * 0.01F);
                this.head.tick();
                this.neck.tick();
                float nc = this.getHeadY(1.0F);
                this.head.setPositionAndAngles(this.x + lc * 6.5F * gc, this.y + nc + hc * 6.5F, this.z - mc * 6.5F * gc, 0.0F, 0.0F);
                this.neck.setPositionAndAngles(this.x + lc * 5.5F * gc, this.y + nc + hc * 5.5F, this.z - mc * 5.5F * gc, 0.0F, 0.0F);
                double oc = this.x + lc * 9.5F * gc;
                double pc = this.y + nc + hc * 10.5F;
                double qc = this.z - mc * 9.5F * gc;
                this.f_66069065 = new Box(oc - 5.0, pc - 17.0, qc - 5.0, oc + 5.0, pc + 4.0, qc + 5.0);

                for (int rc = 0; rc < 3; rc++) {
                    EnderDragonPart enderDragonPart = null;
                    if (rc == 0) {
                        enderDragonPart = this.tailBase;
                    }

                    if (rc == 1) {
                        enderDragonPart = this.tailMiddle;
                    }

                    if (rc == 2) {
                        enderDragonPart = this.tailEnd;
                    }

                    double[] es = this.getSegmentProperties(12 + rc * 2, 1.0F);
                    float sc = this.yaw * (float) Math.PI / 180.0F + this.wrapAngle(es[0] - ds[0]) * (float) Math.PI / 180.0F * 1.0F;
                    float tc = MathHelper.sin(sc);
                    float uc = MathHelper.cos(sc);
                    float vc = 1.5F;
                    float wc = (rc + 1) * 2.0F;
                    enderDragonPart.tick();
                    enderDragonPart.setPositionAndAngles(
                        this.x - (jc * vc + tc * wc) * gc, this.y + (es[1] - ds[1]) * 1.0 - (wc + vc) * hc + 1.5, this.z + (kc * vc + uc * wc) * gc, 0.0F, 0.0F
                    );
                }

                if (!this.world.isClient) {
                    double xc = 64.0;
                    if (enderDragonPhase == EnderDragonPhase.STRAFE_PLAYER && this.target != null && this.target.squaredDistanceTo(this) < xc * xc) {
                        if (this.canSee(this.target)) {
                            this.f_18258198++;
                            Vec3d vec3d8 = new Vec3d(this.target.x - this.x, 0.0, this.target.z - this.z).normalize();
                            Vec3d vec3d9 = new Vec3d(
                                    MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), 0.0, -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F)
                                )
                                .normalize();
                            float yc = (float)vec3d9.dot(vec3d8);
                            float zc = (float)(Math.acos(yc) * 180.0 / (float) Math.PI);
                            float var90 = zc + 0.5F;
                            if (this.f_18258198 >= 5 && var90 >= 0.0F && var90 < 10.0F) {
                                double ad = 1.0;
                                Vec3d vec3d10 = this.getRotationVec(1.0F);
                                double bd = this.head.x - vec3d10.x * ad;
                                double cd = this.head.y + this.head.height / 2.0F + 0.5;
                                double dd = this.head.z - vec3d10.z * ad;
                                double ed = this.target.x - bd;
                                double fd = this.target.y + this.target.height / 2.0F - (cd + this.head.height / 2.0F);
                                double gd = this.target.z - dd;
                                this.world.doEvent(null, 1008, new BlockPos(this), 0);
                                ProjectileEntity projectileEntity = new FireballEntity(this.world, this, ed, fd, gd);
                                projectileEntity.x = bd;
                                projectileEntity.y = cd;
                                projectileEntity.z = dd;
                                this.world.addEntity(projectileEntity);
                                this.f_18258198 = 0;
                                if (this.f_86304793 != null) {
                                    while (!this.f_86304793.isDone()) {
                                        this.f_86304793.advance();
                                    }
                                }

                                this.needsNewTarget = true;
                                this.chooseTarget();
                            }
                        } else if (this.f_18258198 > 0) {
                            this.f_18258198--;
                        }
                    } else if (this.f_18258198 > 0) {
                        this.f_18258198--;
                    }
                }

                if (!this.world.isClient) {
                    this.restrictMovement = this.destroyBlocks(this.head.getShape())
                        | this.destroyBlocks(this.neck.getShape())
                        | this.destroyBlocks(this.body.getShape());
                    if (this.fight != null) {
                        this.fight.updateBossEvent(this);
                    }
                }
            }
        }
    }

    private float getHeadY(float f) {
        double d = 0.0;
        if (this.m_90247749().m_51960293()) {
            d = -1.0;
        } else {
            double[] ds = this.getSegmentProperties(5, 1.0F);
            double[] es = this.getSegmentProperties(0, 1.0F);
            d = (ds[1] - es[0]) * 1.0;
        }

        return (float)d;
    }

    private void tickEndCrystalInteraction() {
        if (this.connectedCrystal != null) {
            if (this.connectedCrystal.removed) {
                if (!this.world.isClient) {
                    this.takeDamage(this.head, DamageSource.explosion(null), 10.0F);
                }

                this.connectedCrystal = null;
            } else if (this.ticks % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0F);
            }
        }

        if (this.random.nextInt(10) == 0) {
            float f = 32.0F;
            List<EnderCrystalEntity> list = this.world.getEntitiesOfType(EnderCrystalEntity.class, this.getShape().grown(f, f, f));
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

    private void chooseTarget() {
        PlayerEntity playerEntity = null;
        switch (this.m_90247749()) {
            case STRAFE_PLAYER:
                if (this.f_86304793 == null || this.f_86304793.isDone() && this.needsNewTarget) {
                    this.m_73235785(EnderDragonPhase.HOLDING_PATTERN);
                }
            case LANDING_APPROACH:
            case SITTING_FLAMING:
            case SITTING_SCANNING:
            case SITTING_ATTACKING:
            default:
                break;
            case HOLDING_PATTERN:
            case TAKEOFF:
                if (!this.needsNewTarget && this.f_86304793 != null && this.f_86304793.isDone()) {
                    BlockPos blockPos = this.world.getSurfaceHeight(new BlockPos(EndExitPortalFeature.PORTAL_POS));
                    double d = 64.0;
                    playerEntity = this.world.getNearestPlayer(blockPos, d, d);
                    if (playerEntity != null) {
                        d = playerEntity.getSquaredDistanceToCenter(blockPos) / 512.0;
                    }

                    int i = this.fight == null ? 0 : this.fight.getAliveCrystalCount();
                    if (this.random.nextInt(i + 3) == 0) {
                        this.m_73235785(EnderDragonPhase.LANDING_APPROACH);
                    } else if (playerEntity != null && (this.random.nextInt(MathHelper.abs((int)d) + 2) == 0 || this.random.nextInt(i + 2) == 0)) {
                        this.m_73235785(EnderDragonPhase.STRAFE_PLAYER);
                    }
                }
                break;
            case LANDING:
                this.f_91322077 = 0;
                this.m_73235785(EnderDragonPhase.SITTING_SCANNING);
                this.target = this.world.getNearestPlayer(this, 20.0, 10.0);
                this.f_70182478 = 0;
        }

        this.needsNewTarget = false;
        if (this.m_90247749() == EnderDragonPhase.STRAFE_PLAYER && playerEntity != null) {
            this.target = playerEntity;
            this.m_55577959();
        } else if (this.m_90247749() == EnderDragonPhase.LANDING_APPROACH) {
            if (this.f_86304793 == null || this.f_86304793.isDone()) {
                int j = this.getNearestPathNodeIndex();
                BlockPos blockPos2 = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
                playerEntity = this.world.getNearestPlayer(blockPos2, 128.0, 128.0);
                int k = 0;
                if (playerEntity != null) {
                    Vec3d vec3d = new Vec3d(playerEntity.x, 0.0, playerEntity.z).normalize();
                    k = this.getNearestPathNodeIndex(-vec3d.x * 40.0, 105.0, -vec3d.z * 40.0);
                } else {
                    k = this.getNearestPathNodeIndex(40.0, blockPos2.getY(), 0.0);
                }

                PathNode pathNode = new PathNode(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                this.f_86304793 = this.findPath(j, k, pathNode);
                if (this.f_86304793 != null) {
                    this.f_86304793.advance();
                }
            }

            this.f_70182478 = 0;
            this.m_38423753();
            if (this.f_86304793 != null && this.f_86304793.isDone()) {
                this.m_73235785(EnderDragonPhase.LANDING);
            }
        } else if (!this.m_90247749().m_51960293()) {
            if (this.f_86304793 == null || this.f_86304793.isDone()) {
                int l = this.getNearestPathNodeIndex();
                int m = l;
                if (this.m_90247749() == EnderDragonPhase.TAKEOFF) {
                    Vec3d vec3d2 = this.getRotationVectorFromPhase(1.0F);
                    m = this.getNearestPathNodeIndex(-vec3d2.x * 40.0, 105.0, -vec3d2.z * 40.0);
                } else {
                    if (this.random.nextInt(8) == 0) {
                        this.f_36653677 = !this.f_36653677;
                        m += 6;
                    }

                    if (this.f_36653677) {
                        m++;
                    } else {
                        m--;
                    }
                }

                if (this.fight != null && this.fight.getAliveCrystalCount() >= 0) {
                    m %= 12;
                    if (m < 0) {
                        m += 12;
                    }
                } else {
                    m -= 12;
                    m &= 7;
                    m += 12;
                }

                this.f_86304793 = this.findPath(l, m, null);
                if (this.f_86304793 != null) {
                    this.f_86304793.advance();
                }
            }

            this.m_38423753();
            if (this.m_90247749() != EnderDragonPhase.STRAFE_PLAYER) {
                this.target = null;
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
                    Block block = this.world.getBlockState(blockPos).getBlock();
                    if (block.getMaterial() != Material.AIR && block.getMaterial() != Material.FIRE) {
                        if (block != Blocks.BARRIER
                            && block != Blocks.OBSIDIAN
                            && block != Blocks.END_STONE
                            && block != Blocks.BEDROCK
                            && block != Blocks.COMMAND_BLOCK
                            && block != Blocks.IRON_BARS
                            && this.world.getGameRules().getBoolean("mobGriefing")) {
                            bl2 = this.world.removeBlock(blockPos) || bl2;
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
            this.world.addParticle(ParticleType.EXPLOSION_LARGE, d, e, f, 0.0, 0.0, 0.0);
        }

        return bl;
    }

    @Override
    public boolean takeDamage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f) {
        if (enderDragonPart != this.head) {
            f = f / 4.0F + 1.0F;
        }

        if (damageSource.getAttacker() instanceof PlayerEntity || damageSource.isExplosive()) {
            float g = this.getHealth();
            this.damageDragon(damageSource, f);
            if (this.getHealth() <= 0.0F && !this.m_90247749().m_51960293()) {
                this.setHealth(1.0F);
                if (this.m_73235785(EnderDragonPhase.LANDING_APPROACH)) {
                    if (this.f_86304793 != null) {
                        while (!this.f_86304793.isDone()) {
                            this.f_86304793.advance();
                        }
                    }

                    LOGGER.debug("Dragon died whilst in the air, ignoring damage and going in to land");
                    this.chooseTarget();
                }

                if (this.m_90247749().m_51960293()) {
                    this.damageDuringSitting = (int)(this.damageDuringSitting + (g - this.getHealth()));
                    if (this.damageDuringSitting > 0.25F * this.getMaxHealth()) {
                        this.damageDuringSitting = 0;
                        this.m_73235785(EnderDragonPhase.TAKEOFF);
                        this.needsNewTarget = true;
                    }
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
    }

    @Override
    protected void tickPostDeath() {
        if (this.fight != null) {
            this.fight.updateBossEvent(this);
        }

        if (!this.m_90247749().m_51960293() && !this.world.isClient) {
            this.setHealth(1.0F);
        } else {
            this.ticksSinceDeath++;
            if (this.ticksSinceDeath >= 180 && this.ticksSinceDeath <= 200) {
                float f = (this.random.nextFloat() - 0.5F) * 8.0F;
                float g = (this.random.nextFloat() - 0.5F) * 4.0F;
                float h = (this.random.nextFloat() - 0.5F) * 8.0F;
                this.world.addParticle(ParticleType.EXPLOSION_HUGE, this.x + f, this.y + 2.0 + g, this.z + h, 0.0, 0.0, 0.0);
            }

            boolean bl = false;
            if (this.fight != null) {
                bl = !this.fight.wasPreviouslyKilled() && this.world.getGameRules().getBoolean("doMobLoot");
            }

            if (!this.world.isClient) {
                if (this.ticksSinceDeath > 150 && this.ticksSinceDeath % 5 == 0 && bl) {
                    int i = 1000;

                    while (i > 0) {
                        int j = ExperienceOrbEntity.roundSize(i);
                        i -= j;
                        this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
                    }
                }

                if (this.ticksSinceDeath == 1) {
                    this.world.doGlobalEvent(1018, new BlockPos(this), 0);
                }
            }

            this.move(0.0, 0.1F, 0.0);
            this.bodyYaw = this.yaw += 20.0F;
            if (this.ticksSinceDeath == 200 && !this.world.isClient) {
                if (bl) {
                    int k = 2000;

                    while (k > 0) {
                        int l = ExperienceOrbEntity.roundSize(k);
                        k -= l;
                        this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, l));
                    }
                }

                if (this.fight != null) {
                    this.fight.onDragonKilled(this);
                }

                this.remove();
            }
        }
    }

    private void m_55577959() {
        int i = this.getNearestPathNodeIndex();
        int j = this.getNearestPathNodeIndex(this.target.x, this.target.y, this.target.z);
        int k = MathHelper.floor(this.target.x);
        int l = MathHelper.floor(this.target.z);
        double d = k - this.x;
        double e = l - this.z;
        double f = MathHelper.sqrt(d * d + e * e);
        double g = Math.min(0.4F + f / 80.0 - 1.0, 10.0);
        int m = MathHelper.floor(this.target.y + g);
        PathNode pathNode = new PathNode(k, m, l);
        this.f_86304793 = this.findPath(i, j, pathNode);
        if (this.f_86304793 != null) {
            this.f_86304793.advance();
            this.m_38423753();
        }
    }

    private void m_38423753() {
        if (this.f_86304793 != null && !this.f_86304793.isDone()) {
            Vec3d vec3d = this.f_86304793.getCurrentPos();
            this.f_86304793.advance();
            this.targetX = vec3d.x;
            if (this.m_90247749() == EnderDragonPhase.LANDING_APPROACH && this.f_86304793.isDone()) {
                this.targetY = vec3d.y;
            } else {
                do {
                    this.targetY = vec3d.y + this.random.nextFloat() * 20.0F;
                } while (this.targetY < vec3d.y);
            }

            this.targetZ = vec3d.z;
        }
    }

    private int getNearestPathNodeIndex() {
        if (this.pathNodes[0] == null) {
            int i = 0;
            int j = 0;
            int k = 0;
            int l = 0;

            for (int m = 0; m < 24; m++) {
                int n = 5;
                l = m;
                if (m < 12) {
                    i = (int)(60.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * l)));
                    k = (int)(60.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * l)));
                } else if (m < 20) {
                    l -= 12;
                    i = (int)(40.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * l)));
                    k = (int)(40.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * l)));
                    n += 10;
                } else {
                    l -= 20;
                    i = (int)(20.0F * MathHelper.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * l)));
                    k = (int)(20.0F * MathHelper.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * l)));
                }

                j = Math.max(this.world.getSeaLevel() + 10, this.world.getSurfaceHeight(new BlockPos(i, 0, k)).getY() + n);
                this.pathNodes[m] = new PathNode(i, j, k);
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

    private int getNearestPathNodeIndex(double d, double e, double f) {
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

    private Path findPath(int i, int j, PathNode pathNode) {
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

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DragonPhase", this.m_90247749().m_48471741());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_22100797(EnderDragonPhase.byId(nbtCompound.getInt("DragonPhase")), true);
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
    protected String getAmbientSound() {
        return "mob.enderdragon.growl";
    }

    @Override
    protected String getHurtSound() {
        return "mob.enderdragon.hit";
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    @Environment(EnvType.CLIENT)
    public float getChangeInNeckPitch(int i, double[] ds, double[] es) {
        EnderDragonPhase enderDragonPhase = this.m_90247749();
        double d;
        if (enderDragonPhase == EnderDragonPhase.LANDING || enderDragonPhase == EnderDragonPhase.TAKEOFF) {
            BlockPos blockPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
            float f = Math.max(MathHelper.sqrt(this.getSquaredDistanceToCenter(blockPos)) / 4.0F, 1.0F);
            d = i / f;
        } else if (enderDragonPhase.m_51960293()) {
            d = i;
        } else if (i == 6) {
            d = 0.0;
        } else {
            d = es[1] - ds[1];
        }

        return (float)d;
    }

    private Vec3d getRotationVectorFromPhase(float f) {
        EnderDragonPhase enderDragonPhase = this.m_90247749();
        Vec3d vec3d;
        if (enderDragonPhase == EnderDragonPhase.LANDING || enderDragonPhase == EnderDragonPhase.TAKEOFF) {
            BlockPos blockPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS);
            float g = Math.max(MathHelper.sqrt(this.getSquaredDistanceToCenter(blockPos)) / 4.0F, 1.0F);
            float h = 6.0F / g;
            float i = this.pitch;
            float j = 1.5F;
            this.pitch = -h * j * 5.0F;
            vec3d = this.getRotationVec(f);
            this.pitch = i;
        } else if (enderDragonPhase.m_51960293()) {
            float k = this.pitch;
            float l = 1.5F;
            this.pitch = -6.0F * l * 5.0F;
            vec3d = this.getRotationVec(f);
            this.pitch = k;
        } else {
            vec3d = this.getRotationVec(f);
        }

        return vec3d;
    }

    public void onCrystalDestroyed(BlockPos blockPos, DamageSource damageSource) {
        PlayerEntity playerEntity;
        if (damageSource.getAttacker() instanceof PlayerEntity) {
            playerEntity = (PlayerEntity)damageSource.getAttacker();
        } else {
            playerEntity = this.world.getNearestPlayer(blockPos, 64.0, 64.0);
        }

        if (playerEntity != null && this.m_73235785(EnderDragonPhase.STRAFE_PLAYER)) {
            this.target = playerEntity;
            this.m_55577959();
        } else if (this.fight != null && this.fight.getAliveCrystalCount() % 2 == 0 && this.m_73235785(EnderDragonPhase.LANDING_APPROACH)) {
            if (this.f_86304793 != null) {
                while (!this.f_86304793.isDone()) {
                    this.f_86304793.advance();
                }
            }

            this.f_70182478 = 1;
        }
    }
}


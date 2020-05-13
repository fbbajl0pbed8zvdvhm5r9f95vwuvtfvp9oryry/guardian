package net.minecraft.world.entity.boss.enderdragon;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.dimension.end.TheEndDimension;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnderDragon extends Mob implements Enemy {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityDataAccessor<Integer> DATA_PHASE;
    private static final TargetingConditions CRYSTAL_DESTROY_TARGETING;
    public final double[][] positions = new double[64][3];
    public int posPointer = -1;
    private final EnderDragonPart[] subEntities;
    public final EnderDragonPart head = new EnderDragonPart(this, "head", 1.0F, 1.0F);
    private final EnderDragonPart neck = new EnderDragonPart(this, "neck", 3.0F, 3.0F);
    private final EnderDragonPart body = new EnderDragonPart(this, "body", 5.0F, 3.0F);
    private final EnderDragonPart tail1 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
    private final EnderDragonPart tail2 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
    private final EnderDragonPart tail3 = new EnderDragonPart(this, "tail", 2.0F, 2.0F);
    private final EnderDragonPart wing1 = new EnderDragonPart(this, "wing", 4.0F, 2.0F);
    private final EnderDragonPart wing2 = new EnderDragonPart(this, "wing", 4.0F, 2.0F);
    public float oFlapTime;
    public float flapTime;
    public boolean inWall;
    public int dragonDeathTime;
    public float yRotA;
    @Nullable
    public EndCrystal nearestCrystal;
    @Nullable
    private final EndDragonFight dragonFight;
    private final EnderDragonPhaseManager phaseManager;
    private int growlTime = 100;
    private int sittingDamageReceived;
    private final Node[] nodes = new Node[24];
    private final int[] nodeAdjacency = new int[24];
    private final BinaryHeap openSet = new BinaryHeap();

    public EnderDragon(EntityType<? extends EnderDragon> entityType, Level level) {
        super(EntityType.ENDER_DRAGON, level);
        this.subEntities = new EnderDragonPart[]{this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2};
        this.setHealth(this.getMaxHealth());
        this.noPhysics = true;
        this.noCulling = true;
        if (!level.isClientSide && level.getDimension() instanceof TheEndDimension) {
            this.dragonFight = ((TheEndDimension)level.getDimension()).getDragonFight();
        } else {
            this.dragonFight = null;
        }

        this.phaseManager = new EnderDragonPhaseManager(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.getEntityData().define(DATA_PHASE, EnderDragonPhase.HOVERING.getId());
    }

    public double[] getLatencyPos(int i, float f) {
        if (this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        f = 1.0F - f;
        int j = this.posPointer - i & 63;
        int k = this.posPointer - i - 1 & 63;
        double[] ds = new double[3];
        double d = this.positions[j][0];
        double e = Mth.wrapDegrees(this.positions[k][0] - d);
        ds[0] = d + e * (double)f;
        d = this.positions[j][1];
        e = this.positions[k][1] - d;
        ds[1] = d + e * (double)f;
        ds[2] = Mth.lerp((double)f, this.positions[j][2], this.positions[k][2]);
        return ds;
    }

    public void aiStep() {
        float f;
        float k;
        if (this.level.isClientSide) {
            this.setHealth(this.getHealth());
            if (!this.isSilent()) {
                f = Mth.cos(this.flapTime * 6.2831855F);
                k = Mth.cos(this.oFlapTime * 6.2831855F);
                if (k <= -0.3F && f >= -0.3F) {
                    this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, this.getSoundSource(), 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false);
                }

                if (!this.phaseManager.getCurrentPhase().isSitting() && --this.growlTime < 0) {
                    this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, this.getSoundSource(), 2.5F, 0.8F + this.random.nextFloat() * 0.3F, false);
                    this.growlTime = 200 + this.random.nextInt(200);
                }
            }
        }

        this.oFlapTime = this.flapTime;
        if (this.getHealth() <= 0.0F) {
            f = (this.random.nextFloat() - 0.5F) * 8.0F;
            k = (this.random.nextFloat() - 0.5F) * 4.0F;
            float j = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.level.addParticle(ParticleTypes.EXPLOSION, this.getX() + (double)f, this.getY() + 2.0 + (double)k, this.getZ() + (double)j, 0.0, 0.0, 0.0);
        } else {
            this.checkCrystals();
            Vec3 vec3 = this.getDeltaMovement();
            k = 0.2F / (Mth.sqrt(getHorizontalDistanceSqr(vec3)) * 10.0F + 1.0F);
            k *= (float)Math.pow(2.0, vec3.y);
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.flapTime += 0.1F;
            } else if (this.inWall) {
                this.flapTime += k * 0.5F;
            } else {
                this.flapTime += k;
            }

            this.yRot = Mth.wrapDegrees(this.yRot);
            if (this.isNoAi()) {
                this.flapTime = 0.5F;
            } else {
                if (this.posPointer < 0) {
                    for(int l = 0; l < this.positions.length; ++l) {
                        this.positions[l][0] = (double)this.yRot;
                        this.positions[l][1] = this.getY();
                    }
                }

                if (++this.posPointer == this.positions.length) {
                    this.posPointer = 0;
                }

                this.positions[this.posPointer][0] = (double)this.yRot;
                this.positions[this.posPointer][1] = this.getY();
                double o;
                double p;
                double q;
                float nb;
                float ob;
                if (this.level.isClientSide) {
                    if (this.lerpSteps > 0) {
                        double d = this.getX() + (this.lerpX - this.getX()) / (double)this.lerpSteps;
                        o = this.getY() + (this.lerpY - this.getY()) / (double)this.lerpSteps;
                        p = this.getZ() + (this.lerpZ - this.getZ()) / (double)this.lerpSteps;
                        q = Mth.wrapDegrees(this.lerpYRot - (double)this.yRot);
                        this.yRot = (float)((double)this.yRot + q / (double)this.lerpSteps);
                        this.xRot = (float)((double)this.xRot + (this.lerpXRot - (double)this.xRot) / (double)this.lerpSteps);
                        --this.lerpSteps;
                        this.setPos(d, o, p);
                        this.setRot(this.yRot, this.xRot);
                    }

                    this.phaseManager.getCurrentPhase().doClientTick();
                } else {
                    DragonPhaseInstance dragonPhaseInstance = this.phaseManager.getCurrentPhase();
                    dragonPhaseInstance.doServerTick();
                    if (this.phaseManager.getCurrentPhase() != dragonPhaseInstance) {
                        dragonPhaseInstance = this.phaseManager.getCurrentPhase();
                        dragonPhaseInstance.doServerTick();
                    }

                    Vec3 vec32 = dragonPhaseInstance.getFlyTargetLocation();
                    if (vec32 != null) {
                        o = vec32.x - this.getX();
                        p = vec32.y - this.getY();
                        q = vec32.z - this.getZ();
                        double r = o * o + p * p + q * q;
                        float s = dragonPhaseInstance.getFlySpeed();
                        double t = (double)Mth.sqrt(o * o + q * q);
                        if (t > 0.0) {
                            p = Mth.clamp(p / t, (double)(-s), (double)s);
                        }

                        this.setDeltaMovement(this.getDeltaMovement().add(0.0, p * 0.01, 0.0));
                        this.yRot = Mth.wrapDegrees(this.yRot);
                        double u = Mth.clamp(Mth.wrapDegrees(180.0 - Mth.atan2(o, q) * 57.2957763671875 - (double)this.yRot), -50.0, 50.0);
                        Vec3 vec33 = vec32.subtract(this.getX(), this.getY(), this.getZ()).normalize();
                        Vec3 vec34 = (new Vec3((double)Mth.sin(this.yRot * 0.017453292F), this.getDeltaMovement().y, (double)(-Mth.cos(this.yRot * 0.017453292F)))).normalize();
                        nb = Math.max(((float)vec34.dot(vec33) + 0.5F) / 1.5F, 0.0F);
                        this.yRotA *= 0.8F;
                        this.yRotA = (float)((double)this.yRotA + u * (double)dragonPhaseInstance.getTurnSpeed());
                        this.yRot += this.yRotA * 0.1F;
                        ob = (float)(2.0 / (r + 1.0));
                        float x = 0.06F;
                        this.moveRelative(0.06F * (nb * ob + (1.0F - ob)), new Vec3(0.0, 0.0, -1.0));
                        if (this.inWall) {
                            this.move(MoverType.SELF, this.getDeltaMovement().scale(0.800000011920929));
                        } else {
                            this.move(MoverType.SELF, this.getDeltaMovement());
                        }

                        Vec3 vec35 = this.getDeltaMovement().normalize();
                        double y = 0.8 + 0.15 * (vec35.dot(vec34) + 1.0) / 2.0;
                        this.setDeltaMovement(this.getDeltaMovement().multiply(y, 0.9100000262260437, y));
                    }
                }

                this.yBodyRot = this.yRot;
                Vec3[] vec3s = new Vec3[this.subEntities.length];

                for(int z = 0; z < this.subEntities.length; ++z) {
                    vec3s[z] = new Vec3(this.subEntities[z].getX(), this.subEntities[z].getY(), this.subEntities[z].getZ());
                }

                float ab = (float)(this.getLatencyPos(5, 1.0F)[1] - this.getLatencyPos(10, 1.0F)[1]) * 10.0F * 0.017453292F;
                float bb = Mth.cos(ab);
                float cb = Mth.sin(ab);
                float db = this.yRot * 0.017453292F;
                float eb = Mth.sin(db);
                float fb = Mth.cos(db);
                this.tickPart(this.body, (double)(eb * 0.5F), 0.0, (double)(-fb * 0.5F));
                this.tickPart(this.wing1, (double)(fb * 4.5F), 2.0, (double)(eb * 4.5F));
                this.tickPart(this.wing2, (double)(fb * -4.5F), 2.0, (double)(eb * -4.5F));
                if (!this.level.isClientSide && this.hurtTime == 0) {
                    this.knockBack(this.level.getEntities((Entity)this, this.wing1.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                    this.knockBack(this.level.getEntities((Entity)this, this.wing2.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                    this.hurt(this.level.getEntities((Entity)this, this.head.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                    this.hurt(this.level.getEntities((Entity)this, this.neck.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                }

                float gb = Mth.sin(this.yRot * 0.017453292F - this.yRotA * 0.01F);
                float hb = Mth.cos(this.yRot * 0.017453292F - this.yRotA * 0.01F);
                float ib = this.getHeadYOffset();
                this.tickPart(this.head, (double)(gb * 6.5F * bb), (double)(ib + cb * 6.5F), (double)(-hb * 6.5F * bb));
                this.tickPart(this.neck, (double)(gb * 5.5F * bb), (double)(ib + cb * 5.5F), (double)(-hb * 5.5F * bb));
                double[] ds = this.getLatencyPos(5, 1.0F);

                int jb;
                for(jb = 0; jb < 3; ++jb) {
                    EnderDragonPart enderDragonPart = null;
                    if (jb == 0) {
                        enderDragonPart = this.tail1;
                    }

                    if (jb == 1) {
                        enderDragonPart = this.tail2;
                    }

                    if (jb == 2) {
                        enderDragonPart = this.tail3;
                    }

                    double[] es = this.getLatencyPos(12 + jb * 2, 1.0F);
                    float kb = this.yRot * 0.017453292F + this.rotWrap(es[0] - ds[0]) * 0.017453292F;
                    float lb = Mth.sin(kb);
                    float mb = Mth.cos(kb);
                    nb = 1.5F;
                    ob = (float)(jb + 1) * 2.0F;
                    this.tickPart(enderDragonPart, (double)(-(eb * 1.5F + lb * ob) * bb), es[1] - ds[1] - (double)((ob + 1.5F) * cb) + 1.5, (double)((fb * 1.5F + mb * ob) * bb));
                }

                if (!this.level.isClientSide) {
                    this.inWall = this.checkWalls(this.head.getBoundingBox()) | this.checkWalls(this.neck.getBoundingBox()) | this.checkWalls(this.body.getBoundingBox());
                    if (this.dragonFight != null) {
                        this.dragonFight.updateDragon(this);
                    }
                }

                for(jb = 0; jb < this.subEntities.length; ++jb) {
                    this.subEntities[jb].xo = vec3s[jb].x;
                    this.subEntities[jb].yo = vec3s[jb].y;
                    this.subEntities[jb].zo = vec3s[jb].z;
                    this.subEntities[jb].xOld = vec3s[jb].x;
                    this.subEntities[jb].yOld = vec3s[jb].y;
                    this.subEntities[jb].zOld = vec3s[jb].z;
                }

            }
        }
    }

    private void tickPart(EnderDragonPart enderDragonPart, double d, double e, double f) {
        enderDragonPart.setPos(this.getX() + d, this.getY() + e, this.getZ() + f);
    }

    private float getHeadYOffset() {
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            return -1.0F;
        } else {
            double[] ds = this.getLatencyPos(5, 1.0F);
            double[] es = this.getLatencyPos(0, 1.0F);
            return (float)(ds[1] - es[1]);
        }
    }

    private void checkCrystals() {
        if (this.nearestCrystal != null) {
            if (this.nearestCrystal.removed) {
                this.nearestCrystal = null;
            } else if (this.tickCount % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0F);
            }
        }

        if (this.random.nextInt(10) == 0) {
            List<EndCrystal> list = this.level.getEntitiesOfClass(EndCrystal.class, this.getBoundingBox().inflate(32.0));
            EndCrystal endCrystal = null;
            double d = Double.MAX_VALUE;
            Iterator var5 = list.iterator();

            while(var5.hasNext()) {
                EndCrystal endCrystal2 = (EndCrystal)var5.next();
                double e = endCrystal2.distanceToSqr(this);
                if (e < d) {
                    d = e;
                    endCrystal = endCrystal2;
                }
            }

            this.nearestCrystal = endCrystal;
        }

    }

    private void knockBack(List<Entity> list) {
        double d = (this.body.getBoundingBox().minX + this.body.getBoundingBox().maxX) / 2.0;
        double e = (this.body.getBoundingBox().minZ + this.body.getBoundingBox().maxZ) / 2.0;
        Iterator var6 = list.iterator();

        while(var6.hasNext()) {
            Entity entity = (Entity)var6.next();
            if (entity instanceof LivingEntity) {
                double f = entity.getX() - d;
                double g = entity.getZ() - e;
                double h = f * f + g * g;
                entity.push(f / h * 4.0, 0.20000000298023224, g / h * 4.0);
                if (!this.phaseManager.getCurrentPhase().isSitting() && ((LivingEntity)entity).getLastHurtByMobTimestamp() < entity.tickCount - 2) {
                    entity.hurt(DamageSource.mobAttack(this), 5.0F);
                    this.doEnchantDamageEffects(this, entity);
                }
            }
        }

    }

    private void hurt(List<Entity> list) {
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            Entity entity = (Entity)var2.next();
            if (entity instanceof LivingEntity) {
                entity.hurt(DamageSource.mobAttack(this), 10.0F);
                this.doEnchantDamageEffects(this, entity);
            }
        }

    }

    private float rotWrap(double d) {
        return (float)Mth.wrapDegrees(d);
    }

    private boolean checkWalls(AABB aABB) {
        int i = Mth.floor(aABB.minX);
        int j = Mth.floor(aABB.minY);
        int k = Mth.floor(aABB.minZ);
        int l = Mth.floor(aABB.maxX);
        int m = Mth.floor(aABB.maxY);
        int n = Mth.floor(aABB.maxZ);
        boolean bl = false;
        boolean bl2 = false;

        for(int o = i; o <= l; ++o) {
            for(int p = j; p <= m; ++p) {
                for(int q = k; q <= n; ++q) {
                    BlockPos blockPos = new BlockPos(o, p, q);
                    BlockState blockState = this.level.getBlockState(blockPos);
                    Block block = blockState.getBlock();
                    if (!blockState.isAir() && blockState.getMaterial() != Material.FIRE) {
                        if (this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && !BlockTags.DRAGON_IMMUNE.contains(block)) {
                            bl2 = this.level.removeBlock(blockPos, false) || bl2;
                        } else {
                            bl = true;
                        }
                    }
                }
            }
        }

        if (bl2) {
            BlockPos blockPos2 = new BlockPos(i + this.random.nextInt(l - i + 1), j + this.random.nextInt(m - j + 1), k + this.random.nextInt(n - k + 1));
            this.level.levelEvent(2008, blockPos2, 0);
        }

        return bl;
    }

    public boolean hurt(EnderDragonPart enderDragonPart, DamageSource damageSource, float f) {
        if (this.phaseManager.getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            return false;
        } else {
            f = this.phaseManager.getCurrentPhase().onHurt(damageSource, f);
            if (enderDragonPart != this.head) {
                f = f / 4.0F + Math.min(f, 1.0F);
            }

            if (f < 0.01F) {
                return false;
            } else {
                if (damageSource.getEntity() instanceof Player || damageSource.isExplosion()) {
                    float g = this.getHealth();
                    this.reallyHurt(damageSource, f);
                    if (this.getHealth() <= 0.0F && !this.phaseManager.getCurrentPhase().isSitting()) {
                        this.setHealth(1.0F);
                        this.phaseManager.setPhase(EnderDragonPhase.DYING);
                    }

                    if (this.phaseManager.getCurrentPhase().isSitting()) {
                        this.sittingDamageReceived = (int)((float)this.sittingDamageReceived + (g - this.getHealth()));
                        if ((float)this.sittingDamageReceived > 0.25F * this.getMaxHealth()) {
                            this.sittingDamageReceived = 0;
                            this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
                        }
                    }
                }

                return true;
            }
        }
    }

    public boolean hurt(DamageSource damageSource, float f) {
        if (damageSource instanceof EntityDamageSource && ((EntityDamageSource)damageSource).isThorns()) {
            this.hurt(this.body, damageSource, f);
        }

        return false;
    }

    protected boolean reallyHurt(DamageSource damageSource, float f) {
        return super.hurt(damageSource, f);
    }

    public void kill() {
        this.remove();
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
            this.dragonFight.setDragonKilled(this);
        }

    }

    protected void tickDeath() {
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
        }

        ++this.dragonDeathTime;
        if (this.dragonDeathTime >= 180 && this.dragonDeathTime <= 200) {
            float f = (this.random.nextFloat() - 0.5F) * 8.0F;
            float g = (this.random.nextFloat() - 0.5F) * 4.0F;
            float h = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + 2.0 + (double)g, this.getZ() + (double)h, 0.0, 0.0, 0.0);
        }

        boolean bl = this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
        int i = 500;
        if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
            i = 12000;
        }

        if (!this.level.isClientSide) {
            if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0 && bl) {
                this.dropExperience(Mth.floor((float)i * 0.08F));
            }

            if (this.dragonDeathTime == 1 && !this.isSilent()) {
                this.level.globalLevelEvent(1028, this.blockPosition(), 0);
            }
        }

        this.move(MoverType.SELF, new Vec3(0.0, 0.10000000149011612, 0.0));
        this.yRot += 20.0F;
        this.yBodyRot = this.yRot;
        if (this.dragonDeathTime == 200 && !this.level.isClientSide) {
            if (bl) {
                this.dropExperience(Mth.floor((float)i * 0.2F));
            }

            if (this.dragonFight != null) {
                this.dragonFight.setDragonKilled(this);
            }

            this.remove();
        }

    }

    private void dropExperience(int i) {
        while(i > 0) {
            int j = ExperienceOrb.getExperienceValue(i);
            i -= j;
            this.level.addFreshEntity(new ExperienceOrb(this.level, this.getX(), this.getY(), this.getZ(), j));
        }

    }

    public int findClosestNode() {
        if (this.nodes[0] == null) {
            for(int i = 0; i < 24; ++i) {
                int j = 5;
                int n;
                int o;
                if (i < 12) {
                    n = Mth.floor(60.0F * Mth.cos(2.0F * (-3.1415927F + 0.2617994F * (float)i)));
                    o = Mth.floor(60.0F * Mth.sin(2.0F * (-3.1415927F + 0.2617994F * (float)i)));
                } else {
                    int k;
                    if (i < 20) {
                        k = i - 12;
                        n = Mth.floor(40.0F * Mth.cos(2.0F * (-3.1415927F + 0.3926991F * (float)k)));
                        o = Mth.floor(40.0F * Mth.sin(2.0F * (-3.1415927F + 0.3926991F * (float)k)));
                        j += 10;
                    } else {
                        k = i - 20;
                        n = Mth.floor(20.0F * Mth.cos(2.0F * (-3.1415927F + 0.7853982F * (float)k)));
                        o = Mth.floor(20.0F * Mth.sin(2.0F * (-3.1415927F + 0.7853982F * (float)k)));
                    }
                }

                int r = Math.max(this.level.getSeaLevel() + 10, this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(n, 0, o)).getY() + j);
                this.nodes[i] = new Node(n, r, o);
            }

            this.nodeAdjacency[0] = 6146;
            this.nodeAdjacency[1] = 8197;
            this.nodeAdjacency[2] = 8202;
            this.nodeAdjacency[3] = 16404;
            this.nodeAdjacency[4] = 32808;
            this.nodeAdjacency[5] = 32848;
            this.nodeAdjacency[6] = 65696;
            this.nodeAdjacency[7] = 131392;
            this.nodeAdjacency[8] = 131712;
            this.nodeAdjacency[9] = 263424;
            this.nodeAdjacency[10] = 526848;
            this.nodeAdjacency[11] = 525313;
            this.nodeAdjacency[12] = 1581057;
            this.nodeAdjacency[13] = 3166214;
            this.nodeAdjacency[14] = 2138120;
            this.nodeAdjacency[15] = 6373424;
            this.nodeAdjacency[16] = 4358208;
            this.nodeAdjacency[17] = 12910976;
            this.nodeAdjacency[18] = 9044480;
            this.nodeAdjacency[19] = 9706496;
            this.nodeAdjacency[20] = 15216640;
            this.nodeAdjacency[21] = 13688832;
            this.nodeAdjacency[22] = 11763712;
            this.nodeAdjacency[23] = 8257536;
        }

        return this.findClosestNode(this.getX(), this.getY(), this.getZ());
    }

    public int findClosestNode(double d, double e, double f) {
        float g = 10000.0F;
        int i = 0;
        Node node = new Node(Mth.floor(d), Mth.floor(e), Mth.floor(f));
        int j = 0;
        if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
            j = 12;
        }

        for(int k = j; k < 24; ++k) {
            if (this.nodes[k] != null) {
                float h = this.nodes[k].distanceToSqr(node);
                if (h < g) {
                    g = h;
                    i = k;
                }
            }
        }

        return i;
    }

    @Nullable
    public Path findPath(int i, int j, @Nullable Node node) {
        Node node4;
        for(int k = 0; k < 24; ++k) {
            node4 = this.nodes[k];
            node4.closed = false;
            node4.f = 0.0F;
            node4.g = 0.0F;
            node4.h = 0.0F;
            node4.cameFrom = null;
            node4.heapIdx = -1;
        }

        Node node3 = this.nodes[i];
        node4 = this.nodes[j];
        node3.g = 0.0F;
        node3.h = node3.distanceTo(node4);
        node3.f = node3.h;
        this.openSet.clear();
        this.openSet.insert(node3);
        Node node5 = node3;
        int l = 0;
        if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
            l = 12;
        }

        while(!this.openSet.isEmpty()) {
            Node node6 = this.openSet.pop();
            if (node6.equals(node4)) {
                if (node != null) {
                    node.cameFrom = node4;
                    node4 = node;
                }

                return this.reconstructPath(node3, node4);
            }

            if (node6.distanceTo(node4) < node5.distanceTo(node4)) {
                node5 = node6;
            }

            node6.closed = true;
            int m = 0;

            int o;
            for(o = 0; o < 24; ++o) {
                if (this.nodes[o] == node6) {
                    m = o;
                    break;
                }
            }

            for(o = l; o < 24; ++o) {
                if ((this.nodeAdjacency[m] & 1 << o) > 0) {
                    Node node7 = this.nodes[o];
                    if (!node7.closed) {
                        float f = node6.g + node6.distanceTo(node7);
                        if (!node7.inOpenSet() || f < node7.g) {
                            node7.cameFrom = node6;
                            node7.g = f;
                            node7.h = node7.distanceTo(node4);
                            if (node7.inOpenSet()) {
                                this.openSet.changeCost(node7, node7.g + node7.h);
                            } else {
                                node7.f = node7.g + node7.h;
                                this.openSet.insert(node7);
                            }
                        }
                    }
                }
            }
        }

        if (node5 == node3) {
            return null;
        } else {
            LOGGER.debug((String)"Failed to find path from {} to {}", (Object)i, (Object)j);
            if (node != null) {
                node.cameFrom = node5;
                node5 = node;
            }

            return this.reconstructPath(node3, node5);
        }
    }

    private Path reconstructPath(Node node, Node node2) {
        List<Node> list = Lists.newArrayList();
        Node node3 = node2;
        list.add(0, node2);

        while(node3.cameFrom != null) {
            node3 = node3.cameFrom;
            list.add(0, node3);
        }

        return new Path(list, new BlockPos(node2.x, node2.y, node2.z), true);
    }

    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putInt("DragonPhase", this.phaseManager.getCurrentPhase().getPhase().getId());
    }

    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        if (compoundTag.contains("DragonPhase")) {
            this.phaseManager.setPhase(EnderDragonPhase.getById(compoundTag.getInt("DragonPhase")));
        }

    }

    public void checkDespawn() {
    }

    public EnderDragonPart[] getSubEntities() {
        return this.subEntities;
    }

    public boolean isPickable() {
        return false;
    }

    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    protected float getSoundVolume() {
        return 5.0F;
    }

    @Environment(EnvType.CLIENT)
    public float getHeadPartYOffset(int i, double[] ds, double[] es) {
        DragonPhaseInstance dragonPhaseInstance = this.phaseManager.getCurrentPhase();
        EnderDragonPhase<? extends DragonPhaseInstance> enderDragonPhase = dragonPhaseInstance.getPhase();
        double h;
        if (enderDragonPhase != EnderDragonPhase.LANDING && enderDragonPhase != EnderDragonPhase.TAKEOFF) {
            if (dragonPhaseInstance.isSitting()) {
                h = (double)i;
            } else if (i == 6) {
                h = 0.0;
            } else {
                h = es[1] - ds[1];
            }
        } else {
            BlockPos blockPos = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.END_PODIUM_LOCATION);
            float f = Math.max(Mth.sqrt(blockPos.distSqr(this.position(), true)) / 4.0F, 1.0F);
            h = (double)((float)i / f);
        }

        return (float)h;
    }

    public Vec3 getHeadLookVector(float f) {
        DragonPhaseInstance dragonPhaseInstance = this.phaseManager.getCurrentPhase();
        EnderDragonPhase<? extends DragonPhaseInstance> enderDragonPhase = dragonPhaseInstance.getPhase();
        Vec3 vec32;
        float l;
        if (enderDragonPhase != EnderDragonPhase.LANDING && enderDragonPhase != EnderDragonPhase.TAKEOFF) {
            if (dragonPhaseInstance.isSitting()) {
                float k = this.xRot;
                l = 1.5F;
                this.xRot = -45.0F;
                vec32 = this.getViewVector(f);
                this.xRot = k;
            } else {
                vec32 = this.getViewVector(f);
            }
        } else {
            BlockPos blockPos = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.END_PODIUM_LOCATION);
            l = Math.max(Mth.sqrt(blockPos.distSqr(this.position(), true)) / 4.0F, 1.0F);
            float h = 6.0F / l;
            float i = this.xRot;
            float j = 1.5F;
            this.xRot = -h * 1.5F * 5.0F;
            vec32 = this.getViewVector(f);
            this.xRot = i;
        }

        return vec32;
    }

    public void onCrystalDestroyed(EndCrystal endCrystal, BlockPos blockPos, DamageSource damageSource) {
        Player player2;
        if (damageSource.getEntity() instanceof Player) {
            player2 = (Player)damageSource.getEntity();
        } else {
            player2 = this.level.getNearestPlayer(CRYSTAL_DESTROY_TARGETING, (double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ());
        }

        if (endCrystal == this.nearestCrystal) {
            this.hurt(this.head, DamageSource.explosion((LivingEntity)player2), 10.0F);
        }

        this.phaseManager.getCurrentPhase().onCrystalDestroyed(endCrystal, blockPos, damageSource, player2);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        if (DATA_PHASE.equals(entityDataAccessor) && this.level.isClientSide) {
            this.phaseManager.setPhase(EnderDragonPhase.getById((Integer)this.getEntityData().get(DATA_PHASE)));
        }

        super.onSyncedDataUpdated(entityDataAccessor);
    }

    public EnderDragonPhaseManager getPhaseManager() {
        return this.phaseManager;
    }

    @Nullable
    public EndDragonFight getDragonFight() {
        return this.dragonFight;
    }

    public boolean addEffect(MobEffectInstance mobEffectInstance) {
        return false;
    }

    protected boolean canRide(Entity entity) {
        return false;
    }

    public boolean canChangeDimensions() {
        return false;
    }

    static {
        DATA_PHASE = SynchedEntityData.defineId(EnderDragon.class, EntityDataSerializers.INT);
        CRYSTAL_DESTROY_TARGETING = (new TargetingConditions()).range(64.0);
    }
}


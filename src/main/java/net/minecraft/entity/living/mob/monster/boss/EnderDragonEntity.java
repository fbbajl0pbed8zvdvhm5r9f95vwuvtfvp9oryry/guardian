package net.minecraft.entity.living.mob.monster.boss;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = Boss.class))
public class EnderDragonEntity extends MobEntity implements Boss, EnderDragon, Monster {
    public double targetX;
    public double targetY;
    public double targetZ;
    public double[][] circularSegmentBuffer = new double[64][3];
    public int latestSegment = -1;
    public EnderDragonPart[] parts;
    public EnderDragonPart head;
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

    public EnderDragonEntity(World var1) {
        super(var1);
        this.parts = new EnderDragonPart[]{
            this.head = new EnderDragonPart(this, "head", 6.0F, 6.0F),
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
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(200.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
    }

    public double[] getSegmentProperties(int var1, float var2) {
        if (this.getHealth() <= 0.0F) {
            var2 = 0.0F;
        }

        var2 = 1.0F - var2;
        int var3 = this.latestSegment - var1 * 1 & 63;
        int var4 = this.latestSegment - var1 * 1 - 1 & 63;
        double[] var5 = new double[3];
        double var6 = this.circularSegmentBuffer[var3][0];
        double var8 = MathHelper.wrapDegrees(this.circularSegmentBuffer[var4][0] - var6);
        var5[0] = var6 + var8 * var2;
        var6 = this.circularSegmentBuffer[var3][1];
        var8 = this.circularSegmentBuffer[var4][1] - var6;
        var5[1] = var6 + var8 * var2;
        var5[2] = this.circularSegmentBuffer[var3][2] + (this.circularSegmentBuffer[var4][2] - this.circularSegmentBuffer[var3][2]) * var2;
        return var5;
    }

    @Override
    public void mobTick() {
        if (this.world.isMultiplayer) {
            float var1 = MathHelper.cos(this.wingPosition * (float) Math.PI * 2.0F);
            float var2 = MathHelper.cos(this.lastWingPosition * (float) Math.PI * 2.0F);
            if (var2 <= -0.3F && var1 >= -0.3F) {
                this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.wings", 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false, SoundCategory.MOBS);
            }
        }

        this.lastWingPosition = this.wingPosition;
        if (this.getHealth() <= 0.0F) {
            float var27 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var32 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var33 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle("largeexplode", this.x + var27, this.y + 2.0 + var32, this.z + var33, 0.0, 0.0, 0.0);
        } else {
            this.tickEndCrystalInteraction();
            float var25 = 0.2F / (MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 10.0F + 1.0F);
            var25 *= (float)Math.pow(2.0, this.velocityY);
            if (this.restrictMovement) {
                this.wingPosition += var25 * 0.5F;
            } else {
                this.wingPosition += var25;
            }

            this.yaw = MathHelper.wrapDegrees(this.yaw);
            if (this.latestSegment < 0) {
                for (int var28 = 0; var28 < this.circularSegmentBuffer.length; var28++) {
                    this.circularSegmentBuffer[var28][0] = this.yaw;
                    this.circularSegmentBuffer[var28][1] = this.y;
                }
            }

            if (++this.latestSegment == this.circularSegmentBuffer.length) {
                this.latestSegment = 0;
            }

            this.circularSegmentBuffer[this.latestSegment][0] = this.yaw;
            this.circularSegmentBuffer[this.latestSegment][1] = this.y;
            if (this.world.isMultiplayer) {
                if (this.lerpSteps > 0) {
                    double var29 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                    double var4 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                    double var6 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                    double var8 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                    this.yaw = (float)(this.yaw + var8 / this.lerpSteps);
                    this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                    this.lerpSteps--;
                    this.setPosition(var29, var4, var6);
                    this.setRotation(this.yaw, this.pitch);
                }
            } else {
                double var30 = this.targetX - this.x;
                double var34 = this.targetY - this.y;
                double var37 = this.targetZ - this.z;
                double var39 = var30 * var30 + var34 * var34 + var37 * var37;
                if (this.target != null) {
                    this.targetX = this.target.x;
                    this.targetZ = this.target.z;
                    double var10 = this.targetX - this.x;
                    double var12 = this.targetZ - this.z;
                    double var14 = Math.sqrt(var10 * var10 + var12 * var12);
                    double var16 = 0.4F + var14 / 80.0 - 1.0;
                    if (var16 > 10.0) {
                        var16 = 10.0;
                    }

                    this.targetY = this.target.shape.minY + var16;
                } else {
                    this.targetX = this.targetX + this.random.nextGaussian() * 2.0;
                    this.targetZ = this.targetZ + this.random.nextGaussian() * 2.0;
                }

                if (this.needsNewTarget || var39 < 100.0 || var39 > 22500.0 || this.collidingHorizontally || this.collidingVertically) {
                    this.chooseTarget();
                }

                var34 /= MathHelper.sqrt(var30 * var30 + var37 * var37);
                float var42 = 0.6F;
                if (var34 < -var42) {
                    var34 = -var42;
                }

                if (var34 > var42) {
                    var34 = var42;
                }

                this.velocityY += var34 * 0.1F;
                this.yaw = MathHelper.wrapDegrees(this.yaw);
                double var11 = 180.0 - Math.atan2(var30, var37) * 180.0 / (float) Math.PI;
                double var13 = MathHelper.wrapDegrees(var11 - this.yaw);
                if (var13 > 50.0) {
                    var13 = 50.0;
                }

                if (var13 < -50.0) {
                    var13 = -50.0;
                }

                Vec3d var15 = this.world.getVec3dPool().create(this.targetX - this.x, this.targetY - this.y, this.targetZ - this.z).normalize();
                Vec3d var51 = this.world
                    .getVec3dPool()
                    .create(MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), this.velocityY, -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F))
                    .normalize();
                float var17 = (float)(var51.dot(var15) + 0.5) / 1.5F;
                if (var17 < 0.0F) {
                    var17 = 0.0F;
                }

                this.rotationSpeed *= 0.8F;
                float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0F + 1.0F;
                double var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0 + 1.0;
                if (var19 > 40.0) {
                    var19 = 40.0;
                }

                this.rotationSpeed = (float)(this.rotationSpeed + var13 * (0.7F / var19 / var18));
                this.yaw = this.yaw + this.rotationSpeed * 0.1F;
                float var21 = (float)(2.0 / (var19 + 1.0));
                float var22 = 0.06F;
                this.updateVelocity(0.0F, -1.0F, var22 * (var17 * var21 + (1.0F - var21)));
                if (this.restrictMovement) {
                    this.move(this.velocityX * 0.8F, this.velocityY * 0.8F, this.velocityZ * 0.8F);
                } else {
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                }

                Vec3d var23 = this.world.getVec3dPool().create(this.velocityX, this.velocityY, this.velocityZ).normalize();
                float var24 = (float)(var23.dot(var51) + 1.0) / 2.0F;
                var24 = 0.8F + 0.15F * var24;
                this.velocityX *= var24;
                this.velocityZ *= var24;
                this.velocityY *= 0.91F;
            }

            this.bodyYaw = this.yaw;
            this.head.width = this.head.height = 3.0F;
            this.tailBase.width = this.tailBase.height = 2.0F;
            this.tailMiddle.width = this.tailMiddle.height = 2.0F;
            this.tailEnd.width = this.tailEnd.height = 2.0F;
            this.body.height = 3.0F;
            this.body.width = 5.0F;
            this.rightWing.height = 2.0F;
            this.rightWing.width = 4.0F;
            this.leftWing.height = 3.0F;
            this.leftWing.width = 4.0F;
            float var31 = (float)(this.getSegmentProperties(5, 1.0F)[1] - this.getSegmentProperties(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
            float var3 = MathHelper.cos(var31);
            float var36 = -MathHelper.sin(var31);
            float var5 = this.yaw * (float) Math.PI / 180.0F;
            float var38 = MathHelper.sin(var5);
            float var7 = MathHelper.cos(var5);
            this.body.tick();
            this.body.setPositionAndAngles(this.x + var38 * 0.5F, this.y, this.z - var7 * 0.5F, 0.0F, 0.0F);
            this.rightWing.tick();
            this.rightWing.setPositionAndAngles(this.x + var7 * 4.5F, this.y + 2.0, this.z + var38 * 4.5F, 0.0F, 0.0F);
            this.leftWing.tick();
            this.leftWing.setPositionAndAngles(this.x - var7 * 4.5F, this.y + 2.0, this.z - var38 * 4.5F, 0.0F, 0.0F);
            if (!this.world.isMultiplayer && this.damagedTimer == 0) {
                this.flingMobs(this.world.getEntities(this, this.rightWing.shape.grown(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0)));
                this.flingMobs(this.world.getEntities(this, this.leftWing.shape.grown(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0)));
                this.damageMobs(this.world.getEntities(this, this.head.shape.grown(1.0, 1.0, 1.0)));
            }

            double[] var40 = this.getSegmentProperties(5, 1.0F);
            double[] var9 = this.getSegmentProperties(0, 1.0F);
            float var43 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F - this.rotationSpeed * 0.01F);
            float var45 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F - this.rotationSpeed * 0.01F);
            this.head.tick();
            this.head
                .setPositionAndAngles(
                    this.x + var43 * 5.5F * var3, this.y + (var9[1] - var40[1]) * 1.0 + var36 * 5.5F, this.z - var45 * 5.5F * var3, 0.0F, 0.0F
                );

            for (int var41 = 0; var41 < 3; var41++) {
                EnderDragonPart var44 = null;
                if (var41 == 0) {
                    var44 = this.tailBase;
                }

                if (var41 == 1) {
                    var44 = this.tailMiddle;
                }

                if (var41 == 2) {
                    var44 = this.tailEnd;
                }

                double[] var46 = this.getSegmentProperties(12 + var41 * 2, 1.0F);
                float var47 = this.yaw * (float) Math.PI / 180.0F + this.wrapAngle(var46[0] - var40[0]) * (float) Math.PI / 180.0F * 1.0F;
                float var48 = MathHelper.sin(var47);
                float var49 = MathHelper.cos(var47);
                float var50 = 1.5F;
                float var52 = (var41 + 1) * 2.0F;
                var44.tick();
                var44.setPositionAndAngles(
                    this.x - (var38 * var50 + var48 * var52) * var3,
                    this.y + (var46[1] - var40[1]) * 1.0 - (var52 + var50) * var36 + 1.5,
                    this.z + (var7 * var50 + var49 * var52) * var3,
                    0.0F,
                    0.0F
                );
            }

            if (!this.world.isMultiplayer) {
                this.restrictMovement = this.destroyBlocks(this.head.shape) | this.destroyBlocks(this.body.shape);
            }
        }
    }

    private void tickEndCrystalInteraction() {
        if (this.connectedCrystal != null) {
            if (this.connectedCrystal.removed) {
                if (!this.world.isMultiplayer) {
                    this.takeDamage(this.head, DamageSource.explosion(null), 10.0F);
                }

                this.connectedCrystal = null;
            } else if (this.ticks % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0F);
            }
        }

        if (this.random.nextInt(10) == 0) {
            float var1 = 32.0F;
            List var2 = this.world.getEntitiesOfType(EnderCrystalEntity.class, this.shape.grown(var1, var1, var1));
            EnderCrystalEntity var3 = null;
            double var4 = Double.MAX_VALUE;

            for (EnderCrystalEntity var7 : var2) {
                double var8 = var7.squaredDistanceTo(this);
                if (var8 < var4) {
                    var4 = var8;
                    var3 = var7;
                }
            }

            this.connectedCrystal = var3;
        }
    }

    private void flingMobs(List var1) {
        double var2 = (this.body.shape.minX + this.body.shape.maxX) / 2.0;
        double var4 = (this.body.shape.minZ + this.body.shape.maxZ) / 2.0;

        for (Entity var7 : var1) {
            if (var7 instanceof LivingEntity) {
                double var8 = var7.x - var2;
                double var10 = var7.z - var4;
                double var12 = var8 * var8 + var10 * var10;
                var7.addVelocity(var8 / var12 * 4.0, 0.2F, var10 / var12 * 4.0);
            }
        }
    }

    private void damageMobs(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            Entity var3 = (Entity)var1.get(var2);
            if (var3 instanceof LivingEntity) {
                var3.takeDamage(DamageSource.mob(this), 10.0F);
            }
        }
    }

    private void chooseTarget() {
        this.needsNewTarget = false;
        if (this.random.nextInt(2) == 0 && !this.world.players.isEmpty()) {
            this.target = (Entity)this.world.players.get(this.random.nextInt(this.world.players.size()));
        } else {
            boolean var1 = false;

            do {
                this.targetX = 0.0;
                this.targetY = 70.0F + this.random.nextFloat() * 50.0F;
                this.targetZ = 0.0;
                this.targetX = this.targetX + (this.random.nextFloat() * 120.0F - 60.0F);
                this.targetZ = this.targetZ + (this.random.nextFloat() * 120.0F - 60.0F);
                double var2 = this.x - this.targetX;
                double var4 = this.y - this.targetY;
                double var6 = this.z - this.targetZ;
                var1 = var2 * var2 + var4 * var4 + var6 * var6 > 100.0;
            } while (!var1);

            this.target = null;
        }
    }

    private float wrapAngle(double var1) {
        return (float)MathHelper.wrapDegrees(var1);
    }

    private boolean destroyBlocks(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.minY);
        int var4 = MathHelper.floor(var1.minZ);
        int var5 = MathHelper.floor(var1.maxX);
        int var6 = MathHelper.floor(var1.maxY);
        int var7 = MathHelper.floor(var1.maxZ);
        boolean var8 = false;
        boolean var9 = false;

        for (int var10 = var2; var10 <= var5; var10++) {
            for (int var11 = var3; var11 <= var6; var11++) {
                for (int var12 = var4; var12 <= var7; var12++) {
                    Block var13 = this.world.getBlock(var10, var11, var12);
                    if (var13.getMaterial() != Material.AIR) {
                        if (var13 != Blocks.OBSIDIAN
                            && var13 != Blocks.END_STONE
                            && var13 != Blocks.BEDROCK
                            && this.world.getGameRules().getBoolean("mobGriefing")) {
                            var9 = this.world.removeBlock(var10, var11, var12) || var9;
                        } else {
                            var8 = true;
                        }
                    }
                }
            }
        }

        if (var9) {
            double var16 = var1.minX + (var1.maxX - var1.minX) * this.random.nextFloat();
            double var17 = var1.minY + (var1.maxY - var1.minY) * this.random.nextFloat();
            double var14 = var1.minZ + (var1.maxZ - var1.minZ) * this.random.nextFloat();
            this.world.addParticle("largeexplode", var16, var17, var14, 0.0, 0.0, 0.0);
        }

        return var8;
    }

    @Override
    public boolean takeDamage(EnderDragonPart var1, DamageSource var2, float var3) {
        if (var1 != this.head) {
            var3 = var3 / 4.0F + 1.0F;
        }

        float var4 = this.yaw * (float) Math.PI / 180.0F;
        float var5 = MathHelper.sin(var4);
        float var6 = MathHelper.cos(var4);
        this.targetX = this.x + var5 * 5.0F + (this.random.nextFloat() - 0.5F) * 2.0F;
        this.targetY = this.y + this.random.nextFloat() * 3.0F + 1.0;
        this.targetZ = this.z - var6 * 5.0F + (this.random.nextFloat() - 0.5F) * 2.0F;
        this.target = null;
        if (var2.getAttacker() instanceof PlayerEntity || var2.isExplosive()) {
            this.damageDragon(var2, var3);
        }

        return true;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return false;
    }

    protected boolean damageDragon(DamageSource var1, float var2) {
        return super.takeDamage(var1, var2);
    }

    @Override
    protected void tickPostDeath() {
        this.ticksSinceDeath++;
        if (this.ticksSinceDeath >= 180 && this.ticksSinceDeath <= 200) {
            float var1 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var2 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var3 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle("hugeexplosion", this.x + var1, this.y + 2.0 + var2, this.z + var3, 0.0, 0.0, 0.0);
        }

        if (!this.world.isMultiplayer) {
            if (this.ticksSinceDeath > 150 && this.ticksSinceDeath % 5 == 0) {
                int var4 = 1000;

                while (var4 > 0) {
                    int var6 = ExperienceOrbEntity.roundSize(var4);
                    var4 -= var6;
                    this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var6));
                }
            }

            if (this.ticksSinceDeath == 1) {
                this.world.doGlobalEvent(1018, (int)this.x, (int)this.y, (int)this.z, 0);
            }
        }

        this.move(0.0, 0.1F, 0.0);
        this.bodyYaw = this.yaw += 20.0F;
        if (this.ticksSinceDeath == 200 && !this.world.isMultiplayer) {
            int var5 = 2000;

            while (var5 > 0) {
                int var7 = ExperienceOrbEntity.roundSize(var5);
                var5 -= var7;
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var7));
            }

            this.createPortal(MathHelper.floor(this.x), MathHelper.floor(this.z));
            this.remove();
        }
    }

    private void createPortal(int var1, int var2) {
        byte var3 = 64;
        EndPortalBlock.forcePlace = true;
        byte var4 = 4;

        for (int var5 = var3 - 1; var5 <= var3 + 32; var5++) {
            for (int var6 = var1 - var4; var6 <= var1 + var4; var6++) {
                for (int var7 = var2 - var4; var7 <= var2 + var4; var7++) {
                    double var8 = var6 - var1;
                    double var10 = var7 - var2;
                    double var12 = var8 * var8 + var10 * var10;
                    if (var12 <= (var4 - 0.5) * (var4 - 0.5)) {
                        if (var5 < var3) {
                            if (var12 <= (var4 - 1 - 0.5) * (var4 - 1 - 0.5)) {
                                this.world.setBlock(var6, var5, var7, Blocks.BEDROCK);
                            }
                        } else if (var5 > var3) {
                            this.world.setBlock(var6, var5, var7, Block.byId(0));
                        } else if (var12 > (var4 - 1 - 0.5) * (var4 - 1 - 0.5)) {
                            this.world.setBlock(var6, var5, var7, Blocks.BEDROCK);
                        } else {
                            this.world.setBlock(var6, var5, var7, Blocks.END_PORTAL);
                        }
                    }
                }
            }
        }

        this.world.setBlock(var1, var3 + 0, var2, Blocks.BEDROCK);
        this.world.setBlock(var1, var3 + 1, var2, Blocks.BEDROCK);
        this.world.setBlock(var1, var3 + 2, var2, Blocks.BEDROCK);
        this.world.setBlock(var1 - 1, var3 + 2, var2, Blocks.TORCH);
        this.world.setBlock(var1 + 1, var3 + 2, var2, Blocks.TORCH);
        this.world.setBlock(var1, var3 + 2, var2 - 1, Blocks.TORCH);
        this.world.setBlock(var1, var3 + 2, var2 + 1, Blocks.TORCH);
        this.world.setBlock(var1, var3 + 3, var2, Blocks.BEDROCK);
        this.world.setBlock(var1, var3 + 4, var2, Blocks.DRAGON_EGG);
        EndPortalBlock.forcePlace = false;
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
}


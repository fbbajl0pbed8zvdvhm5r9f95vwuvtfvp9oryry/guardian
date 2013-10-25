package net.minecraft.entity.boss.dragon;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MultipartEntityProvider;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBarProvider;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = BossBarProvider.class))
public class EnderDragonEntity extends MobEntity implements BossBarProvider, MultipartEntityProvider, Monster {
    public double field_3742;
    public double field_3751;
    public double field_3752;
    public double[][] segmentCircularBuffer = new double[64][3];
    public int latestSegment = -1;
    public EnderDragonPart[] parts;
    public EnderDragonPart partHead;
    public EnderDragonPart partBody;
    public EnderDragonPart partTail1;
    public EnderDragonPart partTail2;
    public EnderDragonPart partTail3;
    public EnderDragonPart partWingRight;
    public EnderDragonPart partWingLeft;
    public float prevWingPosition;
    public float wingPosition;
    public boolean field_3744;
    public boolean field_3745;
    private Entity target;
    public int field_3746;
    public EndCrystalEntity connectedCrystal;

    public EnderDragonEntity(World var1) {
        super(var1);
        this.parts = new EnderDragonPart[]{
            this.partHead = new EnderDragonPart(this, "head", 6.0F, 6.0F),
            this.partBody = new EnderDragonPart(this, "body", 8.0F, 8.0F),
            this.partTail1 = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.partTail2 = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.partTail3 = new EnderDragonPart(this, "tail", 4.0F, 4.0F),
            this.partWingRight = new EnderDragonPart(this, "wing", 4.0F, 4.0F),
            this.partWingLeft = new EnderDragonPart(this, "wing", 4.0F, 4.0F)
        };
        this.setHealth(this.getMaxHealth());
        this.setBounds(16.0F, 8.0F);
        this.noClip = true;
        this.isFireImmune = true;
        this.field_3751 = 100.0;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(200.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
    }

    public double[] getSegmentProperties(int var1, float var2) {
        if (this.getHealth() <= 0.0F) {
            var2 = 0.0F;
        }

        var2 = 1.0F - var2;
        int var3 = this.latestSegment - var1 * 1 & 63;
        int var4 = this.latestSegment - var1 * 1 - 1 & 63;
        double[] var5 = new double[3];
        double var6 = this.segmentCircularBuffer[var3][0];
        double var8 = MathHelper.wrapDegrees(this.segmentCircularBuffer[var4][0] - var6);
        var5[0] = var6 + var8 * var2;
        var6 = this.segmentCircularBuffer[var3][1];
        var8 = this.segmentCircularBuffer[var4][1] - var6;
        var5[1] = var6 + var8 * var2;
        var5[2] = this.segmentCircularBuffer[var3][2] + (this.segmentCircularBuffer[var4][2] - this.segmentCircularBuffer[var3][2]) * var2;
        return var5;
    }

    @Override
    public void tickMovement() {
        if (this.world.isClient) {
            float var1 = MathHelper.cos(this.wingPosition * (float) Math.PI * 2.0F);
            float var2 = MathHelper.cos(this.prevWingPosition * (float) Math.PI * 2.0F);
            if (var2 <= -0.3F && var1 >= -0.3F) {
                this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.wings", 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false);
            }
        }

        this.prevWingPosition = this.wingPosition;
        if (this.getHealth() <= 0.0F) {
            float var27 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var32 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var33 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.spawnParticle("largeexplode", this.x + var27, this.y + 2.0 + var32, this.z + var33, 0.0, 0.0, 0.0);
        } else {
            this.tickWithEndCrystals();
            float var25 = 0.2F / (MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 10.0F + 1.0F);
            var25 *= (float)Math.pow(2.0, this.velocityY);
            if (this.field_3745) {
                this.wingPosition += var25 * 0.5F;
            } else {
                this.wingPosition += var25;
            }

            this.yaw = MathHelper.wrapDegrees(this.yaw);
            if (this.latestSegment < 0) {
                for (int var28 = 0; var28 < this.segmentCircularBuffer.length; var28++) {
                    this.segmentCircularBuffer[var28][0] = this.yaw;
                    this.segmentCircularBuffer[var28][1] = this.y;
                }
            }

            if (++this.latestSegment == this.segmentCircularBuffer.length) {
                this.latestSegment = 0;
            }

            this.segmentCircularBuffer[this.latestSegment][0] = this.yaw;
            this.segmentCircularBuffer[this.latestSegment][1] = this.y;
            if (this.world.isClient) {
                if (this.bodyTrackingIncrements > 0) {
                    double var29 = this.x + (this.serverX - this.x) / this.bodyTrackingIncrements;
                    double var4 = this.y + (this.serverY - this.y) / this.bodyTrackingIncrements;
                    double var6 = this.z + (this.serverZ - this.z) / this.bodyTrackingIncrements;
                    double var8 = MathHelper.wrapDegrees(this.serverYaw - this.yaw);
                    this.yaw = (float)(this.yaw + var8 / this.bodyTrackingIncrements);
                    this.pitch = (float)(this.pitch + (this.serverPitch - this.pitch) / this.bodyTrackingIncrements);
                    this.bodyTrackingIncrements--;
                    this.updatePosition(var29, var4, var6);
                    this.setRotation(this.yaw, this.pitch);
                }
            } else {
                double var30 = this.field_3742 - this.x;
                double var34 = this.field_3751 - this.y;
                double var37 = this.field_3752 - this.z;
                double var39 = var30 * var30 + var34 * var34 + var37 * var37;
                if (this.target != null) {
                    this.field_3742 = this.target.x;
                    this.field_3752 = this.target.z;
                    double var10 = this.field_3742 - this.x;
                    double var12 = this.field_3752 - this.z;
                    double var14 = Math.sqrt(var10 * var10 + var12 * var12);
                    double var16 = 0.4F + var14 / 80.0 - 1.0;
                    if (var16 > 10.0) {
                        var16 = 10.0;
                    }

                    this.field_3751 = this.target.boundingBox.minY + var16;
                } else {
                    this.field_3742 = this.field_3742 + this.random.nextGaussian() * 2.0;
                    this.field_3752 = this.field_3752 + this.random.nextGaussian() * 2.0;
                }

                if (this.field_3744 || var39 < 100.0 || var39 > 22500.0 || this.horizontalCollision || this.verticalCollision) {
                    this.method_2906();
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

                Vec3d var15 = this.world.method_22399().method_22408(this.field_3742 - this.x, this.field_3751 - this.y, this.field_3752 - this.z).normalize();
                Vec3d var51 = this.world
                    .method_22399()
                    .method_22408(MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), this.velocityY, -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F))
                    .normalize();
                float var17 = (float)(var51.dotProduct(var15) + 0.5) / 1.5F;
                if (var17 < 0.0F) {
                    var17 = 0.0F;
                }

                this.field_6782 *= 0.8F;
                float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0F + 1.0F;
                double var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0 + 1.0;
                if (var19 > 40.0) {
                    var19 = 40.0;
                }

                this.field_6782 = (float)(this.field_6782 + var13 * (0.7F / var19 / var18));
                this.yaw = this.yaw + this.field_6782 * 0.1F;
                float var21 = (float)(2.0 / (var19 + 1.0));
                float var22 = 0.06F;
                this.updateVelocity(0.0F, -1.0F, var22 * (var17 * var21 + (1.0F - var21)));
                if (this.field_3745) {
                    this.move(this.velocityX * 0.8F, this.velocityY * 0.8F, this.velocityZ * 0.8F);
                } else {
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                }

                Vec3d var23 = this.world.method_22399().method_22408(this.velocityX, this.velocityY, this.velocityZ).normalize();
                float var24 = (float)(var23.dotProduct(var51) + 1.0) / 2.0F;
                var24 = 0.8F + 0.15F * var24;
                this.velocityX *= var24;
                this.velocityZ *= var24;
                this.velocityY *= 0.91F;
            }

            this.bodyYaw = this.yaw;
            this.partHead.width = this.partHead.height = 3.0F;
            this.partTail1.width = this.partTail1.height = 2.0F;
            this.partTail2.width = this.partTail2.height = 2.0F;
            this.partTail3.width = this.partTail3.height = 2.0F;
            this.partBody.height = 3.0F;
            this.partBody.width = 5.0F;
            this.partWingRight.height = 2.0F;
            this.partWingRight.width = 4.0F;
            this.partWingLeft.height = 3.0F;
            this.partWingLeft.width = 4.0F;
            float var31 = (float)(this.getSegmentProperties(5, 1.0F)[1] - this.getSegmentProperties(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
            float var3 = MathHelper.cos(var31);
            float var36 = -MathHelper.sin(var31);
            float var5 = this.yaw * (float) Math.PI / 180.0F;
            float var38 = MathHelper.sin(var5);
            float var7 = MathHelper.cos(var5);
            this.partBody.tick();
            this.partBody.refreshPositionAndAngles(this.x + var38 * 0.5F, this.y, this.z - var7 * 0.5F, 0.0F, 0.0F);
            this.partWingRight.tick();
            this.partWingRight.refreshPositionAndAngles(this.x + var7 * 4.5F, this.y + 2.0, this.z + var38 * 4.5F, 0.0F, 0.0F);
            this.partWingLeft.tick();
            this.partWingLeft.refreshPositionAndAngles(this.x - var7 * 4.5F, this.y + 2.0, this.z - var38 * 4.5F, 0.0F, 0.0F);
            if (!this.world.isClient && this.hurtTime == 0) {
                this.launchLivingEntities(this.world.getEntitiesIn(this, this.partWingRight.boundingBox.expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
                this.launchLivingEntities(this.world.getEntitiesIn(this, this.partWingLeft.boundingBox.expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
                this.damageLivingEntities(this.world.getEntitiesIn(this, this.partHead.boundingBox.expand(1.0, 1.0, 1.0)));
            }

            double[] var40 = this.getSegmentProperties(5, 1.0F);
            double[] var9 = this.getSegmentProperties(0, 1.0F);
            float var43 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F - this.field_6782 * 0.01F);
            float var45 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F - this.field_6782 * 0.01F);
            this.partHead.tick();
            this.partHead
                .refreshPositionAndAngles(
                    this.x + var43 * 5.5F * var3, this.y + (var9[1] - var40[1]) * 1.0 + var36 * 5.5F, this.z - var45 * 5.5F * var3, 0.0F, 0.0F
                );

            for (int var41 = 0; var41 < 3; var41++) {
                EnderDragonPart var44 = null;
                if (var41 == 0) {
                    var44 = this.partTail1;
                }

                if (var41 == 1) {
                    var44 = this.partTail2;
                }

                if (var41 == 2) {
                    var44 = this.partTail3;
                }

                double[] var46 = this.getSegmentProperties(12 + var41 * 2, 1.0F);
                float var47 = this.yaw * (float) Math.PI / 180.0F + this.wrapYawChange(var46[0] - var40[0]) * (float) Math.PI / 180.0F * 1.0F;
                float var48 = MathHelper.sin(var47);
                float var49 = MathHelper.cos(var47);
                float var50 = 1.5F;
                float var52 = (var41 + 1) * 2.0F;
                var44.tick();
                var44.refreshPositionAndAngles(
                    this.x - (var38 * var50 + var48 * var52) * var3,
                    this.y + (var46[1] - var40[1]) * 1.0 - (var52 + var50) * var36 + 1.5,
                    this.z + (var7 * var50 + var49 * var52) * var3,
                    0.0F,
                    0.0F
                );
            }

            if (!this.world.isClient) {
                this.field_3745 = this.destroyBlocks(this.partHead.boundingBox) | this.destroyBlocks(this.partBody.boundingBox);
            }
        }
    }

    /**
     * Things to do every tick related to end crystals. The Ender Dragon:
     * 
     * * Disconnects from its crystal if it is removed
     * * If it is connected to a crystal, then heals every 10 ticks
     * * With a 1 in 10 chance each tick, searches for the nearest crystal and connects to it if present
     */
    private void tickWithEndCrystals() {
        if (this.connectedCrystal != null) {
            if (this.connectedCrystal.removed) {
                if (!this.world.isClient) {
                    this.setAngry(this.partHead, DamageSource.explosion(null), 10.0F);
                }

                this.connectedCrystal = null;
            } else if (this.ticksAlive % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 1.0F);
            }
        }

        if (this.random.nextInt(10) == 0) {
            float var1 = 32.0F;
            List var2 = this.world.getEntitiesInBox(EndCrystalEntity.class, this.boundingBox.expand(var1, var1, var1));
            EndCrystalEntity var3 = null;
            double var4 = Double.MAX_VALUE;

            for (EndCrystalEntity var7 : var2) {
                double var8 = var7.squaredDistanceTo(this);
                if (var8 < var4) {
                    var4 = var8;
                    var3 = var7;
                }
            }

            this.connectedCrystal = var3;
        }
    }

    private void launchLivingEntities(List var1) {
        double var2 = (this.partBody.boundingBox.minX + this.partBody.boundingBox.maxX) / 2.0;
        double var4 = (this.partBody.boundingBox.minZ + this.partBody.boundingBox.maxZ) / 2.0;

        for (Entity var7 : var1) {
            if (var7 instanceof LivingEntity) {
                double var8 = var7.x - var2;
                double var10 = var7.z - var4;
                double var12 = var8 * var8 + var10 * var10;
                var7.addVelocity(var8 / var12 * 4.0, 0.2F, var10 / var12 * 4.0);
            }
        }
    }

    private void damageLivingEntities(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            Entity var3 = (Entity)var1.get(var2);
            if (var3 instanceof LivingEntity) {
                var3.damage(DamageSource.mob(this), 10.0F);
            }
        }
    }

    private void method_2906() {
        this.field_3744 = false;
        if (this.random.nextInt(2) == 0 && !this.world.playerEntities.isEmpty()) {
            this.target = (Entity)this.world.playerEntities.get(this.random.nextInt(this.world.playerEntities.size()));
        } else {
            boolean var1 = false;

            do {
                this.field_3742 = 0.0;
                this.field_3751 = 70.0F + this.random.nextFloat() * 50.0F;
                this.field_3752 = 0.0;
                this.field_3742 = this.field_3742 + (this.random.nextFloat() * 120.0F - 60.0F);
                this.field_3752 = this.field_3752 + (this.random.nextFloat() * 120.0F - 60.0F);
                double var2 = this.x - this.field_3742;
                double var4 = this.y - this.field_3751;
                double var6 = this.z - this.field_3752;
                var1 = var2 * var2 + var4 * var4 + var6 * var6 > 100.0;
            } while (!var1);

            this.target = null;
        }
    }

    private float wrapYawChange(double var1) {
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
                            var9 = this.world.method_4722(var10, var11, var12) || var9;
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
            this.world.spawnParticle("largeexplode", var16, var17, var14, 0.0, 0.0, 0.0);
        }

        return var8;
    }

    @Override
    public boolean setAngry(EnderDragonPart var1, DamageSource var2, float var3) {
        if (var1 != this.partHead) {
            var3 = var3 / 4.0F + 1.0F;
        }

        float var4 = this.yaw * (float) Math.PI / 180.0F;
        float var5 = MathHelper.sin(var4);
        float var6 = MathHelper.cos(var4);
        this.field_3742 = this.x + var5 * 5.0F + (this.random.nextFloat() - 0.5F) * 2.0F;
        this.field_3751 = this.y + this.random.nextFloat() * 3.0F + 1.0;
        this.field_3752 = this.z - var6 * 5.0F + (this.random.nextFloat() - 0.5F) * 2.0F;
        this.target = null;
        if (var2.getAttacker() instanceof PlayerEntity || var2.isExplosive()) {
            this.method_6302(var2, var3);
        }

        return true;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return false;
    }

    protected boolean method_6302(DamageSource var1, float var2) {
        return super.damage(var1, var2);
    }

    @Override
    protected void dropXp() {
        this.field_3746++;
        if (this.field_3746 >= 180 && this.field_3746 <= 200) {
            float var1 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var2 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var3 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.spawnParticle("hugeexplosion", this.x + var1, this.y + 2.0 + var2, this.z + var3, 0.0, 0.0, 0.0);
        }

        if (!this.world.isClient) {
            if (this.field_3746 > 150 && this.field_3746 % 5 == 0) {
                int var4 = 1000;

                while (var4 > 0) {
                    int var6 = ExperienceOrbEntity.roundToOrbSize(var4);
                    var4 -= var6;
                    this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var6));
                }
            }

            if (this.field_3746 == 1) {
                this.world.dispatchWorldEvent(1018, (int)this.x, (int)this.y, (int)this.z, 0);
            }
        }

        this.move(0.0, 0.1F, 0.0);
        this.bodyYaw = this.yaw += 20.0F;
        if (this.field_3746 == 200 && !this.world.isClient) {
            int var5 = 2000;

            while (var5 > 0) {
                int var7 = ExperienceOrbEntity.roundToOrbSize(var5);
                var5 -= var7;
                this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var7));
            }

            this.method_2899(MathHelper.floor(this.x), MathHelper.floor(this.z));
            this.remove();
        }
    }

    private void method_2899(int var1, int var2) {
        byte var3 = 64;
        EndPortalBlock.field_331 = true;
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
                                this.world.method_4719(var6, var5, var7, Blocks.BEDROCK);
                            }
                        } else if (var5 > var3) {
                            this.world.method_4719(var6, var5, var7, Blocks.AIR);
                        } else if (var12 > (var4 - 1 - 0.5) * (var4 - 1 - 0.5)) {
                            this.world.method_4719(var6, var5, var7, Blocks.BEDROCK);
                        } else {
                            this.world.method_4719(var6, var5, var7, Blocks.END_PORTAL);
                        }
                    }
                }
            }
        }

        this.world.method_4719(var1, var3 + 0, var2, Blocks.BEDROCK);
        this.world.method_4719(var1, var3 + 1, var2, Blocks.BEDROCK);
        this.world.method_4719(var1, var3 + 2, var2, Blocks.BEDROCK);
        this.world.method_4719(var1 - 1, var3 + 2, var2, Blocks.TORCH);
        this.world.method_4719(var1 + 1, var3 + 2, var2, Blocks.TORCH);
        this.world.method_4719(var1, var3 + 2, var2 - 1, Blocks.TORCH);
        this.world.method_4719(var1, var3 + 2, var2 + 1, Blocks.TORCH);
        this.world.method_4719(var1, var3 + 3, var2, Blocks.BEDROCK);
        this.world.method_4719(var1, var3 + 4, var2, Blocks.DRAGON_EGG);
        EndPortalBlock.field_331 = false;
    }

    @Override
    protected void checkDespawn() {
    }

    @Override
    public Entity[] getParts() {
        return this.parts;
    }

    @Override
    public boolean collides() {
        return false;
    }

    @Override
    public World getServerWorld() {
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


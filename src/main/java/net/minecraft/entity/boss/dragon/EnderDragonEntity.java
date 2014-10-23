package net.minecraft.entity.boss.dragon;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MultipartEntityProvider;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBarProvider;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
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
            if (var2 <= -0.3F && var1 >= -0.3F && !this.isSilent()) {
                this.world.playSound(this.x, this.y, this.z, "mob.enderdragon.wings", 5.0F, 0.8F + this.random.nextFloat() * 0.3F, false);
            }
        }

        this.prevWingPosition = this.wingPosition;
        if (this.getHealth() <= 0.0F) {
            float var29 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var34 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var35 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle(ParticleType.LARGE_EXPLOSION, this.x + var29, this.y + 2.0 + var34, this.z + var35, 0.0, 0.0, 0.0);
        } else {
            this.tickWithEndCrystals();
            float var27 = 0.2F / (MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 10.0F + 1.0F);
            var27 *= (float)Math.pow(2.0, this.velocityY);
            if (this.field_3745) {
                this.wingPosition += var27 * 0.5F;
            } else {
                this.wingPosition += var27;
            }

            this.yaw = MathHelper.wrapDegrees(this.yaw);
            if (this.hasNoAi()) {
                this.wingPosition = 0.5F;
            } else {
                if (this.latestSegment < 0) {
                    for (int var30 = 0; var30 < this.segmentCircularBuffer.length; var30++) {
                        this.segmentCircularBuffer[var30][0] = this.yaw;
                        this.segmentCircularBuffer[var30][1] = this.y;
                    }
                }

                if (++this.latestSegment == this.segmentCircularBuffer.length) {
                    this.latestSegment = 0;
                }

                this.segmentCircularBuffer[this.latestSegment][0] = this.yaw;
                this.segmentCircularBuffer[this.latestSegment][1] = this.y;
                if (this.world.isClient) {
                    if (this.bodyTrackingIncrements > 0) {
                        double var31 = this.x + (this.serverX - this.x) / this.bodyTrackingIncrements;
                        double var4 = this.y + (this.serverY - this.y) / this.bodyTrackingIncrements;
                        double var6 = this.z + (this.serverZ - this.z) / this.bodyTrackingIncrements;
                        double var8 = MathHelper.wrapDegrees(this.serverYaw - this.yaw);
                        this.yaw = (float)(this.yaw + var8 / this.bodyTrackingIncrements);
                        this.pitch = (float)(this.pitch + (this.serverPitch - this.pitch) / this.bodyTrackingIncrements);
                        this.bodyTrackingIncrements--;
                        this.updatePosition(var31, var4, var6);
                        this.setRotation(this.yaw, this.pitch);
                    }
                } else {
                    double var32 = this.field_3742 - this.x;
                    double var36 = this.field_3751 - this.y;
                    double var40 = this.field_3752 - this.z;
                    double var42 = var32 * var32 + var36 * var36 + var40 * var40;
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

                        this.field_3751 = this.target.getBoundingBox().minY + var16;
                    } else {
                        this.field_3742 = this.field_3742 + this.random.nextGaussian() * 2.0;
                        this.field_3752 = this.field_3752 + this.random.nextGaussian() * 2.0;
                    }

                    if (this.field_3744 || var42 < 100.0 || var42 > 22500.0 || this.horizontalCollision || this.verticalCollision) {
                        this.method_2906();
                    }

                    var36 /= MathHelper.sqrt(var32 * var32 + var40 * var40);
                    float var45 = 0.6F;
                    var36 = MathHelper.clamp(var36, -var45, var45);
                    this.velocityY += var36 * 0.1F;
                    this.yaw = MathHelper.wrapDegrees(this.yaw);
                    double var11 = 180.0 - MathHelper.atan2(var32, var40) * 180.0 / (float) Math.PI;
                    double var13 = MathHelper.wrapDegrees(var11 - this.yaw);
                    if (var13 > 50.0) {
                        var13 = 50.0;
                    }

                    if (var13 < -50.0) {
                        var13 = -50.0;
                    }

                    Vec3d var15 = new Vec3d(this.field_3742 - this.x, this.field_3751 - this.y, this.field_3752 - this.z).normalize();
                    double var54 = -MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
                    Vec3d var18 = new Vec3d(MathHelper.sin(this.yaw * (float) Math.PI / 180.0F), this.velocityY, var54).normalize();
                    float var19 = ((float)var18.dotProduct(var15) + 0.5F) / 1.5F;
                    if (var19 < 0.0F) {
                        var19 = 0.0F;
                    }

                    this.field_6782 *= 0.8F;
                    float var20 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0F + 1.0F;
                    double var21 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ) * 1.0 + 1.0;
                    if (var21 > 40.0) {
                        var21 = 40.0;
                    }

                    this.field_6782 = (float)(this.field_6782 + var13 * (0.7F / var21 / var20));
                    this.yaw = this.yaw + this.field_6782 * 0.1F;
                    float var23 = (float)(2.0 / (var21 + 1.0));
                    float var24 = 0.06F;
                    this.updateVelocity(0.0F, -1.0F, var24 * (var19 * var23 + (1.0F - var23)));
                    if (this.field_3745) {
                        this.move(this.velocityX * 0.8F, this.velocityY * 0.8F, this.velocityZ * 0.8F);
                    } else {
                        this.move(this.velocityX, this.velocityY, this.velocityZ);
                    }

                    Vec3d var25 = new Vec3d(this.velocityX, this.velocityY, this.velocityZ).normalize();
                    float var26 = ((float)var25.dotProduct(var18) + 1.0F) / 2.0F;
                    var26 = 0.8F + 0.15F * var26;
                    this.velocityX *= var26;
                    this.velocityZ *= var26;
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
                float var33 = (float)(this.getSegmentProperties(5, 1.0F)[1] - this.getSegmentProperties(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
                float var3 = MathHelper.cos(var33);
                float var39 = -MathHelper.sin(var33);
                float var5 = this.yaw * (float) Math.PI / 180.0F;
                float var41 = MathHelper.sin(var5);
                float var7 = MathHelper.cos(var5);
                this.partBody.tick();
                this.partBody.refreshPositionAndAngles(this.x + var41 * 0.5F, this.y, this.z - var7 * 0.5F, 0.0F, 0.0F);
                this.partWingRight.tick();
                this.partWingRight.refreshPositionAndAngles(this.x + var7 * 4.5F, this.y + 2.0, this.z + var41 * 4.5F, 0.0F, 0.0F);
                this.partWingLeft.tick();
                this.partWingLeft.refreshPositionAndAngles(this.x - var7 * 4.5F, this.y + 2.0, this.z - var41 * 4.5F, 0.0F, 0.0F);
                if (!this.world.isClient && this.hurtTime == 0) {
                    this.launchLivingEntities(this.world.getEntitiesIn(this, this.partWingRight.getBoundingBox().expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
                    this.launchLivingEntities(this.world.getEntitiesIn(this, this.partWingLeft.getBoundingBox().expand(4.0, 2.0, 4.0).offset(0.0, -2.0, 0.0)));
                    this.damageLivingEntities(this.world.getEntitiesIn(this, this.partHead.getBoundingBox().expand(1.0, 1.0, 1.0)));
                }

                double[] var43 = this.getSegmentProperties(5, 1.0F);
                double[] var9 = this.getSegmentProperties(0, 1.0F);
                float var46 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F - this.field_6782 * 0.01F);
                float var48 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F - this.field_6782 * 0.01F);
                this.partHead.tick();
                this.partHead
                    .refreshPositionAndAngles(
                        this.x + var46 * 5.5F * var3, this.y + (var9[1] - var43[1]) * 1.0 + var39 * 5.5F, this.z - var48 * 5.5F * var3, 0.0F, 0.0F
                    );

                for (int var44 = 0; var44 < 3; var44++) {
                    EnderDragonPart var47 = null;
                    if (var44 == 0) {
                        var47 = this.partTail1;
                    }

                    if (var44 == 1) {
                        var47 = this.partTail2;
                    }

                    if (var44 == 2) {
                        var47 = this.partTail3;
                    }

                    double[] var49 = this.getSegmentProperties(12 + var44 * 2, 1.0F);
                    float var50 = this.yaw * (float) Math.PI / 180.0F + this.wrapYawChange(var49[0] - var43[0]) * (float) Math.PI / 180.0F * 1.0F;
                    float var51 = MathHelper.sin(var50);
                    float var52 = MathHelper.cos(var50);
                    float var53 = 1.5F;
                    float var55 = (var44 + 1) * 2.0F;
                    var47.tick();
                    var47.refreshPositionAndAngles(
                        this.x - (var41 * var53 + var51 * var55) * var3,
                        this.y + (var49[1] - var43[1]) * 1.0 - (var55 + var53) * var39 + 1.5,
                        this.z + (var7 * var53 + var52 * var55) * var3,
                        0.0F,
                        0.0F
                    );
                }

                if (!this.world.isClient) {
                    this.field_3745 = this.destroyBlocks(this.partHead.getBoundingBox()) | this.destroyBlocks(this.partBody.getBoundingBox());
                }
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
            List var2 = this.world.getEntitiesInBox(EndCrystalEntity.class, this.getBoundingBox().expand(var1, var1, var1));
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
        double var2 = (this.partBody.getBoundingBox().minX + this.partBody.getBoundingBox().maxX) / 2.0;
        double var4 = (this.partBody.getBoundingBox().minZ + this.partBody.getBoundingBox().maxZ) / 2.0;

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
                this.dealDamage(this, var3);
            }
        }
    }

    private void method_2906() {
        this.field_3744 = false;
        ArrayList var1 = Lists.newArrayList(this.world.playerEntities);
        Iterator var2 = var1.iterator();

        while (var2.hasNext()) {
            if (((PlayerEntity)var2.next()).isSpectator()) {
                var2.remove();
            }
        }

        if (this.random.nextInt(2) == 0 && !var1.isEmpty()) {
            this.target = (Entity)var1.get(this.random.nextInt(var1.size()));
        } else {
            boolean var3;
            do {
                this.field_3742 = 0.0;
                this.field_3751 = 70.0F + this.random.nextFloat() * 50.0F;
                this.field_3752 = 0.0;
                this.field_3742 = this.field_3742 + (this.random.nextFloat() * 120.0F - 60.0F);
                this.field_3752 = this.field_3752 + (this.random.nextFloat() * 120.0F - 60.0F);
                double var4 = this.x - this.field_3742;
                double var6 = this.y - this.field_3751;
                double var8 = this.z - this.field_3752;
                var3 = var4 * var4 + var6 * var6 + var8 * var8 > 100.0;
            } while (!var3);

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
                    BlockPos var13 = new BlockPos(var10, var11, var12);
                    Block var14 = this.world.getBlockState(var13).getBlock();
                    if (var14.getMaterial() != Material.AIR) {
                        if (var14 != Blocks.BARRIER
                            && var14 != Blocks.OBSIDIAN
                            && var14 != Blocks.END_STONE
                            && var14 != Blocks.BEDROCK
                            && var14 != Blocks.COMMAND_BLOCK
                            && this.world.getGameRules().getBoolean("mobGriefing")) {
                            var9 = this.world.setAir(var13) || var9;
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
            double var18 = var1.minZ + (var1.maxZ - var1.minZ) * this.random.nextFloat();
            this.world.addParticle(ParticleType.LARGE_EXPLOSION, var16, var17, var18, 0.0, 0.0, 0.0);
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
        if (var1 instanceof EntityDamageSource && ((EntityDamageSource)var1).isThorns()) {
            this.method_6302(var1, var2);
        }

        return false;
    }

    protected boolean method_6302(DamageSource var1, float var2) {
        return super.damage(var1, var2);
    }

    @Override
    public void kill() {
        this.remove();
    }

    @Override
    protected void dropXp() {
        this.field_3746++;
        if (this.field_3746 >= 180 && this.field_3746 <= 200) {
            float var1 = (this.random.nextFloat() - 0.5F) * 8.0F;
            float var2 = (this.random.nextFloat() - 0.5F) * 4.0F;
            float var3 = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.world.addParticle(ParticleType.HUGE_EXPLOSION, this.x + var1, this.y + 2.0 + var2, this.z + var3, 0.0, 0.0, 0.0);
        }

        boolean var4 = this.world.getGameRules().getBoolean("doMobLoot");
        if (!this.world.isClient) {
            if (this.field_3746 > 150 && this.field_3746 % 5 == 0 && var4) {
                int var5 = 1000;

                while (var5 > 0) {
                    int var7 = ExperienceOrbEntity.roundToOrbSize(var5);
                    var5 -= var7;
                    this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var7));
                }
            }

            if (this.field_3746 == 1) {
                this.world.method_4689(1018, new BlockPos(this), 0);
            }
        }

        this.move(0.0, 0.1F, 0.0);
        this.bodyYaw = this.yaw += 20.0F;
        if (this.field_3746 == 200 && !this.world.isClient) {
            if (var4) {
                int var6 = 2000;

                while (var6 > 0) {
                    int var8 = ExperienceOrbEntity.roundToOrbSize(var6);
                    var6 -= var8;
                    this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var8));
                }
            }

            this.method_11113(new BlockPos(this.x, 64.0, this.z));
            this.remove();
        }
    }

    private void method_11113(BlockPos var1) {
        byte var2 = 4;
        double var3 = 12.25;
        double var5 = 6.25;

        for (int var7 = -1; var7 <= 32; var7++) {
            for (int var8 = -4; var8 <= 4; var8++) {
                for (int var9 = -4; var9 <= 4; var9++) {
                    double var10 = var8 * var8 + var9 * var9;
                    if (!(var10 > 12.25)) {
                        BlockPos var12 = var1.add(var8, var7, var9);
                        if (var7 < 0) {
                            if (var10 <= 6.25) {
                                this.world.setBlockState(var12, Blocks.BEDROCK.getDefaultState());
                            }
                        } else if (var7 > 0) {
                            this.world.setBlockState(var12, Blocks.AIR.getDefaultState());
                        } else if (var10 > 6.25) {
                            this.world.setBlockState(var12, Blocks.BEDROCK.getDefaultState());
                        } else {
                            this.world.setBlockState(var12, Blocks.END_PORTAL.getDefaultState());
                        }
                    }
                }
            }
        }

        this.world.setBlockState(var1, Blocks.BEDROCK.getDefaultState());
        this.world.setBlockState(var1.up(), Blocks.BEDROCK.getDefaultState());
        BlockPos var13 = var1.up(2);
        this.world.setBlockState(var13, Blocks.BEDROCK.getDefaultState());
        this.world.setBlockState(var13.west(), Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, Direction.EAST));
        this.world.setBlockState(var13.east(), Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, Direction.WEST));
        this.world.setBlockState(var13.north(), Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, Direction.SOUTH));
        this.world.setBlockState(var13.south(), Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, Direction.NORTH));
        this.world.setBlockState(var1.up(3), Blocks.BEDROCK.getDefaultState());
        this.world.setBlockState(var1.up(4), Blocks.DRAGON_EGG.getDefaultState());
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


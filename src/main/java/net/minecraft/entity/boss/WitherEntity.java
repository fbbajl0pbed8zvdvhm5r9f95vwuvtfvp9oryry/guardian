package net.minecraft.entity.boss;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.predicate.UndeadEntityPredicate;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = BossBarProvider.class))
public class WitherEntity extends HostileEntity implements BossBarProvider, RangedAttackMob {
    private float[] sideHeadPitches = new float[2];
    private float[] sideHeadYaws = new float[2];
    private float[] prevSideHeadPitches = new float[2];
    private float[] prevSideHeadYaws = new float[2];
    private int[] field_5376 = new int[2];
    private int[] field_5377 = new int[2];
    private int field_5378;
    private static final EntityPredicate field_5371 = new UndeadEntityPredicate();

    public WitherEntity(World var1) {
        super(var1);
        this.method_2668(this.method_2599());
        this.texture = "/mob/wither.png";
        this.setBounds(0.9F, 4.0F);
        this.isFireImmune = true;
        this.field_3352 = 0.6F;
        this.getNavigation().method_2788(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(2, new ProjectileAttackGoal(this, this.field_3352, 40, 20.0F));
        this.goals.add(5, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(7, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, MobEntity.class, 30.0F, 0, false, false, field_5371));
        this.experiencePoints = 50;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Integer(100));
        this.dataTracker.track(17, new Integer(0));
        this.dataTracker.track(18, new Integer(0));
        this.dataTracker.track(19, new Integer(0));
        this.dataTracker.track(20, new Integer(0));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Invul", this.getInvulnerabilityTime());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setInvulnerabilityTime(var1.getInt("Invul"));
        this.dataTracker.setProperty(16, this.health);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return this.height / 8.0F;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.wither.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.wither.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.wither.death";
    }

    @Override
    public void method_2651() {
        if (!this.world.isClient) {
            this.dataTracker.setProperty(16, this.health);
        }

        this.velocityY *= 0.6F;
        if (!this.world.isClient && this.getTrackedEntityId(0) > 0) {
            Entity var1 = this.world.getEntityById(this.getTrackedEntityId(0));
            if (var1 != null) {
                if (this.y < var1.y || !this.shouldRenderOverlay() && this.y < var1.y + 5.0) {
                    if (this.velocityY < 0.0) {
                        this.velocityY = 0.0;
                    }

                    this.velocityY = this.velocityY + (0.5 - this.velocityY) * 0.6F;
                }

                double var2 = var1.x - this.x;
                double var4 = var1.z - this.z;
                double var6 = var2 * var2 + var4 * var4;
                if (var6 > 9.0) {
                    double var8 = MathHelper.sqrt(var6);
                    this.velocityX = this.velocityX + (var2 / var8 * 0.5 - this.velocityX) * 0.6F;
                    this.velocityZ = this.velocityZ + (var4 / var8 * 0.5 - this.velocityZ) * 0.6F;
                }
            }
        }

        if (this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.05F) {
            this.yaw = (float)Math.atan2(this.velocityZ, this.velocityX) * (180.0F / (float)Math.PI) - 90.0F;
        }

        super.method_2651();

        for (int var20 = 0; var20 < 2; var20++) {
            this.prevSideHeadYaws[var20] = this.sideHeadYaws[var20];
            this.prevSideHeadPitches[var20] = this.sideHeadPitches[var20];
        }

        for (int var21 = 0; var21 < 2; var21++) {
            int var23 = this.getTrackedEntityId(var21 + 1);
            Entity var3 = null;
            if (var23 > 0) {
                var3 = this.world.getEntityById(var23);
            }

            if (var3 != null) {
                double var27 = this.getHeadX(var21 + 1);
                double var28 = this.getHeadY(var21 + 1);
                double var29 = this.getHeadZ(var21 + 1);
                double var10 = var3.x - var27;
                double var12 = var3.y + var3.getEyeHeight() - var28;
                double var14 = var3.z - var29;
                double var16 = MathHelper.sqrt(var10 * var10 + var14 * var14);
                float var18 = (float)(Math.atan2(var14, var10) * 180.0 / (float) Math.PI) - 90.0F;
                float var19 = (float)(-(Math.atan2(var12, var16) * 180.0 / (float) Math.PI));
                this.sideHeadPitches[var21] = this.getNextAngle(this.sideHeadPitches[var21], var19, 40.0F);
                this.sideHeadYaws[var21] = this.getNextAngle(this.sideHeadYaws[var21], var18, 10.0F);
            } else {
                this.sideHeadYaws[var21] = this.getNextAngle(this.sideHeadYaws[var21], this.field_3313, 10.0F);
            }
        }

        boolean var22 = this.shouldRenderOverlay();

        for (int var24 = 0; var24 < 3; var24++) {
            double var26 = this.getHeadX(var24);
            double var5 = this.getHeadY(var24);
            double var7 = this.getHeadZ(var24);
            this.world
                .spawnParticle(
                    "smoke",
                    var26 + this.random.nextGaussian() * 0.3F,
                    var5 + this.random.nextGaussian() * 0.3F,
                    var7 + this.random.nextGaussian() * 0.3F,
                    0.0,
                    0.0,
                    0.0
                );
            if (var22 && this.world.random.nextInt(4) == 0) {
                this.world
                    .spawnParticle(
                        "mobSpell",
                        var26 + this.random.nextGaussian() * 0.3F,
                        var5 + this.random.nextGaussian() * 0.3F,
                        var7 + this.random.nextGaussian() * 0.3F,
                        0.7F,
                        0.7F,
                        0.5
                    );
            }
        }

        if (this.getInvulnerabilityTime() > 0) {
            for (int var25 = 0; var25 < 3; var25++) {
                this.world
                    .spawnParticle(
                        "mobSpell",
                        this.x + this.random.nextGaussian() * 1.0,
                        this.y + this.random.nextFloat() * 3.3F,
                        this.z + this.random.nextGaussian() * 1.0,
                        0.7F,
                        0.7F,
                        0.9F
                    );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        int var1 = this.getInvulnerabilityTime();
        return var1 > 0 && (var1 > 80 || var1 / 5 % 2 != 1) ? "/mob/wither_invul.png" : "/mob/wither.png";
    }

    @Override
    protected void creatureTick() {
        if (this.getInvulnerabilityTime() > 0) {
            int var14 = this.getInvulnerabilityTime() - 1;
            if (var14 <= 0) {
                this.world
                    .createExplosion(this, this.x, this.y + this.getEyeHeight(), this.z, 7.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
                this.world.dispatchWorldEvent(1013, (int)this.x, (int)this.y, (int)this.z, 0);
            }

            this.setInvulnerabilityTime(var14);
            if (this.ticksAlive % 10 == 0) {
                this.method_2667(10);
            }
        } else {
            super.creatureTick();

            for (int var1 = 1; var1 < 3; var1++) {
                if (this.ticksAlive >= this.field_5376[var1 - 1]) {
                    this.field_5376[var1 - 1] = this.ticksAlive + 10 + this.random.nextInt(10);
                    if (this.world.difficulty >= 2 && this.field_5377[var1 - 1]++ > 15) {
                        float var2 = 10.0F;
                        float var3 = 5.0F;
                        double var4 = MathHelper.nextDouble(this.random, this.x - var2, this.x + var2);
                        double var6 = MathHelper.nextDouble(this.random, this.y - var3, this.y + var3);
                        double var8 = MathHelper.nextDouble(this.random, this.z - var2, this.z + var2);
                        this.shootSkullAt(var1 + 1, var4, var6, var8, true);
                        this.field_5377[var1 - 1] = 0;
                    }

                    int var15 = this.getTrackedEntityId(var1);
                    if (var15 > 0) {
                        Entity var18 = this.world.getEntityById(var15);
                        if (var18 != null && var18.isAlive() && !(this.squaredDistanceTo(var18) > 900.0) && this.method_2673(var18)) {
                            this.method_4534(var1 + 1, (MobEntity)var18);
                            this.field_5376[var1 - 1] = this.ticksAlive + 40 + this.random.nextInt(20);
                            this.field_5377[var1 - 1] = 0;
                        } else {
                            this.setTrackedEntityId(var1, 0);
                        }
                    } else {
                        List var17 = this.world.getEntitiesInBox(MobEntity.class, this.boundingBox.expand(20.0, 8.0, 20.0), field_5371);

                        for (int var20 = 0; var20 < 10 && !var17.isEmpty(); var20++) {
                            MobEntity var5 = (MobEntity)var17.get(this.random.nextInt(var17.size()));
                            if (var5 != this && var5.isAlive() && this.method_2673(var5)) {
                                if (var5 instanceof PlayerEntity) {
                                    if (!((PlayerEntity)var5).abilities.invulnerable) {
                                        this.setTrackedEntityId(var1, var5.id);
                                    }
                                } else {
                                    this.setTrackedEntityId(var1, var5.id);
                                }
                                break;
                            }

                            var17.remove(var5);
                        }
                    }
                }
            }

            if (this.method_2623() != null) {
                this.setTrackedEntityId(0, this.method_2623().id);
            } else {
                this.setTrackedEntityId(0, 0);
            }

            if (this.field_5378 > 0) {
                this.field_5378--;
                if (this.field_5378 == 0 && this.world.getGameRules().getBoolean("mobGriefing")) {
                    int var13 = MathHelper.floor(this.y);
                    int var16 = MathHelper.floor(this.x);
                    int var19 = MathHelper.floor(this.z);
                    boolean var21 = false;

                    for (int var22 = -1; var22 <= 1; var22++) {
                        for (int var23 = -1; var23 <= 1; var23++) {
                            for (int var7 = 0; var7 <= 3; var7++) {
                                int var24 = var16 + var22;
                                int var9 = var13 + var7;
                                int var10 = var19 + var23;
                                int var11 = this.world.getBlock(var24, var9, var10);
                                if (var11 > 0 && var11 != Block.BEDROCK.id && var11 != Block.END_PORTAL.id && var11 != Block.END_PORTAL_FRAME.id) {
                                    int var12 = this.world.getBlockData(var24, var9, var10);
                                    this.world.dispatchEvent(2001, var24, var9, var10, var11 + (var12 << 12));
                                    Block.BLOCKS[var11].canStayPlaced(this.world, var24, var9, var10, var12, 0);
                                    this.world.method_3690(var24, var9, var10, 0);
                                    var21 = true;
                                }
                            }
                        }
                    }

                    if (var21) {
                        this.world.dispatchEvent(null, 1012, (int)this.x, (int)this.y, (int)this.z, 0);
                    }
                }
            }

            if (this.ticksAlive % 20 == 0) {
                this.method_2667(1);
            }
        }
    }

    public void onSummoned() {
        this.setInvulnerabilityTime(220);
        this.method_2668(this.method_2599() / 3);
    }

    @Override
    public void setInWeb() {
    }

    @Override
    public int method_2601() {
        return 4;
    }

    private double getHeadX(int var1) {
        if (var1 <= 0) {
            return this.x;
        }

        float var2 = (this.field_3313 + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
        float var3 = MathHelper.cos(var2);
        return this.x + var3 * 1.3;
    }

    private double getHeadY(int var1) {
        return var1 <= 0 ? this.y + 3.0 : this.y + 2.2;
    }

    private double getHeadZ(int var1) {
        if (var1 <= 0) {
            return this.z;
        }

        float var2 = (this.field_3313 + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
        float var3 = MathHelper.sin(var2);
        return this.z + var3 * 1.3;
    }

    private float getNextAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    private void method_4534(int var1, MobEntity var2) {
        this.shootSkullAt(var1, var2.x, var2.y + var2.getEyeHeight() * 0.5, var2.z, var1 == 0 && this.random.nextFloat() < 0.001F);
    }

    private void shootSkullAt(int var1, double var2, double var4, double var6, boolean var8) {
        this.world.dispatchEvent(null, 1014, (int)this.x, (int)this.y, (int)this.z, 0);
        double var9 = this.getHeadX(var1);
        double var11 = this.getHeadY(var1);
        double var13 = this.getHeadZ(var1);
        double var15 = var2 - var9;
        double var17 = var4 - var11;
        double var19 = var6 - var13;
        WitherSkullEntity var21 = new WitherSkullEntity(this.world, this, var15, var17, var19);
        if (var8) {
            var21.setCharged(true);
        }

        var21.y = var11;
        var21.x = var9;
        var21.z = var13;
        this.world.spawnEntity(var21);
    }

    @Override
    public void method_4552(MobEntity var1) {
        this.method_4534(0, var1);
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        if (var1 == DamageSource.DROWN) {
            return false;
        }

        if (this.getInvulnerabilityTime() > 0) {
            return false;
        }

        if (this.shouldRenderOverlay()) {
            Entity var3 = var1.getSource();
            if (var3 instanceof AbstractArrowEntity) {
                return false;
            }
        }

        Entity var5 = var1.getAttacker();
        if (var5 != null && !(var5 instanceof PlayerEntity) && var5 instanceof MobEntity && ((MobEntity)var5).getEntityGroup() == this.getEntityGroup()) {
            return false;
        }

        if (this.field_5378 <= 0) {
            this.field_5378 = 20;
        }

        for (int var4 = 0; var4 < this.field_5377.length; var4++) {
            this.field_5377[var4] = this.field_5377[var4] + 3;
        }

        return super.damage(var1, var2);
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        this.method_2526(Item.NETHER_STAR.id, 1);
    }

    @Override
    protected void checkDespawn() {
        this.mobTicks = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public int method_2904() {
        return this.dataTracker.getInt(16);
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    public void method_2654(StatusEffectInstance var1) {
    }

    @Override
    protected boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
        return 300;
    }

    @Environment(EnvType.CLIENT)
    public float getHeadYaw(int var1) {
        return this.sideHeadYaws[var1];
    }

    @Environment(EnvType.CLIENT)
    public float getHeadPitch(int var1) {
        return this.sideHeadPitches[var1];
    }

    public int getInvulnerabilityTime() {
        return this.dataTracker.getInt(20);
    }

    public void setInvulnerabilityTime(int var1) {
        this.dataTracker.setProperty(20, var1);
    }

    public int getTrackedEntityId(int var1) {
        return this.dataTracker.getInt(17 + var1);
    }

    public void setTrackedEntityId(int var1, int var2) {
        this.dataTracker.setProperty(17 + var1, var2);
    }

    public boolean shouldRenderOverlay() {
        return this.method_2904() <= this.method_2599() / 2;
    }

    @Override
    public EntityGroup getEntityGroup() {
        return EntityGroup.UNDEAD;
    }
}


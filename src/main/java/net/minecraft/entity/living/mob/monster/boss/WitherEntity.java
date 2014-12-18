package net.minecraft.entity.living.mob.monster.boss;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = Boss.class))
public class WitherEntity extends MonsterEntity implements Boss, RangedAttackMob {
    private float[] sideHeadPitches = new float[2];
    private float[] sideHeadYaws = new float[2];
    private float[] prevSideHeadPitches = new float[2];
    private float[] prevSideHeadYaws = new float[2];
    private int[] skullCooldowns = new int[2];
    private int[] chargedSkullCooldowns = new int[2];
    private int blockBreakingCooldown;
    private static final Predicate UNDEAD_FILTER = new WitherEntity__53283483();

    public WitherEntity(World var1) {
        super(var1);
        this.setHealth(this.getMaxHealth());
        this.setSize(0.9F, 3.5F);
        this.immuneToFire = true;
        ((GroundPathNavigation)this.getNavigation()).setCanFloat(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new ProjectileAttackGoal(this, 1.0, 40, 20.0F));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(7, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, MobEntity.class, 0, false, false, UNDEAD_FILTER));
        this.xpDrop = 50;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(17, new Integer(0));
        this.syncedData.register(18, new Integer(0));
        this.syncedData.register(19, new Integer(0));
        this.syncedData.register(20, new Integer(0));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("Invul", this.getInvulnerabilityTimer());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setInvulnerabilityTimer(var1.getInt("Invul"));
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
    public void mobTick() {
        this.velocityY *= 0.6F;
        if (!this.world.isClient && this.getTrackedEntityId(0) > 0) {
            Entity var1 = this.world.getEntity(this.getTrackedEntityId(0));
            if (var1 != null) {
                if (this.y < var1.y || !this.isAtHalfHealth() && this.y < var1.y + 5.0) {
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
            this.yaw = (float)MathHelper.fastAtan2(this.velocityZ, this.velocityX) * (180.0F / (float)Math.PI) - 90.0F;
        }

        super.mobTick();

        for (int var20 = 0; var20 < 2; var20++) {
            this.prevSideHeadYaws[var20] = this.sideHeadYaws[var20];
            this.prevSideHeadPitches[var20] = this.sideHeadPitches[var20];
        }

        for (int var21 = 0; var21 < 2; var21++) {
            int var23 = this.getTrackedEntityId(var21 + 1);
            Entity var3 = null;
            if (var23 > 0) {
                var3 = this.world.getEntity(var23);
            }

            if (var3 != null) {
                double var27 = this.getHeadX(var21 + 1);
                double var28 = this.getHeadY(var21 + 1);
                double var29 = this.getHeadZ(var21 + 1);
                double var10 = var3.x - var27;
                double var12 = var3.y + var3.getEyeHeight() - var28;
                double var14 = var3.z - var29;
                double var16 = MathHelper.sqrt(var10 * var10 + var14 * var14);
                float var18 = (float)(MathHelper.fastAtan2(var14, var10) * 180.0 / (float) Math.PI) - 90.0F;
                float var19 = (float)(-(MathHelper.fastAtan2(var12, var16) * 180.0 / (float) Math.PI));
                this.sideHeadPitches[var21] = this.getNextAngle(this.sideHeadPitches[var21], var19, 40.0F);
                this.sideHeadYaws[var21] = this.getNextAngle(this.sideHeadYaws[var21], var18, 10.0F);
            } else {
                this.sideHeadYaws[var21] = this.getNextAngle(this.sideHeadYaws[var21], this.bodyYaw, 10.0F);
            }
        }

        boolean var22 = this.isAtHalfHealth();

        for (int var24 = 0; var24 < 3; var24++) {
            double var26 = this.getHeadX(var24);
            double var5 = this.getHeadY(var24);
            double var7 = this.getHeadZ(var24);
            this.world
                .addParticle(
                    ParticleType.SMOKE_NORMAL,
                    var26 + this.random.nextGaussian() * 0.3F,
                    var5 + this.random.nextGaussian() * 0.3F,
                    var7 + this.random.nextGaussian() * 0.3F,
                    0.0,
                    0.0,
                    0.0
                );
            if (var22 && this.world.random.nextInt(4) == 0) {
                this.world
                    .addParticle(
                        ParticleType.SPELL_MOB,
                        var26 + this.random.nextGaussian() * 0.3F,
                        var5 + this.random.nextGaussian() * 0.3F,
                        var7 + this.random.nextGaussian() * 0.3F,
                        0.7F,
                        0.7F,
                        0.5
                    );
            }
        }

        if (this.getInvulnerabilityTimer() > 0) {
            for (int var25 = 0; var25 < 3; var25++) {
                this.world
                    .addParticle(
                        ParticleType.SPELL_MOB,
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

    @Override
    protected void mobAiTick() {
        if (this.getInvulnerabilityTimer() > 0) {
            int var14 = this.getInvulnerabilityTimer() - 1;
            if (var14 <= 0) {
                this.world.explode(this, this.x, this.y + this.getEyeHeight(), this.z, 7.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
                this.world.doGlobalEvent(1013, new BlockPos(this), 0);
            }

            this.setInvulnerabilityTimer(var14);
            if (this.ticks % 10 == 0) {
                this.heal(10.0F);
            }
        } else {
            super.mobAiTick();

            for (int var1 = 1; var1 < 3; var1++) {
                if (this.ticks >= this.skullCooldowns[var1 - 1]) {
                    this.skullCooldowns[var1 - 1] = this.ticks + 10 + this.random.nextInt(10);
                    if ((this.world.getDifficulty() == Difficulty.NORMAL || this.world.getDifficulty() == Difficulty.HARD)
                        && this.chargedSkullCooldowns[var1 - 1]++ > 15) {
                        float var2 = 10.0F;
                        float var3 = 5.0F;
                        double var4 = MathHelper.nextDouble(this.random, this.x - var2, this.x + var2);
                        double var6 = MathHelper.nextDouble(this.random, this.y - var3, this.y + var3);
                        double var8 = MathHelper.nextDouble(this.random, this.z - var2, this.z + var2);
                        this.shootSkullAt(var1 + 1, var4, var6, var8, true);
                        this.chargedSkullCooldowns[var1 - 1] = 0;
                    }

                    int var15 = this.getTrackedEntityId(var1);
                    if (var15 > 0) {
                        Entity var18 = this.world.getEntity(var15);
                        if (var18 == null || !var18.isAlive() || this.squaredDistanceTo(var18) > 900.0 || !this.canSee(var18)) {
                            this.setTrackedEntityId(var1, 0);
                        } else if (var18 instanceof PlayerEntity && ((PlayerEntity)var18).abilities.invulnerable) {
                            this.setTrackedEntityId(var1, 0);
                        } else {
                            this.shootSkullAt(var1 + 1, (LivingEntity)var18);
                            this.skullCooldowns[var1 - 1] = this.ticks + 40 + this.random.nextInt(20);
                            this.chargedSkullCooldowns[var1 - 1] = 0;
                        }
                    } else {
                        List var17 = this.world
                            .getEntitiesOfType(
                                LivingEntity.class, this.getShape().grown(20.0, 8.0, 20.0), Predicates.and(UNDEAD_FILTER, EntityFilter.NOT_SPECTATOR)
                            );

                        for (int var20 = 0; var20 < 10 && !var17.isEmpty(); var20++) {
                            LivingEntity var5 = (LivingEntity)var17.get(this.random.nextInt(var17.size()));
                            if (var5 != this && var5.isAlive() && this.canSee(var5)) {
                                if (var5 instanceof PlayerEntity) {
                                    if (!((PlayerEntity)var5).abilities.invulnerable) {
                                        this.setTrackedEntityId(var1, var5.getNetworkId());
                                    }
                                } else {
                                    this.setTrackedEntityId(var1, var5.getNetworkId());
                                }
                                break;
                            }

                            var17.remove(var5);
                        }
                    }
                }
            }

            if (this.getAttackTarget() != null) {
                this.setTrackedEntityId(0, this.getAttackTarget().getNetworkId());
            } else {
                this.setTrackedEntityId(0, 0);
            }

            if (this.blockBreakingCooldown > 0) {
                this.blockBreakingCooldown--;
                if (this.blockBreakingCooldown == 0 && this.world.getGameRules().getBoolean("mobGriefing")) {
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
                                BlockPos var11 = new BlockPos(var24, var9, var10);
                                Block var12 = this.world.getBlockState(var11).getBlock();
                                if (var12.getMaterial() != Material.AIR && canDestroy(var12)) {
                                    var21 = this.world.breakBlock(var11, true) || var21;
                                }
                            }
                        }
                    }

                    if (var21) {
                        this.world.doEvent(null, 1012, new BlockPos(this), 0);
                    }
                }
            }

            if (this.ticks % 20 == 0) {
                this.heal(1.0F);
            }
        }
    }

    public static boolean canDestroy(Block var0) {
        return var0 != Blocks.BEDROCK && var0 != Blocks.END_PORTAL && var0 != Blocks.END_PORTAL_FRAME && var0 != Blocks.COMMAND_BLOCK && var0 != Blocks.BARRIER;
    }

    public void onSummoned() {
        this.setInvulnerabilityTimer(220);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    @Override
    public void onCobwebCollision() {
    }

    @Override
    public int getArmorProtection() {
        return 4;
    }

    private double getHeadX(int var1) {
        if (var1 <= 0) {
            return this.x;
        }

        float var2 = (this.bodyYaw + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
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

        float var2 = (this.bodyYaw + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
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

    private void shootSkullAt(int var1, LivingEntity var2) {
        this.shootSkullAt(var1, var2.x, var2.y + var2.getEyeHeight() * 0.5, var2.z, var1 == 0 && this.random.nextFloat() < 0.001F);
    }

    private void shootSkullAt(int var1, double var2, double var4, double var6, boolean var8) {
        this.world.doEvent(null, 1014, new BlockPos(this), 0);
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
        this.world.addEntity(var21);
    }

    @Override
    public void doRangedAttack(LivingEntity var1, float var2) {
        this.shootSkullAt(0, var1);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (var1 == DamageSource.DROWN || var1.getAttacker() instanceof WitherEntity) {
            return false;
        }

        if (this.getInvulnerabilityTimer() > 0 && var1 != DamageSource.OUT_OF_WORLD) {
            return false;
        }

        if (this.isAtHalfHealth()) {
            Entity var3 = var1.getSource();
            if (var3 instanceof ArrowEntity) {
                return false;
            }
        }

        Entity var5 = var1.getAttacker();
        if (var5 != null && !(var5 instanceof PlayerEntity) && var5 instanceof LivingEntity && ((LivingEntity)var5).getMobType() == this.getMobType()) {
            return false;
        }

        if (this.blockBreakingCooldown <= 0) {
            this.blockBreakingCooldown = 20;
        }

        for (int var4 = 0; var4 < this.chargedSkullCooldowns.length; var4++) {
            this.chargedSkullCooldowns[var4] = this.chargedSkullCooldowns[var4] + 3;
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        ItemEntity var3 = this.dropItem(Items.NETHER_STAR, 1);
        if (var3 != null) {
            var3.setNeverDespawn();
        }

        if (!this.world.isClient) {
            for (PlayerEntity var5 : this.world.getEntitiesOfType(PlayerEntity.class, this.getShape().grown(50.0, 100.0, 50.0))) {
                var5.incrementStat(Achievements.KILL_WITHER);
            }
        }
    }

    @Override
    protected void checkDespawn() {
        this.farFromPlayerTicks = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
    }

    @Override
    public void addStatusEffect(StatusEffectInstance var1) {
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(300.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.6F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(40.0);
    }

    public int getInvulnerabilityTimer() {
        return this.syncedData.getInt(20);
    }

    @Environment(EnvType.CLIENT)
    public float getHeadYaw(int var1) {
        return this.sideHeadYaws[var1];
    }

    @Environment(EnvType.CLIENT)
    public float getHeadPitch(int var1) {
        return this.sideHeadPitches[var1];
    }

    public void setInvulnerabilityTimer(int var1) {
        this.syncedData.update(20, var1);
    }

    public int getTrackedEntityId(int var1) {
        return this.syncedData.getInt(17 + var1);
    }

    public void setTrackedEntityId(int var1, int var2) {
        this.syncedData.update(17 + var1, var2);
    }

    public boolean isAtHalfHealth() {
        return this.getHealth() <= this.getMaxHealth() / 2.0F;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void startRiding(Entity var1) {
        this.vehicle = null;
    }
}


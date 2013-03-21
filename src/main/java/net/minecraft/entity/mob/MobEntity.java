package net.minecraft.entity.mob;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.class_645;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCollectS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.MobEntityEffectAmplifierProvider;
import net.minecraft.util.crash.provider.MobEntityEffectDurationProvider;
import net.minecraft.util.crash.provider.MobEntityEffectIDProvider;
import net.minecraft.util.crash.provider.MobEntityEffectIsAmbientProvider;
import net.minecraft.util.crash.provider.MobEntityEffectIsSplashProvider;
import net.minecraft.util.crash.provider.MobEntityEffectNameProvider;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class MobEntity extends Entity {
    private static final float[] field_5338 = new float[]{0.0F, 0.0F, 0.1F, 0.2F};
    private static final float[] field_5343 = new float[]{0.0F, 0.0F, 0.25F, 0.5F};
    private static final float[] field_5344 = new float[]{0.0F, 0.0F, 0.05F, 0.02F};
    public static final float[] field_5334 = new float[]{0.0F, 0.1F, 0.15F, 0.45F};
    public int field_3310 = 20;
    public float field_3311;
    public float field_3312;
    public float field_3313 = 0.0F;
    public float field_3314 = 0.0F;
    public float field_3315 = 0.0F;
    public float field_3316 = 0.0F;
    protected float field_3317;
    protected float field_3318;
    protected float field_3319;
    protected float field_3320;
    protected boolean field_3321 = true;
    protected String texture = "/mob/char.png";
    protected boolean field_3283 = true;
    protected float field_3284 = 0.0F;
    protected String field_3285 = null;
    protected float field_3286 = 1.0F;
    protected int field_3287 = 0;
    protected float field_3288 = 0.0F;
    public float field_3289 = 0.1F;
    public float field_3290 = 0.02F;
    public float field_3292;
    public float field_3293;
    protected int health;
    public int field_3295;
    protected int field_3296;
    public int ambientSoundChance;
    public int hurtTime;
    public int field_3298;
    public float field_3299 = 0.0F;
    public int deathTime = 0;
    public int attackTime = 0;
    public float field_3302;
    public float field_3303;
    protected boolean field_3304 = false;
    protected int experiencePoints;
    public int field_3306 = -1;
    public float field_3307 = (float)(Math.random() * 0.9F + 0.1F);
    public float field_3308;
    public float field_3309;
    public float field_3330;
    protected PlayerEntity field_3331 = null;
    protected int field_3332 = 0;
    private MobEntity field_3329 = null;
    private int field_3356 = 0;
    private MobEntity field_3357 = null;
    public int field_3334 = 0;
    protected HashMap effects = new HashMap();
    private boolean field_3358 = true;
    private int field_3359;
    private LookControl lookControl;
    private MoveControl entityMotionHelper;
    private JumpControl jumpControl;
    private BodyControl bodyControl;
    private EntityNavigation navigation;
    protected final GoalSelector goals;
    protected final GoalSelector attackGoals;
    private MobEntity field_3355;
    private MobVisibilityCache visibilityCache;
    private float field_3324;
    private BlockPos field_3325 = new BlockPos(0, 0, 0);
    private float field_3326 = -1.0F;
    private ItemStack[] armorInventory = new ItemStack[5];
    protected float[] armorDropChances = new float[5];
    private ItemStack[] field_5336 = new ItemStack[5];
    public boolean field_5340 = false;
    public int field_5341 = 0;
    private boolean pickUpLoot = false;
    private boolean persistent = false;
    protected final DamageTracker field_6125 = new DamageTracker(this);
    protected int field_3338;
    protected double field_3339;
    protected double field_3340;
    protected double field_3341;
    protected double field_3342;
    protected double field_3343;
    float field_3344 = 0.0F;
    protected int field_3345 = 0;
    protected int mobTicks = 0;
    protected float field_3347;
    protected float field_3348;
    protected float field_3349;
    protected boolean field_3350 = false;
    protected float field_3351 = 0.0F;
    protected float field_3352 = 0.7F;
    private int field_3327 = 0;
    private Entity field_3328;
    protected int field_3353 = 0;

    public MobEntity(World var1) {
        super(var1);
        this.health = this.method_2599();
        this.inanimate = true;
        this.goals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.attackGoals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.lookControl = new LookControl(this);
        this.entityMotionHelper = new MoveControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = new BodyControl(this);
        this.navigation = new EntityNavigation(this, var1, this.method_5389());
        this.visibilityCache = new MobVisibilityCache(this);
        this.field_3312 = (float)(Math.random() + 1.0) * 0.01F;
        this.updatePosition(this.x, this.y, this.z);
        this.field_3311 = (float)Math.random() * 12398.0F;
        this.yaw = (float)(Math.random() * (float) Math.PI * 2.0);
        this.field_3315 = this.yaw;

        for (int var2 = 0; var2 < this.armorDropChances.length; var2++) {
            this.armorDropChances[var2] = 0.085F;
        }

        this.stepHeight = 0.5F;
    }

    protected int method_5389() {
        return 16;
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MoveControl getMotionHelper() {
        return this.entityMotionHelper;
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public EntityNavigation getNavigation() {
        return this.navigation;
    }

    public MobVisibilityCache getVisibilityCache() {
        return this.visibilityCache;
    }

    public Random method_2618() {
        return this.random;
    }

    public MobEntity method_2619() {
        return this.field_3329;
    }

    public MobEntity method_2620() {
        return this.field_3357;
    }

    public void method_2669(Entity var1) {
        if (var1 instanceof MobEntity) {
            this.field_3357 = (MobEntity)var1;
        }
    }

    public int method_2621() {
        return this.mobTicks;
    }

    @Override
    public float getHeadRotation() {
        return this.field_3315;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setHeadYaw(float var1) {
        this.field_3315 = var1;
    }

    public float method_2622() {
        return this.field_3324;
    }

    public void method_2656(float var1) {
        this.field_3324 = var1;
        this.setForwardSpeed(var1);
    }

    public boolean method_2671(Entity var1) {
        this.method_2669(var1);
        return false;
    }

    public MobEntity method_2623() {
        return this.field_3355;
    }

    public void method_2629(MobEntity var1) {
        this.field_3355 = var1;
    }

    public boolean canAttackEntity(Class var1) {
        return CreeperEntity.class != var1 && GhastEntity.class != var1;
    }

    public void onEatingGrass() {
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
        if (!this.isTouchingWater()) {
            this.updateWaterState();
        }

        if (var3 && this.fallDistance > 0.0F) {
            int var4 = MathHelper.floor(this.x);
            int var5 = MathHelper.floor(this.y - 0.2F - this.heightOffset);
            int var6 = MathHelper.floor(this.z);
            int var7 = this.world.getBlock(var4, var5, var6);
            if (var7 == 0) {
                int var8 = this.world.getBlockType(var4, var5 - 1, var6);
                if (var8 == 11 || var8 == 32 || var8 == 21) {
                    var7 = this.world.getBlock(var4, var5 - 1, var6);
                }
            }

            if (var7 > 0) {
                Block.BLOCKS[var7].method_417(this.world, var4, var5, var6, this, this.fallDistance);
            }
        }

        super.method_2489(var1, var3);
    }

    public boolean method_2589() {
        return this.method_2652(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
    }

    public boolean method_2652(int var1, int var2, int var3) {
        return this.field_3326 == -1.0F ? true : this.field_3325.squaredDistanceTo(var1, var2, var3) < this.field_3326 * this.field_3326;
    }

    public void method_2625(int var1, int var2, int var3, int var4) {
        this.field_3325.setPos(var1, var2, var3);
        this.field_3326 = var4;
    }

    public BlockPos method_2590() {
        return this.field_3325;
    }

    public float method_2591() {
        return this.field_3326;
    }

    public void method_2592() {
        this.field_3326 = -1.0F;
    }

    public boolean method_2593() {
        return this.field_3326 != -1.0F;
    }

    public void method_2650(MobEntity var1) {
        this.field_3329 = var1;
        this.field_3356 = this.field_3329 != null ? 100 : 0;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(8, this.field_3359);
        this.dataTracker.track(9, (byte)0);
        this.dataTracker.track(10, (byte)0);
        this.dataTracker.track(6, (byte)0);
        this.dataTracker.track(5, "");
    }

    public boolean method_2673(Entity var1) {
        return this.world
                .rayTrace(
                    this.world.getVectorPool().getOrCreate(this.x, this.y + this.getEyeHeight(), this.z),
                    this.world.getVectorPool().getOrCreate(var1.x, var1.y + var1.getEyeHeight(), var1.z)
                )
            == null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.texture;
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public boolean isPushable() {
        return !this.removed;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.85F;
    }

    public int getMinAmbientSoundDelay() {
        return 80;
    }

    public void playAmbientSound() {
        String var1 = this.getAmbientSound();
        if (var1 != null) {
            this.playSound(var1, this.method_2602(), this.method_2665());
        }
    }

    @Override
    public void baseTick() {
        this.field_3292 = this.field_3293;
        super.baseTick();
        this.world.profiler.push("mobBaseTick");
        if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundChance++) {
            this.ambientSoundChance = -this.getMinAmbientSoundDelay();
            this.playAmbientSound();
        }

        if (this.isAlive() && this.isInsideWall()) {
            this.damage(DamageSource.IN_WALL, 1);
        }

        if (this.isFireImmune() || this.world.isClient) {
            this.extinguish();
        }

        boolean var1 = this instanceof PlayerEntity && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive() && this.isSubmergedIn(Material.WATER) && !this.method_2607() && !this.effects.containsKey(StatusEffect.WATER_BREATHING.id) && !var1) {
            this.setAir(this.method_2664(this.getAir()));
            if (this.getAir() == -20) {
                this.setAir(0);

                for (int var2 = 0; var2 < 8; var2++) {
                    float var3 = this.random.nextFloat() - this.random.nextFloat();
                    float var4 = this.random.nextFloat() - this.random.nextFloat();
                    float var5 = this.random.nextFloat() - this.random.nextFloat();
                    this.world.spawnParticle("bubble", this.x + var3, this.y + var4, this.z + var5, this.velocityX, this.velocityY, this.velocityZ);
                }

                this.damage(DamageSource.DROWN, 2);
            }

            this.extinguish();
        } else {
            this.setAir(300);
        }

        this.field_3302 = this.field_3303;
        if (this.attackTime > 0) {
            this.attackTime--;
        }

        if (this.hurtTime > 0) {
            this.hurtTime--;
        }

        if (this.timeUntilRegen > 0) {
            this.timeUntilRegen--;
        }

        if (this.health <= 0) {
            this.method_2596();
        }

        if (this.field_3332 > 0) {
            this.field_3332--;
        } else {
            this.field_3331 = null;
        }

        if (this.field_3357 != null && !this.field_3357.isAlive()) {
            this.field_3357 = null;
        }

        if (this.field_3329 != null) {
            if (!this.field_3329.isAlive()) {
                this.method_2650(null);
            } else if (this.field_3356 > 0) {
                this.field_3356--;
            } else {
                this.method_2650(null);
            }
        }

        this.method_2642();
        this.field_3320 = this.field_3319;
        this.field_3314 = this.field_3313;
        this.field_3316 = this.field_3315;
        this.prevYaw = this.yaw;
        this.prevPitch = this.pitch;
        this.world.profiler.pop();
    }

    protected void method_2596() {
        this.deathTime++;
        if (this.deathTime == 20) {
            if (!this.world.isClient && (this.field_3332 > 0 || this.method_2597()) && !this.method_2662() && this.world.getGameRules().getBoolean("doMobLoot")
                )
             {
                int var1 = this.method_2585(this.field_3331);

                while (var1 > 0) {
                    int var2 = ExperienceOrbEntity.roundToOrbSize(var1);
                    var1 -= var2;
                    this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var2));
                }
            }

            this.remove();

            for (int var8 = 0; var8 < 20; var8++) {
                double var9 = this.random.nextGaussian() * 0.02;
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                this.world
                    .spawnParticle(
                        "explode",
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var9,
                        var4,
                        var6
                    );
            }
        }
    }

    protected int method_2664(int var1) {
        int var2 = EnchantmentHelper.method_4650(this);
        return var2 > 0 && this.random.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
    }

    protected int method_2585(PlayerEntity var1) {
        if (this.experiencePoints > 0) {
            int var2 = this.experiencePoints;
            ItemStack[] var3 = this.getArmorStacks();

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var3[var4] != null && this.armorDropChances[var4] <= 1.0F) {
                    var2 += 1 + this.random.nextInt(3);
                }
            }

            return var2;
        } else {
            return this.experiencePoints;
        }
    }

    protected boolean method_2597() {
        return false;
    }

    public void playSpawnEffects() {
        for (int var1 = 0; var1 < 20; var1++) {
            double var2 = this.random.nextGaussian() * 0.02;
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = 10.0;
            this.world
                .spawnParticle(
                    "explode",
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width - var2 * var8,
                    this.y + this.random.nextFloat() * this.height - var4 * var8,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width - var6 * var8,
                    var2,
                    var4,
                    var6
                );
        }
    }

    @Override
    public void tickRiding() {
        super.tickRiding();
        this.field_3317 = this.field_3318;
        this.field_3318 = 0.0F;
        this.fallDistance = 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.heightOffset = 0.0F;
        this.field_3339 = var1;
        this.field_3340 = var3;
        this.field_3341 = var5;
        this.field_3342 = var7;
        this.field_3343 = var8;
        this.field_3338 = var9;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            for (int var1 = 0; var1 < 5; var1++) {
                ItemStack var2 = this.method_4484(var1);
                if (!ItemStack.equalsAll(var2, this.field_5336[var1])) {
                    ((ServerWorld)this.world).getEntityTracker().sendToOtherTrackingEntities(this, new EntityEquipmentUpdateS2CPacket(this.id, var1, var2));
                    this.field_5336[var1] = var2 == null ? null : var2.copy();
                }
            }

            int var12 = this.method_4477();
            if (var12 > 0) {
                if (this.field_3334 <= 0) {
                    this.field_3334 = 20 * (30 - var12);
                }

                this.field_3334--;
                if (this.field_3334 <= 0) {
                    this.method_4486(var12 - 1);
                }
            }
        }

        this.method_2651();
        double var13 = this.x - this.prevX;
        double var3 = this.z - this.prevZ;
        float var5 = (float)(var13 * var13 + var3 * var3);
        float var6 = this.field_3313;
        float var7 = 0.0F;
        this.field_3317 = this.field_3318;
        float var8 = 0.0F;
        if (!(var5 <= 0.0025000002F)) {
            var8 = 1.0F;
            var7 = (float)Math.sqrt(var5) * 3.0F;
            var6 = (float)Math.atan2(var3, var13) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.field_3293 > 0.0F) {
            var6 = this.yaw;
        }

        if (!this.onGround) {
            var8 = 0.0F;
        }

        this.field_3318 = this.field_3318 + (var8 - this.field_3318) * 0.3F;
        this.world.profiler.push("headTurn");
        if (this.method_2608()) {
            this.bodyControl.tick();
        } else {
            float var9 = MathHelper.wrapDegrees(var6 - this.field_3313);
            this.field_3313 += var9 * 0.3F;
            float var10 = MathHelper.wrapDegrees(this.yaw - this.field_3313);
            boolean var11 = var10 < -90.0F || var10 >= 90.0F;
            if (var10 < -75.0F) {
                var10 = -75.0F;
            }

            if (var10 >= 75.0F) {
                var10 = 75.0F;
            }

            this.field_3313 = this.yaw - var10;
            if (var10 * var10 > 2500.0F) {
                this.field_3313 += var10 * 0.2F;
            }

            if (var11) {
                var7 *= -1.0F;
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("rangeChecks");

        while (this.yaw - this.prevYaw < -180.0F) {
            this.prevYaw -= 360.0F;
        }

        while (this.yaw - this.prevYaw >= 180.0F) {
            this.prevYaw += 360.0F;
        }

        while (this.field_3313 - this.field_3314 < -180.0F) {
            this.field_3314 -= 360.0F;
        }

        while (this.field_3313 - this.field_3314 >= 180.0F) {
            this.field_3314 += 360.0F;
        }

        while (this.pitch - this.prevPitch < -180.0F) {
            this.prevPitch -= 360.0F;
        }

        while (this.pitch - this.prevPitch >= 180.0F) {
            this.prevPitch += 360.0F;
        }

        while (this.field_3315 - this.field_3316 < -180.0F) {
            this.field_3316 -= 360.0F;
        }

        while (this.field_3315 - this.field_3316 >= 180.0F) {
            this.field_3316 += 360.0F;
        }

        this.world.profiler.pop();
        this.field_3319 += var7;
    }

    public void method_2667(int var1) {
        if (this.health > 0) {
            this.method_2668(this.method_2600() + var1);
            if (this.health > this.method_2599()) {
                this.method_2668(this.method_2599());
            }

            this.timeUntilRegen = this.field_3310 / 2;
        }
    }

    public abstract int method_2599();

    public int method_2600() {
        return this.health;
    }

    public void method_2668(int var1) {
        this.health = var1;
        if (var1 > this.method_2599()) {
            var1 = this.method_2599();
        }
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        if (this.world.isClient) {
            return false;
        }

        this.mobTicks = 0;
        if (this.health <= 0) {
            return false;
        }

        if (var1.isFire() && this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
            return false;
        }

        if ((var1 == DamageSource.ANVIL || var1 == DamageSource.FALLING_BLOCK) && this.method_4484(4) != null) {
            this.method_4484(4).method_3406(var2 * 4 + this.random.nextInt(var2 * 2), this);
            var2 = (int)(var2 * 0.75F);
        }

        this.field_3309 = 1.5F;
        boolean var3 = true;
        if (this.timeUntilRegen > this.field_3310 / 2.0F) {
            if (var2 <= this.field_3345) {
                return false;
            }

            this.method_2653(var1, var2 - this.field_3345);
            this.field_3345 = var2;
            var3 = false;
        } else {
            this.field_3345 = var2;
            this.field_3295 = this.health;
            this.timeUntilRegen = this.field_3310;
            this.method_2653(var1, var2);
            this.hurtTime = this.field_3298 = 10;
        }

        this.field_3299 = 0.0F;
        Entity var4 = var1.getAttacker();
        if (var4 != null) {
            if (var4 instanceof MobEntity) {
                this.method_2650((MobEntity)var4);
            }

            if (var4 instanceof PlayerEntity) {
                this.field_3332 = 100;
                this.field_3331 = (PlayerEntity)var4;
            } else if (var4 instanceof WolfEntity) {
                WolfEntity var5 = (WolfEntity)var4;
                if (var5.isTamed()) {
                    this.field_3332 = 100;
                    this.field_3331 = null;
                }
            }
        }

        if (var3) {
            this.world.sendEntityStatus(this, (byte)2);
            if (var1 != DamageSource.DROWN) {
                this.scheduleVelocityUpdate();
            }

            if (var4 != null) {
                double var9 = var4.x - this.x;

                double var7;
                for (var7 = var4.z - this.z; var9 * var9 + var7 * var7 < 1.0E-4; var7 = (Math.random() - Math.random()) * 0.01) {
                    var9 = (Math.random() - Math.random()) * 0.01;
                }

                this.field_3299 = (float)(Math.atan2(var7, var9) * 180.0 / (float) Math.PI) - this.yaw;
                this.method_2584(var4, var2, var9, var7);
            } else {
                this.field_3299 = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.health <= 0) {
            if (var3) {
                this.playSound(this.getDeathSound(), this.method_2602(), this.method_2665());
            }

            this.dropInventory(var1);
        } else if (var3) {
            this.playSound(this.getHurtSound(), this.method_2602(), this.method_2665());
        }

        return true;
    }

    protected float method_2665() {
        return this.method_2662()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    public int method_2601() {
        int var1 = 0;

        for (ItemStack var5 : this.getArmorStacks()) {
            if (var5 != null && var5.getItem() instanceof ArmorItem) {
                int var6 = ((ArmorItem)var5.getItem()).protection;
                var1 += var6;
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.hurtTime = this.field_3298 = 10;
        this.field_3299 = 0.0F;
    }

    protected void method_2670(int var1) {
    }

    protected int method_2626(DamageSource var1, int var2) {
        if (!var1.bypassesArmor()) {
            int var3 = 25 - this.method_2601();
            int var4 = var2 * var3 + this.field_3296;
            this.method_2670(var2);
            var2 = var4 / 25;
            this.field_3296 = var4 % 25;
        }

        return var2;
    }

    protected int method_2648(DamageSource var1, int var2) {
        if (this.hasStatusEffect(StatusEffect.RESISTANCE)) {
            int var3 = (this.getStatusEffect(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5;
            int var4 = 25 - var3;
            int var5 = var2 * var4 + this.field_3296;
            var2 = var5 / 25;
            this.field_3296 = var5 % 25;
        }

        if (var2 <= 0) {
            return 0;
        }

        int var6 = EnchantmentHelper.method_3524(this.getArmorStacks(), var1);
        if (var6 > 20) {
            var6 = 20;
        }

        if (var6 > 0 && var6 <= 20) {
            int var7 = 25 - var6;
            int var8 = var2 * var7 + this.field_3296;
            var2 = var8 / 25;
            this.field_3296 = var8 % 25;
        }

        return var2;
    }

    protected void method_2653(DamageSource var1, int var2) {
        if (!this.method_4447()) {
            var2 = this.method_2626(var1, var2);
            var2 = this.method_2648(var1, var2);
            int var3 = this.method_2600();
            this.health -= var2;
            this.field_6125.method_5364(var1, var3, var2);
        }
    }

    protected float method_2602() {
        return 1.0F;
    }

    protected String getAmbientSound() {
        return null;
    }

    protected String getHurtSound() {
        return "damage.hit";
    }

    protected String getDeathSound() {
        return "damage.hit";
    }

    public void method_2584(Entity var1, int var2, double var3, double var5) {
        this.velocityDirty = true;
        float var7 = MathHelper.sqrt(var3 * var3 + var5 * var5);
        float var8 = 0.4F;
        this.velocityX /= 2.0;
        this.velocityY /= 2.0;
        this.velocityZ /= 2.0;
        this.velocityX -= var3 / var7 * var8;
        this.velocityY += var8;
        this.velocityZ -= var5 / var7 * var8;
        if (this.velocityY > 0.4F) {
            this.velocityY = 0.4F;
        }
    }

    public void dropInventory(DamageSource var1) {
        Entity var2 = var1.getAttacker();
        MobEntity var3 = this.method_5390();
        if (this.field_3287 >= 0 && var3 != null) {
            var3.updateKilledAdvancementCriterion(this, this.field_3287);
        }

        if (var2 != null) {
            var2.method_2501(this);
        }

        this.field_3304 = true;
        if (!this.world.isClient) {
            int var4 = 0;
            if (var2 instanceof PlayerEntity) {
                var4 = EnchantmentHelper.method_4655((MobEntity)var2);
            }

            if (!this.method_2662() && this.world.getGameRules().getBoolean("doMobLoot")) {
                this.method_2587(this.field_3332 > 0, var4);
                this.method_4472(this.field_3332 > 0, var4);
                if (this.field_3332 > 0) {
                    int var5 = this.random.nextInt(200) - var4;
                    if (var5 < 5) {
                        this.dropRandomItem(var5 <= 0 ? 1 : 0);
                    }
                }
            }
        }

        this.world.sendEntityStatus(this, (byte)3);
    }

    protected void dropRandomItem(int var1) {
    }

    protected void method_2587(boolean var1, int var2) {
        int var3 = this.dropOnDeathItemId();
        if (var3 > 0) {
            int var4 = this.random.nextInt(3);
            if (var2 > 0) {
                var4 += this.random.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.method_2526(var3, 1);
            }
        }
    }

    protected int dropOnDeathItemId() {
        return 0;
    }

    @Override
    protected void method_2490(float var1) {
        super.method_2490(var1);
        int var2 = MathHelper.ceil(var1 - 3.0F);
        if (var2 > 0) {
            if (var2 > 4) {
                this.playSound("damage.fallbig", 1.0F, 1.0F);
            } else {
                this.playSound("damage.fallsmall", 1.0F, 1.0F);
            }

            this.damage(DamageSource.FALL, var2);
            int var3 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.y - 0.2F - this.heightOffset), MathHelper.floor(this.z));
            if (var3 > 0) {
                BlockSoundGroup var4 = Block.BLOCKS[var3].soundGroup;
                this.playSound(var4.getStepId(), var4.getVolume() * 0.5F, var4.getPitch() * 0.75F);
            }
        }
    }

    public void method_2657(float var1, float var2) {
        if (!this.isTouchingWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
            if (!this.method_2469() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                float var9 = 0.91F;
                if (this.onGround) {
                    var9 = 0.54600006F;
                    int var4 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
                    if (var4 > 0) {
                        var9 = Block.BLOCKS[var4].slipperiness * 0.91F;
                    }
                }

                float var12 = 0.16277136F / (var9 * var9 * var9);
                float var13;
                if (this.onGround) {
                    if (this.method_2608()) {
                        var13 = this.method_2622();
                    } else {
                        var13 = this.field_3289;
                    }

                    var13 *= var12;
                } else {
                    var13 = this.field_3290;
                }

                this.updateVelocity(var1, var2, var13);
                var9 = 0.91F;
                if (this.onGround) {
                    var9 = 0.54600006F;
                    int var6 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
                    if (var6 > 0) {
                        var9 = Block.BLOCKS[var6].slipperiness * 0.91F;
                    }
                }

                if (this.method_2660()) {
                    float var15 = 0.15F;
                    if (this.velocityX < -var15) {
                        this.velocityX = -var15;
                    }

                    if (this.velocityX > var15) {
                        this.velocityX = var15;
                    }

                    if (this.velocityZ < -var15) {
                        this.velocityZ = -var15;
                    }

                    if (this.velocityZ > var15) {
                        this.velocityZ = var15;
                    }

                    this.fallDistance = 0.0F;
                    if (this.velocityY < -0.15) {
                        this.velocityY = -0.15;
                    }

                    boolean var7 = this.isSneaking() && this instanceof PlayerEntity;
                    if (var7 && this.velocityY < 0.0) {
                        this.velocityY = 0.0;
                    }
                }

                this.move(this.velocityX, this.velocityY, this.velocityZ);
                if (this.horizontalCollision && this.method_2660()) {
                    this.velocityY = 0.2;
                }

                if (this.world.isClient
                    && (!this.world.isPosLoaded((int)this.x, 0, (int)this.z) || !this.world.getChunkFromPos((int)this.x, (int)this.z).loaded)) {
                    if (this.y > 0.0) {
                        this.velocityY = -0.1;
                    } else {
                        this.velocityY = 0.0;
                    }
                } else {
                    this.velocityY -= 0.08;
                }

                this.velocityY *= 0.98F;
                this.velocityX *= var9;
                this.velocityZ *= var9;
            } else {
                double var8 = this.y;
                this.updateVelocity(var1, var2, 0.02F);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= 0.5;
                this.velocityY *= 0.5;
                this.velocityZ *= 0.5;
                this.velocityY -= 0.02;
                if (this.horizontalCollision && this.doesNotCollide(this.velocityX, this.velocityY + 0.6F - this.y + var8, this.velocityZ)) {
                    this.velocityY = 0.3F;
                }
            }
        } else {
            double var3 = this.y;
            this.updateVelocity(var1, var2, this.method_2608() ? 0.04F : 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
            this.velocityY -= 0.02;
            if (this.horizontalCollision && this.doesNotCollide(this.velocityX, this.velocityY + 0.6F - this.y + var3, this.velocityZ)) {
                this.velocityY = 0.3F;
            }
        }

        this.field_3308 = this.field_3309;
        double var11 = this.x - this.prevX;
        double var14 = this.z - this.prevZ;
        float var16 = MathHelper.sqrt(var11 * var11 + var14 * var14) * 4.0F;
        if (var16 > 1.0F) {
            var16 = 1.0F;
        }

        this.field_3309 = this.field_3309 + (var16 - this.field_3309) * 0.4F;
        this.field_3330 = this.field_3330 + this.field_3309;
    }

    public boolean method_2660() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.boundingBox.minY);
        int var3 = MathHelper.floor(this.z);
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 == Block.LADDER_BLOCK.id || var4 == Block.VINE.id;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        if (this.health < -32768) {
            this.health = -32768;
        }

        var1.putShort("Health", (short)this.health);
        var1.putShort("HurtTime", (short)this.hurtTime);
        var1.putShort("DeathTime", (short)this.deathTime);
        var1.putShort("AttackTime", (short)this.attackTime);
        var1.putBoolean("CanPickUpLoot", this.canPickUpLoot());
        var1.putBoolean("PersistenceRequired", this.persistent);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.armorInventory.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.armorInventory[var3] != null) {
                this.armorInventory[var3].toNbt(var4);
            }

            var2.addItem(var4);
        }

        var1.put("Equipment", var2);
        if (!this.effects.isEmpty()) {
            NbtList var6 = new NbtList();

            for (StatusEffectInstance var5 : this.effects.values()) {
                var6.addItem(var5.toNbt(new NbtCompound()));
            }

            var1.put("ActiveEffects", var6);
        }

        NbtList var7 = new NbtList();

        for (int var9 = 0; var9 < this.armorDropChances.length; var9++) {
            var7.addItem(new NbtFloat(var9 + "", this.armorDropChances[var9]));
        }

        var1.put("DropChances", var7);
        var1.putString("CustomName", this.method_5391());
        var1.putBoolean("CustomNameVisible", this.hasNoAi());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.health = var1.getShort("Health");
        if (!var1.contains("Health")) {
            this.health = this.method_2599();
        }

        this.hurtTime = var1.getShort("HurtTime");
        this.deathTime = var1.getShort("DeathTime");
        this.attackTime = var1.getShort("AttackTime");
        this.setCanPickUpLoot(var1.getBoolean("CanPickUpLoot"));
        this.persistent = var1.getBoolean("PersistenceRequired");
        if (var1.contains("CustomName") && var1.getString("CustomName").length() > 0) {
            this.method_5397(var1.getString("CustomName"));
        }

        this.setAiDisabled(var1.getBoolean("CustomNameVisible"));
        if (var1.contains("Equipment")) {
            NbtList var2 = var1.getList("Equipment");

            for (int var3 = 0; var3 < this.armorInventory.length; var3++) {
                this.armorInventory[var3] = ItemStack.fromNbt((NbtCompound)var2.getItem(var3));
            }
        }

        if (var1.contains("ActiveEffects")) {
            NbtList var6 = var1.getList("ActiveEffects");

            for (int var8 = 0; var8 < var6.size(); var8++) {
                NbtCompound var4 = (NbtCompound)var6.getItem(var8);
                StatusEffectInstance var5 = StatusEffectInstance.fromNbt(var4);
                this.effects.put(var5.getEffectId(), var5);
            }
        }

        if (var1.contains("DropChances")) {
            NbtList var7 = var1.getList("DropChances");

            for (int var9 = 0; var9 < var7.size(); var9++) {
                this.armorDropChances[var9] = ((NbtFloat)var7.getItem(var9)).value;
            }
        }
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.health > 0;
    }

    public boolean method_2607() {
        return false;
    }

    public void setForwardSpeed(float var1) {
        this.field_3348 = var1;
    }

    public void method_2655(boolean var1) {
        this.field_3350 = var1;
    }

    public void method_2651() {
        if (this.field_3327 > 0) {
            this.field_3327--;
        }

        if (this.field_3338 > 0) {
            double var1 = this.x + (this.field_3339 - this.x) / this.field_3338;
            double var3 = this.y + (this.field_3340 - this.y) / this.field_3338;
            double var5 = this.z + (this.field_3341 - this.z) / this.field_3338;
            double var7 = MathHelper.wrapDegrees(this.field_3342 - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.field_3338);
            this.pitch = (float)(this.pitch + (this.field_3343 - this.pitch) / this.field_3338);
            this.field_3338--;
            this.updatePosition(var1, var3, var5);
            this.setRotation(this.yaw, this.pitch);
        } else if (!this.isRemote()) {
            this.velocityX *= 0.98;
            this.velocityY *= 0.98;
            this.velocityZ *= 0.98;
        }

        if (Math.abs(this.velocityX) < 0.005) {
            this.velocityX = 0.0;
        }

        if (Math.abs(this.velocityY) < 0.005) {
            this.velocityY = 0.0;
        }

        if (Math.abs(this.velocityZ) < 0.005) {
            this.velocityZ = 0.0;
        }

        this.world.profiler.push("ai");
        if (this.method_2610()) {
            this.field_3350 = false;
            this.field_3347 = 0.0F;
            this.field_3348 = 0.0F;
            this.field_3349 = 0.0F;
        } else if (this.isRemote()) {
            if (this.method_2608()) {
                this.world.profiler.push("newAi");
                this.creatureTick();
                this.world.profiler.pop();
            } else {
                this.world.profiler.push("oldAi");
                this.method_2635();
                this.world.profiler.pop();
                this.field_3315 = this.yaw;
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("jump");
        if (this.field_3350) {
            if (this.isTouchingWater() || this.method_2469()) {
                this.velocityY += 0.04F;
            } else if (this.onGround && this.field_3327 == 0) {
                this.method_2612();
                this.field_3327 = 10;
            }
        } else {
            this.field_3327 = 0;
        }

        this.world.profiler.pop();
        this.world.profiler.push("travel");
        this.field_3347 *= 0.98F;
        this.field_3348 *= 0.98F;
        this.field_3349 *= 0.9F;
        float var11 = this.field_3289;
        this.field_3289 = this.field_3289 * this.getSpeed();
        this.method_2657(this.field_3347, this.field_3348);
        this.field_3289 = var11;
        this.world.profiler.pop();
        this.world.profiler.push("push");
        if (!this.world.isClient) {
            this.method_4478();
        }

        this.world.profiler.pop();
        this.world.profiler.push("looting");
        if (!this.world.isClient && this.canPickUpLoot() && !this.field_3304 && this.world.getGameRules().getBoolean("mobGriefing")) {
            for (ItemEntity var4 : this.world.getEntitiesInBox(ItemEntity.class, this.boundingBox.expand(1.0, 0.0, 1.0))) {
                if (!var4.removed && var4.method_4548() != null) {
                    ItemStack var13 = var4.method_4548();
                    int var6 = method_4471(var13);
                    if (var6 > -1) {
                        boolean var14 = true;
                        ItemStack var8 = this.method_4484(var6);
                        if (var8 != null) {
                            if (var6 == 0) {
                                if (var13.getItem() instanceof SwordItem && !(var8.getItem() instanceof SwordItem)) {
                                    var14 = true;
                                } else if (var13.getItem() instanceof SwordItem && var8.getItem() instanceof SwordItem) {
                                    SwordItem var9 = (SwordItem)var13.getItem();
                                    SwordItem var10 = (SwordItem)var8.getItem();
                                    if (var9.method_4632() == var10.method_4632()) {
                                        var14 = var13.getData() > var8.getData() || var13.hasNbt() && !var8.hasNbt();
                                    } else {
                                        var14 = var9.method_4632() > var10.method_4632();
                                    }
                                } else {
                                    var14 = false;
                                }
                            } else if (var13.getItem() instanceof ArmorItem && !(var8.getItem() instanceof ArmorItem)) {
                                var14 = true;
                            } else if (var13.getItem() instanceof ArmorItem && var8.getItem() instanceof ArmorItem) {
                                ArmorItem var15 = (ArmorItem)var13.getItem();
                                ArmorItem var16 = (ArmorItem)var8.getItem();
                                if (var15.protection == var16.protection) {
                                    var14 = var13.getData() > var8.getData() || var13.hasNbt() && !var8.hasNbt();
                                } else {
                                    var14 = var15.protection > var16.protection;
                                }
                            } else {
                                var14 = false;
                            }
                        }

                        if (var14) {
                            if (var8 != null && this.random.nextFloat() - 0.1F < this.armorDropChances[var6]) {
                                this.dropItem(var8, 0.0F);
                            }

                            this.setArmorSlot(var6, var13);
                            this.armorDropChances[var6] = 2.0F;
                            this.persistent = true;
                            this.method_3162(var4, 1);
                            var4.remove();
                        }
                    }
                }
            }
        }

        this.world.profiler.pop();
    }

    protected void method_4478() {
        List var1 = this.world.getEntitiesIn(this, this.boundingBox.expand(0.2F, 0.0, 0.2F));
        if (var1 != null && !var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                if (var3.isPushable()) {
                    this.method_4483(var3);
                }
            }
        }
    }

    protected void method_4483(Entity var1) {
        var1.pushAwayFrom(this);
    }

    protected boolean method_2608() {
        return false;
    }

    protected boolean isRemote() {
        return !this.world.isClient;
    }

    protected boolean method_2610() {
        return this.health <= 0;
    }

    public boolean method_2611() {
        return false;
    }

    protected void method_2612() {
        this.velocityY = 0.42F;
        if (this.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
            this.velocityY = this.velocityY + (this.getStatusEffect(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
        }

        if (this.isSprinting()) {
            float var1 = this.yaw * (float) (Math.PI / 180.0);
            this.velocityX = this.velocityX - MathHelper.sin(var1) * 0.2F;
            this.velocityZ = this.velocityZ + MathHelper.cos(var1) * 0.2F;
        }

        this.velocityDirty = true;
    }

    protected boolean canImmediatelyDespawn() {
        return true;
    }

    protected void checkDespawn() {
        if (!this.persistent) {
            PlayerEntity var1 = this.world.getClosestPlayer(this, -1.0);
            if (var1 != null) {
                double var2 = var1.x - this.x;
                double var4 = var1.y - this.y;
                double var6 = var1.z - this.z;
                double var8 = var2 * var2 + var4 * var4 + var6 * var6;
                if (this.canImmediatelyDespawn() && var8 > 16384.0) {
                    this.remove();
                }

                if (this.mobTicks > 600 && this.random.nextInt(800) == 0 && var8 > 1024.0 && this.canImmediatelyDespawn()) {
                    this.remove();
                } else if (var8 < 1024.0) {
                    this.mobTicks = 0;
                }
            }
        }
    }

    protected void creatureTick() {
        this.mobTicks++;
        this.world.profiler.push("checkDespawn");
        this.checkDespawn();
        this.world.profiler.pop();
        this.world.profiler.push("sensing");
        this.visibilityCache.clear();
        this.world.profiler.pop();
        this.world.profiler.push("targetSelector");
        this.attackGoals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("goalSelector");
        this.goals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("navigation");
        this.navigation.tick();
        this.world.profiler.pop();
        this.world.profiler.push("mob tick");
        this.mobTick();
        this.world.profiler.pop();
        this.world.profiler.push("controls");
        this.world.profiler.push("move");
        this.entityMotionHelper.updateMovement();
        this.world.profiler.swap("look");
        this.lookControl.tick();
        this.world.profiler.swap("jump");
        this.jumpControl.tick();
        this.world.profiler.pop();
        this.world.profiler.pop();
    }

    protected void mobTick() {
    }

    protected void method_2635() {
        this.mobTicks++;
        this.checkDespawn();
        this.field_3347 = 0.0F;
        this.field_3348 = 0.0F;
        float var1 = 8.0F;
        if (this.random.nextFloat() < 0.02F) {
            PlayerEntity var2 = this.world.getClosestPlayer(this, var1);
            if (var2 != null) {
                this.field_3328 = var2;
                this.field_3353 = 10 + this.random.nextInt(20);
            } else {
                this.field_3349 = (this.random.nextFloat() - 0.5F) * 20.0F;
            }
        }

        if (this.field_3328 != null) {
            this.lookAtEntity(this.field_3328, 10.0F, this.getLookPitchSpeed());
            if (this.field_3353-- <= 0 || this.field_3328.removed || this.field_3328.squaredDistanceTo(this) > var1 * var1) {
                this.field_3328 = null;
            }
        } else {
            if (this.random.nextFloat() < 0.05F) {
                this.field_3349 = (this.random.nextFloat() - 0.5F) * 20.0F;
            }

            this.yaw = this.yaw + this.field_3349;
            this.pitch = this.field_3351;
        }

        boolean var4 = this.isTouchingWater();
        boolean var3 = this.method_2469();
        if (var4 || var3) {
            this.field_3350 = this.random.nextFloat() < 0.8F;
        }
    }

    protected void method_4479() {
        int var1 = this.method_4480();
        if (this.field_5340) {
            this.field_5341++;
            if (this.field_5341 >= var1) {
                this.field_5341 = 0;
                this.field_5340 = false;
            }
        } else {
            this.field_5341 = 0;
        }

        this.field_3293 = (float)this.field_5341 / var1;
    }

    public int getLookPitchSpeed() {
        return 40;
    }

    public void lookAtEntity(Entity var1, float var2, float var3) {
        double var4 = var1.x - this.x;
        double var8 = var1.z - this.z;
        double var6;
        if (var1 instanceof MobEntity) {
            MobEntity var10 = (MobEntity)var1;
            var6 = var10.y + var10.getEyeHeight() - (this.y + this.getEyeHeight());
        } else {
            var6 = (var1.boundingBox.minY + var1.boundingBox.maxY) / 2.0 - (this.y + this.getEyeHeight());
        }

        double var14 = MathHelper.sqrt(var4 * var4 + var8 * var8);
        float var12 = (float)(Math.atan2(var8, var4) * 180.0 / (float) Math.PI) - 90.0F;
        float var13 = (float)(-(Math.atan2(var6, var14) * 180.0 / (float) Math.PI));
        this.pitch = this.changeAngle(this.pitch, var13, var3);
        this.yaw = this.changeAngle(this.yaw, var12, var2);
    }

    private float changeAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    public boolean canSpawn() {
        return this.world.hasEntityIn(this.boundingBox)
            && this.world.doesBoxCollide(this, this.boundingBox).isEmpty()
            && !this.world.containsFluid(this.boundingBox);
    }

    @Override
    protected void destroy() {
        this.damage(DamageSource.OUT_OF_WORLD, 4);
    }

    @Override
    public Vec3d getRotation() {
        return this.method_2666(1.0F);
    }

    @Environment(EnvType.CLIENT)
    public float method_2661(float var1) {
        float var2 = this.field_3293 - this.field_3292;
        if (var2 < 0.0F) {
            var2++;
        }

        return this.field_3292 + var2 * var1;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d method_2663(float var1) {
        if (var1 == 1.0F) {
            return this.world.getVectorPool().getOrCreate(this.x, this.y, this.z);
        }

        double var2 = this.prevX + (this.x - this.prevX) * var1;
        double var4 = this.prevY + (this.y - this.prevY) * var1;
        double var6 = this.prevZ + (this.z - this.prevZ) * var1;
        return this.world.getVectorPool().getOrCreate(var2, var4, var6);
    }

    public Vec3d method_2666(float var1) {
        if (var1 == 1.0F) {
            float var8 = MathHelper.cos(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var9 = MathHelper.sin(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var10 = -MathHelper.cos(-this.pitch * (float) (Math.PI / 180.0));
            float var11 = MathHelper.sin(-this.pitch * (float) (Math.PI / 180.0));
            return this.world.getVectorPool().getOrCreate(var9 * var10, var11, var8 * var10);
        } else {
            float var2 = this.prevPitch + (this.pitch - this.prevPitch) * var1;
            float var3 = this.prevYaw + (this.yaw - this.prevYaw) * var1;
            float var4 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var5 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var6 = -MathHelper.cos(-var2 * (float) (Math.PI / 180.0));
            float var7 = MathHelper.sin(-var2 * (float) (Math.PI / 180.0));
            return this.world.getVectorPool().getOrCreate(var5 * var6, var7, var4 * var6);
        }
    }

    public int getLimitPerChunk() {
        return 4;
    }

    @Environment(EnvType.CLIENT)
    public float method_2638() {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    public BlockHitResult method_2578(double var1, float var3) {
        Vec3d var4 = this.method_2663(var3);
        Vec3d var5 = this.method_2666(var3);
        Vec3d var6 = var4.offset(var5.x * var1, var5.y * var1, var5.z * var1);
        return this.world.rayTrace(var4, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 2) {
            this.field_3309 = 1.5F;
            this.timeUntilRegen = this.field_3310;
            this.hurtTime = this.field_3298 = 10;
            this.field_3299 = 0.0F;
            this.playSound(this.getHurtSound(), this.method_2602(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.damage(DamageSource.GENERIC, 0);
        } else if (var1 == 3) {
            this.playSound(this.getDeathSound(), this.method_2602(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.health = 0;
            this.dropInventory(DamageSource.GENERIC);
        } else {
            super.handleStatus(var1);
        }
    }

    public boolean method_2641() {
        return false;
    }

    protected void method_2642() {
        Iterator var1 = this.effects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.effects.get(var2);

            try {
                if (!var3.method_2452(this)) {
                    if (!this.world.isClient) {
                        var1.remove();
                        this.method_2649(var3);
                    }
                } else if (var3.getDuration() % 600 == 0) {
                    this.method_2628(var3);
                }
            } catch (Throwable var11) {
                CrashReport var5 = CrashReport.create(var11, "Ticking mob effect instance");
                CrashReportSection var6 = var5.addElement("Mob effect being ticked");
                var6.add("Effect Name", new MobEntityEffectNameProvider(this, var3));
                var6.add("Effect ID", new MobEntityEffectIDProvider(this, var3));
                var6.add("Effect Duration", new MobEntityEffectDurationProvider(this, var3));
                var6.add("Effect Amplifier", new MobEntityEffectAmplifierProvider(this, var3));
                var6.add("Effect is Splash", new MobEntityEffectIsSplashProvider(this, var3));
                var6.add("Effect is Ambient", new MobEntityEffectIsAmbientProvider(this, var3));
                throw new CrashException(var5);
            }
        }

        if (this.field_3358) {
            if (!this.world.isClient) {
                if (this.effects.isEmpty()) {
                    this.dataTracker.setProperty(9, (byte)0);
                    this.dataTracker.setProperty(8, 0);
                    this.setInvisible(false);
                } else {
                    int var12 = StatusEffectStrings.method_3475(this.effects.values());
                    this.dataTracker.setProperty(9, Byte.valueOf((byte)(StatusEffectStrings.method_4633(this.effects.values()) ? 1 : 0)));
                    this.dataTracker.setProperty(8, var12);
                    this.setInvisible(this.method_4481(StatusEffect.INVISIBILITY.id));
                }
            }

            this.field_3358 = false;
        }

        int var13 = this.dataTracker.getInt(8);
        boolean var14 = this.dataTracker.getByte(9) > 0;
        if (var13 > 0) {
            boolean var4 = false;
            if (!this.isInvisible()) {
                var4 = this.random.nextBoolean();
            } else {
                var4 = this.random.nextInt(15) == 0;
            }

            if (var14) {
                var4 &= this.random.nextInt(5) == 0;
            }

            if (var4 && var13 > 0) {
                double var16 = (var13 >> 16 & 0xFF) / 255.0;
                double var7 = (var13 >> 8 & 0xFF) / 255.0;
                double var9 = (var13 >> 0 & 0xFF) / 255.0;
                this.world
                    .spawnParticle(
                        var14 ? "mobSpellAmbient" : "mobSpell",
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height - this.heightOffset,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        var16,
                        var7,
                        var9
                    );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Texture method_2630(ItemStack var1, int var2) {
        return var1.method_5465();
    }

    public void method_2643() {
        Iterator var1 = this.effects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.effects.get(var2);
            if (!this.world.isClient) {
                var1.remove();
                this.method_2649(var3);
            }
        }
    }

    public Collection getEffects() {
        return this.effects.values();
    }

    public boolean method_4481(int var1) {
        return this.effects.containsKey(var1);
    }

    public boolean hasStatusEffect(StatusEffect var1) {
        return this.effects.containsKey(var1.id);
    }

    public StatusEffectInstance getStatusEffect(StatusEffect var1) {
        return (StatusEffectInstance)this.effects.get(var1.id);
    }

    public void method_2654(StatusEffectInstance var1) {
        if (this.shouldApplyEffect(var1)) {
            if (this.effects.containsKey(var1.getEffectId())) {
                ((StatusEffectInstance)this.effects.get(var1.getEffectId())).setFrom(var1);
                this.method_2628((StatusEffectInstance)this.effects.get(var1.getEffectId()));
            } else {
                this.effects.put(var1.getEffectId(), var1);
                this.method_2582(var1);
            }
        }
    }

    /**
     * This will return {@code false} if the entity's group is {@link EntityGroup#UNDEAD}
     * and the effect is a {@link StatusEffect#REGENERATION} or {@link StatusEffect#POISON} effect.
     */
    public boolean shouldApplyEffect(StatusEffectInstance var1) {
        if (this.getEntityGroup() == EntityGroup.UNDEAD) {
            int var2 = var1.getEffectId();
            if (var2 == StatusEffect.REGENERATION.id || var2 == StatusEffect.POISON.id) {
                return false;
            }
        }

        return true;
    }

    public boolean isUndeadGroup() {
        return this.getEntityGroup() == EntityGroup.UNDEAD;
    }

    @Environment(EnvType.CLIENT)
    public void removeEffect(int var1) {
        this.effects.remove(var1);
    }

    public void method_4482(int var1) {
        StatusEffectInstance var2 = (StatusEffectInstance)this.effects.remove(var1);
        if (var2 != null) {
            this.method_2649(var2);
        }
    }

    protected void method_2582(StatusEffectInstance var1) {
        this.field_3358 = true;
    }

    protected void method_2628(StatusEffectInstance var1) {
        this.field_3358 = true;
    }

    protected void method_2649(StatusEffectInstance var1) {
        this.field_3358 = true;
    }

    public float getSpeed() {
        float var1 = 1.0F;
        if (this.hasStatusEffect(StatusEffect.SPEED)) {
            var1 *= 1.0F + 0.2F * (this.getStatusEffect(StatusEffect.SPEED).getAmplifier() + 1);
        }

        if (this.hasStatusEffect(StatusEffect.SLOWNESS)) {
            var1 *= 1.0F - 0.15F * (this.getStatusEffect(StatusEffect.SLOWNESS).getAmplifier() + 1);
        }

        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        return var1;
    }

    public void setPosition(double var1, double var3, double var5) {
        this.refreshPositionAndAngles(var1, var3, var5, this.yaw, this.pitch);
    }

    public boolean method_2662() {
        return false;
    }

    public EntityGroup getEntityGroup() {
        return EntityGroup.DEFAULT;
    }

    public void method_2586(ItemStack var1) {
        this.playSound("random.break", 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);

        for (int var2 = 0; var2 < 5; var2++) {
            Vec3d var3 = this.world.getVectorPool().getOrCreate((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            var3.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var3.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            Vec3d var4 = this.world.getVectorPool().getOrCreate((this.random.nextFloat() - 0.5) * 0.3, -this.random.nextFloat() * 0.6 - 0.3, 0.6);
            var4.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var4.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            var4 = var4.offset(this.x, this.y + this.getEyeHeight(), this.z);
            this.world.spawnParticle("iconcrack_" + var1.getItem().id, var4.x, var4.y, var4.z, var3.x, var3.y + 0.05, var3.z);
        }
    }

    @Override
    public int getSafeFallDistance() {
        if (this.method_2623() == null) {
            return 3;
        }

        int var1 = (int)(this.health - this.method_2599() * 0.33F);
        var1 -= (3 - this.world.difficulty) * 4;
        if (var1 < 0) {
            var1 = 0;
        }

        return var1 + 3;
    }

    public ItemStack method_2640() {
        return this.armorInventory[0];
    }

    public ItemStack method_4484(int var1) {
        return this.armorInventory[var1];
    }

    public ItemStack method_4485(int var1) {
        return this.armorInventory[var1 + 1];
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        this.armorInventory[var1] = var2;
    }

    @Override
    public ItemStack[] getArmorStacks() {
        return this.armorInventory;
    }

    protected void method_4472(boolean var1, int var2) {
        for (int var3 = 0; var3 < this.getArmorStacks().length; var3++) {
            ItemStack var4 = this.method_4484(var3);
            boolean var5 = this.armorDropChances[var3] > 1.0F;
            if (var4 != null && (var1 || var5) && this.random.nextFloat() - var2 * 0.01F < this.armorDropChances[var3]) {
                if (!var5 && var4.isDamageable()) {
                    int var6 = Math.max(var4.getMaxDamage() - 25, 1);
                    int var7 = var4.getMaxDamage() - this.random.nextInt(this.random.nextInt(var6) + 1);
                    if (var7 > var6) {
                        var7 = var6;
                    }

                    if (var7 < 1) {
                        var7 = 1;
                    }

                    var4.setDamage(var7);
                }

                this.dropItem(var4, 0.0F);
            }
        }
    }

    protected void method_4473() {
        if (this.random.nextFloat() < field_5344[this.world.difficulty]) {
            int var1 = this.random.nextInt(2);
            float var2 = this.world.difficulty == 3 ? 0.1F : 0.25F;
            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            for (int var3 = 3; var3 >= 0; var3--) {
                ItemStack var4 = this.method_4485(var3);
                if (var3 < 3 && this.random.nextFloat() < var2) {
                    break;
                }

                if (var4 == null) {
                    Item var5 = getArmorItem(var3 + 1, var1);
                    if (var5 != null) {
                        this.setArmorSlot(var3 + 1, new ItemStack(var5));
                    }
                }
            }
        }
    }

    public void method_3162(Entity var1, int var2) {
        if (!var1.removed && !this.world.isClient) {
            EntityTracker var3 = ((ServerWorld)this.world).getEntityTracker();
            if (var1 instanceof ItemEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }

            if (var1 instanceof AbstractArrowEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }
        }
    }

    public static int method_4471(ItemStack var0) {
        if (var0.id == Block.PUMPKIN.id || var0.id == Item.SKULL.id) {
            return 4;
        }

        if (var0.getItem() instanceof ArmorItem) {
            switch (((ArmorItem)var0.getItem()).slot) {
                case 0:
                    return 4;
                case 1:
                    return 3;
                case 2:
                    return 2;
                case 3:
                    return 1;
            }
        }

        return 0;
    }

    public static Item getArmorItem(int var0, int var1) {
        switch (var0) {
            case 4:
                if (var1 == 0) {
                    return Item.LEATHER_HELMET;
                } else if (var1 == 1) {
                    return Item.GOLD_HELMET;
                } else if (var1 == 2) {
                    return Item.CHAIN_HELMET;
                } else if (var1 == 3) {
                    return Item.IRON_HELMET;
                } else if (var1 == 4) {
                    return Item.DIAMOND_HELMET;
                }
            case 3:
                if (var1 == 0) {
                    return Item.LEATHER_CHESTPLATE;
                } else if (var1 == 1) {
                    return Item.GOLD_CHESTPLATE;
                } else if (var1 == 2) {
                    return Item.CHAIN_CHESTPLATE;
                } else if (var1 == 3) {
                    return Item.IRON_CHESTPLATE;
                } else if (var1 == 4) {
                    return Item.DIAMOND_CHESTPLATE;
                }
            case 2:
                if (var1 == 0) {
                    return Item.LEATHER_LEGGINGS;
                } else if (var1 == 1) {
                    return Item.GOLD_LEGGINGS;
                } else if (var1 == 2) {
                    return Item.CHAIN_LEGGINGS;
                } else if (var1 == 3) {
                    return Item.IRON_LEGGINGS;
                } else if (var1 == 4) {
                    return Item.DIAMOND_LEGGINGS;
                }
            case 1:
                if (var1 == 0) {
                    return Item.LEATHER_BOOTS;
                } else if (var1 == 1) {
                    return Item.GOLD_BOOTS;
                } else if (var1 == 2) {
                    return Item.CHAIN_BOOTS;
                } else if (var1 == 3) {
                    return Item.IRON_BOOTS;
                } else if (var1 == 4) {
                    return Item.DIAMOND_BOOTS;
                }
            default:
                return null;
        }
    }

    protected void method_4474() {
        if (this.method_2640() != null && this.random.nextFloat() < field_5338[this.world.difficulty]) {
            EnchantmentHelper.method_3522(this.random, this.method_2640(), 5 + this.world.difficulty * this.random.nextInt(6));
        }

        for (int var1 = 0; var1 < 4; var1++) {
            ItemStack var2 = this.method_4485(var1);
            if (var2 != null && this.random.nextFloat() < field_5343[this.world.difficulty]) {
                EnchantmentHelper.method_3522(this.random, var2, 5 + this.world.difficulty * this.random.nextInt(6));
            }
        }
    }

    public void method_4475() {
    }

    private int method_4480() {
        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            return 6 - (1 + this.getStatusEffect(StatusEffect.HASTE).getAmplifier()) * 1;
        } else {
            return this.hasStatusEffect(StatusEffect.MINING_FATIGUE) ? 6 + (1 + this.getStatusEffect(StatusEffect.MINING_FATIGUE).getAmplifier()) * 2 : 6;
        }
    }

    public void method_3207() {
        if (!this.field_5340 || this.field_5341 >= this.method_4480() / 2 || this.field_5341 < 0) {
            this.field_5341 = -1;
            this.field_5340 = true;
            if (this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getEntityTracker().sendToOtherTrackingEntities(this, new class_645(this, 1));
            }
        }
    }

    public boolean canBeControlledByRider() {
        return false;
    }

    public final int method_4477() {
        return this.dataTracker.getByte(10);
    }

    public final void method_4486(int var1) {
        this.dataTracker.setProperty(10, (byte)var1);
    }

    public MobEntity method_5390() {
        if (this.field_6125.method_5366() != null) {
            return this.field_6125.method_5366();
        } else if (this.field_3331 != null) {
            return this.field_3331;
        } else {
            return this.field_3329 != null ? this.field_3329 : null;
        }
    }

    @Override
    public String getTranslationKey() {
        return this.method_5392() ? this.method_5391() : super.getTranslationKey();
    }

    public void method_5397(String var1) {
        this.dataTracker.setProperty(5, var1);
    }

    public String method_5391() {
        return this.dataTracker.getString(5);
    }

    public boolean method_5392() {
        return this.dataTracker.getString(5).length() > 0;
    }

    public void setAiDisabled(boolean var1) {
        this.dataTracker.setProperty(6, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean hasNoAi() {
        return this.dataTracker.getByte(6) == 1;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_5394() {
        return this.hasNoAi();
    }

    public void method_5388(int var1, float var2) {
        this.armorDropChances[var1] = var2;
    }

    public boolean canPickUpLoot() {
        return this.pickUpLoot;
    }

    public void setCanPickUpLoot(boolean var1) {
        this.pickUpLoot = var1;
    }
}


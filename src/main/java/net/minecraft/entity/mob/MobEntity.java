package net.minecraft.entity.mob;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.mob.effect.PotionHelper;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.entity.mob.monster.CreeperEntity;
import net.minecraft.entity.mob.monster.GhastEntity;
import net.minecraft.entity.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.EntityEquipmentPacket;
import net.minecraft.network.packet.EntityPickupPacket;
import net.minecraft.server.EntityMap;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class MobEntity extends Entity {
    private static final float[] WEAPON_ENCHANTMENT_CHANCE = new float[]{0.0F, 0.0F, 0.1F, 0.2F};
    private static final float[] ARMOR_ENCHANTMENT_CHANCE = new float[]{0.0F, 0.0F, 0.25F, 0.5F};
    private static final float[] ARMOR_CHANCE = new float[]{0.0F, 0.0F, 0.05F, 0.02F};
    public static final float[] INVENTORY_DROP_CHANCE = new float[]{0.0F, 0.1F, 0.15F, 0.45F};
    public int invulnerableTicks = 20;
    public float f_26584770;
    public float f_75186175;
    public float bodyYaw = 0.0F;
    public float lastBodyYaw = 0.0F;
    public float headYaw = 0.0F;
    public float lastHeadYaw = 0.0F;
    protected float lastWalkProgress;
    protected float walkProgress;
    protected float totalWalkDistance;
    protected float lastTotalWalkDistance;
    protected boolean f_15736313 = true;
    protected String texture = "/mob/char.png";
    protected boolean f_92491955 = true;
    protected float rotationOffset = 0.0F;
    protected String modelName = null;
    protected float f_94758649 = 1.0F;
    protected int score = 0;
    protected float lastDamageTaken = 0.0F;
    public float landSpeed = 0.1F;
    public float flyingSpeed = 0.02F;
    public float lastAttackAnimationProgress;
    public float attackAnimationProgress;
    protected int health;
    public int prevHealth;
    protected int residualDamage;
    public int ambientSoundTimer;
    public int damagedTimer;
    public int damagedTime;
    public float damagedSwingDir = 0.0F;
    public int deathTicks = 0;
    public int attackTimer = 0;
    public float lastTilt;
    public float tilt;
    protected boolean dead = false;
    protected int xpDrop;
    public int f_08869654 = -1;
    public float f_92185951 = (float)(Math.random() * 0.9F + 0.1F);
    public float lastWalkAnimationSpeed;
    public float walkAnimationSpeed;
    public float walkAnimationProgress;
    protected PlayerEntity attackingPlayer = null;
    protected int playerHitTimer = 0;
    private MobEntity attacker = null;
    private int lastAttackedTime = 0;
    private MobEntity lastAttackedMob = null;
    public int arrowDespawnTimer = 0;
    protected HashMap statusEffects = new HashMap();
    private boolean hasStatusEffect = true;
    private int statusEffect;
    private LookControl lookControl;
    private MovementControl movementControl;
    private JumpControl jumpControl;
    private BodyControl bodyControl;
    private PathNavigation navigation;
    protected final GoalSelector goals;
    protected final GoalSelector targetGoals;
    private MobEntity attackTarget;
    private MobVisibilityCache visibilityCache;
    private float speed;
    private Vec3i housePosition = new Vec3i(0, 0, 0);
    private float maxHouseDistance = -1.0F;
    private ItemStack[] equipment = new ItemStack[5];
    protected float[] equipmentDropChance = new float[5];
    private ItemStack[] lastEquipment = new ItemStack[5];
    public boolean armSwinging = false;
    public int armSwingingTicks = 0;
    private boolean capPickUpLoot = false;
    private boolean persistenceRequired = false;
    protected final DamageTracker damageTracker = new DamageTracker(this);
    protected int lerpSteps;
    protected double lerpX;
    protected double lerpY;
    protected double lerpZ;
    protected double lerpYaw;
    protected double lerpPitch;
    float f_40453667 = 0.0F;
    protected int prevDamageTaken = 0;
    protected int farFromPlayerTicks = 0;
    protected float sidewaysSpeed;
    protected float forwardSpeed;
    protected float rotationSpeed;
    protected boolean jumping = false;
    protected float defaultPitch = 0.0F;
    protected float walkSpeed = 0.7F;
    private int jumpingCooldown = 0;
    private Entity lookTarget;
    protected int lookTimer = 0;

    public MobEntity(World var1) {
        super(var1);
        this.health = this.getMaxHealth();
        this.blocksBuilding = true;
        this.goals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.targetGoals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.lookControl = new LookControl(this);
        this.movementControl = new MovementControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = new BodyControl(this);
        this.navigation = new PathNavigation(this, var1, this.getFollowRange());
        this.visibilityCache = new MobVisibilityCache(this);
        this.f_75186175 = (float)(Math.random() + 1.0) * 0.01F;
        this.setPosition(this.x, this.y, this.z);
        this.f_26584770 = (float)Math.random() * 12398.0F;
        this.yaw = (float)(Math.random() * (float) Math.PI * 2.0);
        this.headYaw = this.yaw;

        for (int var2 = 0; var2 < this.equipmentDropChance.length; var2++) {
            this.equipmentDropChance[var2] = 0.085F;
        }

        this.stepHeight = 0.5F;
    }

    protected int getFollowRange() {
        return 16;
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MovementControl getMovementControl() {
        return this.movementControl;
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public PathNavigation getPathNavigation() {
        return this.navigation;
    }

    public MobVisibilityCache getVisibilityCache() {
        return this.visibilityCache;
    }

    public Random getRandom() {
        return this.random;
    }

    public MobEntity getAttacker() {
        return this.attacker;
    }

    public MobEntity getLastAttackedMob() {
        return this.lastAttackedMob;
    }

    public void setLastAttackedMob(Entity var1) {
        if (var1 instanceof MobEntity) {
            this.lastAttackedMob = (MobEntity)var1;
        }
    }

    public int getDespawnTimer() {
        return this.farFromPlayerTicks;
    }

    @Override
    public float getHeadYaw() {
        return this.headYaw;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setHeadYaw(float var1) {
        this.headYaw = var1;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float var1) {
        this.speed = var1;
        this.setForwardSpeed(var1);
    }

    public boolean tryDamage(Entity var1) {
        this.setLastAttackedMob(var1);
        return false;
    }

    public MobEntity getAttackTarget() {
        return this.attackTarget;
    }

    public void setAttackTarget(MobEntity var1) {
        this.attackTarget = var1;
    }

    public boolean canExplode(Class var1) {
        return CreeperEntity.class != var1 && GhastEntity.class != var1;
    }

    public void eatGrass() {
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3) {
        if (!this.isInWater()) {
            this.checkWaterCollisions();
        }

        if (var3 && this.fallDistance > 0.0F) {
            int var4 = MathHelper.floor(this.x);
            int var5 = MathHelper.floor(this.y - 0.2F - this.eyeHeight);
            int var6 = MathHelper.floor(this.z);
            int var7 = this.world.getBlock(var4, var5, var6);
            if (var7 == 0) {
                int var8 = this.world.getRenderType(var4, var5 - 1, var6);
                if (var8 == 11 || var8 == 32 || var8 == 21) {
                    var7 = this.world.getBlock(var4, var5 - 1, var6);
                }
            }

            if (var7 > 0) {
                Block.BY_ID[var7].onFallenOn(this.world, var4, var5, var6, this, this.fallDistance);
            }
        }

        super.checkFallDamage(var1, var3);
    }

    public boolean canReachHouse() {
        return this.canReachHouse(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
    }

    public boolean canReachHouse(int var1, int var2, int var3) {
        return this.maxHouseDistance == -1.0F ? true : this.housePosition.squaredDistanceTo(var1, var2, var3) < this.maxHouseDistance * this.maxHouseDistance;
    }

    public void setVillagerHousePos(int var1, int var2, int var3, int var4) {
        this.housePosition.setPosition(var1, var2, var3);
        this.maxHouseDistance = var4;
    }

    public Vec3i getHousePosition() {
        return this.housePosition;
    }

    public float getMaxHouseDistance() {
        return this.maxHouseDistance;
    }

    public void removeHouse() {
        this.maxHouseDistance = -1.0F;
    }

    public boolean hasHouse() {
        return this.maxHouseDistance != -1.0F;
    }

    public void setAttacker(MobEntity var1) {
        this.attacker = var1;
        this.lastAttackedTime = this.attacker != null ? 100 : 0;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(8, this.statusEffect);
        this.syncedData.register(9, (byte)0);
        this.syncedData.register(10, (byte)0);
        this.syncedData.register(6, (byte)0);
        this.syncedData.register(5, "");
    }

    public boolean canSee(Entity var1) {
        return this.world
                .rayTrace(
                    this.world.getVec3dPool().create(this.x, this.y + this.getEyeHeight(), this.z),
                    this.world.getVec3dPool().create(var1.x, var1.y + var1.getEyeHeight(), var1.z)
                )
            == null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.texture;
    }

    @Override
    public boolean hasCollision() {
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

    public int getAmbientSoundInterval() {
        return 80;
    }

    public void makeSound() {
        String var1 = this.getAmbientSound();
        if (var1 != null) {
            this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public void baseTick() {
        this.lastAttackAnimationProgress = this.attackAnimationProgress;
        super.baseTick();
        this.world.profiler.push("mobBaseTick");
        if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundTimer++) {
            this.ambientSoundTimer = -this.getAmbientSoundInterval();
            this.makeSound();
        }

        if (this.isAlive() && this.isInWall()) {
            this.takeDamage(DamageSource.IN_WALL, 1);
        }

        if (this.isImmuneToFire() || this.world.isMultiplayer) {
            this.extinguish();
        }

        boolean var1 = this instanceof PlayerEntity && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive()
            && this.isSubmergedIn(Material.WATER)
            && !this.canBreatheUnderwater()
            && !this.statusEffects.containsKey(StatusEffect.WATER_BREATHING.id)
            && !var1) {
            this.setBreath(this.updateBreathUnderwater(this.getBreath()));
            if (this.getBreath() == -20) {
                this.setBreath(0);

                for (int var2 = 0; var2 < 8; var2++) {
                    float var3 = this.random.nextFloat() - this.random.nextFloat();
                    float var4 = this.random.nextFloat() - this.random.nextFloat();
                    float var5 = this.random.nextFloat() - this.random.nextFloat();
                    this.world.addParticle("bubble", this.x + var3, this.y + var4, this.z + var5, this.velocityX, this.velocityY, this.velocityZ);
                }

                this.takeDamage(DamageSource.DROWN, 2);
            }

            this.extinguish();
        } else {
            this.setBreath(300);
        }

        this.lastTilt = this.tilt;
        if (this.attackTimer > 0) {
            this.attackTimer--;
        }

        if (this.damagedTimer > 0) {
            this.damagedTimer--;
        }

        if (this.invulnerableTimer > 0) {
            this.invulnerableTimer--;
        }

        if (this.health <= 0) {
            this.tickPostDeath();
        }

        if (this.playerHitTimer > 0) {
            this.playerHitTimer--;
        } else {
            this.attackingPlayer = null;
        }

        if (this.lastAttackedMob != null && !this.lastAttackedMob.isAlive()) {
            this.lastAttackedMob = null;
        }

        if (this.attacker != null) {
            if (!this.attacker.isAlive()) {
                this.setAttacker(null);
            } else if (this.lastAttackedTime > 0) {
                this.lastAttackedTime--;
            } else {
                this.setAttacker(null);
            }
        }

        this.tickStatusEffects();
        this.lastTotalWalkDistance = this.totalWalkDistance;
        this.lastBodyYaw = this.bodyYaw;
        this.lastHeadYaw = this.headYaw;
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.world.profiler.pop();
    }

    protected void tickPostDeath() {
        this.deathTicks++;
        if (this.deathTicks == 20) {
            if (!this.world.isMultiplayer
                && (this.playerHitTimer > 0 || this.shouldDropXp())
                && !this.isBaby()
                && this.world.getGameRules().getBoolean("doMobLoot")) {
                int var1 = this.getXpDrop(this.attackingPlayer);

                while (var1 > 0) {
                    int var2 = ExperienceOrbEntity.roundSize(var1);
                    var1 -= var2;
                    this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, var2));
                }
            }

            this.remove();

            for (int var8 = 0; var8 < 20; var8++) {
                double var9 = this.random.nextGaussian() * 0.02;
                double var4 = this.random.nextGaussian() * 0.02;
                double var6 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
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

    protected int updateBreathUnderwater(int var1) {
        int var2 = EnchantmentHelper.getRespirationLevel(this);
        return var2 > 0 && this.random.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
    }

    protected int getXpDrop(PlayerEntity var1) {
        if (this.xpDrop > 0) {
            int var2 = this.xpDrop;
            ItemStack[] var3 = this.getEquipment();

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var3[var4] != null && this.equipmentDropChance[var4] <= 1.0F) {
                    var2 += 1 + this.random.nextInt(3);
                }
            }

            return var2;
        } else {
            return this.xpDrop;
        }
    }

    protected boolean shouldDropXp() {
        return false;
    }

    public void animateSpawn() {
        for (int var1 = 0; var1 < 20; var1++) {
            double var2 = this.random.nextGaussian() * 0.02;
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = 10.0;
            this.world
                .addParticle(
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
    public void rideTick() {
        super.rideTick();
        this.lastWalkProgress = this.walkProgress;
        this.walkProgress = 0.0F;
        this.fallDistance = 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.eyeHeight = 0.0F;
        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.lerpSteps = var9;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isMultiplayer) {
            for (int var1 = 0; var1 < 5; var1++) {
                ItemStack var2 = this.getEquipment(var1);
                if (!ItemStack.matches(var2, this.lastEquipment[var1])) {
                    ((ServerWorld)this.world).getEntityMap().sendPacket(this, new EntityEquipmentPacket(this.networkId, var1, var2));
                    this.lastEquipment[var1] = var2 == null ? null : var2.copy();
                }
            }

            int var12 = this.getStuckArrows();
            if (var12 > 0) {
                if (this.arrowDespawnTimer <= 0) {
                    this.arrowDespawnTimer = 20 * (30 - var12);
                }

                this.arrowDespawnTimer--;
                if (this.arrowDespawnTimer <= 0) {
                    this.setStuckArrows(var12 - 1);
                }
            }
        }

        this.mobTick();
        double var13 = this.x - this.lastX;
        double var3 = this.z - this.lastZ;
        float var5 = (float)(var13 * var13 + var3 * var3);
        float var6 = this.bodyYaw;
        float var7 = 0.0F;
        this.lastWalkProgress = this.walkProgress;
        float var8 = 0.0F;
        if (!(var5 <= 0.0025000002F)) {
            var8 = 1.0F;
            var7 = (float)Math.sqrt(var5) * 3.0F;
            var6 = (float)Math.atan2(var3, var13) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.attackAnimationProgress > 0.0F) {
            var6 = this.yaw;
        }

        if (!this.onGround) {
            var8 = 0.0F;
        }

        this.walkProgress = this.walkProgress + (var8 - this.walkProgress) * 0.3F;
        this.world.profiler.push("headTurn");
        if (this.aiEnabled()) {
            this.bodyControl.tick();
        } else {
            float var9 = MathHelper.wrapDegrees(var6 - this.bodyYaw);
            this.bodyYaw += var9 * 0.3F;
            float var10 = MathHelper.wrapDegrees(this.yaw - this.bodyYaw);
            boolean var11 = var10 < -90.0F || var10 >= 90.0F;
            if (var10 < -75.0F) {
                var10 = -75.0F;
            }

            if (var10 >= 75.0F) {
                var10 = 75.0F;
            }

            this.bodyYaw = this.yaw - var10;
            if (var10 * var10 > 2500.0F) {
                this.bodyYaw += var10 * 0.2F;
            }

            if (var11) {
                var7 *= -1.0F;
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("rangeChecks");

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        while (this.bodyYaw - this.lastBodyYaw < -180.0F) {
            this.lastBodyYaw -= 360.0F;
        }

        while (this.bodyYaw - this.lastBodyYaw >= 180.0F) {
            this.lastBodyYaw += 360.0F;
        }

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.headYaw - this.lastHeadYaw < -180.0F) {
            this.lastHeadYaw -= 360.0F;
        }

        while (this.headYaw - this.lastHeadYaw >= 180.0F) {
            this.lastHeadYaw += 360.0F;
        }

        this.world.profiler.pop();
        this.totalWalkDistance += var7;
    }

    public void heal(int var1) {
        if (this.health > 0) {
            this.setHealth(this.getHealth() + var1);
            if (this.health > this.getMaxHealth()) {
                this.setHealth(this.getMaxHealth());
            }

            this.invulnerableTimer = this.invulnerableTicks / 2;
        }
    }

    public abstract int getMaxHealth();

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int var1) {
        this.health = var1;
        if (var1 > this.getMaxHealth()) {
            var1 = this.getMaxHealth();
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (this.world.isMultiplayer) {
            return false;
        }

        this.farFromPlayerTicks = 0;
        if (this.health <= 0) {
            return false;
        }

        if (var1.isFire() && this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
            return false;
        }

        if ((var1 == DamageSource.ANVIL || var1 == DamageSource.FALLING_BLOCK) && this.getEquipment(4) != null) {
            this.getEquipment(4).takeDamageAndBreak(var2 * 4 + this.random.nextInt(var2 * 2), this);
            var2 = (int)(var2 * 0.75F);
        }

        this.walkAnimationSpeed = 1.5F;
        boolean var3 = true;
        if (this.invulnerableTimer > this.invulnerableTicks / 2.0F) {
            if (var2 <= this.prevDamageTaken) {
                return false;
            }

            this.applyDamage(var1, var2 - this.prevDamageTaken);
            this.prevDamageTaken = var2;
            var3 = false;
        } else {
            this.prevDamageTaken = var2;
            this.prevHealth = this.health;
            this.invulnerableTimer = this.invulnerableTicks;
            this.applyDamage(var1, var2);
            this.damagedTimer = this.damagedTime = 10;
        }

        this.damagedSwingDir = 0.0F;
        Entity var4 = var1.getAttacker();
        if (var4 != null) {
            if (var4 instanceof MobEntity) {
                this.setAttacker((MobEntity)var4);
            }

            if (var4 instanceof PlayerEntity) {
                this.playerHitTimer = 100;
                this.attackingPlayer = (PlayerEntity)var4;
            } else if (var4 instanceof WolfEntity) {
                WolfEntity var5 = (WolfEntity)var4;
                if (var5.isTamed()) {
                    this.playerHitTimer = 100;
                    this.attackingPlayer = null;
                }
            }
        }

        if (var3) {
            this.world.doEntityEvent(this, (byte)2);
            if (var1 != DamageSource.DROWN) {
                this.markDamaged();
            }

            if (var4 != null) {
                double var9 = var4.x - this.x;

                double var7;
                for (var7 = var4.z - this.z; var9 * var9 + var7 * var7 < 1.0E-4; var7 = (Math.random() - Math.random()) * 0.01) {
                    var9 = (Math.random() - Math.random()) * 0.01;
                }

                this.damagedSwingDir = (float)(Math.atan2(var7, var9) * 180.0 / (float) Math.PI) - this.yaw;
                this.applyKnockback(var4, var2, var9, var7);
            } else {
                this.damagedSwingDir = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.health <= 0) {
            if (var3) {
                this.playSound(this.getDeathSound(), this.getSoundVolume(), this.getSoundPitch());
            }

            this.die(var1);
        } else if (var3) {
            this.playSound(this.getHurtSound(), this.getSoundVolume(), this.getSoundPitch());
        }

        return true;
    }

    protected float getSoundPitch() {
        return this.isBaby()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    public int getArmorProtection() {
        int var1 = 0;

        for (ItemStack var5 : this.getEquipment()) {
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
        this.damagedTimer = this.damagedTime = 10;
        this.damagedSwingDir = 0.0F;
    }

    protected void damageArmor(int var1) {
    }

    protected int damageAfterArmorResistance(DamageSource var1, int var2) {
        if (!var1.bypassesArmor()) {
            int var3 = 25 - this.getArmorProtection();
            int var4 = var2 * var3 + this.residualDamage;
            this.damageArmor(var2);
            var2 = var4 / 25;
            this.residualDamage = var4 % 25;
        }

        return var2;
    }

    protected int damageAfterEffectsAndEnchantments(DamageSource var1, int var2) {
        if (this.hasStatusEffect(StatusEffect.RESISTANCE)) {
            int var3 = (this.getEffectInstance(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5;
            int var4 = 25 - var3;
            int var5 = var2 * var4 + this.residualDamage;
            var2 = var5 / 25;
            this.residualDamage = var5 % 25;
        }

        if (var2 <= 0) {
            return 0;
        }

        int var6 = EnchantmentHelper.modifyProtection(this.getEquipment(), var1);
        if (var6 > 20) {
            var6 = 20;
        }

        if (var6 > 0 && var6 <= 20) {
            int var7 = 25 - var6;
            int var8 = var2 * var7 + this.residualDamage;
            var2 = var8 / 25;
            this.residualDamage = var8 % 25;
        }

        return var2;
    }

    protected void applyDamage(DamageSource var1, int var2) {
        if (!this.isInvulnerable()) {
            var2 = this.damageAfterArmorResistance(var1, var2);
            var2 = this.damageAfterEffectsAndEnchantments(var1, var2);
            int var3 = this.getHealth();
            this.health -= var2;
            this.damageTracker.recordDamage(var1, var3, var2);
        }
    }

    protected float getSoundVolume() {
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

    public void applyKnockback(Entity var1, int var2, double var3, double var5) {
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

    public void die(DamageSource var1) {
        Entity var2 = var1.getAttacker();
        MobEntity var3 = this.getLastAttacker();
        if (this.score >= 0 && var3 != null) {
            var3.takeKillScore(this, this.score);
        }

        if (var2 != null) {
            var2.onKill(this);
        }

        this.dead = true;
        if (!this.world.isMultiplayer) {
            int var4 = 0;
            if (var2 instanceof PlayerEntity) {
                var4 = EnchantmentHelper.getLootingLevel((MobEntity)var2);
            }

            if (!this.isBaby() && this.world.getGameRules().getBoolean("doMobLoot")) {
                this.dropItems(this.playerHitTimer > 0, var4);
                this.dropEquipment(this.playerHitTimer > 0, var4);
                if (this.playerHitTimer > 0) {
                    int var5 = this.random.nextInt(200) - var4;
                    if (var5 < 5) {
                        this.dropRareItem(var5 <= 0 ? 1 : 0);
                    }
                }
            }
        }

        this.world.doEntityEvent(this, (byte)3);
    }

    protected void dropRareItem(int var1) {
    }

    protected void dropItems(boolean var1, int var2) {
        int var3 = this.getDropItem();
        if (var3 > 0) {
            int var4 = this.random.nextInt(3);
            if (var2 > 0) {
                var4 += this.random.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
    }

    protected int getDropItem() {
        return 0;
    }

    @Override
    protected void takeFallDamage(float var1) {
        super.takeFallDamage(var1);
        int var2 = MathHelper.ceil(var1 - 3.0F);
        if (var2 > 0) {
            if (var2 > 4) {
                this.playSound("damage.fallbig", 1.0F, 1.0F);
            } else {
                this.playSound("damage.fallsmall", 1.0F, 1.0F);
            }

            this.takeDamage(DamageSource.FALL, var2);
            int var3 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.y - 0.2F - this.eyeHeight), MathHelper.floor(this.z));
            if (var3 > 0) {
                Block__Sounds var4 = Block.BY_ID[var3].sounds;
                this.playSound(var4.getStepping(), var4.getVolume() * 0.5F, var4.getPitch() * 0.75F);
            }
        }
    }

    public void moveRelative(float var1, float var2) {
        if (!this.isInWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
            if (!this.isInLava() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                float var9 = 0.91F;
                if (this.onGround) {
                    var9 = 0.54600006F;
                    int var4 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.shape.minY) - 1, MathHelper.floor(this.z));
                    if (var4 > 0) {
                        var9 = Block.BY_ID[var4].slipperiness * 0.91F;
                    }
                }

                float var12 = 0.16277136F / (var9 * var9 * var9);
                float var13;
                if (this.onGround) {
                    if (this.aiEnabled()) {
                        var13 = this.getSpeed();
                    } else {
                        var13 = this.landSpeed;
                    }

                    var13 *= var12;
                } else {
                    var13 = this.flyingSpeed;
                }

                this.updateVelocity(var1, var2, var13);
                var9 = 0.91F;
                if (this.onGround) {
                    var9 = 0.54600006F;
                    int var6 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.shape.minY) - 1, MathHelper.floor(this.z));
                    if (var6 > 0) {
                        var9 = Block.BY_ID[var6].slipperiness * 0.91F;
                    }
                }

                if (this.isClimbing()) {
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
                if (this.collidingHorizontally && this.isClimbing()) {
                    this.velocityY = 0.2;
                }

                if (this.world.isMultiplayer
                    && (!this.world.isChunkLoaded((int)this.x, 0, (int)this.z) || !this.world.getChunk((int)this.x, (int)this.z).loaded)) {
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
                if (this.collidingHorizontally && this.canMove(this.velocityX, this.velocityY + 0.6F - this.y + var8, this.velocityZ)) {
                    this.velocityY = 0.3F;
                }
            }
        } else {
            double var3 = this.y;
            this.updateVelocity(var1, var2, this.aiEnabled() ? 0.04F : 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
            this.velocityY -= 0.02;
            if (this.collidingHorizontally && this.canMove(this.velocityX, this.velocityY + 0.6F - this.y + var3, this.velocityZ)) {
                this.velocityY = 0.3F;
            }
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double var11 = this.x - this.lastX;
        double var14 = this.z - this.lastZ;
        float var16 = MathHelper.sqrt(var11 * var11 + var14 * var14) * 4.0F;
        if (var16 > 1.0F) {
            var16 = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (var16 - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    public boolean isClimbing() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.shape.minY);
        int var3 = MathHelper.floor(this.z);
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 == Block.LADDER.id || var4 == Block.VINE.id;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        if (this.health < -32768) {
            this.health = -32768;
        }

        var1.putShort("Health", (short)this.health);
        var1.putShort("HurtTime", (short)this.damagedTimer);
        var1.putShort("DeathTime", (short)this.deathTicks);
        var1.putShort("AttackTime", (short)this.attackTimer);
        var1.putBoolean("CanPickUpLoot", this.canPickUpLoot());
        var1.putBoolean("PersistenceRequired", this.persistenceRequired);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.equipment.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.equipment[var3] != null) {
                this.equipment[var3].writeNbt(var4);
            }

            var2.addElement(var4);
        }

        var1.put("Equipment", var2);
        if (!this.statusEffects.isEmpty()) {
            NbtList var6 = new NbtList();

            for (StatusEffectInstance var5 : this.statusEffects.values()) {
                var6.addElement(var5.toNbt(new NbtCompound()));
            }

            var1.put("ActiveEffects", var6);
        }

        NbtList var7 = new NbtList();

        for (int var9 = 0; var9 < this.equipmentDropChance.length; var9++) {
            var7.addElement(new NbtFloat(var9 + "", this.equipmentDropChance[var9]));
        }

        var1.put("DropChances", var7);
        var1.putString("CustomName", this.getCustomName());
        var1.putBoolean("CustomNameVisible", this.customNameVisible());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.health = var1.getShort("Health");
        if (!var1.contains("Health")) {
            this.health = this.getMaxHealth();
        }

        this.damagedTimer = var1.getShort("HurtTime");
        this.deathTicks = var1.getShort("DeathTime");
        this.attackTimer = var1.getShort("AttackTime");
        this.setPickUpLoot(var1.getBoolean("CanPickUpLoot"));
        this.persistenceRequired = var1.getBoolean("PersistenceRequired");
        if (var1.contains("CustomName") && var1.getString("CustomName").length() > 0) {
            this.setCustomName(var1.getString("CustomName"));
        }

        this.setCustomNameVisibility(var1.getBoolean("CustomNameVisible"));
        if (var1.contains("Equipment")) {
            NbtList var2 = var1.getList("Equipment");

            for (int var3 = 0; var3 < this.equipment.length; var3++) {
                this.equipment[var3] = ItemStack.fromNbt((NbtCompound)var2.get(var3));
            }
        }

        if (var1.contains("ActiveEffects")) {
            NbtList var6 = var1.getList("ActiveEffects");

            for (int var8 = 0; var8 < var6.size(); var8++) {
                NbtCompound var4 = (NbtCompound)var6.get(var8);
                StatusEffectInstance var5 = StatusEffectInstance.fromNbt(var4);
                this.statusEffects.put(var5.getId(), var5);
            }
        }

        if (var1.contains("DropChances")) {
            NbtList var7 = var1.getList("DropChances");

            for (int var9 = 0; var9 < var7.size(); var9++) {
                this.equipmentDropChance[var9] = ((NbtFloat)var7.get(var9)).value;
            }
        }
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.health > 0;
    }

    public boolean canBreatheUnderwater() {
        return false;
    }

    public void setForwardSpeed(float var1) {
        this.forwardSpeed = var1;
    }

    public void setJumping(boolean var1) {
        this.jumping = var1;
    }

    public void mobTick() {
        if (this.jumpingCooldown > 0) {
            this.jumpingCooldown--;
        }

        if (this.lerpSteps > 0) {
            double var1 = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double var3 = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double var5 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(var1, var3, var5);
            this.setRotation(this.yaw, this.pitch);
        } else if (!this.isLocallyControlled()) {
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
        if (this.isDead()) {
            this.jumping = false;
            this.sidewaysSpeed = 0.0F;
            this.forwardSpeed = 0.0F;
            this.rotationSpeed = 0.0F;
        } else if (this.isLocallyControlled()) {
            if (this.aiEnabled()) {
                this.world.profiler.push("newAi");
                this.serverTickAi();
                this.world.profiler.pop();
            } else {
                this.world.profiler.push("oldAi");
                this.aiTick();
                this.world.profiler.pop();
                this.headYaw = this.yaw;
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("jump");
        if (this.jumping) {
            if (this.isInWater() || this.isInLava()) {
                this.velocityY += 0.04F;
            } else if (this.onGround && this.jumpingCooldown == 0) {
                this.jump();
                this.jumpingCooldown = 10;
            }
        } else {
            this.jumpingCooldown = 0;
        }

        this.world.profiler.pop();
        this.world.profiler.push("travel");
        this.sidewaysSpeed *= 0.98F;
        this.forwardSpeed *= 0.98F;
        this.rotationSpeed *= 0.9F;
        float var11 = this.landSpeed;
        this.landSpeed = this.landSpeed * this.getSpeedModifier();
        this.moveRelative(this.sidewaysSpeed, this.forwardSpeed);
        this.landSpeed = var11;
        this.world.profiler.pop();
        this.world.profiler.push("push");
        if (!this.world.isMultiplayer) {
            this.pushAwayCollidingEntities();
        }

        this.world.profiler.pop();
        this.world.profiler.push("looting");
        if (!this.world.isMultiplayer && this.canPickUpLoot() && !this.dead && this.world.getGameRules().getBoolean("mobGriefing")) {
            for (ItemEntity var4 : this.world.getEntitiesOfType(ItemEntity.class, this.shape.grown(1.0, 0.0, 1.0))) {
                if (!var4.removed && var4.getItem() != null) {
                    ItemStack var13 = var4.getItem();
                    int var6 = getEquipmentSlot(var13);
                    if (var6 > -1) {
                        boolean var14 = true;
                        ItemStack var8 = this.getEquipment(var6);
                        if (var8 != null) {
                            if (var6 == 0) {
                                if (var13.getItem() instanceof SwordItem && !(var8.getItem() instanceof SwordItem)) {
                                    var14 = true;
                                } else if (var13.getItem() instanceof SwordItem && var8.getItem() instanceof SwordItem) {
                                    SwordItem var9 = (SwordItem)var13.getItem();
                                    SwordItem var10 = (SwordItem)var8.getItem();
                                    if (var9.getAttackDamage() == var10.getAttackDamage()) {
                                        var14 = var13.getMetadata() > var8.getMetadata() || var13.hasNbt() && !var8.hasNbt();
                                    } else {
                                        var14 = var9.getAttackDamage() > var10.getAttackDamage();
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
                                    var14 = var13.getMetadata() > var8.getMetadata() || var13.hasNbt() && !var8.hasNbt();
                                } else {
                                    var14 = var15.protection > var16.protection;
                                }
                            } else {
                                var14 = false;
                            }
                        }

                        if (var14) {
                            if (var8 != null && this.random.nextFloat() - 0.1F < this.equipmentDropChance[var6]) {
                                this.dropItem(var8, 0.0F);
                            }

                            this.setEquipment(var6, var13);
                            this.equipmentDropChance[var6] = 2.0F;
                            this.persistenceRequired = true;
                            this.sendPickup(var4, 1);
                            var4.remove();
                        }
                    }
                }
            }
        }

        this.world.profiler.pop();
    }

    protected void pushAwayCollidingEntities() {
        List var1 = this.world.getEntities(this, this.shape.grown(0.2F, 0.0, 0.2F));
        if (var1 != null && !var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                if (var3.isPushable()) {
                    this.pushAway(var3);
                }
            }
        }
    }

    protected void pushAway(Entity var1) {
        var1.push(this);
    }

    protected boolean aiEnabled() {
        return false;
    }

    protected boolean isLocallyControlled() {
        return !this.world.isMultiplayer;
    }

    protected boolean isDead() {
        return this.health <= 0;
    }

    public boolean shouldShowNameTag() {
        return false;
    }

    protected void jump() {
        this.velocityY = 0.42F;
        if (this.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
            this.velocityY = this.velocityY + (this.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
        }

        if (this.isSprinting()) {
            float var1 = this.yaw * (float) (Math.PI / 180.0);
            this.velocityX = this.velocityX - MathHelper.sin(var1) * 0.2F;
            this.velocityZ = this.velocityZ + MathHelper.cos(var1) * 0.2F;
        }

        this.velocityDirty = true;
    }

    protected boolean canDespawn() {
        return true;
    }

    protected void checkDespawn() {
        if (!this.persistenceRequired) {
            PlayerEntity var1 = this.world.getNearestPlayer(this, -1.0);
            if (var1 != null) {
                double var2 = var1.x - this.x;
                double var4 = var1.y - this.y;
                double var6 = var1.z - this.z;
                double var8 = var2 * var2 + var4 * var4 + var6 * var6;
                if (this.canDespawn() && var8 > 16384.0) {
                    this.remove();
                }

                if (this.farFromPlayerTicks > 600 && this.random.nextInt(800) == 0 && var8 > 1024.0 && this.canDespawn()) {
                    this.remove();
                } else if (var8 < 1024.0) {
                    this.farFromPlayerTicks = 0;
                }
            }
        }
    }

    protected void serverTickAi() {
        this.farFromPlayerTicks++;
        this.world.profiler.push("checkDespawn");
        this.checkDespawn();
        this.world.profiler.pop();
        this.world.profiler.push("sensing");
        this.visibilityCache.clear();
        this.world.profiler.pop();
        this.world.profiler.push("targetSelector");
        this.targetGoals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("goalSelector");
        this.goals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("navigation");
        this.navigation.tick();
        this.world.profiler.pop();
        this.world.profiler.push("mob tick");
        this.mobAiTick();
        this.world.profiler.pop();
        this.world.profiler.push("controls");
        this.world.profiler.push("move");
        this.movementControl.tick();
        this.world.profiler.swap("look");
        this.lookControl.tick();
        this.world.profiler.swap("jump");
        this.jumpControl.tick();
        this.world.profiler.pop();
        this.world.profiler.pop();
    }

    protected void mobAiTick() {
    }

    protected void aiTick() {
        this.farFromPlayerTicks++;
        this.checkDespawn();
        this.sidewaysSpeed = 0.0F;
        this.forwardSpeed = 0.0F;
        float var1 = 8.0F;
        if (this.random.nextFloat() < 0.02F) {
            PlayerEntity var2 = this.world.getNearestPlayer(this, var1);
            if (var2 != null) {
                this.lookTarget = var2;
                this.lookTimer = 10 + this.random.nextInt(20);
            } else {
                this.rotationSpeed = (this.random.nextFloat() - 0.5F) * 20.0F;
            }
        }

        if (this.lookTarget != null) {
            this.lookAt(this.lookTarget, 10.0F, this.verticleLookSpeed());
            if (this.lookTimer-- <= 0 || this.lookTarget.removed || this.lookTarget.squaredDistanceTo(this) > var1 * var1) {
                this.lookTarget = null;
            }
        } else {
            if (this.random.nextFloat() < 0.05F) {
                this.rotationSpeed = (this.random.nextFloat() - 0.5F) * 20.0F;
            }

            this.yaw = this.yaw + this.rotationSpeed;
            this.pitch = this.defaultPitch;
        }

        boolean var4 = this.isInWater();
        boolean var3 = this.isInLava();
        if (var4 || var3) {
            this.jumping = this.random.nextFloat() < 0.8F;
        }
    }

    protected void updateArmSwing() {
        int var1 = this.getArmSwingDuration();
        if (this.armSwinging) {
            this.armSwingingTicks++;
            if (this.armSwingingTicks >= var1) {
                this.armSwingingTicks = 0;
                this.armSwinging = false;
            }
        } else {
            this.armSwingingTicks = 0;
        }

        this.attackAnimationProgress = (float)this.armSwingingTicks / var1;
    }

    public int verticleLookSpeed() {
        return 40;
    }

    public void lookAt(Entity var1, float var2, float var3) {
        double var4 = var1.x - this.x;
        double var8 = var1.z - this.z;
        double var6;
        if (var1 instanceof MobEntity) {
            MobEntity var10 = (MobEntity)var1;
            var6 = var10.y + var10.getEyeHeight() - (this.y + this.getEyeHeight());
        } else {
            var6 = (var1.shape.minY + var1.shape.maxY) / 2.0 - (this.y + this.getEyeHeight());
        }

        double var14 = MathHelper.sqrt(var4 * var4 + var8 * var8);
        float var12 = (float)(Math.atan2(var8, var4) * 180.0 / (float) Math.PI) - 90.0F;
        float var13 = (float)(-(Math.atan2(var6, var14) * 180.0 / (float) Math.PI));
        this.pitch = this.lerpRotation(this.pitch, var13, var3);
        this.yaw = this.lerpRotation(this.yaw, var12, var2);
    }

    private float lerpRotation(float var1, float var2, float var3) {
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
        return this.world.isUnobstructed(this.shape) && this.world.getCollisions(this, this.shape).isEmpty() && !this.world.containsLiquid(this.shape);
    }

    @Override
    protected void voidTick() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, 4);
    }

    @Override
    public Vec3d getLookVector() {
        return this.getLookVector(1.0F);
    }

    @Environment(EnvType.CLIENT)
    public float getAttackAnimationProgress(float var1) {
        float var2 = this.attackAnimationProgress - this.lastAttackAnimationProgress;
        if (var2 < 0.0F) {
            var2++;
        }

        return this.lastAttackAnimationProgress + var2 * var1;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getPosition(float var1) {
        if (var1 == 1.0F) {
            return this.world.getVec3dPool().create(this.x, this.y, this.z);
        }

        double var2 = this.lastX + (this.x - this.lastX) * var1;
        double var4 = this.lastY + (this.y - this.lastY) * var1;
        double var6 = this.lastZ + (this.z - this.lastZ) * var1;
        return this.world.getVec3dPool().create(var2, var4, var6);
    }

    public Vec3d getLookVector(float var1) {
        if (var1 == 1.0F) {
            float var8 = MathHelper.cos(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var9 = MathHelper.sin(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var10 = -MathHelper.cos(-this.pitch * (float) (Math.PI / 180.0));
            float var11 = MathHelper.sin(-this.pitch * (float) (Math.PI / 180.0));
            return this.world.getVec3dPool().create(var9 * var10, var11, var8 * var10);
        } else {
            float var2 = this.lastPitch + (this.pitch - this.lastPitch) * var1;
            float var3 = this.lastYaw + (this.yaw - this.lastYaw) * var1;
            float var4 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var5 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var6 = -MathHelper.cos(-var2 * (float) (Math.PI / 180.0));
            float var7 = MathHelper.sin(-var2 * (float) (Math.PI / 180.0));
            return this.world.getVec3dPool().create(var5 * var6, var7, var4 * var6);
        }
    }

    public int maxSpawnedPerChunk() {
        return 4;
    }

    @Environment(EnvType.CLIENT)
    public float getShadowSizeModifier() {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    public HitResult rayTrace(double var1, float var3) {
        Vec3d var4 = this.getPosition(var3);
        Vec3d var5 = this.getLookVector(var3);
        Vec3d var6 = var4.add(var5.x * var1, var5.y * var1, var5.z * var1);
        return this.world.rayTrace(var4, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 2) {
            this.walkAnimationSpeed = 1.5F;
            this.invulnerableTimer = this.invulnerableTicks;
            this.damagedTimer = this.damagedTime = 10;
            this.damagedSwingDir = 0.0F;
            this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.takeDamage(DamageSource.GENERIC, 0);
        } else if (var1 == 3) {
            this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.health = 0;
            this.die(DamageSource.GENERIC);
        } else {
            super.doEvent(var1);
        }
    }

    public boolean isSleeping() {
        return false;
    }

    protected void tickStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);

            try {
                if (!var3.tick(this)) {
                    if (!this.world.isMultiplayer) {
                        var1.remove();
                        this.onStatusEffectRemoved(var3);
                    }
                } else if (var3.getDuration() % 600 == 0) {
                    this.onStatusEffectUpgraded(var3);
                }
            } catch (Throwable var11) {
                CrashReport var5 = CrashReport.of(var11, "Ticking mob effect instance");
                CrashReportCategory var6 = var5.addCategory("Mob effect being ticked");
                var6.add("Effect Name", new MobEntity__99440164(this, var3));
                var6.add("Effect ID", new MobEntity__04835300(this, var3));
                var6.add("Effect Duration", new MobEntity__30664813(this, var3));
                var6.add("Effect Amplifier", new MobEntity__09594919(this, var3));
                var6.add("Effect is Splash", new MobEntity__69052453(this, var3));
                var6.add("Effect is Ambient", new MobEntity__46913945(this, var3));
                throw new CrashException(var5);
            }
        }

        if (this.hasStatusEffect) {
            if (!this.world.isMultiplayer) {
                if (this.statusEffects.isEmpty()) {
                    this.syncedData.update(9, (byte)0);
                    this.syncedData.update(8, 0);
                    this.setInvisible(false);
                } else {
                    int var12 = PotionHelper.getColor(this.statusEffects.values());
                    this.syncedData.update(9, Byte.valueOf((byte)(PotionHelper.isAllAmbient(this.statusEffects.values()) ? 1 : 0)));
                    this.syncedData.update(8, var12);
                    this.setInvisible(this.hasStatusEffect(StatusEffect.INVISIBILITY.id));
                }
            }

            this.hasStatusEffect = false;
        }

        int var13 = this.syncedData.getInt(8);
        boolean var14 = this.syncedData.getByte(9) > 0;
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
                    .addParticle(
                        var14 ? "mobSpellAmbient" : "mobSpell",
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height - this.eyeHeight,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        var16,
                        var7,
                        var9
                    );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Sprite getItemSprite(ItemStack var1, int var2) {
        return var1.getSprite();
    }

    public void clearStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);
            if (!this.world.isMultiplayer) {
                var1.remove();
                this.onStatusEffectRemoved(var3);
            }
        }
    }

    public Collection getStatusEffects() {
        return this.statusEffects.values();
    }

    public boolean hasStatusEffect(int var1) {
        return this.statusEffects.containsKey(var1);
    }

    public boolean hasStatusEffect(StatusEffect var1) {
        return this.statusEffects.containsKey(var1.id);
    }

    public StatusEffectInstance getEffectInstance(StatusEffect var1) {
        return (StatusEffectInstance)this.statusEffects.get(var1.id);
    }

    public void addStatusEffect(StatusEffectInstance var1) {
        if (this.canHaveStatusEffect(var1)) {
            if (this.statusEffects.containsKey(var1.getId())) {
                ((StatusEffectInstance)this.statusEffects.get(var1.getId())).combine(var1);
                this.onStatusEffectUpgraded((StatusEffectInstance)this.statusEffects.get(var1.getId()));
            } else {
                this.statusEffects.put(var1.getId(), var1);
                this.onStatusEffectApplied(var1);
            }
        }
    }

    public boolean canHaveStatusEffect(StatusEffectInstance var1) {
        if (this.getMobType() == MobType.UNDEAD) {
            int var2 = var1.getId();
            if (var2 == StatusEffect.REGENERATION.id || var2 == StatusEffect.POISON.id) {
                return false;
            }
        }

        return true;
    }

    public boolean isAffectedBySmite() {
        return this.getMobType() == MobType.UNDEAD;
    }

    @Environment(EnvType.CLIENT)
    public void removeEffect(int var1) {
        this.statusEffects.remove(var1);
    }

    public void removeStatusEffect(int var1) {
        StatusEffectInstance var2 = (StatusEffectInstance)this.statusEffects.remove(var1);
        if (var2 != null) {
            this.onStatusEffectRemoved(var2);
        }
    }

    protected void onStatusEffectApplied(StatusEffectInstance var1) {
        this.hasStatusEffect = true;
    }

    protected void onStatusEffectUpgraded(StatusEffectInstance var1) {
        this.hasStatusEffect = true;
    }

    protected void onStatusEffectRemoved(StatusEffectInstance var1) {
        this.hasStatusEffect = true;
    }

    public float getSpeedModifier() {
        float var1 = 1.0F;
        if (this.hasStatusEffect(StatusEffect.SPEED)) {
            var1 *= 1.0F + 0.2F * (this.getEffectInstance(StatusEffect.SPEED).getAmplifier() + 1);
        }

        if (this.hasStatusEffect(StatusEffect.SLOWNESS)) {
            var1 *= 1.0F - 0.15F * (this.getEffectInstance(StatusEffect.SLOWNESS).getAmplifier() + 1);
        }

        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        return var1;
    }

    public void teleport(double var1, double var3, double var5) {
        this.setPositionAndAngles(var1, var3, var5, this.yaw, this.pitch);
    }

    public boolean isBaby() {
        return false;
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public void onBrokenItem(ItemStack var1) {
        this.playSound("random.break", 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);

        for (int var2 = 0; var2 < 5; var2++) {
            Vec3d var3 = this.world.getVec3dPool().create((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            var3.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var3.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            Vec3d var4 = this.world.getVec3dPool().create((this.random.nextFloat() - 0.5) * 0.3, -this.random.nextFloat() * 0.6 - 0.3, 0.6);
            var4.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var4.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            var4 = var4.add(this.x, this.y + this.getEyeHeight(), this.z);
            this.world.addParticle("iconcrack_" + var1.getItem().id, var4.x, var4.y, var4.z, var3.x, var3.y + 0.05, var3.z);
        }
    }

    @Override
    public int getSafeFallDistance() {
        if (this.getAttackTarget() == null) {
            return 3;
        }

        int var1 = (int)(this.health - this.getMaxHealth() * 0.33F);
        var1 -= (3 - this.world.difficulty) * 4;
        if (var1 < 0) {
            var1 = 0;
        }

        return var1 + 3;
    }

    public ItemStack getDisplayItemInHand() {
        return this.equipment[0];
    }

    public ItemStack getEquipment(int var1) {
        return this.equipment[var1];
    }

    public ItemStack getArmor(int var1) {
        return this.equipment[var1 + 1];
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
        this.equipment[var1] = var2;
    }

    @Override
    public ItemStack[] getEquipment() {
        return this.equipment;
    }

    protected void dropEquipment(boolean var1, int var2) {
        for (int var3 = 0; var3 < this.getEquipment().length; var3++) {
            ItemStack var4 = this.getEquipment(var3);
            boolean var5 = this.equipmentDropChance[var3] > 1.0F;
            if (var4 != null && (var1 || var5) && this.random.nextFloat() - var2 * 0.01F < this.equipmentDropChance[var3]) {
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

    protected void addRandomEquipment() {
        if (this.random.nextFloat() < ARMOR_CHANCE[this.world.difficulty]) {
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
                ItemStack var4 = this.getArmor(var3);
                if (var3 < 3 && this.random.nextFloat() < var2) {
                    break;
                }

                if (var4 == null) {
                    Item var5 = getArmorItem(var3 + 1, var1);
                    if (var5 != null) {
                        this.setEquipment(var3 + 1, new ItemStack(var5));
                    }
                }
            }
        }
    }

    public void sendPickup(Entity var1, int var2) {
        if (!var1.removed && !this.world.isMultiplayer) {
            EntityMap var3 = ((ServerWorld)this.world).getEntityMap();
            if (var1 instanceof ItemEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }

            if (var1 instanceof ArrowEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }
        }
    }

    public static int getEquipmentSlot(ItemStack var0) {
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
                    return Item.GOLDEN_HELMET;
                } else if (var1 == 2) {
                    return Item.CHAINMAIL_HELMET;
                } else if (var1 == 3) {
                    return Item.IRON_HELMET;
                } else if (var1 == 4) {
                    return Item.DIAMOND_HELMET;
                }
            case 3:
                if (var1 == 0) {
                    return Item.LEATHER_CHESTPLATE;
                } else if (var1 == 1) {
                    return Item.GOLDEN_CHESTPLATE;
                } else if (var1 == 2) {
                    return Item.CHAINMAIL_CHESTPLATE;
                } else if (var1 == 3) {
                    return Item.IRON_CHESTPLATE;
                } else if (var1 == 4) {
                    return Item.DIAMOND_CHESTPLATE;
                }
            case 2:
                if (var1 == 0) {
                    return Item.LEATHER_LEGGINGS;
                } else if (var1 == 1) {
                    return Item.GOLDEN_LEGGINGS;
                } else if (var1 == 2) {
                    return Item.CHAINMAIL_LEGGINGS;
                } else if (var1 == 3) {
                    return Item.IRON_LEGGINGS;
                } else if (var1 == 4) {
                    return Item.DIAMOND_LEGGINGS;
                }
            case 1:
                if (var1 == 0) {
                    return Item.LEATHER_BOOTS;
                } else if (var1 == 1) {
                    return Item.GOLDEN_BOOTS;
                } else if (var1 == 2) {
                    return Item.CHAINMAIL_BOOTS;
                } else if (var1 == 3) {
                    return Item.IRON_BOOTS;
                } else if (var1 == 4) {
                    return Item.DIAMOND_BOOTS;
                }
            default:
                return null;
        }
    }

    protected void enchantWeaponsAndArmor() {
        if (this.getDisplayItemInHand() != null && this.random.nextFloat() < WEAPON_ENCHANTMENT_CHANCE[this.world.difficulty]) {
            EnchantmentHelper.addRandomEnchantment(this.random, this.getDisplayItemInHand(), 5 + this.world.difficulty * this.random.nextInt(6));
        }

        for (int var1 = 0; var1 < 4; var1++) {
            ItemStack var2 = this.getArmor(var1);
            if (var2 != null && this.random.nextFloat() < ARMOR_ENCHANTMENT_CHANCE[this.world.difficulty]) {
                EnchantmentHelper.addRandomEnchantment(this.random, var2, 5 + this.world.difficulty * this.random.nextInt(6));
            }
        }
    }

    public void setEntityVariety() {
    }

    private int getArmSwingDuration() {
        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            return 6 - (1 + this.getEffectInstance(StatusEffect.HASTE).getAmplifier()) * 1;
        } else {
            return this.hasStatusEffect(StatusEffect.MINING_FATIGUE) ? 6 + (1 + this.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier()) * 2 : 6;
        }
    }

    public void swingArm() {
        if (!this.armSwinging || this.armSwingingTicks >= this.getArmSwingDuration() / 2 || this.armSwingingTicks < 0) {
            this.armSwingingTicks = -1;
            this.armSwinging = true;
            if (this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getEntityMap().sendPacket(this, new EntityAnimationPacket(this, 1));
            }
        }
    }

    public boolean isLuredByCarrotOnStick() {
        return false;
    }

    public final int getStuckArrows() {
        return this.syncedData.getByte(10);
    }

    public final void setStuckArrows(int var1) {
        this.syncedData.update(10, (byte)var1);
    }

    public MobEntity getLastAttacker() {
        if (this.damageTracker.getInitialAttacker() != null) {
            return this.damageTracker.getInitialAttacker();
        } else if (this.attackingPlayer != null) {
            return this.attackingPlayer;
        } else {
            return this.attacker != null ? this.attacker : null;
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.getCustomName() : super.getName();
    }

    public void setCustomName(String var1) {
        this.syncedData.update(5, var1);
    }

    public String getCustomName() {
        return this.syncedData.getString(5);
    }

    public boolean hasCustomName() {
        return this.syncedData.getString(5).length() > 0;
    }

    public void setCustomNameVisibility(boolean var1) {
        this.syncedData.update(6, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean customNameVisible() {
        return this.syncedData.getByte(6) == 1;
    }

    @Environment(EnvType.CLIENT)
    public boolean renderCustomName() {
        return this.customNameVisible();
    }

    public void setDropChance(int var1, float var2) {
        this.equipmentDropChance[var1] = var2;
    }

    public boolean canPickUpLoot() {
        return this.capPickUpLoot;
    }

    public void setPickUpLoot(boolean var1) {
        this.capPickUpLoot = var1;
    }
}


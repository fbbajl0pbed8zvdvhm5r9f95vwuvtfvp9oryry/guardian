package net.minecraft.entity.living;

import com.google.common.base.Predicates;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.EntityMap;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class LivingEntity extends Entity {
    private static final UUID SPRINTING_SPEED_MODIFIER_ID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier SPRINTING_SPEED_MODIFIER = new AttributeModifier(SPRINTING_SPEED_MODIFIER_ID, "Sprinting speed boost", 0.3F, 2)
        .setSerialized(false);
    private AbstractEntityAttributeContainer attributes;
    private final DamageTracker damageTracker = new DamageTracker(this);
    private final Map statusEffects = Maps.newHashMap();
    private final ItemStack[] itemsInHands = new ItemStack[5];
    public boolean armSwinging;
    public int armSwingingTicks;
    public int arrowDespawnTimer;
    public int damagedTimer;
    public int damagedTime;
    public float damagedSwingDir;
    public int deathTicks;
    public float lastAttackAnimationProgress;
    public float attackAnimationProgress;
    public float lastWalkAnimationSpeed;
    public float walkAnimationSpeed;
    public float walkAnimationProgress;
    public int invulnerableTicks = 20;
    public float lastTilt;
    public float tilt;
    public float f_26584770;
    public float f_75186175;
    public float bodyYaw;
    public float lastBodyYaw;
    public float headYaw;
    public float lastHeadYaw;
    public float flyingSpeed = 0.02F;
    protected PlayerEntity attackingPlayer;
    protected int playerHitTimer;
    protected boolean dead;
    protected int farFromPlayerTicks;
    protected float lastWalkProgress;
    protected float walkProgress;
    protected float totalWalkDistance;
    protected float lastTotalWalkDistance;
    protected float rotationOffset;
    protected int score;
    protected float lastDamageTaken;
    protected boolean jumping;
    public float sidewaysSpeed;
    public float forwardSpeed;
    protected float rotationSpeed;
    protected int lerpSteps;
    protected double lerpX;
    protected double lerpY;
    protected double lerpZ;
    protected double lerpYaw;
    protected double lerpPitch;
    private boolean effectsChanged = true;
    private LivingEntity attacker;
    private int lastAttackedTime;
    private LivingEntity lastAttackedMob;
    private int lastAttackTime;
    private float speed;
    private int jumpingCooldown;
    private float absorption;

    @Override
    public void discard() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    public LivingEntity(World var1) {
        super(var1);
        this.initAttributes();
        this.setHealth(this.getMaxHealth());
        this.blocksBuilding = true;
        this.f_75186175 = (float)((Math.random() + 1.0) * 0.01F);
        this.setPosition(this.x, this.y, this.z);
        this.f_26584770 = (float)Math.random() * 12398.0F;
        this.yaw = (float)(Math.random() * (float) Math.PI * 2.0);
        this.headYaw = this.yaw;
        this.stepHeight = 0.6F;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(7, 0);
        this.syncedData.register(8, (byte)0);
        this.syncedData.register(9, (byte)0);
        this.syncedData.register(6, 1.0F);
    }

    protected void initAttributes() {
        this.getAttributes().register(EntityAttributes.MAX_HEALTH);
        this.getAttributes().register(EntityAttributes.KNOCKBACK_RESISTANCE);
        this.getAttributes().register(EntityAttributes.MOVEMENT_SPEED);
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3, Block var4, BlockPos var5) {
        if (!this.isInWater()) {
            this.checkWaterCollisions();
        }

        if (!this.world.isClient && this.fallDistance > 3.0F && var3) {
            BlockState var6 = this.world.getBlockState(var5);
            Block var7 = var6.getBlock();
            float var8 = MathHelper.ceil(this.fallDistance - 3.0F);
            if (var7.getMaterial() != Material.AIR) {
                double var9 = Math.min(0.2F + var8 / 15.0F, 10.0F);
                if (var9 > 2.5) {
                    var9 = 2.5;
                }

                int var11 = (int)(150.0 * var9);
                ((ServerWorld)this.world).addParticle(ParticleType.BLOCK_DUST, this.x, this.y, this.z, var11, 0.0, 0.0, 0.0, 0.15F, Block.serialize(var6));
            }
        }

        super.checkFallDamage(var1, var3, var4, var5);
    }

    public boolean canBreatheUnderwater() {
        return false;
    }

    @Override
    public void baseTick() {
        this.lastAttackAnimationProgress = this.attackAnimationProgress;
        super.baseTick();
        this.world.profiler.push("livingEntityBaseTick");
        boolean var1 = this instanceof PlayerEntity;
        if (this.isAlive()) {
            if (this.isInWall()) {
                this.takeDamage(DamageSource.IN_WALL, 1.0F);
            } else if (var1 && !this.world.getWorldBorder().contains(this.getShape())) {
                double var2 = this.world.getWorldBorder().getDistanceFrom(this) + this.world.getWorldBorder().getSafeZone();
                if (var2 < 0.0) {
                    this.takeDamage(DamageSource.IN_WALL, Math.max(1, MathHelper.floor(-var2 * this.world.getWorldBorder().getDamagePerBlock())));
                }
            }
        }

        if (this.isImmuneToFire() || this.world.isClient) {
            this.extinguish();
        }

        boolean var7 = var1 && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive()) {
            if (this.isSubmergedIn(Material.WATER)) {
                if (!this.canBreatheUnderwater() && !this.hasStatusEffect(StatusEffect.WATER_BREATHING.id) && !var7) {
                    this.setBreath(this.updateBreathUnderwater(this.getBreath()));
                    if (this.getBreath() == -20) {
                        this.setBreath(0);

                        for (int var3 = 0; var3 < 8; var3++) {
                            float var4 = this.random.nextFloat() - this.random.nextFloat();
                            float var5 = this.random.nextFloat() - this.random.nextFloat();
                            float var6 = this.random.nextFloat() - this.random.nextFloat();
                            this.world
                                .addParticle(
                                    ParticleType.WATER_BUBBLE, this.x + var4, this.y + var5, this.z + var6, this.velocityX, this.velocityY, this.velocityZ
                                );
                        }

                        this.takeDamage(DamageSource.DROWN, 2.0F);
                    }
                }

                if (!this.world.isClient && this.isRiding() && this.vehicle instanceof LivingEntity) {
                    this.startRiding(null);
                }
            } else {
                this.setBreath(300);
            }
        }

        if (this.isAlive() && this.isInWaterOrRain()) {
            this.extinguish();
        }

        this.lastTilt = this.tilt;
        if (this.damagedTimer > 0) {
            this.damagedTimer--;
        }

        if (this.invulnerableTimer > 0 && !(this instanceof ServerPlayerEntity)) {
            this.invulnerableTimer--;
        }

        if (this.getHealth() <= 0.0F) {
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
            } else if (this.ticks - this.lastAttackedTime > 100) {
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

    public boolean isBaby() {
        return false;
    }

    protected void tickPostDeath() {
        this.deathTicks++;
        if (this.deathTicks == 20) {
            if (!this.world.isClient
                && (this.playerHitTimer > 0 || this.shouldDropXp())
                && this.isGrownUp()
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
                        ParticleType.EXPLOSION_NORMAL,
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

    protected boolean isGrownUp() {
        return !this.isBaby();
    }

    protected int updateBreathUnderwater(int var1) {
        int var2 = EnchantmentHelper.getRespirationLevel(this);
        return var2 > 0 && this.random.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
    }

    protected int getXpDrop(PlayerEntity var1) {
        return 0;
    }

    protected boolean shouldDropXp() {
        return false;
    }

    public Random getRandom() {
        return this.random;
    }

    public LivingEntity getAttacker() {
        return this.attacker;
    }

    public int getLastAttackedTime() {
        return this.lastAttackedTime;
    }

    public void setAttacker(LivingEntity var1) {
        this.attacker = var1;
        this.lastAttackedTime = this.ticks;
    }

    public LivingEntity getLastAttackedMob() {
        return this.lastAttackedMob;
    }

    public int getLastAttackTime() {
        return this.lastAttackTime;
    }

    public void setLastAttackedMob(Entity var1) {
        if (var1 instanceof LivingEntity) {
            this.lastAttackedMob = (LivingEntity)var1;
        } else {
            this.lastAttackedMob = null;
        }

        this.lastAttackTime = this.ticks;
    }

    public int getDespawnTimer() {
        return this.farFromPlayerTicks;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putFloat("HealF", this.getHealth());
        var1.putShort("Health", (short)Math.ceil(this.getHealth()));
        var1.putShort("HurtTime", (short)this.damagedTimer);
        var1.putInt("HurtByTimestamp", this.lastAttackedTime);
        var1.putShort("DeathTime", (short)this.deathTicks);
        var1.putFloat("AbsorptionAmount", this.getAbsorption());

        for (ItemStack var5 : this.getEquipment()) {
            if (var5 != null) {
                this.attributes.removeModifiers(var5.getAttributeModifiers());
            }
        }

        var1.put("Attributes", EntityAttributes.toNbt(this.getAttributes()));

        for (ItemStack var12 : this.getEquipment()) {
            if (var12 != null) {
                this.attributes.addModifiers(var12.getAttributeModifiers());
            }
        }

        if (!this.statusEffects.isEmpty()) {
            NbtList var7 = new NbtList();

            for (StatusEffectInstance var11 : this.statusEffects.values()) {
                var7.addElement(var11.toNbt(new NbtCompound()));
            }

            var1.put("ActiveEffects", var7);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.setAbsorption(var1.getFloat("AbsorptionAmount"));
        if (var1.contains("Attributes", 9) && this.world != null && !this.world.isClient) {
            EntityAttributes.readNbt(this.getAttributes(), var1.getList("Attributes", 10));
        }

        if (var1.contains("ActiveEffects", 9)) {
            NbtList var2 = var1.getList("ActiveEffects", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                StatusEffectInstance var5 = StatusEffectInstance.fromNbt(var4);
                if (var5 != null) {
                    this.statusEffects.put(var5.getId(), var5);
                }
            }
        }

        if (var1.contains("HealF", 99)) {
            this.setHealth(var1.getFloat("HealF"));
        } else {
            NbtElement var6 = var1.get("Health");
            if (var6 == null) {
                this.setHealth(this.getMaxHealth());
            } else if (var6.getType() == 5) {
                this.setHealth(((NbtFloat)var6).getFloat());
            } else if (var6.getType() == 2) {
                this.setHealth(((NbtShort)var6).getShort());
            }
        }

        this.damagedTimer = var1.getShort("HurtTime");
        this.deathTicks = var1.getShort("DeathTime");
        this.lastAttackedTime = var1.getInt("HurtByTimestamp");
    }

    protected void tickStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);
            if (!var3.tick(this)) {
                if (!this.world.isClient) {
                    var1.remove();
                    this.onStatusEffectRemoved(var3);
                }
            } else if (var3.getDuration() % 600 == 0) {
                this.onStatusEffectUpgraded(var3, false);
            }
        }

        if (this.effectsChanged) {
            if (!this.world.isClient) {
                this.updateVisibility();
            }

            this.effectsChanged = false;
        }

        int var11 = this.syncedData.getInt(7);
        boolean var12 = this.syncedData.getByte(8) > 0;
        if (var11 > 0) {
            boolean var4 = false;
            if (!this.isInvisible()) {
                var4 = this.random.nextBoolean();
            } else {
                var4 = this.random.nextInt(15) == 0;
            }

            if (var12) {
                var4 &= this.random.nextInt(5) == 0;
            }

            if (var4 && var11 > 0) {
                double var5 = (var11 >> 16 & 0xFF) / 255.0;
                double var7 = (var11 >> 8 & 0xFF) / 255.0;
                double var9 = (var11 >> 0 & 0xFF) / 255.0;
                this.world
                    .addParticle(
                        var12 ? ParticleType.SPELL_MOB_AMBIENT : ParticleType.SPELL_MOB,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        var5,
                        var7,
                        var9
                    );
            }
        }
    }

    protected void updateVisibility() {
        if (this.statusEffects.isEmpty()) {
            this.clearEffectParticles();
            this.setInvisible(false);
        } else {
            int var1 = PotionHelper.getColor(this.statusEffects.values());
            this.syncedData.update(8, Byte.valueOf((byte)(PotionHelper.isAllAmbient(this.statusEffects.values()) ? 1 : 0)));
            this.syncedData.update(7, var1);
            this.setInvisible(this.hasStatusEffect(StatusEffect.INVISIBILITY.id));
        }
    }

    protected void clearEffectParticles() {
        this.syncedData.update(8, (byte)0);
        this.syncedData.update(7, 0);
    }

    public void clearStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);
            if (!this.world.isClient) {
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
                this.onStatusEffectUpgraded((StatusEffectInstance)this.statusEffects.get(var1.getId()), true);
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
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.BY_ID[var1.getId()].addModifiers(this, this.getAttributes(), var1.getAmplifier());
        }
    }

    protected void onStatusEffectUpgraded(StatusEffectInstance var1, boolean var2) {
        this.effectsChanged = true;
        if (var2 && !this.world.isClient) {
            StatusEffect.BY_ID[var1.getId()].removeModifiers(this, this.getAttributes(), var1.getAmplifier());
            StatusEffect.BY_ID[var1.getId()].addModifiers(this, this.getAttributes(), var1.getAmplifier());
        }
    }

    protected void onStatusEffectRemoved(StatusEffectInstance var1) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.BY_ID[var1.getId()].removeModifiers(this, this.getAttributes(), var1.getAmplifier());
        }
    }

    public void heal(float var1) {
        float var2 = this.getHealth();
        if (var2 > 0.0F) {
            this.setHealth(var2 + var1);
        }
    }

    public final float getHealth() {
        return this.syncedData.getFloat(6);
    }

    public void setHealth(float var1) {
        this.syncedData.update(6, MathHelper.clamp(var1, 0.0F, this.getMaxHealth()));
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (this.world.isClient) {
            return false;
        }

        this.farFromPlayerTicks = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (var1.isFire() && this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
            return false;
        }

        if ((var1 == DamageSource.ANVIL || var1 == DamageSource.FALLING_BLOCK) && this.getEquipment(4) != null) {
            this.getEquipment(4).takeDamageAndBreak((int)(var2 * 4.0F + this.random.nextFloat() * var2 * 2.0F), this);
            var2 *= 0.75F;
        }

        this.walkAnimationSpeed = 1.5F;
        boolean var3 = true;
        if (this.invulnerableTimer > this.invulnerableTicks / 2.0F) {
            if (var2 <= this.lastDamageTaken) {
                return false;
            }

            this.applyDamage(var1, var2 - this.lastDamageTaken);
            this.lastDamageTaken = var2;
            var3 = false;
        } else {
            this.lastDamageTaken = var2;
            this.invulnerableTimer = this.invulnerableTicks;
            this.applyDamage(var1, var2);
            this.damagedTimer = this.damagedTime = 10;
        }

        this.damagedSwingDir = 0.0F;
        Entity var4 = var1.getAttacker();
        if (var4 != null) {
            if (var4 instanceof LivingEntity) {
                this.setAttacker((LivingEntity)var4);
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

                this.damagedSwingDir = (float)(MathHelper.fastAtan2(var7, var9) * 180.0 / (float) Math.PI - this.yaw);
                this.applyKnockback(var4, var2, var9, var7);
            } else {
                this.damagedSwingDir = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.getHealth() <= 0.0F) {
            String var10 = this.getDeathSound();
            if (var3 && var10 != null) {
                this.playSound(var10, this.getSoundVolume(), this.getSoundPitch());
            }

            this.die(var1);
        } else {
            String var11 = this.getHurtSound();
            if (var3 && var11 != null) {
                this.playSound(var11, this.getSoundVolume(), this.getSoundPitch());
            }
        }

        return true;
    }

    public void onBrokenItem(ItemStack var1) {
        this.playSound("random.break", 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);

        for (int var2 = 0; var2 < 5; var2++) {
            Vec3d var3 = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            var3 = var3.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var3 = var3.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            double var4 = -this.random.nextFloat() * 0.6 - 0.3;
            Vec3d var6 = new Vec3d((this.random.nextFloat() - 0.5) * 0.3, var4, 0.6);
            var6 = var6.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            var6 = var6.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            var6 = var6.add(this.x, this.y + this.getEyeHeight(), this.z);
            this.world.addParticle(ParticleType.ITEM_CRACK, var6.x, var6.y, var6.z, var3.x, var3.y + 0.05, var3.z, Item.getId(var1.getItem()));
        }
    }

    public void die(DamageSource var1) {
        Entity var2 = var1.getAttacker();
        LivingEntity var3 = this.getLastAttacker();
        if (this.score >= 0 && var3 != null) {
            var3.takeKillScore(this, this.score);
        }

        if (var2 != null) {
            var2.onKill(this);
        }

        this.dead = true;
        this.getDamageTracker().resetStatus();
        if (!this.world.isClient) {
            int var4 = 0;
            if (var2 instanceof PlayerEntity) {
                var4 = EnchantmentHelper.getLootingLevel((LivingEntity)var2);
            }

            if (this.isGrownUp() && this.world.getGameRules().getBoolean("doMobLoot")) {
                this.dropItems(this.playerHitTimer > 0, var4);
                this.dropEquipment(this.playerHitTimer > 0, var4);
                if (this.playerHitTimer > 0 && this.random.nextFloat() < 0.025F + var4 * 0.01F) {
                    this.dropRareItem();
                }
            }
        }

        this.world.doEntityEvent(this, (byte)3);
    }

    protected void dropEquipment(boolean var1, int var2) {
    }

    public void applyKnockback(Entity var1, float var2, double var3, double var5) {
        if (!(this.random.nextDouble() < this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).get())) {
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
    }

    protected String getHurtSound() {
        return "game.neutral.hurt";
    }

    protected String getDeathSound() {
        return "game.neutral.die";
    }

    protected void dropRareItem() {
    }

    protected void dropItems(boolean var1, int var2) {
    }

    public boolean isClimbing() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.getShape().minY);
        int var3 = MathHelper.floor(this.z);
        Block var4 = this.world.getBlockState(new BlockPos(var1, var2, var3)).getBlock();
        return (var4 == Blocks.LADDER || var4 == Blocks.VINE) && (!(this instanceof PlayerEntity) || !((PlayerEntity)this).isSpectator());
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.getHealth() > 0.0F;
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        super.takeFallDamage(var1, var2);
        StatusEffectInstance var3 = this.getEffectInstance(StatusEffect.JUMP_BOOST);
        float var4 = var3 != null ? var3.getAmplifier() + 1 : 0.0F;
        int var5 = MathHelper.ceil((var1 - 3.0F - var4) * var2);
        if (var5 > 0) {
            this.playSound(this.getFallSound(var5), 1.0F, 1.0F);
            this.takeDamage(DamageSource.FALL, var5);
            int var6 = MathHelper.floor(this.x);
            int var7 = MathHelper.floor(this.y - 0.2F);
            int var8 = MathHelper.floor(this.z);
            Block var9 = this.world.getBlockState(new BlockPos(var6, var7, var8)).getBlock();
            if (var9.getMaterial() != Material.AIR) {
                Block__Sounds var10 = var9.sounds;
                this.playSound(var10.getStepping(), var10.getVolume() * 0.5F, var10.getPitch() * 0.75F);
            }
        }
    }

    protected String getFallSound(int var1) {
        return var1 > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.damagedTimer = this.damagedTime = 10;
        this.damagedSwingDir = 0.0F;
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

    protected void damageArmor(float var1) {
    }

    protected float getDamageAfterArmor(DamageSource var1, float var2) {
        if (!var1.bypassesArmor()) {
            int var3 = 25 - this.getArmorProtection();
            float var4 = var2 * var3;
            this.damageArmor(var2);
            var2 = var4 / 25.0F;
        }

        return var2;
    }

    protected float getDamageAfterEffectsAndEnchantments(DamageSource var1, float var2) {
        if (var1.isUnblockable()) {
            return var2;
        }

        if (this.hasStatusEffect(StatusEffect.RESISTANCE) && var1 != DamageSource.OUT_OF_WORLD) {
            int var3 = (this.getEffectInstance(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5;
            int var4 = 25 - var3;
            float var5 = var2 * var4;
            var2 = var5 / 25.0F;
        }

        if (var2 <= 0.0F) {
            return 0.0F;
        }

        int var6 = EnchantmentHelper.modifyProtection(this.getEquipment(), var1);
        if (var6 > 20) {
            var6 = 20;
        }

        if (var6 > 0 && var6 <= 20) {
            int var7 = 25 - var6;
            float var8 = var2 * var7;
            var2 = var8 / 25.0F;
        }

        return var2;
    }

    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.isInvulnerable(var1)) {
            var2 = this.getDamageAfterArmor(var1, var2);
            var2 = this.getDamageAfterEffectsAndEnchantments(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (var3 - var2));
            if (var2 != 0.0F) {
                float var4 = this.getHealth();
                this.setHealth(var4 - var2);
                this.getDamageTracker().recordDamage(var1, var4, var2);
                this.setAbsorption(this.getAbsorption() - var2);
            }
        }
    }

    public DamageTracker getDamageTracker() {
        return this.damageTracker;
    }

    public LivingEntity getLastAttacker() {
        if (this.damageTracker.getInitialAttacker() != null) {
            return this.damageTracker.getInitialAttacker();
        } else if (this.attackingPlayer != null) {
            return this.attackingPlayer;
        } else {
            return this.attacker != null ? this.attacker : null;
        }
    }

    public final float getMaxHealth() {
        return (float)this.getAttribute(EntityAttributes.MAX_HEALTH).get();
    }

    public final int getStuckArrows() {
        return this.syncedData.getByte(9);
    }

    public final void setStuckArrows(int var1) {
        this.syncedData.update(9, (byte)var1);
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
                ((ServerWorld)this.world).getEntityMap().sendPacket(this, new EntityAnimationS2CPacket(this, 0));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 2) {
            this.walkAnimationSpeed = 1.5F;
            this.invulnerableTimer = this.invulnerableTicks;
            this.damagedTimer = this.damagedTime = 10;
            this.damagedSwingDir = 0.0F;
            String var2 = this.getHurtSound();
            if (var2 != null) {
                this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.takeDamage(DamageSource.GENERIC, 0.0F);
        } else if (var1 == 3) {
            String var3 = this.getDeathSound();
            if (var3 != null) {
                this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.setHealth(0.0F);
            this.die(DamageSource.GENERIC);
        } else {
            super.doEvent(var1);
        }
    }

    @Override
    protected void voidTick() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, 4.0F);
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

    public EntityAttributeInstance getAttribute(EntityAttribute var1) {
        return this.getAttributes().get(var1);
    }

    public AbstractEntityAttributeContainer getAttributes() {
        if (this.attributes == null) {
            this.attributes = new EntityAttributeContainer();
        }

        return this.attributes;
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public abstract ItemStack getDisplayItemInHand();

    public abstract ItemStack getEquipment(int i);

    @Override
    public abstract void setEquipment(int i, ItemStack itemStack);

    @Environment(EnvType.CLIENT)
    public abstract ItemStack getArmor(int i);

    @Override
    public void setSprinting(boolean var1) {
        super.setSprinting(var1);
        EntityAttributeInstance var2 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (var2.getModifier(SPRINTING_SPEED_MODIFIER_ID) != null) {
            var2.removeModifier(SPRINTING_SPEED_MODIFIER);
        }

        if (var1) {
            var2.addModifier(SPRINTING_SPEED_MODIFIER);
        }
    }

    @Override
    public abstract ItemStack[] getEquipment();

    protected float getSoundVolume() {
        return 1.0F;
    }

    protected float getSoundPitch() {
        return this.isBaby()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    protected boolean isDead() {
        return this.getHealth() <= 0.0F;
    }

    public void dismountRider(Entity var1) {
        double var3 = var1.x;
        double var5 = var1.getShape().minY + var1.height;
        double var7 = var1.z;
        byte var9 = 1;

        for (int var10 = -var9; var10 <= var9; var10++) {
            for (int var11 = -var9; var11 < var9; var11++) {
                if (var10 != 0 || var11 != 0) {
                    int var12 = (int)(this.x + var10);
                    int var13 = (int)(this.z + var11);
                    Box var2 = this.getShape().moved(var10, 1.0, var11);
                    if (this.world.getBlockCollisions(var2).isEmpty()) {
                        if (World.hasSolidTop(this.world, new BlockPos(var12, (int)this.y, var13))) {
                            this.teleport(this.x + var10, this.y + 1.0, this.z + var11);
                            return;
                        }

                        if (World.hasSolidTop(this.world, new BlockPos(var12, (int)this.y - 1, var13))
                            || this.world.getBlockState(new BlockPos(var12, (int)this.y - 1, var13)).getBlock().getMaterial() == Material.WATER) {
                            var3 = this.x + var10;
                            var5 = this.y + 1.0;
                            var7 = this.z + var11;
                        }
                    }
                }
            }
        }

        this.teleport(var3, var5, var7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldShowNameTag() {
        return false;
    }

    protected float getJumpStrength() {
        return 0.42F;
    }

    protected void jump() {
        this.velocityY = this.getJumpStrength();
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

    protected void jumpInWater() {
        this.velocityY += 0.04F;
    }

    protected void jumpInLava() {
        this.velocityY += 0.04F;
    }

    public void moveRelative(float var1, float var2) {
        if (this.isLocallyControlled()) {
            if (!this.isInWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                if (!this.isInLava() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                    float var9 = 0.91F;
                    if (this.onGround) {
                        var9 = this.world
                                .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                                .getBlock()
                                .slipperiness
                            * 0.91F;
                    }

                    float var4 = 0.16277136F / (var9 * var9 * var9);
                    float var12;
                    if (this.onGround) {
                        var12 = this.getSpeed() * var4;
                    } else {
                        var12 = this.flyingSpeed;
                    }

                    this.updateVelocity(var1, var2, var12);
                    var9 = 0.91F;
                    if (this.onGround) {
                        var9 = this.world
                                .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                                .getBlock()
                                .slipperiness
                            * 0.91F;
                    }

                    if (this.isClimbing()) {
                        float var14 = 0.15F;
                        this.velocityX = MathHelper.clamp(this.velocityX, -var14, var14);
                        this.velocityZ = MathHelper.clamp(this.velocityZ, -var14, var14);
                        this.fallDistance = 0.0F;
                        if (this.velocityY < -0.15) {
                            this.velocityY = -0.15;
                        }

                        boolean var15 = this.isSneaking() && this instanceof PlayerEntity;
                        if (var15 && this.velocityY < 0.0) {
                            this.velocityY = 0.0;
                        }
                    }

                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                    if (this.collidingHorizontally && this.isClimbing()) {
                        this.velocityY = 0.2;
                    }

                    if (this.world.isClient
                        && (
                            !this.world.isChunkLoaded(new BlockPos((int)this.x, 0, (int)this.z))
                                || !this.world.getChunk(new BlockPos((int)this.x, 0, (int)this.z)).isLoaded()
                        )) {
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
                float var5 = 0.8F;
                float var6 = 0.02F;
                float var7 = EnchantmentHelper.getDepthStriderLevel(this);
                if (var7 > 3.0F) {
                    var7 = 3.0F;
                }

                if (!this.onGround) {
                    var7 *= 0.5F;
                }

                if (var7 > 0.0F) {
                    var5 += (0.54600006F - var5) * var7 / 3.0F;
                    var6 += (this.getSpeed() * 1.0F - var6) * var7 / 3.0F;
                }

                this.updateVelocity(var1, var2, var6);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= var5;
                this.velocityY *= 0.8F;
                this.velocityZ *= var5;
                this.velocityY -= 0.02;
                if (this.collidingHorizontally && this.canMove(this.velocityX, this.velocityY + 0.6F - this.y + var3, this.velocityZ)) {
                    this.velocityY = 0.3F;
                }
            }
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double var11 = this.x - this.lastX;
        double var13 = this.z - this.lastZ;
        float var16 = MathHelper.sqrt(var11 * var11 + var13 * var13) * 4.0F;
        if (var16 > 1.0F) {
            var16 = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (var16 - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float var1) {
        this.speed = var1;
    }

    public boolean tryDamage(Entity var1) {
        this.setLastAttackedMob(var1);
        return false;
    }

    public boolean isSleeping() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            int var1 = this.getStuckArrows();
            if (var1 > 0) {
                if (this.arrowDespawnTimer <= 0) {
                    this.arrowDespawnTimer = 20 * (30 - var1);
                }

                this.arrowDespawnTimer--;
                if (this.arrowDespawnTimer <= 0) {
                    this.setStuckArrows(var1 - 1);
                }
            }

            for (int var2 = 0; var2 < 5; var2++) {
                ItemStack var3 = this.itemsInHands[var2];
                ItemStack var4 = this.getEquipment(var2);
                if (!ItemStack.matches(var4, var3)) {
                    ((ServerWorld)this.world).getEntityMap().sendPacket(this, new EntityEquipmentS2CPacket(this.getNetworkId(), var2, var4));
                    if (var3 != null) {
                        this.attributes.removeModifiers(var3.getAttributeModifiers());
                    }

                    if (var4 != null) {
                        this.attributes.addModifiers(var4.getAttributeModifiers());
                    }

                    this.itemsInHands[var2] = var4 == null ? null : var4.copy();
                }
            }

            if (this.ticks % 20 == 0) {
                this.getDamageTracker().resetStatus();
            }
        }

        this.mobTick();
        double var9 = this.x - this.lastX;
        double var10 = this.z - this.lastZ;
        float var5 = (float)(var9 * var9 + var10 * var10);
        float var6 = this.bodyYaw;
        float var7 = 0.0F;
        this.lastWalkProgress = this.walkProgress;
        float var8 = 0.0F;
        if (var5 > 0.0025000002F) {
            var8 = 1.0F;
            var7 = (float)Math.sqrt(var5) * 3.0F;
            var6 = (float)MathHelper.fastAtan2(var10, var9) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.attackAnimationProgress > 0.0F) {
            var6 = this.yaw;
        }

        if (!this.onGround) {
            var8 = 0.0F;
        }

        this.walkProgress = this.walkProgress + (var8 - this.walkProgress) * 0.3F;
        this.world.profiler.push("headTurn");
        var7 = this.bodyMovement(var6, var7);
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

    protected float bodyMovement(float var1, float var2) {
        float var3 = MathHelper.wrapDegrees(var1 - this.bodyYaw);
        this.bodyYaw += var3 * 0.3F;
        float var4 = MathHelper.wrapDegrees(this.yaw - this.bodyYaw);
        boolean var5 = var4 < -90.0F || var4 >= 90.0F;
        if (var4 < -75.0F) {
            var4 = -75.0F;
        }

        if (var4 >= 75.0F) {
            var4 = 75.0F;
        }

        this.bodyYaw = this.yaw - var4;
        if (var4 * var4 > 2500.0F) {
            this.bodyYaw += var4 * 0.2F;
        }

        if (var5) {
            var2 *= -1.0F;
        }

        return var2;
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
            this.world.profiler.push("newAi");
            this.serverTickAi();
            this.world.profiler.pop();
        }

        this.world.profiler.pop();
        this.world.profiler.push("jump");
        if (this.jumping) {
            if (this.isInWater()) {
                this.jumpInWater();
            } else if (this.isInLava()) {
                this.jumpInLava();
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
        this.moveRelative(this.sidewaysSpeed, this.forwardSpeed);
        this.world.profiler.pop();
        this.world.profiler.push("push");
        if (!this.world.isClient) {
            this.pushAwayCollidingEntities();
        }

        this.world.profiler.pop();
    }

    protected void serverTickAi() {
    }

    protected void pushAwayCollidingEntities() {
        List var1 = this.world
            .getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F), Predicates.and(EntityFilter.NOT_SPECTATOR, new LivingEntity__08281551(this)));
        if (!var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                this.pushAway(var3);
            }
        }
    }

    protected void pushAway(Entity var1) {
        var1.push(this);
    }

    @Override
    public void startRiding(Entity var1) {
        if (this.vehicle != null && var1 == null) {
            if (!this.world.isClient) {
                this.dismountRider(this.vehicle);
            }

            if (this.vehicle != null) {
                this.vehicle.rider = null;
            }

            this.vehicle = null;
        } else {
            super.startRiding(var1);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.lastWalkProgress = this.walkProgress;
        this.walkProgress = 0.0F;
        this.fallDistance = 0.0F;
    }

    public void setJumping(boolean var1) {
        this.jumping = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.lerpSteps = var9;
    }

    public void sendPickup(Entity var1, int var2) {
        if (!var1.removed && !this.world.isClient) {
            EntityMap var3 = ((ServerWorld)this.world).getEntityMap();
            if (var1 instanceof ItemEntity) {
                var3.sendPacket(var1, new EntityPickupS2CPacket(var1.getNetworkId(), this.getNetworkId()));
            }

            if (var1 instanceof ArrowEntity) {
                var3.sendPacket(var1, new EntityPickupS2CPacket(var1.getNetworkId(), this.getNetworkId()));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendPacket(var1, new EntityPickupS2CPacket(var1.getNetworkId(), this.getNetworkId()));
            }
        }
    }

    public boolean canSee(Entity var1) {
        return this.world.rayTrace(new Vec3d(this.x, this.y + this.getEyeHeight(), this.z), new Vec3d(var1.x, var1.y + var1.getEyeHeight(), var1.z)) == null;
    }

    @Override
    public Vec3d getLookVector() {
        return this.getRotationVec(1.0F);
    }

    @Override
    public Vec3d getRotationVec(float var1) {
        if (var1 == 1.0F) {
            return this.getRotationVector(this.pitch, this.headYaw);
        }

        float var2 = this.lastPitch + (this.pitch - this.lastPitch) * var1;
        float var3 = this.lastHeadYaw + (this.headYaw - this.lastHeadYaw) * var1;
        return this.getRotationVector(var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public float getAttackAnimationProgress(float var1) {
        float var2 = this.attackAnimationProgress - this.lastAttackAnimationProgress;
        if (var2 < 0.0F) {
            var2++;
        }

        return this.lastAttackAnimationProgress + var2 * var1;
    }

    public boolean isLocallyControlled() {
        return !this.world.isClient;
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
    protected void markDamaged() {
        this.damaged = this.random.nextDouble() >= this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).get();
    }

    @Override
    public float getHeadYaw() {
        return this.headYaw;
    }

    @Override
    public void setHeadYaw(float var1) {
        this.headYaw = var1;
    }

    @Override
    public void setBodyYaw(float var1) {
        this.bodyYaw = var1;
    }

    public float getAbsorption() {
        return this.absorption;
    }

    public void setAbsorption(float var1) {
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        this.absorption = var1;
    }

    public AbstractTeam getScoreboardTeam() {
        return this.world.getScoreboard().getTeamOfMember(this.getUuid().toString());
    }

    public boolean isInSameTeam(LivingEntity var1) {
        return this.isInTeam(var1.getScoreboardTeam());
    }

    public boolean isInTeam(AbstractTeam var1) {
        return this.getScoreboardTeam() != null ? this.getScoreboardTeam().isAlliedTo(var1) : false;
    }

    public void enterCombat() {
    }

    public void endCombat() {
    }

    protected void markEffects() {
        this.effectsChanged = true;
    }
}


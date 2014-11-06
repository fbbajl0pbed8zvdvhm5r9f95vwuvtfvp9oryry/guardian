package net.minecraft.entity;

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
import net.minecraft.class_4984;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.network.packet.s2c.play.ChunkRenderDistanceCenterS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class LivingEntity extends Entity {
    private static final UUID SPRINTING_SPEED_BOOST_ID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier SPRINTING_SPEED_MODIFIER = new AttributeModifier(SPRINTING_SPEED_BOOST_ID, "Sprinting speed boost", 0.3F, 2)
        .setSerialized(false);
    private AbstractEntityAttributeContainer attributeContainer;
    private final DamageTracker damageTracker = new DamageTracker(this);
    private final Map statusEffects = Maps.newHashMap();
    private final ItemStack[] equippedItems = new ItemStack[5];
    public boolean handSwinging;
    public int handSwingTicks;
    public int field_6771;
    public int hurtTime;
    public int maxHurtTime;
    public float knockbackVelocity;
    public int deathTime;
    public float lastHandSwingProgress;
    public float handSwingProgress;
    public float field_6748;
    public float field_6749;
    public float field_6750;
    public int defaultMaxHealth = 20;
    public float field_6752;
    public float field_6753;
    public float randomLargeSeed;
    public float randomSmallSeed;
    public float bodyYaw;
    public float prevBodyYaw;
    public float headYaw;
    public float prevHeadYaw;
    public float flyingSpeed = 0.02F;
    protected PlayerEntity attackingPlayer;
    protected int playerHitTimer;
    protected boolean dead;
    protected int despawnCounter;
    protected float prevStepBobbingAmount;
    protected float stepBobbingAmount;
    protected float distanceTraveled;
    protected float prevDistanceTraveled;
    protected float field_6776;
    protected int field_6777;
    protected float field_6778;
    protected boolean jumping;
    public float sidewaysSpeed;
    public float forwardSpeed;
    protected float field_6782;
    protected int bodyTrackingIncrements;
    protected double serverX;
    protected double serverY;
    protected double serverZ;
    protected double serverYaw;
    protected double serverPitch;
    private boolean effectsChanged = true;
    private LivingEntity attacker;
    private int lastAttackedTime;
    private LivingEntity attacking;
    private int lastAttackTime;
    private float movementSpeed;
    private int jumpingCooldown;
    private float absorptionAmount;

    @Override
    public void kill() {
        this.damage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    public LivingEntity(World var1) {
        super(var1);
        this.initializeAttributes();
        this.setHealth(this.getMaxHealth());
        this.inanimate = true;
        this.randomSmallSeed = (float)((Math.random() + 1.0) * 0.01F);
        this.updatePosition(this.x, this.y, this.z);
        this.randomLargeSeed = (float)Math.random() * 12398.0F;
        this.yaw = (float)(Math.random() * (float) Math.PI * 2.0);
        this.headYaw = this.yaw;
        this.stepHeight = 0.6F;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(7, 0);
        this.dataTracker.track(8, (byte)0);
        this.dataTracker.track(9, (byte)0);
        this.dataTracker.track(6, 1.0F);
    }

    protected void initializeAttributes() {
        this.getAttributeContainer().register(EntityAttributes.GENERIC_MAX_HEALTH);
        this.getAttributeContainer().register(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
        this.getAttributeContainer().register(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    }

    @Override
    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
        if (!this.isTouchingWater()) {
            this.updateWaterState();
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
                ((ServerWorld)this.world)
                    .addParticle(ParticleType.BLOCK_DUST, this.x, this.y, this.z, var11, 0.0, 0.0, 0.0, 0.15F, Block.getByBlockState(var6));
            }
        }

        super.fall(var1, var3, var4, var5);
    }

    public boolean method_2607() {
        return false;
    }

    @Override
    public void baseTick() {
        this.lastHandSwingProgress = this.handSwingProgress;
        super.baseTick();
        this.world.profiler.push("livingEntityBaseTick");
        boolean var1 = this instanceof PlayerEntity;
        if (this.isAlive()) {
            if (this.isInsideWall()) {
                this.damage(DamageSource.IN_WALL, 1.0F);
            } else if (var1 && !this.world.getWorldBorder().contains(this.getBoundingBox())) {
                double var2 = this.world.getWorldBorder().getDistanceInsideBorder(this) + this.world.getWorldBorder().getSafeZone();
                if (var2 < 0.0) {
                    this.damage(DamageSource.IN_WALL, Math.max(1, MathHelper.floor(-var2 * this.world.getWorldBorder().getBorderDamagePerBlock())));
                }
            }
        }

        if (this.isFireImmune() || this.world.isClient) {
            this.extinguish();
        }

        boolean var7 = var1 && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive()) {
            if (this.isSubmergedIn(Material.WATER)) {
                if (!this.method_2607() && !this.hasStatusEffect(StatusEffect.WATER_BREATHING.id) && !var7) {
                    this.setAir(this.getNextAirUnderwater(this.getAir()));
                    if (this.getAir() == -20) {
                        this.setAir(0);

                        for (int var3 = 0; var3 < 8; var3++) {
                            float var4 = this.random.nextFloat() - this.random.nextFloat();
                            float var5 = this.random.nextFloat() - this.random.nextFloat();
                            float var6 = this.random.nextFloat() - this.random.nextFloat();
                            this.world
                                .addParticle(ParticleType.BUBBLE, this.x + var4, this.y + var5, this.z + var6, this.velocityX, this.velocityY, this.velocityZ);
                        }

                        this.damage(DamageSource.DROWN, 2.0F);
                    }
                }

                if (!this.world.isClient && this.hasVehicle() && this.vehicle instanceof LivingEntity) {
                    this.startRiding(null);
                }
            } else {
                this.setAir(300);
            }
        }

        if (this.isAlive() && this.tickFire()) {
            this.extinguish();
        }

        this.field_6752 = this.field_6753;
        if (this.hurtTime > 0) {
            this.hurtTime--;
        }

        if (this.timeUntilRegen > 0 && !(this instanceof ServerPlayerEntity)) {
            this.timeUntilRegen--;
        }

        if (this.getHealth() <= 0.0F) {
            this.dropXp();
        }

        if (this.playerHitTimer > 0) {
            this.playerHitTimer--;
        } else {
            this.attackingPlayer = null;
        }

        if (this.attacking != null && !this.attacking.isAlive()) {
            this.attacking = null;
        }

        if (this.attacker != null) {
            if (!this.attacker.isAlive()) {
                this.setAttacker(null);
            } else if (this.ticksAlive - this.lastAttackedTime > 100) {
                this.setAttacker(null);
            }
        }

        this.tickStatusEffects();
        this.prevDistanceTraveled = this.distanceTraveled;
        this.prevBodyYaw = this.bodyYaw;
        this.prevHeadYaw = this.headYaw;
        this.prevYaw = this.yaw;
        this.prevPitch = this.pitch;
        this.world.profiler.pop();
    }

    public boolean isBaby() {
        return false;
    }

    /**
     * Drops experience when this entity is killed.
     */
    protected void dropXp() {
        this.deathTime++;
        if (this.deathTime == 20) {
            if (!this.world.isClient
                && (this.playerHitTimer > 0 || this.shouldAlwaysDropXp())
                && this.shouldDropXp()
                && this.world.getGameRules().getBoolean("doMobLoot")) {
                int var1 = this.getXpToDrop(this.attackingPlayer);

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
                    .addParticle(
                        ParticleType.EXPLOSION,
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

    protected boolean shouldDropXp() {
        return !this.isBaby();
    }

    protected int getNextAirUnderwater(int var1) {
        int var2 = EnchantmentHelper.getRespiration(this);
        return var2 > 0 && this.random.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
    }

    protected int getXpToDrop(PlayerEntity var1) {
        return 0;
    }

    protected boolean shouldAlwaysDropXp() {
        return false;
    }

    public Random getRandom() {
        return this.random;
    }

    public LivingEntity getAttacker() {
        return this.attacker;
    }

    public int getLastHurtTimestamp() {
        return this.lastAttackedTime;
    }

    public void setAttacker(LivingEntity var1) {
        this.attacker = var1;
        this.lastAttackedTime = this.ticksAlive;
    }

    public LivingEntity getAttacking() {
        return this.attacking;
    }

    public int getLastAttackTime() {
        return this.lastAttackTime;
    }

    public void method_6150(Entity var1) {
        if (var1 instanceof LivingEntity) {
            this.attacking = (LivingEntity)var1;
        } else {
            this.attacking = null;
        }

        this.lastAttackTime = this.ticksAlive;
    }

    public int method_6117() {
        return this.despawnCounter;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putFloat("HealF", this.getHealth());
        var1.putShort("Health", (short)Math.ceil(this.getHealth()));
        var1.putShort("HurtTime", (short)this.hurtTime);
        var1.putInt("HurtByTimestamp", this.lastAttackedTime);
        var1.putShort("DeathTime", (short)this.deathTime);
        var1.putFloat("AbsorptionAmount", this.getAbsorption());

        for (ItemStack var5 : this.getArmorStacks()) {
            if (var5 != null) {
                this.attributeContainer.removeAll(var5.getAttributes());
            }
        }

        var1.put("Attributes", EntityAttributes.toNbt(this.getAttributeContainer()));

        for (ItemStack var12 : this.getArmorStacks()) {
            if (var12 != null) {
                this.attributeContainer.replaceAll(var12.getAttributes());
            }
        }

        if (!this.statusEffects.isEmpty()) {
            NbtList var7 = new NbtList();

            for (StatusEffectInstance var11 : this.statusEffects.values()) {
                var7.add(var11.toNbt(new NbtCompound()));
            }

            var1.put("ActiveEffects", var7);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.setAbsorption(var1.getFloat("AbsorptionAmount"));
        if (var1.contains("Attributes", 9) && this.world != null && !this.world.isClient) {
            EntityAttributes.fromNbt(this.getAttributeContainer(), var1.getList("Attributes", 10));
        }

        if (var1.contains("ActiveEffects", 9)) {
            NbtList var2 = var1.getList("ActiveEffects", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                StatusEffectInstance var5 = StatusEffectInstance.fromNbt(var4);
                if (var5 != null) {
                    this.statusEffects.put(var5.getEffectId(), var5);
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
                this.setHealth(((NbtFloat)var6).floatValue());
            } else if (var6.getType() == 2) {
                this.setHealth(((NbtShort)var6).shortValue());
            }
        }

        this.hurtTime = var1.getShort("HurtTime");
        this.deathTime = var1.getShort("DeathTime");
        this.lastAttackedTime = var1.getInt("HurtByTimestamp");
    }

    protected void tickStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);
            if (!var3.method_6093(this)) {
                if (!this.world.isClient) {
                    var1.remove();
                    this.method_2649(var3);
                }
            } else if (var3.getDuration() % 600 == 0) {
                this.method_6108(var3, false);
            }
        }

        if (this.effectsChanged) {
            if (!this.world.isClient) {
                this.updatePotionVisibility();
            }

            this.effectsChanged = false;
        }

        int var11 = this.dataTracker.getInt(7);
        boolean var12 = this.dataTracker.getByte(8) > 0;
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
                        var12 ? ParticleType.AMBIENT_MOB_SPELL : ParticleType.MOB_SPELL,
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

    protected void updatePotionVisibility() {
        if (this.statusEffects.isEmpty()) {
            this.method_10981();
            this.setInvisible(false);
        } else {
            int var1 = StatusEffectStrings.method_3475(this.statusEffects.values());
            this.dataTracker.setProperty(8, Byte.valueOf((byte)(StatusEffectStrings.method_4633(this.statusEffects.values()) ? 1 : 0)));
            this.dataTracker.setProperty(7, var1);
            this.setInvisible(this.hasStatusEffect(StatusEffect.INVISIBILITY.id));
        }
    }

    protected void method_10981() {
        this.dataTracker.setProperty(8, (byte)0);
        this.dataTracker.setProperty(7, 0);
    }

    public void clearStatusEffects() {
        Iterator var1 = this.statusEffects.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            StatusEffectInstance var3 = (StatusEffectInstance)this.statusEffects.get(var2);
            if (!this.world.isClient) {
                var1.remove();
                this.method_2649(var3);
            }
        }
    }

    public Collection getStatusEffectInstances() {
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
        if (this.method_2658(var1)) {
            if (this.statusEffects.containsKey(var1.getEffectId())) {
                ((StatusEffectInstance)this.statusEffects.get(var1.getEffectId())).setFrom(var1);
                this.method_6108((StatusEffectInstance)this.statusEffects.get(var1.getEffectId()), true);
            } else {
                this.statusEffects.put(var1.getEffectId(), var1);
                this.method_2582(var1);
            }
        }
    }

    public boolean method_2658(StatusEffectInstance var1) {
        if (this.getGroup() == EntityGroup.UNDEAD) {
            int var2 = var1.getEffectId();
            if (var2 == StatusEffect.REGENERATION.id || var2 == StatusEffect.POISON.id) {
                return false;
            }
        }

        return true;
    }

    public boolean isAffectedBySmite() {
        return this.getGroup() == EntityGroup.UNDEAD;
    }

    @Environment(EnvType.CLIENT)
    public void removeEffect(int var1) {
        this.statusEffects.remove(var1);
    }

    public void method_6149(int var1) {
        StatusEffectInstance var2 = (StatusEffectInstance)this.statusEffects.remove(var1);
        if (var2 != null) {
            this.method_2649(var2);
        }
    }

    protected void method_2582(StatusEffectInstance var1) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.STATUS_EFFECTS[var1.getEffectId()].method_6091(this, this.getAttributeContainer(), var1.getAmplifier());
        }
    }

    protected void method_6108(StatusEffectInstance var1, boolean var2) {
        this.effectsChanged = true;
        if (var2 && !this.world.isClient) {
            StatusEffect.STATUS_EFFECTS[var1.getEffectId()].onRemoved(this, this.getAttributeContainer(), var1.getAmplifier());
            StatusEffect.STATUS_EFFECTS[var1.getEffectId()].method_6091(this, this.getAttributeContainer(), var1.getAmplifier());
        }
    }

    protected void method_2649(StatusEffectInstance var1) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.STATUS_EFFECTS[var1.getEffectId()].onRemoved(this, this.getAttributeContainer(), var1.getAmplifier());
        }
    }

    public void heal(float var1) {
        float var2 = this.getHealth();
        if (var2 > 0.0F) {
            this.setHealth(var2 + var1);
        }
    }

    public final float getHealth() {
        return this.dataTracker.getFloat(6);
    }

    public void setHealth(float var1) {
        this.dataTracker.setProperty(6, MathHelper.clamp(var1, 0.0F, this.getMaxHealth()));
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (this.world.isClient) {
            return false;
        }

        this.despawnCounter = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (var1.isFire() && this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
            return false;
        }

        if ((var1 == DamageSource.ANVIL || var1 == DamageSource.FALLING_BLOCK) && this.getMainSlot(4) != null) {
            this.getMainSlot(4).damage((int)(var2 * 4.0F + this.random.nextFloat() * var2 * 2.0F), this);
            var2 *= 0.75F;
        }

        this.field_6749 = 1.5F;
        boolean var3 = true;
        if (this.timeUntilRegen > this.defaultMaxHealth / 2.0F) {
            if (var2 <= this.field_6778) {
                return false;
            }

            this.applyDamage(var1, var2 - this.field_6778);
            this.field_6778 = var2;
            var3 = false;
        } else {
            this.field_6778 = var2;
            this.timeUntilRegen = this.defaultMaxHealth;
            this.applyDamage(var1, var2);
            this.hurtTime = this.maxHurtTime = 10;
        }

        this.knockbackVelocity = 0.0F;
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

                this.knockbackVelocity = (float)(MathHelper.atan2(var7, var9) * 180.0 / (float) Math.PI - this.yaw);
                this.method_6109(var4, var2, var9, var7);
            } else {
                this.knockbackVelocity = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.getHealth() <= 0.0F) {
            String var10 = this.getDeathSound();
            if (var3 && var10 != null) {
                this.playSound(var10, this.getSoundVolume(), this.getSoundPitch());
            }

            this.onKilled(var1);
        } else {
            String var11 = this.getHurtSound();
            if (var3 && var11 != null) {
                this.playSound(var11, this.getSoundVolume(), this.getSoundPitch());
            }
        }

        return true;
    }

    public void method_6111(ItemStack var1) {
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
            this.world.addParticle(ParticleType.ITEM_CRACK, var6.x, var6.y, var6.z, var3.x, var3.y + 0.05, var3.z, Item.getRawId(var1.getItem()));
        }
    }

    public void onKilled(DamageSource var1) {
        Entity var2 = var1.getAttacker();
        LivingEntity var3 = this.getOpponent();
        if (this.field_6777 >= 0 && var3 != null) {
            var3.updateKilledAdvancementCriterion(this, this.field_6777);
        }

        if (var2 != null) {
            var2.onKilledOther(this);
        }

        this.dead = true;
        this.getDamageTracker().update();
        if (!this.world.isClient) {
            int var4 = 0;
            if (var2 instanceof PlayerEntity) {
                var4 = EnchantmentHelper.getLooting((LivingEntity)var2);
            }

            if (this.shouldDropXp() && this.world.getGameRules().getBoolean("doMobLoot")) {
                this.dropLoot(this.playerHitTimer > 0, var4);
                this.method_4472(this.playerHitTimer > 0, var4);
                if (this.playerHitTimer > 0 && this.random.nextFloat() < 0.025F + var4 * 0.01F) {
                    this.method_4473();
                }
            }
        }

        this.world.sendEntityStatus(this, (byte)3);
    }

    protected void method_4472(boolean var1, int var2) {
    }

    public void method_6109(Entity var1, float var2, double var3, double var5) {
        if (!(this.random.nextDouble() < this.initializeAttribute(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).getValue())) {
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

    protected void method_4473() {
    }

    protected void dropLoot(boolean var1, int var2) {
    }

    public boolean isClimbing() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.getBoundingBox().minY);
        int var3 = MathHelper.floor(this.z);
        Block var4 = this.world.getBlockState(new BlockPos(var1, var2, var3)).getBlock();
        return (var4 == Blocks.LADDER || var4 == Blocks.VINE) && (!(this instanceof PlayerEntity) || !((PlayerEntity)this).isSpectator());
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.getHealth() > 0.0F;
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
        super.handleFallDamage(var1, var2);
        StatusEffectInstance var3 = this.getEffectInstance(StatusEffect.JUMP_BOOST);
        float var4 = var3 != null ? var3.getAmplifier() + 1 : 0.0F;
        int var5 = MathHelper.ceil((var1 - 3.0F - var4) * var2);
        if (var5 > 0) {
            this.playSound(this.getFallSound(var5), 1.0F, 1.0F);
            this.damage(DamageSource.FALL, var5);
            int var6 = MathHelper.floor(this.x);
            int var7 = MathHelper.floor(this.y - 0.2F);
            int var8 = MathHelper.floor(this.z);
            Block var9 = this.world.getBlockState(new BlockPos(var6, var7, var8)).getBlock();
            if (var9.getMaterial() != Material.AIR) {
                BlockSoundGroup var10 = var9.soundGroup;
                this.playSound(var10.getStepId(), var10.getVolume() * 0.5F, var10.getPitch() * 0.75F);
            }
        }
    }

    protected String getFallSound(int var1) {
        return var1 > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.hurtTime = this.maxHurtTime = 10;
        this.knockbackVelocity = 0.0F;
    }

    public int getArmorProtectionValue() {
        int var1 = 0;

        for (ItemStack var5 : this.getArmorStacks()) {
            if (var5 != null && var5.getItem() instanceof ArmorItem) {
                int var6 = ((ArmorItem)var5.getItem()).protection;
                var1 += var6;
            }
        }

        return var1;
    }

    protected void damageArmor(float var1) {
    }

    protected float applyArmorDamage(DamageSource var1, float var2) {
        if (!var1.bypassesArmor()) {
            int var3 = 25 - this.getArmorProtectionValue();
            float var4 = var2 * var3;
            this.damageArmor(var2);
            var2 = var4 / 25.0F;
        }

        return var2;
    }

    protected float applyEnchantmentsToDamage(DamageSource var1, float var2) {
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

        int var6 = EnchantmentHelper.method_3524(this.getArmorStacks(), var1);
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
        if (!this.isInvulnerableTo(var1)) {
            var2 = this.applyArmorDamage(var1, var2);
            var2 = this.applyEnchantmentsToDamage(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (var3 - var2));
            if (var2 != 0.0F) {
                float var4 = this.getHealth();
                this.setHealth(var4 - var2);
                this.getDamageTracker().onDamage(var1, var4, var2);
                this.setAbsorption(this.getAbsorption() - var2);
            }
        }
    }

    public DamageTracker getDamageTracker() {
        return this.damageTracker;
    }

    public LivingEntity getOpponent() {
        if (this.damageTracker.getLastAttacker() != null) {
            return this.damageTracker.getLastAttacker();
        } else if (this.attackingPlayer != null) {
            return this.attackingPlayer;
        } else {
            return this.attacker != null ? this.attacker : null;
        }
    }

    public final float getMaxHealth() {
        return (float)this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).getValue();
    }

    public final int getStuckArrows() {
        return this.dataTracker.getByte(9);
    }

    public final void setStuckArrows(int var1) {
        this.dataTracker.setProperty(9, (byte)var1);
    }

    private int getMiningSpeedMultiplier() {
        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            return 6 - (1 + this.getEffectInstance(StatusEffect.HASTE).getAmplifier()) * 1;
        } else {
            return this.hasStatusEffect(StatusEffect.MINING_FATIGUE) ? 6 + (1 + this.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier()) * 2 : 6;
        }
    }

    public void swingHand() {
        if (!this.handSwinging || this.handSwingTicks >= this.getMiningSpeedMultiplier() / 2 || this.handSwingTicks < 0) {
            this.handSwingTicks = -1;
            this.handSwinging = true;
            if (this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getEntityTracker().sendToOtherTrackingEntities(this, new EntityAnimationS2CPacket(this, 0));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 2) {
            this.field_6749 = 1.5F;
            this.timeUntilRegen = this.defaultMaxHealth;
            this.hurtTime = this.maxHurtTime = 10;
            this.knockbackVelocity = 0.0F;
            String var2 = this.getHurtSound();
            if (var2 != null) {
                this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.damage(DamageSource.GENERIC, 0.0F);
        } else if (var1 == 3) {
            String var3 = this.getDeathSound();
            if (var3 != null) {
                this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.setHealth(0.0F);
            this.onKilled(DamageSource.GENERIC);
        } else {
            super.handleStatus(var1);
        }
    }

    @Override
    protected void destroy() {
        this.damage(DamageSource.OUT_OF_WORLD, 4.0F);
    }

    protected void tickHandSwing() {
        int var1 = this.getMiningSpeedMultiplier();
        if (this.handSwinging) {
            this.handSwingTicks++;
            if (this.handSwingTicks >= var1) {
                this.handSwingTicks = 0;
                this.handSwinging = false;
            }
        } else {
            this.handSwingTicks = 0;
        }

        this.handSwingProgress = (float)this.handSwingTicks / var1;
    }

    public EntityAttributeInstance initializeAttribute(EntityAttribute var1) {
        return this.getAttributeContainer().get(var1);
    }

    public AbstractEntityAttributeContainer getAttributeContainer() {
        if (this.attributeContainer == null) {
            this.attributeContainer = new EntityAttributeContainer();
        }

        return this.attributeContainer;
    }

    public EntityGroup getGroup() {
        return EntityGroup.DEFAULT;
    }

    public abstract ItemStack getStackInHand();

    public abstract ItemStack getMainSlot(int slot);

    @Override
    public abstract void setArmorSlot(int armorSlot, ItemStack item);

    @Environment(EnvType.CLIENT)
    public abstract ItemStack getArmorSlot(int i);

    @Override
    public void setSprinting(boolean var1) {
        super.setSprinting(var1);
        EntityAttributeInstance var2 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (var2.getByUuid(SPRINTING_SPEED_BOOST_ID) != null) {
            var2.method_6193(SPRINTING_SPEED_MODIFIER);
        }

        if (var1) {
            var2.addModifier(SPRINTING_SPEED_MODIFIER);
        }
    }

    @Override
    public abstract ItemStack[] getArmorStacks();

    protected float getSoundVolume() {
        return 1.0F;
    }

    protected float getSoundPitch() {
        return this.isBaby()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    protected boolean method_2610() {
        return this.getHealth() <= 0.0F;
    }

    public void method_6152(Entity var1) {
        double var3 = var1.x;
        double var5 = var1.getBoundingBox().minY + var1.height;
        double var7 = var1.z;
        byte var9 = 1;

        for (int var10 = -var9; var10 <= var9; var10++) {
            for (int var11 = -var9; var11 < var9; var11++) {
                if (var10 != 0 || var11 != 0) {
                    int var12 = (int)(this.x + var10);
                    int var13 = (int)(this.z + var11);
                    Box var2 = this.getBoundingBox().offset(var10, 1.0, var11);
                    if (this.world.method_3608(var2).isEmpty()) {
                        if (World.isOpaque(this.world, new BlockPos(var12, (int)this.y, var13))) {
                            this.refreshPositionAfterTeleport(this.x + var10, this.y + 1.0, this.z + var11);
                            return;
                        }

                        if (World.isOpaque(this.world, new BlockPos(var12, (int)this.y - 1, var13))
                            || this.world.getBlockState(new BlockPos(var12, (int)this.y - 1, var13)).getBlock().getMaterial() == Material.WATER) {
                            var3 = this.x + var10;
                            var5 = this.y + 1.0;
                            var7 = this.z + var11;
                        }
                    }
                }
            }
        }

        this.refreshPositionAfterTeleport(var3, var5, var7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderName() {
        return false;
    }

    protected float getJumpVelocity() {
        return 0.42F;
    }

    protected void jump() {
        this.velocityY = this.getJumpVelocity();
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

    protected void method_2634() {
        this.velocityY += 0.04F;
    }

    protected void method_10979() {
        this.velocityY += 0.04F;
    }

    public void travel(float var1, float var2) {
        if (this.canMoveVoluntarily()) {
            if (!this.isTouchingWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                if (!this.isTouchingLava() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                    float var9 = 0.91F;
                    if (this.onGround) {
                        var9 = this.world
                                .getBlockState(
                                    new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getBoundingBox().minY) - 1, MathHelper.floor(this.z))
                                )
                                .getBlock()
                                .slipperiness
                            * 0.91F;
                    }

                    float var4 = 0.16277136F / (var9 * var9 * var9);
                    float var12;
                    if (this.onGround) {
                        var12 = this.getMovementSpeed() * var4;
                    } else {
                        var12 = this.flyingSpeed;
                    }

                    this.updateVelocity(var1, var2, var12);
                    var9 = 0.91F;
                    if (this.onGround) {
                        var9 = this.world
                                .getBlockState(
                                    new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getBoundingBox().minY) - 1, MathHelper.floor(this.z))
                                )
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
                    if (this.horizontalCollision && this.isClimbing()) {
                        this.velocityY = 0.2;
                    }

                    if (this.world.isClient
                        && (
                            !this.world.blockExists(new BlockPos((int)this.x, 0, (int)this.z))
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
                    if (this.horizontalCollision && this.doesNotCollide(this.velocityX, this.velocityY + 0.6F - this.y + var8, this.velocityZ)) {
                        this.velocityY = 0.3F;
                    }
                }
            } else {
                double var3 = this.y;
                float var5 = 0.8F;
                float var6 = 0.02F;
                float var7 = EnchantmentHelper.getDepthStrider(this);
                if (var7 > 3.0F) {
                    var7 = 3.0F;
                }

                if (!this.onGround) {
                    var7 *= 0.5F;
                }

                if (var7 > 0.0F) {
                    var5 += (0.54600006F - var5) * var7 / 3.0F;
                    var6 += (this.getMovementSpeed() * 1.0F - var6) * var7 / 3.0F;
                }

                this.updateVelocity(var1, var2, var6);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= var5;
                this.velocityY *= 0.8F;
                this.velocityZ *= var5;
                this.velocityY -= 0.02;
                if (this.horizontalCollision && this.doesNotCollide(this.velocityX, this.velocityY + 0.6F - this.y + var3, this.velocityZ)) {
                    this.velocityY = 0.3F;
                }
            }
        }

        this.field_6748 = this.field_6749;
        double var11 = this.x - this.prevX;
        double var13 = this.z - this.prevZ;
        float var16 = MathHelper.sqrt(var11 * var11 + var13 * var13) * 4.0F;
        if (var16 > 1.0F) {
            var16 = 1.0F;
        }

        this.field_6749 = this.field_6749 + (var16 - this.field_6749) * 0.4F;
        this.field_6750 = this.field_6750 + this.field_6749;
    }

    public float getMovementSpeed() {
        return this.movementSpeed;
    }

    public void setMovementSpeed(float var1) {
        this.movementSpeed = var1;
    }

    public boolean tryAttack(Entity var1) {
        this.method_6150(var1);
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
                if (this.field_6771 <= 0) {
                    this.field_6771 = 20 * (30 - var1);
                }

                this.field_6771--;
                if (this.field_6771 <= 0) {
                    this.setStuckArrows(var1 - 1);
                }
            }

            for (int var2 = 0; var2 < 5; var2++) {
                ItemStack var3 = this.equippedItems[var2];
                ItemStack var4 = this.getMainSlot(var2);
                if (!ItemStack.equalsAll(var4, var3)) {
                    ((ServerWorld)this.world)
                        .getEntityTracker()
                        .sendToOtherTrackingEntities(this, new EntityEquipmentUpdateS2CPacket(this.getEntityId(), var2, var4));
                    if (var3 != null) {
                        this.attributeContainer.removeAll(var3.getAttributes());
                    }

                    if (var4 != null) {
                        this.attributeContainer.replaceAll(var4.getAttributes());
                    }

                    this.equippedItems[var2] = var4 == null ? null : var4.copy();
                }
            }

            if (this.ticksAlive % 20 == 0) {
                this.getDamageTracker().update();
            }
        }

        this.tickMovement();
        double var9 = this.x - this.prevX;
        double var10 = this.z - this.prevZ;
        float var5 = (float)(var9 * var9 + var10 * var10);
        float var6 = this.bodyYaw;
        float var7 = 0.0F;
        this.prevStepBobbingAmount = this.stepBobbingAmount;
        float var8 = 0.0F;
        if (var5 > 0.0025000002F) {
            var8 = 1.0F;
            var7 = (float)Math.sqrt(var5) * 3.0F;
            var6 = (float)MathHelper.atan2(var10, var9) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.handSwingProgress > 0.0F) {
            var6 = this.yaw;
        }

        if (!this.onGround) {
            var8 = 0.0F;
        }

        this.stepBobbingAmount = this.stepBobbingAmount + (var8 - this.stepBobbingAmount) * 0.3F;
        this.world.profiler.push("headTurn");
        var7 = this.turnHead(var6, var7);
        this.world.profiler.pop();
        this.world.profiler.push("rangeChecks");

        while (this.yaw - this.prevYaw < -180.0F) {
            this.prevYaw -= 360.0F;
        }

        while (this.yaw - this.prevYaw >= 180.0F) {
            this.prevYaw += 360.0F;
        }

        while (this.bodyYaw - this.prevBodyYaw < -180.0F) {
            this.prevBodyYaw -= 360.0F;
        }

        while (this.bodyYaw - this.prevBodyYaw >= 180.0F) {
            this.prevBodyYaw += 360.0F;
        }

        while (this.pitch - this.prevPitch < -180.0F) {
            this.prevPitch -= 360.0F;
        }

        while (this.pitch - this.prevPitch >= 180.0F) {
            this.prevPitch += 360.0F;
        }

        while (this.headYaw - this.prevHeadYaw < -180.0F) {
            this.prevHeadYaw -= 360.0F;
        }

        while (this.headYaw - this.prevHeadYaw >= 180.0F) {
            this.prevHeadYaw += 360.0F;
        }

        this.world.profiler.pop();
        this.distanceTraveled += var7;
    }

    protected float turnHead(float var1, float var2) {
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

    public void tickMovement() {
        if (this.jumpingCooldown > 0) {
            this.jumpingCooldown--;
        }

        if (this.bodyTrackingIncrements > 0) {
            double var1 = this.x + (this.serverX - this.x) / this.bodyTrackingIncrements;
            double var3 = this.y + (this.serverY - this.y) / this.bodyTrackingIncrements;
            double var5 = this.z + (this.serverZ - this.z) / this.bodyTrackingIncrements;
            double var7 = MathHelper.wrapDegrees(this.serverYaw - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.bodyTrackingIncrements);
            this.pitch = (float)(this.pitch + (this.serverPitch - this.pitch) / this.bodyTrackingIncrements);
            this.bodyTrackingIncrements--;
            this.updatePosition(var1, var3, var5);
            this.setRotation(this.yaw, this.pitch);
        } else if (!this.canMoveVoluntarily()) {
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
            this.jumping = false;
            this.sidewaysSpeed = 0.0F;
            this.forwardSpeed = 0.0F;
            this.field_6782 = 0.0F;
        } else if (this.canMoveVoluntarily()) {
            this.world.profiler.push("newAi");
            this.tickNewAi();
            this.world.profiler.pop();
        }

        this.world.profiler.pop();
        this.world.profiler.push("jump");
        if (this.jumping) {
            if (this.isTouchingWater()) {
                this.method_2634();
            } else if (this.isTouchingLava()) {
                this.method_10979();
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
        this.field_6782 *= 0.9F;
        this.travel(this.sidewaysSpeed, this.forwardSpeed);
        this.world.profiler.pop();
        this.world.profiler.push("push");
        if (!this.world.isClient) {
            this.tickCramming();
        }

        this.world.profiler.pop();
    }

    protected void tickNewAi() {
    }

    protected void tickCramming() {
        List var1 = this.world
            .getEntitiesIn(this, this.getBoundingBox().expand(0.2F, 0.0, 0.2F), Predicates.and(EntityPredicate.EXCEPT_SPECTATOR, new class_4984(this)));
        if (!var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                this.pushAway(var3);
            }
        }
    }

    protected void pushAway(Entity var1) {
        var1.pushAwayFrom(this);
    }

    @Override
    public void startRiding(Entity var1) {
        if (this.vehicle != null && var1 == null) {
            if (!this.world.isClient) {
                this.method_6152(this.vehicle);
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
    public void tickRiding() {
        super.tickRiding();
        this.prevStepBobbingAmount = this.stepBobbingAmount;
        this.stepBobbingAmount = 0.0F;
        this.fallDistance = 0.0F;
    }

    public void setJumping(boolean var1) {
        this.jumping = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        this.serverX = var1;
        this.serverY = var3;
        this.serverZ = var5;
        this.serverYaw = var7;
        this.serverPitch = var8;
        this.bodyTrackingIncrements = var9;
    }

    public void sendPickup(Entity var1, int var2) {
        if (!var1.removed && !this.world.isClient) {
            EntityTracker var3 = ((ServerWorld)this.world).getEntityTracker();
            if (var1 instanceof ItemEntity) {
                var3.sendToOtherTrackingEntities(var1, new ChunkRenderDistanceCenterS2CPacket(var1.getEntityId(), this.getEntityId()));
            }

            if (var1 instanceof AbstractArrowEntity) {
                var3.sendToOtherTrackingEntities(var1, new ChunkRenderDistanceCenterS2CPacket(var1.getEntityId(), this.getEntityId()));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendToOtherTrackingEntities(var1, new ChunkRenderDistanceCenterS2CPacket(var1.getEntityId(), this.getEntityId()));
            }
        }
    }

    public boolean canSee(Entity var1) {
        return this.world.rayTrace(new Vec3d(this.x, this.y + this.getEyeHeight(), this.z), new Vec3d(var1.x, var1.y + var1.getEyeHeight(), var1.z)) == null;
    }

    @Override
    public Vec3d getRotation() {
        return this.getRotationVector(1.0F);
    }

    @Override
    public Vec3d getRotationVector(float var1) {
        if (var1 == 1.0F) {
            return this.getRotationVector(this.pitch, this.headYaw);
        }

        float var2 = this.prevPitch + (this.pitch - this.prevPitch) * var1;
        float var3 = this.prevHeadYaw + (this.headYaw - this.prevHeadYaw) * var1;
        return this.getRotationVector(var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public float getHandSwingProgress(float var1) {
        float var2 = this.handSwingProgress - this.lastHandSwingProgress;
        if (var2 < 0.0F) {
            var2++;
        }

        return this.lastHandSwingProgress + var2 * var1;
    }

    public boolean canMoveVoluntarily() {
        return !this.world.isClient;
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
    protected void scheduleVelocityUpdate() {
        this.velocityModified = this.random.nextDouble() >= this.initializeAttribute(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).getValue();
    }

    @Override
    public float getHeadRotation() {
        return this.headYaw;
    }

    @Override
    public void setHeadYaw(float var1) {
        this.headYaw = var1;
    }

    @Override
    public void setYaw(float var1) {
        this.bodyYaw = var1;
    }

    public float getAbsorption() {
        return this.absorptionAmount;
    }

    public void setAbsorption(float var1) {
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        this.absorptionAmount = var1;
    }

    public AbstractTeam getScoreboardTeam() {
        return this.world.getScoreboard().getPlayerTeam(this.getUuid().toString());
    }

    public boolean isInSameTeam(LivingEntity var1) {
        return this.isInTeam(var1.getScoreboardTeam());
    }

    public boolean isInTeam(AbstractTeam var1) {
        return this.getScoreboardTeam() != null ? this.getScoreboardTeam().isEqual(var1) : false;
    }

    public void enterCombat() {
    }

    public void endCombat() {
    }

    protected void markEffectsDirty() {
        this.effectsChanged = true;
    }
}


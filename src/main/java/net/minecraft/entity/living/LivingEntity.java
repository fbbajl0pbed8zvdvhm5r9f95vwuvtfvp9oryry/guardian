package net.minecraft.entity.living;

import com.google.common.base.Predicate;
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
    private final Map<Integer, StatusEffectInstance> statusEffects = Maps.newHashMap();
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

    public LivingEntity(World world) {
        super(world);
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
    protected void checkFallDamage(double d, boolean bl, Block block, BlockPos blockPos) {
        if (!this.isInWater()) {
            this.checkWaterCollisions();
        }

        if (!this.world.isClient && this.fallDistance > 3.0F && bl) {
            BlockState blockState = this.world.getBlockState(blockPos);
            Block block2 = blockState.getBlock();
            float f = MathHelper.ceil(this.fallDistance - 3.0F);
            if (block2.getMaterial() != Material.AIR) {
                double e = Math.min(0.2F + f / 15.0F, 10.0F);
                if (e > 2.5) {
                    e = 2.5;
                }

                int i = (int)(150.0 * e);
                ((ServerWorld)this.world).addParticle(ParticleType.BLOCK_DUST, this.x, this.y, this.z, i, 0.0, 0.0, 0.0, 0.15F, Block.serialize(blockState));
            }
        }

        super.checkFallDamage(d, bl, block, blockPos);
    }

    public boolean canBreatheUnderwater() {
        return false;
    }

    @Override
    public void baseTick() {
        this.lastAttackAnimationProgress = this.attackAnimationProgress;
        super.baseTick();
        this.world.profiler.push("livingEntityBaseTick");
        boolean bl = this instanceof PlayerEntity;
        if (this.isAlive()) {
            if (this.isInWall()) {
                this.takeDamage(DamageSource.IN_WALL, 1.0F);
            } else if (bl && !this.world.getWorldBorder().contains(this.getShape())) {
                double d = this.world.getWorldBorder().getDistanceFrom(this) + this.world.getWorldBorder().getSafeZone();
                if (d < 0.0) {
                    this.takeDamage(DamageSource.IN_WALL, Math.max(1, MathHelper.floor(-d * this.world.getWorldBorder().getDamagePerBlock())));
                }
            }
        }

        if (this.isImmuneToFire() || this.world.isClient) {
            this.extinguish();
        }

        boolean bl2 = bl && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive()) {
            if (this.isSubmergedIn(Material.WATER)) {
                if (!this.canBreatheUnderwater() && !this.hasStatusEffect(StatusEffect.WATER_BREATHING.id) && !bl2) {
                    this.setBreath(this.updateBreathUnderwater(this.getBreath()));
                    if (this.getBreath() == -20) {
                        this.setBreath(0);

                        for (int i = 0; i < 8; i++) {
                            float f = this.random.nextFloat() - this.random.nextFloat();
                            float g = this.random.nextFloat() - this.random.nextFloat();
                            float h = this.random.nextFloat() - this.random.nextFloat();
                            this.world
                                .addParticle(ParticleType.WATER_BUBBLE, this.x + f, this.y + g, this.z + h, this.velocityX, this.velocityY, this.velocityZ);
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
                int i = this.getXpDrop(this.attackingPlayer);

                while (i > 0) {
                    int j = ExperienceOrbEntity.roundSize(i);
                    i -= j;
                    this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
                }
            }

            this.remove();

            for (int k = 0; k < 20; k++) {
                double d = this.random.nextGaussian() * 0.02;
                double e = this.random.nextGaussian() * 0.02;
                double f = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleType.EXPLOSION_NORMAL,
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        d,
                        e,
                        f
                    );
            }
        }
    }

    protected boolean isGrownUp() {
        return !this.isBaby();
    }

    protected int updateBreathUnderwater(int i) {
        int j = EnchantmentHelper.getRespirationLevel(this);
        return j > 0 && this.random.nextInt(j + 1) > 0 ? i : i - 1;
    }

    protected int getXpDrop(PlayerEntity playerEntity) {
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

    public void setAttacker(LivingEntity livingEntity) {
        this.attacker = livingEntity;
        this.lastAttackedTime = this.ticks;
    }

    public LivingEntity getLastAttackedMob() {
        return this.lastAttackedMob;
    }

    public int getLastAttackTime() {
        return this.lastAttackTime;
    }

    public void setLastAttackedMob(Entity entity) {
        if (entity instanceof LivingEntity) {
            this.lastAttackedMob = (LivingEntity)entity;
        } else {
            this.lastAttackedMob = null;
        }

        this.lastAttackTime = this.ticks;
    }

    public int getDespawnTimer() {
        return this.farFromPlayerTicks;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putFloat("HealF", this.getHealth());
        nbtCompound.putShort("Health", (short)Math.ceil(this.getHealth()));
        nbtCompound.putShort("HurtTime", (short)this.damagedTimer);
        nbtCompound.putInt("HurtByTimestamp", this.lastAttackedTime);
        nbtCompound.putShort("DeathTime", (short)this.deathTicks);
        nbtCompound.putFloat("AbsorptionAmount", this.getAbsorption());

        for (ItemStack itemStack : this.getEquipment()) {
            if (itemStack != null) {
                this.attributes.removeModifiers(itemStack.getAttributeModifiers());
            }
        }

        nbtCompound.put("Attributes", EntityAttributes.toNbt(this.getAttributes()));

        for (ItemStack itemStack2 : this.getEquipment()) {
            if (itemStack2 != null) {
                this.attributes.addModifiers(itemStack2.getAttributeModifiers());
            }
        }

        if (!this.statusEffects.isEmpty()) {
            NbtList nbtList = new NbtList();

            for (StatusEffectInstance statusEffectInstance : this.statusEffects.values()) {
                nbtList.addElement(statusEffectInstance.toNbt(new NbtCompound()));
            }

            nbtCompound.put("ActiveEffects", nbtList);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.setAbsorption(nbtCompound.getFloat("AbsorptionAmount"));
        if (nbtCompound.contains("Attributes", 9) && this.world != null && !this.world.isClient) {
            EntityAttributes.readNbt(this.getAttributes(), nbtCompound.getList("Attributes", 10));
        }

        if (nbtCompound.contains("ActiveEffects", 9)) {
            NbtList nbtList = nbtCompound.getList("ActiveEffects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound2);
                if (statusEffectInstance != null) {
                    this.statusEffects.put(statusEffectInstance.getId(), statusEffectInstance);
                }
            }
        }

        if (nbtCompound.contains("HealF", 99)) {
            this.setHealth(nbtCompound.getFloat("HealF"));
        } else {
            NbtElement nbtElement = nbtCompound.get("Health");
            if (nbtElement == null) {
                this.setHealth(this.getMaxHealth());
            } else if (nbtElement.getType() == 5) {
                this.setHealth(((NbtFloat)nbtElement).getFloat());
            } else if (nbtElement.getType() == 2) {
                this.setHealth(((NbtShort)nbtElement).getShort());
            }
        }

        this.damagedTimer = nbtCompound.getShort("HurtTime");
        this.deathTicks = nbtCompound.getShort("DeathTime");
        this.lastAttackedTime = nbtCompound.getInt("HurtByTimestamp");
    }

    protected void tickStatusEffects() {
        Iterator<Integer> iterator = this.statusEffects.keySet().iterator();

        while (iterator.hasNext()) {
            Integer integer = iterator.next();
            StatusEffectInstance statusEffectInstance = this.statusEffects.get(integer);
            if (!statusEffectInstance.tick(this)) {
                if (!this.world.isClient) {
                    iterator.remove();
                    this.onStatusEffectRemoved(statusEffectInstance);
                }
            } else if (statusEffectInstance.getDuration() % 600 == 0) {
                this.onStatusEffectUpgraded(statusEffectInstance, false);
            }
        }

        if (this.effectsChanged) {
            if (!this.world.isClient) {
                this.updateVisibility();
            }

            this.effectsChanged = false;
        }

        int i = this.syncedData.getInt(7);
        boolean bl = this.syncedData.getByte(8) > 0;
        if (i > 0) {
            boolean bl2 = false;
            if (!this.isInvisible()) {
                bl2 = this.random.nextBoolean();
            } else {
                bl2 = this.random.nextInt(15) == 0;
            }

            if (bl) {
                bl2 &= this.random.nextInt(5) == 0;
            }

            if (bl2 && i > 0) {
                double d = (i >> 16 & 0xFF) / 255.0;
                double e = (i >> 8 & 0xFF) / 255.0;
                double f = (i >> 0 & 0xFF) / 255.0;
                this.world
                    .addParticle(
                        bl ? ParticleType.SPELL_MOB_AMBIENT : ParticleType.SPELL_MOB,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        d,
                        e,
                        f
                    );
            }
        }
    }

    protected void updateVisibility() {
        if (this.statusEffects.isEmpty()) {
            this.clearEffectParticles();
            this.setInvisible(false);
        } else {
            int i = PotionHelper.getColor(this.statusEffects.values());
            this.syncedData.update(8, Byte.valueOf((byte)(PotionHelper.isAllAmbient(this.statusEffects.values()) ? 1 : 0)));
            this.syncedData.update(7, i);
            this.setInvisible(this.hasStatusEffect(StatusEffect.INVISIBILITY.id));
        }
    }

    protected void clearEffectParticles() {
        this.syncedData.update(8, (byte)0);
        this.syncedData.update(7, 0);
    }

    public void clearStatusEffects() {
        Iterator<Integer> iterator = this.statusEffects.keySet().iterator();

        while (iterator.hasNext()) {
            Integer integer = iterator.next();
            StatusEffectInstance statusEffectInstance = this.statusEffects.get(integer);
            if (!this.world.isClient) {
                iterator.remove();
                this.onStatusEffectRemoved(statusEffectInstance);
            }
        }
    }

    public Collection<StatusEffectInstance> getStatusEffects() {
        return this.statusEffects.values();
    }

    public boolean hasStatusEffect(int i) {
        return this.statusEffects.containsKey(i);
    }

    public boolean hasStatusEffect(StatusEffect statusEffect) {
        return this.statusEffects.containsKey(statusEffect.id);
    }

    public StatusEffectInstance getEffectInstance(StatusEffect statusEffect) {
        return this.statusEffects.get(statusEffect.id);
    }

    public void addStatusEffect(StatusEffectInstance statusEffectInstance) {
        if (this.canHaveStatusEffect(statusEffectInstance)) {
            if (this.statusEffects.containsKey(statusEffectInstance.getId())) {
                this.statusEffects.get(statusEffectInstance.getId()).combine(statusEffectInstance);
                this.onStatusEffectUpgraded(this.statusEffects.get(statusEffectInstance.getId()), true);
            } else {
                this.statusEffects.put(statusEffectInstance.getId(), statusEffectInstance);
                this.onStatusEffectApplied(statusEffectInstance);
            }
        }
    }

    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        if (this.getMobType() == MobType.UNDEAD) {
            int i = statusEffectInstance.getId();
            if (i == StatusEffect.REGENERATION.id || i == StatusEffect.POISON.id) {
                return false;
            }
        }

        return true;
    }

    public boolean isAffectedBySmite() {
        return this.getMobType() == MobType.UNDEAD;
    }

    @Environment(EnvType.CLIENT)
    public void removeEffect(int i) {
        this.statusEffects.remove(i);
    }

    public void removeStatusEffect(int i) {
        StatusEffectInstance statusEffectInstance = this.statusEffects.remove(i);
        if (statusEffectInstance != null) {
            this.onStatusEffectRemoved(statusEffectInstance);
        }
    }

    protected void onStatusEffectApplied(StatusEffectInstance statusEffectInstance) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.BY_ID[statusEffectInstance.getId()].addModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    protected void onStatusEffectUpgraded(StatusEffectInstance statusEffectInstance, boolean bl) {
        this.effectsChanged = true;
        if (bl && !this.world.isClient) {
            StatusEffect.BY_ID[statusEffectInstance.getId()].removeModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
            StatusEffect.BY_ID[statusEffectInstance.getId()].addModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    protected void onStatusEffectRemoved(StatusEffectInstance statusEffectInstance) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            StatusEffect.BY_ID[statusEffectInstance.getId()].removeModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    public void heal(float f) {
        float g = this.getHealth();
        if (g > 0.0F) {
            this.setHealth(g + f);
        }
    }

    public final float getHealth() {
        return this.syncedData.getFloat(6);
    }

    public void setHealth(float f) {
        this.syncedData.update(6, MathHelper.clamp(f, 0.0F, this.getMaxHealth()));
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.world.isClient) {
            return false;
        }

        this.farFromPlayerTicks = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (damageSource.isFire() && this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
            return false;
        }

        if ((damageSource == DamageSource.ANVIL || damageSource == DamageSource.FALLING_BLOCK) && this.getEquipment(4) != null) {
            this.getEquipment(4).takeDamageAndBreak((int)(f * 4.0F + this.random.nextFloat() * f * 2.0F), this);
            f *= 0.75F;
        }

        this.walkAnimationSpeed = 1.5F;
        boolean bl = true;
        if (this.invulnerableTimer > this.invulnerableTicks / 2.0F) {
            if (f <= this.lastDamageTaken) {
                return false;
            }

            this.applyDamage(damageSource, f - this.lastDamageTaken);
            this.lastDamageTaken = f;
            bl = false;
        } else {
            this.lastDamageTaken = f;
            this.invulnerableTimer = this.invulnerableTicks;
            this.applyDamage(damageSource, f);
            this.damagedTimer = this.damagedTime = 10;
        }

        this.damagedSwingDir = 0.0F;
        Entity entity = damageSource.getAttacker();
        if (entity != null) {
            if (entity instanceof LivingEntity) {
                this.setAttacker((LivingEntity)entity);
            }

            if (entity instanceof PlayerEntity) {
                this.playerHitTimer = 100;
                this.attackingPlayer = (PlayerEntity)entity;
            } else if (entity instanceof WolfEntity) {
                WolfEntity wolfEntity = (WolfEntity)entity;
                if (wolfEntity.isTamed()) {
                    this.playerHitTimer = 100;
                    this.attackingPlayer = null;
                }
            }
        }

        if (bl) {
            this.world.doEntityEvent(this, (byte)2);
            if (damageSource != DamageSource.DROWN) {
                this.markDamaged();
            }

            if (entity != null) {
                double d = entity.x - this.x;

                double e;
                for (e = entity.z - this.z; d * d + e * e < 1.0E-4; e = (Math.random() - Math.random()) * 0.01) {
                    d = (Math.random() - Math.random()) * 0.01;
                }

                this.damagedSwingDir = (float)(MathHelper.fastAtan2(e, d) * 180.0 / (float) Math.PI - this.yaw);
                this.applyKnockback(entity, f, d, e);
            } else {
                this.damagedSwingDir = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.getHealth() <= 0.0F) {
            String string = this.getDeathSound();
            if (bl && string != null) {
                this.playSound(string, this.getSoundVolume(), this.getSoundPitch());
            }

            this.die(damageSource);
        } else {
            String string2 = this.getHurtSound();
            if (bl && string2 != null) {
                this.playSound(string2, this.getSoundVolume(), this.getSoundPitch());
            }
        }

        return true;
    }

    public void onBrokenItem(ItemStack itemStack) {
        this.playSound("random.break", 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);

        for (int i = 0; i < 5; i++) {
            Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            vec3d = vec3d.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            vec3d = vec3d.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            double d = -this.random.nextFloat() * 0.6 - 0.3;
            Vec3d vec3d2 = new Vec3d((this.random.nextFloat() - 0.5) * 0.3, d, 0.6);
            vec3d2 = vec3d2.rotateX(-this.pitch * (float) Math.PI / 180.0F);
            vec3d2 = vec3d2.rotateY(-this.yaw * (float) Math.PI / 180.0F);
            vec3d2 = vec3d2.add(this.x, this.y + this.getEyeHeight(), this.z);
            this.world.addParticle(ParticleType.ITEM_CRACK, vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y + 0.05, vec3d.z, Item.getId(itemStack.getItem()));
        }
    }

    public void die(DamageSource damageSource) {
        Entity entity = damageSource.getAttacker();
        LivingEntity livingEntity = this.getLastAttacker();
        if (this.score >= 0 && livingEntity != null) {
            livingEntity.takeKillScore(this, this.score);
        }

        if (entity != null) {
            entity.onKill(this);
        }

        this.dead = true;
        this.getDamageTracker().resetStatus();
        if (!this.world.isClient) {
            int i = 0;
            if (entity instanceof PlayerEntity) {
                i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
            }

            if (this.isGrownUp() && this.world.getGameRules().getBoolean("doMobLoot")) {
                this.dropItems(this.playerHitTimer > 0, i);
                this.dropEquipment(this.playerHitTimer > 0, i);
                if (this.playerHitTimer > 0 && this.random.nextFloat() < 0.025F + i * 0.01F) {
                    this.dropRareItem();
                }
            }
        }

        this.world.doEntityEvent(this, (byte)3);
    }

    protected void dropEquipment(boolean bl, int i) {
    }

    public void applyKnockback(Entity entity, float f, double d, double e) {
        if (!(this.random.nextDouble() < this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).get())) {
            this.velocityDirty = true;
            float g = MathHelper.sqrt(d * d + e * e);
            float h = 0.4F;
            this.velocityX /= 2.0;
            this.velocityY /= 2.0;
            this.velocityZ /= 2.0;
            this.velocityX -= d / g * h;
            this.velocityY += h;
            this.velocityZ -= e / g * h;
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

    protected void dropItems(boolean bl, int i) {
    }

    public boolean isClimbing() {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.getShape().minY);
        int k = MathHelper.floor(this.z);
        Block block = this.world.getBlockState(new BlockPos(i, j, k)).getBlock();
        return (block == Blocks.LADDER || block == Blocks.VINE) && (!(this instanceof PlayerEntity) || !((PlayerEntity)this).isSpectator());
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.getHealth() > 0.0F;
    }

    @Override
    public void takeFallDamage(float f, float g) {
        super.takeFallDamage(f, g);
        StatusEffectInstance statusEffectInstance = this.getEffectInstance(StatusEffect.JUMP_BOOST);
        float h = statusEffectInstance != null ? statusEffectInstance.getAmplifier() + 1 : 0.0F;
        int i = MathHelper.ceil((f - 3.0F - h) * g);
        if (i > 0) {
            this.playSound(this.getFallSound(i), 1.0F, 1.0F);
            this.takeDamage(DamageSource.FALL, i);
            int j = MathHelper.floor(this.x);
            int k = MathHelper.floor(this.y - 0.2F);
            int l = MathHelper.floor(this.z);
            Block block = this.world.getBlockState(new BlockPos(j, k, l)).getBlock();
            if (block.getMaterial() != Material.AIR) {
                Block.Sounds sounds = block.sounds;
                this.playSound(sounds.getStepping(), sounds.getVolume() * 0.5F, sounds.getPitch() * 0.75F);
            }
        }
    }

    protected String getFallSound(int i) {
        return i > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.damagedTimer = this.damagedTime = 10;
        this.damagedSwingDir = 0.0F;
    }

    public int getArmorProtection() {
        int i = 0;

        for (ItemStack itemStack : this.getEquipment()) {
            if (itemStack != null && itemStack.getItem() instanceof ArmorItem) {
                int l = ((ArmorItem)itemStack.getItem()).protection;
                i += l;
            }
        }

        return i;
    }

    protected void damageArmor(float f) {
    }

    protected float getDamageAfterArmor(DamageSource damageSource, float f) {
        if (!damageSource.bypassesArmor()) {
            int i = 25 - this.getArmorProtection();
            float g = f * i;
            this.damageArmor(f);
            f = g / 25.0F;
        }

        return f;
    }

    protected float getDamageAfterEffectsAndEnchantments(DamageSource damageSource, float f) {
        if (damageSource.isUnblockable()) {
            return f;
        }

        if (this.hasStatusEffect(StatusEffect.RESISTANCE) && damageSource != DamageSource.OUT_OF_WORLD) {
            int i = (this.getEffectInstance(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5;
            int j = 25 - i;
            float g = f * j;
            f = g / 25.0F;
        }

        if (f <= 0.0F) {
            return 0.0F;
        }

        int k = EnchantmentHelper.modifyProtection(this.getEquipment(), damageSource);
        if (k > 20) {
            k = 20;
        }

        if (k > 0 && k <= 20) {
            int l = 25 - k;
            float h = f * l;
            f = h / 25.0F;
        }

        return f;
    }

    protected void applyDamage(DamageSource damageSource, float f) {
        if (!this.isInvulnerable(damageSource)) {
            f = this.getDamageAfterArmor(damageSource, f);
            f = this.getDamageAfterEffectsAndEnchantments(damageSource, f);
            float g = f;
            f = Math.max(f - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (g - f));
            if (f != 0.0F) {
                float h = this.getHealth();
                this.setHealth(h - f);
                this.getDamageTracker().recordDamage(damageSource, h, f);
                this.setAbsorption(this.getAbsorption() - f);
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

    public final void setStuckArrows(int i) {
        this.syncedData.update(9, (byte)i);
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
    public void doEvent(byte b) {
        if (b == 2) {
            this.walkAnimationSpeed = 1.5F;
            this.invulnerableTimer = this.invulnerableTicks;
            this.damagedTimer = this.damagedTime = 10;
            this.damagedSwingDir = 0.0F;
            String string = this.getHurtSound();
            if (string != null) {
                this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.takeDamage(DamageSource.GENERIC, 0.0F);
        } else if (b == 3) {
            String string2 = this.getDeathSound();
            if (string2 != null) {
                this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            this.setHealth(0.0F);
            this.die(DamageSource.GENERIC);
        } else {
            super.doEvent(b);
        }
    }

    @Override
    protected void voidTick() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, 4.0F);
    }

    protected void updateArmSwing() {
        int i = this.getArmSwingDuration();
        if (this.armSwinging) {
            this.armSwingingTicks++;
            if (this.armSwingingTicks >= i) {
                this.armSwingingTicks = 0;
                this.armSwinging = false;
            }
        } else {
            this.armSwingingTicks = 0;
        }

        this.attackAnimationProgress = (float)this.armSwingingTicks / i;
    }

    public EntityAttributeInstance getAttribute(EntityAttribute entityAttribute) {
        return this.getAttributes().get(entityAttribute);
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
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (entityAttributeInstance.getModifier(SPRINTING_SPEED_MODIFIER_ID) != null) {
            entityAttributeInstance.removeModifier(SPRINTING_SPEED_MODIFIER);
        }

        if (bl) {
            entityAttributeInstance.addModifier(SPRINTING_SPEED_MODIFIER);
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

    public void dismountRider(Entity entity) {
        double d = entity.x;
        double e = entity.getShape().minY + entity.height;
        double f = entity.z;
        int i = 1;

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k < i; k++) {
                if (j != 0 || k != 0) {
                    int l = (int)(this.x + j);
                    int m = (int)(this.z + k);
                    Box box = this.getShape().moved(j, 1.0, k);
                    if (this.world.getBlockCollisions(box).isEmpty()) {
                        if (World.hasSolidTop(this.world, new BlockPos(l, (int)this.y, m))) {
                            this.teleport(this.x + j, this.y + 1.0, this.z + k);
                            return;
                        }

                        if (World.hasSolidTop(this.world, new BlockPos(l, (int)this.y - 1, m))
                            || this.world.getBlockState(new BlockPos(l, (int)this.y - 1, m)).getBlock().getMaterial() == Material.WATER) {
                            d = this.x + j;
                            e = this.y + 1.0;
                            f = this.z + k;
                        }
                    }
                }
            }
        }

        this.teleport(d, e, f);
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
            float f = this.yaw * (float) (Math.PI / 180.0);
            this.velocityX = this.velocityX - MathHelper.sin(f) * 0.2F;
            this.velocityZ = this.velocityZ + MathHelper.cos(f) * 0.2F;
        }

        this.velocityDirty = true;
    }

    protected void jumpInWater() {
        this.velocityY += 0.04F;
    }

    protected void jumpInLava() {
        this.velocityY += 0.04F;
    }

    public void moveRelative(float f, float g) {
        if (this.isLocallyControlled()) {
            if (!this.isInWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                if (!this.isInLava() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                    float k = 0.91F;
                    if (this.onGround) {
                        k = this.world
                                .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                                .getBlock()
                                .slipperiness
                            * 0.91F;
                    }

                    float l = 0.16277136F / (k * k * k);
                    float m;
                    if (this.onGround) {
                        m = this.getSpeed() * l;
                    } else {
                        m = this.flyingSpeed;
                    }

                    this.updateVelocity(f, g, m);
                    k = 0.91F;
                    if (this.onGround) {
                        k = this.world
                                .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                                .getBlock()
                                .slipperiness
                            * 0.91F;
                    }

                    if (this.isClimbing()) {
                        float o = 0.15F;
                        this.velocityX = MathHelper.clamp(this.velocityX, -o, o);
                        this.velocityZ = MathHelper.clamp(this.velocityZ, -o, o);
                        this.fallDistance = 0.0F;
                        if (this.velocityY < -0.15) {
                            this.velocityY = -0.15;
                        }

                        boolean bl = this.isSneaking() && this instanceof PlayerEntity;
                        if (bl && this.velocityY < 0.0) {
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
                    this.velocityX *= k;
                    this.velocityZ *= k;
                } else {
                    double e = this.y;
                    this.updateVelocity(f, g, 0.02F);
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                    this.velocityX *= 0.5;
                    this.velocityY *= 0.5;
                    this.velocityZ *= 0.5;
                    this.velocityY -= 0.02;
                    if (this.collidingHorizontally && this.canMove(this.velocityX, this.velocityY + 0.6F - this.y + e, this.velocityZ)) {
                        this.velocityY = 0.3F;
                    }
                }
            } else {
                double d = this.y;
                float h = 0.8F;
                float i = 0.02F;
                float j = EnchantmentHelper.getDepthStriderLevel(this);
                if (j > 3.0F) {
                    j = 3.0F;
                }

                if (!this.onGround) {
                    j *= 0.5F;
                }

                if (j > 0.0F) {
                    h += (0.54600006F - h) * j / 3.0F;
                    i += (this.getSpeed() * 1.0F - i) * j / 3.0F;
                }

                this.updateVelocity(f, g, i);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= h;
                this.velocityY *= 0.8F;
                this.velocityZ *= h;
                this.velocityY -= 0.02;
                if (this.collidingHorizontally && this.canMove(this.velocityX, this.velocityY + 0.6F - this.y + d, this.velocityZ)) {
                    this.velocityY = 0.3F;
                }
            }
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double p = this.x - this.lastX;
        double q = this.z - this.lastZ;
        float r = MathHelper.sqrt(p * p + q * q) * 4.0F;
        if (r > 1.0F) {
            r = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (r - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float f) {
        this.speed = f;
    }

    public boolean tryDamage(Entity entity) {
        this.setLastAttackedMob(entity);
        return false;
    }

    public boolean isSleeping() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            int i = this.getStuckArrows();
            if (i > 0) {
                if (this.arrowDespawnTimer <= 0) {
                    this.arrowDespawnTimer = 20 * (30 - i);
                }

                this.arrowDespawnTimer--;
                if (this.arrowDespawnTimer <= 0) {
                    this.setStuckArrows(i - 1);
                }
            }

            for (int j = 0; j < 5; j++) {
                ItemStack itemStack = this.itemsInHands[j];
                ItemStack itemStack2 = this.getEquipment(j);
                if (!ItemStack.matches(itemStack2, itemStack)) {
                    ((ServerWorld)this.world).getEntityMap().sendPacket(this, new EntityEquipmentS2CPacket(this.getNetworkId(), j, itemStack2));
                    if (itemStack != null) {
                        this.attributes.removeModifiers(itemStack.getAttributeModifiers());
                    }

                    if (itemStack2 != null) {
                        this.attributes.addModifiers(itemStack2.getAttributeModifiers());
                    }

                    this.itemsInHands[j] = itemStack2 == null ? null : itemStack2.copy();
                }
            }

            if (this.ticks % 20 == 0) {
                this.getDamageTracker().resetStatus();
            }
        }

        this.mobTick();
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float f = (float)(d * d + e * e);
        float g = this.bodyYaw;
        float h = 0.0F;
        this.lastWalkProgress = this.walkProgress;
        float k = 0.0F;
        if (f > 0.0025000002F) {
            k = 1.0F;
            h = (float)Math.sqrt(f) * 3.0F;
            g = (float)MathHelper.fastAtan2(e, d) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.attackAnimationProgress > 0.0F) {
            g = this.yaw;
        }

        if (!this.onGround) {
            k = 0.0F;
        }

        this.walkProgress = this.walkProgress + (k - this.walkProgress) * 0.3F;
        this.world.profiler.push("headTurn");
        h = this.bodyMovement(g, h);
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
        this.totalWalkDistance += h;
    }

    protected float bodyMovement(float f, float g) {
        float h = MathHelper.wrapDegrees(f - this.bodyYaw);
        this.bodyYaw += h * 0.3F;
        float i = MathHelper.wrapDegrees(this.yaw - this.bodyYaw);
        boolean bl = i < -90.0F || i >= 90.0F;
        if (i < -75.0F) {
            i = -75.0F;
        }

        if (i >= 75.0F) {
            i = 75.0F;
        }

        this.bodyYaw = this.yaw - i;
        if (i * i > 2500.0F) {
            this.bodyYaw += i * 0.2F;
        }

        if (bl) {
            g *= -1.0F;
        }

        return g;
    }

    public void mobTick() {
        if (this.jumpingCooldown > 0) {
            this.jumpingCooldown--;
        }

        if (this.lerpSteps > 0) {
            double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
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
        List<Entity> list = this.world
            .getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F), Predicates.and(EntityFilter.NOT_SPECTATOR, new Predicate<Entity>() {
                public boolean apply(Entity entity) {
                    return entity.isPushable();
                }
            }));
        if (!list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                this.pushAway(entity);
            }
        }
    }

    protected void pushAway(Entity entity) {
        entity.push(this);
    }

    @Override
    public void startRiding(Entity entity) {
        if (this.vehicle != null && entity == null) {
            if (!this.world.isClient) {
                this.dismountRider(this.vehicle);
            }

            if (this.vehicle != null) {
                this.vehicle.rider = null;
            }

            this.vehicle = null;
        } else {
            super.startRiding(entity);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.lastWalkProgress = this.walkProgress;
        this.walkProgress = 0.0F;
        this.fallDistance = 0.0F;
    }

    public void setJumping(boolean bl) {
        this.jumping = bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
    }

    public void sendPickup(Entity entity, int i) {
        if (!entity.removed && !this.world.isClient) {
            EntityMap entityMap = ((ServerWorld)this.world).getEntityMap();
            if (entity instanceof ItemEntity) {
                entityMap.sendPacket(entity, new EntityPickupS2CPacket(entity.getNetworkId(), this.getNetworkId()));
            }

            if (entity instanceof ArrowEntity) {
                entityMap.sendPacket(entity, new EntityPickupS2CPacket(entity.getNetworkId(), this.getNetworkId()));
            }

            if (entity instanceof ExperienceOrbEntity) {
                entityMap.sendPacket(entity, new EntityPickupS2CPacket(entity.getNetworkId(), this.getNetworkId()));
            }
        }
    }

    public boolean canSee(Entity entity) {
        return this.world.rayTrace(new Vec3d(this.x, this.y + this.getEyeHeight(), this.z), new Vec3d(entity.x, entity.y + entity.getEyeHeight(), entity.z))
            == null;
    }

    @Override
    public Vec3d getLookVector() {
        return this.getRotationVec(1.0F);
    }

    @Override
    public Vec3d getRotationVec(float f) {
        if (f == 1.0F) {
            return this.getRotationVector(this.pitch, this.headYaw);
        }

        float g = this.lastPitch + (this.pitch - this.lastPitch) * f;
        float h = this.lastHeadYaw + (this.headYaw - this.lastHeadYaw) * f;
        return this.getRotationVector(g, h);
    }

    @Environment(EnvType.CLIENT)
    public float getAttackAnimationProgress(float f) {
        float g = this.attackAnimationProgress - this.lastAttackAnimationProgress;
        if (g < 0.0F) {
            g++;
        }

        return this.lastAttackAnimationProgress + g * f;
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
    public void setHeadYaw(float f) {
        this.headYaw = f;
    }

    @Override
    public void setBodyYaw(float f) {
        this.bodyYaw = f;
    }

    public float getAbsorption() {
        return this.absorption;
    }

    public void setAbsorption(float f) {
        if (f < 0.0F) {
            f = 0.0F;
        }

        this.absorption = f;
    }

    public AbstractTeam getScoreboardTeam() {
        return this.world.getScoreboard().getTeamOfMember(this.getUuid().toString());
    }

    public boolean isInSameTeam(LivingEntity livingEntity) {
        return this.isInTeam(livingEntity.getScoreboardTeam());
    }

    public boolean isInTeam(AbstractTeam abstractTeam) {
        return this.getScoreboardTeam() != null ? this.getScoreboardTeam().isAlliedTo(abstractTeam) : false;
    }

    public void enterCombat() {
    }

    public void endCombat() {
    }

    protected void markEffects() {
        this.effectsChanged = true;
    }
}


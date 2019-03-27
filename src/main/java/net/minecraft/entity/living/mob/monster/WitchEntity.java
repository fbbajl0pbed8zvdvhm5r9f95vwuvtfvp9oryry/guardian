package net.minecraft.entity.living.mob.monster;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_0920805;
import net.minecraft.unmapped.C_3095931;
import net.minecraft.unmapped.C_4147749;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_7147563;
import net.minecraft.unmapped.C_9864909;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class WitchEntity extends C_3095931 implements RangedAttackMob {
    private static final UUID DRINKING_SPEED_PENALTY_UUID = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
    private static final AttributeModifier DRINKING_SPEED_PENALTY = new AttributeModifier(
            DRINKING_SPEED_PENALTY_UUID, "Drinking speed penalty", -0.25, AttributeModifier.C_7000130.f_2317834
        )
        .setSerialized(false);
    private static final DataAttribute<Boolean> DRINKING = SyncedData.registerSerializer(WitchEntity.class, DataSerializers.BOOLEAN);
    private int drinkTimeLeft;
    private C_0920805<C_3095931> f_2913377;
    private C_4147749<PlayerEntity> f_0996659;

    public WitchEntity(EntityType<? extends WitchEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.f_2913377 = new C_0920805<>(
            this, C_3095931.class, true, livingEntity -> livingEntity != null && this.m_7319228() && livingEntity.getType() != EntityType.WITCH
        );
        this.f_0996659 = new C_4147749<>(this, PlayerEntity.class, 10, true, false, null);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new ProjectileAttackGoal(this, 1.0, 60, 10.0F));
        this.goalSelector.addGoal(2, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(3, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, C_3095931.class));
        this.targetSelector.addGoal(2, this.f_2913377);
        this.targetSelector.addGoal(3, this.f_0996659);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(DRINKING, false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_WITCH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITCH_DEATH;
    }

    public void setAgressive(boolean bl) {
        this.getSyncedData().set(DRINKING, bl);
    }

    public boolean isAgressive() {
        return this.getSyncedData().get(DRINKING);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(26.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public void mobTick() {
        if (!this.world.isClient && this.isAlive()) {
            this.f_2913377.m_3256150();
            if (this.f_2913377.m_3693028() <= 0) {
                this.f_0996659.m_1797359(true);
            } else {
                this.f_0996659.m_1797359(false);
            }

            if (this.isAgressive()) {
                if (this.drinkTimeLeft-- <= 0) {
                    this.setAgressive(false);
                    ItemStack itemStack = this.getItemInMainHand();
                    this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                    if (itemStack.getItem() == Items.POTION) {
                        List<StatusEffectInstance> list = PotionUtils.getPotionEffects(itemStack);
                        if (list != null) {
                            for (StatusEffectInstance statusEffectInstance : list) {
                                this.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
                            }
                        }
                    }

                    this.getAttribute(EntityAttributes.MOVEMENT_SPEED).removeModifier(DRINKING_SPEED_PENALTY);
                }
            } else {
                Potion potion = null;
                if (this.random.nextFloat() < 0.15F && this.isSubmergedIn(FluidTags.WATER) && !this.hasStatusEffect(StatusEffects.WATER_BREATHING)) {
                    potion = Potions.WATER_BREATHING;
                } else if (this.random.nextFloat() < 0.15F
                    && (this.isOnFire() || this.getLastDamageSource() != null && this.getLastDamageSource().isFire())
                    && !this.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
                    potion = Potions.FIRE_RESISTANCE;
                } else if (this.random.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
                    potion = Potions.HEALING;
                } else if (this.random.nextFloat() < 0.5F
                    && this.getAttackTarget() != null
                    && !this.hasStatusEffect(StatusEffects.SPEED)
                    && this.getAttackTarget().squaredDistanceTo(this) > 121.0) {
                    potion = Potions.SWIFTNESS;
                }

                if (potion != null) {
                    this.setEquipment(EquipmentSlot.MAIN_HAND, PotionUtils.setPotion(new ItemStack(Items.POTION), potion));
                    this.drinkTimeLeft = this.getItemInMainHand().getUseDuration();
                    this.setAgressive(true);
                    this.world
                        .playSound(
                            null, this.x, this.y, this.z, SoundEvents.ENTITY_WITCH_DRINK, this.getSoundCategory(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F
                        );
                    EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
                    entityAttributeInstance.removeModifier(DRINKING_SPEED_PENALTY);
                    entityAttributeInstance.addModifier(DRINKING_SPEED_PENALTY);
                }
            }

            if (this.random.nextFloat() < 7.5E-4F) {
                this.world.doEntityEvent(this, (byte)15);
            }
        }

        super.mobTick();
    }

    @Override
    public SoundEvent m_5837920() {
        return SoundEvents.f_7939901;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 15) {
            for (int i = 0; i < this.random.nextInt(35) + 10; i++) {
                this.world
                    .addParticle(
                        ParticleTypes.WITCH,
                        this.x + this.random.nextGaussian() * 0.13F,
                        this.getShape().maxY + 0.5 + this.random.nextGaussian() * 0.13F,
                        this.z + this.random.nextGaussian() * 0.13F,
                        0.0,
                        0.0,
                        0.0
                    );
            }
        } else {
            super.doEvent(b);
        }
    }

    @Override
    protected float getDamageAfterEffectsAndEnchantments(DamageSource damageSource, float f) {
        f = super.getDamageAfterEffectsAndEnchantments(damageSource, f);
        if (damageSource.getAttacker() == this) {
            f = 0.0F;
        }

        if (damageSource.getMagic()) {
            f = (float)(f * 0.15);
        }

        return f;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        if (!this.isAgressive()) {
            Vec3d vec3d = livingEntity.m_9899189();
            double d = livingEntity.x + vec3d.x - this.x;
            double e = livingEntity.y + livingEntity.getEyeHeight() - 1.1F - this.y;
            double g = livingEntity.z + vec3d.z - this.z;
            float h = MathHelper.sqrt(d * d + g * g);
            Potion potion = Potions.HARMING;
            if (livingEntity instanceof C_3095931) {
                if (livingEntity.getHealth() <= 4.0F) {
                    potion = Potions.HEALING;
                } else {
                    potion = Potions.REGENERATION;
                }

                this.setAttackTarget(null);
            } else if (h >= 8.0F && !livingEntity.hasStatusEffect(StatusEffects.SLOWNESS)) {
                potion = Potions.SLOWNESS;
            } else if (livingEntity.getHealth() >= 8.0F && !livingEntity.hasStatusEffect(StatusEffects.POISON)) {
                potion = Potions.POISON;
            } else if (h <= 3.0F && !livingEntity.hasStatusEffect(StatusEffects.WEAKNESS) && this.random.nextFloat() < 0.25F) {
                potion = Potions.WEAKNESS;
            }

            PotionEntity potionEntity = new PotionEntity(this.world, this);
            potionEntity.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion));
            potionEntity.pitch -= -20.0F;
            potionEntity.dispense(d, e + h * 0.2F, g, 0.75F, 8.0F);
            this.world
                .playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_WITCH_THROW, this.getSoundCategory(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
            this.world.addEntity(potionEntity);
        }
    }

    @Override
    protected float m_3397386(C_7147563 c_7147563, C_9864909 c_9864909) {
        return 1.62F;
    }

    @Override
    public void m_9948230(int i, boolean bl) {
    }

    @Override
    public boolean m_2709692() {
        return false;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (c_6558498 == C_6558498.f_4203633) {
            this.m_7608998(false);
        }

        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }
}


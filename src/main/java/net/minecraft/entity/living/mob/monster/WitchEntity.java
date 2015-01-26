package net.minecraft.entity.living.mob.monster;

import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WitchEntity extends MonsterEntity implements RangedAttackMob {
    private static final UUID DRINKING_SPEED_PENALTY_UUID = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
    private static final AttributeModifier DRINKING_SPEED_PENALTY = new AttributeModifier(DRINKING_SPEED_PENALTY_UUID, "Drinking speed penalty", -0.25, 0)
        .setSerialized(false);
    private static final Item[] LOOT = new Item[]{
        Items.GLOWSTONE_DUST, Items.SUGAR, Items.REDSTONE, Items.SPIDER_EYE, Items.GLASS_BOTTLE, Items.GUNPOWDER, Items.STICK, Items.STICK
    };
    private int drinkTimeLeft;

    public WitchEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new ProjectileAttackGoal(this, 1.0, 60, 10.0F));
        this.goalSelector.addGoal(2, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(3, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(21, (byte)0);
    }

    @Override
    protected String getAmbientSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    public void setAgressive(boolean bl) {
        this.getSyncedData().update(21, Byte.valueOf((byte)(bl ? 1 : 0)));
    }

    public boolean isAgressive() {
        return this.getSyncedData().getByte(21) == 1;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(26.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public void mobTick() {
        if (!this.world.isClient) {
            if (this.isAgressive()) {
                if (this.drinkTimeLeft-- <= 0) {
                    this.setAgressive(false);
                    ItemStack itemStack = this.getDisplayItemInHand();
                    this.setEquipment(0, null);
                    if (itemStack != null && itemStack.getItem() == Items.POTION) {
                        List<StatusEffectInstance> list = Items.POTION.getPotionEffects(itemStack);
                        if (list != null) {
                            for (StatusEffectInstance statusEffectInstance : list) {
                                this.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
                            }
                        }
                    }

                    this.getAttribute(EntityAttributes.MOVEMENT_SPEED).removeModifier(DRINKING_SPEED_PENALTY);
                }
            } else {
                int i = -1;
                if (this.random.nextFloat() < 0.15F && this.isSubmergedIn(Material.WATER) && !this.hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                    i = 8237;
                } else if (this.random.nextFloat() < 0.15F && this.isOnFire() && !this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
                    i = 16307;
                } else if (this.random.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
                    i = 16341;
                } else if (this.random.nextFloat() < 0.25F
                    && this.getAttackTarget() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.getAttackTarget().squaredDistanceTo(this) > 121.0) {
                    i = 16274;
                } else if (this.random.nextFloat() < 0.25F
                    && this.getAttackTarget() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.getAttackTarget().squaredDistanceTo(this) > 121.0) {
                    i = 16274;
                }

                if (i > -1) {
                    this.setEquipment(0, new ItemStack(Items.POTION, 1, i));
                    this.drinkTimeLeft = this.getDisplayItemInHand().getUseDuration();
                    this.setAgressive(true);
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

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 15) {
            for (int i = 0; i < this.random.nextInt(35) + 10; i++) {
                this.world
                    .addParticle(
                        ParticleType.SPELL_WITCH,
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
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(3) + 1;

        for (int k = 0; k < j; k++) {
            int l = this.random.nextInt(3);
            Item item = LOOT[this.random.nextInt(LOOT.length)];
            if (i > 0) {
                l += this.random.nextInt(i + 1);
            }

            for (int m = 0; m < l; m++) {
                this.dropItem(item, 1);
            }
        }
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        if (!this.isAgressive()) {
            PotionEntity potionEntity = new PotionEntity(this.world, this, 32732);
            double d = livingEntity.y + livingEntity.getEyeHeight() - 1.1F;
            potionEntity.pitch -= -20.0F;
            double e = livingEntity.x + livingEntity.velocityX - this.x;
            double g = d - this.y;
            double h = livingEntity.z + livingEntity.velocityZ - this.z;
            float i = MathHelper.sqrt(e * e + h * h);
            if (i >= 8.0F && !livingEntity.hasStatusEffect(StatusEffect.SLOWNESS)) {
                potionEntity.setPotionValue(32698);
            } else if (livingEntity.getHealth() >= 8.0F && !livingEntity.hasStatusEffect(StatusEffect.POISON)) {
                potionEntity.setPotionValue(32660);
            } else if (i <= 3.0F && !livingEntity.hasStatusEffect(StatusEffect.WEAKNESS) && this.random.nextFloat() < 0.25F) {
                potionEntity.setPotionValue(32696);
            }

            potionEntity.dispense(e, g + i * 0.2F, h, 0.75F, 8.0F);
            this.world.addEntity(potionEntity);
        }
    }

    @Override
    public float getEyeHeight() {
        return 1.62F;
    }
}


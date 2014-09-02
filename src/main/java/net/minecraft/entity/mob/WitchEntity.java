package net.minecraft.entity.mob;

import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WitchEntity extends HostileEntity implements RangedAttackMob {
    private static final UUID DRINKING_SPEED_PENALTY_MODIFIER_ID = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
    private static final AttributeModifier field_6924 = new AttributeModifier(DRINKING_SPEED_PENALTY_MODIFIER_ID, "Drinking speed penalty", -0.25, 0)
        .setSerialized(false);
    private static final Item[] field_9127 = new Item[]{
        Items.GLOWSTONE_DUST, Items.SUGAR, Items.REDSTONE, Items.SPIDER_EYE, Items.GLASS_BOTTLE, Items.GUNPOWDER, Items.STICK, Items.STICK
    };
    private int drinkTimeLeft;

    public WitchEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 1.95F);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new ProjectileAttackGoal(this, 1.0, 60, 10.0F));
        this.goals.add(2, new WanderAroundGoal(this, 1.0));
        this.goals.add(2, this.field_22424);
        this.goals.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(3, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.getDataTracker().track(21, (byte)0);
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

    public void method_4556(boolean var1) {
        this.getDataTracker().setProperty(21, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean method_4557() {
        return this.getDataTracker().getByte(21) == 1;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(26.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override
    public void tickMovement() {
        if (!this.world.isClient) {
            if (this.method_4557()) {
                if (this.drinkTimeLeft-- <= 0) {
                    this.method_4556(false);
                    ItemStack var5 = this.getStackInHand();
                    this.setArmorSlot(0, null);
                    if (var5 != null && var5.getItem() == Items.POTION) {
                        List var6 = Items.POTION.getCustomPotionEffects(var5);
                        if (var6 != null) {
                            for (StatusEffectInstance var4 : var6) {
                                this.addStatusEffect(new StatusEffectInstance(var4));
                            }
                        }
                    }

                    this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).method_6193(field_6924);
                }
            } else {
                short var1 = -1;
                if (this.random.nextFloat() < 0.15F && this.isSubmergedIn(Material.WATER) && !this.hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                    var1 = 8237;
                } else if (this.random.nextFloat() < 0.15F && this.isOnFire() && !this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
                    var1 = 16307;
                } else if (this.random.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
                    var1 = 16341;
                } else if (this.random.nextFloat() < 0.25F
                    && this.getTarget() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.getTarget().squaredDistanceTo(this) > 121.0) {
                    var1 = 16274;
                } else if (this.random.nextFloat() < 0.25F
                    && this.getTarget() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.getTarget().squaredDistanceTo(this) > 121.0) {
                    var1 = 16274;
                }

                if (var1 > -1) {
                    this.setArmorSlot(0, new ItemStack(Items.POTION, 1, var1));
                    this.drinkTimeLeft = this.getStackInHand().getMaxUseTime();
                    this.method_4556(true);
                    EntityAttributeInstance var2 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
                    var2.method_6193(field_6924);
                    var2.addModifier(field_6924);
                }
            }

            if (this.random.nextFloat() < 7.5E-4F) {
                this.world.sendEntityStatus(this, (byte)15);
            }
        }

        super.tickMovement();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 15) {
            for (int var2 = 0; var2 < this.random.nextInt(35) + 10; var2++) {
                this.world
                    .addParticle(
                        ParticleType.WITCH_SPELL,
                        this.x + this.random.nextGaussian() * 0.13F,
                        this.getBoundingBox().maxY + 0.5 + this.random.nextGaussian() * 0.13F,
                        this.z + this.random.nextGaussian() * 0.13F,
                        0.0,
                        0.0,
                        0.0
                    );
            }
        } else {
            super.handleStatus(var1);
        }
    }

    @Override
    protected float applyEnchantmentsToDamage(DamageSource var1, float var2) {
        var2 = super.applyEnchantmentsToDamage(var1, var2);
        if (var1.getAttacker() == this) {
            var2 = 0.0F;
        }

        if (var1.getMagic()) {
            var2 = (float)(var2 * 0.15);
        }

        return var2;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            int var5 = this.random.nextInt(3);
            Item var6 = field_9127[this.random.nextInt(field_9127.length)];
            if (var2 > 0) {
                var5 += this.random.nextInt(var2 + 1);
            }

            for (int var7 = 0; var7 < var5; var7++) {
                this.dropItem(var6, 1);
            }
        }
    }

    @Override
    public void rangedAttack(LivingEntity var1, float var2) {
        if (!this.method_4557()) {
            PotionEntity var3 = new PotionEntity(this.world, this, 32732);
            double var4 = var1.y + var1.getEyeHeight() - 1.1F;
            var3.pitch -= -20.0F;
            double var6 = var1.x + var1.velocityX - this.x;
            double var8 = var4 - this.y;
            double var10 = var1.z + var1.velocityZ - this.z;
            float var12 = MathHelper.sqrt(var6 * var6 + var10 * var10);
            if (var12 >= 8.0F && !var1.hasStatusEffect(StatusEffect.SLOWNESS)) {
                var3.setPotionValue(32698);
            } else if (var1.getHealth() >= 8.0F && !var1.hasStatusEffect(StatusEffect.POISON)) {
                var3.setPotionValue(32660);
            } else if (var12 <= 3.0F && !var1.hasStatusEffect(StatusEffect.WEAKNESS) && this.random.nextFloat() < 0.25F) {
                var3.setPotionValue(32696);
            }

            var3.setVelocity(var6, var8 + var12 * 0.2F, var10, 0.75F, 8.0F);
            this.world.spawnEntity(var3);
        }
    }

    @Override
    public float getEyeHeight() {
        return 1.62F;
    }
}


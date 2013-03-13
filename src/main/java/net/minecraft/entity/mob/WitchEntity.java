package net.minecraft.entity.mob;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WitchEntity extends HostileEntity implements RangedAttackMob {
    private static final int[] field_5392 = new int[]{
        Item.GLOWSTONE.id, Item.SUGAR.id, Item.REDSTONE.id, Item.SPIDER_EYE.id, Item.GLASS_BOTTLE.id, Item.GUNPOWDER.id, Item.STICK.id, Item.STICK.id
    };
    private int drinkTimeLeft = 0;

    public WitchEntity(World var1) {
        super(var1);
        this.texture = "/mob/villager/witch.png";
        this.field_3352 = 0.25F;
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new ProjectileAttackGoal(this, this.field_3352, 60, 10.0F));
        this.goals.add(2, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(3, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.getDataTracker().track(21, (byte)0);
    }

    @Override
    protected String getAmbientSound() {
        return "mob.witch.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.witch.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.witch.death";
    }

    public void method_4556(boolean var1) {
        this.getDataTracker().setProperty(21, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean method_4557() {
        return this.getDataTracker().getByte(21) == 1;
    }

    @Override
    public int method_2599() {
        return 26;
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public void method_2651() {
        if (!this.world.isClient) {
            if (this.method_4557()) {
                if (this.drinkTimeLeft-- <= 0) {
                    this.method_4556(false);
                    ItemStack var5 = this.method_2640();
                    this.setArmorSlot(0, null);
                    if (var5 != null && var5.id == Item.POTION.id) {
                        List var2 = Item.POTION.getCustomPotionEffects(var5);
                        if (var2 != null) {
                            for (StatusEffectInstance var4 : var2) {
                                this.method_2654(new StatusEffectInstance(var4));
                            }
                        }
                    }
                }
            } else {
                short var1 = -1;
                if (this.random.nextFloat() < 0.15F && this.isOnFire() && !this.hasStatusEffect(StatusEffect.FIRE_RESISTANCE)) {
                    var1 = 16307;
                } else if (this.random.nextFloat() < 0.05F && this.health < this.method_2599()) {
                    var1 = 16341;
                } else if (this.random.nextFloat() < 0.25F
                    && this.method_2623() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.method_2623().squaredDistanceTo(this) > 121.0) {
                    var1 = 16274;
                } else if (this.random.nextFloat() < 0.25F
                    && this.method_2623() != null
                    && !this.hasStatusEffect(StatusEffect.SPEED)
                    && this.method_2623().squaredDistanceTo(this) > 121.0) {
                    var1 = 16274;
                }

                if (var1 > -1) {
                    this.setArmorSlot(0, new ItemStack(Item.POTION, 1, var1));
                    this.drinkTimeLeft = this.method_2640().getMaxUseTime();
                    this.method_4556(true);
                }
            }

            if (this.random.nextFloat() < 7.5E-4F) {
                this.world.sendEntityStatus(this, (byte)15);
            }
        }

        super.method_2651();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 15) {
            for (int var2 = 0; var2 < this.random.nextInt(35) + 10; var2++) {
                this.world
                    .spawnParticle(
                        "witchMagic",
                        this.x + this.random.nextGaussian() * 0.13F,
                        this.boundingBox.maxY + 0.5 + this.random.nextGaussian() * 0.13F,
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
    protected int method_2648(DamageSource var1, int var2) {
        var2 = super.method_2648(var1, var2);
        if (var1.getAttacker() == this) {
            var2 = 0;
        }

        if (var1.getMagic()) {
            var2 = (int)(var2 * 0.15);
        }

        return var2;
    }

    @Override
    public float getSpeed() {
        float var1 = super.getSpeed();
        if (this.method_4557()) {
            var1 *= 0.75F;
        }

        return var1;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            int var5 = this.random.nextInt(3);
            int var6 = field_5392[this.random.nextInt(field_5392.length)];
            if (var2 > 0) {
                var5 += this.random.nextInt(var2 + 1);
            }

            for (int var7 = 0; var7 < var5; var7++) {
                this.method_2526(var6, 1);
            }
        }
    }

    @Override
    public void method_4552(MobEntity var1, float var2) {
        if (!this.method_4557()) {
            PotionEntity var3 = new PotionEntity(this.world, this, 32732);
            var3.pitch -= -20.0F;
            double var4 = var1.x + var1.velocityX - this.x;
            double var6 = var1.y + var1.getEyeHeight() - 1.1F - this.y;
            double var8 = var1.z + var1.velocityZ - this.z;
            float var10 = MathHelper.sqrt(var4 * var4 + var8 * var8);
            if (var10 >= 8.0F && !var1.hasStatusEffect(StatusEffect.SLOWNESS)) {
                var3.setPotionValue(32698);
            } else if (var1.method_2600() >= 8 && !var1.hasStatusEffect(StatusEffect.POISON)) {
                var3.setPotionValue(32660);
            } else if (var10 <= 3.0F && !var1.hasStatusEffect(StatusEffect.WEAKNESS) && this.random.nextFloat() < 0.25F) {
                var3.setPotionValue(32696);
            }

            var3.setVelocity(var4, var6 + var10 * 0.2F, var8, 0.75F, 8.0F);
            this.world.spawnEntity(var3);
        }
    }
}


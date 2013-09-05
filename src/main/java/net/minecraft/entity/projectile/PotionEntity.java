package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class PotionEntity extends ThrownEntity {
    private ItemStack statusEffect;

    public PotionEntity(World var1) {
        super(var1);
    }

    public PotionEntity(World var1, LivingEntity var2, int var3) {
        this(var1, var2, new ItemStack(Items.POTION, 1, var3));
    }

    public PotionEntity(World var1, LivingEntity var2, ItemStack var3) {
        super(var1, var2);
        this.statusEffect = var3;
    }

    @Environment(EnvType.CLIENT)
    public PotionEntity(World var1, double var2, double var4, double var6, int var8) {
        this(var1, var2, var4, var6, new ItemStack(Items.POTION, 1, var8));
    }

    public PotionEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1, var2, var4, var6);
        this.statusEffect = var8;
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected float getPower() {
        return 0.5F;
    }

    @Override
    protected float getStartPitchOffset() {
        return -20.0F;
    }

    public void setPotionValue(int var1) {
        if (this.statusEffect == null) {
            this.statusEffect = new ItemStack(Items.POTION, 1, 0);
        }

        this.statusEffect.setDamage(var1);
    }

    public int getStatusEffect() {
        if (this.statusEffect == null) {
            this.statusEffect = new ItemStack(Items.POTION, 1, 0);
        }

        return this.statusEffect.getMetadata();
    }

    @Override
    protected void onCollision(HitResult var1) {
        if (!this.world.isMultiplayer) {
            List var2 = Items.POTION.getPotionEffects(this.statusEffect);
            if (var2 != null && !var2.isEmpty()) {
                Box var3 = this.shape.grown(4.0, 2.0, 4.0);
                List var4 = this.world.getEntitiesOfType(LivingEntity.class, var3);
                if (var4 != null && !var4.isEmpty()) {
                    for (LivingEntity var6 : var4) {
                        double var7 = this.squaredDistanceTo(var6);
                        if (var7 < 16.0) {
                            double var9 = 1.0 - Math.sqrt(var7) / 4.0;
                            if (var6 == var1.entity) {
                                var9 = 1.0;
                            }

                            for (StatusEffectInstance var12 : var2) {
                                int var13 = var12.getId();
                                if (StatusEffect.BY_ID[var13].isInstant()) {
                                    StatusEffect.BY_ID[var13].affectHealth(this.getThrower(), var6, var12.getAmplifier(), var9);
                                } else {
                                    int var14 = (int)(var9 * var12.getDuration() + 0.5);
                                    if (var14 > 20) {
                                        var6.addStatusEffect(new StatusEffectInstance(var13, var14, var12.getAmplifier()));
                                    }
                                }
                            }
                        }
                    }
                }
            }

            this.world.doEvent(2002, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), this.getStatusEffect());
            this.remove();
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("Potion", 10)) {
            this.statusEffect = ItemStack.fromNbt(var1.getCompound("Potion"));
        } else {
            this.setPotionValue(var1.getInt("potionValue"));
        }

        if (this.statusEffect == null) {
            this.remove();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        if (this.statusEffect != null) {
            var1.putCompound("Potion", this.statusEffect.writeNbt(new NbtCompound()));
        }
    }
}


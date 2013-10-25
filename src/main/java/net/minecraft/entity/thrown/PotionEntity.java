package net.minecraft.entity.thrown;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PotionEntity extends ThrowableEntity {
    private ItemStack stack;

    public PotionEntity(World var1) {
        super(var1);
    }

    public PotionEntity(World var1, LivingEntity var2, int var3) {
        this(var1, var2, new ItemStack(Items.POTION, 1, var3));
    }

    public PotionEntity(World var1, LivingEntity var2, ItemStack var3) {
        super(var1, var2);
        this.stack = var3;
    }

    @Environment(EnvType.CLIENT)
    public PotionEntity(World var1, double var2, double var4, double var6, int var8) {
        this(var1, var2, var4, var6, new ItemStack(Items.POTION, 1, var8));
    }

    public PotionEntity(World var1, double var2, double var4, double var6, ItemStack var8) {
        super(var1, var2, var4, var6);
        this.stack = var8;
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected float method_3234() {
        return 0.5F;
    }

    @Override
    protected float method_3235() {
        return -20.0F;
    }

    public void setPotionValue(int var1) {
        if (this.stack == null) {
            this.stack = new ItemStack(Items.POTION, 1, 0);
        }

        this.stack.setDamage(var1);
    }

    public int method_3237() {
        if (this.stack == null) {
            this.stack = new ItemStack(Items.POTION, 1, 0);
        }

        return this.stack.getData();
    }

    @Override
    protected void onCollision(BlockHitResult var1) {
        if (!this.world.isClient) {
            List var2 = Items.POTION.getCustomPotionEffects(this.stack);
            if (var2 != null && !var2.isEmpty()) {
                Box var3 = this.boundingBox.expand(4.0, 2.0, 4.0);
                List var4 = this.world.getEntitiesInBox(LivingEntity.class, var3);
                if (var4 != null && !var4.isEmpty()) {
                    for (LivingEntity var6 : var4) {
                        double var7 = this.squaredDistanceTo(var6);
                        if (var7 < 16.0) {
                            double var9 = 1.0 - Math.sqrt(var7) / 4.0;
                            if (var6 == var1.entity) {
                                var9 = 1.0;
                            }

                            for (StatusEffectInstance var12 : var2) {
                                int var13 = var12.getEffectId();
                                if (StatusEffect.STATUS_EFFECTS[var13].isInstant()) {
                                    StatusEffect.STATUS_EFFECTS[var13].method_6088(this.getOwner(), var6, var12.getAmplifier(), var9);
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

            this.world.dispatchEvent(2002, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), this.method_3237());
            this.remove();
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("Potion", 10)) {
            this.stack = ItemStack.fromNbt(var1.getCompound("Potion"));
        } else {
            this.setPotionValue(var1.getInt("potionValue"));
        }

        if (this.stack == null) {
            this.remove();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.stack != null) {
            var1.put("Potion", this.stack.toNbt(new NbtCompound()));
        }
    }
}


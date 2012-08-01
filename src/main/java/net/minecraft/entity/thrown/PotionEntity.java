package net.minecraft.entity.thrown;

import java.util.List;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PotionEntity extends ThrowableEntity {
    private int field_4080;

    public PotionEntity(World var1) {
        super(var1);
    }

    public PotionEntity(World var1, MobEntity var2, int var3) {
        super(var1, var2);
        this.field_4080 = var3;
    }

    public PotionEntity(World var1, double var2, double var4, double var6, int var8) {
        super(var1, var2, var4, var6);
        this.field_4080 = var8;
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

    public int method_3237() {
        return this.field_4080;
    }

    @Override
    protected void onCollision(BlockHitResult var1) {
        if (!this.world.isClient) {
            List var2 = Item.POTION.getPotionEffects(this.field_4080);
            if (var2 != null && !var2.isEmpty()) {
                Box var3 = this.boundingBox.expand(4.0, 2.0, 4.0);
                List var4 = this.world.getEntitiesInBox(MobEntity.class, var3);
                if (var4 != null && !var4.isEmpty()) {
                    for (MobEntity var6 : var4) {
                        double var7 = this.squaredDistanceTo(var6);
                        if (var7 < 16.0) {
                            double var9 = 1.0 - Math.sqrt(var7) / 4.0;
                            if (var6 == var1.entity) {
                                var9 = 1.0;
                            }

                            for (StatusEffectInstance var12 : var2) {
                                int var13 = var12.getEffectId();
                                if (StatusEffect.STATUS_EFFECTS[var13].isInstant()) {
                                    StatusEffect.STATUS_EFFECTS[var13].method_2438(this.field_4073, var6, var12.getAmplifier(), var9);
                                } else {
                                    int var14 = (int)(var9 * var12.getDuration() + 0.5);
                                    if (var14 > 20) {
                                        var6.method_2654(new StatusEffectInstance(var13, var14, var12.getAmplifier()));
                                    }
                                }
                            }
                        }
                    }
                }
            }

            this.world.dispatchEvent(2002, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), this.field_4080);
            this.remove();
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.field_4080 = var1.getInt("potionValue");
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("potionValue", this.field_4080);
    }
}


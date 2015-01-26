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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class PotionEntity extends ThrownEntity {
    private ItemStack statusEffect;

    public PotionEntity(World world) {
        super(world);
    }

    public PotionEntity(World world, LivingEntity livingEntity, int i) {
        this(world, livingEntity, new ItemStack(Items.POTION, 1, i));
    }

    public PotionEntity(World world, LivingEntity livingEntity, ItemStack itemStack) {
        super(world, livingEntity);
        this.statusEffect = itemStack;
    }

    @Environment(EnvType.CLIENT)
    public PotionEntity(World world, double d, double e, double f, int i) {
        this(world, d, e, f, new ItemStack(Items.POTION, 1, i));
    }

    public PotionEntity(World world, double d, double e, double f, ItemStack itemStack) {
        super(world, d, e, f);
        this.statusEffect = itemStack;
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

    public void setPotionValue(int i) {
        if (this.statusEffect == null) {
            this.statusEffect = new ItemStack(Items.POTION, 1, 0);
        }

        this.statusEffect.setDamage(i);
    }

    public int getStatusEffect() {
        if (this.statusEffect == null) {
            this.statusEffect = new ItemStack(Items.POTION, 1, 0);
        }

        return this.statusEffect.getMetadata();
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            List<StatusEffectInstance> list = Items.POTION.getPotionEffects(this.statusEffect);
            if (list != null && !list.isEmpty()) {
                Box box = this.getShape().grown(4.0, 2.0, 4.0);
                List<LivingEntity> list2 = this.world.getEntitiesOfType(LivingEntity.class, box);
                if (!list2.isEmpty()) {
                    for (LivingEntity livingEntity : list2) {
                        double d = this.squaredDistanceTo(livingEntity);
                        if (d < 16.0) {
                            double e = 1.0 - Math.sqrt(d) / 4.0;
                            if (livingEntity == hitResult.entity) {
                                e = 1.0;
                            }

                            for (StatusEffectInstance statusEffectInstance : list) {
                                int i = statusEffectInstance.getId();
                                if (StatusEffect.BY_ID[i].isInstant()) {
                                    StatusEffect.BY_ID[i].affectHealth(this, this.getThrower(), livingEntity, statusEffectInstance.getAmplifier(), e);
                                } else {
                                    int j = (int)(e * statusEffectInstance.getDuration() + 0.5);
                                    if (j > 20) {
                                        livingEntity.addStatusEffect(new StatusEffectInstance(i, j, statusEffectInstance.getAmplifier()));
                                    }
                                }
                            }
                        }
                    }
                }
            }

            this.world.doEvent(2002, new BlockPos(this), this.getStatusEffect());
            this.remove();
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Potion", 10)) {
            this.statusEffect = ItemStack.fromNbt(nbtCompound.getCompound("Potion"));
        } else {
            this.setPotionValue(nbtCompound.getInt("potionValue"));
        }

        if (this.statusEffect == null) {
            this.remove();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.statusEffect != null) {
            nbtCompound.put("Potion", this.statusEffect.writeNbt(new NbtCompound()));
        }
    }
}


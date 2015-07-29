package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class PotionEntity extends ThrownEntity {
    private ItemStack statusEffect = PotionItem.setPotion(new ItemStack(Items.POTION), Potions.WATER);

    public PotionEntity(World world) {
        super(world);
    }

    public PotionEntity(World world, LivingEntity livingEntity, ItemStack itemStack) {
        super(world, livingEntity);
        this.statusEffect = itemStack;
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
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            Potion potion = PotionItem.getPotion(this.statusEffect);
            if (hitResult.type == HitResult.Type.BLOCK && potion == Potions.WATER) {
                BlockPos blockPos = hitResult.getPos().offset(hitResult.face);
                this.extinguishFire(blockPos);

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    this.extinguishFire(blockPos.offset(direction));
                }

                this.world.doEvent(2002, new BlockPos(this), Potion.getId(potion));
                this.remove();
            } else {
                List<StatusEffectInstance> list = potion.getEffects();
                if (!list.isEmpty()) {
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
                                    StatusEffect statusEffect = statusEffectInstance.getEffect();
                                    if (statusEffect.isInstant()) {
                                        statusEffect.affectHealth(this, this.getThrower(), livingEntity, statusEffectInstance.getAmplifier(), e);
                                    } else {
                                        int i = (int)(e * statusEffectInstance.getDuration() + 0.5);
                                        if (i > 20) {
                                            livingEntity.addStatusEffect(new StatusEffectInstance(statusEffect, i, statusEffectInstance.getAmplifier()));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                this.world.doEvent(2002, new BlockPos(this), Potion.getId(potion));
                this.remove();
            }
        }
    }

    private void extinguishFire(BlockPos blockPos) {
        if (this.world.getBlockState(blockPos).getBlock() == Blocks.FIRE) {
            this.world.setBlockState(blockPos, Blocks.FLOWING_WATER.defaultState().set(LiquidBlock.LEVEL, 7), 2);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.statusEffect = ItemStack.fromNbt(nbtCompound.getCompound("Potion"));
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

    public ItemStack getStatusEffect() {
        return this.statusEffect;
    }
}


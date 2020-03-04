package net.minecraft.world.entity.projectile;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

@EnvironmentInterfaces({@EnvironmentInterface(
    value = EnvType.CLIENT,
    itf = ItemSupplier.class
)})
public class ThrownPotion extends ThrowableItemProjectile implements ItemSupplier {
    public static final Predicate<LivingEntity> WATER_SENSITIVE = ThrownPotion::isWaterSensitiveEntity;

    public ThrownPotion(EntityType<? extends ThrownPotion> entityType, Level level) {
        super(entityType, level);
    }

    public ThrownPotion(Level level, LivingEntity livingEntity) {
        super(EntityType.POTION, livingEntity, level);
    }

    public ThrownPotion(Level level, double d, double e, double f) {
        super(EntityType.POTION, d, e, f, level);
    }

    protected Item getDefaultItem() {
        return Items.SPLASH_POTION;
    }

    protected float getGravity() {
        return 0.05F;
    }

    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        if (!this.level.isClientSide) {
            ItemStack itemStack = this.getItem();
            Potion potion = PotionUtils.getPotion(itemStack);
            List<MobEffectInstance> list = PotionUtils.getMobEffects(itemStack);
            boolean bl = potion == Potions.WATER && list.isEmpty();
            Direction direction = blockHitResult.getDirection();
            BlockPos blockPos = blockHitResult.getBlockPos();
            BlockPos blockPos2 = blockPos.relative(direction);
            if (bl) {
                this.dowseFire(blockPos2, direction);
                this.dowseFire(blockPos2.relative(direction.getOpposite()), direction);
                Iterator var9 = Direction.Plane.HORIZONTAL.iterator();

                while(var9.hasNext()) {
                    Direction direction2 = (Direction)var9.next();
                    this.dowseFire(blockPos2.relative(direction2), direction2);
                }
            }

        }
    }

    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level.isClientSide) {
            ItemStack itemStack = this.getItem();
            Potion potion = PotionUtils.getPotion(itemStack);
            List<MobEffectInstance> list = PotionUtils.getMobEffects(itemStack);
            boolean bl = potion == Potions.WATER && list.isEmpty();
            if (bl) {
                this.applyWater();
            } else if (!list.isEmpty()) {
                if (this.isLingering()) {
                    this.makeAreaOfEffectCloud(itemStack, potion);
                } else {
                    this.applySplash(list, hitResult.getType() == HitResult.Type.ENTITY ? ((EntityHitResult)hitResult).getEntity() : null);
                }
            }

            int i = potion.hasInstantEffects() ? 2007 : 2002;
            this.level.levelEvent(i, this.blockPosition(), PotionUtils.getColor(itemStack));
            this.remove();
        }
    }

    private void applyWater() {
        AABB aABB = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
        List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, aABB, WATER_SENSITIVE);
        if (!list.isEmpty()) {
            Iterator var3 = list.iterator();

            while(var3.hasNext()) {
                LivingEntity livingEntity = (LivingEntity)var3.next();
                double d = this.distanceToSqr(livingEntity);
                if (d < 16.0 && isWaterSensitiveEntity(livingEntity)) {
                    livingEntity.hurt(DamageSource.indirectMagic(livingEntity, this.getOwner()), 1.0F);
                }
            }
        }

    }

    private void applySplash(List<MobEffectInstance> list, @Nullable Entity entity) {
        AABB aABB = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
        List<LivingEntity> list2 = this.level.getEntitiesOfClass(LivingEntity.class, aABB);
        if (!list2.isEmpty()) {
            Iterator var5 = list2.iterator();

            while(true) {
                LivingEntity livingEntity;
                double d;
                do {
                    do {
                        if (!var5.hasNext()) {
                            return;
                        }

                        livingEntity = (LivingEntity)var5.next();
                    } while(!livingEntity.isAffectedByPotions());

                    d = this.distanceToSqr(livingEntity);
                } while(!(d < 16.0));

                double e = 1.0 - Math.sqrt(d) / 4.0;
                if (livingEntity == entity) {
                    e = 1.0;
                }

                Iterator var11 = list.iterator();

                while(var11.hasNext()) {
                    MobEffectInstance mobEffectInstance = (MobEffectInstance)var11.next();
                    MobEffect mobEffect = mobEffectInstance.getEffect();
                    if (mobEffect.isInstantenous()) {
                        mobEffect.applyInstantenousEffect(this, this.getOwner(), livingEntity, mobEffectInstance.getAmplifier(), e);
                    } else {
                        int i = (int)(e * (double)mobEffectInstance.getDuration() + 0.5);
                        if (i > 20) {
                            livingEntity.addEffect(new MobEffectInstance(mobEffect, i, mobEffectInstance.getAmplifier(), mobEffectInstance.isAmbient(), mobEffectInstance.isVisible()));
                        }
                    }
                }
            }
        }
    }

    private void makeAreaOfEffectCloud(ItemStack itemStack, Potion potion) {
        AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level, this.getX(), this.getY(), this.getZ());
        Entity entity = this.getOwner();
        if (entity instanceof LivingEntity) {
            areaEffectCloud.setOwner((LivingEntity)entity);
        }

        areaEffectCloud.setRadius(3.0F);
        areaEffectCloud.setRadiusOnUse(-0.5F);
        areaEffectCloud.setWaitTime(10);
        areaEffectCloud.setRadiusPerTick(-areaEffectCloud.getRadius() / (float)areaEffectCloud.getDuration());
        areaEffectCloud.setPotion(potion);
        Iterator var5 = PotionUtils.getCustomEffects(itemStack).iterator();

        while(var5.hasNext()) {
            MobEffectInstance mobEffectInstance = (MobEffectInstance)var5.next();
            areaEffectCloud.addEffect(new MobEffectInstance(mobEffectInstance));
        }

        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains("CustomPotionColor", 99)) {
            areaEffectCloud.setFixedColor(compoundTag.getInt("CustomPotionColor"));
        }

        this.level.addFreshEntity(areaEffectCloud);
    }

    private boolean isLingering() {
        return this.getItem().getItem() == Items.LINGERING_POTION;
    }

    private void dowseFire(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (blockState.is(BlockTags.FIRE)) {
            this.level.removeBlock(blockPos, false);
        } else if (block == Blocks.CAMPFIRE && (Boolean)blockState.getValue(CampfireBlock.LIT)) {
            this.level.levelEvent((Player)null, 1009, blockPos, 0);
            this.level.setBlockAndUpdate(blockPos, (BlockState)blockState.setValue(CampfireBlock.LIT, false));
        }

    }

    private static boolean isWaterSensitiveEntity(LivingEntity livingEntity) {
        return livingEntity instanceof EnderMan || livingEntity instanceof Blaze;
    }
}


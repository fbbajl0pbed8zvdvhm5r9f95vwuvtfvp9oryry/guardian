package net.minecraft.entity.projectile;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.unmapped.C_18206840;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public class PotionEntity extends ThrownEntity implements C_18206840 {
    private static final DataAttribute<ItemStack> ITEM = SyncedData.registerSerializer(PotionEntity.class, DataSerializers.ITEM_STACK);
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Predicate<LivingEntity> AFFECTED_BY_WATER = PotionEntity::isOnFire;

    public PotionEntity(EntityType<? extends PotionEntity> entityType, World world) {
        super(entityType, world);
    }

    public PotionEntity(World world, LivingEntity livingEntity) {
        super(EntityType.POTION, livingEntity, world);
    }

    public PotionEntity(World world, double d, double e, double f) {
        super(EntityType.POTION, d, e, f, world);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(ITEM, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.getSyncedData().get(ITEM);
        if (itemStack.getItem() != Items.SPLASH_POTION && itemStack.getItem() != Items.LINGERING_POTION) {
            if (this.world != null) {
                LOGGER.error("ThrownPotion entity {} has no item?!", this.getNetworkId());
            }

            return new ItemStack(Items.SPLASH_POTION);
        } else {
            return itemStack;
        }
    }

    public void setItem(ItemStack itemStack) {
        this.getSyncedData().set(ITEM, itemStack.copy());
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!this.world.isClient) {
            ItemStack itemStack = this.getStatusEffect();
            Potion potion = PotionUtils.getPotion(itemStack);
            List<StatusEffectInstance> list = PotionUtils.getPotionEffects(itemStack);
            boolean bl = potion == Potions.WATER && list.isEmpty();
            if (hitResult.getType() == HitResult.Type.BLOCK && bl) {
                BlockHitResult blockHitResult = (BlockHitResult)hitResult;
                Direction direction = blockHitResult.getFace();
                BlockPos blockPos = blockHitResult.getPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                if (blockState.getBlock() == Blocks.FIRE) {
                    blockPos = blockPos.offset(direction);
                }

                this.extinguishFire(blockPos, direction);

                for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                    this.extinguishFire(blockPos.offset(direction2), direction2);
                }
            }

            if (bl) {
                this.applyWater();
            } else if (!list.isEmpty()) {
                if (this.isLingering()) {
                    this.applyLingeringPotion(itemStack, potion);
                } else {
                    this.applySplashPotion(list, hitResult.getType() == HitResult.Type.ENTITY ? ((EntityHitResult)hitResult).getEntity() : null);
                }
            }

            int i = potion.hasInstantEffects() ? 2007 : 2002;
            this.world.doEvent(i, new BlockPos(this), PotionUtils.getColor(itemStack));
            this.remove();
        }
    }

    private void applyWater() {
        Box box = this.getShape().grown(4.0, 2.0, 4.0);
        List<LivingEntity> list = this.world.m_07436051(LivingEntity.class, box, AFFECTED_BY_WATER);
        if (!list.isEmpty()) {
            for (LivingEntity livingEntity : list) {
                double d = this.squaredDistanceTo(livingEntity);
                if (d < 16.0 && isOnFire(livingEntity)) {
                    livingEntity.takeDamage(DamageSource.DROWN, 1.0F);
                }
            }
        }
    }

    private void applySplashPotion(List<StatusEffectInstance> list, @Nullable Entity entity) {
        Box box = this.getShape().grown(4.0, 2.0, 4.0);
        List<LivingEntity> list2 = this.world.m_64906942(LivingEntity.class, box);
        if (!list2.isEmpty()) {
            for (LivingEntity livingEntity : list2) {
                if (livingEntity.isAffectedBySplashPotions()) {
                    double d = this.squaredDistanceTo(livingEntity);
                    if (d < 16.0) {
                        double e = 1.0 - Math.sqrt(d) / 4.0;
                        if (livingEntity == entity) {
                            e = 1.0;
                        }

                        for (StatusEffectInstance statusEffectInstance : list) {
                            StatusEffect statusEffect = statusEffectInstance.getEffect();
                            if (statusEffect.isInstant()) {
                                statusEffect.affectHealth(this, this.getThrower(), livingEntity, statusEffectInstance.getAmplifier(), e);
                            } else {
                                int i = (int)(e * statusEffectInstance.getDuration() + 0.5);
                                if (i > 20) {
                                    livingEntity.addStatusEffect(
                                        new StatusEffectInstance(
                                            statusEffect,
                                            i,
                                            statusEffectInstance.getAmplifier(),
                                            statusEffectInstance.isAmbient(),
                                            statusEffectInstance.hasParticles()
                                        )
                                    );
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void applyLingeringPotion(ItemStack itemStack, Potion potion) {
        AreaEffectCloudEntity areaEffectCloudEntity = new AreaEffectCloudEntity(this.world, this.x, this.y, this.z);
        areaEffectCloudEntity.setOwner(this.getThrower());
        areaEffectCloudEntity.setRadius(3.0F);
        areaEffectCloudEntity.setRadiusOnUse(-0.5F);
        areaEffectCloudEntity.setWaitTime(10);
        areaEffectCloudEntity.setRadiusPerTick(-areaEffectCloudEntity.getRadius() / areaEffectCloudEntity.getDuration());
        areaEffectCloudEntity.setPotion(potion);

        for (StatusEffectInstance statusEffectInstance : PotionUtils.getCustomPotionEffects(itemStack)) {
            areaEffectCloudEntity.addEffect(new StatusEffectInstance(statusEffectInstance));
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("CustomPotionColor", 99)) {
            areaEffectCloudEntity.setColor(nbtCompound.getInt("CustomPotionColor"));
        }

        this.world.addEntity(areaEffectCloudEntity);
    }

    private boolean isLingering() {
        return this.getStatusEffect().getItem() == Items.LINGERING_POTION;
    }

    private void extinguishFire(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.FIRE) {
            this.world.extinguishFire(null, blockPos.offset(direction), direction.getOpposite());
        } else if (block == Blocks.CAMPFIRE && blockState.get(CampfireBlock.LIT)) {
            this.world.doEvent(null, 1009, blockPos, 0);
            this.world.setBlockState(blockPos, blockState.set(CampfireBlock.LIT, false));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Potion"));
        if (itemStack.isEmpty()) {
            this.remove();
        } else {
            this.setItem(itemStack);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.getStatusEffect();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Potion", itemStack.writeNbt(new NbtCompound()));
        }
    }

    private static boolean isOnFire(LivingEntity livingEntity) {
        return livingEntity instanceof EndermanEntity || livingEntity instanceof BlazeEntity;
    }
}


package net.minecraft.entity.projectile;

import com.google.common.base.Optional;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PotionEntity extends ThrownEntity {
    private static final DataAttribute<Optional<ItemStack>> ITEM = SyncedData.registerSerializer(ItemEntity.class, DataSerializers.ITEM_STACK);
    private static final Logger LOGGER = LogManager.getLogger();

    public PotionEntity(World world) {
        super(world);
    }

    public PotionEntity(World world, LivingEntity livingEntity, ItemStack itemStack) {
        super(world, livingEntity);
        this.setItem(itemStack);
    }

    public PotionEntity(World world, double d, double e, double f, @Nullable ItemStack itemStack) {
        super(world, d, e, f);
        if (itemStack != null) {
            this.setItem(itemStack);
        }
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(ITEM, Optional.absent());
    }

    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.getSyncedData().get(ITEM).orNull();
        if (itemStack == null || itemStack.getItem() != Items.SPLASH_POTION && itemStack.getItem() != Items.LINGERING_POTION) {
            if (this.world != null) {
                LOGGER.error("ThrownPotion entity {} has no item?!", new Object[]{this.getNetworkId()});
            }

            return new ItemStack(Items.SPLASH_POTION);
        } else {
            return itemStack;
        }
    }

    public void setItem(@Nullable ItemStack itemStack) {
        this.getSyncedData().set(ITEM, Optional.fromNullable(itemStack));
        this.getSyncedData().markDirty(ITEM);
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
            if (hitResult.type == HitResult.Type.BLOCK && potion == Potions.WATER && list.isEmpty()) {
                BlockPos blockPos = hitResult.getPos().offset(hitResult.face);
                this.extinguishFire(blockPos);

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    this.extinguishFire(blockPos.offset(direction));
                }

                this.world.doEvent(2002, new BlockPos(this), Potion.getId(potion));
                this.remove();
            } else {
                if (!list.isEmpty()) {
                    if (this.isLingering()) {
                        AreaEffectCloudEntity areaEffectCloudEntity = new AreaEffectCloudEntity(this.world, this.x, this.y, this.z);
                        areaEffectCloudEntity.setOwner(this.getThrower());
                        areaEffectCloudEntity.setRadius(3.0F);
                        areaEffectCloudEntity.setRadiusOnUse(-0.5F);
                        areaEffectCloudEntity.setWaitTime(10);
                        areaEffectCloudEntity.setRadiusPerTick(-areaEffectCloudEntity.getRadius() / areaEffectCloudEntity.getDuration());
                        areaEffectCloudEntity.setPotion(potion);

                        for (StatusEffectInstance statusEffectInstance : PotionUtils.getCustomPotionEffects(itemStack)) {
                            areaEffectCloudEntity.addEffect(
                                new StatusEffectInstance(
                                    statusEffectInstance.getEffect(), statusEffectInstance.getDuration(), statusEffectInstance.getAmplifier()
                                )
                            );
                        }

                        this.world.addEntity(areaEffectCloudEntity);
                    } else {
                        Box box = this.getShape().grown(4.0, 2.0, 4.0);
                        List<LivingEntity> list2 = this.world.getEntitiesOfType(LivingEntity.class, box);
                        if (!list2.isEmpty()) {
                            for (LivingEntity livingEntity : list2) {
                                if (livingEntity.isAffectedBySplashPotions()) {
                                    double d = this.squaredDistanceTo(livingEntity);
                                    if (d < 16.0) {
                                        double e = 1.0 - Math.sqrt(d) / 4.0;
                                        if (livingEntity == hitResult.entity) {
                                            e = 1.0;
                                        }

                                        for (StatusEffectInstance statusEffectInstance2 : list) {
                                            StatusEffect statusEffect = statusEffectInstance2.getEffect();
                                            if (statusEffect.isInstant()) {
                                                statusEffect.affectHealth(this, this.getThrower(), livingEntity, statusEffectInstance2.getAmplifier(), e);
                                            } else {
                                                int i = (int)(e * statusEffectInstance2.getDuration() + 0.5);
                                                if (i > 20) {
                                                    livingEntity.addStatusEffect(
                                                        new StatusEffectInstance(statusEffect, i, statusEffectInstance2.getAmplifier())
                                                    );
                                                }
                                            }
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

    private boolean isLingering() {
        return this.getStatusEffect().getItem() == Items.LINGERING_POTION;
    }

    private void extinguishFire(BlockPos blockPos) {
        if (this.world.getBlockState(blockPos).getBlock() == Blocks.FIRE) {
            this.world.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ThrownEntity.registerSchema(dataFixerUpper, "ThrownPotion");
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("ThrownPotion", "Potion"));
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Potion"));
        if (itemStack == null) {
            this.remove();
        } else {
            this.setItem(itemStack);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.getStatusEffect();
        if (itemStack != null) {
            nbtCompound.put("Potion", itemStack.writeNbt(new NbtCompound()));
        }
    }
}


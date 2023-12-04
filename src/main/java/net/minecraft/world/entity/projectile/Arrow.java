package net.minecraft.world.entity.projectile;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

public class Arrow extends AbstractArrow {
    private static final int EXPOSED_POTION_DECAY_TIME = 600;
    private static final int NO_EFFECT_COLOR = -1;
    private static final EntityDataAccessor<Integer> ID_EFFECT_COLOR = SynchedEntityData.defineId(Arrow.class, EntityDataSerializers.INT);
    private static final byte EVENT_POTION_PUFF = 0;
    private static final ItemStack DEFAULT_ARROW_STACK = new ItemStack(Items.ARROW);
    private Potion potion = Potions.EMPTY;
    private final Set<MobEffectInstance> effects = Sets.newHashSet();
    private boolean fixedColor;

    public Arrow(EntityType<? extends Arrow> entityType, Level level) {
        super(entityType, level, DEFAULT_ARROW_STACK);
    }

    public Arrow(Level level, double x, double y, double z, ItemStack pickupItemStack) {
        super(EntityType.ARROW, x, y, z, level, pickupItemStack);
    }

    public Arrow(Level level, LivingEntity owner, ItemStack pickupItemStack) {
        super(EntityType.ARROW, owner, level, pickupItemStack);
    }

    public void setEffectsFromItem(ItemStack stack) {
        if (stack.is(Items.TIPPED_ARROW)) {
            this.potion = PotionUtils.getPotion(stack);
            Collection<MobEffectInstance> collection = PotionUtils.getCustomEffects(stack);
            if (!collection.isEmpty()) {
                for (MobEffectInstance mobEffectInstance : collection) {
                    this.effects.add(new MobEffectInstance(mobEffectInstance));
                }
            }

            int i = getCustomColor(stack);
            if (i == -1) {
                this.updateColor();
            } else {
                this.setFixedColor(i);
            }
        } else if (stack.is(Items.ARROW)) {
            this.potion = Potions.EMPTY;
            this.effects.clear();
            this.entityData.set(ID_EFFECT_COLOR, -1);
        }
    }

    public static int getCustomColor(ItemStack stack) {
        CompoundTag compoundTag = stack.getTag();
        return compoundTag != null && compoundTag.contains("CustomPotionColor", 99) ? compoundTag.getInt("CustomPotionColor") : -1;
    }

    private void updateColor() {
        this.fixedColor = false;
        if (this.potion == Potions.EMPTY && this.effects.isEmpty()) {
            this.entityData.set(ID_EFFECT_COLOR, -1);
        } else {
            this.entityData.set(ID_EFFECT_COLOR, PotionUtils.getColor(PotionUtils.getAllEffects(this.potion, this.effects)));
        }
    }

    public void addEffect(MobEffectInstance effectInstance) {
        this.effects.add(effectInstance);
        this.getEntityData().set(ID_EFFECT_COLOR, PotionUtils.getColor(PotionUtils.getAllEffects(this.potion, this.effects)));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ID_EFFECT_COLOR, -1);
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.inGround) {
                if (this.inGroundTime % 5 == 0) {
                    this.makeParticle(1);
                }
            } else {
                this.makeParticle(2);
            }
        } else if (this.inGround && this.inGroundTime != 0 && !this.effects.isEmpty() && this.inGroundTime >= 600) {
            this.level().broadcastEntityEvent(this, (byte)0);
            this.potion = Potions.EMPTY;
            this.effects.clear();
            this.entityData.set(ID_EFFECT_COLOR, -1);
        }
    }

    private void makeParticle(int particleAmount) {
        int i = this.getColor();
        if (i != -1 && particleAmount > 0) {
            double d = (i >> 16 & 0xFF) / 255.0;
            double e = (i >> 8 & 0xFF) / 255.0;
            double f = (i >> 0 & 0xFF) / 255.0;

            for (int j = 0; j < particleAmount; j++) {
                this.level().addParticle(ParticleTypes.ENTITY_EFFECT, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), d, e, f);
            }
        }
    }

    public int getColor() {
        return this.entityData.get(ID_EFFECT_COLOR);
    }

    private void setFixedColor(int fixedColor) {
        this.fixedColor = true;
        this.entityData.set(ID_EFFECT_COLOR, fixedColor);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.potion != Potions.EMPTY) {
            compound.putString("Potion", BuiltInRegistries.POTION.getKey(this.potion).toString());
        }

        if (this.fixedColor) {
            compound.putInt("Color", this.getColor());
        }

        if (!this.effects.isEmpty()) {
            ListTag listTag = new ListTag();

            for (MobEffectInstance mobEffectInstance : this.effects) {
                listTag.add(mobEffectInstance.save(new CompoundTag()));
            }

            compound.put("custom_potion_effects", listTag);
        }
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Potion", 8)) {
            this.potion = PotionUtils.getPotion(compound);
        }

        for (MobEffectInstance mobEffectInstance : PotionUtils.getCustomEffects(compound)) {
            this.addEffect(mobEffectInstance);
        }

        if (compound.contains("Color", 99)) {
            this.setFixedColor(compound.getInt("Color"));
        } else {
            this.updateColor();
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity living) {
        super.doPostHurtEffects(living);
        Entity entity = this.getEffectSource();

        for (MobEffectInstance mobEffectInstance : this.potion.getEffects()) {
            living.addEffect(
                new MobEffectInstance(
                    mobEffectInstance.getEffect(),
                    Math.max(mobEffectInstance.mapDuration(i -> i / 8), 1),
                    mobEffectInstance.getAmplifier(),
                    mobEffectInstance.isAmbient(),
                    mobEffectInstance.isVisible()
                ),
                entity
            );
        }

        if (!this.effects.isEmpty()) {
            for (MobEffectInstance mobEffectInstance2 : this.effects) {
                living.addEffect(mobEffectInstance2, entity);
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        ItemStack itemStack = super.getPickupItem();
        if (this.effects.isEmpty() && this.potion == Potions.EMPTY) {
            return itemStack;
        }

        PotionUtils.setPotion(itemStack, this.potion);
        PotionUtils.setCustomEffects(itemStack, this.effects);
        if (this.fixedColor) {
            itemStack.getOrCreateTag().putInt("CustomPotionColor", this.getColor());
        }

        return itemStack;
    }

    /**
     * Handles an entity event received from a {@link net.minecraft.network.protocol.game.ClientboundEntityEventPacket}.
     */
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 0) {
            int i = this.getColor();
            if (i != -1) {
                double d = (i >> 16 & 0xFF) / 255.0;
                double e = (i >> 8 & 0xFF) / 255.0;
                double f = (i >> 0 & 0xFF) / 255.0;

                for (int j = 0; j < 20; j++) {
                    this.level().addParticle(ParticleTypes.ENTITY_EFFECT, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), d, e, f);
                }
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
}


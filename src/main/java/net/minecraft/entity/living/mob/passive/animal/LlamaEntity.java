package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HorseBondWithPlayerGoal;
import net.minecraft.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.ItemTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class LlamaEntity extends ChestedHorseEntity implements RangedAttackMob {
    private static final DataAttribute<Integer> STRENGTH = SyncedData.registerSerializer(LlamaEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> SWAG = SyncedData.registerSerializer(LlamaEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> VARIANT = SyncedData.registerSerializer(LlamaEntity.class, DataSerializers.INTEGER);
    private boolean spit;
    @Nullable
    private LlamaEntity caravanHead;
    @Nullable
    private LlamaEntity caravanTail;

    public LlamaEntity(World world) {
        super(EntityType.LLAMA, world);
    }

    protected LlamaEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Environment(EnvType.CLIENT)
    public boolean isSwag() {
        return false;
    }

    private void setStrength(int i) {
        this.syncedData.set(STRENGTH, Math.max(1, Math.min(5, i)));
    }

    private void setRandomStrength() {
        int i = this.random.nextFloat() < 0.04F ? 5 : 3;
        this.setStrength(1 + this.random.nextInt(i));
    }

    public int getStrength() {
        return this.syncedData.get(STRENGTH);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Variant", this.getVariant());
        nbtCompound.putInt("Strength", this.getStrength());
        if (!this.inventory.getItem(1).isEmpty()) {
            nbtCompound.put("DecorItem", this.inventory.getItem(1).writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.setStrength(nbtCompound.getInt("Strength"));
        super.readCustomNbt(nbtCompound);
        this.setVariant(nbtCompound.getInt("Variant"));
        if (nbtCompound.contains("DecorItem", 10)) {
            this.inventory.setItem(1, ItemStack.fromNbt(nbtCompound.getCompound("DecorItem")));
        }

        this.updateSaddle();
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new HorseBondWithPlayerGoal(this, 1.2));
        this.goalSelector.addGoal(2, new LlamaFollowCaravanGoal(this, 2.1F));
        this.goalSelector.addGoal(3, new ProjectileAttackGoal(this, 1.25, 40, 20.0F));
        this.goalSelector.addGoal(3, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.addGoal(4, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.0));
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new LlamaEntity.LlamaRevengeGoal(this));
        this.targetSelector.addGoal(2, new LlamaEntity.LlamaAttackWolfGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(40.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(STRENGTH, 0);
        this.syncedData.register(SWAG, -1);
        this.syncedData.register(VARIANT, 0);
    }

    public int getVariant() {
        return MathHelper.clamp(this.syncedData.get(VARIANT), 0, 3);
    }

    public void setVariant(int i) {
        this.syncedData.set(VARIANT, i);
    }

    @Override
    protected int getInventorySize() {
        return this.hasChest() ? 2 + 3 * this.getInventoryColumns() : super.getInventorySize();
    }

    @Override
    public void updateRiderPositon(Entity entity) {
        if (this.hasPassenger(entity)) {
            float f = MathHelper.cos(this.bodyYaw * (float) (Math.PI / 180.0));
            float g = MathHelper.sin(this.bodyYaw * (float) (Math.PI / 180.0));
            float h = 0.3F;
            entity.setPosition(this.x + 0.3F * g, this.y + this.getMountHeight() + entity.getRideHeight(), this.z - 0.3F * f);
        }
    }

    @Override
    public double getMountHeight() {
        return this.m_94915055() * 0.67;
    }

    @Override
    public boolean canBeControlledByRider() {
        return false;
    }

    @Override
    protected boolean receiveFood(PlayerEntity playerEntity, ItemStack itemStack) {
        int i = 0;
        int j = 0;
        float f = 0.0F;
        boolean bl = false;
        Item item = itemStack.getItem();
        if (item == Items.WHEAT) {
            i = 10;
            j = 3;
            f = 2.0F;
        } else if (item == Blocks.HAY.asItem()) {
            i = 90;
            j = 6;
            f = 10.0F;
            if (this.isTame() && this.getBreedingAge() == 0 && this.canEat()) {
                bl = true;
                this.lovePlayer(playerEntity);
            }
        }

        if (this.getHealth() < this.getMaxHealth() && f > 0.0F) {
            this.heal(f);
            bl = true;
        }

        if (this.isBaby() && i > 0) {
            this.world
                .addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    this.y + 0.5 + this.random.nextFloat() * this.m_94915055(),
                    this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    0.0,
                    0.0,
                    0.0
                );
            if (!this.world.isClient) {
                this.growUp(i);
            }

            bl = true;
        }

        if (j > 0 && (bl || !this.isTame()) && this.getTemper() < this.getMaxTemper()) {
            bl = true;
            if (!this.world.isClient) {
                this.addTemper(j);
            }
        }

        if (bl && !this.isSilent()) {
            this.world
                .playSound(
                    null,
                    this.x,
                    this.y,
                    this.z,
                    SoundEvents.ENTITY_LLAMA_EAT,
                    this.getSoundCategory(),
                    1.0F,
                    1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
                );
        }

        return bl;
    }

    @Override
    protected boolean isDead() {
        return this.getHealth() <= 0.0F || this.isEatingHay();
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        this.setRandomStrength();
        int i;
        if (entityData instanceof LlamaEntity.Data) {
            i = ((LlamaEntity.Data)entityData).variant;
        } else {
            i = this.random.nextInt(4);
            entityData = new LlamaEntity.Data(i);
        }

        this.setVariant(i);
        return entityData;
    }

    @Override
    protected SoundEvent getAngrySound() {
        return SoundEvents.ENTITY_LLAMA_ANGRY;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_LLAMA_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_LLAMA_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_LLAMA_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_LLAMA_STEP, 0.15F, 1.0F);
    }

    @Override
    protected void getChestSound() {
        this.playSound(SoundEvents.ENTITY_LLAMA_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
    }

    @Override
    public void playAngrySound() {
        SoundEvent soundEvent = this.getAngrySound();
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public int getInventoryColumns() {
        return this.getStrength();
    }

    @Override
    public boolean hasArmorSlot() {
        return true;
    }

    @Override
    public boolean isHorseArmor(ItemStack itemStack) {
        Item item = itemStack.getItem();
        return ItemTags.CARPETS.contains(item);
    }

    @Override
    public boolean shouldAmbientStand() {
        return false;
    }

    @Override
    public void onInventoryChanged(Inventory inventory) {
        DyeColor dyeColor = this.getSwag();
        super.onInventoryChanged(inventory);
        DyeColor dyeColor2 = this.getSwag();
        if (this.ticks > 20 && dyeColor2 != null && dyeColor2 != dyeColor) {
            this.playSound(SoundEvents.ENTITY_LLAMA_SWAG, 0.5F, 1.0F);
        }
    }

    @Override
    protected void updateSaddle() {
        if (!this.world.isClient) {
            super.updateSaddle();
            this.setSwag(getColorFromCarpet(this.inventory.getItem(1)));
        }
    }

    private void setSwag(@Nullable DyeColor dyeColor) {
        this.syncedData.set(SWAG, dyeColor == null ? -1 : dyeColor.getId());
    }

    @Nullable
    private static DyeColor getColorFromCarpet(ItemStack itemStack) {
        Block block = Block.byItem(itemStack.getItem());
        return block instanceof CarpetBlock ? ((CarpetBlock)block).getColor() : null;
    }

    @Nullable
    public DyeColor getSwag() {
        int i = this.syncedData.get(SWAG);
        return i == -1 ? null : DyeColor.byId(i);
    }

    @Override
    public int getMaxTemper() {
        return 30;
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        return animalEntity != this && animalEntity instanceof LlamaEntity && this.canBreed() && ((LlamaEntity)animalEntity).canBreed();
    }

    public LlamaEntity makeChild(PassiveEntity passiveEntity) {
        LlamaEntity llamaEntity = this.m_06625725();
        this.setChildAttributes(passiveEntity, llamaEntity);
        LlamaEntity llamaEntity2 = (LlamaEntity)passiveEntity;
        int i = this.random.nextInt(Math.max(this.getStrength(), llamaEntity2.getStrength())) + 1;
        if (this.random.nextFloat() < 0.03F) {
            i++;
        }

        llamaEntity.setStrength(i);
        llamaEntity.setVariant(this.random.nextBoolean() ? this.getVariant() : llamaEntity2.getVariant());
        return llamaEntity;
    }

    protected LlamaEntity m_06625725() {
        return new LlamaEntity(this.world);
    }

    private void spit(LivingEntity livingEntity) {
        LlamaSpitEntity llamaSpitEntity = new LlamaSpitEntity(this.world, this);
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.m_94915055() / 3.0F - llamaSpitEntity.y;
        double f = livingEntity.z - this.z;
        float g = MathHelper.sqrt(d * d + f * f) * 0.2F;
        llamaSpitEntity.dispense(d, e + g, f, 1.5F, 10.0F);
        this.world
            .playSound(
                null,
                this.x,
                this.y,
                this.z,
                SoundEvents.ENTITY_LLAMA_SPIT,
                this.getSoundCategory(),
                1.0F,
                1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
            );
        this.world.addEntity(llamaSpitEntity);
        this.spit = true;
    }

    private void setSpit(boolean bl) {
        this.spit = bl;
    }

    @Override
    public void takeFallDamage(float f, float g) {
        int i = MathHelper.ceil((f * 0.5F - 3.0F) * g);
        if (i > 0) {
            if (f >= 6.0F) {
                this.takeDamage(DamageSource.FALL, i);
                if (this.hasPassengers()) {
                    for (Entity entity : this.getAllUniquePassengers()) {
                        entity.takeDamage(DamageSource.FALL, i);
                    }
                }
            }

            BlockState blockState = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z));
            if (!blockState.isAir() && !this.isSilent()) {
                BlockSounds blockSounds = blockState.m_40112543();
                this.world
                    .playSound(
                        null,
                        this.x,
                        this.y,
                        this.z,
                        blockSounds.getStepping(),
                        this.getSoundCategory(),
                        blockSounds.getVolume() * 0.5F,
                        blockSounds.getPitch() * 0.75F
                    );
            }
        }
    }

    public void leaveCaravan() {
        if (this.caravanHead != null) {
            this.caravanHead.caravanTail = null;
        }

        this.caravanHead = null;
    }

    public void joinCaravan(LlamaEntity llamaEntity) {
        this.caravanHead = llamaEntity;
        this.caravanHead.caravanTail = this;
    }

    public boolean hasCaravanTail() {
        return this.caravanTail != null;
    }

    public boolean isInCaravan() {
        return this.caravanHead != null;
    }

    @Nullable
    public LlamaEntity getCaravanHead() {
        return this.caravanHead;
    }

    @Override
    protected double getFollowLeashSpeed() {
        return 2.0;
    }

    @Override
    protected void walkToParent() {
        if (!this.isInCaravan() && this.isBaby()) {
            super.walkToParent();
        }
    }

    @Override
    public boolean eatsGrass() {
        return false;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        this.spit(livingEntity);
    }

    @Override
    public void setAggressive(boolean bl) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAggressive() {
        return false;
    }

    static class Data implements EntityData {
        public final int variant;

        private Data(int i) {
            this.variant = i;
        }
    }

    static class LlamaAttackWolfGoal extends ActiveTargetGoal<WolfEntity> {
        public LlamaAttackWolfGoal(LlamaEntity llamaEntity) {
            super(llamaEntity, WolfEntity.class, 16, false, true, null);
        }

        @Override
        public boolean canStart() {
            if (super.canStart() && this.target != null && !this.target.isTamed()) {
                return true;
            }

            this.mob.setAttackTarget(null);
            return false;
        }

        @Override
        protected double getFollowRange() {
            return super.getFollowRange() * 0.25;
        }
    }

    static class LlamaRevengeGoal extends RevengeGoal {
        public LlamaRevengeGoal(LlamaEntity llamaEntity) {
            super(llamaEntity);
        }

        @Override
        public boolean shouldContinue() {
            if (this.mob instanceof LlamaEntity) {
                LlamaEntity llamaEntity = (LlamaEntity)this.mob;
                if (llamaEntity.spit) {
                    llamaEntity.setSpit(false);
                    return false;
                }
            }

            return super.shouldContinue();
        }
    }
}


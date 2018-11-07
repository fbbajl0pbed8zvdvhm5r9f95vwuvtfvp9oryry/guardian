package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class C_45492595 extends AnimalEntity {
    private static final Ingredient f_03612139 = Ingredient.of(Items.COD, Items.SALMON);
    private static final DataAttribute<Boolean> f_35932319 = SyncedData.registerSerializer(C_45492595.class, DataSerializers.BOOLEAN);
    private C_45492595.C_16668629<PlayerEntity> f_14972039;
    private C_45492595.C_23165747 f_50415741;

    public C_45492595(World world) {
        super(EntityType.OCELOT, world);
        this.setSize(0.6F, 0.7F);
        this.m_96794775();
    }

    private boolean m_06964983() {
        return this.syncedData.get(f_35932319);
    }

    private void m_00502522(boolean bl) {
        this.syncedData.set(f_35932319, bl);
        this.m_96794775();
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Trusting", this.m_06964983());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_00502522(nbtCompound.getBoolean("Trusting"));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_35932319, false);
    }

    @Override
    protected void initGoals() {
        this.f_50415741 = new C_45492595.C_23165747(this, 0.6, f_03612139, true);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, this.f_50415741);
        this.goalSelector.addGoal(7, new PounceAtTargetGoal(this, 0.3F));
        this.goalSelector.addGoal(8, new AttackGoal(this));
        this.goalSelector.addGoal(9, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(10, new WaterAvoidingWanderAroundGoal(this, 0.8, 1.0000001E-5F));
        this.goalSelector.addGoal(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, ChickenEntity.class, false));
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, TurtleEntity.class, 10, false, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    @Override
    public void mobAiTick() {
        if (this.getMovementControl().isMoving()) {
            double d = this.getMovementControl().getSpeed();
            if (d == 0.6) {
                this.setSneaking(true);
                this.setSprinting(false);
            } else if (d == 1.33) {
                this.setSneaking(false);
                this.setSprinting(true);
            } else {
                this.setSneaking(false);
                this.setSprinting(false);
            }
        } else {
            this.setSneaking(false);
            this.setSprinting(false);
        }
    }

    @Override
    public boolean canDespawn() {
        return !this.m_06964983() && this.ticks > 2400;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_OCELOT_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 900;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_OCELOT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_OCELOT_DEATH;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return entity.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return this.isInvulnerable(damageSource) ? false : super.takeDamage(damageSource, f);
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.OCELOT;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if ((this.f_50415741 == null || this.f_50415741.isActive())
            && !this.m_06964983()
            && this.isBreedingItem(itemStack)
            && playerEntity.squaredDistanceTo(this) < 9.0) {
            this.eat(playerEntity, itemStack);
            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.m_00502522(true);
                    this.m_40612040(true);
                    this.world.doEntityEvent(this, (byte)41);
                } else {
                    this.m_40612040(false);
                    this.world.doEntityEvent(this, (byte)40);
                }
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 41) {
            this.m_40612040(true);
        } else if (b == 40) {
            this.m_40612040(false);
        } else {
            super.doEvent(b);
        }
    }

    private void m_40612040(boolean bl) {
        ParticleOptions particleOptions = ParticleTypes.HEART;
        if (!bl) {
            particleOptions = ParticleTypes.SMOKE;
        }

        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    d,
                    e,
                    f
                );
        }
    }

    protected void m_96794775() {
        if (this.f_14972039 == null) {
            this.f_14972039 = new C_45492595.C_16668629<>(this, PlayerEntity.class, 16.0F, 0.8, 1.33);
        }

        this.goalSelector.removeGoal(this.f_14972039);
        if (!this.m_06964983()) {
            this.goalSelector.addGoal(4, this.f_14972039);
        }
    }

    public C_45492595 m_63321196(PassiveEntity passiveEntity) {
        return new C_45492595(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return f_03612139.test(itemStack);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return this.random.nextInt(3) != 0;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        if (worldView.isUnobstructed(this, this.getShape()) && worldView.hasNoCollisions(this, this.getShape()) && !worldView.containsFluid(this.getShape())) {
            BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
            if (blockPos.getY() < worldView.getSeaLevel()) {
                return false;
            }

            BlockState blockState = worldView.getBlockState(blockPos.down());
            Block block = blockState.getBlock();
            if (block == Blocks.GRASS_BLOCK || blockState.is(BlockTags.LEAVES)) {
                return true;
            }
        }

        return false;
    }

    protected void m_65405204() {
        for (int i = 0; i < 2; i++) {
            C_45492595 c_45492595 = new C_45492595(this.world);
            c_45492595.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            c_45492595.setBreedingAge(-24000);
            this.world.addEntity(c_45492595);
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        if (worldAccess.getRandom().nextInt(7) == 0) {
            this.m_65405204();
        }

        return entityData;
    }

    static class C_16668629<T extends Entity> extends FleeEntityGoal<T> {
        private final C_45492595 f_73252515;

        public C_16668629(C_45492595 c_45492595, Class<T> class_, float f, double d, double e) {
            super(c_45492595, class_, f, d, e, EntityFilter.NOT_SPECTATOR);
            this.f_73252515 = c_45492595;
        }

        @Override
        public boolean canStart() {
            return !this.f_73252515.m_06964983() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_73252515.m_06964983() && super.shouldContinue();
        }
    }

    static class C_23165747 extends TemptGoal {
        private final C_45492595 f_08139696;

        public C_23165747(C_45492595 c_45492595, double d, Ingredient ingredient, boolean bl) {
            super(c_45492595, d, ingredient, bl);
            this.f_08139696 = c_45492595;
        }

        @Override
        protected boolean m_21349728() {
            return super.m_21349728() && !this.f_08139696.m_06964983();
        }
    }
}


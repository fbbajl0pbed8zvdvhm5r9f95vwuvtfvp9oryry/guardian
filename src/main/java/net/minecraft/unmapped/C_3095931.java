package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public abstract class C_3095931 extends C_4118253 {
    protected static final DataAttribute<Boolean> f_8869717 = SyncedData.registerSerializer(C_3095931.class, DataSerializers.BOOLEAN);
    private static final Predicate<ItemEntity> f_0834915 = itemEntity -> !itemEntity.hasPickUpDelay()
        && itemEntity.isAlive()
        && ItemStack.matches(itemEntity.getItem(), C_1227692.m_6291517());
    @Nullable
    protected C_1227692 f_6951718;
    private int f_8435476;
    private boolean f_7090552;
    private int f_1207775;

    protected C_3095931(EntityType<? extends C_3095931> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(1, new C_3095931.C_9064497<>(this));
        this.goalSelector.addGoal(3, new C_1986021<>(this));
        this.goalSelector.addGoal(4, new C_3095931.C_7588043(this, 1.05F, 1));
        this.goalSelector.addGoal(5, new C_3095931.C_6127661(this));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_8869717, false);
    }

    public abstract void m_9948230(int i, boolean bl);

    public boolean m_4690971() {
        return this.f_7090552;
    }

    public void m_7608998(boolean bl) {
        this.f_7090552 = bl;
    }

    @Override
    public void mobTick() {
        if (this.world instanceof ServerWorld && this.isAlive()) {
            C_1227692 c_1227692 = this.m_8653670();
            if (this.m_4690971()) {
                if (c_1227692 == null) {
                    if (this.world.getTime() % 20L == 0L) {
                        C_1227692 c_12276922 = ((ServerWorld)this.world).m_9692470(new BlockPos(this));
                        if (c_12276922 != null && C_9200083.m_9047128(this, c_12276922)) {
                            c_12276922.m_1938151(c_12276922.m_3194036(), this, null, true);
                        }
                    }
                } else {
                    LivingEntity livingEntity = this.getAttackTarget();
                    if (livingEntity != null && (livingEntity.getType() == EntityType.PLAYER || livingEntity.getType() == EntityType.IRON_GOLEM)) {
                        this.farFromPlayerTicks = 0;
                    }
                }
            }
        }

        super.mobTick();
    }

    @Override
    protected void m_5632965() {
        this.farFromPlayerTicks += 2;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.world instanceof ServerWorld) {
            Entity entity = damageSource.getAttacker();
            C_1227692 c_1227692 = this.m_8653670();
            if (c_1227692 != null) {
                if (this.m_5702226()) {
                    c_1227692.m_5604017(this.m_0438403());
                }

                if (entity != null && entity.getType() == EntityType.PLAYER) {
                    c_1227692.m_5849706(entity);
                }

                c_1227692.m_6157037(this, false);
            }

            if (this.m_5702226() && c_1227692 == null && ((ServerWorld)this.world).m_9692470(new BlockPos(this)) == null) {
                ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
                PlayerEntity playerEntity = null;
                Entity entity2 = entity;
                if (entity2 instanceof PlayerEntity) {
                    playerEntity = (PlayerEntity)entity2;
                } else if (entity2 instanceof WolfEntity) {
                    WolfEntity wolfEntity = (WolfEntity)entity2;
                    LivingEntity livingEntity = wolfEntity.getOwner();
                    if (wolfEntity.isTamed() && livingEntity instanceof PlayerEntity) {
                        playerEntity = (PlayerEntity)livingEntity;
                    }
                }

                if (!itemStack.isEmpty() && ItemStack.matches(itemStack, C_1227692.m_6291517()) && playerEntity != null) {
                    StatusEffectInstance statusEffectInstance = playerEntity.getEffectInstance(StatusEffects.f_3965771);
                    int i = 1;
                    if (statusEffectInstance != null) {
                        i += statusEffectInstance.getAmplifier();
                        playerEntity.removeEffect(StatusEffects.f_3965771);
                    } else {
                        i--;
                    }

                    i = MathHelper.clamp(i, 0, 5);
                    StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(StatusEffects.f_3965771, 120000, i, false, false, true);
                    if (!this.world.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
                        playerEntity.addStatusEffect(statusEffectInstance2);
                    }
                }
            }
        }

        super.die(damageSource);
    }

    @Override
    public boolean m_5378526() {
        return !this.m_7319228();
    }

    public void m_6656620(@Nullable C_1227692 c_1227692) {
        this.f_6951718 = c_1227692;
    }

    @Nullable
    public C_1227692 m_8653670() {
        return this.f_6951718;
    }

    public boolean m_7319228() {
        return this.m_8653670() != null && this.m_8653670().m_4055726();
    }

    public void m_7222949(int i) {
        this.f_8435476 = i;
    }

    public int m_0438403() {
        return this.f_8435476;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_2060426() {
        return this.syncedData.get(f_8869717);
    }

    public void m_6749643(boolean bl) {
        this.syncedData.set(f_8869717, bl);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Wave", this.f_8435476);
        nbtCompound.putBoolean("CanJoinRaid", this.f_7090552);
        if (this.f_6951718 != null) {
            nbtCompound.putInt("RaidId", this.f_6951718.m_5212719());
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.f_8435476 = nbtCompound.getInt("Wave");
        this.f_7090552 = nbtCompound.getBoolean("CanJoinRaid");
        if (nbtCompound.contains("RaidId", 3)) {
            if (this.world instanceof ServerWorld) {
                this.f_6951718 = ((ServerWorld)this.world).m_5655012().m_1657673(nbtCompound.getInt("RaidId"));
            }

            if (this.f_6951718 != null) {
                this.f_6951718.m_3503330(this.f_8435476, this, false);
                if (this.m_5702226()) {
                    this.f_6951718.m_4119707(this.f_8435476, this);
                }
            }
        }
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        boolean bl = this.m_7319228() && this.m_8653670().m_5038015(this.m_0438403()) != null;
        if (this.m_7319228() && !bl && ItemStack.matches(itemStack, C_1227692.m_6291517())) {
            EquipmentSlot equipmentSlot = EquipmentSlot.HEAD;
            ItemStack itemStack2 = this.getEquipment(equipmentSlot);
            double d = this.m_9627415(equipmentSlot);
            if (!itemStack2.isEmpty() && this.random.nextFloat() - 0.1F < d) {
                this.dropItem(itemStack2);
            }

            this.setEquipment(equipmentSlot, itemStack);
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
            this.m_8653670().m_4119707(this.m_0438403(), this);
            this.m_4373755(true);
        } else {
            super.updateInventory(itemEntity);
        }
    }

    @Override
    public boolean canDespawn(double d) {
        return this.m_8653670() == null ? super.canDespawn(d) : false;
    }

    @Override
    public boolean m_1865126() {
        return this.m_8653670() != null;
    }

    public int m_7494501() {
        return this.f_1207775;
    }

    public void m_4520098(int i) {
        this.f_1207775 = i;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.m_7319228()) {
            this.m_8653670().m_4332539();
        }

        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.m_7608998(this.getType() != EntityType.WITCH || c_6558498 != C_6558498.f_4203633);
        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    public abstract SoundEvent m_5837920();

    public class C_3893138 extends Goal {
        private final C_3095931 f_8047240;
        private final float f_6377868;
        public final C_8688443 f_6820526 = new C_8688443().m_6070274(8.0).m_5465426().m_4883603().m_0961017().m_4720291().m_8555275();

        public C_3893138(IllagerEntity illagerEntity, float f) {
            this.f_8047240 = illagerEntity;
            this.f_6377868 = f * f;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.f_8047240.getAttacker();
            return this.f_8047240.m_8653670() == null
                && this.f_8047240.m_5436218()
                && this.f_8047240.getAttackTarget() != null
                && !this.f_8047240.m_5066737()
                && (livingEntity == null || livingEntity.getType() != EntityType.PLAYER);
        }

        @Override
        public void start() {
            super.start();
            this.f_8047240.getNavigation().stop();

            for (C_3095931 c_3095931 : this.f_8047240
                .world
                .m_8888128(C_3095931.class, this.f_6820526, this.f_8047240, this.f_8047240.getShape().grown(8.0, 8.0, 8.0))) {
                c_3095931.setAttackTarget(this.f_8047240.getAttackTarget());
            }
        }

        @Override
        public void stop() {
            super.stop();
            LivingEntity livingEntity = this.f_8047240.getAttackTarget();
            if (livingEntity != null) {
                for (C_3095931 c_3095931 : this.f_8047240
                    .world
                    .m_8888128(C_3095931.class, this.f_6820526, this.f_8047240, this.f_8047240.getShape().grown(8.0, 8.0, 8.0))) {
                    c_3095931.setAttackTarget(livingEntity);
                    c_3095931.m_8602956(true);
                }

                this.f_8047240.m_8602956(true);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.f_8047240.getAttackTarget();
            if (livingEntity != null) {
                if (this.f_8047240.squaredDistanceTo(livingEntity) > this.f_6377868) {
                    this.f_8047240.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
                    if (this.f_8047240.random.nextInt(50) == 0) {
                        this.f_8047240.playAmbientSound();
                    }
                } else {
                    this.f_8047240.m_8602956(true);
                }

                super.tick();
            }
        }
    }

    public class C_6127661 extends Goal {
        private final C_3095931 f_1617178;

        C_6127661(C_3095931 c_30959312) {
            this.f_1617178 = c_30959312;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            C_1227692 c_1227692 = this.f_1617178.m_8653670();
            return this.f_1617178.isAlive() && this.f_1617178.getAttackTarget() == null && c_1227692 != null && c_1227692.m_4848000();
        }

        @Override
        public void start() {
            this.f_1617178.m_6749643(true);
            super.start();
        }

        @Override
        public void stop() {
            this.f_1617178.m_6749643(false);
            super.stop();
        }

        @Override
        public void tick() {
            if (!this.f_1617178.isSilent() && this.f_1617178.random.nextInt(100) == 0) {
                C_3095931.this.playSound(C_3095931.this.m_5837920(), C_3095931.this.getSoundVolume(), C_3095931.this.getSoundPitch());
            }

            if (!this.f_1617178.isRiding() && this.f_1617178.random.nextInt(50) == 0) {
                this.f_1617178.getJumpControl().setActive();
            }

            super.tick();
        }
    }

    static class C_7588043 extends Goal {
        private final C_3095931 f_2322964;
        private final double f_4588797;
        private BlockPos f_0036167;
        private final List<BlockPos> f_9982130 = Lists.newArrayList();
        private final int f_5491313;
        private boolean f_9985689;

        public C_7588043(C_3095931 c_3095931, double d, int i) {
            this.f_2322964 = c_3095931;
            this.f_4588797 = d;
            this.f_5491313 = i;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            this.m_5018433();
            return this.m_5180592() && this.m_2552447() && this.f_2322964.getAttackTarget() == null;
        }

        private boolean m_5180592() {
            return this.f_2322964.m_7319228() && !this.f_2322964.m_8653670().m_2915035();
        }

        private boolean m_2552447() {
            ServerWorld serverWorld = (ServerWorld)this.f_2322964.world;
            BlockPos blockPos = new BlockPos(this.f_2322964);
            Optional<BlockPos> optional = serverWorld.m_4612032()
                .m_2937799(c_4402181 -> c_4402181 == C_4402181.f_5473632, this::m_3664978, C_6863048.C_8566788.f_1782613, blockPos, 48, this.f_2322964.random);
            if (!optional.isPresent()) {
                return false;
            }

            this.f_0036167 = optional.get().immutable();
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return this.f_2322964.getNavigation().isDone()
                ? false
                : this.f_2322964.getAttackTarget() == null
                    && !this.f_0036167.m_6350174(this.f_2322964.m_1784731(), this.f_2322964.m_2698934() + this.f_5491313)
                    && !this.f_9985689;
        }

        @Override
        public void stop() {
            if (this.f_0036167.m_6350174(this.f_2322964.m_1784731(), this.f_5491313)) {
                this.f_9982130.add(this.f_0036167);
            }
        }

        @Override
        public void start() {
            super.start();
            this.f_2322964.m_8801491(0);
            this.f_2322964.getNavigation().moveTo(this.f_0036167.getX(), this.f_0036167.getY(), this.f_0036167.getZ(), this.f_4588797);
            this.f_9985689 = false;
        }

        @Override
        public void tick() {
            if (this.f_2322964.getNavigation().isDone()) {
                int i = this.f_0036167.getX();
                int j = this.f_0036167.getY();
                int k = this.f_0036167.getZ();
                Vec3d vec3d = TargetFinder.getTarget(this.f_2322964, 16, 7, new Vec3d(i, j, k), (float) (Math.PI / 10));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.f_2322964, 8, 7, new Vec3d(i, j, k));
                }

                if (vec3d == null) {
                    this.f_9985689 = true;
                    return;
                }

                this.f_2322964.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, this.f_4588797);
            }
        }

        private boolean m_3664978(BlockPos blockPos) {
            for (BlockPos blockPos2 : this.f_9982130) {
                if (Objects.equals(blockPos, blockPos2)) {
                    return false;
                }
            }

            return true;
        }

        private void m_5018433() {
            if (this.f_9982130.size() > 2) {
                this.f_9982130.remove(0);
            }
        }
    }

    public class C_9064497<T extends C_3095931> extends Goal {
        private final T f_0361325;

        public C_9064497(T c_30959312) {
            this.f_0361325 = c_30959312;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            C_1227692 c_1227692 = this.f_0361325.m_8653670();
            if (this.f_0361325.m_7319228()
                && !this.f_0361325.m_8653670().m_2915035()
                && this.f_0361325.m_2709692()
                && !ItemStack.matches(this.f_0361325.getEquipment(EquipmentSlot.HEAD), C_1227692.m_6291517())) {
                C_3095931 c_3095931 = c_1227692.m_5038015(this.f_0361325.m_0438403());
                if (c_3095931 == null || !c_3095931.isAlive()) {
                    List<ItemEntity> list = this.f_0361325
                        .world
                        .m_1263396(ItemEntity.class, this.f_0361325.getShape().grown(16.0, 8.0, 16.0), C_3095931.f_0834915);
                    if (!list.isEmpty()) {
                        return this.f_0361325.getNavigation().moveTo(list.get(0), 1.15F);
                    }
                }

                return false;
            } else {
                return false;
            }
        }

        @Override
        public void tick() {
            if (this.f_0361325.getNavigation().getTarget().m_6350174(this.f_0361325.m_1784731(), 1.414)) {
                List<ItemEntity> list = this.f_0361325.world.m_1263396(ItemEntity.class, this.f_0361325.getShape().grown(4.0, 4.0, 4.0), C_3095931.f_0834915);
                if (!list.isEmpty()) {
                    this.f_0361325.updateInventory(list.get(0));
                }
            }
        }
    }
}


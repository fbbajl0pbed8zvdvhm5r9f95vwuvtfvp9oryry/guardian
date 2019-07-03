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

public abstract class C_53420757 extends C_83927892 {
    protected static final DataAttribute<Boolean> f_38245960 = SyncedData.registerSerializer(C_53420757.class, DataSerializers.BOOLEAN);
    private static final Predicate<ItemEntity> f_00635312 = itemEntity -> !itemEntity.hasPickUpDelay()
        && itemEntity.isAlive()
        && ItemStack.matches(itemEntity.getItem(), C_08779115.m_78536799());
    @Nullable
    protected C_08779115 f_81606332;
    private int f_79037119;
    private boolean f_21837298;
    private int f_29823092;

    protected C_53420757(EntityType<? extends C_53420757> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(1, new C_53420757.C_35567021<>(this));
        this.goalSelector.addGoal(3, new C_75181162<>(this));
        this.goalSelector.addGoal(4, new C_53420757.C_94469031(this, 1.05F, 1));
        this.goalSelector.addGoal(5, new C_53420757.C_33393372(this));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_38245960, false);
    }

    public abstract void m_26849191(int i, boolean bl);

    public boolean m_32492631() {
        return this.f_21837298;
    }

    public void m_46732560(boolean bl) {
        this.f_21837298 = bl;
    }

    @Override
    public void mobTick() {
        if (this.world instanceof ServerWorld && this.isAlive()) {
            C_08779115 c_08779115 = this.m_69952107();
            if (this.m_32492631()) {
                if (c_08779115 == null) {
                    if (this.world.getTime() % 20L == 0L) {
                        C_08779115 c_087791152 = ((ServerWorld)this.world).m_94621343(new BlockPos(this));
                        if (c_087791152 != null && C_21270082.m_99861624(this, c_087791152)) {
                            c_087791152.m_87564583(c_087791152.m_75460739(), this, null, true);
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
    protected void m_76327181() {
        this.farFromPlayerTicks += 2;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.world instanceof ServerWorld) {
            Entity entity = damageSource.getAttacker();
            C_08779115 c_08779115 = this.m_69952107();
            if (c_08779115 != null) {
                if (this.m_02004831()) {
                    c_08779115.m_04660367(this.m_41289701());
                }

                if (entity != null && entity.getType() == EntityType.PLAYER) {
                    c_08779115.m_37390178(entity);
                }

                c_08779115.m_53871735(this, false);
            }

            if (this.m_02004831() && c_08779115 == null && ((ServerWorld)this.world).m_94621343(new BlockPos(this)) == null) {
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

                if (!itemStack.isEmpty() && ItemStack.matches(itemStack, C_08779115.m_78536799()) && playerEntity != null) {
                    StatusEffectInstance statusEffectInstance = playerEntity.getEffectInstance(StatusEffects.BAD_OMEN);
                    int i = 1;
                    if (statusEffectInstance != null) {
                        i += statusEffectInstance.getAmplifier();
                        playerEntity.removeEffect(StatusEffects.BAD_OMEN);
                    } else {
                        i--;
                    }

                    i = MathHelper.clamp(i, 0, 5);
                    StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(StatusEffects.BAD_OMEN, 120000, i, false, false, true);
                    if (!this.world.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
                        playerEntity.addStatusEffect(statusEffectInstance2);
                    }
                }
            }
        }

        super.die(damageSource);
    }

    @Override
    public boolean m_73022758() {
        return !this.m_68664768();
    }

    public void m_48574897(@Nullable C_08779115 c_08779115) {
        this.f_81606332 = c_08779115;
    }

    @Nullable
    public C_08779115 m_69952107() {
        return this.f_81606332;
    }

    public boolean m_68664768() {
        return this.m_69952107() != null && this.m_69952107().m_91540410();
    }

    public void m_59856846(int i) {
        this.f_79037119 = i;
    }

    public int m_41289701() {
        return this.f_79037119;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_80528931() {
        return this.syncedData.get(f_38245960);
    }

    public void m_65927554(boolean bl) {
        this.syncedData.set(f_38245960, bl);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Wave", this.f_79037119);
        nbtCompound.putBoolean("CanJoinRaid", this.f_21837298);
        if (this.f_81606332 != null) {
            nbtCompound.putInt("RaidId", this.f_81606332.m_69427832());
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.f_79037119 = nbtCompound.getInt("Wave");
        this.f_21837298 = nbtCompound.getBoolean("CanJoinRaid");
        if (nbtCompound.contains("RaidId", 3)) {
            if (this.world instanceof ServerWorld) {
                this.f_81606332 = ((ServerWorld)this.world).m_19812646().m_32574934(nbtCompound.getInt("RaidId"));
            }

            if (this.f_81606332 != null) {
                this.f_81606332.m_99647473(this.f_79037119, this, false);
                if (this.m_02004831()) {
                    this.f_81606332.m_63955572(this.f_79037119, this);
                }
            }
        }
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        boolean bl = this.m_68664768() && this.m_69952107().m_71231646(this.m_41289701()) != null;
        if (this.m_68664768() && !bl && ItemStack.matches(itemStack, C_08779115.m_78536799())) {
            EquipmentSlot equipmentSlot = EquipmentSlot.HEAD;
            ItemStack itemStack2 = this.getEquipment(equipmentSlot);
            double d = this.m_77872251(equipmentSlot);
            if (!itemStack2.isEmpty() && this.random.nextFloat() - 0.1F < d) {
                this.dropItem(itemStack2);
            }

            this.setEquipment(equipmentSlot, itemStack);
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
            this.m_69952107().m_63955572(this.m_41289701(), this);
            this.m_03458285(true);
        } else {
            super.updateInventory(itemEntity);
        }
    }

    @Override
    public boolean canDespawn(double d) {
        return this.m_69952107() == null ? super.canDespawn(d) : false;
    }

    @Override
    public boolean m_86677722() {
        return this.m_69952107() != null;
    }

    public int m_01928800() {
        return this.f_29823092;
    }

    public void m_66663730(int i) {
        this.f_29823092 = i;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.m_68664768()) {
            this.m_69952107().m_96948062();
        }

        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.m_46732560(this.getType() != EntityType.WITCH || c_31453009 != C_31453009.NATURAL);
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    public abstract SoundEvent m_15852964();

    public class C_24270853 extends Goal {
        private final C_53420757 f_18869439;
        private final float f_65461324;
        public final C_33411697 f_29794488 = new C_33411697().m_19840068(8.0).m_02999360().m_43016773().m_80974451().m_64308598().m_04264265();

        public C_24270853(IllagerEntity illagerEntity, float f) {
            this.f_18869439 = illagerEntity;
            this.f_65461324 = f * f;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.f_18869439.getAttacker();
            return this.f_18869439.m_69952107() == null
                && this.f_18869439.m_31319746()
                && this.f_18869439.getAttackTarget() != null
                && !this.f_18869439.m_65250980()
                && (livingEntity == null || livingEntity.getType() != EntityType.PLAYER);
        }

        @Override
        public void start() {
            super.start();
            this.f_18869439.getNavigation().stop();

            for (C_53420757 c_53420757 : this.f_18869439
                .world
                .m_20074467(C_53420757.class, this.f_29794488, this.f_18869439, this.f_18869439.getShape().grown(8.0, 8.0, 8.0))) {
                c_53420757.setAttackTarget(this.f_18869439.getAttackTarget());
            }
        }

        @Override
        public void stop() {
            super.stop();
            LivingEntity livingEntity = this.f_18869439.getAttackTarget();
            if (livingEntity != null) {
                for (C_53420757 c_53420757 : this.f_18869439
                    .world
                    .m_20074467(C_53420757.class, this.f_29794488, this.f_18869439, this.f_18869439.getShape().grown(8.0, 8.0, 8.0))) {
                    c_53420757.setAttackTarget(livingEntity);
                    c_53420757.m_00959684(true);
                }

                this.f_18869439.m_00959684(true);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.f_18869439.getAttackTarget();
            if (livingEntity != null) {
                if (this.f_18869439.squaredDistanceTo(livingEntity) > this.f_65461324) {
                    this.f_18869439.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
                    if (this.f_18869439.random.nextInt(50) == 0) {
                        this.f_18869439.playAmbientSound();
                    }
                } else {
                    this.f_18869439.m_00959684(true);
                }

                super.tick();
            }
        }
    }

    public class C_33393372 extends Goal {
        private final C_53420757 f_31495070;

        C_33393372(C_53420757 c_534207572) {
            this.f_31495070 = c_534207572;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            C_08779115 c_08779115 = this.f_31495070.m_69952107();
            return this.f_31495070.isAlive() && this.f_31495070.getAttackTarget() == null && c_08779115 != null && c_08779115.m_57992708();
        }

        @Override
        public void start() {
            this.f_31495070.m_65927554(true);
            super.start();
        }

        @Override
        public void stop() {
            this.f_31495070.m_65927554(false);
            super.stop();
        }

        @Override
        public void tick() {
            if (!this.f_31495070.isSilent() && this.f_31495070.random.nextInt(100) == 0) {
                C_53420757.this.playSound(C_53420757.this.m_15852964(), C_53420757.this.getSoundVolume(), C_53420757.this.getSoundPitch());
            }

            if (!this.f_31495070.isRiding() && this.f_31495070.random.nextInt(50) == 0) {
                this.f_31495070.getJumpControl().setActive();
            }

            super.tick();
        }
    }

    public class C_35567021<T extends C_53420757> extends Goal {
        private final T f_77215811;

        public C_35567021(T c_534207572) {
            this.f_77215811 = c_534207572;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            C_08779115 c_08779115 = this.f_77215811.m_69952107();
            if (this.f_77215811.m_68664768()
                && !this.f_77215811.m_69952107().m_28392676()
                && this.f_77215811.m_86542243()
                && !ItemStack.matches(this.f_77215811.getEquipment(EquipmentSlot.HEAD), C_08779115.m_78536799())) {
                C_53420757 c_53420757 = c_08779115.m_71231646(this.f_77215811.m_41289701());
                if (c_53420757 == null || !c_53420757.isAlive()) {
                    List<ItemEntity> list = this.f_77215811
                        .world
                        .m_07436051(ItemEntity.class, this.f_77215811.getShape().grown(16.0, 8.0, 16.0), C_53420757.f_00635312);
                    if (!list.isEmpty()) {
                        return this.f_77215811.getNavigation().moveTo(list.get(0), 1.15F);
                    }
                }

                return false;
            } else {
                return false;
            }
        }

        @Override
        public void tick() {
            if (this.f_77215811.getNavigation().getTarget().m_69706092(this.f_77215811.m_91583273(), 1.414)) {
                List<ItemEntity> list = this.f_77215811
                    .world
                    .m_07436051(ItemEntity.class, this.f_77215811.getShape().grown(4.0, 4.0, 4.0), C_53420757.f_00635312);
                if (!list.isEmpty()) {
                    this.f_77215811.updateInventory(list.get(0));
                }
            }
        }
    }

    static class C_94469031 extends Goal {
        private final C_53420757 f_23820845;
        private final double f_09756127;
        private BlockPos f_05422597;
        private final List<BlockPos> f_63505066 = Lists.newArrayList();
        private final int f_23544399;
        private boolean f_29693885;

        public C_94469031(C_53420757 c_53420757, double d, int i) {
            this.f_23820845 = c_53420757;
            this.f_09756127 = d;
            this.f_23544399 = i;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            this.m_72462345();
            return this.m_15023037() && this.m_24625009() && this.f_23820845.getAttackTarget() == null;
        }

        private boolean m_15023037() {
            return this.f_23820845.m_68664768() && !this.f_23820845.m_69952107().m_28392676();
        }

        private boolean m_24625009() {
            ServerWorld serverWorld = (ServerWorld)this.f_23820845.world;
            BlockPos blockPos = new BlockPos(this.f_23820845);
            Optional<BlockPos> optional = serverWorld.m_57890485()
                .m_60215660(c_99937716 -> c_99937716 == C_99937716.HOME, this::m_86726730, C_94545702.C_69834923.ANY, blockPos, 48, this.f_23820845.random);
            if (!optional.isPresent()) {
                return false;
            }

            this.f_05422597 = optional.get().immutable();
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return this.f_23820845.getNavigation().isDone()
                ? false
                : this.f_23820845.getAttackTarget() == null
                    && !this.f_05422597.m_69706092(this.f_23820845.m_91583273(), this.f_23820845.m_64705399() + this.f_23544399)
                    && !this.f_29693885;
        }

        @Override
        public void stop() {
            if (this.f_05422597.m_69706092(this.f_23820845.m_91583273(), this.f_23544399)) {
                this.f_63505066.add(this.f_05422597);
            }
        }

        @Override
        public void start() {
            super.start();
            this.f_23820845.m_43992679(0);
            this.f_23820845.getNavigation().moveTo(this.f_05422597.getX(), this.f_05422597.getY(), this.f_05422597.getZ(), this.f_09756127);
            this.f_29693885 = false;
        }

        @Override
        public void tick() {
            if (this.f_23820845.getNavigation().isDone()) {
                int i = this.f_05422597.getX();
                int j = this.f_05422597.getY();
                int k = this.f_05422597.getZ();
                Vec3d vec3d = TargetFinder.getTarget(this.f_23820845, 16, 7, new Vec3d(i, j, k), (float) (Math.PI / 10));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.f_23820845, 8, 7, new Vec3d(i, j, k));
                }

                if (vec3d == null) {
                    this.f_29693885 = true;
                    return;
                }

                this.f_23820845.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, this.f_09756127);
            }
        }

        private boolean m_86726730(BlockPos blockPos) {
            for (BlockPos blockPos2 : this.f_63505066) {
                if (Objects.equals(blockPos, blockPos2)) {
                    return false;
                }
            }

            return true;
        }

        private void m_72462345() {
            if (this.f_63505066.size() > 2) {
                this.f_63505066.remove(0);
            }
        }
    }
}


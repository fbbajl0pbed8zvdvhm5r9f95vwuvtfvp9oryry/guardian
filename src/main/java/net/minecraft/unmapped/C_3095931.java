package net.minecraft.unmapped;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.GolemEntity;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class C_3095931 extends C_4118253 {
    private static final Predicate<ItemEntity> f_0834915 = itemEntity -> !itemEntity.hasPickUpDelay()
        && itemEntity.isAlive()
        && ItemStack.matches(itemEntity.getItem(), C_1227692.f_8524986);
    @Nullable
    protected C_1227692 f_6951718;
    private int f_8435476;
    private boolean f_7090552;
    private int f_1207775;

    protected C_3095931(EntityType<? extends C_3095931> entityType, World world) {
        super(entityType, world);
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
            if (c_1227692 == null) {
                if (this.world.getTime() % 20L == 0L) {
                    C_1227692 c_12276922 = ((ServerWorld)this.world).m_9692470(new BlockPos(this));
                    if (c_12276922 != null && C_9200083.m_9047128(this, c_12276922)) {
                        c_12276922.m_1938151(c_12276922.m_3194036(), this, null, true);
                    }
                }
            } else {
                LivingEntity livingEntity = this.getAttackTarget();
                if (livingEntity instanceof PlayerEntity || livingEntity instanceof GolemEntity) {
                    this.farFromPlayerTicks = 0;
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
            if (this.m_8653670() != null) {
                if (this.m_5702226()) {
                    this.m_8653670().m_5604017(this.m_0438403());
                }

                this.m_8653670().m_6157037(this, false);
            }

            if (this.m_5702226() && this.m_8653670() == null && ((ServerWorld)this.world).m_9692470(new BlockPos(this)) == null) {
                ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
                PlayerEntity playerEntity = null;
                Entity entity = damageSource.getAttacker();
                if (entity instanceof PlayerEntity) {
                    playerEntity = (PlayerEntity)entity;
                } else if (entity instanceof WolfEntity) {
                    WolfEntity wolfEntity = (WolfEntity)entity;
                    LivingEntity livingEntity = wolfEntity.getOwner();
                    if (wolfEntity.isTamed() && livingEntity instanceof PlayerEntity) {
                        playerEntity = (PlayerEntity)livingEntity;
                    }
                }

                if (!itemStack.isEmpty() && ItemStack.matches(itemStack, C_1227692.f_8524986) && playerEntity != null) {
                    StatusEffectInstance statusEffectInstance = playerEntity.getEffectInstance(StatusEffects.f_3965771);
                    int i = C_1227692.m_9953814(this.random, this.m_5436218());
                    if (statusEffectInstance != null) {
                        i += statusEffectInstance.getAmplifier();
                        playerEntity.removeEffect(StatusEffects.f_3965771);
                    } else {
                        i--;
                    }

                    i = MathHelper.clamp(i, 0, 5);
                    StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(StatusEffects.f_3965771, 120000, i, false, false, true);
                    playerEntity.addStatusEffect(statusEffectInstance2);
                }
            }
        }

        super.die(damageSource);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(2, new C_3095931.C_9064497<>(this));
        this.goalSelector.addGoal(3, new C_1986021<>(this));
    }

    @Override
    public boolean m_5378526() {
        return !this.m_7319228();
    }

    public void m_6656620(C_1227692 c_1227692) {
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

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Wave", this.f_8435476);
        nbtCompound.putBoolean("HasRaidGoal", this.f_7090552);
        if (this.f_6951718 != null) {
            nbtCompound.putInt("RaidId", this.f_6951718.m_5212719());
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.f_8435476 = nbtCompound.getInt("Wave");
        this.f_7090552 = nbtCompound.getBoolean("HasRaidGoal");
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
        if (this.m_7319228() && !bl && ItemStack.matches(itemStack, C_1227692.f_8524986)) {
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
        return this.m_8653670() != null || super.canDespawn(d);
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
            return this.f_8047240.m_5436218()
                && this.f_8047240.getAttackTarget() != null
                && !this.f_8047240.m_5066737()
                && !(this.f_8047240.getAttacker() instanceof PlayerEntity);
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

    public class C_9064497<T extends C_3095931> extends Goal {
        private final T f_0361325;

        public C_9064497(T c_30959312) {
            this.f_0361325 = c_30959312;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            C_1227692 c_1227692 = this.f_0361325.m_8653670();
            if (!C_3095931.this.m_7319228()
                || !this.f_0361325.m_2709692()
                || ItemStack.matches(this.f_0361325.getEquipment(EquipmentSlot.HEAD), C_1227692.f_8524986)) {
                return false;
            }

            if (c_1227692.m_5038015(this.f_0361325.m_0438403()) != null && c_1227692.m_5038015(this.f_0361325.m_0438403()).isAlive()) {
                return false;
            }

            List<ItemEntity> list = this.f_0361325.world.m_1263396(ItemEntity.class, this.f_0361325.getShape().grown(16.0, 8.0, 16.0), C_3095931.f_0834915);
            if (!list.isEmpty()) {
                this.f_0361325.getNavigation().moveTo(list.get(0), 1.2F);
            }

            return !list.isEmpty();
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


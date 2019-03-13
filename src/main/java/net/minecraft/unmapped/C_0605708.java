package net.minecraft.unmapped;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class C_0605708 extends LlamaEntity {
    private int f_7677543;

    public C_0605708(EntityType<? extends C_0605708> entityType, World world) {
        super(entityType, world);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSwag() {
        return true;
    }

    @Override
    protected LlamaEntity m_1576444() {
        return EntityType.f_2060672.create(this.world);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DespawnDelay", this.f_7677543);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("DespawnDelay", 99)) {
            this.f_7677543 = nbtCompound.getInt("DespawnDelay");
        }
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 2.0));
        this.targetSelector.addGoal(1, new C_0605708.C_6323214(this));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, ZombieEntity.class, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, IllagerEntity.class, true));
    }

    public void m_9168258(int i) {
        this.f_7677543 = i;
    }

    @Override
    protected void putPlayerOnBack(PlayerEntity playerEntity) {
        Entity entity = this.getLeashHolder();
        if (!(entity instanceof C_0124228)) {
            super.putPlayerOnBack(playerEntity);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_7677543 > 0 && --this.f_7677543 == 0 && this.getLeashHolder() instanceof C_0124228) {
            C_0124228 c_0124228 = (C_0124228)this.getLeashHolder();
            int i = c_0124228.m_3372540();
            if (i > 0) {
                this.f_7677543 = i;
            } else {
                this.remove();
            }
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
        if (c_6558498 == C_6558498.f_4367401) {
            this.setBreedingAge(0);
        }

        return entityData2;
    }

    public class C_6323214 extends TrackTargetGoal {
        private final LlamaEntity f_9834014;
        private LivingEntity f_9880672;
        private int f_6285065;

        public C_6323214(LlamaEntity llamaEntity) {
            super(llamaEntity, false);
            this.f_9834014 = llamaEntity;
            this.setControls(EnumSet.of(Goal.C_6614172.f_7351205));
        }

        @Override
        public boolean canStart() {
            if (!this.f_9834014.isLeashed()) {
                return false;
            }

            Entity entity = this.f_9834014.getLeashHolder();
            if (!(entity instanceof C_0124228)) {
                return false;
            }

            C_0124228 c_0124228 = (C_0124228)entity;
            this.f_9880672 = c_0124228.getAttacker();
            int i = c_0124228.getLastAttackedTime();
            return i != this.f_6285065 && this.canTarget(this.f_9880672, C_8688443.f_1903911);
        }

        @Override
        public void start() {
            this.mob.setAttackTarget(this.f_9880672);
            Entity entity = this.f_9834014.getLeashHolder();
            if (entity instanceof C_0124228) {
                this.f_6285065 = ((C_0124228)entity).getLastAttackedTime();
            }

            super.start();
        }
    }
}


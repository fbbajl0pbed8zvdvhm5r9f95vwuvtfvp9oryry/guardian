package net.minecraft.unmapped;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class C_02116967 extends LlamaEntity {
    private int f_24214211;

    public C_02116967(EntityType<? extends C_02116967> entityType, World world) {
        super(entityType, world);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSwag() {
        return true;
    }

    @Override
    protected LlamaEntity m_06625725() {
        return EntityType.TRADER_LLAMA.create(this.world);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DespawnDelay", this.f_24214211);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("DespawnDelay", 99)) {
            this.f_24214211 = nbtCompound.getInt("DespawnDelay");
        }
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 2.0));
        this.targetSelector.addGoal(1, new C_02116967.C_45692585(this));
    }

    public void m_64067809(int i) {
        this.f_24214211 = i;
    }

    @Override
    protected void putPlayerOnBack(PlayerEntity playerEntity) {
        Entity entity = this.getLeashHolder();
        if (!(entity instanceof C_19852238)) {
            super.putPlayerOnBack(playerEntity);
        }
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (!this.world.isClient) {
            this.m_28265058();
        }
    }

    private void m_28265058() {
        if (this.m_93950059()) {
            this.f_24214211 = this.m_55909396() ? ((C_19852238)this.getLeashHolder()).m_14333125() - 1 : this.f_24214211 - 1;
            if (this.f_24214211 <= 0) {
                this.detachLeash(true, false);
                this.remove();
            }
        }
    }

    private boolean m_93950059() {
        return !this.isTame() && !this.m_19401532() && !this.hasPlayerRider();
    }

    private boolean m_55909396() {
        return this.getLeashHolder() instanceof C_19852238;
    }

    private boolean m_19401532() {
        return this.isLeashed() && !this.m_55909396();
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        if (c_31453009 == C_31453009.EVENT) {
            this.setBreedingAge(0);
        }

        return entityData2;
    }

    public class C_45692585 extends TrackTargetGoal {
        private final LlamaEntity f_74339871;
        private LivingEntity f_46972821;
        private int f_15017320;

        public C_45692585(LlamaEntity llamaEntity) {
            super(llamaEntity, false);
            this.f_74339871 = llamaEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.TARGET));
        }

        @Override
        public boolean canStart() {
            if (!this.f_74339871.isLeashed()) {
                return false;
            }

            Entity entity = this.f_74339871.getLeashHolder();
            if (!(entity instanceof C_19852238)) {
                return false;
            }

            C_19852238 c_19852238 = (C_19852238)entity;
            this.f_46972821 = c_19852238.getAttacker();
            int i = c_19852238.getLastAttackedTime();
            return i != this.f_15017320 && this.canTarget(this.f_46972821, C_33411697.f_36661685);
        }

        @Override
        public void start() {
            this.mob.setAttackTarget(this.f_46972821);
            Entity entity = this.f_74339871.getLeashHolder();
            if (entity instanceof C_19852238) {
                this.f_15017320 = ((C_19852238)entity).getLastAttackedTime();
            }

            super.start();
        }
    }
}


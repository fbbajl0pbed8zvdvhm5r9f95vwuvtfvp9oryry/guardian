package net.minecraft.entity.living.mob.monster.illager;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_35862624;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EvokerEntity extends IllagerSpellcaster {
    private SheepEntity targetSheep;

    public EvokerEntity(EntityType<? extends EvokerEntity> entityType, World world) {
        super(entityType, world);
        this.xpDrop = 10;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EvokerEntity.LookAtSpellTargetGoal());
        this.goalSelector.addGoal(2, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 0.6, 1.0));
        this.goalSelector.addGoal(4, new EvokerEntity.SpawnVexesSpellGoal());
        this.goalSelector.addGoal(5, new EvokerEntity.FangsSpellGoal());
        this.goalSelector.addGoal(6, new EvokerEntity.WololoSpellGoal());
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(1, new RevengeGoal(this, IllagerEntity.class).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true).setMaxTimeWithoutVisibility(300));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, C_35862624.class, false).setMaxTimeWithoutVisibility(300));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, false));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(12.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(24.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity == null) {
            return false;
        } else if (entity == this) {
            return true;
        } else if (super.isAlliedTo(entity)) {
            return true;
        } else if (entity instanceof VexEntity) {
            return this.isAlliedTo(((VexEntity)entity).getSummoner());
        } else {
            return entity instanceof LivingEntity && ((LivingEntity)entity).getMobType() == MobType.ILLAGER
                ? this.getTeam() == null && entity.getTeam() == null
                : false;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_EVOCATION_ILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_EVOCATION_ILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_EVOCATION_ILLAGER_HURT;
    }

    private void setTargetSheep(@Nullable SheepEntity sheepEntity) {
        this.targetSheep = sheepEntity;
    }

    @Nullable
    private SheepEntity getTargetSheep() {
        return this.targetSheep;
    }

    @Override
    protected SoundEvent getCastSpellSound() {
        return SoundEvents.ENTITY_EVOCATION_ILLAGER_CAST_SPELL;
    }

    @Override
    public void m_26849191(int i, boolean bl) {
    }

    class FangsSpellGoal extends IllagerSpellcaster.SpellGoal {
        private FangsSpellGoal() {
        }

        @Override
        protected int getSpellTicks() {
            return 40;
        }

        @Override
        protected int startTimeDelay() {
            return 100;
        }

        @Override
        protected void useSpell() {
            LivingEntity livingEntity = EvokerEntity.this.getAttackTarget();
            double d = Math.min(livingEntity.y, EvokerEntity.this.y);
            double e = Math.max(livingEntity.y, EvokerEntity.this.y) + 1.0;
            float f = (float)MathHelper.fastAtan2(livingEntity.z - EvokerEntity.this.z, livingEntity.x - EvokerEntity.this.x);
            if (EvokerEntity.this.squaredDistanceTo(livingEntity) < 9.0) {
                for (int i = 0; i < 5; i++) {
                    float g = f + i * (float) Math.PI * 0.4F;
                    this.conjureFangs(EvokerEntity.this.x + MathHelper.cos(g) * 1.5, EvokerEntity.this.z + MathHelper.sin(g) * 1.5, d, e, g, 0);
                }

                for (int j = 0; j < 8; j++) {
                    float h = f + j * (float) Math.PI * 2.0F / 8.0F + (float) (Math.PI * 2.0 / 5.0);
                    this.conjureFangs(EvokerEntity.this.x + MathHelper.cos(h) * 2.5, EvokerEntity.this.z + MathHelper.sin(h) * 2.5, d, e, h, 3);
                }
            } else {
                for (int k = 0; k < 16; k++) {
                    double l = 1.25 * (k + 1);
                    int m = 1 * k;
                    this.conjureFangs(EvokerEntity.this.x + MathHelper.cos(f) * l, EvokerEntity.this.z + MathHelper.sin(f) * l, d, e, f, m);
                }
            }
        }

        private void conjureFangs(double d, double e, double f, double g, float h, int i) {
            BlockPos blockPos = new BlockPos(d, g, e);
            boolean bl = false;
            double j = 0.0;

            do {
                BlockPos blockPos2 = blockPos.down();
                if (!Block.isFaceFull(
                        EvokerEntity.this.world.getBlockState(blockPos).m_97764628(EvokerEntity.this.world, blockPos, C_76113457.m_79502571()), Direction.UP
                    )
                    && Block.isFaceFull(
                        EvokerEntity.this.world.getBlockState(blockPos2).m_97764628(EvokerEntity.this.world, blockPos2, C_76113457.m_79502571()), Direction.UP
                    )) {
                    if (!EvokerEntity.this.world.isAir(blockPos)) {
                        BlockState blockState = EvokerEntity.this.world.getBlockState(blockPos);
                        VoxelShape voxelShape = blockState.getCollisionShape(EvokerEntity.this.world, blockPos);
                        if (!voxelShape.isEmpty()) {
                            j = voxelShape.max(Direction.Axis.Y);
                        }
                    }

                    bl = true;
                    break;
                }

                blockPos = blockPos.down();
            } while (blockPos.getY() >= MathHelper.floor(f) - 1);

            if (bl) {
                EvokerEntity.this.world.addEntity(new EvokerFangsEntity(EvokerEntity.this.world, d, blockPos.getY() + j, e, h, i, EvokerEntity.this));
            }
        }

        @Override
        protected SoundEvent getSoundPrepare() {
            return SoundEvents.ENTITY_EVOCATION_ILLAGER_PREPARE_ATTACK;
        }

        @Override
        protected IllagerSpellcaster.Spell getSpell() {
            return IllagerSpellcaster.Spell.FANGS;
        }
    }

    class LookAtSpellTargetGoal extends IllagerSpellcaster.LookAtTargetGoal {
        private LookAtSpellTargetGoal() {
        }

        @Override
        public void tick() {
            if (EvokerEntity.this.getAttackTarget() != null) {
                EvokerEntity.this.getLookControl()
                    .setLookatValues(EvokerEntity.this.getAttackTarget(), EvokerEntity.this.getMaxHeadRotation(), EvokerEntity.this.getLookPitchSpeed());
            } else if (EvokerEntity.this.getTargetSheep() != null) {
                EvokerEntity.this.getLookControl()
                    .setLookatValues(EvokerEntity.this.getTargetSheep(), EvokerEntity.this.getMaxHeadRotation(), EvokerEntity.this.getLookPitchSpeed());
            }
        }
    }

    class SpawnVexesSpellGoal extends IllagerSpellcaster.SpellGoal {
        private final C_33411697 f_13981023 = new C_33411697().m_19840068(16.0).m_64308598().m_04264265().m_43016773().m_80974451();

        private SpawnVexesSpellGoal() {
        }

        @Override
        public boolean canStart() {
            if (!super.canStart()) {
                return false;
            }

            int i = EvokerEntity.this.world.m_20074467(VexEntity.class, this.f_13981023, EvokerEntity.this, EvokerEntity.this.getShape().expand(16.0)).size();
            return EvokerEntity.this.random.nextInt(8) + 1 > i;
        }

        @Override
        protected int getSpellTicks() {
            return 100;
        }

        @Override
        protected int startTimeDelay() {
            return 340;
        }

        @Override
        protected void useSpell() {
            for (int i = 0; i < 3; i++) {
                BlockPos blockPos = new BlockPos(EvokerEntity.this).add(-2 + EvokerEntity.this.random.nextInt(5), 1, -2 + EvokerEntity.this.random.nextInt(5));
                VexEntity vexEntity = EntityType.VEX.create(EvokerEntity.this.world);
                vexEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                vexEntity.initialize(EvokerEntity.this.world, EvokerEntity.this.world.getLocalDifficulty(blockPos), C_31453009.MOB_SUMMONED, null, null);
                vexEntity.setSummoner(EvokerEntity.this);
                vexEntity.setBounds(blockPos);
                vexEntity.setTicksToLive(20 * (30 + EvokerEntity.this.random.nextInt(90)));
                EvokerEntity.this.world.addEntity(vexEntity);
            }
        }

        @Override
        protected SoundEvent getSoundPrepare() {
            return SoundEvents.ENTITY_EVOCATION_ILLAGER_PREPARE_SUMMON;
        }

        @Override
        protected IllagerSpellcaster.Spell getSpell() {
            return IllagerSpellcaster.Spell.SUMMON_VEX;
        }
    }

    public class WololoSpellGoal extends IllagerSpellcaster.SpellGoal {
        private final C_33411697 isValidTargetSheep = new C_33411697()
            .m_19840068(16.0)
            .m_43016773()
            .m_83486930(livingEntity -> ((SheepEntity)livingEntity).getColor() == DyeColor.BLUE);

        @Override
        public boolean canStart() {
            if (EvokerEntity.this.getAttackTarget() != null) {
                return false;
            }

            if (EvokerEntity.this.isCastingSpell()) {
                return false;
            }

            if (EvokerEntity.this.ticks < this.startTime) {
                return false;
            }

            if (!EvokerEntity.this.world.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }

            List<SheepEntity> list = EvokerEntity.this.world
                .m_20074467(SheepEntity.class, this.isValidTargetSheep, EvokerEntity.this, EvokerEntity.this.getShape().grown(16.0, 4.0, 16.0));
            if (list.isEmpty()) {
                return false;
            }

            EvokerEntity.this.setTargetSheep(list.get(EvokerEntity.this.random.nextInt(list.size())));
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return EvokerEntity.this.getTargetSheep() != null && this.spellTimer > 0;
        }

        @Override
        public void stop() {
            super.stop();
            EvokerEntity.this.setTargetSheep(null);
        }

        @Override
        protected void useSpell() {
            SheepEntity sheepEntity = EvokerEntity.this.getTargetSheep();
            if (sheepEntity != null && sheepEntity.isAlive()) {
                sheepEntity.setColor(DyeColor.RED);
            }
        }

        @Override
        protected int getInitialCooldown() {
            return 40;
        }

        @Override
        protected int getSpellTicks() {
            return 60;
        }

        @Override
        protected int startTimeDelay() {
            return 140;
        }

        @Override
        protected SoundEvent getSoundPrepare() {
            return SoundEvents.ENTITY_EVOCATION_ILLAGER_PREPARE_WOLOLO;
        }

        @Override
        protected IllagerSpellcaster.Spell getSpell() {
            return IllagerSpellcaster.Spell.WOLOLO;
        }
    }
}


package net.minecraft.entity.living.mob.monster.illager;

import com.google.common.base.Predicate;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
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
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class EvokerEntity extends IllagerSpellcaster {
    private SheepEntity targetSheep;

    public EvokerEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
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
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, EvokerEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true).setMaxTimeWithoutVisibility(300));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, false).setMaxTimeWithoutVisibility(300));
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

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, EvokerEntity.class);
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
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.EVOCATION_ILLAGER;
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
                if (!EvokerEntity.this.world.isSolidBlockingCube(blockPos) && EvokerEntity.this.world.isSolidBlockingCube(blockPos.down())) {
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
                EvokerFangsEntity evokerFangsEntity = new EvokerFangsEntity(EvokerEntity.this.world, d, blockPos.getY() + j, e, h, i, EvokerEntity.this);
                EvokerEntity.this.world.addEntity(evokerFangsEntity);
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
        private SpawnVexesSpellGoal() {
        }

        @Override
        public boolean canStart() {
            if (!super.canStart()) {
                return false;
            }

            int i = EvokerEntity.this.world.getEntitiesOfType(VexEntity.class, EvokerEntity.this.getShape().expand(16.0)).size();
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
                VexEntity vexEntity = new VexEntity(EvokerEntity.this.world);
                vexEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                vexEntity.initialize(EvokerEntity.this.world.getLocalDifficulty(blockPos), null);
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
        final Predicate<SheepEntity> isValidTargetSheep = new Predicate<SheepEntity>() {
            public boolean apply(SheepEntity sheepEntity) {
                return sheepEntity.getColor() == DyeColor.BLUE;
            }
        };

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
                .getEntitiesOfType(SheepEntity.class, EvokerEntity.this.getShape().grown(16.0, 4.0, 16.0), this.isValidTargetSheep);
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


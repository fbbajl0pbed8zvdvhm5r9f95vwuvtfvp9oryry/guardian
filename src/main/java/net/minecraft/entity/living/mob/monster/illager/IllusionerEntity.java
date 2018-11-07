package net.minecraft.entity.living.mob.monster.illager;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BowAttackGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class IllusionerEntity extends IllagerSpellcaster implements RangedAttackMob {
    private int mirrorSpellTimer;
    private final Vec3d[][] mirrorCopyOffsets;

    public IllusionerEntity(World world) {
        super(EntityType.ILLUSION_ILLAGER, world);
        this.setSize(0.6F, 1.95F);
        this.xpDrop = 5;
        this.mirrorCopyOffsets = new Vec3d[2][4];

        for (int i = 0; i < 4; i++) {
            this.mirrorCopyOffsets[0][i] = new Vec3d(0.0, 0.0, 0.0);
            this.mirrorCopyOffsets[1][i] = new Vec3d(0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new IllagerSpellcaster.LookAtTargetGoal());
        this.goalSelector.addGoal(4, new IllusionerEntity.DisappearSpellGoal());
        this.goalSelector.addGoal(5, new IllusionerEntity.BlindnessSpellGoal());
        this.goalSelector.addGoal(6, new BowAttackGoal<>(this, 0.5, 20, 15.0F));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(1, new RevengeGoal(this, IllagerEntity.class).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true).setMaxTimeWithoutVisibility(300));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, false).setMaxTimeWithoutVisibility(300));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, false).setMaxTimeWithoutVisibility(300));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(18.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(32.0);
    }

    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.BOW));
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getCullingShape() {
        return this.getShape().grown(3.0, 0.0, 3.0);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.world.isClient && this.isInvisible()) {
            this.mirrorSpellTimer--;
            if (this.mirrorSpellTimer < 0) {
                this.mirrorSpellTimer = 0;
            }

            if (this.damagedTimer == 1 || this.ticks % 1200 == 0) {
                this.mirrorSpellTimer = 3;
                float f = -6.0F;
                int i = 13;

                for (int j = 0; j < 4; j++) {
                    this.mirrorCopyOffsets[0][j] = this.mirrorCopyOffsets[1][j];
                    this.mirrorCopyOffsets[1][j] = new Vec3d(
                        (-6.0F + this.random.nextInt(13)) * 0.5, Math.max(0, this.random.nextInt(6) - 4), (-6.0F + this.random.nextInt(13)) * 0.5
                    );
                }

                for (int k = 0; k < 16; k++) {
                    this.world
                        .addParticle(
                            ParticleTypes.CLOUD,
                            this.x + (this.random.nextDouble() - 0.5) * this.width,
                            this.y + this.random.nextDouble() * this.height,
                            this.z + (this.random.nextDouble() - 0.5) * this.width,
                            0.0,
                            0.0,
                            0.0
                        );
                }

                this.world.playSound(this.x, this.y, this.z, SoundEvents.ENTITY_ILLUSION_ILLAGER_MIRROR_MOVE, this.getSoundCategory(), 1.0F, 1.0F, false);
            } else if (this.damagedTimer == this.damagedTime - 1) {
                this.mirrorSpellTimer = 3;

                for (int l = 0; l < 4; l++) {
                    this.mirrorCopyOffsets[0][l] = this.mirrorCopyOffsets[1][l];
                    this.mirrorCopyOffsets[1][l] = new Vec3d(0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (super.isAlliedTo(entity)) {
            return true;
        } else {
            return entity instanceof LivingEntity && ((LivingEntity)entity).getMobType() == MobType.ILLAGER
                ? this.getTeam() == null && entity.getTeam() == null
                : false;
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d[] getMirrorCopyOffsets(float f) {
        if (this.mirrorSpellTimer <= 0) {
            return this.mirrorCopyOffsets[1];
        }

        double d = (this.mirrorSpellTimer - f) / 3.0F;
        d = Math.pow(d, 0.25);
        Vec3d[] vec3ds = new Vec3d[4];

        for (int i = 0; i < 4; i++) {
            vec3ds[i] = this.mirrorCopyOffsets[1][i].scale(1.0 - d).add(this.mirrorCopyOffsets[0][i].scale(d));
        }

        return vec3ds;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ILLUSION_ILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ILLUSION_ILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ILLUSION_ILLAGER_HURT;
    }

    @Override
    protected SoundEvent getCastSpellSound() {
        return SoundEvents.ENTITY_ILLUSION_ILLAGER_CAST_SPELL;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        AbstractArrowEntity abstractArrowEntity = this.createArrowProjectile(f);
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.height / 3.0F - abstractArrowEntity.y;
        double g = livingEntity.z - this.z;
        double h = MathHelper.sqrt(d * d + g * g);
        abstractArrowEntity.dispense(d, e + h * 0.2F, g, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(abstractArrowEntity);
    }

    protected AbstractArrowEntity createArrowProjectile(float f) {
        ArrowEntity arrowEntity = new ArrowEntity(this.world, this);
        arrowEntity.applyEnchantmentEffects(this, f);
        return arrowEntity;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.isAggressive(1);
    }

    @Override
    public void setAggressive(boolean bl) {
        this.setAggressive(1, bl);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public IllagerEntity.ArmPosition getArmPosition() {
        if (this.isCastingSpell()) {
            return IllagerEntity.ArmPosition.SPELLCASTING;
        } else {
            return this.isAggressive() ? IllagerEntity.ArmPosition.BOW_AND_ARROW : IllagerEntity.ArmPosition.CROSSED;
        }
    }

    class BlindnessSpellGoal extends IllagerSpellcaster.SpellGoal {
        private int targetId;

        private BlindnessSpellGoal() {
        }

        @Override
        public boolean canStart() {
            if (!super.canStart()) {
                return false;
            } else if (IllusionerEntity.this.getAttackTarget() == null) {
                return false;
            } else {
                return IllusionerEntity.this.getAttackTarget().getNetworkId() == this.targetId
                    ? false
                    : IllusionerEntity.this.world.getLocalDifficulty(new BlockPos(IllusionerEntity.this)).isGreaterThan(Difficulty.NORMAL.ordinal());
            }
        }

        @Override
        public void start() {
            super.start();
            this.targetId = IllusionerEntity.this.getAttackTarget().getNetworkId();
        }

        @Override
        protected int getSpellTicks() {
            return 20;
        }

        @Override
        protected int startTimeDelay() {
            return 180;
        }

        @Override
        protected void useSpell() {
            IllusionerEntity.this.getAttackTarget().addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 400));
        }

        @Override
        protected SoundEvent getSoundPrepare() {
            return SoundEvents.ENTITY_ILLUSION_ILLAGER_PREPARE_BLINDNESS;
        }

        @Override
        protected IllagerSpellcaster.Spell getSpell() {
            return IllagerSpellcaster.Spell.BLINDNESS;
        }
    }

    class DisappearSpellGoal extends IllagerSpellcaster.SpellGoal {
        private DisappearSpellGoal() {
        }

        @Override
        public boolean canStart() {
            return !super.canStart() ? false : !IllusionerEntity.this.hasStatusEffect(StatusEffects.INVISIBILITY);
        }

        @Override
        protected int getSpellTicks() {
            return 20;
        }

        @Override
        protected int startTimeDelay() {
            return 340;
        }

        @Override
        protected void useSpell() {
            IllusionerEntity.this.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 1200));
        }

        @Nullable
        @Override
        protected SoundEvent getSoundPrepare() {
            return SoundEvents.ENTITY_ILLUSION_ILLAGER_PREPARE_MIRROR;
        }

        @Override
        protected IllagerSpellcaster.Spell getSpell() {
            return IllagerSpellcaster.Spell.DISAPPEAR;
        }
    }
}


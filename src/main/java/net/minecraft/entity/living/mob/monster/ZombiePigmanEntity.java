package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(
            ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.05, AttributeModifier.C_61314145.ADDITION
        )
        .setSerialized(false);
    private int angerValue;
    private int angerSoundDelay;
    private UUID attackerUuid;

    public ZombiePigmanEntity(EntityType<? extends ZombiePigmanEntity> entityType, World world) {
        super(entityType, world);
        this.setPathfindingPenalty(PathBlockingType.LAVA, 8.0F);
    }

    @Override
    public void setAttacker(@Nullable LivingEntity livingEntity) {
        super.setAttacker(livingEntity);
        if (livingEntity != null) {
            this.attackerUuid = livingEntity.getUuid();
        }
    }

    @Override
    protected void initMoveGoals() {
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.targetSelector.addGoal(1, new ZombiePigmanEntity.RevengeGoal(this));
        this.targetSelector.addGoal(2, new ZombiePigmanEntity.TargetPlayerGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(REINFORCEMENTS_ATTRIBUTE).setBase(0.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(5.0);
    }

    @Override
    protected boolean canConvertInWater() {
        return false;
    }

    @Override
    protected void mobAiTick() {
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        LivingEntity livingEntity = this.getAttacker();
        if (this.isAngry()) {
            if (!this.isBaby() && !entityAttributeInstance.hasModifier(ATTACKING_SPEED_BOOST)) {
                entityAttributeInstance.addModifier(ATTACKING_SPEED_BOOST);
            }

            this.angerValue--;
            LivingEntity livingEntity2 = livingEntity != null ? livingEntity : this.getAttackTarget();
            if (!this.isAngry() && livingEntity2 != null) {
                if (!this.canSee(livingEntity2)) {
                    this.setAttacker(null);
                    this.setAttackTarget(null);
                } else {
                    this.angerValue = this.m_40901299();
                }
            }
        } else if (entityAttributeInstance.hasModifier(ATTACKING_SPEED_BOOST)) {
            entityAttributeInstance.removeModifier(ATTACKING_SPEED_BOOST);
        }

        if (this.angerSoundDelay > 0 && --this.angerSoundDelay == 0) {
            this.playSound(
                SoundEvents.ENTITY_ZOMBIE_PIG_ANGRY, this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F
            );
        }

        if (this.isAngry() && this.attackerUuid != null && livingEntity == null) {
            PlayerEntity playerEntity = this.world.getPlayer(this.attackerUuid);
            this.setAttacker(playerEntity);
            this.attackingPlayer = playerEntity;
            this.playerHitTimer = this.getLastAttackedTime();
        }

        super.mobAiTick();
    }

    public static boolean m_45631636(
        EntityType<ZombiePigmanEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random
    ) {
        return worldAccess.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this) && !worldView.containsFluid(this.getShape());
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putShort("Anger", (short)this.angerValue);
        if (this.attackerUuid != null) {
            nbtCompound.putString("HurtBy", this.attackerUuid.toString());
        } else {
            nbtCompound.putString("HurtBy", "");
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.angerValue = nbtCompound.getShort("Anger");
        String string = nbtCompound.getString("HurtBy");
        if (!string.isEmpty()) {
            this.attackerUuid = UUID.fromString(string);
            PlayerEntity playerEntity = this.world.getPlayer(this.attackerUuid);
            this.setAttacker(playerEntity);
            if (playerEntity != null) {
                this.attackingPlayer = playerEntity;
                this.playerHitTimer = this.getLastAttackedTime();
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        Entity entity = damageSource.getAttacker();
        if (entity instanceof PlayerEntity && !((PlayerEntity)entity).isCreative()) {
            this.m_53275187(entity);
        }

        return super.takeDamage(damageSource, f);
    }

    private boolean m_53275187(Entity entity) {
        if (!this.canSee(entity)) {
            return false;
        }

        this.angerValue = this.m_40901299();
        this.angerSoundDelay = this.random.nextInt(40);
        if (entity instanceof LivingEntity) {
            this.setAttacker((LivingEntity)entity);
        }

        return true;
    }

    private int m_40901299() {
        return 400 + this.random.nextInt(400);
    }

    private boolean isAngry() {
        return this.angerValue > 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ZOMBIE_PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ZOMBIE_PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ZOMBIE_PIG_DEATH;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        return false;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.GOLDEN_SWORD));
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isAngryAt(PlayerEntity playerEntity) {
        return this.isAngry();
    }

    static class RevengeGoal extends net.minecraft.entity.ai.goal.RevengeGoal {
        public RevengeGoal(ZombiePigmanEntity zombiePigmanEntity) {
            super(zombiePigmanEntity);
            this.m_30474081(ZombieEntity.class);
        }

        @Override
        protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
            if (mobEntity instanceof ZombiePigmanEntity && ((ZombiePigmanEntity)mobEntity).m_53275187(livingEntity)) {
                mobEntity.setAttackTarget(livingEntity);
            }
        }
    }

    static class TargetPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
        public TargetPlayerGoal(ZombiePigmanEntity zombiePigmanEntity) {
            super(zombiePigmanEntity, PlayerEntity.class, true);
        }

        @Override
        public boolean canStart() {
            return ((ZombiePigmanEntity)this.mob).isAngry() && super.canStart();
        }
    }
}


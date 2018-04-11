package net.minecraft.entity.living.mob.monster;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.05, 0)
        .setSerialized(false);
    private int angerValue;
    private int angerSoundDelay;
    private UUID attackerUuid;

    public ZombiePigmanEntity(World world) {
        super(EntityType.ZOMBIE_PIGMAN, world);
        this.immuneToFire = true;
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
        this.goalSelector.addGoal(0, new SwimGoal(this));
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
        if (this.isAngry()) {
            if (!this.isBaby() && !entityAttributeInstance.hasModifier(ATTACKING_SPEED_BOOST)) {
                entityAttributeInstance.addModifier(ATTACKING_SPEED_BOOST);
            }

            this.angerValue--;
        } else if (entityAttributeInstance.hasModifier(ATTACKING_SPEED_BOOST)) {
            entityAttributeInstance.removeModifier(ATTACKING_SPEED_BOOST);
        }

        if (this.angerSoundDelay > 0 && --this.angerSoundDelay == 0) {
            this.playSound(
                SoundEvents.ENTITY_ZOMBIE_PIG_ANGRY, this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F
            );
        }

        if (this.angerValue > 0 && this.attackerUuid != null && this.getAttacker() == null) {
            PlayerEntity playerEntity = this.world.getPlayer(this.attackerUuid);
            this.setAttacker(playerEntity);
            this.attackingPlayer = playerEntity;
            this.playerHitTimer = this.getLastAttackedTime();
        }

        super.mobAiTick();
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        return worldAccess.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this, this.getShape()) && worldView.hasNoCollisions(this, this.getShape()) && !worldView.containsFluid(this.getShape());
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "zombie_pigman");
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
            this.getAngryTo(entity);
        }

        return super.takeDamage(damageSource, f);
    }

    private void getAngryTo(Entity entity) {
        this.angerValue = 400 + this.random.nextInt(400);
        this.angerSoundDelay = this.random.nextInt(40);
        if (entity instanceof LivingEntity) {
            this.setAttacker((LivingEntity)entity);
        }
    }

    public boolean isAngry() {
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

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ZOMBIE_PIGMAN;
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

    @Override
    public boolean canBreatheUnderwater() {
        return false;
    }

    static class RevengeGoal extends net.minecraft.entity.ai.goal.RevengeGoal {
        public RevengeGoal(ZombiePigmanEntity zombiePigmanEntity) {
            super(zombiePigmanEntity, true);
        }

        @Override
        protected void setMobEntityTarget(PathFinderMobEntity pathFinderMobEntity, LivingEntity livingEntity) {
            super.setMobEntityTarget(pathFinderMobEntity, livingEntity);
            if (pathFinderMobEntity instanceof ZombiePigmanEntity) {
                ((ZombiePigmanEntity)pathFinderMobEntity).getAngryTo(livingEntity);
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


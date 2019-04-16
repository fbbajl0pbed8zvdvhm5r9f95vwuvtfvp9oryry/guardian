package net.minecraft.entity.living.mob.monster.illager;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_1227692;
import net.minecraft.unmapped.C_3095931;
import net.minecraft.unmapped.C_3178861;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_9609197;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class VindicatorEntity extends IllagerEntity {
    private static final Predicate<Difficulty> f_9019586 = difficulty -> difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD;
    private boolean isJohnny;

    public VindicatorEntity(EntityType<? extends VindicatorEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new VindicatorEntity.C_3911882(this));
        this.goalSelector.addGoal(2, new IllagerEntity.C_9724432(this));
        this.goalSelector.addGoal(3, new C_3095931.C_3893138(this, 10.0F));
        this.goalSelector.addGoal(4, new VindicatorEntity.C_9818285(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, C_3095931.class).m_0133861());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, C_3178861.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(4, new VindicatorEntity.TargetGoal(this));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Override
    protected void mobAiTick() {
        if (!this.isNoAi()) {
            if (((ServerWorld)this.world).m_7571392(new BlockPos(this))) {
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
            } else {
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(false);
            }
        }

        super.mobAiTick();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.35F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(12.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(24.0);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(5.0);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.isJohnny) {
            nbtCompound.putBoolean("Johnny", true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public IllagerEntity.ArmPosition getArmPosition() {
        if (this.m_5066737()) {
            return IllagerEntity.ArmPosition.ATTACKING;
        } else {
            return this.m_2060426() ? IllagerEntity.ArmPosition.f_2216569 : IllagerEntity.ArmPosition.CROSSED;
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Johnny", 99)) {
            this.isJohnny = nbtCompound.getBoolean("Johnny");
        }
    }

    @Override
    public SoundEvent m_5837920() {
        return SoundEvents.f_9072007;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return entityData2;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.m_8653670() == null) {
            this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_AXE));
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

    @Override
    public void setCustomName(@Nullable Text text) {
        super.setCustomName(text);
        if (!this.isJohnny && text != null && text.getString().equals("Johnny")) {
            this.isJohnny = true;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_HURT;
    }

    @Override
    public void m_9948230(int i, boolean bl) {
        ItemStack itemStack = new ItemStack(Items.IRON_AXE);
        C_1227692 c_1227692 = this.m_8653670();
        int j = 1;
        if (i > c_1227692.m_5663454(Difficulty.NORMAL)) {
            j = 2;
        }

        boolean bl2 = this.random.nextFloat() <= c_1227692.m_8864744();
        if (bl2) {
            Map<Enchantment, Integer> map = Maps.newHashMap();
            map.put(Enchantments.SHARPNESS, j);
            EnchantmentHelper.setEnchantments(map, itemStack);
        }

        this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
    }

    static class C_3911882 extends BreakDoorGoal {
        public C_3911882(MobEntity mobEntity) {
            super(mobEntity, 6, VindicatorEntity.f_9019586);
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean shouldContinue() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.mob;
            return vindicatorEntity.m_7319228() && super.shouldContinue();
        }

        @Override
        public boolean canStart() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.mob;
            return vindicatorEntity.m_7319228() && vindicatorEntity.random.nextInt(10) == 0 && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.mob.m_8801491(0);
        }
    }

    class C_9818285 extends MeleeAttackGoal {
        public C_9818285(VindicatorEntity vindicatorEntity) {
            super(vindicatorEntity, 1.0, false);
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            if (this.entity.getMount() instanceof C_9609197) {
                float f = this.entity.getMount().m_2698934() - 0.1F;
                return f * 2.0F * (f * 2.0F) + livingEntity.m_2698934();
            } else {
                return super.getReach(livingEntity);
            }
        }
    }

    static class TargetGoal extends ActiveTargetGoal<LivingEntity> {
        public TargetGoal(VindicatorEntity vindicatorEntity) {
            super(vindicatorEntity, LivingEntity.class, 0, true, true, LivingEntity::canAttack);
        }

        @Override
        public boolean canStart() {
            return ((VindicatorEntity)this.mob).isJohnny && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.mob.m_8801491(0);
        }
    }
}


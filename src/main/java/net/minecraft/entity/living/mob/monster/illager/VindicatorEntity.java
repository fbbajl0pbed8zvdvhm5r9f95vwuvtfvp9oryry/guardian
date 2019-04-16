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
import net.minecraft.unmapped.C_08779115;
import net.minecraft.unmapped.C_22685453;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_35862624;
import net.minecraft.unmapped.C_53420757;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class VindicatorEntity extends IllagerEntity {
    private static final Predicate<Difficulty> f_63985590 = difficulty -> difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD;
    private boolean isJohnny;

    public VindicatorEntity(EntityType<? extends VindicatorEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new VindicatorEntity.C_91566512(this));
        this.goalSelector.addGoal(2, new IllagerEntity.C_23828683(this));
        this.goalSelector.addGoal(3, new C_53420757.C_24270853(this, 10.0F));
        this.goalSelector.addGoal(4, new VindicatorEntity.C_47581901(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, C_53420757.class).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, C_35862624.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(4, new VindicatorEntity.TargetGoal(this));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Override
    protected void mobAiTick() {
        if (!this.isNoAi()) {
            if (((ServerWorld)this.world).m_87713093(new BlockPos(this))) {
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
        if (this.m_65250980()) {
            return IllagerEntity.ArmPosition.ATTACKING;
        } else {
            return this.m_80528931() ? IllagerEntity.ArmPosition.CELEBRATING : IllagerEntity.ArmPosition.CROSSED;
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
    public SoundEvent m_15852964() {
        return SoundEvents.ENTITY_VINDICATOR_CELEBRATE;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return entityData2;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.m_69952107() == null) {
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
    public void m_26849191(int i, boolean bl) {
        ItemStack itemStack = new ItemStack(Items.IRON_AXE);
        C_08779115 c_08779115 = this.m_69952107();
        int j = 1;
        if (i > c_08779115.m_15843373(Difficulty.NORMAL)) {
            j = 2;
        }

        boolean bl2 = this.random.nextFloat() <= c_08779115.m_02037160();
        if (bl2) {
            Map<Enchantment, Integer> map = Maps.newHashMap();
            map.put(Enchantments.SHARPNESS, j);
            EnchantmentHelper.setEnchantments(map, itemStack);
        }

        this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
    }

    class C_47581901 extends MeleeAttackGoal {
        public C_47581901(VindicatorEntity vindicatorEntity) {
            super(vindicatorEntity, 1.0, false);
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            if (this.entity.getMount() instanceof C_22685453) {
                float f = this.entity.getMount().m_64705399() - 0.1F;
                return f * 2.0F * (f * 2.0F) + livingEntity.m_64705399();
            } else {
                return super.getReach(livingEntity);
            }
        }
    }

    static class C_91566512 extends BreakDoorGoal {
        public C_91566512(MobEntity mobEntity) {
            super(mobEntity, 6, VindicatorEntity.f_63985590);
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        }

        @Override
        public boolean shouldContinue() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.mob;
            return vindicatorEntity.m_68664768() && super.shouldContinue();
        }

        @Override
        public boolean canStart() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.mob;
            return vindicatorEntity.m_68664768() && vindicatorEntity.random.nextInt(10) == 0 && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.mob.m_43992679(0);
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
            this.mob.m_43992679(0);
        }
    }
}


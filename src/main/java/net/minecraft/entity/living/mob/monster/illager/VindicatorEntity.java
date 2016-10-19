package net.minecraft.entity.living.mob.monster.illager;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class VindicatorEntity extends MonsterEntity {
    protected static final DataAttribute<Byte> f_15161783 = SyncedData.registerSerializer(VindicatorEntity.class, DataSerializers.BYTE);
    private boolean isJohnny;
    private static final Predicate<Entity> JOHNNY_SELECTOR = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof LivingEntity && ((LivingEntity)entity).canAttack();
        }
    };

    public VindicatorEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, VindicatorEntity.class);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, VindicatorEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(4, new VindicatorEntity.TargetGoal(this));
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
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_15161783, (byte)0);
    }

    @Override
    public MobType getMobType() {
        return MobType.ILLAGER;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.VINDICATION_ILLAGER;
    }

    @Environment(EnvType.CLIENT)
    private boolean m_33371961(int i) {
        int j = this.syncedData.get(f_15161783);
        return (j & i) != 0;
    }

    private void m_90428596(int i, boolean bl) {
        int j = this.syncedData.get(f_15161783);
        if (bl) {
            j |= i;
        } else {
            j &= ~i;
        }

        this.syncedData.set(f_15161783, (byte)(j & 0xFF));
    }

    public void setAggressive(boolean bl) {
        this.m_90428596(1, bl);
        if (this.getEquipment(EquipmentSlot.MAIN_HAND) == ItemStack.EMPTY) {
            this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.m_33371961(1);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.isJohnny) {
            nbtCompound.putBoolean("Johnny", true);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Johnny", 99)) {
            this.isJohnny = nbtCompound.getBoolean("Johnny");
        }
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        EntityData entityData2 = super.initialize(localDifficulty, entityData);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return entityData2;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_AXE));
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        this.setAggressive(this.getAttackTarget() != null);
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
    public void setCustomName(String string) {
        super.setCustomName(string);
        if (!this.isJohnny && "Johnny".equals(string)) {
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
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_HURT;
    }

    static class TargetGoal extends ActiveTargetGoal<LivingEntity> {
        public TargetGoal(VindicatorEntity vindicatorEntity) {
            super(vindicatorEntity, LivingEntity.class, 0, true, true, VindicatorEntity.JOHNNY_SELECTOR);
        }

        @Override
        public boolean canStart() {
            return ((VindicatorEntity)this.mob).isJohnny && super.canStart();
        }
    }
}


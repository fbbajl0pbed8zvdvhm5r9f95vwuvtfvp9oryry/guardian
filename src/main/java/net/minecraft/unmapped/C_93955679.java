package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class C_93955679 extends AnimalEntity {
    private static final DataAttribute<Integer> f_46401750 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> f_58338998 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> f_42894183 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.INTEGER);
    private static final DataAttribute<Byte> f_01849645 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.BYTE);
    private static final DataAttribute<Byte> f_39702270 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.BYTE);
    private static final DataAttribute<Byte> f_42388181 = SyncedData.registerSerializer(C_93955679.class, DataSerializers.BYTE);
    private boolean f_18333750;
    private boolean f_08613898;
    public int f_44239540;
    private double f_85929710;
    private double f_53665410;
    private float f_28508589;
    private float f_67466706;
    private float f_29599271;
    private float f_24119143;
    private float f_50167936;
    private float f_18479590;
    private static final Predicate<ItemEntity> f_17738229 = itemEntity -> {
        Item item = itemEntity.getItem().getItem();
        return (item == Blocks.BAMBOO.asItem() || item == Blocks.CAKE.asItem()) && itemEntity.isAlive() && !itemEntity.hasPickUpDelay();
    };

    public C_93955679(EntityType<? extends C_93955679> entityType, World world) {
        super(entityType, world);
        this.movementControl = new C_93955679.C_68242813(this);
        if (!this.isBaby()) {
            this.setCanPickupLoot(true);
        }
    }

    @Override
    public boolean m_98611243(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        return !this.getEquipment(equipmentSlot).isEmpty() ? false : equipmentSlot == EquipmentSlot.MAIN_HAND && super.m_98611243(itemStack);
    }

    public int m_80433982() {
        return this.syncedData.get(f_46401750);
    }

    public void m_03812656(int i) {
        this.syncedData.set(f_46401750, i);
    }

    public boolean m_60344896() {
        return this.m_95525202(2);
    }

    public boolean m_76466718() {
        return this.m_95525202(8);
    }

    public void m_49070907(boolean bl) {
        this.m_85526632(8, bl);
    }

    public boolean m_46926597() {
        return this.m_95525202(16);
    }

    public void m_14923142(boolean bl) {
        this.m_85526632(16, bl);
    }

    public boolean m_14149457() {
        return this.syncedData.get(f_42894183) > 0;
    }

    public void m_42468636(boolean bl) {
        this.syncedData.set(f_42894183, bl ? 1 : 0);
    }

    private int m_79004506() {
        return this.syncedData.get(f_42894183);
    }

    private void m_92213019(int i) {
        this.syncedData.set(f_42894183, i);
    }

    public void m_53024673(boolean bl) {
        this.m_85526632(2, bl);
        if (!bl) {
            this.m_21289055(0);
        }
    }

    public int m_88371357() {
        return this.syncedData.get(f_58338998);
    }

    public void m_21289055(int i) {
        this.syncedData.set(f_58338998, i);
    }

    public C_93955679.C_94508551 m_12655219() {
        return C_93955679.C_94508551.m_16589121(this.syncedData.get(f_01849645));
    }

    public void m_99523872(C_93955679.C_94508551 c_94508551) {
        if (c_94508551.m_09471436() > 6) {
            c_94508551 = C_93955679.C_94508551.m_45325812(this.random);
        }

        this.syncedData.set(f_01849645, (byte)c_94508551.m_09471436());
    }

    public C_93955679.C_94508551 m_42113263() {
        return C_93955679.C_94508551.m_16589121(this.syncedData.get(f_39702270));
    }

    public void m_01591737(C_93955679.C_94508551 c_94508551) {
        if (c_94508551.m_09471436() > 6) {
            c_94508551 = C_93955679.C_94508551.m_45325812(this.random);
        }

        this.syncedData.set(f_39702270, (byte)c_94508551.m_09471436());
    }

    public boolean m_66361216() {
        return this.m_95525202(4);
    }

    public void m_71370287(boolean bl) {
        this.m_85526632(4, bl);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_46401750, 0);
        this.syncedData.register(f_58338998, 0);
        this.syncedData.register(f_01849645, (byte)0);
        this.syncedData.register(f_39702270, (byte)0);
        this.syncedData.register(f_42388181, (byte)0);
        this.syncedData.register(f_42894183, 0);
    }

    private boolean m_95525202(int i) {
        return (this.syncedData.get(f_42388181) & i) != 0;
    }

    private void m_85526632(int i, boolean bl) {
        byte b = this.syncedData.get(f_42388181);
        if (bl) {
            this.syncedData.set(f_42388181, (byte)(b | i));
        } else {
            this.syncedData.set(f_42388181, (byte)(b & ~i));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putString("MainGene", this.m_12655219().m_67134833());
        nbtCompound.putString("HiddenGene", this.m_42113263().m_67134833());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_99523872(C_93955679.C_94508551.m_41364711(nbtCompound.getString("MainGene")));
        this.m_01591737(C_93955679.C_94508551.m_41364711(nbtCompound.getString("HiddenGene")));
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        C_93955679 c_93955679 = EntityType.PANDA.create(this.world);
        if (passiveEntity instanceof C_93955679) {
            c_93955679.m_68398048(this, (C_93955679)passiveEntity);
        }

        c_93955679.m_94335673();
        return c_93955679;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new C_93955679.C_96955797(this, 2.0));
        this.goalSelector.addGoal(2, new C_93955679.C_35980255(this, 1.0));
        this.goalSelector.addGoal(3, new C_93955679.C_25616805(this, 1.2F, true));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, Ingredient.of(Blocks.BAMBOO.asItem()), false));
        this.goalSelector.addGoal(6, new C_93955679.C_13650432<>(this, PlayerEntity.class, 8.0F, 2.0, 2.0));
        this.goalSelector.addGoal(6, new C_93955679.C_13650432<>(this, MonsterEntity.class, 4.0F, 2.0, 2.0));
        this.goalSelector.addGoal(7, new C_93955679.C_65651503());
        this.goalSelector.addGoal(8, new C_93955679.C_39527082(this));
        this.goalSelector.addGoal(8, new C_93955679.C_36238078(this));
        this.goalSelector.addGoal(9, new C_93955679.C_73206087(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAroundGoal(this));
        this.goalSelector.addGoal(12, new C_93955679.C_77362728(this));
        this.goalSelector.addGoal(13, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(14, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.targetSelector.addGoal(1, new C_93955679.C_89077718(this).m_30474081());
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.15F);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
    }

    public C_93955679.C_94508551 m_40030570() {
        return C_93955679.C_94508551.m_40012699(this.m_12655219(), this.m_42113263());
    }

    public boolean m_34981394() {
        return this.m_40030570() == C_93955679.C_94508551.LAZY;
    }

    public boolean m_63503569() {
        return this.m_40030570() == C_93955679.C_94508551.WORRIED;
    }

    public boolean m_89009368() {
        return this.m_40030570() == C_93955679.C_94508551.PLAYFUL;
    }

    public boolean m_93302020() {
        return this.m_40030570() == C_93955679.C_94508551.WEAK;
    }

    public boolean m_65250980() {
        return this.m_40030570() == C_93955679.C_94508551.AGGRESSIVE;
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        this.playSound(SoundEvents.ENTITY_PANDA_BITE, 1.0F, 1.0F);
        if (!this.m_65250980()) {
            this.f_08613898 = true;
        }

        return super.tryDamage(entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.m_63503569()) {
            if (this.world.isThundering() && !this.isInWater()) {
                this.m_49070907(true);
                this.m_42468636(false);
            } else if (!this.m_14149457()) {
                this.m_49070907(false);
            }
        }

        if (this.getAttackTarget() == null) {
            this.f_18333750 = false;
            this.f_08613898 = false;
        }

        if (this.m_80433982() > 0) {
            if (this.getAttackTarget() != null) {
                this.lookAt(this.getAttackTarget(), 90.0F, 90.0F);
            }

            if (this.m_80433982() == 29 || this.m_80433982() == 14) {
                this.playSound(SoundEvents.ENTITY_PANDA_CANT_BREED, 1.0F, 1.0F);
            }

            this.m_03812656(this.m_80433982() - 1);
        }

        if (this.m_60344896()) {
            this.m_21289055(this.m_88371357() + 1);
            if (this.m_88371357() > 20) {
                this.m_53024673(false);
                this.m_94399635();
            } else if (this.m_88371357() == 1) {
                this.playSound(SoundEvents.ENTITY_PANDA_PRE_SNEEZE, 1.0F, 1.0F);
            }
        }

        if (this.m_66361216()) {
            this.m_69100102();
        } else {
            this.f_44239540 = 0;
        }

        if (this.m_76466718()) {
            this.pitch = 0.0F;
        }

        this.m_29158576();
        this.m_55418628();
        this.m_41218458();
        this.m_54112735();
    }

    public boolean m_78087923() {
        return this.m_63503569() && this.world.isThundering();
    }

    private void m_55418628() {
        if (!this.m_14149457()
            && this.m_76466718()
            && !this.m_78087923()
            && !this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()
            && this.random.nextInt(80) == 1) {
            this.m_42468636(true);
        } else if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty() || !this.m_76466718()) {
            this.m_42468636(false);
        }

        if (this.m_14149457()) {
            this.m_38857134();
            if (!this.world.isClient && this.m_79004506() > 80 && this.random.nextInt(20) == 1) {
                if (this.m_79004506() > 100 && this.m_33455422(this.getEquipment(EquipmentSlot.MAIN_HAND))) {
                    if (!this.world.isClient) {
                        this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                    }

                    this.m_49070907(false);
                }

                this.m_42468636(false);
                return;
            }

            this.m_92213019(this.m_79004506() + 1);
        }
    }

    private void m_38857134() {
        if (this.m_79004506() % 5 == 0) {
            this.playSound(
                SoundEvents.ENTITY_PANDA_EAT, 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F
            );

            for (int i = 0; i < 6; i++) {
                Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, (this.random.nextFloat() - 0.5) * 0.1);
                vec3d = vec3d.rotateX(-this.pitch * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-this.yaw * (float) (Math.PI / 180.0));
                double d = -this.random.nextFloat() * 0.6 - 0.3;
                Vec3d vec3d2 = new Vec3d((this.random.nextFloat() - 0.5) * 0.8, d, 1.0 + (this.random.nextFloat() - 0.5) * 0.4);
                vec3d2 = vec3d2.rotateY(-this.bodyYaw * (float) (Math.PI / 180.0));
                vec3d2 = vec3d2.add(this.x, this.y + this.getEyeHeight() + 1.0, this.z);
                this.world
                    .addParticle(
                        new ItemParticleOptions(ParticleTypes.ITEM, this.getEquipment(EquipmentSlot.MAIN_HAND)),
                        vec3d2.x,
                        vec3d2.y,
                        vec3d2.z,
                        vec3d.x,
                        vec3d.y + 0.05,
                        vec3d.z
                    );
            }
        }
    }

    private void m_29158576() {
        this.f_67466706 = this.f_28508589;
        if (this.m_76466718()) {
            this.f_28508589 = Math.min(1.0F, this.f_28508589 + 0.15F);
        } else {
            this.f_28508589 = Math.max(0.0F, this.f_28508589 - 0.19F);
        }
    }

    private void m_41218458() {
        this.f_24119143 = this.f_29599271;
        if (this.m_46926597()) {
            this.f_29599271 = Math.min(1.0F, this.f_29599271 + 0.15F);
        } else {
            this.f_29599271 = Math.max(0.0F, this.f_29599271 - 0.19F);
        }
    }

    private void m_54112735() {
        this.f_18479590 = this.f_50167936;
        if (this.m_66361216()) {
            this.f_50167936 = Math.min(1.0F, this.f_50167936 + 0.15F);
        } else {
            this.f_50167936 = Math.max(0.0F, this.f_50167936 - 0.19F);
        }
    }

    @Environment(EnvType.CLIENT)
    public float m_83693279(float f) {
        return MathHelper.m_59757993(f, this.f_67466706, this.f_28508589);
    }

    @Environment(EnvType.CLIENT)
    public float m_90319795(float f) {
        return MathHelper.m_59757993(f, this.f_24119143, this.f_29599271);
    }

    @Environment(EnvType.CLIENT)
    public float m_89749673(float f) {
        return MathHelper.m_59757993(f, this.f_18479590, this.f_50167936);
    }

    private void m_69100102() {
        this.f_44239540++;
        if (this.f_44239540 > 32) {
            this.m_71370287(false);
        } else {
            if (!this.world.isClient) {
                if (this.f_44239540 == 1) {
                    this.velocityY = 0.27F;
                    float f = this.yaw * (float) (Math.PI / 180.0);
                    float g = this.isBaby() ? 0.1F : 0.2F;
                    this.velocityX = this.velocityX - MathHelper.sin(f) * g;
                    this.velocityZ = this.velocityZ + MathHelper.cos(f) * g;
                    this.f_85929710 = this.velocityX;
                    this.f_53665410 = this.velocityZ;
                } else if (this.f_44239540 != 7.0F && this.f_44239540 != 15.0F && this.f_44239540 != 23.0F) {
                    this.velocityX = this.f_85929710;
                    this.velocityZ = this.f_53665410;
                } else {
                    if (this.onGround) {
                        this.velocityY = 0.27F;
                    }

                    this.velocityX = 0.0;
                    this.velocityZ = 0.0;
                }
            }
        }
    }

    private void m_94399635() {
        this.world
            .addParticle(
                ParticleTypes.SNEEZE,
                this.x - (this.m_64705399() + 1.0F) * 0.5 * MathHelper.sin(this.bodyYaw * (float) (Math.PI / 180.0)),
                this.y + this.getEyeHeight() - 0.1F,
                this.z + (this.m_64705399() + 1.0F) * 0.5 * MathHelper.cos(this.bodyYaw * (float) (Math.PI / 180.0)),
                this.velocityX,
                0.0,
                this.velocityZ
            );
        this.playSound(SoundEvents.ENTITY_PANDA_SNEEZE, 1.0F, 1.0F);

        for (C_93955679 c_93955679 : this.world.m_64906942(C_93955679.class, this.getShape().expand(10.0))) {
            if (!c_93955679.isBaby() && c_93955679.onGround && !c_93955679.isInWater() && c_93955679.m_20714813()) {
                c_93955679.jump();
            }
        }

        if (!this.world.isClient() && this.random.nextInt(700) == 0 && this.world.getGameRules().getBoolean("doMobLoot")) {
            this.dropItem(Items.SLIME_BALL);
        }
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty() && f_17738229.test(itemEntity)) {
            ItemStack itemStack = itemEntity.getItem();
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
            this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        this.m_49070907(false);
        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        this.m_99523872(C_93955679.C_94508551.m_45325812(this.random));
        this.m_01591737(C_93955679.C_94508551.m_45325812(this.random));
        this.m_94335673();
        if (entityData instanceof C_93955679.C_02144252) {
            if (this.random.nextInt(5) == 0) {
                this.setBreedingAge(-24000);
            }
        } else {
            entityData = new C_93955679.C_02144252();
        }

        return entityData;
    }

    public void m_68398048(C_93955679 c_93955679, @Nullable C_93955679 c_939556792) {
        if (c_939556792 == null) {
            if (this.random.nextBoolean()) {
                this.m_99523872(c_93955679.m_27366831());
                this.m_01591737(C_93955679.C_94508551.m_45325812(this.random));
            } else {
                this.m_99523872(C_93955679.C_94508551.m_45325812(this.random));
                this.m_01591737(c_93955679.m_27366831());
            }
        } else if (this.random.nextBoolean()) {
            this.m_99523872(c_93955679.m_27366831());
            this.m_01591737(c_939556792.m_27366831());
        } else {
            this.m_99523872(c_939556792.m_27366831());
            this.m_01591737(c_93955679.m_27366831());
        }

        if (this.random.nextInt(32) == 0) {
            this.m_99523872(C_93955679.C_94508551.m_45325812(this.random));
        }

        if (this.random.nextInt(32) == 0) {
            this.m_01591737(C_93955679.C_94508551.m_45325812(this.random));
        }
    }

    private C_93955679.C_94508551 m_27366831() {
        return this.random.nextBoolean() ? this.m_12655219() : this.m_42113263();
    }

    public void m_94335673() {
        if (this.m_93302020()) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        }

        if (this.m_34981394()) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.07F);
        }
    }

    private void m_24475398() {
        if (!this.isInWater()) {
            this.setForwardsSpeed(0.0F);
            this.getNavigation().stop();
            this.m_49070907(true);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() instanceof SpawnEggItem) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (this.m_78087923()) {
            return false;
        }

        if (this.m_46926597()) {
            this.m_14923142(false);
            return true;
        }

        if (this.isBreedingItem(itemStack)) {
            if (this.getAttackTarget() != null) {
                this.f_18333750 = true;
            }

            if (this.isBaby()) {
                this.eat(playerEntity, itemStack);
                this.growUp((int)(-this.getBreedingAge() / 20 * 0.1F), true);
            } else if (!this.world.isClient && this.getBreedingAge() == 0 && this.canEat()) {
                this.eat(playerEntity, itemStack);
                this.lovePlayer(playerEntity);
            } else {
                if (this.world.isClient || this.m_76466718() || this.isInWater()) {
                    return false;
                }

                this.m_24475398();
                this.m_42468636(true);
                ItemStack itemStack2 = this.getEquipment(EquipmentSlot.MAIN_HAND);
                if (!itemStack2.isEmpty() && !playerEntity.abilities.creativeMode) {
                    this.dropItem(itemStack2);
                }

                this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(itemStack.getItem(), 1));
                this.eat(playerEntity, itemStack);
            }

            return true;
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.m_65250980()) {
            return SoundEvents.ENTITY_PANDA_AGGRESSIVE_AMBIENT;
        } else {
            return this.m_63503569() ? SoundEvents.ENTITY_PANDA_WORRIED_AMBIENT : SoundEvents.ENTITY_PANDA_AMBIENT;
        }
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_PANDA_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Blocks.BAMBOO.asItem();
    }

    private boolean m_33455422(ItemStack itemStack) {
        return this.isBreedingItem(itemStack) || itemStack.getItem() == Blocks.CAKE.asItem();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PANDA_DEATH;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_PANDA_HURT;
    }

    public boolean m_20714813() {
        return !this.m_46926597() && !this.m_78087923() && !this.m_14149457() && !this.m_66361216() && !this.m_76466718();
    }

    static class C_02144252 implements EntityData {
        private C_02144252() {
        }
    }

    static class C_13650432<T extends LivingEntity> extends FleeEntityGoal<T> {
        private final C_93955679 f_19302256;

        public C_13650432(C_93955679 c_93955679, Class<T> class_, float f, double d, double e) {
            super(c_93955679, class_, f, d, e, EntityFilter.NOT_SPECTATOR::test);
            this.f_19302256 = c_93955679;
        }

        @Override
        public boolean canStart() {
            return this.f_19302256.m_63503569() && this.f_19302256.m_20714813() && super.canStart();
        }
    }

    static class C_25616805 extends MeleeAttackGoal {
        private final C_93955679 f_59526217;

        public C_25616805(C_93955679 c_93955679, double d, boolean bl) {
            super(c_93955679, d, bl);
            this.f_59526217 = c_93955679;
        }

        @Override
        public boolean canStart() {
            return this.f_59526217.m_20714813() && super.canStart();
        }
    }

    static class C_35980255 extends AnimalBreedGoal {
        private static final C_33411697 f_19916924 = new C_33411697().m_19840068(8.0).m_80974451().m_43016773();
        private final C_93955679 f_89823219;
        private int f_36211633;

        public C_35980255(C_93955679 c_93955679, double d) {
            super(c_93955679, d);
            this.f_89823219 = c_93955679;
        }

        @Override
        public boolean canStart() {
            if (!super.canStart() || this.f_89823219.m_80433982() != 0) {
                return false;
            }

            if (!this.m_87660305()) {
                if (this.f_36211633 <= this.f_89823219.ticks) {
                    this.f_89823219.m_03812656(32);
                    this.f_36211633 = this.f_89823219.ticks + 600;
                    if (this.f_89823219.isLocallyControlled()) {
                        PlayerEntity playerEntity = this.world.m_92979777(f_19916924, this.f_89823219);
                        this.f_89823219.setAttackTarget(playerEntity);
                    }
                }

                return false;
            } else {
                return true;
            }
        }

        private boolean m_87660305() {
            BlockPos blockPos = new BlockPos(this.f_89823219);
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 8; j++) {
                    for (int k = 0; k <= j; k = k > 0 ? -k : 1 - k) {
                        for (int l = k < j && k > -j ? j : 0; l <= j; l = l > 0 ? -l : 1 - l) {
                            mutable.set(blockPos).move(k, i, l);
                            if (this.world.getBlockState(mutable).getBlock() == Blocks.BAMBOO) {
                                return true;
                            }
                        }
                    }
                }
            }

            return false;
        }
    }

    static class C_36238078 extends Goal {
        private final C_93955679 f_94823074;

        public C_36238078(C_93955679 c_93955679) {
            this.f_94823074 = c_93955679;
        }

        @Override
        public boolean canStart() {
            if (this.f_94823074.isBaby() && this.f_94823074.m_20714813()) {
                return this.f_94823074.m_93302020() && this.f_94823074.random.nextInt(500) == 1 ? true : this.f_94823074.random.nextInt(6000) == 1;
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            return false;
        }

        @Override
        public void start() {
            this.f_94823074.m_53024673(true);
        }
    }

    static class C_39527082 extends Goal {
        private final C_93955679 f_52026765;
        private int f_02577309;

        public C_39527082(C_93955679 c_93955679) {
            this.f_52026765 = c_93955679;
        }

        @Override
        public boolean canStart() {
            return this.f_02577309 < this.f_52026765.ticks
                && this.f_52026765.m_34981394()
                && this.f_52026765.m_20714813()
                && this.f_52026765.random.nextInt(400) == 1;
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_52026765.isInWater() && (this.f_52026765.m_34981394() || this.f_52026765.random.nextInt(600) != 1)
                ? this.f_52026765.random.nextInt(2000) != 1
                : false;
        }

        @Override
        public void start() {
            this.f_52026765.m_14923142(true);
            this.f_02577309 = 0;
        }

        @Override
        public void stop() {
            this.f_52026765.m_14923142(false);
            this.f_02577309 = this.f_52026765.ticks + 200;
        }
    }

    class C_65651503 extends Goal {
        private int f_68601999;

        public C_65651503() {
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            if (this.f_68601999 <= C_93955679.this.ticks
                && !C_93955679.this.isBaby()
                && !C_93955679.this.isInWater()
                && C_93955679.this.m_20714813()
                && C_93955679.this.m_80433982() <= 0) {
                List<ItemEntity> list = C_93955679.this.world
                    .m_07436051(ItemEntity.class, C_93955679.this.getShape().grown(6.0, 6.0, 6.0), C_93955679.f_17738229);
                return !list.isEmpty() || !C_93955679.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            return !C_93955679.this.isInWater() && (C_93955679.this.m_34981394() || C_93955679.this.random.nextInt(600) != 1)
                ? C_93955679.this.random.nextInt(2000) != 1
                : false;
        }

        @Override
        public void tick() {
            if (!C_93955679.this.m_76466718() && !C_93955679.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_93955679.this.m_24475398();
            }
        }

        @Override
        public void start() {
            List<ItemEntity> list = C_93955679.this.world.m_07436051(ItemEntity.class, C_93955679.this.getShape().grown(8.0, 8.0, 8.0), C_93955679.f_17738229);
            if (!list.isEmpty() && C_93955679.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_93955679.this.getNavigation().moveTo(list.get(0), 1.2F);
            } else if (!C_93955679.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_93955679.this.m_24475398();
            }

            this.f_68601999 = 0;
        }

        @Override
        public void stop() {
            ItemStack itemStack = C_93955679.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                C_93955679.this.dropItem(itemStack);
                C_93955679.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                int i = C_93955679.this.m_34981394() ? C_93955679.this.random.nextInt(50) + 10 : C_93955679.this.random.nextInt(150) + 10;
                this.f_68601999 = C_93955679.this.ticks + i * 20;
            }

            C_93955679.this.m_49070907(false);
        }
    }

    static class C_68242813 extends MovementControl {
        private final C_93955679 f_54091943;

        public C_68242813(C_93955679 c_93955679) {
            super(c_93955679);
            this.f_54091943 = c_93955679;
        }

        @Override
        public void tick() {
            if (this.f_54091943.m_20714813()) {
                super.tick();
            }
        }
    }

    static class C_73206087 extends LookAtEntityGoal {
        private final C_93955679 f_93640129;

        public C_73206087(C_93955679 c_93955679, Class<? extends LivingEntity> class_, float f) {
            super(c_93955679, class_, f);
            this.f_93640129 = c_93955679;
        }

        @Override
        public boolean canStart() {
            return this.f_93640129.m_20714813() && super.canStart();
        }
    }

    static class C_77362728 extends Goal {
        private final C_93955679 f_79782792;

        public C_77362728(C_93955679 c_93955679) {
            this.f_79782792 = c_93955679;
            this.setControls(7);
        }

        @Override
        public boolean canStart() {
            if ((this.f_79782792.isBaby() || this.f_79782792.m_89009368()) && this.f_79782792.onGround) {
                if (!this.f_79782792.m_20714813()) {
                    return false;
                }

                float f = this.f_79782792.yaw * (float) (Math.PI / 180.0);
                int i = 0;
                int j = 0;
                float g = -MathHelper.sin(f);
                float h = MathHelper.cos(f);
                if (Math.abs(g) > 0.5) {
                    i = (int)(i + g / Math.abs(g));
                }

                if (Math.abs(h) > 0.5) {
                    j = (int)(j + h / Math.abs(h));
                }

                if (this.f_79782792.world.getBlockState(new BlockPos(this.f_79782792).add(i, -1, j)).isAir()) {
                    return true;
                } else {
                    return this.f_79782792.m_89009368() && this.f_79782792.random.nextInt(60) == 1 ? true : this.f_79782792.random.nextInt(500) == 1;
                }
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            return false;
        }

        @Override
        public void start() {
            this.f_79782792.m_71370287(true);
        }

        @Override
        public boolean canStop() {
            return false;
        }
    }

    static class C_89077718 extends RevengeGoal {
        private final C_93955679 f_32435206;

        public C_89077718(C_93955679 c_93955679, Class<?>... classs) {
            super(c_93955679, classs);
            this.f_32435206 = c_93955679;
        }

        @Override
        public boolean shouldContinue() {
            if (!this.f_32435206.f_18333750 && !this.f_32435206.f_08613898) {
                return super.shouldContinue();
            }

            this.f_32435206.setAttackTarget(null);
            return false;
        }

        @Override
        protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
            if (mobEntity instanceof C_93955679 && ((C_93955679)mobEntity).m_65250980()) {
                mobEntity.setAttackTarget(livingEntity);
            }
        }
    }

    public enum C_94508551 {
        NORMAL(0, "normal", false),
        LAZY(1, "lazy", false),
        WORRIED(2, "worried", false),
        PLAYFUL(3, "playful", false),
        BROWN(4, "brown", true),
        WEAK(5, "weak", true),
        AGGRESSIVE(6, "aggressive", false);

        private static final C_93955679.C_94508551[] f_45676124 = Arrays.stream(values())
            .sorted(Comparator.comparingInt(C_93955679.C_94508551::m_09471436))
            .toArray(C_93955679.C_94508551[]::new);
        private final int f_95040156;
        private final String f_67741335;
        private final boolean f_22158483;

        C_94508551(int i, String string, boolean bl) {
            this.f_95040156 = i;
            this.f_67741335 = string;
            this.f_22158483 = bl;
        }

        public int m_09471436() {
            return this.f_95040156;
        }

        public String m_67134833() {
            return this.f_67741335;
        }

        public boolean m_76154810() {
            return this.f_22158483;
        }

        private static C_93955679.C_94508551 m_40012699(C_93955679.C_94508551 c_94508551, C_93955679.C_94508551 c_945085512) {
            if (c_94508551.m_76154810()) {
                return c_94508551 == c_945085512 ? c_94508551 : NORMAL;
            } else {
                return c_94508551;
            }
        }

        public static C_93955679.C_94508551 m_16589121(int i) {
            if (i < 0 || i >= f_45676124.length) {
                i = 0;
            }

            return f_45676124[i];
        }

        public static C_93955679.C_94508551 m_41364711(String string) {
            for (C_93955679.C_94508551 c_94508551 : values()) {
                if (c_94508551.f_67741335.equals(string)) {
                    return c_94508551;
                }
            }

            return NORMAL;
        }

        public static C_93955679.C_94508551 m_45325812(Random random) {
            int i = random.nextInt(16);
            if (i == 0) {
                return LAZY;
            } else if (i == 1) {
                return WORRIED;
            } else if (i == 2) {
                return PLAYFUL;
            } else if (i == 4) {
                return AGGRESSIVE;
            } else if (i < 9) {
                return WEAK;
            } else {
                return i < 11 ? BROWN : NORMAL;
            }
        }
    }

    static class C_96955797 extends EscapeDangerGoal {
        private final C_93955679 f_48926563;

        public C_96955797(C_93955679 c_93955679, double d) {
            super(c_93955679, d);
            this.f_48926563 = c_93955679;
        }

        @Override
        public boolean canStart() {
            if (!this.f_48926563.isOnFire()) {
                return false;
            } else {
                BlockPos blockPos = this.locateNearestWater(this.entity.world, this.entity, 5, 4);
                if (blockPos != null) {
                    this.targetX = blockPos.getX();
                    this.targetY = blockPos.getY();
                    this.targetZ = blockPos.getZ();
                    return true;
                } else {
                    return this.findTarget();
                }
            }
        }

        @Override
        public boolean shouldContinue() {
            if (this.f_48926563.m_76466718()) {
                this.f_48926563.getNavigation().stop();
                return false;
            } else {
                return super.shouldContinue();
            }
        }
    }
}


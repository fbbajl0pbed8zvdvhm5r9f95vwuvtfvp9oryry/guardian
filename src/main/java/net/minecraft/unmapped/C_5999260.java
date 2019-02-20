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

public class C_5999260 extends AnimalEntity {
    private static final DataAttribute<Integer> f_4964501 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> f_7516049 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> f_0972175 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.INTEGER);
    private static final DataAttribute<Byte> f_8721103 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.BYTE);
    private static final DataAttribute<Byte> f_1984654 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.BYTE);
    private static final DataAttribute<Byte> f_1098424 = SyncedData.registerSerializer(C_5999260.class, DataSerializers.BYTE);
    private boolean f_6254135;
    private boolean f_0535447;
    public int f_3220230;
    private double f_6113632;
    private double f_0066365;
    private float f_8509557;
    private float f_3435870;
    private float f_0157335;
    private float f_6775143;
    private float f_1279442;
    private float f_1443515;
    private static final Predicate<ItemEntity> f_4418669 = itemEntity -> {
        Item item = itemEntity.getItem().getItem();
        return (item == Blocks.BAMBOO.asItem() || item == Blocks.CAKE.asItem()) && itemEntity.isAlive() && !itemEntity.hasPickUpDelay();
    };

    public C_5999260(EntityType<? extends C_5999260> entityType, World world) {
        super(entityType, world);
        this.movementControl = new C_5999260.C_7221784(this);
        if (!this.isBaby()) {
            this.setCanPickupLoot(true);
        }
    }

    @Override
    public boolean m_5148894(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        return !this.getEquipment(equipmentSlot).isEmpty() ? false : equipmentSlot == EquipmentSlot.MAIN_HAND && super.m_5148894(itemStack);
    }

    public int m_9365168() {
        return this.syncedData.get(f_4964501);
    }

    public void m_2117568(int i) {
        this.syncedData.set(f_4964501, i);
    }

    public boolean m_9152384() {
        return this.m_8569303(2);
    }

    public boolean m_3569526() {
        return this.m_8569303(8);
    }

    public void m_1233366(boolean bl) {
        this.m_5490531(8, bl);
    }

    public boolean m_0616225() {
        return this.m_8569303(16);
    }

    public void m_8356382(boolean bl) {
        this.m_5490531(16, bl);
    }

    public boolean m_9037079() {
        return this.syncedData.get(f_0972175) > 0;
    }

    public void m_7746857(boolean bl) {
        this.syncedData.set(f_0972175, bl ? 1 : 0);
    }

    private int m_1334786() {
        return this.syncedData.get(f_0972175);
    }

    private void m_1328801(int i) {
        this.syncedData.set(f_0972175, i);
    }

    public void m_8066523(boolean bl) {
        this.m_5490531(2, bl);
        if (!bl) {
            this.m_1867969(0);
        }
    }

    public int m_5667345() {
        return this.syncedData.get(f_7516049);
    }

    public void m_1867969(int i) {
        this.syncedData.set(f_7516049, i);
    }

    public C_5999260.C_1414314 m_8716495() {
        return C_5999260.C_1414314.m_2075095(this.syncedData.get(f_8721103));
    }

    public void m_3568564(C_5999260.C_1414314 c_1414314) {
        if (c_1414314.m_8101395() > 6) {
            c_1414314 = C_5999260.C_1414314.m_5766328(this.random);
        }

        this.syncedData.set(f_8721103, (byte)c_1414314.m_8101395());
    }

    public C_5999260.C_1414314 m_9943920() {
        return C_5999260.C_1414314.m_2075095(this.syncedData.get(f_1984654));
    }

    public void m_8230535(C_5999260.C_1414314 c_1414314) {
        if (c_1414314.m_8101395() > 6) {
            c_1414314 = C_5999260.C_1414314.m_5766328(this.random);
        }

        this.syncedData.set(f_1984654, (byte)c_1414314.m_8101395());
    }

    public boolean m_9220707() {
        return this.m_8569303(4);
    }

    public void m_1879699(boolean bl) {
        this.m_5490531(4, bl);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_4964501, 0);
        this.syncedData.register(f_7516049, 0);
        this.syncedData.register(f_8721103, (byte)0);
        this.syncedData.register(f_1984654, (byte)0);
        this.syncedData.register(f_1098424, (byte)0);
        this.syncedData.register(f_0972175, 0);
    }

    private boolean m_8569303(int i) {
        return (this.syncedData.get(f_1098424) & i) != 0;
    }

    private void m_5490531(int i, boolean bl) {
        byte b = this.syncedData.get(f_1098424);
        if (bl) {
            this.syncedData.set(f_1098424, (byte)(b | i));
        } else {
            this.syncedData.set(f_1098424, (byte)(b & ~i));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putString("MainGene", this.m_8716495().m_9808098());
        nbtCompound.putString("HiddenGene", this.m_9943920().m_9808098());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.m_3568564(C_5999260.C_1414314.m_5403889(nbtCompound.getString("MainGene")));
        this.m_8230535(C_5999260.C_1414314.m_5403889(nbtCompound.getString("HiddenGene")));
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        C_5999260 c_5999260 = EntityType.f_2876185.create(this.world);
        if (passiveEntity instanceof C_5999260) {
            c_5999260.m_0152108(this, (C_5999260)passiveEntity);
        }

        c_5999260.m_5525076();
        return c_5999260;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new C_5999260.C_5494795(this, 2.0));
        this.goalSelector.addGoal(2, new C_5999260.C_0285395(this, 1.0));
        this.goalSelector.addGoal(3, new C_5999260.C_5750526(this, 1.2F, true));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, Ingredient.of(Blocks.BAMBOO.asItem()), false));
        this.goalSelector.addGoal(6, new C_5999260.C_6350435<>(this, PlayerEntity.class, 8.0F, 2.0, 2.0));
        this.goalSelector.addGoal(6, new C_5999260.C_6350435<>(this, MonsterEntity.class, 4.0F, 2.0, 2.0));
        this.goalSelector.addGoal(7, new C_5999260.C_9982815());
        this.goalSelector.addGoal(8, new C_5999260.C_7273290(this));
        this.goalSelector.addGoal(8, new C_5999260.C_4784927(this));
        this.goalSelector.addGoal(9, new C_5999260.C_8948353(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAroundGoal(this));
        this.goalSelector.addGoal(12, new C_5999260.C_2736104(this));
        this.goalSelector.addGoal(13, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(14, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.targetSelector.addGoal(1, new C_5999260.C_1838968(this).m_0133861());
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.15F);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
    }

    public C_5999260.C_1414314 m_6212121() {
        return C_5999260.C_1414314.m_0275296(this.m_8716495(), this.m_9943920());
    }

    public boolean m_0603551() {
        return this.m_6212121() == C_5999260.C_1414314.f_7688754;
    }

    public boolean m_1758979() {
        return this.m_6212121() == C_5999260.C_1414314.f_2325089;
    }

    public boolean m_9256107() {
        return this.m_6212121() == C_5999260.C_1414314.f_6950223;
    }

    public boolean m_4749744() {
        return this.m_6212121() == C_5999260.C_1414314.f_7710437;
    }

    public boolean m_5066737() {
        return this.m_6212121() == C_5999260.C_1414314.f_7432946;
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        this.playSound(SoundEvents.f_3102677, 1.0F, 1.0F);
        if (!this.m_5066737()) {
            this.f_0535447 = true;
        }

        return super.tryDamage(entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.m_1758979()) {
            if (this.world.isThundering() && !this.isInWater()) {
                this.m_1233366(true);
                this.m_7746857(false);
            } else if (!this.m_9037079()) {
                this.m_1233366(false);
            }
        }

        if (this.getAttackTarget() == null) {
            this.f_6254135 = false;
            this.f_0535447 = false;
        }

        if (this.m_9365168() > 0) {
            if (this.getAttackTarget() != null) {
                this.lookAt(this.getAttackTarget(), 90.0F, 90.0F);
            }

            if (this.m_9365168() == 29 || this.m_9365168() == 14) {
                this.playSound(SoundEvents.f_7712111, 1.0F, 1.0F);
            }

            this.m_2117568(this.m_9365168() - 1);
        }

        if (this.m_9152384()) {
            this.m_1867969(this.m_5667345() + 1);
            if (this.m_5667345() > 20) {
                this.m_8066523(false);
                this.m_8374905();
            } else if (this.m_5667345() == 1) {
                this.playSound(SoundEvents.f_8106625, 1.0F, 1.0F);
            }
        }

        if (this.m_9220707()) {
            this.m_1279260();
        } else {
            this.f_3220230 = 0;
        }

        if (this.m_3569526()) {
            this.pitch = 0.0F;
        }

        this.m_1899118();
        this.m_7393573();
        this.m_7606085();
        this.m_6127048();
    }

    public boolean m_9307756() {
        return this.m_1758979() && this.world.isThundering();
    }

    private void m_7393573() {
        if (!this.m_9037079() && this.m_3569526() && !this.m_9307756() && !this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty() && this.random.nextInt(80) == 1
            )
         {
            this.m_7746857(true);
        } else if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty() || !this.m_3569526()) {
            this.m_7746857(false);
        }

        if (this.m_9037079()) {
            this.m_3861025();
            if (!this.world.isClient && this.m_1334786() > 80 && this.random.nextInt(20) == 1) {
                if (this.m_1334786() > 100 && this.m_9421427(this.getEquipment(EquipmentSlot.MAIN_HAND))) {
                    if (!this.world.isClient) {
                        this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                    }

                    this.m_1233366(false);
                }

                this.m_7746857(false);
                return;
            }

            this.m_1328801(this.m_1334786() + 1);
        }
    }

    private void m_3861025() {
        if (this.m_1334786() % 5 == 0) {
            this.playSound(SoundEvents.f_1423642, 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);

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

    private void m_1899118() {
        this.f_3435870 = this.f_8509557;
        if (this.m_3569526()) {
            this.f_8509557 = Math.min(1.0F, this.f_8509557 + 0.15F);
        } else {
            this.f_8509557 = Math.max(0.0F, this.f_8509557 - 0.19F);
        }
    }

    private void m_7606085() {
        this.f_6775143 = this.f_0157335;
        if (this.m_0616225()) {
            this.f_0157335 = Math.min(1.0F, this.f_0157335 + 0.15F);
        } else {
            this.f_0157335 = Math.max(0.0F, this.f_0157335 - 0.19F);
        }
    }

    private void m_6127048() {
        this.f_1443515 = this.f_1279442;
        if (this.m_9220707()) {
            this.f_1279442 = Math.min(1.0F, this.f_1279442 + 0.15F);
        } else {
            this.f_1279442 = Math.max(0.0F, this.f_1279442 - 0.19F);
        }
    }

    @Environment(EnvType.CLIENT)
    public float m_3565618(float f) {
        return MathHelper.m_0266501(f, this.f_3435870, this.f_8509557);
    }

    @Environment(EnvType.CLIENT)
    public float m_1783007(float f) {
        return MathHelper.m_0266501(f, this.f_6775143, this.f_0157335);
    }

    @Environment(EnvType.CLIENT)
    public float m_3435390(float f) {
        return MathHelper.m_0266501(f, this.f_1443515, this.f_1279442);
    }

    private void m_1279260() {
        this.f_3220230++;
        if (this.f_3220230 > 32) {
            this.m_1879699(false);
        } else {
            if (!this.world.isClient) {
                if (this.f_3220230 == 1) {
                    this.velocityY = 0.27F;
                    float f = this.yaw * (float) (Math.PI / 180.0);
                    float g = this.isBaby() ? 0.1F : 0.2F;
                    this.velocityX = this.velocityX - MathHelper.sin(f) * g;
                    this.velocityZ = this.velocityZ + MathHelper.cos(f) * g;
                    this.f_6113632 = this.velocityX;
                    this.f_0066365 = this.velocityZ;
                } else if (this.f_3220230 != 7.0F && this.f_3220230 != 15.0F && this.f_3220230 != 23.0F) {
                    this.velocityX = this.f_6113632;
                    this.velocityZ = this.f_0066365;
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

    private void m_8374905() {
        this.world
            .addParticle(
                ParticleTypes.f_6323916,
                this.x - (this.m_2698934() + 1.0F) * 0.5 * MathHelper.sin(this.bodyYaw * (float) (Math.PI / 180.0)),
                this.y + this.getEyeHeight() - 0.1F,
                this.z + (this.m_2698934() + 1.0F) * 0.5 * MathHelper.cos(this.bodyYaw * (float) (Math.PI / 180.0)),
                this.velocityX,
                0.0,
                this.velocityZ
            );
        this.playSound(SoundEvents.f_9389481, 1.0F, 1.0F);

        for (C_5999260 c_5999260 : this.world.m_8025410(C_5999260.class, this.getShape().expand(10.0))) {
            if (!c_5999260.isBaby() && c_5999260.onGround && !c_5999260.isInWater() && c_5999260.m_0689644()) {
                c_5999260.jump();
            }
        }

        if (!this.world.isClient() && this.random.nextInt(700) == 0 && this.world.getGameRules().getBoolean("doMobLoot")) {
            this.dropItem(Items.SLIME_BALL);
        }
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty() && f_4418669.test(itemEntity)) {
            ItemStack itemStack = itemEntity.getItem();
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
            this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        this.m_1233366(false);
        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
        this.m_3568564(C_5999260.C_1414314.m_5766328(this.random));
        this.m_8230535(C_5999260.C_1414314.m_5766328(this.random));
        this.m_5525076();
        if (entityData instanceof C_5999260.C_7799891) {
            if (this.random.nextInt(5) == 0) {
                this.setBreedingAge(-24000);
            }
        } else {
            entityData = new C_5999260.C_7799891();
        }

        return entityData;
    }

    public void m_0152108(C_5999260 c_5999260, @Nullable C_5999260 c_59992602) {
        if (c_59992602 == null) {
            if (this.random.nextBoolean()) {
                this.m_3568564(c_5999260.m_1222775());
                this.m_8230535(C_5999260.C_1414314.m_5766328(this.random));
            } else {
                this.m_3568564(C_5999260.C_1414314.m_5766328(this.random));
                this.m_8230535(c_5999260.m_1222775());
            }
        } else if (this.random.nextBoolean()) {
            this.m_3568564(c_5999260.m_1222775());
            this.m_8230535(c_59992602.m_1222775());
        } else {
            this.m_3568564(c_59992602.m_1222775());
            this.m_8230535(c_5999260.m_1222775());
        }

        if (this.random.nextInt(32) == 0) {
            this.m_3568564(C_5999260.C_1414314.m_5766328(this.random));
        }

        if (this.random.nextInt(32) == 0) {
            this.m_8230535(C_5999260.C_1414314.m_5766328(this.random));
        }
    }

    private C_5999260.C_1414314 m_1222775() {
        return this.random.nextBoolean() ? this.m_8716495() : this.m_9943920();
    }

    public void m_5525076() {
        if (this.m_4749744()) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        }

        if (this.m_0603551()) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.07F);
        }
    }

    private void m_7596122() {
        if (!this.isInWater()) {
            this.setForwardsSpeed(0.0F);
            this.getNavigation().stop();
            this.m_1233366(true);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() instanceof SpawnEggItem) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (this.m_9307756()) {
            return false;
        }

        if (this.m_0616225()) {
            this.m_8356382(false);
            return true;
        }

        if (this.isBreedingItem(itemStack)) {
            if (this.getAttackTarget() != null) {
                this.f_6254135 = true;
            }

            if (this.isBaby()) {
                this.eat(playerEntity, itemStack);
                this.growUp((int)(-this.getBreedingAge() / 20 * 0.1F), true);
            } else if (!this.world.isClient && this.getBreedingAge() == 0 && this.canEat()) {
                this.eat(playerEntity, itemStack);
                this.lovePlayer(playerEntity);
            } else {
                if (this.world.isClient || this.m_3569526() || this.isInWater()) {
                    return false;
                }

                this.m_7596122();
                this.m_7746857(true);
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
        if (this.m_5066737()) {
            return SoundEvents.f_2960161;
        } else {
            return this.m_1758979() ? SoundEvents.f_6789092 : SoundEvents.f_2677887;
        }
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.f_2636450, 0.15F, 1.0F);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Blocks.BAMBOO.asItem();
    }

    private boolean m_9421427(ItemStack itemStack) {
        return this.isBreedingItem(itemStack) || itemStack.getItem() == Blocks.CAKE.asItem();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.f_1483894;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.f_8153158;
    }

    public boolean m_0689644() {
        return !this.m_0616225() && !this.m_9307756() && !this.m_9037079() && !this.m_9220707() && !this.m_3569526();
    }

    static class C_0285395 extends AnimalBreedGoal {
        private static final C_8688443 f_1677595 = new C_8688443().m_6070274(8.0).m_0961017().m_4883603();
        private final C_5999260 f_3180757;
        private int f_5336145;

        public C_0285395(C_5999260 c_5999260, double d) {
            super(c_5999260, d);
            this.f_3180757 = c_5999260;
        }

        @Override
        public boolean canStart() {
            if (!super.canStart() || this.f_3180757.m_9365168() != 0) {
                return false;
            }

            if (!this.m_9422632()) {
                if (this.f_5336145 <= this.f_3180757.ticks) {
                    this.f_3180757.m_2117568(32);
                    this.f_5336145 = this.f_3180757.ticks + 600;
                    if (this.f_3180757.isLocallyControlled()) {
                        PlayerEntity playerEntity = this.world.m_2756170(f_1677595, this.f_3180757);
                        this.f_3180757.setAttackTarget(playerEntity);
                    }
                }

                return false;
            } else {
                return true;
            }
        }

        private boolean m_9422632() {
            BlockPos blockPos = new BlockPos(this.f_3180757);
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

    public enum C_1414314 {
        f_8824659(0, "normal", false),
        f_7688754(1, "lazy", false),
        f_2325089(2, "worried", false),
        f_6950223(3, "playful", false),
        f_9417182(4, "brown", true),
        f_7710437(5, "weak", true),
        f_7432946(6, "aggressive", false);

        private static final C_5999260.C_1414314[] f_2292055 = Arrays.stream(values())
            .sorted(Comparator.comparingInt(C_5999260.C_1414314::m_8101395))
            .toArray(C_5999260.C_1414314[]::new);
        private final int f_1006675;
        private final String f_3320651;
        private final boolean f_7456178;

        C_1414314(int i, String string, boolean bl) {
            this.f_1006675 = i;
            this.f_3320651 = string;
            this.f_7456178 = bl;
        }

        public int m_8101395() {
            return this.f_1006675;
        }

        public String m_9808098() {
            return this.f_3320651;
        }

        public boolean m_8346818() {
            return this.f_7456178;
        }

        private static C_5999260.C_1414314 m_0275296(C_5999260.C_1414314 c_1414314, C_5999260.C_1414314 c_14143142) {
            if (c_1414314.m_8346818()) {
                return c_1414314 == c_14143142 ? c_1414314 : f_8824659;
            } else {
                return c_1414314;
            }
        }

        public static C_5999260.C_1414314 m_2075095(int i) {
            if (i < 0 || i >= f_2292055.length) {
                i = 0;
            }

            return f_2292055[i];
        }

        public static C_5999260.C_1414314 m_5403889(String string) {
            for (C_5999260.C_1414314 c_1414314 : values()) {
                if (c_1414314.f_3320651.equals(string)) {
                    return c_1414314;
                }
            }

            return f_8824659;
        }

        public static C_5999260.C_1414314 m_5766328(Random random) {
            int i = random.nextInt(16);
            if (i == 0) {
                return f_7688754;
            } else if (i == 1) {
                return f_2325089;
            } else if (i == 2) {
                return f_6950223;
            } else if (i == 4) {
                return f_7432946;
            } else if (i < 9) {
                return f_7710437;
            } else {
                return i < 11 ? f_9417182 : f_8824659;
            }
        }
    }

    static class C_1838968 extends RevengeGoal {
        private final C_5999260 f_7660236;

        public C_1838968(C_5999260 c_5999260, Class<?>... classs) {
            super(c_5999260, classs);
            this.f_7660236 = c_5999260;
        }

        @Override
        public boolean shouldContinue() {
            if (!this.f_7660236.f_6254135 && !this.f_7660236.f_0535447) {
                return super.shouldContinue();
            }

            this.f_7660236.setAttackTarget(null);
            return false;
        }

        @Override
        protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
            if (mobEntity instanceof C_5999260 && ((C_5999260)mobEntity).m_5066737()) {
                mobEntity.setAttackTarget(livingEntity);
            }
        }
    }

    static class C_2736104 extends Goal {
        private final C_5999260 f_4201367;

        public C_2736104(C_5999260 c_5999260) {
            this.f_4201367 = c_5999260;
            this.setControls(7);
        }

        @Override
        public boolean canStart() {
            if ((this.f_4201367.isBaby() || this.f_4201367.m_9256107()) && this.f_4201367.onGround) {
                if (!this.f_4201367.m_0689644()) {
                    return false;
                }

                float f = this.f_4201367.yaw * (float) (Math.PI / 180.0);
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

                if (this.f_4201367.world.getBlockState(new BlockPos(this.f_4201367).add(i, -1, j)).isAir()) {
                    return true;
                } else {
                    return this.f_4201367.m_9256107() && this.f_4201367.random.nextInt(60) == 1 ? true : this.f_4201367.random.nextInt(500) == 1;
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
            this.f_4201367.m_1879699(true);
        }

        @Override
        public boolean canStop() {
            return false;
        }
    }

    static class C_4784927 extends Goal {
        private final C_5999260 f_6230631;

        public C_4784927(C_5999260 c_5999260) {
            this.f_6230631 = c_5999260;
        }

        @Override
        public boolean canStart() {
            if (this.f_6230631.isBaby() && this.f_6230631.m_0689644()) {
                return this.f_6230631.m_4749744() && this.f_6230631.random.nextInt(500) == 1 ? true : this.f_6230631.random.nextInt(6000) == 1;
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
            this.f_6230631.m_8066523(true);
        }
    }

    static class C_5494795 extends EscapeDangerGoal {
        private final C_5999260 f_6961076;

        public C_5494795(C_5999260 c_5999260, double d) {
            super(c_5999260, d);
            this.f_6961076 = c_5999260;
        }

        @Override
        public boolean canStart() {
            if (!this.f_6961076.isOnFire()) {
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
            if (this.f_6961076.m_3569526()) {
                this.f_6961076.getNavigation().stop();
                return false;
            } else {
                return super.shouldContinue();
            }
        }
    }

    static class C_5750526 extends MeleeAttackGoal {
        private final C_5999260 f_1817663;

        public C_5750526(C_5999260 c_5999260, double d, boolean bl) {
            super(c_5999260, d, bl);
            this.f_1817663 = c_5999260;
        }

        @Override
        public boolean canStart() {
            return this.f_1817663.m_0689644() && super.canStart();
        }
    }

    static class C_6350435<T extends LivingEntity> extends FleeEntityGoal<T> {
        private final C_5999260 f_6891173;

        public C_6350435(C_5999260 c_5999260, Class<T> class_, float f, double d, double e) {
            super(c_5999260, class_, f, d, e, EntityFilter.NOT_SPECTATOR::test);
            this.f_6891173 = c_5999260;
        }

        @Override
        public boolean canStart() {
            return this.f_6891173.m_1758979() && this.f_6891173.m_0689644() && super.canStart();
        }
    }

    static class C_7221784 extends MovementControl {
        private final C_5999260 f_7847983;

        public C_7221784(C_5999260 c_5999260) {
            super(c_5999260);
            this.f_7847983 = c_5999260;
        }

        @Override
        public void tick() {
            if (this.f_7847983.m_0689644()) {
                super.tick();
            }
        }
    }

    static class C_7273290 extends Goal {
        private final C_5999260 f_5078516;
        private int f_9542756;

        public C_7273290(C_5999260 c_5999260) {
            this.f_5078516 = c_5999260;
        }

        @Override
        public boolean canStart() {
            return this.f_9542756 < this.f_5078516.ticks && this.f_5078516.m_0603551() && this.f_5078516.m_0689644() && this.f_5078516.random.nextInt(400) == 1;
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_5078516.isInWater() && (this.f_5078516.m_0603551() || this.f_5078516.random.nextInt(600) != 1)
                ? this.f_5078516.random.nextInt(2000) != 1
                : false;
        }

        @Override
        public void start() {
            this.f_5078516.m_8356382(true);
            this.f_9542756 = 0;
        }

        @Override
        public void stop() {
            this.f_5078516.m_8356382(false);
            this.f_9542756 = this.f_5078516.ticks + 200;
        }
    }

    static class C_7799891 implements EntityData {
        private C_7799891() {
        }
    }

    static class C_8948353 extends LookAtEntityGoal {
        private final C_5999260 f_9254939;

        public C_8948353(C_5999260 c_5999260, Class<? extends LivingEntity> class_, float f) {
            super(c_5999260, class_, f);
            this.f_9254939 = c_5999260;
        }

        @Override
        public boolean canStart() {
            return this.f_9254939.m_0689644() && super.canStart();
        }
    }

    class C_9982815 extends Goal {
        private int f_3384432;

        public C_9982815() {
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            if (this.f_3384432 <= C_5999260.this.ticks
                && !C_5999260.this.isBaby()
                && !C_5999260.this.isInWater()
                && C_5999260.this.m_0689644()
                && C_5999260.this.m_9365168() <= 0) {
                List<ItemEntity> list = C_5999260.this.world.m_1263396(ItemEntity.class, C_5999260.this.getShape().grown(6.0, 6.0, 6.0), C_5999260.f_4418669);
                return !list.isEmpty() || !C_5999260.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            return !C_5999260.this.isInWater() && (C_5999260.this.m_0603551() || C_5999260.this.random.nextInt(600) != 1)
                ? C_5999260.this.random.nextInt(2000) != 1
                : false;
        }

        @Override
        public void tick() {
            if (!C_5999260.this.m_3569526() && !C_5999260.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_5999260.this.m_7596122();
            }
        }

        @Override
        public void start() {
            List<ItemEntity> list = C_5999260.this.world.m_1263396(ItemEntity.class, C_5999260.this.getShape().grown(8.0, 8.0, 8.0), C_5999260.f_4418669);
            if (!list.isEmpty() && C_5999260.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_5999260.this.getNavigation().moveTo(list.get(0), 1.2F);
            } else if (!C_5999260.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                C_5999260.this.m_7596122();
            }

            this.f_3384432 = 0;
        }

        @Override
        public void stop() {
            ItemStack itemStack = C_5999260.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                C_5999260.this.dropItem(itemStack);
                C_5999260.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                int i = C_5999260.this.m_0603551() ? C_5999260.this.random.nextInt(50) + 10 : C_5999260.this.random.nextInt(150) + 10;
                this.f_3384432 = C_5999260.this.ticks + i * 20;
            }

            C_5999260.this.m_1233366(false);
        }
    }
}


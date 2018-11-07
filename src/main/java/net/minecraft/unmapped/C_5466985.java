package net.minecraft.unmapped;

import java.util.HashMap;
import java.util.Map;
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
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class C_5466985 extends IllagerEntity implements RangedAttackMob {
    private static final DataAttribute<Boolean> f_0510908 = SyncedData.registerSerializer(C_5466985.class, DataSerializers.BOOLEAN);
    private final SimpleInventory f_4930266 = new SimpleInventory(new LiteralText("Inventory"), 5);

    public C_5466985(World world) {
        super(EntityType.f_8352723, world);
        this.setSize(0.6F, 1.95F);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new C_5466985.C_6085001());
        this.goalSelector.addGoal(3, new C_0392330<>(this, 1.0, 15.0F));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(1, new RevengeGoal(this, IllagerEntity.class).m_0133861());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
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
        this.syncedData.register(f_0510908, false);
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.VINDICATION_ILLAGER;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_1686152() {
        return this.syncedData.get(f_0510908);
    }

    public void m_4064185(boolean bl) {
        this.syncedData.set(f_0510908, bl);
    }

    @Override
    public void setAggressive(boolean bl) {
        this.setAggressive(1, bl);
    }

    @Environment(EnvType.CLIENT)
    public boolean m_9397051() {
        return this.isAggressive(1);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.f_4930266.getSize(); i++) {
            ItemStack itemStack = this.f_4930266.getItem(i);
            if (!itemStack.isEmpty()) {
                nbtList.add(itemStack.writeNbt(new NbtCompound()));
            }
        }

        nbtCompound.put("Inventory", nbtList);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("Inventory", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(nbtList.getCompound(i));
            if (!itemStack.isEmpty()) {
                this.f_4930266.addItem(itemStack);
            }
        }

        this.setCanPickupLoot(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public IllagerEntity.ArmPosition getArmPosition() {
        if (this.m_9397051()) {
            return IllagerEntity.ArmPosition.ATTACKING;
        } else if (this.m_1686152()) {
            return IllagerEntity.ArmPosition.f_9915739;
        } else {
            return !this.getItemInMainHand().isEmpty() && this.getItemInMainHand().getItem() == Items.CROSSBOW
                ? IllagerEntity.ArmPosition.f_2145304
                : IllagerEntity.ArmPosition.CROSSED;
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return entityData2;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        ItemStack itemStack = new ItemStack(Items.CROSSBOW);
        if (this.random.nextInt(300) == 0) {
            Map<Enchantment, Integer> map = new HashMap<>();
            map.put(Enchantments.f_2307101, 1);
            EnchantmentHelper.setEnchantments(map, itemStack);
        }

        this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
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
    protected SoundEvent getAmbientSound() {
        return SoundEvents.f_2385588;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.f_2193189;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.f_1021639;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        AbstractArrowEntity abstractArrowEntity = this.m_6055198(livingEntity.getItemInUse(), f);
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.height / 3.0F - abstractArrowEntity.y;
        double g = livingEntity.z - this.z;
        double h = MathHelper.sqrt(d * d + g * g);
        abstractArrowEntity.dispense(d, e + h * 0.2F, g, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        this.playSound(SoundEvents.f_8484333, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(abstractArrowEntity);
        C_3262860.m_4399522(this.getItemInMainHand(), false);
    }

    protected AbstractArrowEntity m_6055198(ItemStack itemStack, float f) {
        AbstractArrowEntity abstractArrowEntity = new ArrowEntity(this.world, this);
        abstractArrowEntity.applyEnchantmentEffects(this, f);
        abstractArrowEntity.m_4742221(true);
        abstractArrowEntity.m_1866225(SoundEvents.f_7990246);
        int i = EnchantmentHelper.getLevel(Enchantments.f_2307101, itemStack);
        if (i > 0) {
            abstractArrowEntity.m_2294085((byte)i);
        }

        return abstractArrowEntity;
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        Item item = itemStack.getItem();
        if (this.m_2773822(item)) {
            ItemStack itemStack2 = this.f_4930266.addItem(itemStack);
            if (itemStack2.isEmpty()) {
                itemEntity.remove();
            } else {
                itemStack.setSize(itemStack2.getSize());
            }
        }
    }

    private boolean m_2773822(Item item) {
        return item == Items.DIAMOND;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (super.replaceItem(i, itemStack)) {
            return true;
        } else {
            int j = i - 300;
            if (j >= 0 && j < this.f_4930266.getSize()) {
                this.f_4930266.setItem(j, itemStack);
                return true;
            } else {
                return false;
            }
        }
    }

    class C_6085001 extends Goal {
        public C_6085001() {
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            return !C_5466985.this.getItemInMainHand().isEmpty() && C_5466985.this.getItemInMainHand().getItem() == Items.CROSSBOW
                ? !C_3262860.m_0486217(C_5466985.this.getItemInMainHand())
                : false;
        }

        @Override
        public void start() {
            C_5466985.this.setHandInUse(InteractionHand.MAIN_HAND);
            C_5466985.this.m_4064185(true);
        }

        @Override
        public void stop() {
            C_5466985.this.clearItemInUse();
            C_5466985.this.m_4064185(false);
        }

        @Override
        public void tick() {
            int i = C_5466985.this.getTicksUsingItem();
            if (i >= C_3262860.m_0975075(C_5466985.this.getItemInMainHand())) {
                C_3262860.m_4399522(C_5466985.this.getItemInMainHand(), true);
                this.stop();
            }
        }
    }
}


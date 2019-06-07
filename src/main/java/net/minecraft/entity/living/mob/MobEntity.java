package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_58640458;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.LootContext;

public abstract class MobEntity extends LivingEntity {
    private static final DataAttribute<Byte> SHARED_FLAGS = SyncedData.registerSerializer(MobEntity.class, DataSerializers.BYTE);
    public int ambientSoundDelay;
    protected int xpDrop;
    protected LookControl lookControl;
    protected MovementControl movementControl;
    protected JumpControl jumpControl;
    private final BodyControl bodyControl;
    protected PathNavigation entityNavigation;
    protected final GoalSelector goalSelector;
    protected final GoalSelector targetSelector;
    private LivingEntity attackTarget;
    private final MobVisibilityCache mobVisibilityCache;
    private final DefaultedList<ItemStack> itemsInHands = DefaultedList.of(2, ItemStack.EMPTY);
    protected final float[] handDropChances = new float[2];
    private final DefaultedList<ItemStack> armor = DefaultedList.of(4, ItemStack.EMPTY);
    protected final float[] armorDropChances = new float[4];
    private boolean canPickupLoot;
    private boolean persistent;
    private final Map<PathBlockingType, Float> pathfindingPenalties = Maps.newEnumMap(PathBlockingType.class);
    private Identifier lootTable;
    private long lootTableSeed;
    @Nullable
    private Entity leashHolder;
    private int f_09682632;
    @Nullable
    private NbtCompound leashNbt;
    private BlockPos f_70469123 = BlockPos.ORIGIN;
    private float f_76508779 = -1.0F;

    protected MobEntity(EntityType<? extends MobEntity> entityType, World world) {
        super(entityType, world);
        this.goalSelector = new GoalSelector(world != null && world.m_29372137() != null ? world.m_29372137() : null);
        this.targetSelector = new GoalSelector(world != null && world.m_29372137() != null ? world.m_29372137() : null);
        this.lookControl = new LookControl(this);
        this.movementControl = new MovementControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = this.createBodyControl();
        this.entityNavigation = this.createNavigation(world);
        this.mobVisibilityCache = new MobVisibilityCache(this);
        Arrays.fill(this.armorDropChances, 0.085F);
        Arrays.fill(this.handDropChances, 0.085F);
        if (world != null && !world.isClient) {
            this.initGoals();
        }
    }

    protected void initGoals() {
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.FOLLOW_RANGE).setBase(16.0);
        this.getAttributes().register(EntityAttributes.f_35907874);
    }

    protected PathNavigation createNavigation(World world) {
        return new GroundPathNavigation(this, world);
    }

    public float getPathfindingPenalty(PathBlockingType pathBlockingType) {
        Float float_ = this.pathfindingPenalties.get(pathBlockingType);
        return float_ == null ? pathBlockingType.getPenalty() : float_;
    }

    public void setPathfindingPenalty(PathBlockingType pathBlockingType, float f) {
        this.pathfindingPenalties.put(pathBlockingType, f);
    }

    protected BodyControl createBodyControl() {
        return new BodyControl(this);
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MovementControl getMovementControl() {
        if (this.isRiding() && this.getMount() instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)this.getMount();
            return mobEntity.getMovementControl();
        } else {
            return this.movementControl;
        }
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public PathNavigation getNavigation() {
        if (this.isRiding() && this.getMount() instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)this.getMount();
            return mobEntity.getNavigation();
        } else {
            return this.entityNavigation;
        }
    }

    public MobVisibilityCache getMobVisibilityCache() {
        return this.mobVisibilityCache;
    }

    @Nullable
    public LivingEntity getAttackTarget() {
        return this.attackTarget;
    }

    public void setAttackTarget(@Nullable LivingEntity livingEntity) {
        this.attackTarget = livingEntity;
    }

    @Override
    public boolean m_33497769(EntityType<?> entityType) {
        return entityType != EntityType.GHAST;
    }

    public void onEatingGrass() {
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SHARED_FLAGS, (byte)0);
    }

    public int getAmbientSoundInterval() {
        return 80;
    }

    public void playAmbientSound() {
        SoundEvent soundEvent = this.getAmbientSound();
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        this.world.m_29372137().push("mobBaseTick");
        if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundDelay++) {
            this.resetAmbientSoundDelay();
            this.playAmbientSound();
        }

        this.world.m_29372137().pop();
    }

    @Override
    protected void playHurtSound(DamageSource damageSource) {
        this.resetAmbientSoundDelay();
        super.playHurtSound(damageSource);
    }

    private void resetAmbientSoundDelay() {
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        if (this.xpDrop > 0) {
            int i = this.xpDrop;

            for (int j = 0; j < this.armor.size(); j++) {
                if (!this.armor.get(j).isEmpty() && this.armorDropChances[j] <= 1.0F) {
                    i += 1 + this.random.nextInt(3);
                }
            }

            for (int k = 0; k < this.itemsInHands.size(); k++) {
                if (!this.itemsInHands.get(k).isEmpty() && this.handDropChances[k] <= 1.0F) {
                    i += 1 + this.random.nextInt(3);
                }
            }

            return i;
        } else {
            return this.xpDrop;
        }
    }

    public void animateSpawn() {
        if (this.world.isClient) {
            for (int i = 0; i < 20; i++) {
                double d = this.random.nextGaussian() * 0.02;
                double e = this.random.nextGaussian() * 0.02;
                double f = this.random.nextGaussian() * 0.02;
                double g = 10.0;
                this.world
                    .addParticle(
                        ParticleTypes.POOF,
                        this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399() - d * 10.0,
                        this.y + this.random.nextFloat() * this.m_94915055() - e * 10.0,
                        this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399() - f * 10.0,
                        d,
                        e,
                        f
                    );
            }
        } else {
            this.world.doEntityEvent(this, (byte)20);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 20) {
            this.animateSpawn();
        } else {
            super.doEvent(b);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            this.updateLeashStatus();
            if (this.ticks % 5 == 0) {
                this.m_95935556();
            }
        }
    }

    protected void m_95935556() {
        boolean bl = !(this.getControllingPassenger() instanceof MobEntity);
        boolean bl2 = !(this.getMount() instanceof BoatEntity);
        this.goalSelector.setControlFlag(Goal.C_33472295.MOVE, bl);
        this.goalSelector.setControlFlag(Goal.C_33472295.JUMP, bl && bl2);
        this.goalSelector.setControlFlag(Goal.C_33472295.LOOK, bl);
    }

    @Override
    protected float bodyMovement(float f, float g) {
        this.bodyControl.tick();
        return g;
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("CanPickUpLoot", this.canPickupLoot());
        nbtCompound.putBoolean("PersistenceRequired", this.persistent);
        NbtList nbtList = new NbtList();

        for (ItemStack itemStack : this.armor) {
            NbtCompound nbtCompound2 = new NbtCompound();
            if (!itemStack.isEmpty()) {
                itemStack.writeNbt(nbtCompound2);
            }

            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("ArmorItems", nbtList);
        NbtList nbtList2 = new NbtList();

        for (ItemStack itemStack2 : this.itemsInHands) {
            NbtCompound nbtCompound3 = new NbtCompound();
            if (!itemStack2.isEmpty()) {
                itemStack2.writeNbt(nbtCompound3);
            }

            nbtList2.add(nbtCompound3);
        }

        nbtCompound.put("HandItems", nbtList2);
        NbtList nbtList3 = new NbtList();

        for (float f : this.armorDropChances) {
            nbtList3.add(new NbtFloat(f));
        }

        nbtCompound.put("ArmorDropChances", nbtList3);
        NbtList nbtList4 = new NbtList();

        for (float g : this.handDropChances) {
            nbtList4.add(new NbtFloat(g));
        }

        nbtCompound.put("HandDropChances", nbtList4);
        if (this.leashHolder != null) {
            NbtCompound nbtCompound4 = new NbtCompound();
            if (this.leashHolder instanceof LivingEntity) {
                UUID uUID = this.leashHolder.getUuid();
                nbtCompound4.putUuid("UUID", uUID);
            } else if (this.leashHolder instanceof DecorationEntity) {
                BlockPos blockPos = ((DecorationEntity)this.leashHolder).getBlockPos();
                nbtCompound4.putInt("X", blockPos.getX());
                nbtCompound4.putInt("Y", blockPos.getY());
                nbtCompound4.putInt("Z", blockPos.getZ());
            }

            nbtCompound.put("Leash", nbtCompound4);
        }

        nbtCompound.putBoolean("LeftHanded", this.isLeftHanded());
        if (this.lootTable != null) {
            nbtCompound.putString("DeathLootTable", this.lootTable.toString());
            if (this.lootTableSeed != 0L) {
                nbtCompound.putLong("DeathLootTableSeed", this.lootTableSeed);
            }
        }

        if (this.isNoAi()) {
            nbtCompound.putBoolean("NoAI", this.isNoAi());
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("CanPickUpLoot", 1)) {
            this.setCanPickupLoot(nbtCompound.getBoolean("CanPickUpLoot"));
        }

        this.persistent = nbtCompound.getBoolean("PersistenceRequired");
        if (nbtCompound.contains("ArmorItems", 9)) {
            NbtList nbtList = nbtCompound.getList("ArmorItems", 10);

            for (int i = 0; i < this.armor.size(); i++) {
                this.armor.set(i, ItemStack.fromNbt(nbtList.getCompound(i)));
            }
        }

        if (nbtCompound.contains("HandItems", 9)) {
            NbtList nbtList2 = nbtCompound.getList("HandItems", 10);

            for (int j = 0; j < this.itemsInHands.size(); j++) {
                this.itemsInHands.set(j, ItemStack.fromNbt(nbtList2.getCompound(j)));
            }
        }

        if (nbtCompound.contains("ArmorDropChances", 9)) {
            NbtList nbtList3 = nbtCompound.getList("ArmorDropChances", 5);

            for (int k = 0; k < nbtList3.size(); k++) {
                this.armorDropChances[k] = nbtList3.getFloat(k);
            }
        }

        if (nbtCompound.contains("HandDropChances", 9)) {
            NbtList nbtList4 = nbtCompound.getList("HandDropChances", 5);

            for (int l = 0; l < nbtList4.size(); l++) {
                this.handDropChances[l] = nbtList4.getFloat(l);
            }
        }

        if (nbtCompound.contains("Leash", 10)) {
            this.leashNbt = nbtCompound.getCompound("Leash");
        }

        this.setLeftHanded(nbtCompound.getBoolean("LeftHanded"));
        if (nbtCompound.contains("DeathLootTable", 8)) {
            this.lootTable = new Identifier(nbtCompound.getString("DeathLootTable"));
            this.lootTableSeed = nbtCompound.getLong("DeathLootTableSeed");
        }

        this.setNoAi(nbtCompound.getBoolean("NoAI"));
    }

    @Override
    protected void m_59025459(DamageSource damageSource, boolean bl) {
        super.m_59025459(damageSource, bl);
        this.lootTable = null;
    }

    @Override
    protected LootContext.Builder m_92133372(boolean bl, DamageSource damageSource) {
        return super.m_92133372(bl, damageSource).setOptionalRandomSeed(this.lootTableSeed, this.random);
    }

    @Override
    public final Identifier m_74652536() {
        return this.lootTable == null ? this.getDefaultLootTable() : this.lootTable;
    }

    protected Identifier getDefaultLootTable() {
        return super.m_74652536();
    }

    public void setForwardsSpeed(float f) {
        this.forwardSpeed = f;
    }

    public void setVerticalSpeed(float f) {
        this.verticalSpeed = f;
    }

    public void setSidewaysSpeed(float f) {
        this.sidewaysSpeed = f;
    }

    @Override
    public void setSpeed(float f) {
        super.setSpeed(f);
        this.setForwardsSpeed(f);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.world.m_29372137().push("looting");
        if (!this.world.isClient && this.canPickupLoot() && this.isAlive() && !this.dead && this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
            for (ItemEntity itemEntity : this.world.m_64906942(ItemEntity.class, this.getShape().grown(1.0, 0.0, 1.0))) {
                if (!itemEntity.removed && !itemEntity.getItem().isEmpty() && !itemEntity.hasPickUpDelay()) {
                    this.updateInventory(itemEntity);
                }
            }
        }

        this.world.m_29372137().pop();
    }

    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        EquipmentSlot equipmentSlot = getEquipmentSlot(itemStack);
        ItemStack itemStack2 = this.getEquipment(equipmentSlot);
        boolean bl = this.prefersNewEquipment(itemStack, itemStack2, equipmentSlot);
        if (bl && this.canHoldItem(itemStack)) {
            double d = this.m_77872251(equipmentSlot);
            if (!itemStack2.isEmpty() && this.random.nextFloat() - 0.1F < d) {
                this.dropItem(itemStack2);
            }

            this.setEquipment(equipmentSlot, itemStack);
            switch (equipmentSlot.getType()) {
                case HAND:
                    this.handDropChances[equipmentSlot.getId()] = 2.0F;
                    break;
                case ARMOR:
                    this.armorDropChances[equipmentSlot.getId()] = 2.0F;
            }

            this.persistent = true;
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
        }
    }

    protected boolean prefersNewEquipment(ItemStack itemStack, ItemStack itemStack2, EquipmentSlot equipmentSlot) {
        boolean bl = true;
        if (!itemStack2.isEmpty()) {
            if (equipmentSlot.getType() == EquipmentSlot.Type.HAND) {
                if (itemStack.getItem() instanceof SwordItem && !(itemStack2.getItem() instanceof SwordItem)) {
                    bl = true;
                } else if (itemStack.getItem() instanceof SwordItem && itemStack2.getItem() instanceof SwordItem) {
                    SwordItem swordItem = (SwordItem)itemStack.getItem();
                    SwordItem swordItem2 = (SwordItem)itemStack2.getItem();
                    if (swordItem.getAttackDamage() == swordItem2.getAttackDamage()) {
                        bl = itemStack.getDamage() < itemStack2.getDamage() || itemStack.hasNbt() && !itemStack2.hasNbt();
                    } else {
                        bl = swordItem.getAttackDamage() > swordItem2.getAttackDamage();
                    }
                } else if (itemStack.getItem() instanceof BowItem && itemStack2.getItem() instanceof BowItem) {
                    bl = itemStack.hasNbt() && !itemStack2.hasNbt();
                } else {
                    bl = false;
                }
            } else if (itemStack.getItem() instanceof ArmorItem && !(itemStack2.getItem() instanceof ArmorItem)) {
                bl = true;
            } else if (itemStack.getItem() instanceof ArmorItem
                && itemStack2.getItem() instanceof ArmorItem
                && !EnchantmentHelper.getBindingCurseLevel(itemStack2)) {
                ArmorItem armorItem = (ArmorItem)itemStack.getItem();
                ArmorItem armorItem2 = (ArmorItem)itemStack2.getItem();
                if (armorItem.getProtection() == armorItem2.getProtection()) {
                    bl = itemStack.getDamage() < itemStack2.getDamage() || itemStack.hasNbt() && !itemStack2.hasNbt();
                } else {
                    bl = armorItem.getProtection() > armorItem2.getProtection();
                }
            } else {
                bl = false;
            }
        }

        return bl;
    }

    protected boolean canHoldItem(ItemStack itemStack) {
        return true;
    }

    public boolean canDespawn(double d) {
        return true;
    }

    protected boolean m_86677722() {
        return false;
    }

    protected void checkDespawn() {
        if (!this.isPersistent() && !this.m_86677722()) {
            Entity entity = this.world.m_82538550(this, -1.0);
            if (entity != null) {
                double d = entity.squaredDistanceTo(this);
                if (d > 16384.0 && this.canDespawn(d)) {
                    this.remove();
                }

                if (this.farFromPlayerTicks > 600 && this.random.nextInt(800) == 0 && d > 1024.0 && this.canDespawn(d)) {
                    this.remove();
                } else if (d < 1024.0) {
                    this.farFromPlayerTicks = 0;
                }
            }
        } else {
            this.farFromPlayerTicks = 0;
        }
    }

    @Override
    protected final void serverTickAi() {
        this.farFromPlayerTicks++;
        this.world.m_29372137().push("checkDespawn");
        this.checkDespawn();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("sensing");
        this.mobVisibilityCache.clear();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("targetSelector");
        this.targetSelector.tick();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("goalSelector");
        this.goalSelector.tick();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("navigation");
        this.entityNavigation.tick();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("mob tick");
        this.mobAiTick();
        this.world.m_29372137().pop();
        this.world.m_29372137().push("controls");
        this.world.m_29372137().push("move");
        this.movementControl.tick();
        this.world.m_29372137().swap("look");
        this.lookControl.tick();
        this.world.m_29372137().swap("jump");
        this.jumpControl.tick();
        this.world.m_29372137().pop();
        this.world.m_29372137().pop();
        this.m_31807008();
    }

    protected void m_31807008() {
        C_58640458.m_22033559(this.world, this, this.goalSelector);
    }

    protected void mobAiTick() {
    }

    public int getLookPitchSpeed() {
        return 40;
    }

    public int getMaxHeadRotation() {
        return 75;
    }

    public int m_57072788() {
        return 10;
    }

    public void lookAt(Entity entity, float f, float g) {
        double d = entity.x - this.x;
        double e = entity.z - this.z;
        double h;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            h = livingEntity.y + livingEntity.getEyeHeight() - (this.y + this.getEyeHeight());
        } else {
            h = (entity.getShape().minY + entity.getShape().maxY) / 2.0 - (this.y + this.getEyeHeight());
        }

        double j = MathHelper.sqrt(d * d + e * e);
        float k = (float)(MathHelper.fastAtan2(e, d) * 180.0F / (float)Math.PI) - 90.0F;
        float l = (float)(-(MathHelper.fastAtan2(h, j) * 180.0F / (float)Math.PI));
        this.pitch = this.changeAngle(this.pitch, l, g);
        this.yaw = this.changeAngle(this.yaw, k, f);
    }

    private float changeAngle(float f, float g, float h) {
        float i = MathHelper.wrapDegrees(g - f);
        if (i > h) {
            i = h;
        }

        if (i < -h) {
            i = -h;
        }

        return f + i;
    }

    public static boolean m_06938210(
        EntityType<? extends MobEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random
    ) {
        BlockPos blockPos2 = blockPos.down();
        return c_31453009 == C_31453009.SPAWNER || worldAccess.getBlockState(blockPos2).canSpawn(worldAccess, blockPos2, entityType);
    }

    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return true;
    }

    public boolean isUnobstructed(WorldView worldView) {
        return !worldView.containsFluid(this.getShape()) && worldView.isUnobstructed(this);
    }

    public int getLimitPerChunk() {
        return 4;
    }

    public boolean m_47978575(int i) {
        return false;
    }

    @Override
    public int getSafeFallDistance() {
        if (this.getAttackTarget() == null) {
            return 3;
        }

        int i = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
        i -= (3 - this.world.getDifficulty().getId()) * 4;
        if (i < 0) {
            i = 0;
        }

        return i + 3;
    }

    @Override
    public Iterable<ItemStack> getItemsInHands() {
        return this.itemsInHands;
    }

    @Override
    public Iterable<ItemStack> getArmor() {
        return this.armor;
    }

    @Override
    public ItemStack getEquipment(EquipmentSlot equipmentSlot) {
        switch (equipmentSlot.getType()) {
            case HAND:
                return this.itemsInHands.get(equipmentSlot.getId());
            case ARMOR:
                return this.armor.get(equipmentSlot.getId());
            default:
                return ItemStack.EMPTY;
        }
    }

    @Override
    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        switch (equipmentSlot.getType()) {
            case HAND:
                this.itemsInHands.set(equipmentSlot.getId(), itemStack);
                break;
            case ARMOR:
                this.armor.set(equipmentSlot.getId(), itemStack);
        }
    }

    @Override
    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
        super.dropEquipment(damageSource, i, bl);

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            ItemStack itemStack = this.getEquipment(equipmentSlot);
            float f = this.m_77872251(equipmentSlot);
            boolean bl2 = f > 1.0F;
            if (!itemStack.isEmpty() && !EnchantmentHelper.getVanishingCurseLevel(itemStack) && (bl || bl2) && this.random.nextFloat() - i * 0.01F < f) {
                if (!bl2 && itemStack.isDamageable()) {
                    itemStack.setDamage(itemStack.getMaxDamage() - this.random.nextInt(1 + this.random.nextInt(Math.max(itemStack.getMaxDamage() - 3, 1))));
                }

                this.dropItem(itemStack);
            }
        }
    }

    protected float m_77872251(EquipmentSlot equipmentSlot) {
        float f;
        switch (equipmentSlot.getType()) {
            case HAND:
                f = this.handDropChances[equipmentSlot.getId()];
                break;
            case ARMOR:
                f = this.armorDropChances[equipmentSlot.getId()];
                break;
            default:
                f = 0.0F;
        }

        return f;
    }

    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.random.nextFloat() < 0.15F * localDifficulty.getMultiplier()) {
            int i = this.random.nextInt(2);
            float f = this.world.getDifficulty() == Difficulty.HARD ? 0.1F : 0.25F;
            if (this.random.nextFloat() < 0.095F) {
                i++;
            }

            if (this.random.nextFloat() < 0.095F) {
                i++;
            }

            if (this.random.nextFloat() < 0.095F) {
                i++;
            }

            boolean bl = true;

            for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                if (equipmentSlot.getType() == EquipmentSlot.Type.ARMOR) {
                    ItemStack itemStack = this.getEquipment(equipmentSlot);
                    if (!bl && this.random.nextFloat() < f) {
                        break;
                    }

                    bl = false;
                    if (itemStack.isEmpty()) {
                        Item item = getEquipmentForSlot(equipmentSlot, i);
                        if (item != null) {
                            this.setEquipment(equipmentSlot, new ItemStack(item));
                        }
                    }
                }
            }
        }
    }

    public static EquipmentSlot getEquipmentSlot(ItemStack itemStack) {
        Item item = itemStack.getItem();
        if (item != Blocks.CARVED_PUMPKIN.asItem() && (!(item instanceof BlockItem) || !(((BlockItem)item).getBlock() instanceof BannerBlock))) {
            if (item instanceof ArmorItem) {
                return ((ArmorItem)item).getSlot();
            } else if (item == Items.ELYTRA) {
                return EquipmentSlot.CHEST;
            } else {
                return item == Items.SHIELD ? EquipmentSlot.OFF_HAND : EquipmentSlot.MAIN_HAND;
            }
        } else {
            return EquipmentSlot.HEAD;
        }
    }

    @Nullable
    public static Item getEquipmentForSlot(EquipmentSlot equipmentSlot, int i) {
        switch (equipmentSlot) {
            case HEAD:
                if (i == 0) {
                    return Items.LEATHER_HELMET;
                } else if (i == 1) {
                    return Items.GOLDEN_HELMET;
                } else if (i == 2) {
                    return Items.CHAINMAIL_HELMET;
                } else if (i == 3) {
                    return Items.IRON_HELMET;
                } else if (i == 4) {
                    return Items.DIAMOND_HELMET;
                }
            case CHEST:
                if (i == 0) {
                    return Items.LEATHER_CHESTPLATE;
                } else if (i == 1) {
                    return Items.GOLDEN_CHESTPLATE;
                } else if (i == 2) {
                    return Items.CHAINMAIL_CHESTPLATE;
                } else if (i == 3) {
                    return Items.IRON_CHESTPLATE;
                } else if (i == 4) {
                    return Items.DIAMOND_CHESTPLATE;
                }
            case LEGS:
                if (i == 0) {
                    return Items.LEATHER_LEGGINGS;
                } else if (i == 1) {
                    return Items.GOLDEN_LEGGINGS;
                } else if (i == 2) {
                    return Items.CHAINMAIL_LEGGINGS;
                } else if (i == 3) {
                    return Items.IRON_LEGGINGS;
                } else if (i == 4) {
                    return Items.DIAMOND_LEGGINGS;
                }
            case FEET:
                if (i == 0) {
                    return Items.LEATHER_BOOTS;
                } else if (i == 1) {
                    return Items.GOLDEN_BOOTS;
                } else if (i == 2) {
                    return Items.CHAINMAIL_BOOTS;
                } else if (i == 3) {
                    return Items.IRON_BOOTS;
                } else if (i == 4) {
                    return Items.DIAMOND_BOOTS;
                }
            default:
                return null;
        }
    }

    protected void enchantEquipment(LocalDifficulty localDifficulty) {
        float f = localDifficulty.getMultiplier();
        if (!this.getItemInMainHand().isEmpty() && this.random.nextFloat() < 0.25F * f) {
            this.setEquipment(
                EquipmentSlot.MAIN_HAND,
                EnchantmentHelper.addRandomEnchantment(this.random, this.getItemInMainHand(), (int)(5.0F + f * this.random.nextInt(18)), false)
            );
        }

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            if (equipmentSlot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack itemStack = this.getEquipment(equipmentSlot);
                if (!itemStack.isEmpty() && this.random.nextFloat() < 0.5F * f) {
                    this.setEquipment(
                        equipmentSlot, EnchantmentHelper.addRandomEnchantment(this.random, itemStack, (int)(5.0F + f * this.random.nextInt(18)), false)
                    );
                }
            }
        }
    }

    @Nullable
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.getAttribute(EntityAttributes.FOLLOW_RANGE)
            .addModifier(new AttributeModifier("Random spawn bonus", this.random.nextGaussian() * 0.05, AttributeModifier.C_61314145.MULTIPLY_BASE));
        if (this.random.nextFloat() < 0.05F) {
            this.setLeftHanded(true);
        } else {
            this.setLeftHanded(false);
        }

        return entityData;
    }

    public boolean canBeControlledByRider() {
        return false;
    }

    public void setPersistent() {
        this.persistent = true;
    }

    public void setInventoryDropChances(EquipmentSlot equipmentSlot, float f) {
        switch (equipmentSlot.getType()) {
            case HAND:
                this.handDropChances[equipmentSlot.getId()] = f;
                break;
            case ARMOR:
                this.armorDropChances[equipmentSlot.getId()] = f;
        }
    }

    public boolean canPickupLoot() {
        return this.canPickupLoot;
    }

    public void setCanPickupLoot(boolean bl) {
        this.canPickupLoot = bl;
    }

    @Override
    public boolean m_98611243(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = getEquipmentSlot(itemStack);
        return this.getEquipment(equipmentSlot).isEmpty() && this.canPickupLoot();
    }

    public boolean isPersistent() {
        return this.persistent;
    }

    @Override
    public final boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (!this.isAlive()) {
            return false;
        } else if (this.getLeashHolder() == playerEntity) {
            this.detachLeash(true, !playerEntity.abilities.creativeMode);
            return true;
        } else {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (itemStack.getItem() == Items.LEAD && this.isTameable(playerEntity)) {
                this.attachLeash(playerEntity, true);
                itemStack.decrease(1);
                return true;
            } else {
                return this.interactMob(playerEntity, interactionHand) ? true : super.interact(playerEntity, interactionHand);
            }
        }
    }

    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        return false;
    }

    public boolean m_42514799() {
        return this.m_73145172(new BlockPos(this));
    }

    public boolean m_73145172(BlockPos blockPos) {
        return this.f_76508779 == -1.0F ? true : this.f_70469123.squaredDistanceTo(blockPos) < this.f_76508779 * this.f_76508779;
    }

    public void m_31609154(BlockPos blockPos, int i) {
        this.f_70469123 = blockPos;
        this.f_76508779 = i;
    }

    public BlockPos m_46941397() {
        return this.f_70469123;
    }

    public float m_11384622() {
        return this.f_76508779;
    }

    public boolean m_75982436() {
        return this.f_76508779 != -1.0F;
    }

    protected void updateLeashStatus() {
        if (this.leashNbt != null) {
            this.readLeashNbt();
        }

        if (this.leashHolder != null) {
            if (!this.isAlive() || !this.leashHolder.isAlive()) {
                this.detachLeash(true, true);
            }
        }
    }

    public void detachLeash(boolean bl, boolean bl2) {
        if (this.leashHolder != null) {
            this.teleporting = false;
            if (!(this.leashHolder instanceof PlayerEntity)) {
                this.leashHolder.teleporting = false;
            }

            this.leashHolder = null;
            if (!this.world.isClient && bl2) {
                this.dropItem(Items.LEAD);
            }

            if (!this.world.isClient && bl && this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getChunkSource().m_94809627(this, new AttachEntityS2CPacket(this, null));
            }
        }
    }

    public boolean isTameable(PlayerEntity playerEntity) {
        return !this.isLeashed() && !(this instanceof Monster);
    }

    public boolean isLeashed() {
        return this.leashHolder != null;
    }

    @Nullable
    public Entity getLeashHolder() {
        if (this.leashHolder == null && this.f_09682632 != 0 && this.world.isClient) {
            this.leashHolder = this.world.getEntity(this.f_09682632);
        }

        return this.leashHolder;
    }

    public void attachLeash(Entity entity, boolean bl) {
        this.leashHolder = entity;
        this.teleporting = true;
        if (!(this.leashHolder instanceof PlayerEntity)) {
            this.leashHolder.teleporting = true;
        }

        if (!this.world.isClient && bl && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).getChunkSource().m_94809627(this, new AttachEntityS2CPacket(this, this.leashHolder));
        }

        if (this.isRiding()) {
            this.stopRiding();
        }
    }

    @Override
    public boolean startRiding(Entity entity, boolean bl) {
        boolean bl2 = super.startRiding(entity, bl);
        if (bl2 && this.isLeashed()) {
            this.detachLeash(true, true);
        }

        return bl2;
    }

    @Environment(EnvType.CLIENT)
    public void m_22963756(int i) {
        this.f_09682632 = i;
        this.detachLeash(false, false);
    }

    private void readLeashNbt() {
        if (this.leashNbt != null && this.world instanceof ServerWorld) {
            if (this.leashNbt.hasUuid("UUID")) {
                UUID uUID = this.leashNbt.getUuid("UUID");
                Entity entity = ((ServerWorld)this.world).getEntity(uUID);
                if (entity != null) {
                    this.attachLeash(entity, true);
                }
            } else if (this.leashNbt.contains("X", 99) && this.leashNbt.contains("Y", 99) && this.leashNbt.contains("Z", 99)) {
                BlockPos blockPos = new BlockPos(this.leashNbt.getInt("X"), this.leashNbt.getInt("Y"), this.leashNbt.getInt("Z"));
                this.attachLeash(LeadKnotEntity.getOrCreate(this.world, blockPos), true);
            } else {
                this.detachLeash(false, true);
            }

            this.leashNbt = null;
        }
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        EquipmentSlot equipmentSlot;
        if (i == 98) {
            equipmentSlot = EquipmentSlot.MAIN_HAND;
        } else if (i == 99) {
            equipmentSlot = EquipmentSlot.OFF_HAND;
        } else if (i == 100 + EquipmentSlot.HEAD.getId()) {
            equipmentSlot = EquipmentSlot.HEAD;
        } else if (i == 100 + EquipmentSlot.CHEST.getId()) {
            equipmentSlot = EquipmentSlot.CHEST;
        } else if (i == 100 + EquipmentSlot.LEGS.getId()) {
            equipmentSlot = EquipmentSlot.LEGS;
        } else {
            if (i != 100 + EquipmentSlot.FEET.getId()) {
                return false;
            }

            equipmentSlot = EquipmentSlot.FEET;
        }

        if (!itemStack.isEmpty() && !isValidSlotForItem(equipmentSlot, itemStack) && equipmentSlot != EquipmentSlot.HEAD) {
            return false;
        }

        this.setEquipment(equipmentSlot, itemStack);
        return true;
    }

    @Override
    public boolean isLogicalSideForUpdatingMovement() {
        return this.canBeControlledByRider() && super.isLogicalSideForUpdatingMovement();
    }

    public static boolean isValidSlotForItem(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        EquipmentSlot equipmentSlot2 = getEquipmentSlot(itemStack);
        return equipmentSlot2 == equipmentSlot
            || equipmentSlot2 == EquipmentSlot.MAIN_HAND && equipmentSlot == EquipmentSlot.OFF_HAND
            || equipmentSlot2 == EquipmentSlot.OFF_HAND && equipmentSlot == EquipmentSlot.MAIN_HAND;
    }

    @Override
    public boolean isLocallyControlled() {
        return super.isLocallyControlled() && !this.isNoAi();
    }

    public void setNoAi(boolean bl) {
        byte b = this.syncedData.get(SHARED_FLAGS);
        this.syncedData.set(SHARED_FLAGS, bl ? (byte)(b | 1) : (byte)(b & -2));
    }

    public void setLeftHanded(boolean bl) {
        byte b = this.syncedData.get(SHARED_FLAGS);
        this.syncedData.set(SHARED_FLAGS, bl ? (byte)(b | 2) : (byte)(b & -3));
    }

    public void m_00959684(boolean bl) {
        byte b = this.syncedData.get(SHARED_FLAGS);
        this.syncedData.set(SHARED_FLAGS, bl ? (byte)(b | 4) : (byte)(b & -5));
    }

    public boolean isNoAi() {
        return (this.syncedData.get(SHARED_FLAGS) & 1) != 0;
    }

    public boolean isLeftHanded() {
        return (this.syncedData.get(SHARED_FLAGS) & 2) != 0;
    }

    public boolean m_65250980() {
        return (this.syncedData.get(SHARED_FLAGS) & 4) != 0;
    }

    @Override
    public Arm getMainArm() {
        return this.isLeftHanded() ? Arm.LEFT : Arm.RIGHT;
    }

    @Override
    public boolean m_86340949(LivingEntity livingEntity) {
        return livingEntity.getType() == EntityType.PLAYER && ((PlayerEntity)livingEntity).abilities.invulnerable ? false : super.m_86340949(livingEntity);
    }

    @Override
    public boolean tryDamage(Entity entity) {
        float f = (float)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
        float g = (float)this.getAttribute(EntityAttributes.f_35907874).get();
        if (entity instanceof LivingEntity) {
            f += EnchantmentHelper.modifyDamage(this.getItemInMainHand(), ((LivingEntity)entity).getMobType());
            g += EnchantmentHelper.getKnockbackLevel(this);
        }

        int i = EnchantmentHelper.getFireAspectLevel(this);
        if (i > 0) {
            entity.setOnFireFor(i * 4);
        }

        boolean bl = entity.takeDamage(DamageSource.mob(this), f);
        if (bl) {
            if (g > 0.0F && entity instanceof LivingEntity) {
                ((LivingEntity)entity)
                    .applyKnockback(this, g * 0.5F, MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)), -MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)));
                this.m_28162558(this.m_94091929().m_17023014(0.6, 1.0, 0.6));
            }

            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                ItemStack itemStack = this.getItemInMainHand();
                ItemStack itemStack2 = playerEntity.isUsingItem() ? playerEntity.getItemInUse() : ItemStack.EMPTY;
                if (!itemStack.isEmpty() && !itemStack2.isEmpty() && itemStack.getItem() instanceof AxeItem && itemStack2.getItem() == Items.SHIELD) {
                    float h = 0.25F + EnchantmentHelper.getEfficiencyLevel(this) * 0.05F;
                    if (this.random.nextFloat() < h) {
                        playerEntity.getItemCooldownManager().set(Items.SHIELD, 100);
                        this.world.doEntityEvent(playerEntity, (byte)30);
                    }
                }
            }

            this.damageEntity(this, entity);
        }

        return bl;
    }

    protected boolean isAffectedByDaylight() {
        if (this.world.isSunny() && !this.world.isClient) {
            float f = this.getBrightness();
            BlockPos blockPos = this.getMount() instanceof BoatEntity
                ? new BlockPos(this.x, Math.round(this.y), this.z).up()
                : new BlockPos(this.x, Math.round(this.y), this.z);
            if (f > 0.5F && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.world.hasSkyAccess(blockPos)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected void m_74407200(Tag<Fluid> tag) {
        if (this.getNavigation().canFloat()) {
            super.m_74407200(tag);
        } else {
            this.m_28162558(this.m_94091929().add(0.0, 0.3, 0.0));
        }
    }

    public boolean m_43128918(Item item) {
        return this.getItemInMainHand().getItem() == item || this.getItemInOffHand().getItem() == item;
    }
}


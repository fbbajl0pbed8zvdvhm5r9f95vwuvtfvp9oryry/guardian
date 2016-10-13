package net.minecraft.entity.living;

import com.google.common.base.Predicate;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Rotation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class ArmorStandEntity extends LivingEntity {
    private static final Rotation DEFAULT_HEAD_ROTATION = new Rotation(0.0F, 0.0F, 0.0F);
    private static final Rotation DEFAULT_BODY_ROTATION = new Rotation(0.0F, 0.0F, 0.0F);
    private static final Rotation DEFAULT_LEFT_ARM_ROTATION = new Rotation(-10.0F, 0.0F, -10.0F);
    private static final Rotation DEFAULT_RIGHT_ARM_ROTATION = new Rotation(-15.0F, 0.0F, 10.0F);
    private static final Rotation DEFAULT_LEFT_LEG_ROTATION = new Rotation(-1.0F, 0.0F, -1.0F);
    private static final Rotation DEFAULT_RIGHT_LEG_ROTATION = new Rotation(1.0F, 0.0F, 1.0F);
    public static final DataAttribute<Byte> SHARED_FLAGS = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.BYTE);
    public static final DataAttribute<Rotation> HEAD_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    public static final DataAttribute<Rotation> BODY_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    public static final DataAttribute<Rotation> LEFT_ARM_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    public static final DataAttribute<Rotation> RIGHT_ARM_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    public static final DataAttribute<Rotation> LEFT_LEG_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    public static final DataAttribute<Rotation> RIGHT_LEG_ROTATION = SyncedData.registerSerializer(ArmorStandEntity.class, DataSerializers.ROTATION);
    private static final Predicate<Entity> RIDEABLE_MINECART_FILTER = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof MinecartEntity && ((MinecartEntity)entity).getMinecartType() == MinecartEntity.Type.RIDEABLE;
        }
    };
    private final DefaultedList<ItemStack> itemsInHands = DefaultedList.of(2, ItemStack.EMPTY);
    private final DefaultedList<ItemStack> armor = DefaultedList.of(4, ItemStack.EMPTY);
    private boolean invisible;
    public long lastDamageTime;
    private int getDisabledSlots;
    private boolean marker;
    private Rotation headRotation = DEFAULT_HEAD_ROTATION;
    private Rotation bodyRotation = DEFAULT_BODY_ROTATION;
    private Rotation leftArmRotation = DEFAULT_LEFT_ARM_ROTATION;
    private Rotation rightArmRotation = DEFAULT_RIGHT_ARM_ROTATION;
    private Rotation leftLegRotation = DEFAULT_LEFT_LEG_ROTATION;
    private Rotation rightLegRotation = DEFAULT_RIGHT_LEG_ROTATION;
    private float f_83466435 = -1.0F;
    private float f_81260934;

    public ArmorStandEntity(World world) {
        super(world);
        this.noClip = this.isNoGravity();
        this.setSize(0.5F, 1.975F);
    }

    public ArmorStandEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
    }

    @Override
    public boolean isLocallyControlled() {
        return super.isLocallyControlled() && !this.isNoGravity();
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SHARED_FLAGS, (byte)0);
        this.syncedData.register(HEAD_ROTATION, DEFAULT_HEAD_ROTATION);
        this.syncedData.register(BODY_ROTATION, DEFAULT_BODY_ROTATION);
        this.syncedData.register(LEFT_ARM_ROTATION, DEFAULT_LEFT_ARM_ROTATION);
        this.syncedData.register(RIGHT_ARM_ROTATION, DEFAULT_RIGHT_ARM_ROTATION);
        this.syncedData.register(LEFT_LEG_ROTATION, DEFAULT_LEFT_LEG_ROTATION);
        this.syncedData.register(RIGHT_LEG_ROTATION, DEFAULT_RIGHT_LEG_ROTATION);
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
                this.playEquipSound(itemStack);
                this.itemsInHands.set(equipmentSlot.getId(), itemStack);
                break;
            case ARMOR:
                this.playEquipSound(itemStack);
                this.armor.set(equipmentSlot.getId(), itemStack);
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

        if (!itemStack.isEmpty() && !MobEntity.isValidSlotForItem(equipmentSlot, itemStack) && equipmentSlot != EquipmentSlot.HEAD) {
            return false;
        }

        this.setEquipment(equipmentSlot, itemStack);
        return true;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix(ArmorStandEntity.class, "ArmorItems", "HandItems"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        NbtList nbtList = new NbtList();

        for (ItemStack itemStack : this.armor) {
            NbtCompound nbtCompound2 = new NbtCompound();
            if (!itemStack.isEmpty()) {
                itemStack.writeNbt(nbtCompound2);
            }

            nbtList.addElement(nbtCompound2);
        }

        nbtCompound.put("ArmorItems", nbtList);
        NbtList nbtList2 = new NbtList();

        for (ItemStack itemStack2 : this.itemsInHands) {
            NbtCompound nbtCompound3 = new NbtCompound();
            if (!itemStack2.isEmpty()) {
                itemStack2.writeNbt(nbtCompound3);
            }

            nbtList2.addElement(nbtCompound3);
        }

        nbtCompound.put("HandItems", nbtList2);
        nbtCompound.putBoolean("Invisible", this.isInvisible());
        nbtCompound.putBoolean("Small", this.isSmall());
        nbtCompound.putBoolean("ShowArms", this.isShowArms());
        nbtCompound.putInt("DisabledSlots", this.getDisabledSlots);
        nbtCompound.putBoolean("NoBasePlate", this.isBasePlateVisible());
        if (this.isMarker()) {
            nbtCompound.putBoolean("Marker", this.isMarker());
        }

        nbtCompound.put("Pose", this.getPose());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("ArmorItems", 9)) {
            NbtList nbtList = nbtCompound.getList("ArmorItems", 10);

            for (int i = 0; i < this.armor.size(); i++) {
                this.armor.set(i, new ItemStack(nbtList.getCompound(i)));
            }
        }

        if (nbtCompound.contains("HandItems", 9)) {
            NbtList nbtList2 = nbtCompound.getList("HandItems", 10);

            for (int j = 0; j < this.itemsInHands.size(); j++) {
                this.itemsInHands.set(j, new ItemStack(nbtList2.getCompound(j)));
            }
        }

        this.setInvisible(nbtCompound.getBoolean("Invisible"));
        this.setSmall(nbtCompound.getBoolean("Small"));
        this.setShowArms(nbtCompound.getBoolean("ShowArms"));
        this.getDisabledSlots = nbtCompound.getInt("DisabledSlots");
        this.setArmsVisible(nbtCompound.getBoolean("NoBasePlate"));
        this.setMarker(nbtCompound.getBoolean("Marker"));
        this.marker = !this.isMarker();
        this.noClip = this.isNoGravity();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Pose");
        this.setPose(nbtCompound2);
    }

    private void setPose(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Head", 5);
        this.setHeadRotation(nbtList.isEmpty() ? DEFAULT_HEAD_ROTATION : new Rotation(nbtList));
        NbtList nbtList2 = nbtCompound.getList("Body", 5);
        this.setBodyRotation(nbtList2.isEmpty() ? DEFAULT_BODY_ROTATION : new Rotation(nbtList2));
        NbtList nbtList3 = nbtCompound.getList("LeftArm", 5);
        this.setLeftArmRotation(nbtList3.isEmpty() ? DEFAULT_LEFT_ARM_ROTATION : new Rotation(nbtList3));
        NbtList nbtList4 = nbtCompound.getList("RightArm", 5);
        this.setRightArmRotation(nbtList4.isEmpty() ? DEFAULT_RIGHT_ARM_ROTATION : new Rotation(nbtList4));
        NbtList nbtList5 = nbtCompound.getList("LeftLeg", 5);
        this.setLeftLegRotation(nbtList5.isEmpty() ? DEFAULT_LEFT_LEG_ROTATION : new Rotation(nbtList5));
        NbtList nbtList6 = nbtCompound.getList("RightLeg", 5);
        this.setRightLegRotation(nbtList6.isEmpty() ? DEFAULT_RIGHT_LEG_ROTATION : new Rotation(nbtList6));
    }

    private NbtCompound getPose() {
        NbtCompound nbtCompound = new NbtCompound();
        if (!DEFAULT_HEAD_ROTATION.equals(this.headRotation)) {
            nbtCompound.put("Head", this.headRotation.toNbt());
        }

        if (!DEFAULT_BODY_ROTATION.equals(this.bodyRotation)) {
            nbtCompound.put("Body", this.bodyRotation.toNbt());
        }

        if (!DEFAULT_LEFT_ARM_ROTATION.equals(this.leftArmRotation)) {
            nbtCompound.put("LeftArm", this.leftArmRotation.toNbt());
        }

        if (!DEFAULT_RIGHT_ARM_ROTATION.equals(this.rightArmRotation)) {
            nbtCompound.put("RightArm", this.rightArmRotation.toNbt());
        }

        if (!DEFAULT_LEFT_LEG_ROTATION.equals(this.leftLegRotation)) {
            nbtCompound.put("LeftLeg", this.leftLegRotation.toNbt());
        }

        if (!DEFAULT_RIGHT_LEG_ROTATION.equals(this.rightLegRotation)) {
            nbtCompound.put("RightLeg", this.rightLegRotation.toNbt());
        }

        return nbtCompound;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    protected void pushAwayCollidingEntities() {
        List<Entity> list = this.world.getEntities(this, this.getShape(), RIDEABLE_MINECART_FILTER);

        for (int i = 0; i < list.size(); i++) {
            Entity entity = list.get(i);
            if (this.squaredDistanceTo(entity) <= 0.2) {
                entity.push(this);
            }
        }
    }

    @Override
    public InteractionResult interactAt(PlayerEntity playerEntity, Vec3d vec3d, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (this.isMarker() || itemStack.getItem() == Items.NAME_TAG) {
            return InteractionResult.PASS;
        }

        if (!this.world.isClient && !playerEntity.isSpectator()) {
            EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
            if (itemStack.isEmpty()) {
                EquipmentSlot equipmentSlot2 = this.getSlotForPoint(vec3d);
                EquipmentSlot equipmentSlot3 = this.isDisabled(equipmentSlot2) ? equipmentSlot : equipmentSlot2;
                if (this.isEquipmentSlotFilled(equipmentSlot3)) {
                    this.swapItem(playerEntity, equipmentSlot3, itemStack, interactionHand);
                }
            } else {
                if (this.isDisabled(equipmentSlot)) {
                    return InteractionResult.FAIL;
                }

                if (equipmentSlot.getType() == EquipmentSlot.Type.HAND && !this.isShowArms()) {
                    return InteractionResult.FAIL;
                }

                this.swapItem(playerEntity, equipmentSlot, itemStack, interactionHand);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    protected EquipmentSlot getSlotForPoint(Vec3d vec3d) {
        EquipmentSlot equipmentSlot = EquipmentSlot.MAIN_HAND;
        boolean bl = this.isSmall();
        double d = bl ? vec3d.y * 2.0 : vec3d.y;
        EquipmentSlot equipmentSlot2 = EquipmentSlot.FEET;
        if (d >= 0.1 && d < 0.1 + (bl ? 0.8 : 0.45) && this.isEquipmentSlotFilled(equipmentSlot2)) {
            equipmentSlot = EquipmentSlot.FEET;
        } else if (d >= 0.9 + (bl ? 0.3 : 0.0) && d < 0.9 + (bl ? 1.0 : 0.7) && this.isEquipmentSlotFilled(EquipmentSlot.CHEST)) {
            equipmentSlot = EquipmentSlot.CHEST;
        } else if (d >= 0.4 && d < 0.4 + (bl ? 1.0 : 0.8) && this.isEquipmentSlotFilled(EquipmentSlot.LEGS)) {
            equipmentSlot = EquipmentSlot.LEGS;
        } else if (d >= 1.6 && this.isEquipmentSlotFilled(EquipmentSlot.HEAD)) {
            equipmentSlot = EquipmentSlot.HEAD;
        }

        return equipmentSlot;
    }

    private boolean isDisabled(EquipmentSlot equipmentSlot) {
        return (this.getDisabledSlots & 1 << equipmentSlot.getFilter()) != 0;
    }

    private void swapItem(PlayerEntity playerEntity, EquipmentSlot equipmentSlot, ItemStack itemStack, InteractionHand interactionHand) {
        ItemStack itemStack2 = this.getEquipment(equipmentSlot);
        if (itemStack2.isEmpty() || (this.getDisabledSlots & 1 << equipmentSlot.getFilter() + 8) == 0) {
            if (!itemStack2.isEmpty() || (this.getDisabledSlots & 1 << equipmentSlot.getFilter() + 16) == 0) {
                if (playerEntity.abilities.creativeMode && itemStack2.isEmpty() && !itemStack.isEmpty()) {
                    ItemStack itemStack3 = itemStack.copy();
                    itemStack3.setSize(1);
                    this.setEquipment(equipmentSlot, itemStack3);
                } else if (itemStack.isEmpty() || itemStack.getSize() <= 1) {
                    this.setEquipment(equipmentSlot, itemStack);
                    playerEntity.setItemInHand(interactionHand, itemStack2);
                } else if (itemStack2.isEmpty()) {
                    ItemStack itemStack4 = itemStack.copy();
                    itemStack4.setSize(1);
                    this.setEquipment(equipmentSlot, itemStack4);
                    itemStack.decrease(1);
                }
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.world.isClient || this.removed) {
            return false;
        }

        if (DamageSource.OUT_OF_WORLD.equals(damageSource)) {
            this.remove();
            return false;
        }

        if (this.isInvulnerable(damageSource) || this.invisible || this.isMarker()) {
            return false;
        }

        if (damageSource.isExplosive()) {
            this.onBroken();
            this.remove();
            return false;
        }

        if (DamageSource.FIRE.equals(damageSource)) {
            if (this.isOnFire()) {
                this.takeFireDamage(0.15F);
            } else {
                this.setOnFireFor(5);
            }

            return false;
        } else {
            if (DamageSource.ON_FIRE.equals(damageSource) && this.getHealth() > 0.5F) {
                this.takeFireDamage(4.0F);
                return false;
            }

            boolean bl = "arrow".equals(damageSource.getName());
            boolean bl2 = "player".equals(damageSource.getName());
            if (!bl2 && !bl) {
                return false;
            }

            if (damageSource.getSource() instanceof AbstractArrowEntity) {
                damageSource.getSource().remove();
            }

            if (damageSource.getAttacker() instanceof PlayerEntity && !((PlayerEntity)damageSource.getAttacker()).abilities.canModifyWorld) {
                return false;
            }

            if (damageSource.isCreativePlayer()) {
                this.playBreakSound();
                this.addBreakingParticles();
                this.remove();
                return false;
            }

            long l = this.world.getTime();
            if (l - this.lastDamageTime > 5L && !bl) {
                this.world.doEntityEvent(this, (byte)32);
                this.lastDamageTime = l;
            } else {
                this.onBrokenByPlayer();
                this.addBreakingParticles();
                this.remove();
            }

            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 32) {
            if (this.world.isClient) {
                this.world.playSound(this.x, this.y, this.z, SoundEvents.ENTITY_ARMORSTAND_HIT, this.getSoundCategory(), 0.3F, 1.0F, false);
                this.lastDamageTime = this.world.getTime();
            }
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(e) || e == 0.0) {
            e = 4.0;
        }

        e *= 64.0;
        return d < e * e;
    }

    private void addBreakingParticles() {
        if (this.world instanceof ServerWorld) {
            ((ServerWorld)this.world)
                .addParticle(
                    ParticleType.BLOCK_DUST,
                    this.x,
                    this.y + this.height / 1.5,
                    this.z,
                    10,
                    this.width / 4.0F,
                    this.height / 4.0F,
                    this.width / 4.0F,
                    0.05,
                    Block.serialize(Blocks.PLANKS.defaultState())
                );
        }
    }

    private void takeFireDamage(float f) {
        float g = this.getHealth();
        g -= f;
        if (g <= 0.5F) {
            this.onBroken();
            this.remove();
        } else {
            this.setHealth(g);
        }
    }

    private void onBrokenByPlayer() {
        Block.dropItem(this.world, new BlockPos(this), new ItemStack(Items.ARMOR_STAND));
        this.onBroken();
    }

    private void onBroken() {
        this.playBreakSound();

        for (int i = 0; i < this.itemsInHands.size(); i++) {
            ItemStack itemStack = this.itemsInHands.get(i);
            if (!itemStack.isEmpty()) {
                Block.dropItem(this.world, new BlockPos(this).up(), itemStack);
                this.itemsInHands.set(i, ItemStack.EMPTY);
            }
        }

        for (int j = 0; j < this.armor.size(); j++) {
            ItemStack itemStack2 = this.armor.get(j);
            if (!itemStack2.isEmpty()) {
                Block.dropItem(this.world, new BlockPos(this).up(), itemStack2);
                this.armor.set(j, ItemStack.EMPTY);
            }
        }
    }

    private void playBreakSound() {
        this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_ARMORSTAND_BREAK, this.getSoundCategory(), 1.0F, 1.0F);
    }

    @Override
    protected float bodyMovement(float f, float g) {
        this.lastBodyYaw = this.lastYaw;
        this.bodyYaw = this.yaw;
        return 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return this.isBaby() ? this.height * 0.5F : this.height * 0.9F;
    }

    @Override
    public double getRideHeight() {
        return this.isMarker() ? 0.0 : 0.1F;
    }

    @Override
    public void moveRelative(float f, float g) {
        if (!this.isNoGravity()) {
            super.moveRelative(f, g);
        }
    }

    @Override
    public void setBodyYaw(float f) {
        this.lastBodyYaw = this.lastYaw = f;
        this.lastHeadYaw = this.headYaw = f;
    }

    @Override
    public void setHeadYaw(float f) {
        this.lastBodyYaw = this.lastYaw = f;
        this.lastHeadYaw = this.headYaw = f;
    }

    @Override
    public void tick() {
        super.tick();
        Rotation rotation = this.syncedData.get(HEAD_ROTATION);
        if (!this.headRotation.equals(rotation)) {
            this.setHeadRotation(rotation);
        }

        Rotation rotation2 = this.syncedData.get(BODY_ROTATION);
        if (!this.bodyRotation.equals(rotation2)) {
            this.setBodyRotation(rotation2);
        }

        Rotation rotation3 = this.syncedData.get(LEFT_ARM_ROTATION);
        if (!this.leftArmRotation.equals(rotation3)) {
            this.setLeftArmRotation(rotation3);
        }

        Rotation rotation4 = this.syncedData.get(RIGHT_ARM_ROTATION);
        if (!this.rightArmRotation.equals(rotation4)) {
            this.setRightArmRotation(rotation4);
        }

        Rotation rotation5 = this.syncedData.get(LEFT_LEG_ROTATION);
        if (!this.leftLegRotation.equals(rotation5)) {
            this.setLeftLegRotation(rotation5);
        }

        Rotation rotation6 = this.syncedData.get(RIGHT_LEG_ROTATION);
        if (!this.rightLegRotation.equals(rotation6)) {
            this.setRightLegRotation(rotation6);
        }

        boolean bl = this.isMarker();
        if (!this.marker && bl) {
            this.updateSize(true);
            this.blocksBuilding = false;
        } else {
            if (!this.marker || bl) {
                return;
            }

            this.updateSize(false);
            this.blocksBuilding = true;
        }

        this.marker = bl;
    }

    private void updateSize(boolean bl) {
        double d = this.x;
        double e = this.y;
        double f = this.z;
        if (bl) {
            this.setSize(0.0F, 0.0F);
        } else {
            this.setSize(0.5F, 1.975F);
        }

        this.setPosition(d, e, f);
    }

    @Override
    protected void updateVisibility() {
        this.setInvisible(this.invisible);
    }

    @Override
    public void setInvisible(boolean bl) {
        this.invisible = bl;
        super.setInvisible(bl);
    }

    @Override
    public boolean isBaby() {
        return this.isSmall();
    }

    @Override
    public void discard() {
        this.remove();
    }

    @Override
    public boolean isImmuneToExplosions() {
        return this.isInvisible();
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior() {
        return this.isMarker() ? PistonMoveBehavior.IGNORE : super.getPistonMoveBehavior();
    }

    private void setSmall(boolean bl) {
        this.syncedData.set(SHARED_FLAGS, this.setFlag(this.syncedData.get(SHARED_FLAGS), 1, bl));
        this.onMarkerStatusUpdate(bl);
    }

    public boolean isSmall() {
        return (this.syncedData.get(SHARED_FLAGS) & 1) != 0;
    }

    private void setShowArms(boolean bl) {
        this.syncedData.set(SHARED_FLAGS, this.setFlag(this.syncedData.get(SHARED_FLAGS), 4, bl));
    }

    public boolean isShowArms() {
        return (this.syncedData.get(SHARED_FLAGS) & 4) != 0;
    }

    private void setArmsVisible(boolean bl) {
        this.syncedData.set(SHARED_FLAGS, this.setFlag(this.syncedData.get(SHARED_FLAGS), 8, bl));
    }

    public boolean isBasePlateVisible() {
        return (this.syncedData.get(SHARED_FLAGS) & 8) != 0;
    }

    private void setMarker(boolean bl) {
        this.syncedData.set(SHARED_FLAGS, this.setFlag(this.syncedData.get(SHARED_FLAGS), 16, bl));
    }

    public boolean isMarker() {
        return (this.syncedData.get(SHARED_FLAGS) & 16) != 0;
    }

    private byte setFlag(byte b, int i, boolean bl) {
        if (bl) {
            b = (byte)(b | i);
        } else {
            b = (byte)(b & ~i);
        }

        return b;
    }

    public void setHeadRotation(Rotation rotation) {
        this.headRotation = rotation;
        this.syncedData.set(HEAD_ROTATION, rotation);
    }

    public void setBodyRotation(Rotation rotation) {
        this.bodyRotation = rotation;
        this.syncedData.set(BODY_ROTATION, rotation);
    }

    public void setLeftArmRotation(Rotation rotation) {
        this.leftArmRotation = rotation;
        this.syncedData.set(LEFT_ARM_ROTATION, rotation);
    }

    public void setRightArmRotation(Rotation rotation) {
        this.rightArmRotation = rotation;
        this.syncedData.set(RIGHT_ARM_ROTATION, rotation);
    }

    public void setLeftLegRotation(Rotation rotation) {
        this.leftLegRotation = rotation;
        this.syncedData.set(LEFT_LEG_ROTATION, rotation);
    }

    public void setRightLegRotation(Rotation rotation) {
        this.rightLegRotation = rotation;
        this.syncedData.set(RIGHT_LEG_ROTATION, rotation);
    }

    public Rotation getHeadRotation() {
        return this.headRotation;
    }

    public Rotation getBodyRotation() {
        return this.bodyRotation;
    }

    @Environment(EnvType.CLIENT)
    public Rotation getLeftArmRotation() {
        return this.leftArmRotation;
    }

    @Environment(EnvType.CLIENT)
    public Rotation getRightArmRotation() {
        return this.rightArmRotation;
    }

    @Environment(EnvType.CLIENT)
    public Rotation getLeftLegRotation() {
        return this.leftLegRotation;
    }

    @Environment(EnvType.CLIENT)
    public Rotation getRightLegRotation() {
        return this.rightLegRotation;
    }

    @Override
    public boolean hasCollision() {
        return super.hasCollision() && !this.isMarker();
    }

    @Override
    public Arm getMainArm() {
        return Arm.RIGHT;
    }

    @Override
    protected SoundEvent getFallSound(int i) {
        return SoundEvents.ENTITY_ARMORSTAND_FALL;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_ARMORSTAND_HIT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ARMORSTAND_BREAK;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
    }

    @Override
    public boolean isAffectedBySplashPotions() {
        return false;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (SHARED_FLAGS.equals(dataAttribute)) {
            this.onMarkerStatusUpdate(this.isBaby());
        }

        super.onDataValueChanged(dataAttribute);
    }

    public void onMarkerStatusUpdate(boolean bl) {
        this.m_55265796(bl ? 0.5F : 1.0F);
    }

    @Override
    protected final void setSize(float f, float g) {
        boolean bl = this.f_83466435 > 0.0F && this.f_81260934 > 0.0F;
        this.f_83466435 = f;
        this.f_81260934 = g;
        if (!bl) {
            this.m_55265796(1.0F);
        }
    }

    protected final void m_55265796(float f) {
        super.setSize(this.f_83466435 * f, this.f_81260934 * f);
    }

    @Override
    public boolean canAttack() {
        return false;
    }
}


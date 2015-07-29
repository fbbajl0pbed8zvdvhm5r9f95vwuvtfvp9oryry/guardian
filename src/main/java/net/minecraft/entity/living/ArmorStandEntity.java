package net.minecraft.entity.living;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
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
    public static final int f_17650154 = 1 << EquipmentSlot.MAIN_HAND.getFilter();
    public static final int f_93471320 = 1 << EquipmentSlot.FEET.getFilter();
    public static final int f_98074193 = 1 << EquipmentSlot.LEGS.getFilter();
    public static final int f_09666189 = 1 << EquipmentSlot.CHEST.getFilter();
    public static final int f_82588485 = 1 << EquipmentSlot.HEAD.getFilter();
    public static final int f_05580998 = 1 << EquipmentSlot.OFF_HAND.getFilter();
    public static final int SHARED_FLAGS = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int HEAD_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int BODY_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int LEFT_ARM_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int RIGHT_ARM_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int LEFT_LEG_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    public static final int RIGHT_LEG_ROTATION = SyncedData.registerEntity(ArmorStandEntity.class);
    private final ItemStack[] itemsInHands = new ItemStack[2];
    private final ItemStack[] armor = new ItemStack[4];
    private boolean invisible;
    private long lastDamageTime;
    private int getDisabledSlots;
    private boolean marker;
    private Rotation headRotation = DEFAULT_HEAD_ROTATION;
    private Rotation bodyRotation = DEFAULT_BODY_ROTATION;
    private Rotation leftArmRotation = DEFAULT_LEFT_ARM_ROTATION;
    private Rotation rightArmRotation = DEFAULT_RIGHT_ARM_ROTATION;
    private Rotation leftLegRotation = DEFAULT_LEFT_LEG_ROTATION;
    private Rotation rightLegRotation = DEFAULT_RIGHT_LEG_ROTATION;

    public ArmorStandEntity(World world) {
        super(world);
        this.setSilent(true);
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
        this.syncedData.register(SHARED_FLAGS, Byte.valueOf((byte)0));
        this.syncedData.register(HEAD_ROTATION, DEFAULT_HEAD_ROTATION);
        this.syncedData.register(BODY_ROTATION, DEFAULT_BODY_ROTATION);
        this.syncedData.register(LEFT_ARM_ROTATION, DEFAULT_LEFT_ARM_ROTATION);
        this.syncedData.register(RIGHT_ARM_ROTATION, DEFAULT_RIGHT_ARM_ROTATION);
        this.syncedData.register(LEFT_LEG_ROTATION, DEFAULT_LEFT_LEG_ROTATION);
        this.syncedData.register(RIGHT_LEG_ROTATION, DEFAULT_RIGHT_LEG_ROTATION);
    }

    @Override
    public Iterable<ItemStack> getItemsInHands() {
        return Arrays.asList(this.itemsInHands);
    }

    @Override
    public Iterable<ItemStack> getArmor() {
        return Arrays.asList(this.armor);
    }

    @Override
    public ItemStack getEquipment(EquipmentSlot equipmentSlot) {
        ItemStack itemStack = null;
        switch (equipmentSlot.getType()) {
            case HAND:
                itemStack = this.itemsInHands[equipmentSlot.getId()];
                break;
            case ARMOR:
                itemStack = this.armor[equipmentSlot.getId()];
        }

        return itemStack;
    }

    @Override
    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        switch (equipmentSlot.getType()) {
            case HAND:
                this.itemsInHands[equipmentSlot.getId()] = itemStack;
                break;
            case ARMOR:
                this.armor[equipmentSlot.getId()] = itemStack;
        }
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        EquipmentSlot equipmentSlot;
        if (i == 98) {
            equipmentSlot = EquipmentSlot.MAIN_HAND;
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

        if (itemStack != null
            && MobEntity.getEquipmentSlot(itemStack) != equipmentSlot
            && (equipmentSlot != EquipmentSlot.HEAD || !(itemStack.getItem() instanceof BlockItem))) {
            return false;
        }

        this.setEquipment(equipmentSlot, itemStack);
        return true;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.armor.length; i++) {
            NbtCompound nbtCompound2 = new NbtCompound();
            if (this.armor[i] != null) {
                this.armor[i].writeNbt(nbtCompound2);
            }

            nbtList.addElement(nbtCompound2);
        }

        nbtCompound.put("ArmorItems", nbtList);
        NbtList nbtList2 = new NbtList();

        for (int j = 0; j < this.itemsInHands.length; j++) {
            NbtCompound nbtCompound3 = new NbtCompound();
            if (this.itemsInHands[j] != null) {
                this.itemsInHands[j].writeNbt(nbtCompound3);
            }

            nbtList2.addElement(nbtCompound3);
        }

        nbtCompound.put("HandItems", nbtList2);
        if (this.isCustomNameVisible() && (this.getCustomName() == null || this.getCustomName().isEmpty())) {
            nbtCompound.putBoolean("CustomNameVisible", this.isCustomNameVisible());
        }

        nbtCompound.putBoolean("Invisible", this.isInvisible());
        nbtCompound.putBoolean("Small", this.isSmall());
        nbtCompound.putBoolean("ShowArms", this.isShowArms());
        nbtCompound.putInt("DisabledSlots", this.getDisabledSlots);
        nbtCompound.putBoolean("NoGravity", this.isNoGravity());
        nbtCompound.putBoolean("NoBasePlate", this.isBasePlateVisible());
        if (this.isMarker()) {
            nbtCompound.putBoolean("Marker", this.isMarker());
        }

        nbtCompound.put("Pose", this.getPose());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Equipment", 9)) {
            ItemStack[] itemStacks = new ItemStack[5];
            NbtList nbtList = nbtCompound.getList("Equipment", 10);

            for (int i = 0; i < itemStacks.length; i++) {
                itemStacks[i] = ItemStack.fromNbt(nbtList.getCompound(i));
            }

            this.itemsInHands[EquipmentSlot.MAIN_HAND.getId()] = itemStacks[0];
            this.armor[EquipmentSlot.FEET.getId()] = itemStacks[1];
            this.armor[EquipmentSlot.LEGS.getId()] = itemStacks[2];
            this.armor[EquipmentSlot.CHEST.getId()] = itemStacks[3];
            this.armor[EquipmentSlot.HEAD.getId()] = itemStacks[4];
        } else {
            if (nbtCompound.contains("ArmorItems", 9)) {
                NbtList nbtList2 = nbtCompound.getList("ArmorItems", 10);

                for (int j = 0; j < this.armor.length; j++) {
                    this.armor[j] = ItemStack.fromNbt(nbtList2.getCompound(j));
                }
            }

            if (nbtCompound.contains("HandItems", 9)) {
                NbtList nbtList3 = nbtCompound.getList("HandItems", 10);

                for (int k = 0; k < this.itemsInHands.length; k++) {
                    this.itemsInHands[k] = ItemStack.fromNbt(nbtList3.getCompound(k));
                }
            }
        }

        this.setInvisible(nbtCompound.getBoolean("Invisible"));
        this.setSmall(nbtCompound.getBoolean("Small"));
        this.setShowArms(nbtCompound.getBoolean("ShowArms"));
        this.getDisabledSlots = nbtCompound.getInt("DisabledSlots");
        this.setNoGravity(nbtCompound.getBoolean("NoGravity"));
        this.setArmsVisible(nbtCompound.getBoolean("NoBasePlate"));
        this.setMarker(nbtCompound.getBoolean("Marker"));
        this.marker = !this.isMarker();
        this.noClip = this.isNoGravity();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Pose");
        this.setPose(nbtCompound2);
    }

    private void setPose(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Head", 5);
        if (!nbtList.isEmpty()) {
            this.setHeadRotation(new Rotation(nbtList));
        } else {
            this.setHeadRotation(DEFAULT_HEAD_ROTATION);
        }

        NbtList nbtList2 = nbtCompound.getList("Body", 5);
        if (!nbtList2.isEmpty()) {
            this.setBodyRotation(new Rotation(nbtList2));
        } else {
            this.setBodyRotation(DEFAULT_BODY_ROTATION);
        }

        NbtList nbtList3 = nbtCompound.getList("LeftArm", 5);
        if (!nbtList3.isEmpty()) {
            this.setLeftArmRotation(new Rotation(nbtList3));
        } else {
            this.setLeftArmRotation(DEFAULT_LEFT_ARM_ROTATION);
        }

        NbtList nbtList4 = nbtCompound.getList("RightArm", 5);
        if (!nbtList4.isEmpty()) {
            this.setRightArmRotation(new Rotation(nbtList4));
        } else {
            this.setRightArmRotation(DEFAULT_RIGHT_ARM_ROTATION);
        }

        NbtList nbtList5 = nbtCompound.getList("LeftLeg", 5);
        if (!nbtList5.isEmpty()) {
            this.setLeftLegRotation(new Rotation(nbtList5));
        } else {
            this.setLeftLegRotation(DEFAULT_LEFT_LEG_ROTATION);
        }

        NbtList nbtList6 = nbtCompound.getList("RightLeg", 5);
        if (!nbtList6.isEmpty()) {
            this.setRightLegRotation(new Rotation(nbtList6));
        } else {
            this.setRightLegRotation(DEFAULT_RIGHT_LEG_ROTATION);
        }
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
        List<Entity> list = this.world.getEntities(this, this.getShape());
        if (list != null && !list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                if (entity instanceof MinecartEntity
                    && ((MinecartEntity)entity).getMinecartType() == MinecartEntity.Type.RIDEABLE
                    && this.squaredDistanceTo(entity) <= 0.2) {
                    entity.push(this);
                }
            }
        }
    }

    @Override
    public InteractionResult interactAt(PlayerEntity playerEntity, Vec3d vec3d, ItemStack itemStack, InteractionHand interactionHand) {
        if (this.isMarker()) {
            return InteractionResult.CANT_USE;
        }

        if (!this.world.isClient && !playerEntity.isSpectator()) {
            EquipmentSlot equipmentSlot = EquipmentSlot.MAIN_HAND;
            boolean bl = itemStack != null;
            Item item = bl ? itemStack.getItem() : null;
            if (bl && item instanceof ArmorItem) {
                equipmentSlot = ((ArmorItem)item).slot;
            }

            if (bl && (item == Items.SKULL || item == Item.byBlock(Blocks.PUMPKIN))) {
                equipmentSlot = EquipmentSlot.HEAD;
            }

            double d = 0.1;
            double e = 0.9;
            double f = 0.4;
            double g = 1.6;
            EquipmentSlot equipmentSlot2 = EquipmentSlot.MAIN_HAND;
            boolean bl2 = this.isSmall();
            double h = bl2 ? vec3d.y * 2.0 : vec3d.y;
            if (h >= 0.1 && h < 0.1 + (bl2 ? 0.8 : 0.45) && this.getEquipment(EquipmentSlot.FEET) != null) {
                equipmentSlot2 = EquipmentSlot.FEET;
            } else if (h >= 0.9 + (bl2 ? 0.3 : 0.0) && h < 0.9 + (bl2 ? 1.0 : 0.7) && this.getEquipment(EquipmentSlot.CHEST) != null) {
                equipmentSlot2 = EquipmentSlot.CHEST;
            } else if (h >= 0.4 && h < 0.4 + (bl2 ? 1.0 : 0.8) && this.getEquipment(EquipmentSlot.LEGS) != null) {
                equipmentSlot2 = EquipmentSlot.LEGS;
            } else if (h >= 1.6 && this.getEquipment(EquipmentSlot.HEAD) != null) {
                equipmentSlot2 = EquipmentSlot.HEAD;
            }

            boolean bl3 = this.getEquipment(equipmentSlot2) != null;
            if ((this.getDisabledSlots & 1 << equipmentSlot2.getFilter()) != 0 || (this.getDisabledSlots & 1 << equipmentSlot.getFilter()) != 0) {
                equipmentSlot2 = equipmentSlot;
                if ((this.getDisabledSlots & 1 << equipmentSlot2.getFilter()) != 0) {
                    if ((this.getDisabledSlots & f_17650154) != 0) {
                        return InteractionResult.FAILURE;
                    }

                    equipmentSlot2 = EquipmentSlot.MAIN_HAND;
                }
            }

            if (bl && equipmentSlot == EquipmentSlot.MAIN_HAND && !this.isShowArms()) {
                return InteractionResult.FAILURE;
            }

            if (bl) {
                this.swapItem(playerEntity, equipmentSlot, itemStack, interactionHand);
            } else if (bl3) {
                this.swapItem(playerEntity, equipmentSlot2, itemStack, interactionHand);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    private void swapItem(PlayerEntity playerEntity, EquipmentSlot equipmentSlot, ItemStack itemStack, InteractionHand interactionHand) {
        ItemStack itemStack2 = this.getEquipment(equipmentSlot);
        if (itemStack2 == null || (this.getDisabledSlots & 1 << equipmentSlot.getFilter() + 8) == 0) {
            if (itemStack2 != null || (this.getDisabledSlots & 1 << equipmentSlot.getFilter() + 16) == 0) {
                if (playerEntity.abilities.creativeMode && (itemStack2 == null || itemStack2.getItem() == Item.byBlock(Blocks.AIR)) && itemStack != null) {
                    ItemStack itemStack3 = itemStack.copy();
                    itemStack3.size = 1;
                    this.setEquipment(equipmentSlot, itemStack3);
                } else if (itemStack == null || itemStack.size <= 1) {
                    this.setEquipment(equipmentSlot, itemStack);
                    playerEntity.setItemInHand(interactionHand, itemStack2);
                } else if (itemStack2 == null) {
                    ItemStack itemStack4 = itemStack.copy();
                    itemStack4.size = 1;
                    this.setEquipment(equipmentSlot, itemStack4);
                    itemStack.size--;
                }
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.world.isClient) {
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
            if (!this.isOnFire()) {
                this.setOnFireFor(5);
            } else {
                this.takeFireDamage(0.15F);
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
                this.addBreakingParticles();
                this.remove();
                return false;
            }

            long l = this.world.getTime();
            if (l - this.lastDamageTime > 5L && !bl) {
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
        for (int i = 0; i < this.itemsInHands.length; i++) {
            if (this.itemsInHands[i] != null && this.itemsInHands[i].size > 0) {
                if (this.itemsInHands[i] != null) {
                    Block.dropItem(this.world, new BlockPos(this).up(), this.itemsInHands[i]);
                }

                this.itemsInHands[i] = null;
            }
        }

        for (int j = 0; j < this.armor.length; j++) {
            if (this.armor[j] != null && this.armor[j].size > 0) {
                if (this.armor[j] != null) {
                    Block.dropItem(this.world, new BlockPos(this).up(), this.armor[j]);
                }

                this.armor[j] = null;
            }
        }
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
    public void moveRelative(float f, float g) {
        if (!this.isNoGravity()) {
            super.moveRelative(f, g);
        }
    }

    @Override
    public void tick() {
        super.tick();
        Rotation rotation = this.syncedData.getRotation(HEAD_ROTATION);
        if (!this.headRotation.equals(rotation)) {
            this.setHeadRotation(rotation);
        }

        Rotation rotation2 = this.syncedData.getRotation(BODY_ROTATION);
        if (!this.bodyRotation.equals(rotation2)) {
            this.setBodyRotation(rotation2);
        }

        Rotation rotation3 = this.syncedData.getRotation(LEFT_ARM_ROTATION);
        if (!this.leftArmRotation.equals(rotation3)) {
            this.setLeftArmRotation(rotation3);
        }

        Rotation rotation4 = this.syncedData.getRotation(RIGHT_ARM_ROTATION);
        if (!this.rightArmRotation.equals(rotation4)) {
            this.setRightArmRotation(rotation4);
        }

        Rotation rotation5 = this.syncedData.getRotation(LEFT_LEG_ROTATION);
        if (!this.leftLegRotation.equals(rotation5)) {
            this.setLeftLegRotation(rotation5);
        }

        Rotation rotation6 = this.syncedData.getRotation(RIGHT_LEG_ROTATION);
        if (!this.rightLegRotation.equals(rotation6)) {
            this.setRightLegRotation(rotation6);
        }

        boolean bl = this.isMarker();
        if (!this.marker && bl) {
            this.updateSize(false);
        } else {
            if (!this.marker || bl) {
                return;
            }

            this.updateSize(true);
        }

        this.marker = bl;
    }

    private void updateSize(boolean bl) {
        double d = this.x;
        double e = this.y;
        double f = this.z;
        if (bl) {
            this.setSize(0.5F, 1.975F);
        } else {
            this.setSize(0.0F, 0.0F);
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

    private void setSmall(boolean bl) {
        byte b = this.syncedData.getByte(SHARED_FLAGS);
        if (bl) {
            b = (byte)(b | 1);
        } else {
            b = (byte)(b & -2);
        }

        this.syncedData.update(SHARED_FLAGS, b);
    }

    public boolean isSmall() {
        return (this.syncedData.getByte(SHARED_FLAGS) & 1) != 0;
    }

    private void setNoGravity(boolean bl) {
        byte b = this.syncedData.getByte(SHARED_FLAGS);
        if (bl) {
            b = (byte)(b | 2);
        } else {
            b = (byte)(b & -3);
        }

        this.syncedData.update(SHARED_FLAGS, b);
    }

    public boolean isNoGravity() {
        return (this.syncedData.getByte(SHARED_FLAGS) & 2) != 0;
    }

    private void setShowArms(boolean bl) {
        byte b = this.syncedData.getByte(SHARED_FLAGS);
        if (bl) {
            b = (byte)(b | 4);
        } else {
            b = (byte)(b & -5);
        }

        this.syncedData.update(SHARED_FLAGS, b);
    }

    public boolean isShowArms() {
        return (this.syncedData.getByte(SHARED_FLAGS) & 4) != 0;
    }

    private void setArmsVisible(boolean bl) {
        byte b = this.syncedData.getByte(SHARED_FLAGS);
        if (bl) {
            b = (byte)(b | 8);
        } else {
            b = (byte)(b & -9);
        }

        this.syncedData.update(SHARED_FLAGS, b);
    }

    public boolean isBasePlateVisible() {
        return (this.syncedData.getByte(SHARED_FLAGS) & 8) != 0;
    }

    private void setMarker(boolean bl) {
        byte b = this.syncedData.getByte(SHARED_FLAGS);
        if (bl) {
            b = (byte)(b | 16);
        } else {
            b = (byte)(b & -17);
        }

        this.syncedData.update(SHARED_FLAGS, b);
    }

    public boolean isMarker() {
        return (this.syncedData.getByte(SHARED_FLAGS) & 16) != 0;
    }

    public void setHeadRotation(Rotation rotation) {
        this.headRotation = rotation;
        this.syncedData.update(HEAD_ROTATION, rotation);
    }

    public void setBodyRotation(Rotation rotation) {
        this.bodyRotation = rotation;
        this.syncedData.update(BODY_ROTATION, rotation);
    }

    public void setLeftArmRotation(Rotation rotation) {
        this.leftArmRotation = rotation;
        this.syncedData.update(LEFT_ARM_ROTATION, rotation);
    }

    public void setRightArmRotation(Rotation rotation) {
        this.rightArmRotation = rotation;
        this.syncedData.update(RIGHT_ARM_ROTATION, rotation);
    }

    public void setLeftLegRotation(Rotation rotation) {
        this.leftLegRotation = rotation;
        this.syncedData.update(LEFT_LEG_ROTATION, rotation);
    }

    public void setRightLegRotation(Rotation rotation) {
        this.rightLegRotation = rotation;
        this.syncedData.update(RIGHT_LEG_ROTATION, rotation);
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

    @Environment(EnvType.CLIENT)
    @Override
    public Arm getMainArm() {
        return Arm.RIGHT;
    }
}


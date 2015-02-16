package net.minecraft.entity.living;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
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
import net.minecraft.world.World;

public class ArmorStandEntity extends LivingEntity {
    private static final Rotation DEFAULT_HEAD_ROTATION = new Rotation(0.0F, 0.0F, 0.0F);
    private static final Rotation DEFAULT_BODY_ROTATION = new Rotation(0.0F, 0.0F, 0.0F);
    private static final Rotation DEFAULT_LEFT_ARM_ROTATION = new Rotation(-10.0F, 0.0F, -10.0F);
    private static final Rotation DEFAULT_RIGHT_ARM_ROTATION = new Rotation(-15.0F, 0.0F, 10.0F);
    private static final Rotation DEFAULT_LEFT_LEG_ROTATION = new Rotation(-1.0F, 0.0F, -1.0F);
    private static final Rotation DEFAULT_RIGHT_LEG_ROTATION = new Rotation(1.0F, 0.0F, 1.0F);
    private final ItemStack[] equipment = new ItemStack[5];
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
        this.syncedData.register(10, (byte)0);
        this.syncedData.register(11, DEFAULT_HEAD_ROTATION);
        this.syncedData.register(12, DEFAULT_BODY_ROTATION);
        this.syncedData.register(13, DEFAULT_LEFT_ARM_ROTATION);
        this.syncedData.register(14, DEFAULT_RIGHT_ARM_ROTATION);
        this.syncedData.register(15, DEFAULT_LEFT_LEG_ROTATION);
        this.syncedData.register(16, DEFAULT_RIGHT_LEG_ROTATION);
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipment(int i) {
        return this.equipment[i];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getArmor(int i) {
        return this.equipment[i + 1];
    }

    @Override
    public void setEquipment(int i, ItemStack itemStack) {
        this.equipment[i] = itemStack;
    }

    @Override
    public ItemStack[] getEquipment() {
        return this.equipment;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        int j;
        if (i == 99) {
            j = 0;
        } else {
            j = i - 100 + 1;
            if (j < 0 || j >= this.equipment.length) {
                return false;
            }
        }

        if (itemStack != null && MobEntity.getEquipmentSlot(itemStack) != j && (j != 4 || !(itemStack.getItem() instanceof BlockItem))) {
            return false;
        }

        this.setEquipment(j, itemStack);
        return true;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.equipment.length; i++) {
            NbtCompound nbtCompound2 = new NbtCompound();
            if (this.equipment[i] != null) {
                this.equipment[i].writeNbt(nbtCompound2);
            }

            nbtList.addElement(nbtCompound2);
        }

        nbtCompound.put("Equipment", nbtList);
        if (this.isCustomNameVisible() && (this.getCustomName() == null || this.getCustomName().length() == 0)) {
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
            NbtList nbtList = nbtCompound.getList("Equipment", 10);

            for (int i = 0; i < this.equipment.length; i++) {
                this.equipment[i] = ItemStack.fromNbt(nbtList.getCompound(i));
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
        if (nbtList.size() > 0) {
            this.setHeadRotation(new Rotation(nbtList));
        } else {
            this.setHeadRotation(DEFAULT_HEAD_ROTATION);
        }

        NbtList nbtList2 = nbtCompound.getList("Body", 5);
        if (nbtList2.size() > 0) {
            this.setBodyRotation(new Rotation(nbtList2));
        } else {
            this.setBodyRotation(DEFAULT_BODY_ROTATION);
        }

        NbtList nbtList3 = nbtCompound.getList("LeftArm", 5);
        if (nbtList3.size() > 0) {
            this.setLeftArmRotation(new Rotation(nbtList3));
        } else {
            this.setLeftArmRotation(DEFAULT_LEFT_ARM_ROTATION);
        }

        NbtList nbtList4 = nbtCompound.getList("RightArm", 5);
        if (nbtList4.size() > 0) {
            this.setRightArmRotation(new Rotation(nbtList4));
        } else {
            this.setRightArmRotation(DEFAULT_RIGHT_ARM_ROTATION);
        }

        NbtList nbtList5 = nbtCompound.getList("LeftLeg", 5);
        if (nbtList5.size() > 0) {
            this.setLeftLegRotation(new Rotation(nbtList5));
        } else {
            this.setLeftLegRotation(DEFAULT_LEFT_LEG_ROTATION);
        }

        NbtList nbtList6 = nbtCompound.getList("RightLeg", 5);
        if (nbtList6.size() > 0) {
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
    public boolean interactAt(PlayerEntity playerEntity, Vec3d vec3d) {
        if (this.isMarker()) {
            return false;
        }

        if (!this.world.isClient && !playerEntity.isSpectator()) {
            int i = 0;
            ItemStack itemStack = playerEntity.getItemInHand();
            boolean bl = itemStack != null;
            if (bl && itemStack.getItem() instanceof ArmorItem) {
                ArmorItem armorItem = (ArmorItem)itemStack.getItem();
                if (armorItem.slot == 3) {
                    i = 1;
                } else if (armorItem.slot == 2) {
                    i = 2;
                } else if (armorItem.slot == 1) {
                    i = 3;
                } else if (armorItem.slot == 0) {
                    i = 4;
                }
            }

            if (bl && (itemStack.getItem() == Items.SKULL || itemStack.getItem() == Item.byBlock(Blocks.PUMPKIN))) {
                i = 4;
            }

            double d = 0.1;
            double e = 0.9;
            double f = 0.4;
            double g = 1.6;
            int j = 0;
            boolean bl2 = this.isSmall();
            double h = bl2 ? vec3d.y * 2.0 : vec3d.y;
            if (h >= 0.1 && h < 0.1 + (bl2 ? 0.8 : 0.45) && this.equipment[1] != null) {
                j = 1;
            } else if (h >= 0.9 + (bl2 ? 0.3 : 0.0) && h < 0.9 + (bl2 ? 1.0 : 0.7) && this.equipment[3] != null) {
                j = 3;
            } else if (h >= 0.4 && h < 0.4 + (bl2 ? 1.0 : 0.8) && this.equipment[2] != null) {
                j = 2;
            } else if (h >= 1.6 && this.equipment[4] != null) {
                j = 4;
            }

            boolean bl3 = this.equipment[j] != null;
            if ((this.getDisabledSlots & 1 << j) != 0 || (this.getDisabledSlots & 1 << i) != 0) {
                j = i;
                if ((this.getDisabledSlots & 1 << j) != 0) {
                    if ((this.getDisabledSlots & 1) != 0) {
                        return true;
                    }

                    j = 0;
                }
            }

            if (bl && i == 0 && !this.isShowArms()) {
                return true;
            }

            if (bl) {
                this.swapItem(playerEntity, i);
            } else if (bl3) {
                this.swapItem(playerEntity, j);
            }

            return true;
        } else {
            return true;
        }
    }

    private void swapItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = this.equipment[i];
        if (itemStack == null || (this.getDisabledSlots & 1 << i + 8) == 0) {
            if (itemStack != null || (this.getDisabledSlots & 1 << i + 16) == 0) {
                int j = playerEntity.inventory.selectedSlot;
                ItemStack itemStack2 = playerEntity.inventory.getItem(j);
                if (playerEntity.abilities.creativeMode && (itemStack == null || itemStack.getItem() == Item.byBlock(Blocks.AIR)) && itemStack2 != null) {
                    ItemStack itemStack3 = itemStack2.copy();
                    itemStack3.size = 1;
                    this.setEquipment(i, itemStack3);
                } else if (itemStack2 == null || itemStack2.size <= 1) {
                    this.setEquipment(i, itemStack2);
                    playerEntity.inventory.setItem(j, itemStack);
                } else if (itemStack == null) {
                    ItemStack itemStack4 = itemStack2.copy();
                    itemStack4.size = 1;
                    this.setEquipment(i, itemStack4);
                    itemStack2.size--;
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

            if (damageSource.getSource() instanceof ArrowEntity) {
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
        for (int i = 0; i < this.equipment.length; i++) {
            if (this.equipment[i] != null && this.equipment[i].size > 0) {
                if (this.equipment[i] != null) {
                    Block.dropItem(this.world, new BlockPos(this).up(), this.equipment[i]);
                }

                this.equipment[i] = null;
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
        Rotation rotation = this.syncedData.getRotation(11);
        if (!this.headRotation.equals(rotation)) {
            this.setHeadRotation(rotation);
        }

        Rotation rotation2 = this.syncedData.getRotation(12);
        if (!this.bodyRotation.equals(rotation2)) {
            this.setBodyRotation(rotation2);
        }

        Rotation rotation3 = this.syncedData.getRotation(13);
        if (!this.leftArmRotation.equals(rotation3)) {
            this.setLeftArmRotation(rotation3);
        }

        Rotation rotation4 = this.syncedData.getRotation(14);
        if (!this.rightArmRotation.equals(rotation4)) {
            this.setRightArmRotation(rotation4);
        }

        Rotation rotation5 = this.syncedData.getRotation(15);
        if (!this.leftLegRotation.equals(rotation5)) {
            this.setLeftLegRotation(rotation5);
        }

        Rotation rotation6 = this.syncedData.getRotation(16);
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
        byte b = this.syncedData.getByte(10);
        if (bl) {
            b = (byte)(b | 1);
        } else {
            b = (byte)(b & -2);
        }

        this.syncedData.update(10, b);
    }

    public boolean isSmall() {
        return (this.syncedData.getByte(10) & 1) != 0;
    }

    private void setNoGravity(boolean bl) {
        byte b = this.syncedData.getByte(10);
        if (bl) {
            b = (byte)(b | 2);
        } else {
            b = (byte)(b & -3);
        }

        this.syncedData.update(10, b);
    }

    public boolean isNoGravity() {
        return (this.syncedData.getByte(10) & 2) != 0;
    }

    private void setShowArms(boolean bl) {
        byte b = this.syncedData.getByte(10);
        if (bl) {
            b = (byte)(b | 4);
        } else {
            b = (byte)(b & -5);
        }

        this.syncedData.update(10, b);
    }

    public boolean isShowArms() {
        return (this.syncedData.getByte(10) & 4) != 0;
    }

    private void setArmsVisible(boolean bl) {
        byte b = this.syncedData.getByte(10);
        if (bl) {
            b = (byte)(b | 8);
        } else {
            b = (byte)(b & -9);
        }

        this.syncedData.update(10, b);
    }

    public boolean isBasePlateVisible() {
        return (this.syncedData.getByte(10) & 8) != 0;
    }

    private void setMarker(boolean bl) {
        byte b = this.syncedData.getByte(10);
        if (bl) {
            b = (byte)(b | 16);
        } else {
            b = (byte)(b & -17);
        }

        this.syncedData.update(10, b);
    }

    public boolean isMarker() {
        return (this.syncedData.getByte(10) & 16) != 0;
    }

    public void setHeadRotation(Rotation rotation) {
        this.headRotation = rotation;
        this.syncedData.update(11, rotation);
    }

    public void setBodyRotation(Rotation rotation) {
        this.bodyRotation = rotation;
        this.syncedData.update(12, rotation);
    }

    public void setLeftArmRotation(Rotation rotation) {
        this.leftArmRotation = rotation;
        this.syncedData.update(13, rotation);
    }

    public void setRightArmRotation(Rotation rotation) {
        this.rightArmRotation = rotation;
        this.syncedData.update(14, rotation);
    }

    public void setLeftLegRotation(Rotation rotation) {
        this.leftLegRotation = rotation;
        this.syncedData.update(15, rotation);
    }

    public void setRightLegRotation(Rotation rotation) {
        this.rightLegRotation = rotation;
        this.syncedData.update(16, rotation);
    }

    public Rotation getHeadRotation() {
        return this.headRotation;
    }

    public Rotation getBodyRotation() {
        return this.bodyRotation;
    }

    @Override
    public boolean hasCollision() {
        return super.hasCollision() && !this.isMarker();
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
}


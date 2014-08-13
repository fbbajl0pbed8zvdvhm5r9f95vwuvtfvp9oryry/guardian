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
import net.minecraft.entity.vehicle.MinecartEntity__Type;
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
    private Rotation headRotation = DEFAULT_HEAD_ROTATION;
    private Rotation bodyRotation = DEFAULT_BODY_ROTATION;
    private Rotation leftArmRotation = DEFAULT_LEFT_ARM_ROTATION;
    private Rotation rightArmRotation = DEFAULT_RIGHT_ARM_ROTATION;
    private Rotation leftLegRotation = DEFAULT_LEFT_LEG_ROTATION;
    private Rotation rightLegRotation = DEFAULT_RIGHT_LEG_ROTATION;

    public ArmorStandEntity(World var1) {
        super(var1);
        this.setSilent(true);
        this.noClip = this.isNoGravity();
        this.setSize(0.5F, 1.975F);
    }

    public ArmorStandEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.setPosition(var2, var4, var6);
    }

    @Override
    public boolean isLocallyControlled() {
        return super.isLocallyControlled() && !this.isNoGravity();
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(10, (byte)0);
        this.syncedData.register(11, DEFAULT_HEAD_ROTATION.getPitch());
        this.syncedData.register(12, DEFAULT_HEAD_ROTATION.getYaw());
        this.syncedData.register(13, DEFAULT_HEAD_ROTATION.getRoll());
        this.syncedData.register(14, DEFAULT_BODY_ROTATION.getPitch());
        this.syncedData.register(15, DEFAULT_BODY_ROTATION.getYaw());
        this.syncedData.register(16, DEFAULT_BODY_ROTATION.getRoll());
        this.syncedData.register(17, DEFAULT_LEFT_ARM_ROTATION.getPitch());
        this.syncedData.register(18, DEFAULT_LEFT_ARM_ROTATION.getYaw());
        this.syncedData.register(19, DEFAULT_LEFT_ARM_ROTATION.getRoll());
        this.syncedData.register(20, DEFAULT_RIGHT_ARM_ROTATION.getPitch());
        this.syncedData.register(21, DEFAULT_RIGHT_ARM_ROTATION.getYaw());
        this.syncedData.register(22, DEFAULT_RIGHT_ARM_ROTATION.getRoll());
        this.syncedData.register(23, DEFAULT_LEFT_LEG_ROTATION.getPitch());
        this.syncedData.register(24, DEFAULT_LEFT_LEG_ROTATION.getYaw());
        this.syncedData.register(25, DEFAULT_LEFT_LEG_ROTATION.getRoll());
        this.syncedData.register(26, DEFAULT_RIGHT_LEG_ROTATION.getPitch());
        this.syncedData.register(27, DEFAULT_RIGHT_LEG_ROTATION.getYaw());
        this.syncedData.register(28, DEFAULT_RIGHT_LEG_ROTATION.getRoll());
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipment(int var1) {
        return this.equipment[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getArmor(int var1) {
        return this.equipment[var1 + 1];
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
        this.equipment[var1] = var2;
    }

    @Override
    public ItemStack[] getEquipment() {
        return this.equipment;
    }

    @Override
    public boolean replaceItem(int var1, ItemStack var2) {
        int var3;
        if (var1 == 99) {
            var3 = 0;
        } else {
            var3 = var1 - 100 + 1;
            if (var3 < 0 || var3 >= this.equipment.length) {
                return false;
            }
        }

        if (var2 != null && MobEntity.getEquipmentSlot(var2) != var3 && (var3 != 4 || !(var2.getItem() instanceof BlockItem))) {
            return false;
        }

        this.setEquipment(var3, var2);
        return true;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.equipment.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.equipment[var3] != null) {
                this.equipment[var3].writeNbt(var4);
            }

            var2.addElement(var4);
        }

        var1.put("Equipment", var2);
        if (this.isCustomNameVisible() && (this.getCustomName() == null || this.getCustomName().length() == 0)) {
            var1.putBoolean("CustomNameVisible", this.isCustomNameVisible());
        }

        var1.putBoolean("Invisible", this.isInvisible());
        var1.putBoolean("Small", this.isSmall());
        var1.putBoolean("ShowArms", this.isShowArms());
        var1.putInt("DisabledSlots", this.getDisabledSlots);
        var1.putBoolean("NoGravity", this.isNoGravity());
        var1.putBoolean("NoBasePlate", this.isBasePlateVisible());
        var1.put("Pose", this.getPose());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("Equipment", 9)) {
            NbtList var2 = var1.getList("Equipment", 10);

            for (int var3 = 0; var3 < this.equipment.length; var3++) {
                this.equipment[var3] = ItemStack.fromNbt(var2.getCompound(var3));
            }
        }

        this.setInvisible(var1.getBoolean("Invisible"));
        this.setSmall(var1.getBoolean("Small"));
        this.setShowArms(var1.getBoolean("ShowArms"));
        this.getDisabledSlots = var1.getInt("DisabledSlots");
        this.setNoGravity(var1.getBoolean("NoGravity"));
        this.setArmsVisible(var1.getBoolean("NoBasePlate"));
        this.noClip = this.isNoGravity();
        NbtCompound var4 = var1.getCompound("Pose");
        this.setPose(var4);
    }

    private void setPose(NbtCompound var1) {
        NbtList var2 = var1.getList("Head", 5);
        if (var2.size() > 0) {
            this.setHeadRotation(new Rotation(var2));
        } else {
            this.setHeadRotation(DEFAULT_HEAD_ROTATION);
        }

        NbtList var3 = var1.getList("Body", 5);
        if (var3.size() > 0) {
            this.setBodyRotation(new Rotation(var3));
        } else {
            this.setBodyRotation(DEFAULT_BODY_ROTATION);
        }

        NbtList var4 = var1.getList("LeftArm", 5);
        if (var4.size() > 0) {
            this.setLeftArmRotation(new Rotation(var4));
        } else {
            this.setLeftArmRotation(DEFAULT_LEFT_ARM_ROTATION);
        }

        NbtList var5 = var1.getList("RightArm", 5);
        if (var5.size() > 0) {
            this.setRightArmRotation(new Rotation(var5));
        } else {
            this.setRightArmRotation(DEFAULT_RIGHT_ARM_ROTATION);
        }

        NbtList var6 = var1.getList("LeftLeg", 5);
        if (var6.size() > 0) {
            this.setLeftLegRotation(new Rotation(var6));
        } else {
            this.setLeftLegRotation(DEFAULT_LEFT_LEG_ROTATION);
        }

        NbtList var7 = var1.getList("RightLeg", 5);
        if (var7.size() > 0) {
            this.setRightLegRotation(new Rotation(var7));
        } else {
            this.setRightLegRotation(DEFAULT_RIGHT_LEG_ROTATION);
        }
    }

    private NbtCompound getPose() {
        NbtCompound var1 = new NbtCompound();
        if (!DEFAULT_HEAD_ROTATION.equals(this.headRotation)) {
            var1.put("Head", this.headRotation.toNbt());
        }

        if (!DEFAULT_BODY_ROTATION.equals(this.bodyRotation)) {
            var1.put("Body", this.bodyRotation.toNbt());
        }

        if (!DEFAULT_LEFT_ARM_ROTATION.equals(this.leftArmRotation)) {
            var1.put("LeftArm", this.leftArmRotation.toNbt());
        }

        if (!DEFAULT_RIGHT_ARM_ROTATION.equals(this.rightArmRotation)) {
            var1.put("RightArm", this.rightArmRotation.toNbt());
        }

        if (!DEFAULT_LEFT_LEG_ROTATION.equals(this.leftLegRotation)) {
            var1.put("LeftLeg", this.leftLegRotation.toNbt());
        }

        if (!DEFAULT_RIGHT_LEG_ROTATION.equals(this.rightLegRotation)) {
            var1.put("RightLeg", this.rightLegRotation.toNbt());
        }

        return var1;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity var1) {
    }

    @Override
    protected void pushAwayCollidingEntities() {
        List var1 = this.world.getEntities(this, this.getShape());
        if (var1 != null && !var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                if (var3 instanceof MinecartEntity
                    && ((MinecartEntity)var3).getMinecartType() == MinecartEntity__Type.RIDEABLE
                    && this.squaredDistanceTo(var3) <= 0.2) {
                    var3.push(this);
                }
            }
        }
    }

    @Override
    public boolean interactAt(PlayerEntity var1, Vec3d var2) {
        if (!this.world.isClient && !var1.isSpectator()) {
            byte var3 = 0;
            ItemStack var4 = var1.getItemInHand();
            boolean var5 = var4 != null;
            if (var5 && var4.getItem() instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var4.getItem();
                if (var6.slot == 3) {
                    var3 = 1;
                } else if (var6.slot == 2) {
                    var3 = 2;
                } else if (var6.slot == 1) {
                    var3 = 3;
                } else if (var6.slot == 0) {
                    var3 = 4;
                }
            }

            if (var5 && (var4.getItem() == Items.SKULL || var4.getItem() == Item.byBlock(Blocks.PUMPKIN))) {
                var3 = 4;
            }

            double var19 = 0.1;
            double var8 = 0.9;
            double var10 = 0.4;
            double var12 = 1.6;
            byte var14 = 0;
            boolean var15 = this.isSmall();
            double var16 = var15 ? var2.y * 2.0 : var2.y;
            if (var16 >= 0.1 && var16 < 0.1 + (var15 ? 0.8 : 0.45) && this.equipment[1] != null) {
                var14 = 1;
            } else if (var16 >= 0.9 + (var15 ? 0.3 : 0.0) && var16 < 0.9 + (var15 ? 1.0 : 0.7) && this.equipment[3] != null) {
                var14 = 3;
            } else if (var16 >= 0.4 && var16 < 0.4 + (var15 ? 1.0 : 0.8) && this.equipment[2] != null) {
                var14 = 2;
            } else if (var16 >= 1.6 && this.equipment[4] != null) {
                var14 = 4;
            }

            boolean var18 = this.equipment[var14] != null;
            if ((this.getDisabledSlots & 1 << var14) != 0 || (this.getDisabledSlots & 1 << var3) != 0) {
                var14 = var3;
                if ((this.getDisabledSlots & 1 << var14) != 0) {
                    if ((this.getDisabledSlots & 1) != 0) {
                        return true;
                    }

                    var14 = 0;
                }
            }

            if (var5 && var3 == 0 && !this.isShowArms()) {
                return true;
            }

            if (var5) {
                this.swapItem(var1, var3);
            } else if (var18) {
                this.swapItem(var1, var14);
            }

            return true;
        } else {
            return true;
        }
    }

    private void swapItem(PlayerEntity var1, int var2) {
        ItemStack var3 = this.equipment[var2];
        if (var3 == null || (this.getDisabledSlots & 1 << var2 + 8) == 0) {
            if (var3 != null || (this.getDisabledSlots & 1 << var2 + 16) == 0) {
                int var4 = var1.inventory.selectedSlot;
                ItemStack var5 = var1.inventory.getItem(var4);
                if (var1.abilities.creativeMode && (var3 == null || var3.getItem() == Item.byBlock(Blocks.AIR)) && var5 != null) {
                    ItemStack var7 = var5.copy();
                    var7.size = 1;
                    this.setEquipment(var2, var7);
                } else if (var5 != null && var5.size > 1) {
                    ItemStack var6 = var5.copy();
                    var6.size = 1;
                    this.setEquipment(var2, var6);
                    var5.size--;
                } else {
                    this.setEquipment(var2, var5);
                    var1.inventory.setItem(var4, var3);
                }
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.world.isClient || this.invisible) {
            return false;
        }

        if (DamageSource.OUT_OF_WORLD.equals(var1)) {
            this.remove();
            return false;
        }

        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (var1.isExplosive()) {
            this.onBroken();
            this.remove();
            return false;
        }

        if (DamageSource.FIRE.equals(var1)) {
            if (!this.isOnFire()) {
                this.setOnFireFor(5);
            } else {
                this.takeFireDamage(0.15F);
            }

            return false;
        } else {
            if (DamageSource.ON_FIRE.equals(var1) && this.getHealth() > 0.5F) {
                this.takeFireDamage(4.0F);
                return false;
            }

            boolean var3 = "arrow".equals(var1.getName());
            boolean var4 = "player".equals(var1.getName());
            if (!var4 && !var3) {
                return false;
            }

            if (var1.getSource() instanceof ArrowEntity) {
                var1.getSource().remove();
            }

            if (var1.getAttacker() instanceof PlayerEntity && !((PlayerEntity)var1.getAttacker()).abilities.canModifyWorld) {
                return false;
            }

            if (var1.isCreativePlayer()) {
                this.addBreakingParticles();
                this.remove();
                return false;
            }

            long var5 = this.world.getTime();
            if (var5 - this.lastDamageTime > 5L && !var3) {
                this.lastDamageTime = var5;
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

    private void takeFireDamage(float var1) {
        float var2 = this.getHealth();
        var2 -= var1;
        if (var2 <= 0.5F) {
            this.onBroken();
            this.remove();
        } else {
            this.setHealth(var2);
        }
    }

    private void onBrokenByPlayer() {
        Block.dropItem(this.world, new BlockPos(this), new ItemStack(Items.ARMOR_STAND));
        this.onBroken();
    }

    private void onBroken() {
        for (int var1 = 0; var1 < this.equipment.length; var1++) {
            if (this.equipment[var1] != null && this.equipment[var1].size > 0) {
                Block.dropItem(this.world, new BlockPos(this).up(), this.equipment[var1]);
            }
        }
    }

    @Override
    protected float bodyMovement(float var1, float var2) {
        this.lastBodyYaw = this.lastYaw;
        this.bodyYaw = this.yaw;
        return 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return this.isBaby() ? this.height * 0.5F : this.height * 0.9F;
    }

    @Override
    public void moveRelative(float var1, float var2) {
        if (!this.isNoGravity()) {
            super.moveRelative(var1, var2);
        }
    }

    @Override
    public void tick() {
        super.tick();
        int var1 = 11;
        float var2 = this.syncedData.getFloat(var1++);
        float var3 = this.syncedData.getFloat(var1++);
        float var4 = this.syncedData.getFloat(var1);
        if (var2 != this.headRotation.getPitch() || var3 != this.headRotation.getYaw() || var4 != this.headRotation.getRoll()) {
            this.setHeadRotation(new Rotation(var2, var3, var4));
        }

        var1 = 14;
        var2 = this.syncedData.getFloat(var1++);
        var3 = this.syncedData.getFloat(var1++);
        var4 = this.syncedData.getFloat(var1);
        if (var2 != this.bodyRotation.getPitch() || var3 != this.bodyRotation.getYaw() || var4 != this.bodyRotation.getRoll()) {
            this.setBodyRotation(new Rotation(var2, var3, var4));
        }

        var1 = 17;
        var2 = this.syncedData.getFloat(var1++);
        var3 = this.syncedData.getFloat(var1++);
        var4 = this.syncedData.getFloat(var1);
        if (var2 != this.leftArmRotation.getPitch() || var3 != this.leftArmRotation.getYaw() || var4 != this.leftArmRotation.getRoll()) {
            this.setLeftArmRotation(new Rotation(var2, var3, var4));
        }

        var1 = 20;
        var2 = this.syncedData.getFloat(var1++);
        var3 = this.syncedData.getFloat(var1++);
        var4 = this.syncedData.getFloat(var1);
        if (var2 != this.rightArmRotation.getPitch() || var3 != this.rightArmRotation.getYaw() || var4 != this.rightArmRotation.getRoll()) {
            this.setRightArmRotation(new Rotation(var2, var3, var4));
        }

        var1 = 23;
        var2 = this.syncedData.getFloat(var1++);
        var3 = this.syncedData.getFloat(var1++);
        var4 = this.syncedData.getFloat(var1);
        if (var2 != this.leftLegRotation.getPitch() || var3 != this.leftLegRotation.getYaw() || var4 != this.leftLegRotation.getRoll()) {
            this.setLeftLegRotation(new Rotation(var2, var3, var4));
        }

        var1 = 26;
        var2 = this.syncedData.getFloat(var1++);
        var3 = this.syncedData.getFloat(var1++);
        var4 = this.syncedData.getFloat(var1);
        if (var2 != this.rightLegRotation.getPitch() || var3 != this.rightLegRotation.getYaw() || var4 != this.rightLegRotation.getRoll()) {
            this.setRightLegRotation(new Rotation(var2, var3, var4));
        }
    }

    @Override
    protected void updateVisibility() {
        this.setInvisible(this.invisible);
    }

    @Override
    public void setInvisible(boolean var1) {
        this.invisible = var1;
        super.setInvisible(var1);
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

    private void setSmall(boolean var1) {
        byte var2 = this.syncedData.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.syncedData.update(10, var2);
    }

    public boolean isSmall() {
        return (this.syncedData.getByte(10) & 1) != 0;
    }

    private void setNoGravity(boolean var1) {
        byte var2 = this.syncedData.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 2);
        } else {
            var2 = (byte)(var2 & -3);
        }

        this.syncedData.update(10, var2);
    }

    public boolean isNoGravity() {
        return (this.syncedData.getByte(10) & 2) != 0;
    }

    private void setShowArms(boolean var1) {
        byte var2 = this.syncedData.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 4);
        } else {
            var2 = (byte)(var2 & -5);
        }

        this.syncedData.update(10, var2);
    }

    public boolean isShowArms() {
        return (this.syncedData.getByte(10) & 4) != 0;
    }

    private void setArmsVisible(boolean var1) {
        byte var2 = this.syncedData.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 8);
        } else {
            var2 = (byte)(var2 & -9);
        }

        this.syncedData.update(10, var2);
    }

    public boolean isBasePlateVisible() {
        return (this.syncedData.getByte(10) & 8) != 0;
    }

    public void setHeadRotation(Rotation var1) {
        this.headRotation = var1;
        int var2 = 11;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
    }

    public void setBodyRotation(Rotation var1) {
        this.bodyRotation = var1;
        int var2 = 14;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
    }

    public void setLeftArmRotation(Rotation var1) {
        this.leftArmRotation = var1;
        int var2 = 17;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
    }

    public void setRightArmRotation(Rotation var1) {
        this.rightArmRotation = var1;
        int var2 = 20;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
    }

    public void setLeftLegRotation(Rotation var1) {
        this.leftLegRotation = var1;
        int var2 = 23;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
    }

    public void setRightLegRotation(Rotation var1) {
        this.rightLegRotation = var1;
        int var2 = 26;
        this.syncedData.update(var2++, var1.getPitch());
        this.syncedData.update(var2++, var1.getYaw());
        this.syncedData.update(var2, var1.getRoll());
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
}


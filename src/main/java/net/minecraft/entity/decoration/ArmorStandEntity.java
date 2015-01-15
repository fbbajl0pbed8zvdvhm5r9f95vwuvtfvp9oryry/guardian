package net.minecraft.entity.decoration;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2638;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ArmorStandEntity extends LivingEntity {
    private static final EulerAngle DEFAULT_HEAD_ANGLE = new EulerAngle(0.0F, 0.0F, 0.0F);
    private static final EulerAngle DEFAULT_BODY_ANGLE = new EulerAngle(0.0F, 0.0F, 0.0F);
    private static final EulerAngle DEFAULT_LEFT_ARM_ANGLE = new EulerAngle(-10.0F, 0.0F, -10.0F);
    private static final EulerAngle DEFAULT_RIGHT_ARM_ANGLE = new EulerAngle(-15.0F, 0.0F, 10.0F);
    private static final EulerAngle DEFAULT_LEFT_LEG_ANGLE = new EulerAngle(-1.0F, 0.0F, -1.0F);
    private static final EulerAngle DEFAULT_RIGHT_LEG_ANGLE = new EulerAngle(1.0F, 0.0F, 1.0F);
    private final ItemStack[] inventory = new ItemStack[5];
    private boolean invisible;
    private long lastHitTime;
    private int disabledSlots;
    private boolean marker;
    private EulerAngle headAngle = DEFAULT_HEAD_ANGLE;
    private EulerAngle bodyAngle = DEFAULT_BODY_ANGLE;
    private EulerAngle leftArmAngle = DEFAULT_LEFT_ARM_ANGLE;
    private EulerAngle rightArmAngle = DEFAULT_RIGHT_ARM_ANGLE;
    private EulerAngle leftLegAngle = DEFAULT_LEFT_LEG_ANGLE;
    private EulerAngle rightLegAngle = DEFAULT_RIGHT_LEG_ANGLE;

    public ArmorStandEntity(World var1) {
        super(var1);
        this.setSilent(true);
        this.noClip = this.hasNoGravity();
        this.setBounds(0.5F, 1.975F);
    }

    public ArmorStandEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.updatePosition(var2, var4, var6);
    }

    @Override
    public boolean canMoveVoluntarily() {
        return super.canMoveVoluntarily() && !this.hasNoGravity();
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(10, (byte)0);
        this.dataTracker.track(11, DEFAULT_HEAD_ANGLE);
        this.dataTracker.track(12, DEFAULT_BODY_ANGLE);
        this.dataTracker.track(13, DEFAULT_LEFT_ARM_ANGLE);
        this.dataTracker.track(14, DEFAULT_RIGHT_ARM_ANGLE);
        this.dataTracker.track(15, DEFAULT_LEFT_LEG_ANGLE);
        this.dataTracker.track(16, DEFAULT_RIGHT_LEG_ANGLE);
    }

    @Override
    public ItemStack getStackInHand() {
        return this.inventory[0];
    }

    @Override
    public ItemStack getMainSlot(int var1) {
        return this.inventory[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getArmorSlot(int var1) {
        return this.inventory[var1 + 1];
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
    }

    @Override
    public ItemStack[] getArmorStacks() {
        return this.inventory;
    }

    @Override
    public boolean equip(int var1, ItemStack var2) {
        int var3;
        if (var1 == 99) {
            var3 = 0;
        } else {
            var3 = var1 - 100 + 1;
            if (var3 < 0 || var3 >= this.inventory.length) {
                return false;
            }
        }

        if (var2 != null && MobEntity.getEquipableSlot(var2) != var3 && (var3 != 4 || !(var2.getItem() instanceof BlockItem))) {
            return false;
        }

        this.setArmorSlot(var3, var2);
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.inventory[var3] != null) {
                this.inventory[var3].toNbt(var4);
            }

            var2.add(var4);
        }

        var1.put("Equipment", var2);
        if (this.isCustomNameVisible() && (this.getCustomName() == null || this.getCustomName().length() == 0)) {
            var1.putBoolean("CustomNameVisible", this.isCustomNameVisible());
        }

        var1.putBoolean("Invisible", this.isInvisible());
        var1.putBoolean("Small", this.isSmall());
        var1.putBoolean("ShowArms", this.shouldShowArms());
        var1.putInt("DisabledSlots", this.disabledSlots);
        var1.putBoolean("NoGravity", this.hasNoGravity());
        var1.putBoolean("NoBasePlate", this.hasNoBasePlate());
        if (this.shouldShowName()) {
            var1.putBoolean("Marker", this.shouldShowName());
        }

        var1.put("Pose", this.getPose());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("Equipment", 9)) {
            NbtList var2 = var1.getList("Equipment", 10);

            for (int var3 = 0; var3 < this.inventory.length; var3++) {
                this.inventory[var3] = ItemStack.fromNbt(var2.getCompound(var3));
            }
        }

        this.setInvisible(var1.getBoolean("Invisible"));
        this.setSmall(var1.getBoolean("Small"));
        this.setShowArms(var1.getBoolean("ShowArms"));
        this.disabledSlots = var1.getInt("DisabledSlots");
        this.setNoGravity(var1.getBoolean("NoGravity"));
        this.setNoBasePlate(var1.getBoolean("NoBasePlate"));
        this.setShouldShowName(var1.getBoolean("Marker"));
        this.marker = !this.shouldShowName();
        this.noClip = this.hasNoGravity();
        NbtCompound var4 = var1.getCompound("Pose");
        this.setPose(var4);
    }

    private void setPose(NbtCompound var1) {
        NbtList var2 = var1.getList("Head", 5);
        if (var2.size() > 0) {
            this.setHeadAngle(new EulerAngle(var2));
        } else {
            this.setHeadAngle(DEFAULT_HEAD_ANGLE);
        }

        NbtList var3 = var1.getList("Body", 5);
        if (var3.size() > 0) {
            this.setBodyAngle(new EulerAngle(var3));
        } else {
            this.setBodyAngle(DEFAULT_BODY_ANGLE);
        }

        NbtList var4 = var1.getList("LeftArm", 5);
        if (var4.size() > 0) {
            this.setLeftArmAngle(new EulerAngle(var4));
        } else {
            this.setLeftArmAngle(DEFAULT_LEFT_ARM_ANGLE);
        }

        NbtList var5 = var1.getList("RightArm", 5);
        if (var5.size() > 0) {
            this.setRightArmAngle(new EulerAngle(var5));
        } else {
            this.setRightArmAngle(DEFAULT_RIGHT_ARM_ANGLE);
        }

        NbtList var6 = var1.getList("LeftLeg", 5);
        if (var6.size() > 0) {
            this.setLeftLegAngle(new EulerAngle(var6));
        } else {
            this.setLeftLegAngle(DEFAULT_LEFT_LEG_ANGLE);
        }

        NbtList var7 = var1.getList("RightLeg", 5);
        if (var7.size() > 0) {
            this.setRightLegAngle(new EulerAngle(var7));
        } else {
            this.setRightLegAngle(DEFAULT_RIGHT_LEG_ANGLE);
        }
    }

    private NbtCompound getPose() {
        NbtCompound var1 = new NbtCompound();
        if (!DEFAULT_HEAD_ANGLE.equals(this.headAngle)) {
            var1.put("Head", this.headAngle.serialize());
        }

        if (!DEFAULT_BODY_ANGLE.equals(this.bodyAngle)) {
            var1.put("Body", this.bodyAngle.serialize());
        }

        if (!DEFAULT_LEFT_ARM_ANGLE.equals(this.leftArmAngle)) {
            var1.put("LeftArm", this.leftArmAngle.serialize());
        }

        if (!DEFAULT_RIGHT_ARM_ANGLE.equals(this.rightArmAngle)) {
            var1.put("RightArm", this.rightArmAngle.serialize());
        }

        if (!DEFAULT_LEFT_LEG_ANGLE.equals(this.leftLegAngle)) {
            var1.put("LeftLeg", this.leftLegAngle.serialize());
        }

        if (!DEFAULT_RIGHT_LEG_ANGLE.equals(this.rightLegAngle)) {
            var1.put("RightLeg", this.rightLegAngle.serialize());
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
    protected void tickCramming() {
        List var1 = this.world.getEntitiesIn(this, this.getBoundingBox());
        if (var1 != null && !var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                Entity var3 = (Entity)var1.get(var2);
                if (var3 instanceof AbstractMinecartEntity
                    && ((AbstractMinecartEntity)var3).method_11169() == class_2638.RIDEABLE
                    && this.squaredDistanceTo(var3) <= 0.2) {
                    var3.pushAwayFrom(this);
                }
            }
        }
    }

    @Override
    public boolean interactAt(PlayerEntity var1, Vec3d var2) {
        if (this.shouldShowName()) {
            return false;
        }

        if (!this.world.isClient && !var1.isSpectator()) {
            byte var3 = 0;
            ItemStack var4 = var1.getMainHandStack();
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

            if (var5 && (var4.getItem() == Items.SKULL || var4.getItem() == Item.fromBlock(Blocks.PUMPKIN))) {
                var3 = 4;
            }

            double var19 = 0.1;
            double var8 = 0.9;
            double var10 = 0.4;
            double var12 = 1.6;
            byte var14 = 0;
            boolean var15 = this.isSmall();
            double var16 = var15 ? var2.y * 2.0 : var2.y;
            if (var16 >= 0.1 && var16 < 0.1 + (var15 ? 0.8 : 0.45) && this.inventory[1] != null) {
                var14 = 1;
            } else if (var16 >= 0.9 + (var15 ? 0.3 : 0.0) && var16 < 0.9 + (var15 ? 1.0 : 0.7) && this.inventory[3] != null) {
                var14 = 3;
            } else if (var16 >= 0.4 && var16 < 0.4 + (var15 ? 1.0 : 0.8) && this.inventory[2] != null) {
                var14 = 2;
            } else if (var16 >= 1.6 && this.inventory[4] != null) {
                var14 = 4;
            }

            boolean var18 = this.inventory[var14] != null;
            if ((this.disabledSlots & 1 << var14) != 0 || (this.disabledSlots & 1 << var3) != 0) {
                var14 = var3;
                if ((this.disabledSlots & 1 << var14) != 0) {
                    if ((this.disabledSlots & 1) != 0) {
                        return true;
                    }

                    var14 = 0;
                }
            }

            if (var5 && var3 == 0 && !this.shouldShowArms()) {
                return true;
            }

            if (var5) {
                this.method_11121(var1, var3);
            } else if (var18) {
                this.method_11121(var1, var14);
            }

            return true;
        } else {
            return true;
        }
    }

    private void method_11121(PlayerEntity var1, int var2) {
        ItemStack var3 = this.inventory[var2];
        if (var3 == null || (this.disabledSlots & 1 << var2 + 8) == 0) {
            if (var3 != null || (this.disabledSlots & 1 << var2 + 16) == 0) {
                int var4 = var1.inventory.selectedSlot;
                ItemStack var5 = var1.inventory.getInvStack(var4);
                if (var1.abilities.creativeMode && (var3 == null || var3.getItem() == Item.fromBlock(Blocks.AIR)) && var5 != null) {
                    ItemStack var7 = var5.copy();
                    var7.count = 1;
                    this.setArmorSlot(var2, var7);
                } else if (var5 == null || var5.count <= 1) {
                    this.setArmorSlot(var2, var5);
                    var1.inventory.setInvStack(var4, var3);
                } else if (var3 == null) {
                    ItemStack var6 = var5.copy();
                    var6.count = 1;
                    this.setArmorSlot(var2, var6);
                    var5.count--;
                }
            }
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.world.isClient) {
            return false;
        }

        if (DamageSource.OUT_OF_WORLD.equals(var1)) {
            this.remove();
            return false;
        }

        if (this.isInvulnerableTo(var1) || this.invisible || this.shouldShowName()) {
            return false;
        }

        if (var1.isExplosive()) {
            this.onBreak();
            this.remove();
            return false;
        }

        if (DamageSource.FIRE.equals(var1)) {
            if (!this.isOnFire()) {
                this.setOnFireFor(5);
            } else {
                this.updateHealth(0.15F);
            }

            return false;
        } else {
            if (DamageSource.ON_FIRE.equals(var1) && this.getHealth() > 0.5F) {
                this.updateHealth(4.0F);
                return false;
            }

            boolean var3 = "arrow".equals(var1.getName());
            boolean var4 = "player".equals(var1.getName());
            if (!var4 && !var3) {
                return false;
            }

            if (var1.getSource() instanceof AbstractArrowEntity) {
                var1.getSource().remove();
            }

            if (var1.getAttacker() instanceof PlayerEntity && !((PlayerEntity)var1.getAttacker()).abilities.allowModifyWorld) {
                return false;
            }

            if (var1.isSourceCreativePlayer()) {
                this.spawnBreakParticles();
                this.remove();
                return false;
            }

            long var5 = this.world.getLastUpdateTime();
            if (var5 - this.lastHitTime > 5L && !var3) {
                this.lastHitTime = var5;
            } else {
                this.method_11117();
                this.spawnBreakParticles();
                this.remove();
            }

            return false;
        }
    }

    private void spawnBreakParticles() {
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
                    Block.getByBlockState(Blocks.PLANKS.getDefaultState())
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.getBoundingBox().getAverage() * 4.0;
        if (Double.isNaN(var3) || var3 == 0.0) {
            var3 = 4.0;
        }

        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    private void updateHealth(float var1) {
        float var2 = this.getHealth();
        var2 -= var1;
        if (var2 <= 0.5F) {
            this.onBreak();
            this.remove();
        } else {
            this.setHealth(var2);
        }
    }

    private void method_11117() {
        Block.onBlockBreak(this.world, new BlockPos(this), new ItemStack(Items.ARMOR_STAND));
        this.onBreak();
    }

    private void onBreak() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            if (this.inventory[var1] != null && this.inventory[var1].count > 0) {
                if (this.inventory[var1] != null) {
                    Block.onBlockBreak(this.world, new BlockPos(this).up(), this.inventory[var1]);
                }

                this.inventory[var1] = null;
            }
        }
    }

    @Override
    protected float turnHead(float var1, float var2) {
        this.prevBodyYaw = this.prevYaw;
        this.bodyYaw = this.yaw;
        return 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return this.isBaby() ? this.height * 0.5F : this.height * 0.9F;
    }

    @Override
    public void travel(float var1, float var2) {
        if (!this.hasNoGravity()) {
            super.travel(var1, var2);
        }
    }

    @Override
    public void tick() {
        super.tick();
        EulerAngle var1 = this.dataTracker.method_10992(11);
        if (!this.headAngle.equals(var1)) {
            this.setHeadAngle(var1);
        }

        EulerAngle var2 = this.dataTracker.method_10992(12);
        if (!this.bodyAngle.equals(var2)) {
            this.setBodyAngle(var2);
        }

        EulerAngle var3 = this.dataTracker.method_10992(13);
        if (!this.leftArmAngle.equals(var3)) {
            this.setLeftArmAngle(var3);
        }

        EulerAngle var4 = this.dataTracker.method_10992(14);
        if (!this.rightArmAngle.equals(var4)) {
            this.setRightArmAngle(var4);
        }

        EulerAngle var5 = this.dataTracker.method_10992(15);
        if (!this.leftLegAngle.equals(var5)) {
            this.setLeftLegAngle(var5);
        }

        EulerAngle var6 = this.dataTracker.method_10992(16);
        if (!this.rightLegAngle.equals(var6)) {
            this.setRightLegAngle(var6);
        }

        boolean var7 = this.shouldShowName();
        if (!this.marker && var7) {
            this.method_11122(false);
        } else {
            if (!this.marker || var7) {
                return;
            }

            this.method_11122(true);
        }

        this.marker = var7;
    }

    private void method_11122(boolean var1) {
        double var2 = this.x;
        double var4 = this.y;
        double var6 = this.z;
        if (var1) {
            this.setBounds(0.5F, 1.975F);
        } else {
            this.setBounds(0.0F, 0.0F);
        }

        this.updatePosition(var2, var4, var6);
    }

    @Override
    protected void updatePotionVisibility() {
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
    public void kill() {
        this.remove();
    }

    @Override
    public boolean isImmuneToExplosion() {
        return this.isInvisible();
    }

    private void setSmall(boolean var1) {
        byte var2 = this.dataTracker.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.dataTracker.setProperty(10, var2);
    }

    public boolean isSmall() {
        return (this.dataTracker.getByte(10) & 1) != 0;
    }

    private void setNoGravity(boolean var1) {
        byte var2 = this.dataTracker.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 2);
        } else {
            var2 = (byte)(var2 & -3);
        }

        this.dataTracker.setProperty(10, var2);
    }

    public boolean hasNoGravity() {
        return (this.dataTracker.getByte(10) & 2) != 0;
    }

    private void setShowArms(boolean var1) {
        byte var2 = this.dataTracker.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 4);
        } else {
            var2 = (byte)(var2 & -5);
        }

        this.dataTracker.setProperty(10, var2);
    }

    public boolean shouldShowArms() {
        return (this.dataTracker.getByte(10) & 4) != 0;
    }

    private void setNoBasePlate(boolean var1) {
        byte var2 = this.dataTracker.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 8);
        } else {
            var2 = (byte)(var2 & -9);
        }

        this.dataTracker.setProperty(10, var2);
    }

    public boolean hasNoBasePlate() {
        return (this.dataTracker.getByte(10) & 8) != 0;
    }

    private void setShouldShowName(boolean var1) {
        byte var2 = this.dataTracker.getByte(10);
        if (var1) {
            var2 = (byte)(var2 | 16);
        } else {
            var2 = (byte)(var2 & -17);
        }

        this.dataTracker.setProperty(10, var2);
    }

    public boolean shouldShowName() {
        return (this.dataTracker.getByte(10) & 16) != 0;
    }

    public void setHeadAngle(EulerAngle var1) {
        this.headAngle = var1;
        this.dataTracker.setProperty(11, var1);
    }

    public void setBodyAngle(EulerAngle var1) {
        this.bodyAngle = var1;
        this.dataTracker.setProperty(12, var1);
    }

    public void setLeftArmAngle(EulerAngle var1) {
        this.leftArmAngle = var1;
        this.dataTracker.setProperty(13, var1);
    }

    public void setRightArmAngle(EulerAngle var1) {
        this.rightArmAngle = var1;
        this.dataTracker.setProperty(14, var1);
    }

    public void setLeftLegAngle(EulerAngle var1) {
        this.leftLegAngle = var1;
        this.dataTracker.setProperty(15, var1);
    }

    public void setRightLegAngle(EulerAngle var1) {
        this.rightLegAngle = var1;
        this.dataTracker.setProperty(16, var1);
    }

    public EulerAngle getHeadAngle() {
        return this.headAngle;
    }

    public EulerAngle getBodyAngle() {
        return this.bodyAngle;
    }

    @Environment(EnvType.CLIENT)
    public EulerAngle getLeftArmAngle() {
        return this.leftArmAngle;
    }

    @Environment(EnvType.CLIENT)
    public EulerAngle getRightArmAngle() {
        return this.rightArmAngle;
    }

    @Environment(EnvType.CLIENT)
    public EulerAngle getLeftLegAngle() {
        return this.leftLegAngle;
    }

    @Environment(EnvType.CLIENT)
    public EulerAngle getRightLegAngle() {
        return this.rightLegAngle;
    }
}


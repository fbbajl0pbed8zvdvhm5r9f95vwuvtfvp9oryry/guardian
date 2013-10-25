package net.minecraft.entity.mob;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public abstract class MobEntity extends LivingEntity {
    public int ambientSoundChance;
    protected int experiencePoints;
    private LookControl lookControl;
    private MoveControl entityMotionHelper;
    private JumpControl jumpControl;
    private BodyControl bodyControl;
    private EntityNavigation navigation;
    protected final GoalSelector goals;
    protected final GoalSelector attackGoals;
    private LivingEntity attackTarget;
    private MobVisibilityCache visibilityCache;
    private ItemStack[] armorInventory = new ItemStack[5];
    protected float[] armorDropChances = new float[5];
    private boolean pickUpLoot;
    private boolean persistent;
    protected float field_3351;
    private Entity field_3328;
    protected int field_3353;
    private boolean leashed;
    private Entity leashOwner;
    private NbtCompound leash;

    public MobEntity(World var1) {
        super(var1);
        this.goals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.attackGoals = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.lookControl = new LookControl(this);
        this.entityMotionHelper = new MoveControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = new BodyControl(this);
        this.navigation = new EntityNavigation(this, var1);
        this.visibilityCache = new MobVisibilityCache(this);

        for (int var2 = 0; var2 < this.armorDropChances.length; var2++) {
            this.armorDropChances[var2] = 0.085F;
        }
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.getAttributeContainer().register(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(16.0);
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MoveControl getMotionHelper() {
        return this.entityMotionHelper;
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public EntityNavigation getNavigation() {
        return this.navigation;
    }

    public MobVisibilityCache getVisibilityCache() {
        return this.visibilityCache;
    }

    public LivingEntity getTarget() {
        return this.attackTarget;
    }

    public void setTarget(LivingEntity var1) {
        this.attackTarget = var1;
    }

    public boolean canAttackEntity(Class var1) {
        return CreeperEntity.class != var1 && GhastEntity.class != var1;
    }

    public void onEatingGrass() {
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(11, (byte)0);
        this.dataTracker.track(10, "");
    }

    public int getMinAmbientSoundDelay() {
        return 80;
    }

    public void playAmbientSound() {
        String var1 = this.getAmbientSound();
        if (var1 != null) {
            this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        this.world.profiler.push("mobBaseTick");
        if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundChance++) {
            this.ambientSoundChance = -this.getMinAmbientSoundDelay();
            this.playAmbientSound();
        }

        this.world.profiler.pop();
    }

    @Override
    protected int getXpToDrop(PlayerEntity var1) {
        if (this.experiencePoints > 0) {
            int var2 = this.experiencePoints;
            ItemStack[] var3 = this.getArmorStacks();

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var3[var4] != null && this.armorDropChances[var4] <= 1.0F) {
                    var2 += 1 + this.random.nextInt(3);
                }
            }

            return var2;
        } else {
            return this.experiencePoints;
        }
    }

    public void playSpawnEffects() {
        for (int var1 = 0; var1 < 20; var1++) {
            double var2 = this.random.nextGaussian() * 0.02;
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = 10.0;
            this.world
                .spawnParticle(
                    "explode",
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width - var2 * var8,
                    this.y + this.random.nextFloat() * this.height - var4 * var8,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width - var6 * var8,
                    var2,
                    var4,
                    var6
                );
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            this.updateLeash();
        }
    }

    @Override
    protected float turnHead(float var1, float var2) {
        if (this.method_2608()) {
            this.bodyControl.tick();
            return var2;
        } else {
            return super.turnHead(var1, var2);
        }
    }

    protected String getAmbientSound() {
        return null;
    }

    protected Item getDefaultDrop() {
        return Item.byRawId(0);
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        Item var3 = this.getDefaultDrop();
        if (var3 != null) {
            int var4 = this.random.nextInt(3);
            if (var2 > 0) {
                var4 += this.random.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("CanPickUpLoot", this.canPickUpLoot());
        var1.putBoolean("PersistenceRequired", this.persistent);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.armorInventory.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.armorInventory[var3] != null) {
                this.armorInventory[var3].toNbt(var4);
            }

            var2.add(var4);
        }

        var1.put("Equipment", var2);
        NbtList var6 = new NbtList();

        for (int var7 = 0; var7 < this.armorDropChances.length; var7++) {
            var6.add(new NbtFloat(this.armorDropChances[var7]));
        }

        var1.put("DropChances", var6);
        var1.putString("CustomName", this.method_5391());
        var1.putBoolean("CustomNameVisible", this.hasNoAi());
        var1.putBoolean("Leashed", this.leashed);
        if (this.leashOwner != null) {
            NbtCompound var8 = new NbtCompound();
            if (this.leashOwner instanceof LivingEntity) {
                var8.putLong("UUIDMost", this.leashOwner.getUuid().getMostSignificantBits());
                var8.putLong("UUIDLeast", this.leashOwner.getUuid().getLeastSignificantBits());
            } else if (this.leashOwner instanceof AbstractDecorationEntity) {
                AbstractDecorationEntity var5 = (AbstractDecorationEntity)this.leashOwner;
                var8.putInt("X", var5.field_5329);
                var8.putInt("Y", var5.field_5330);
                var8.putInt("Z", var5.field_5331);
            }

            var1.put("Leash", var8);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setCanPickUpLoot(var1.getBoolean("CanPickUpLoot"));
        this.persistent = var1.getBoolean("PersistenceRequired");
        if (var1.contains("CustomName", 8) && var1.getString("CustomName").length() > 0) {
            this.method_5397(var1.getString("CustomName"));
        }

        this.setAiDisabled(var1.getBoolean("CustomNameVisible"));
        if (var1.contains("Equipment", 9)) {
            NbtList var2 = var1.getList("Equipment", 10);

            for (int var3 = 0; var3 < this.armorInventory.length; var3++) {
                this.armorInventory[var3] = ItemStack.fromNbt(var2.getCompound(var3));
            }
        }

        if (var1.contains("DropChances", 9)) {
            NbtList var4 = var1.getList("DropChances", 5);

            for (int var5 = 0; var5 < var4.size(); var5++) {
                this.armorDropChances[var5] = var4.getFloat(var5);
            }
        }

        this.leashed = var1.getBoolean("Leashed");
        if (this.leashed && var1.contains("Leash", 10)) {
            this.leash = var1.getCompound("Leash");
        }
    }

    public void setForwardSpeed(float var1) {
        this.forwardSpeed = var1;
    }

    @Override
    public void setMovementSpeed(float var1) {
        super.setMovementSpeed(var1);
        this.setForwardSpeed(var1);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        this.world.profiler.push("looting");
        if (!this.world.isClient && this.canPickUpLoot() && !this.dead && this.world.getGameRules().getBoolean("mobGriefing")) {
            for (ItemEntity var3 : this.world.getEntitiesInBox(ItemEntity.class, this.boundingBox.expand(1.0, 0.0, 1.0))) {
                if (!var3.removed && var3.getItemStack() != null) {
                    ItemStack var4 = var3.getItemStack();
                    int var5 = getEquipableSlot(var4);
                    if (var5 > -1) {
                        boolean var6 = true;
                        ItemStack var7 = this.getMainSlot(var5);
                        if (var7 != null) {
                            if (var5 == 0) {
                                if (var4.getItem() instanceof SwordItem && !(var7.getItem() instanceof SwordItem)) {
                                    var6 = true;
                                } else if (var4.getItem() instanceof SwordItem && var7.getItem() instanceof SwordItem) {
                                    SwordItem var8 = (SwordItem)var4.getItem();
                                    SwordItem var9 = (SwordItem)var7.getItem();
                                    if (var8.getAttackDamage() == var9.getAttackDamage()) {
                                        var6 = var4.getData() > var7.getData() || var4.hasNbt() && !var7.hasNbt();
                                    } else {
                                        var6 = var8.getAttackDamage() > var9.getAttackDamage();
                                    }
                                } else {
                                    var6 = false;
                                }
                            } else if (var4.getItem() instanceof ArmorItem && !(var7.getItem() instanceof ArmorItem)) {
                                var6 = true;
                            } else if (var4.getItem() instanceof ArmorItem && var7.getItem() instanceof ArmorItem) {
                                ArmorItem var10 = (ArmorItem)var4.getItem();
                                ArmorItem var12 = (ArmorItem)var7.getItem();
                                if (var10.protection == var12.protection) {
                                    var6 = var4.getData() > var7.getData() || var4.hasNbt() && !var7.hasNbt();
                                } else {
                                    var6 = var10.protection > var12.protection;
                                }
                            } else {
                                var6 = false;
                            }
                        }

                        if (var6) {
                            if (var7 != null && this.random.nextFloat() - 0.1F < this.armorDropChances[var5]) {
                                this.dropItem(var7, 0.0F);
                            }

                            if (var4.getItem() == Items.DIAMOND && var3.getThrower() != null) {
                                PlayerEntity var11 = this.world.getPlayerByName(var3.getThrower());
                                if (var11 != null) {
                                    var11.incrementStat(AchievementsAndCriterions.DIAMONDS_TO_YOU);
                                }
                            }

                            this.setArmorSlot(var5, var4);
                            this.armorDropChances[var5] = 2.0F;
                            this.persistent = true;
                            this.sendPickup(var3, 1);
                            var3.remove();
                        }
                    }
                }
            }
        }

        this.world.profiler.pop();
    }

    @Override
    protected boolean method_2608() {
        return false;
    }

    protected boolean canImmediatelyDespawn() {
        return true;
    }

    protected void checkDespawn() {
        if (this.persistent) {
            this.despawnCounter = 0;
        } else {
            PlayerEntity var1 = this.world.getClosestPlayer(this, -1.0);
            if (var1 != null) {
                double var2 = var1.x - this.x;
                double var4 = var1.y - this.y;
                double var6 = var1.z - this.z;
                double var8 = var2 * var2 + var4 * var4 + var6 * var6;
                if (this.canImmediatelyDespawn() && var8 > 16384.0) {
                    this.remove();
                }

                if (this.despawnCounter > 600 && this.random.nextInt(800) == 0 && var8 > 1024.0 && this.canImmediatelyDespawn()) {
                    this.remove();
                } else if (var8 < 1024.0) {
                    this.despawnCounter = 0;
                }
            }
        }
    }

    @Override
    protected void creatureTick() {
        this.despawnCounter++;
        this.world.profiler.push("checkDespawn");
        this.checkDespawn();
        this.world.profiler.pop();
        this.world.profiler.push("sensing");
        this.visibilityCache.clear();
        this.world.profiler.pop();
        this.world.profiler.push("targetSelector");
        this.attackGoals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("goalSelector");
        this.goals.tick();
        this.world.profiler.pop();
        this.world.profiler.push("navigation");
        this.navigation.tick();
        this.world.profiler.pop();
        this.world.profiler.push("mob tick");
        this.method_2634();
        this.world.profiler.pop();
        this.world.profiler.push("controls");
        this.world.profiler.push("move");
        this.entityMotionHelper.updateMovement();
        this.world.profiler.swap("look");
        this.lookControl.tick();
        this.world.profiler.swap("jump");
        this.jumpControl.tick();
        this.world.profiler.pop();
        this.world.profiler.pop();
    }

    @Override
    protected void tickNewAi() {
        super.tickNewAi();
        this.sidewaysSpeed = 0.0F;
        this.forwardSpeed = 0.0F;
        this.checkDespawn();
        float var1 = 8.0F;
        if (this.random.nextFloat() < 0.02F) {
            PlayerEntity var2 = this.world.getClosestPlayer(this, var1);
            if (var2 != null) {
                this.field_3328 = var2;
                this.field_3353 = 10 + this.random.nextInt(20);
            } else {
                this.field_6782 = (this.random.nextFloat() - 0.5F) * 20.0F;
            }
        }

        if (this.field_3328 != null) {
            this.lookAtEntity(this.field_3328, 10.0F, this.getLookPitchSpeed());
            if (this.field_3353-- <= 0 || this.field_3328.removed || this.field_3328.squaredDistanceTo(this) > var1 * var1) {
                this.field_3328 = null;
            }
        } else {
            if (this.random.nextFloat() < 0.05F) {
                this.field_6782 = (this.random.nextFloat() - 0.5F) * 20.0F;
            }

            this.yaw = this.yaw + this.field_6782;
            this.pitch = this.field_3351;
        }

        boolean var4 = this.isTouchingWater();
        boolean var3 = this.method_2469();
        if (var4 || var3) {
            this.jumping = this.random.nextFloat() < 0.8F;
        }
    }

    public int getLookPitchSpeed() {
        return 40;
    }

    public void lookAtEntity(Entity var1, float var2, float var3) {
        double var4 = var1.x - this.x;
        double var8 = var1.z - this.z;
        double var6;
        if (var1 instanceof LivingEntity) {
            LivingEntity var10 = (LivingEntity)var1;
            var6 = var10.y + var10.getEyeHeight() - (this.y + this.getEyeHeight());
        } else {
            var6 = (var1.boundingBox.minY + var1.boundingBox.maxY) / 2.0 - (this.y + this.getEyeHeight());
        }

        double var14 = MathHelper.sqrt(var4 * var4 + var8 * var8);
        float var12 = (float)(Math.atan2(var8, var4) * 180.0 / (float) Math.PI) - 90.0F;
        float var13 = (float)(-(Math.atan2(var6, var14) * 180.0 / (float) Math.PI));
        this.pitch = this.changeAngle(this.pitch, var13, var3);
        this.yaw = this.changeAngle(this.yaw, var12, var2);
    }

    private float changeAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    public boolean canSpawn() {
        return this.world.hasEntityIn(this.boundingBox)
            && this.world.doesBoxCollide(this, this.boundingBox).isEmpty()
            && !this.world.containsFluid(this.boundingBox);
    }

    @Environment(EnvType.CLIENT)
    public float method_2638() {
        return 1.0F;
    }

    public int getLimitPerChunk() {
        return 4;
    }

    @Override
    public int getSafeFallDistance() {
        if (this.getTarget() == null) {
            return 3;
        }

        int var1 = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
        var1 -= (3 - this.world.difficulty.getId()) * 4;
        if (var1 < 0) {
            var1 = 0;
        }

        return var1 + 3;
    }

    @Override
    public ItemStack getStackInHand() {
        return this.armorInventory[0];
    }

    @Override
    public ItemStack getMainSlot(int var1) {
        return this.armorInventory[var1];
    }

    public ItemStack method_6166(int var1) {
        return this.armorInventory[var1 + 1];
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        this.armorInventory[var1] = var2;
    }

    @Override
    public ItemStack[] getArmorStacks() {
        return this.armorInventory;
    }

    @Override
    protected void method_4472(boolean var1, int var2) {
        for (int var3 = 0; var3 < this.getArmorStacks().length; var3++) {
            ItemStack var4 = this.getMainSlot(var3);
            boolean var5 = this.armorDropChances[var3] > 1.0F;
            if (var4 != null && (var1 || var5) && this.random.nextFloat() - var2 * 0.01F < this.armorDropChances[var3]) {
                if (!var5 && var4.isDamageable()) {
                    int var6 = Math.max(var4.getMaxDamage() - 25, 1);
                    int var7 = var4.getMaxDamage() - this.random.nextInt(this.random.nextInt(var6) + 1);
                    if (var7 > var6) {
                        var7 = var6;
                    }

                    if (var7 < 1) {
                        var7 = 1;
                    }

                    var4.setDamage(var7);
                }

                this.dropItem(var4, 0.0F);
            }
        }
    }

    protected void method_4473() {
        if (this.random.nextFloat() < 0.15F * this.world.getLocalDifficulty(this.x, this.y, this.z)) {
            int var1 = this.random.nextInt(2);
            float var2 = this.world.difficulty == Difficulty.HARD ? 0.1F : 0.25F;
            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.random.nextFloat() < 0.095F) {
                var1++;
            }

            for (int var3 = 3; var3 >= 0; var3--) {
                ItemStack var4 = this.method_6166(var3);
                if (var3 < 3 && this.random.nextFloat() < var2) {
                    break;
                }

                if (var4 == null) {
                    Item var5 = getArmorItem(var3 + 1, var1);
                    if (var5 != null) {
                        this.setArmorSlot(var3 + 1, new ItemStack(var5));
                    }
                }
            }
        }
    }

    public static int getEquipableSlot(ItemStack var0) {
        if (var0.getItem() == Item.fromBlock(Blocks.PUMPKIN) || var0.getItem() == Items.SKULL) {
            return 4;
        }

        if (var0.getItem() instanceof ArmorItem) {
            switch (((ArmorItem)var0.getItem()).slot) {
                case 0:
                    return 4;
                case 1:
                    return 3;
                case 2:
                    return 2;
                case 3:
                    return 1;
            }
        }

        return 0;
    }

    public static Item getArmorItem(int var0, int var1) {
        switch (var0) {
            case 4:
                if (var1 == 0) {
                    return Items.LEATHER_HELMET;
                } else if (var1 == 1) {
                    return Items.GOLDEN_HELMET;
                } else if (var1 == 2) {
                    return Items.CHAINMAIL_HELMET;
                } else if (var1 == 3) {
                    return Items.IRON_HELMET;
                } else if (var1 == 4) {
                    return Items.DIAMOND_HELMET;
                }
            case 3:
                if (var1 == 0) {
                    return Items.LEATHER_CHESTPLATE;
                } else if (var1 == 1) {
                    return Items.GOLDEN_CHESTPLATE;
                } else if (var1 == 2) {
                    return Items.CHAINMAIL_CHESTPLATE;
                } else if (var1 == 3) {
                    return Items.IRON_CHESTPLATE;
                } else if (var1 == 4) {
                    return Items.DIAMOND_CHESTPLATE;
                }
            case 2:
                if (var1 == 0) {
                    return Items.LEATHER_LEGGINGS;
                } else if (var1 == 1) {
                    return Items.GOLDEN_LEGGINGS;
                } else if (var1 == 2) {
                    return Items.CHAINMAIL_LEGGINGS;
                } else if (var1 == 3) {
                    return Items.IRON_LEGGINGS;
                } else if (var1 == 4) {
                    return Items.DIAMOND_LEGGINGS;
                }
            case 1:
                if (var1 == 0) {
                    return Items.LEATHER_BOOTS;
                } else if (var1 == 1) {
                    return Items.GOLDEN_BOOTS;
                } else if (var1 == 2) {
                    return Items.CHAINMAIL_BOOTS;
                } else if (var1 == 3) {
                    return Items.IRON_BOOTS;
                } else if (var1 == 4) {
                    return Items.DIAMOND_BOOTS;
                }
            default:
                return null;
        }
    }

    protected void method_4474() {
        float var1 = this.world.getLocalDifficulty(this.x, this.y, this.z);
        if (this.getStackInHand() != null && this.random.nextFloat() < 0.25F * var1) {
            EnchantmentHelper.addRandomEnchantment(this.random, this.getStackInHand(), (int)(5.0F + var1 * this.random.nextInt(18)));
        }

        for (int var2 = 0; var2 < 4; var2++) {
            ItemStack var3 = this.method_6166(var2);
            if (var3 != null && this.random.nextFloat() < 0.5F * var1) {
                EnchantmentHelper.addRandomEnchantment(this.random, var3, (int)(5.0F + var1 * this.random.nextInt(18)));
            }
        }
    }

    public EntityData method_6156(EntityData var1) {
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE)
            .addModifier(new AttributeModifier("Random spawn bonus", this.random.nextGaussian() * 0.05, 1));
        return var1;
    }

    public boolean canBeControlledByRider() {
        return false;
    }

    @Override
    public String getTranslationKey() {
        return this.method_5392() ? this.method_5391() : super.getTranslationKey();
    }

    public void setPersistent() {
        this.persistent = true;
    }

    public void method_5397(String var1) {
        this.dataTracker.setProperty(10, var1);
    }

    public String method_5391() {
        return this.dataTracker.getString(10);
    }

    public boolean method_5392() {
        return this.dataTracker.getString(10).length() > 0;
    }

    public void setAiDisabled(boolean var1) {
        this.dataTracker.setProperty(11, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean hasNoAi() {
        return this.dataTracker.getByte(11) == 1;
    }

    public void method_5388(int var1, float var2) {
        this.armorDropChances[var1] = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_5394() {
        return this.hasNoAi();
    }

    public boolean canPickUpLoot() {
        return this.pickUpLoot;
    }

    public void setCanPickUpLoot(boolean var1) {
        this.pickUpLoot = var1;
    }

    public boolean isPersistent() {
        return this.persistent;
    }

    @Override
    public final boolean openInventory(PlayerEntity var1) {
        if (this.isLeashed() && this.getLeashOwner() == var1) {
            this.detachLeash(true, !var1.abilities.creativeMode);
            return true;
        }

        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.LEAD && this.isTameable()) {
            if (!(this instanceof TameableEntity) || !((TameableEntity)this).isTamed()) {
                this.attachLeash(var1, true);
                var2.count--;
                return true;
            }

            if (var1.getTranslationKey().equalsIgnoreCase(((TameableEntity)this).getOwnerId())) {
                this.attachLeash(var1, true);
                var2.count--;
                return true;
            }
        }

        return this.method_2537(var1) ? true : super.openInventory(var1);
    }

    protected boolean method_2537(PlayerEntity var1) {
        return false;
    }

    protected void updateLeash() {
        if (this.leash != null) {
            this.method_6163();
        }

        if (this.leashed) {
            if (this.leashOwner == null || this.leashOwner.removed) {
                this.detachLeash(true, true);
            }
        }
    }

    public void detachLeash(boolean var1, boolean var2) {
        if (this.leashed) {
            this.leashed = false;
            this.leashOwner = null;
            if (!this.world.isClient && var2) {
                this.dropItem(Items.LEAD, 1);
            }

            if (!this.world.isClient && var1 && this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getEntityTracker().sendToOtherTrackingEntities(this, new EntityAttachS2CPacket(1, this, null));
            }
        }
    }

    public boolean isTameable() {
        return !this.isLeashed() && !(this instanceof Monster);
    }

    public boolean isLeashed() {
        return this.leashed;
    }

    public Entity getLeashOwner() {
        return this.leashOwner;
    }

    public void attachLeash(Entity var1, boolean var2) {
        this.leashed = true;
        this.leashOwner = var1;
        if (!this.world.isClient && var2 && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).getEntityTracker().sendToOtherTrackingEntities(this, new EntityAttachS2CPacket(1, this, this.leashOwner));
        }
    }

    private void method_6163() {
        if (this.leashed && this.leash != null) {
            if (this.leash.contains("UUIDMost", 4) && this.leash.contains("UUIDLeast", 4)) {
                UUID var5 = new UUID(this.leash.getLong("UUIDMost"), this.leash.getLong("UUIDLeast"));

                for (LivingEntity var8 : this.world.getEntitiesInBox(LivingEntity.class, this.boundingBox.expand(10.0, 10.0, 10.0))) {
                    if (var8.getUuid().equals(var5)) {
                        this.leashOwner = var8;
                        break;
                    }
                }
            } else if (this.leash.contains("X", 99) && this.leash.contains("Y", 99) && this.leash.contains("Z", 99)) {
                int var1 = this.leash.getInt("X");
                int var2 = this.leash.getInt("Y");
                int var3 = this.leash.getInt("Z");
                LeashKnotEntity var4 = LeashKnotEntity.method_6104(this.world, var1, var2, var3);
                if (var4 == null) {
                    var4 = LeashKnotEntity.method_6103(this.world, var1, var2, var3);
                }

                this.leashOwner = var4;
            } else {
                this.detachLeash(false, true);
            }
        }

        this.leash = null;
    }
}


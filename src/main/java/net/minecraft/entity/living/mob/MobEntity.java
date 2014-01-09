package net.minecraft.entity.living.mob;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public abstract class MobEntity extends LivingEntity {
    public int ambientSoundDelay;
    protected int xpDrop;
    private LookControl lookControl;
    private MovementControl movementControl;
    private JumpControl jumpControl;
    private BodyControl bodyControl;
    private PathNavigation entityNavigation;
    protected final GoalSelector goalSelector;
    protected final GoalSelector targetSelector;
    private LivingEntity attackTarget;
    private MobVisibilityCache mobVisibilityCache;
    private ItemStack[] equipment = new ItemStack[5];
    protected float[] inventoryDropChances = new float[5];
    private boolean canPickupLoot;
    private boolean persistent;
    protected float standardPitch;
    private Entity lookTarget;
    protected int lookTimer;
    private boolean leashed;
    private Entity leashHolder;
    private NbtCompound leashNbt;

    public MobEntity(World var1) {
        super(var1);
        this.goalSelector = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.targetSelector = new GoalSelector(var1 != null && var1.profiler != null ? var1.profiler : null);
        this.lookControl = new LookControl(this);
        this.movementControl = new MovementControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = new BodyControl(this);
        this.entityNavigation = new PathNavigation(this, var1);
        this.mobVisibilityCache = new MobVisibilityCache(this);

        for (int var2 = 0; var2 < this.inventoryDropChances.length; var2++) {
            this.inventoryDropChances[var2] = 0.085F;
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.FOLLOW_RANGE).setBase(16.0);
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MovementControl getMovementControl() {
        return this.movementControl;
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public PathNavigation getNavigation() {
        return this.entityNavigation;
    }

    public MobVisibilityCache getMobVisibilityCache() {
        return this.mobVisibilityCache;
    }

    public LivingEntity getAttackTarget() {
        return this.attackTarget;
    }

    public void setAttackTarget(LivingEntity var1) {
        this.attackTarget = var1;
    }

    public boolean canAttack(Class var1) {
        return CreeperEntity.class != var1 && GhastEntity.class != var1;
    }

    public void onEatingGrass() {
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(11, (byte)0);
        this.syncedData.register(10, "");
    }

    public int getAmbientSoundInterval() {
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
        if (this.isAlive() && this.random.nextInt(1000) < this.ambientSoundDelay++) {
            this.ambientSoundDelay = -this.getAmbientSoundInterval();
            this.playAmbientSound();
        }

        this.world.profiler.pop();
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        if (this.xpDrop > 0) {
            int var2 = this.xpDrop;
            ItemStack[] var3 = this.getEquipment();

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var3[var4] != null && this.inventoryDropChances[var4] <= 1.0F) {
                    var2 += 1 + this.random.nextInt(3);
                }
            }

            return var2;
        } else {
            return this.xpDrop;
        }
    }

    public void animateSpawn() {
        for (int var1 = 0; var1 < 20; var1++) {
            double var2 = this.random.nextGaussian() * 0.02;
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = 10.0;
            this.world
                .addParticle(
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
            this.updateLeashStatus();
        }
    }

    @Override
    protected float bodyMovement(float var1, float var2) {
        if (this.aiEnabled()) {
            this.bodyControl.tick();
            return var2;
        } else {
            return super.bodyMovement(var1, var2);
        }
    }

    protected String getAmbientSound() {
        return null;
    }

    protected Item getDropItem() {
        return Item.byId(0);
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        Item var3 = this.getDropItem();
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
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("CanPickUpLoot", this.canPickupLoot());
        var1.putBoolean("PersistenceRequired", this.persistent);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.equipment.length; var3++) {
            NbtCompound var4 = new NbtCompound();
            if (this.equipment[var3] != null) {
                this.equipment[var3].writeNbt(var4);
            }

            var2.addElement(var4);
        }

        var1.put("Equipment", var2);
        NbtList var6 = new NbtList();

        for (int var7 = 0; var7 < this.inventoryDropChances.length; var7++) {
            var6.addElement(new NbtFloat(this.inventoryDropChances[var7]));
        }

        var1.put("DropChances", var6);
        var1.putString("CustomName", this.getCustomName());
        var1.putBoolean("CustomNameVisible", this.getCustomNameVisibility());
        var1.putBoolean("Leashed", this.leashed);
        if (this.leashHolder != null) {
            NbtCompound var8 = new NbtCompound();
            if (this.leashHolder instanceof LivingEntity) {
                var8.putLong("UUIDMost", this.leashHolder.getUuid().getMostSignificantBits());
                var8.putLong("UUIDLeast", this.leashHolder.getUuid().getLeastSignificantBits());
            } else if (this.leashHolder instanceof DecorationEntity) {
                DecorationEntity var5 = (DecorationEntity)this.leashHolder;
                var8.putInt("X", var5.blockX);
                var8.putInt("Y", var5.blockY);
                var8.putInt("Z", var5.blockZ);
            }

            var1.put("Leash", var8);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setCanPickupLoot(var1.getBoolean("CanPickUpLoot"));
        this.persistent = var1.getBoolean("PersistenceRequired");
        if (var1.contains("CustomName", 8) && var1.getString("CustomName").length() > 0) {
            this.setCustomName(var1.getString("CustomName"));
        }

        this.setCustomNameVisibility(var1.getBoolean("CustomNameVisible"));
        if (var1.contains("Equipment", 9)) {
            NbtList var2 = var1.getList("Equipment", 10);

            for (int var3 = 0; var3 < this.equipment.length; var3++) {
                this.equipment[var3] = ItemStack.fromNbt(var2.getCompound(var3));
            }
        }

        if (var1.contains("DropChances", 9)) {
            NbtList var4 = var1.getList("DropChances", 5);

            for (int var5 = 0; var5 < var4.size(); var5++) {
                this.inventoryDropChances[var5] = var4.getFloat(var5);
            }
        }

        this.leashed = var1.getBoolean("Leashed");
        if (this.leashed && var1.contains("Leash", 10)) {
            this.leashNbt = var1.getCompound("Leash");
        }
    }

    public void setForwardsSpeed(float var1) {
        this.forwardSpeed = var1;
    }

    @Override
    public void setSpeed(float var1) {
        super.setSpeed(var1);
        this.setForwardsSpeed(var1);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.world.profiler.push("looting");
        if (!this.world.isClient && this.canPickupLoot() && !this.dead && this.world.getGameRules().getBoolean("mobGriefing")) {
            for (ItemEntity var3 : this.world.getEntitiesOfType(ItemEntity.class, this.shape.grown(1.0, 0.0, 1.0))) {
                if (!var3.removed && var3.getItem() != null) {
                    ItemStack var4 = var3.getItem();
                    int var5 = getEquipmentSlot(var4);
                    if (var5 > -1) {
                        boolean var6 = true;
                        ItemStack var7 = this.getEquipment(var5);
                        if (var7 != null) {
                            if (var5 == 0) {
                                if (var4.getItem() instanceof SwordItem && !(var7.getItem() instanceof SwordItem)) {
                                    var6 = true;
                                } else if (var4.getItem() instanceof SwordItem && var7.getItem() instanceof SwordItem) {
                                    SwordItem var8 = (SwordItem)var4.getItem();
                                    SwordItem var9 = (SwordItem)var7.getItem();
                                    if (var8.getAttackDamage() == var9.getAttackDamage()) {
                                        var6 = var4.getMetadata() > var7.getMetadata() || var4.hasNbt() && !var7.hasNbt();
                                    } else {
                                        var6 = var8.getAttackDamage() > var9.getAttackDamage();
                                    }
                                } else if (var4.getItem() instanceof BowItem && var7.getItem() instanceof BowItem) {
                                    var6 = var4.hasNbt() && !var7.hasNbt();
                                } else {
                                    var6 = false;
                                }
                            } else if (var4.getItem() instanceof ArmorItem && !(var7.getItem() instanceof ArmorItem)) {
                                var6 = true;
                            } else if (var4.getItem() instanceof ArmorItem && var7.getItem() instanceof ArmorItem) {
                                ArmorItem var10 = (ArmorItem)var4.getItem();
                                ArmorItem var12 = (ArmorItem)var7.getItem();
                                if (var10.protection == var12.protection) {
                                    var6 = var4.getMetadata() > var7.getMetadata() || var4.hasNbt() && !var7.hasNbt();
                                } else {
                                    var6 = var10.protection > var12.protection;
                                }
                            } else {
                                var6 = false;
                            }
                        }

                        if (var6 && this.canHoldItem(var4)) {
                            if (var7 != null && this.random.nextFloat() - 0.1F < this.inventoryDropChances[var5]) {
                                this.dropItem(var7, 0.0F);
                            }

                            if (var4.getItem() == Items.DIAMOND && var3.getThrower() != null) {
                                PlayerEntity var11 = this.world.getPlayer(var3.getThrower());
                                if (var11 != null) {
                                    var11.incrementStat(Achievements.GIVE_DIAMOND);
                                }
                            }

                            this.setEquipment(var5, var4);
                            this.inventoryDropChances[var5] = 2.0F;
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

    protected boolean canHoldItem(ItemStack var1) {
        return true;
    }

    @Override
    protected boolean aiEnabled() {
        return false;
    }

    protected boolean canDespawn() {
        return true;
    }

    protected void checkDespawn() {
        if (this.persistent) {
            this.farFromPlayerTicks = 0;
        } else {
            PlayerEntity var1 = this.world.getNearestPlayer(this, -1.0);
            if (var1 != null) {
                double var2 = var1.x - this.x;
                double var4 = var1.y - this.y;
                double var6 = var1.z - this.z;
                double var8 = var2 * var2 + var4 * var4 + var6 * var6;
                if (this.canDespawn() && var8 > 16384.0) {
                    this.remove();
                }

                if (this.farFromPlayerTicks > 600 && this.random.nextInt(800) == 0 && var8 > 1024.0 && this.canDespawn()) {
                    this.remove();
                } else if (var8 < 1024.0) {
                    this.farFromPlayerTicks = 0;
                }
            }
        }
    }

    @Override
    protected void serverTickAi() {
        this.farFromPlayerTicks++;
        this.world.profiler.push("checkDespawn");
        this.checkDespawn();
        this.world.profiler.pop();
        this.world.profiler.push("sensing");
        this.mobVisibilityCache.clear();
        this.world.profiler.pop();
        this.world.profiler.push("targetSelector");
        this.targetSelector.tick();
        this.world.profiler.pop();
        this.world.profiler.push("goalSelector");
        this.goalSelector.tick();
        this.world.profiler.pop();
        this.world.profiler.push("navigation");
        this.entityNavigation.tick();
        this.world.profiler.pop();
        this.world.profiler.push("mob tick");
        this.mobAiTick();
        this.world.profiler.pop();
        this.world.profiler.push("controls");
        this.world.profiler.push("move");
        this.movementControl.tick();
        this.world.profiler.swap("look");
        this.lookControl.tick();
        this.world.profiler.swap("jump");
        this.jumpControl.tick();
        this.world.profiler.pop();
        this.world.profiler.pop();
    }

    @Override
    protected void aiTick() {
        super.aiTick();
        this.sidewaysSpeed = 0.0F;
        this.forwardSpeed = 0.0F;
        this.checkDespawn();
        float var1 = 8.0F;
        if (this.random.nextFloat() < 0.02F) {
            PlayerEntity var2 = this.world.getNearestPlayer(this, var1);
            if (var2 != null) {
                this.lookTarget = var2;
                this.lookTimer = 10 + this.random.nextInt(20);
            } else {
                this.rotationSpeed = (this.random.nextFloat() - 0.5F) * 20.0F;
            }
        }

        if (this.lookTarget != null) {
            this.lookAt(this.lookTarget, 10.0F, this.getLookPitchSpeed());
            if (this.lookTimer-- <= 0 || this.lookTarget.removed || this.lookTarget.squaredDistanceTo(this) > var1 * var1) {
                this.lookTarget = null;
            }
        } else {
            if (this.random.nextFloat() < 0.05F) {
                this.rotationSpeed = (this.random.nextFloat() - 0.5F) * 20.0F;
            }

            this.yaw = this.yaw + this.rotationSpeed;
            this.pitch = this.standardPitch;
        }

        boolean var4 = this.isInWater();
        boolean var3 = this.isInLava();
        if (var4 || var3) {
            this.jumping = this.random.nextFloat() < 0.8F;
        }
    }

    public int getLookPitchSpeed() {
        return 40;
    }

    public void lookAt(Entity var1, float var2, float var3) {
        double var4 = var1.x - this.x;
        double var8 = var1.z - this.z;
        double var6;
        if (var1 instanceof LivingEntity) {
            LivingEntity var10 = (LivingEntity)var1;
            var6 = var10.y + var10.getEyeHeight() - (this.y + this.getEyeHeight());
        } else {
            var6 = (var1.shape.minY + var1.shape.maxY) / 2.0 - (this.y + this.getEyeHeight());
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
        return this.world.isUnobstructed(this.shape) && this.world.getCollisions(this, this.shape).isEmpty() && !this.world.containsLiquid(this.shape);
    }

    @Environment(EnvType.CLIENT)
    public float getShadowScale() {
        return 1.0F;
    }

    public int getLimitPerChunk() {
        return 4;
    }

    @Override
    public int getSafeFallDistance() {
        if (this.getAttackTarget() == null) {
            return 3;
        }

        int var1 = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
        var1 -= (3 - this.world.getDifficulty().getId()) * 4;
        if (var1 < 0) {
            var1 = 0;
        }

        return var1 + 3;
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipment(int var1) {
        return this.equipment[var1];
    }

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
    protected void dropEquipment(boolean var1, int var2) {
        for (int var3 = 0; var3 < this.getEquipment().length; var3++) {
            ItemStack var4 = this.getEquipment(var3);
            boolean var5 = this.inventoryDropChances[var3] > 1.0F;
            if (var4 != null && (var1 || var5) && this.random.nextFloat() - var2 * 0.01F < this.inventoryDropChances[var3]) {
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

    protected void addRandomEquipment() {
        if (this.random.nextFloat() < 0.15F * this.world.getLocalDifficulty(this.x, this.y, this.z)) {
            int var1 = this.random.nextInt(2);
            float var2 = this.world.getDifficulty() == Difficulty.HARD ? 0.1F : 0.25F;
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
                ItemStack var4 = this.getArmor(var3);
                if (var3 < 3 && this.random.nextFloat() < var2) {
                    break;
                }

                if (var4 == null) {
                    Item var5 = getEquipmentForSlot(var3 + 1, var1);
                    if (var5 != null) {
                        this.setEquipment(var3 + 1, new ItemStack(var5));
                    }
                }
            }
        }
    }

    public static int getEquipmentSlot(ItemStack var0) {
        if (var0.getItem() == Item.byBlock(Blocks.PUMPKIN) || var0.getItem() == Items.SKULL) {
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

    public static Item getEquipmentForSlot(int var0, int var1) {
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

    protected void enchantEquipment() {
        float var1 = this.world.getLocalDifficulty(this.x, this.y, this.z);
        if (this.getDisplayItemInHand() != null && this.random.nextFloat() < 0.25F * var1) {
            EnchantmentHelper.addRandomEnchantment(this.random, this.getDisplayItemInHand(), (int)(5.0F + var1 * this.random.nextInt(18)));
        }

        for (int var2 = 0; var2 < 4; var2++) {
            ItemStack var3 = this.getArmor(var2);
            if (var3 != null && this.random.nextFloat() < 0.5F * var1) {
                EnchantmentHelper.addRandomEnchantment(this.random, var3, (int)(5.0F + var1 * this.random.nextInt(18)));
            }
        }
    }

    public EntityData initialize(EntityData var1) {
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).addModifier(new AttributeModifier("Random spawn bonus", this.random.nextGaussian() * 0.05, 1));
        return var1;
    }

    public boolean canBeControlledByRider() {
        return false;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.getCustomName() : super.getName();
    }

    public void setPersistent() {
        this.persistent = true;
    }

    public void setCustomName(String var1) {
        this.syncedData.update(10, var1);
    }

    public String getCustomName() {
        return this.syncedData.getString(10);
    }

    public boolean hasCustomName() {
        return this.syncedData.getString(10).length() > 0;
    }

    public void setCustomNameVisibility(boolean var1) {
        this.syncedData.update(11, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean getCustomNameVisibility() {
        return this.syncedData.getByte(11) == 1;
    }

    public void setInventoryDropChances(int var1, float var2) {
        this.inventoryDropChances[var1] = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldShowNameTag() {
        return this.getCustomNameVisibility();
    }

    public boolean canPickupLoot() {
        return this.canPickupLoot;
    }

    public void setCanPickupLoot(boolean var1) {
        this.canPickupLoot = var1;
    }

    public boolean isPersistent() {
        return this.persistent;
    }

    @Override
    public final boolean interact(PlayerEntity var1) {
        if (this.isLeashed() && this.getLeashHolder() == var1) {
            this.detachLeash(true, !var1.abilities.creativeMode);
            return true;
        }

        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.LEAD && this.isTameable()) {
            if (!(this instanceof TameableEntity) || !((TameableEntity)this).isTamed()) {
                this.attachLeash(var1, true);
                var2.size--;
                return true;
            }

            if (var1.getName().equalsIgnoreCase(((TameableEntity)this).getOwnerName())) {
                this.attachLeash(var1, true);
                var2.size--;
                return true;
            }
        }

        return this.interactMob(var1) ? true : super.interact(var1);
    }

    protected boolean interactMob(PlayerEntity var1) {
        return false;
    }

    protected void updateLeashStatus() {
        if (this.leashNbt != null) {
            this.readLeashNbt();
        }

        if (this.leashed) {
            if (this.leashHolder == null || this.leashHolder.removed) {
                this.detachLeash(true, true);
            }
        }
    }

    public void detachLeash(boolean var1, boolean var2) {
        if (this.leashed) {
            this.leashed = false;
            this.leashHolder = null;
            if (!this.world.isClient && var2) {
                this.dropItem(Items.LEAD, 1);
            }

            if (!this.world.isClient && var1 && this.world instanceof ServerWorld) {
                ((ServerWorld)this.world).getEntityMap().sendPacket(this, new AttachEntityS2CPacket(1, this, null));
            }
        }
    }

    public boolean isTameable() {
        return !this.isLeashed() && !(this instanceof Monster);
    }

    public boolean isLeashed() {
        return this.leashed;
    }

    public Entity getLeashHolder() {
        return this.leashHolder;
    }

    public void attachLeash(Entity var1, boolean var2) {
        this.leashed = true;
        this.leashHolder = var1;
        if (!this.world.isClient && var2 && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).getEntityMap().sendPacket(this, new AttachEntityS2CPacket(1, this, this.leashHolder));
        }
    }

    private void readLeashNbt() {
        if (this.leashed && this.leashNbt != null) {
            if (this.leashNbt.contains("UUIDMost", 4) && this.leashNbt.contains("UUIDLeast", 4)) {
                UUID var5 = new UUID(this.leashNbt.getLong("UUIDMost"), this.leashNbt.getLong("UUIDLeast"));

                for (LivingEntity var8 : this.world.getEntitiesOfType(LivingEntity.class, this.shape.grown(10.0, 10.0, 10.0))) {
                    if (var8.getUuid().equals(var5)) {
                        this.leashHolder = var8;
                        break;
                    }
                }
            } else if (this.leashNbt.contains("X", 99) && this.leashNbt.contains("Y", 99) && this.leashNbt.contains("Z", 99)) {
                int var1 = this.leashNbt.getInt("X");
                int var2 = this.leashNbt.getInt("Y");
                int var3 = this.leashNbt.getInt("Z");
                LeadKnotEntity var4 = LeadKnotEntity.getOrCreate(this.world, var1, var2, var3);
                if (var4 == null) {
                    var4 = LeadKnotEntity.attatch(this.world, var1, var2, var3);
                }

                this.leashHolder = var4;
            } else {
                this.detachLeash(false, true);
            }
        }

        this.leashNbt = null;
    }
}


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
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ArmorItem;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public abstract class MobEntity extends LivingEntity {
    public int ambientSoundDelay;
    protected int xpDrop;
    private LookControl lookControl;
    protected MovementControl movementControl;
    protected JumpControl jumpControl;
    private BodyControl bodyControl;
    protected PathNavigation entityNavigation;
    protected final GoalSelector goalSelector;
    protected final GoalSelector targetSelector;
    private LivingEntity attackTarget;
    private MobVisibilityCache mobVisibilityCache;
    private ItemStack[] equipment = new ItemStack[5];
    protected float[] inventoryDropChances = new float[5];
    private boolean canPickupLoot;
    private boolean persistent;
    private boolean leashed;
    private Entity leashHolder;
    private NbtCompound leashNbt;

    public MobEntity(World world) {
        super(world);
        this.goalSelector = new GoalSelector(world != null && world.profiler != null ? world.profiler : null);
        this.targetSelector = new GoalSelector(world != null && world.profiler != null ? world.profiler : null);
        this.lookControl = new LookControl(this);
        this.movementControl = new MovementControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyControl = new BodyControl(this);
        this.entityNavigation = this.createNavigation(world);
        this.mobVisibilityCache = new MobVisibilityCache(this);

        for (int i = 0; i < this.inventoryDropChances.length; i++) {
            this.inventoryDropChances[i] = 0.085F;
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.FOLLOW_RANGE).setBase(16.0);
    }

    protected PathNavigation createNavigation(World world) {
        return new GroundPathNavigation(this, world);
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

    public void setAttackTarget(LivingEntity livingEntity) {
        this.attackTarget = livingEntity;
    }

    public boolean canAttack(Class<? extends LivingEntity> class_) {
        return class_ != GhastEntity.class;
    }

    public void onEatingGrass() {
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(15, (byte)0);
    }

    public int getAmbientSoundInterval() {
        return 80;
    }

    public void playAmbientSound() {
        String string = this.getAmbientSound();
        if (string != null) {
            this.playSound(string, this.getSoundVolume(), this.getSoundPitch());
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
    protected int getXpDrop(PlayerEntity playerEntity) {
        if (this.xpDrop > 0) {
            int i = this.xpDrop;
            ItemStack[] itemStacks = this.getEquipment();

            for (int j = 0; j < itemStacks.length; j++) {
                if (itemStacks[j] != null && this.inventoryDropChances[j] <= 1.0F) {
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
                        ParticleType.EXPLOSION_NORMAL,
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width - d * g,
                        this.y + this.random.nextFloat() * this.height - e * g,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width - f * g,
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
        }
    }

    @Override
    protected float bodyMovement(float f, float g) {
        this.bodyControl.tick();
        return g;
    }

    protected String getAmbientSound() {
        return null;
    }

    protected Item getDropItem() {
        return null;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        Item item = this.getDropItem();
        if (item != null) {
            int j = this.random.nextInt(3);
            if (i > 0) {
                j += this.random.nextInt(i + 1);
            }

            for (int k = 0; k < j; k++) {
                this.dropItem(item, 1);
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("CanPickUpLoot", this.canPickupLoot());
        nbtCompound.putBoolean("PersistenceRequired", this.persistent);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.equipment.length; i++) {
            NbtCompound nbtCompound2 = new NbtCompound();
            if (this.equipment[i] != null) {
                this.equipment[i].writeNbt(nbtCompound2);
            }

            nbtList.addElement(nbtCompound2);
        }

        nbtCompound.put("Equipment", nbtList);
        NbtList nbtList2 = new NbtList();

        for (int j = 0; j < this.inventoryDropChances.length; j++) {
            nbtList2.addElement(new NbtFloat(this.inventoryDropChances[j]));
        }

        nbtCompound.put("DropChances", nbtList2);
        nbtCompound.putBoolean("Leashed", this.leashed);
        if (this.leashHolder != null) {
            NbtCompound nbtCompound3 = new NbtCompound();
            if (this.leashHolder instanceof LivingEntity) {
                nbtCompound3.putLong("UUIDMost", this.leashHolder.getUuid().getMostSignificantBits());
                nbtCompound3.putLong("UUIDLeast", this.leashHolder.getUuid().getLeastSignificantBits());
            } else if (this.leashHolder instanceof DecorationEntity) {
                BlockPos blockPos = ((DecorationEntity)this.leashHolder).getBlockPos();
                nbtCompound3.putInt("X", blockPos.getX());
                nbtCompound3.putInt("Y", blockPos.getY());
                nbtCompound3.putInt("Z", blockPos.getZ());
            }

            nbtCompound.put("Leash", nbtCompound3);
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
        if (nbtCompound.contains("Equipment", 9)) {
            NbtList nbtList = nbtCompound.getList("Equipment", 10);

            for (int i = 0; i < this.equipment.length; i++) {
                this.equipment[i] = ItemStack.fromNbt(nbtList.getCompound(i));
            }
        }

        if (nbtCompound.contains("DropChances", 9)) {
            NbtList nbtList2 = nbtCompound.getList("DropChances", 5);

            for (int j = 0; j < nbtList2.size(); j++) {
                this.inventoryDropChances[j] = nbtList2.getFloat(j);
            }
        }

        this.leashed = nbtCompound.getBoolean("Leashed");
        if (this.leashed && nbtCompound.contains("Leash", 10)) {
            this.leashNbt = nbtCompound.getCompound("Leash");
        }

        this.setNoAi(nbtCompound.getBoolean("NoAI"));
    }

    public void setForwardsSpeed(float f) {
        this.forwardSpeed = f;
    }

    @Override
    public void setSpeed(float f) {
        super.setSpeed(f);
        this.setForwardsSpeed(f);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.world.profiler.push("looting");
        if (!this.world.isClient && this.canPickupLoot() && !this.dead && this.world.getGameRules().getBoolean("mobGriefing")) {
            for (ItemEntity itemEntity : this.world.getEntitiesOfType(ItemEntity.class, this.getShape().grown(1.0, 0.0, 1.0))) {
                if (!itemEntity.removed && itemEntity.getItem() != null && !itemEntity.hasPickUpDelay()) {
                    this.updateInventory(itemEntity);
                }
            }
        }

        this.world.profiler.pop();
    }

    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        int i = getEquipmentSlot(itemStack);
        if (i > -1) {
            boolean bl = true;
            ItemStack itemStack2 = this.getEquipment(i);
            if (itemStack2 != null) {
                if (i == 0) {
                    if (itemStack.getItem() instanceof SwordItem && !(itemStack2.getItem() instanceof SwordItem)) {
                        bl = true;
                    } else if (itemStack.getItem() instanceof SwordItem && itemStack2.getItem() instanceof SwordItem) {
                        SwordItem swordItem = (SwordItem)itemStack.getItem();
                        SwordItem swordItem2 = (SwordItem)itemStack2.getItem();
                        if (swordItem.getAttackDamage() != swordItem2.getAttackDamage()) {
                            bl = swordItem.getAttackDamage() > swordItem2.getAttackDamage();
                        } else {
                            bl = itemStack.getMetadata() > itemStack2.getMetadata() || itemStack.hasNbt() && !itemStack2.hasNbt();
                        }
                    } else if (itemStack.getItem() instanceof BowItem && itemStack2.getItem() instanceof BowItem) {
                        bl = itemStack.hasNbt() && !itemStack2.hasNbt();
                    } else {
                        bl = false;
                    }
                } else if (itemStack.getItem() instanceof ArmorItem && !(itemStack2.getItem() instanceof ArmorItem)) {
                    bl = true;
                } else if (itemStack.getItem() instanceof ArmorItem && itemStack2.getItem() instanceof ArmorItem) {
                    ArmorItem armorItem = (ArmorItem)itemStack.getItem();
                    ArmorItem armorItem2 = (ArmorItem)itemStack2.getItem();
                    if (armorItem.protection != armorItem2.protection) {
                        bl = armorItem.protection > armorItem2.protection;
                    } else {
                        bl = itemStack.getMetadata() > itemStack2.getMetadata() || itemStack.hasNbt() && !itemStack2.hasNbt();
                    }
                } else {
                    bl = false;
                }
            }

            if (bl && this.canHoldItem(itemStack)) {
                if (itemStack2 != null && this.random.nextFloat() - 0.1F < this.inventoryDropChances[i]) {
                    this.dropItem(itemStack2, 0.0F);
                }

                if (itemStack.getItem() == Items.DIAMOND && itemEntity.getThrower() != null) {
                    PlayerEntity playerEntity = this.world.getPlayer(itemEntity.getThrower());
                    if (playerEntity != null) {
                        playerEntity.incrementStat(Achievements.GIVE_DIAMOND);
                    }
                }

                this.setEquipment(i, itemStack);
                this.inventoryDropChances[i] = 2.0F;
                this.persistent = true;
                this.sendPickup(itemEntity, 1);
                itemEntity.remove();
            }
        }
    }

    protected boolean canHoldItem(ItemStack itemStack) {
        return true;
    }

    protected boolean canDespawn() {
        return true;
    }

    protected void checkDespawn() {
        if (this.persistent) {
            this.farFromPlayerTicks = 0;
        } else {
            Entity entity = this.world.getNearestPlayer(this, -1.0);
            if (entity != null) {
                double d = entity.x - this.x;
                double e = entity.y - this.y;
                double f = entity.z - this.z;
                double g = d * d + e * e + f * f;
                if (this.canDespawn() && g > 16384.0) {
                    this.remove();
                }

                if (this.farFromPlayerTicks > 600 && this.random.nextInt(800) == 0 && g > 1024.0 && this.canDespawn()) {
                    this.remove();
                } else if (g < 1024.0) {
                    this.farFromPlayerTicks = 0;
                }
            }
        }
    }

    @Override
    protected final void serverTickAi() {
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

    protected void mobAiTick() {
    }

    public int getLookPitchSpeed() {
        return 40;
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
        float k = (float)(MathHelper.fastAtan2(e, d) * 180.0 / (float) Math.PI) - 90.0F;
        float l = (float)(-(MathHelper.fastAtan2(h, j) * 180.0 / (float) Math.PI));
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

    public boolean canSpawn() {
        return true;
    }

    public boolean isUnobstructed() {
        return this.world.isUnobstructed(this.getShape(), this)
            && this.world.getCollisions(this, this.getShape()).isEmpty()
            && !this.world.containsLiquid(this.getShape());
    }

    public int getLimitPerChunk() {
        return 4;
    }

    @Environment(EnvType.CLIENT)
    public float getShadowScale() {
        return 1.0F;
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
    public ItemStack getDisplayItemInHand() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipment(int i) {
        return this.equipment[i];
    }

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
    protected void dropEquipment(boolean bl, int i) {
        for (int j = 0; j < this.getEquipment().length; j++) {
            ItemStack itemStack = this.getEquipment(j);
            boolean bl2 = this.inventoryDropChances[j] > 1.0F;
            if (itemStack != null && (bl || bl2) && this.random.nextFloat() - i * 0.01F < this.inventoryDropChances[j]) {
                if (!bl2 && itemStack.isDamageable()) {
                    int k = Math.max(itemStack.getMaxDamage() - 25, 1);
                    int l = itemStack.getMaxDamage() - this.random.nextInt(this.random.nextInt(k) + 1);
                    if (l > k) {
                        l = k;
                    }

                    if (l < 1) {
                        l = 1;
                    }

                    itemStack.setDamage(l);
                }

                this.dropItem(itemStack, 0.0F);
            }
        }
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

            for (int j = 3; j >= 0; j--) {
                ItemStack itemStack = this.getArmor(j);
                if (j < 3 && this.random.nextFloat() < f) {
                    break;
                }

                if (itemStack == null) {
                    Item item = getEquipmentForSlot(j + 1, i);
                    if (item != null) {
                        this.setEquipment(j + 1, new ItemStack(item));
                    }
                }
            }
        }
    }

    public static int getEquipmentSlot(ItemStack itemStack) {
        if (itemStack.getItem() == Item.byBlock(Blocks.PUMPKIN) || itemStack.getItem() == Items.SKULL) {
            return 4;
        }

        if (itemStack.getItem() instanceof ArmorItem) {
            switch (((ArmorItem)itemStack.getItem()).slot) {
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

    public static Item getEquipmentForSlot(int i, int j) {
        switch (i) {
            case 4:
                if (j == 0) {
                    return Items.LEATHER_HELMET;
                } else if (j == 1) {
                    return Items.GOLDEN_HELMET;
                } else if (j == 2) {
                    return Items.CHAINMAIL_HELMET;
                } else if (j == 3) {
                    return Items.IRON_HELMET;
                } else if (j == 4) {
                    return Items.DIAMOND_HELMET;
                }
            case 3:
                if (j == 0) {
                    return Items.LEATHER_CHESTPLATE;
                } else if (j == 1) {
                    return Items.GOLDEN_CHESTPLATE;
                } else if (j == 2) {
                    return Items.CHAINMAIL_CHESTPLATE;
                } else if (j == 3) {
                    return Items.IRON_CHESTPLATE;
                } else if (j == 4) {
                    return Items.DIAMOND_CHESTPLATE;
                }
            case 2:
                if (j == 0) {
                    return Items.LEATHER_LEGGINGS;
                } else if (j == 1) {
                    return Items.GOLDEN_LEGGINGS;
                } else if (j == 2) {
                    return Items.CHAINMAIL_LEGGINGS;
                } else if (j == 3) {
                    return Items.IRON_LEGGINGS;
                } else if (j == 4) {
                    return Items.DIAMOND_LEGGINGS;
                }
            case 1:
                if (j == 0) {
                    return Items.LEATHER_BOOTS;
                } else if (j == 1) {
                    return Items.GOLDEN_BOOTS;
                } else if (j == 2) {
                    return Items.CHAINMAIL_BOOTS;
                } else if (j == 3) {
                    return Items.IRON_BOOTS;
                } else if (j == 4) {
                    return Items.DIAMOND_BOOTS;
                }
            default:
                return null;
        }
    }

    protected void enchantEquipment(LocalDifficulty localDifficulty) {
        float f = localDifficulty.getMultiplier();
        if (this.getDisplayItemInHand() != null && this.random.nextFloat() < 0.25F * f) {
            EnchantmentHelper.addRandomEnchantment(this.random, this.getDisplayItemInHand(), (int)(5.0F + f * this.random.nextInt(18)));
        }

        for (int i = 0; i < 4; i++) {
            ItemStack itemStack = this.getArmor(i);
            if (itemStack != null && this.random.nextFloat() < 0.5F * f) {
                EnchantmentHelper.addRandomEnchantment(this.random, itemStack, (int)(5.0F + f * this.random.nextInt(18)));
            }
        }
    }

    public EntityData initialize(LocalDifficulty localDifficulty, EntityData entityData) {
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).addModifier(new AttributeModifier("Random spawn bonus", this.random.nextGaussian() * 0.05, 1));
        return entityData;
    }

    public boolean canBeControlledByRider() {
        return false;
    }

    public void setPersistent() {
        this.persistent = true;
    }

    public void setInventoryDropChances(int i, float f) {
        this.inventoryDropChances[i] = f;
    }

    public boolean canPickupLoot() {
        return this.canPickupLoot;
    }

    public void setCanPickupLoot(boolean bl) {
        this.canPickupLoot = bl;
    }

    public boolean isPersistent() {
        return this.persistent;
    }

    @Override
    public final boolean interact(PlayerEntity playerEntity) {
        if (this.isLeashed() && this.getLeashHolder() == playerEntity) {
            this.detachLeash(true, !playerEntity.abilities.creativeMode);
            return true;
        }

        ItemStack itemStack = playerEntity.inventory.getSelectedItem();
        if (itemStack != null && itemStack.getItem() == Items.LEAD && this.isTameable()) {
            if (!(this instanceof TameableEntity) || !((TameableEntity)this).isTamed()) {
                this.attachLeash(playerEntity, true);
                itemStack.size--;
                return true;
            }

            if (((TameableEntity)this).isOwner(playerEntity)) {
                this.attachLeash(playerEntity, true);
                itemStack.size--;
                return true;
            }
        }

        return this.interactMob(playerEntity) ? true : super.interact(playerEntity);
    }

    protected boolean interactMob(PlayerEntity playerEntity) {
        return false;
    }

    protected void updateLeashStatus() {
        if (this.leashNbt != null) {
            this.readLeashNbt();
        }

        if (this.leashed) {
            if (!this.isAlive()) {
                this.detachLeash(true, true);
            }

            if (this.leashHolder == null || this.leashHolder.removed) {
                this.detachLeash(true, true);
            }
        }
    }

    public void detachLeash(boolean bl, boolean bl2) {
        if (this.leashed) {
            this.leashed = false;
            this.leashHolder = null;
            if (!this.world.isClient && bl2) {
                this.dropItem(Items.LEAD, 1);
            }

            if (!this.world.isClient && bl && this.world instanceof ServerWorld) {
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

    public void attachLeash(Entity entity, boolean bl) {
        this.leashed = true;
        this.leashHolder = entity;
        if (!this.world.isClient && bl && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).getEntityMap().sendPacket(this, new AttachEntityS2CPacket(1, this, this.leashHolder));
        }
    }

    private void readLeashNbt() {
        if (this.leashed && this.leashNbt != null) {
            if (this.leashNbt.contains("UUIDMost", 4) && this.leashNbt.contains("UUIDLeast", 4)) {
                UUID uUID = new UUID(this.leashNbt.getLong("UUIDMost"), this.leashNbt.getLong("UUIDLeast"));

                for (LivingEntity livingEntity : this.world.getEntitiesOfType(LivingEntity.class, this.getShape().grown(10.0, 10.0, 10.0))) {
                    if (livingEntity.getUuid().equals(uUID)) {
                        this.leashHolder = livingEntity;
                        break;
                    }
                }
            } else if (this.leashNbt.contains("X", 99) && this.leashNbt.contains("Y", 99) && this.leashNbt.contains("Z", 99)) {
                BlockPos blockPos = new BlockPos(this.leashNbt.getInt("X"), this.leashNbt.getInt("Y"), this.leashNbt.getInt("Z"));
                LeadKnotEntity leadKnotEntity = LeadKnotEntity.getOrCreate(this.world, blockPos);
                if (leadKnotEntity == null) {
                    leadKnotEntity = LeadKnotEntity.attatch(this.world, blockPos);
                }

                this.leashHolder = leadKnotEntity;
            } else {
                this.detachLeash(false, true);
            }
        }

        this.leashNbt = null;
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

        if (itemStack != null && getEquipmentSlot(itemStack) != j && (j != 4 || !(itemStack.getItem() instanceof BlockItem))) {
            return false;
        }

        this.setEquipment(j, itemStack);
        return true;
    }

    @Override
    public boolean isLocallyControlled() {
        return super.isLocallyControlled() && !this.isNoAi();
    }

    public void setNoAi(boolean bl) {
        this.syncedData.update(15, Byte.valueOf((byte)(bl ? 1 : 0)));
    }

    public boolean isNoAi() {
        return this.syncedData.getByte(15) != 0;
    }

    public enum SpawnEnvironment {
        ON_GROUND,
        IN_AIR,
        IN_WATER;
    }
}


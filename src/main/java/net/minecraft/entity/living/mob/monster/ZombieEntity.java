package net.minecraft.entity.living.mob.monster;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class ZombieEntity extends MonsterEntity {
    protected static final EntityAttribute REINFORCEMENTS_ATTRIBUTE = new RangedEntityAttribute(null, "zombie.spawnReinforcements", 0.0, 0.0, 1.0)
        .setDisplayName("Spawn Reinforcements Chance");
    private static final UUID BABY_SPEED_ID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
    private static final AttributeModifier BABY_SPEED_BOOST_MODIFIER = new AttributeModifier(BABY_SPEED_ID, "Baby speed boost", 0.5, 1);
    private final BreakDoorGoal breakDoorGoal = new BreakDoorGoal(this);
    private int ticksUntilConversion;
    private boolean canBreakDoors = false;
    private float zombieWidth = -1.0F;
    private float zombieHeight;

    public ZombieEntity(World var1) {
        super(var1);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.initMoveGoals();
        this.setSize(0.6F, 1.95F);
    }

    protected void initMoveGoals() {
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, VillagerEntity.class, 1.0, true));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, IronGolemEntity.class, 1.0, true));
        this.goalSelector.addGoal(6, new WanderThroughVillageAtNightGoal(this, 1.0, false));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, ZombiePigmanEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, VillagerEntity.class, false));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, IronGolemEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(35.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(3.0);
        this.getAttributes().register(REINFORCEMENTS_ATTRIBUTE).setBase(this.random.nextDouble() * 0.1F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(12, (byte)0);
        this.getSyncedData().register(13, (byte)0);
        this.getSyncedData().register(14, (byte)0);
    }

    @Override
    public int getArmorProtection() {
        int var1 = super.getArmorProtection() + 2;
        if (var1 > 20) {
            var1 = 20;
        }

        return var1;
    }

    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }

    public void setCanBreakDoors(boolean var1) {
        if (this.canBreakDoors != var1) {
            this.canBreakDoors = var1;
            if (var1) {
                this.goalSelector.addGoal(1, this.breakDoorGoal);
            } else {
                this.goalSelector.removeGoal(this.breakDoorGoal);
            }
        }
    }

    @Override
    public boolean isBaby() {
        return this.getSyncedData().getByte(12) == 1;
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        if (this.isBaby()) {
            this.xpDrop = (int)(this.xpDrop * 2.5F);
        }

        return super.getXpDrop(var1);
    }

    public void setBaby(boolean var1) {
        this.getSyncedData().update(12, (byte)(var1 ? 1 : 0));
        if (this.world != null && !this.world.isClient) {
            EntityAttributeInstance var2 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            var2.removeModifier(BABY_SPEED_BOOST_MODIFIER);
            if (var1) {
                var2.addModifier(BABY_SPEED_BOOST_MODIFIER);
            }
        }

        this.updateDimensions(var1);
    }

    public boolean isVillager() {
        return this.getSyncedData().getByte(13) == 1;
    }

    public void setType(boolean var1) {
        this.getSyncedData().update(13, (byte)(var1 ? 1 : 0));
    }

    @Override
    public void mobTick() {
        if (this.world.isSunny() && !this.world.isClient && !this.isBaby()) {
            float var1 = this.getBrightness(1.0F);
            BlockPos var2 = new BlockPos(this.x, Math.round(this.y), this.z);
            if (var1 > 0.5F && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.world.hasSkyAccess(var2)) {
                boolean var3 = true;
                ItemStack var4 = this.getEquipment(4);
                if (var4 != null) {
                    if (var4.isDamageable()) {
                        var4.setDamage(var4.getDamage() + this.random.nextInt(2));
                        if (var4.getDamage() >= var4.getMaxDamage()) {
                            this.onBrokenItem(var4);
                            this.setEquipment(4, null);
                        }
                    }

                    var3 = false;
                }

                if (var3) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.isRiding() && this.getAttackTarget() != null && this.vehicle instanceof ChickenEntity) {
            ((MobEntity)this.vehicle).getNavigation().moveAlong(this.getNavigation().getPath(), 1.5);
        }

        super.mobTick();
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (super.takeDamage(var1, var2)) {
            LivingEntity var3 = this.getAttackTarget();
            if (var3 == null && var1.getAttacker() instanceof LivingEntity) {
                var3 = (LivingEntity)var1.getAttacker();
            }

            if (var3 != null && this.world.getDifficulty() == Difficulty.HARD && this.random.nextFloat() < this.getAttribute(REINFORCEMENTS_ATTRIBUTE).get()) {
                int var4 = MathHelper.floor(this.x);
                int var5 = MathHelper.floor(this.y);
                int var6 = MathHelper.floor(this.z);
                ZombieEntity var7 = new ZombieEntity(this.world);

                for (int var8 = 0; var8 < 50; var8++) {
                    int var9 = var4 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int var10 = var5 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int var11 = var6 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    if (World.hasSolidTop(this.world, new BlockPos(var9, var10 - 1, var11))
                        && this.world.getRawBrightness(new BlockPos(var9, var10, var11)) < 10) {
                        var7.setPosition(var9, var10, var11);
                        if (!this.world.isPlayerWithinRange(var9, var10, var11, 7.0)
                            && this.world.isUnobstructed(var7.getShape(), var7)
                            && this.world.getCollisions(var7, var7.getShape()).isEmpty()
                            && !this.world.containsLiquid(var7.getShape())) {
                            this.world.addEntity(var7);
                            var7.setAttackTarget(var3);
                            var7.initialize(this.world.getLocalDifficulty(new BlockPos(var7)), null);
                            this.getAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.05F, 0));
                            var7.getAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05F, 0));
                            break;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.isConverting()) {
            int var1 = this.getTicksUntilConversionDecrement();
            this.ticksUntilConversion -= var1;
            if (this.ticksUntilConversion <= 0) {
                this.convertToVillager();
            }
        }

        super.tick();
    }

    @Override
    public boolean tryDamage(Entity var1) {
        boolean var2 = super.tryDamage(var1);
        if (var2) {
            int var3 = this.world.getDifficulty().getId();
            if (this.getDisplayItemInHand() == null && this.isOnFire() && this.random.nextFloat() < var3 * 0.3F) {
                var1.setOnFireFor(2 * var3);
            }
        }

        return var2;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.zombie.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombie.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombie.death";
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }

    @Override
    protected Item getDropItem() {
        return Items.ROTTEN_FLESH;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected void dropRareItem() {
        switch (this.random.nextInt(3)) {
            case 0:
                this.dropItem(Items.IRON_INGOT, 1);
                break;
            case 1:
                this.dropItem(Items.CARROT, 1);
                break;
            case 2:
                this.dropItem(Items.POTATO, 1);
        }
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty var1) {
        super.addRandomEquipment(var1);
        if (this.random.nextFloat() < (this.world.getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int var2 = this.random.nextInt(3);
            if (var2 == 0) {
                this.setEquipment(0, new ItemStack(Items.IRON_SWORD));
            } else {
                this.setEquipment(0, new ItemStack(Items.IRON_SHOVEL));
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        if (this.isBaby()) {
            var1.putBoolean("IsBaby", true);
        }

        if (this.isVillager()) {
            var1.putBoolean("IsVillager", true);
        }

        var1.putInt("ConversionTime", this.isConverting() ? this.ticksUntilConversion : -1);
        var1.putBoolean("CanBreakDoors", this.canBreakDoors());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.getBoolean("IsBaby")) {
            this.setBaby(true);
        }

        if (var1.getBoolean("IsVillager")) {
            this.setType(true);
        }

        if (var1.contains("ConversionTime", 99) && var1.getInt("ConversionTime") > -1) {
            this.setConversionTime(var1.getInt("ConversionTime"));
        }

        this.setCanBreakDoors(var1.getBoolean("CanBreakDoors"));
    }

    @Override
    public void onKill(LivingEntity var1) {
        super.onKill(var1);
        if ((this.world.getDifficulty() == Difficulty.NORMAL || this.world.getDifficulty() == Difficulty.HARD) && var1 instanceof VillagerEntity) {
            if (this.world.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return;
            }

            MobEntity var2 = (MobEntity)var1;
            ZombieEntity var3 = new ZombieEntity(this.world);
            var3.copyPositionAndRotationFrom(var1);
            this.world.removeEntity(var1);
            var3.initialize(this.world.getLocalDifficulty(new BlockPos(var3)), null);
            var3.setType(true);
            if (var1.isBaby()) {
                var3.setBaby(true);
            }

            var3.setNoAi(var2.isNoAi());
            if (var2.hasCustomName()) {
                var3.setCustomName(var2.getCustomName());
                var3.setCustomNameVisible(var2.isCustomNameVisible());
            }

            this.world.addEntity(var3);
            this.world.doEvent(null, 1016, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
        }
    }

    @Override
    public float getEyeHeight() {
        float var1 = 1.74F;
        if (this.isBaby()) {
            var1 = (float)(var1 - 0.81);
        }

        return var1;
    }

    @Override
    protected boolean canHoldItem(ItemStack var1) {
        return var1.getItem() == Items.EGG && this.isBaby() && this.isRiding() ? false : super.canHoldItem(var1);
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        float var3 = var1.getMultiplier();
        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * var3);
        if (var2 == null) {
            var2 = new ZombieEntity__Data(this, this.world.random.nextFloat() < 0.05F, this.world.random.nextFloat() < 0.05F, null);
        }

        if (var2 instanceof ZombieEntity__Data) {
            ZombieEntity__Data var4 = (ZombieEntity__Data)var2;
            if (var4.villager) {
                this.setType(true);
            }

            if (var4.baby) {
                this.setBaby(true);
                if (this.world.random.nextFloat() < 0.05) {
                    List var5 = this.world.getEntitiesOfType(ChickenEntity.class, this.getShape().grown(5.0, 3.0, 5.0), EntityFilter.NOT_RIDING);
                    if (!var5.isEmpty()) {
                        ChickenEntity var6 = (ChickenEntity)var5.get(0);
                        var6.setHasJockey(true);
                        this.startRiding(var6);
                    }
                } else if (this.world.random.nextFloat() < 0.05) {
                    ChickenEntity var10 = new ChickenEntity(this.world);
                    var10.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    var10.initialize(var1, null);
                    var10.setHasJockey(true);
                    this.world.addEntity(var10);
                    this.startRiding(var10);
                }
            }
        }

        this.setCanBreakDoors(this.random.nextFloat() < var3 * 0.1F);
        this.addRandomEquipment(var1);
        this.enchantEquipment(var1);
        if (this.getEquipment(4) == null) {
            Calendar var8 = this.world.getCalendar();
            if (var8.get(2) + 1 == 10 && var8.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(4, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.PUMPKIN));
                this.inventoryDropChances[4] = 0.0F;
            }
        }

        this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).addModifier(new AttributeModifier("Random spawn bonus", this.random.nextDouble() * 0.05F, 0));
        double var9 = this.random.nextDouble() * 1.5 * var3;
        if (var9 > 1.0) {
            this.getAttribute(EntityAttributes.FOLLOW_RANGE).addModifier(new AttributeModifier("Random zombie-spawn bonus", var9, 2));
        }

        if (this.random.nextFloat() < var3 * 0.05F) {
            this.getAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 0.25 + 0.5, 0));
            this.getAttribute(EntityAttributes.MAX_HEALTH).addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 3.0 + 1.0, 2));
            this.setCanBreakDoors(true);
        }

        return var2;
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.getItemInHand();
        if (var2 != null && var2.getItem() == Items.GOLDEN_APPLE && var2.getMetadata() == 0 && this.isVillager() && this.hasStatusEffect(StatusEffect.WEAKNESS)
            )
         {
            if (!var1.abilities.creativeMode) {
                var2.size--;
            }

            if (var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                this.setConversionTime(this.random.nextInt(2401) + 3600);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void setConversionTime(int var1) {
        this.ticksUntilConversion = var1;
        this.getSyncedData().update(14, (byte)1);
        this.removeStatusEffect(StatusEffect.WEAKNESS.id);
        this.addStatusEffect(new StatusEffectInstance(StatusEffect.STRENGTH.id, var1, Math.min(this.world.getDifficulty().getId() - 1, 0)));
        this.world.doEntityEvent(this, (byte)16);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 16) {
            if (!this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5,
                        this.y + 0.5,
                        this.z + 0.5,
                        "mob.zombie.remedy",
                        1.0F + this.random.nextFloat(),
                        this.random.nextFloat() * 0.7F + 0.3F,
                        false
                    );
            }
        } else {
            super.doEvent(var1);
        }
    }

    @Override
    protected boolean canDespawn() {
        return !this.isConverting();
    }

    public boolean isConverting() {
        return this.getSyncedData().getByte(14) == 1;
    }

    protected void convertToVillager() {
        VillagerEntity var1 = new VillagerEntity(this.world);
        var1.copyPositionAndRotationFrom(this);
        var1.initialize(this.world.getLocalDifficulty(new BlockPos(var1)), null);
        var1.setConvertedZombie();
        if (this.isBaby()) {
            var1.setBreedingAge(-24000);
        }

        this.world.removeEntity(this);
        var1.setNoAi(this.isNoAi());
        if (this.hasCustomName()) {
            var1.setCustomName(this.getCustomName());
            var1.setCustomNameVisible(this.isCustomNameVisible());
        }

        this.world.addEntity(var1);
        var1.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 200, 0));
        this.world.doEvent(null, 1017, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
    }

    protected int getTicksUntilConversionDecrement() {
        int var1 = 1;
        if (this.random.nextFloat() < 0.01F) {
            int var2 = 0;
            BlockPos__Mutable var3 = new BlockPos__Mutable();

            for (int var4 = (int)this.x - 4; var4 < (int)this.x + 4 && var2 < 14; var4++) {
                for (int var5 = (int)this.y - 4; var5 < (int)this.y + 4 && var2 < 14; var5++) {
                    for (int var6 = (int)this.z - 4; var6 < (int)this.z + 4 && var2 < 14; var6++) {
                        Block var7 = this.world.getBlockState(var3.set(var4, var5, var6)).getBlock();
                        if (var7 == Blocks.IRON_BARS || var7 == Blocks.BED) {
                            if (this.random.nextFloat() < 0.3F) {
                                var1++;
                            }

                            var2++;
                        }
                    }
                }
            }
        }

        return var1;
    }

    public void updateDimensions(boolean var1) {
        this.setDimensions(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void setSize(float var1, float var2) {
        boolean var3 = this.zombieWidth > 0.0F && this.zombieHeight > 0.0F;
        this.zombieWidth = var1;
        this.zombieHeight = var2;
        if (!var3) {
            this.setDimensions(1.0F);
        }
    }

    protected final void setDimensions(float var1) {
        super.setSize(this.zombieWidth * var1, this.zombieHeight * var1);
    }

    @Override
    public double getRideHeight() {
        return this.isBaby() ? 0.0 : -0.35;
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        if (var1.getAttacker() instanceof CreeperEntity
            && !(this instanceof ZombiePigmanEntity)
            && ((CreeperEntity)var1.getAttacker()).isCharged()
            && ((CreeperEntity)var1.getAttacker()).shouldDropMobHead()) {
            ((CreeperEntity)var1.getAttacker()).addMobHeadDrop();
            this.dropItem(new ItemStack(Items.SKULL, 1, 2), 0.0F);
        }
    }
}


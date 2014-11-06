package net.minecraft.entity.mob;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.class_1718;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class ZombieEntity extends HostileEntity {
    protected static final EntityAttribute REINFORCEMENTS_ATTRIBUTE = new ClampedEntityAttribute(null, "zombie.spawnReinforcements", 0.0, 0.0, 1.0)
        .setName("Spawn Reinforcements Chance");
    private static final UUID BABY_SPEED_ID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
    private static final AttributeModifier BABY_SPEED_BOOST_MODIFIER = new AttributeModifier(BABY_SPEED_ID, "Baby speed boost", 0.5, 1);
    private final BreakDoorGoal breakDoorsGoal = new BreakDoorGoal(this);
    private int ticksUntilConversion;
    private boolean canBreakDoors = false;
    private float boundWidth = -1.0F;
    private float boundHeight;

    public ZombieEntity(World var1) {
        super(var1);
        ((MobNavigation)this.getNavigation()).setCanPathThroughDoors(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(2, new MeleeAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goals.add(5, new GoToWalkTargetGoal(this, 1.0));
        this.goals.add(7, new WanderAroundGoal(this, 1.0));
        this.goals.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.initCustomGoals();
        this.setBounds(0.6F, 1.95F);
    }

    protected void initCustomGoals() {
        this.goals.add(4, new MeleeAttackGoal(this, VillagerEntity.class, 1.0, true));
        this.goals.add(4, new MeleeAttackGoal(this, IronGolemEntity.class, 1.0, true));
        this.goals.add(6, new MoveThroughVillageGoal(this, 1.0, false));
        this.attackGoals.add(1, new RevengeGoal(this, true, ZombiePigmanEntity.class));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, VillagerEntity.class, false));
        this.attackGoals.add(2, new FollowTargetGoal(this, IronGolemEntity.class, true));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(35.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.23F);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(3.0);
        this.getAttributeContainer().register(REINFORCEMENTS_ATTRIBUTE).setBaseValue(this.random.nextDouble() * 0.1F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.getDataTracker().track(12, (byte)0);
        this.getDataTracker().track(13, (byte)0);
        this.getDataTracker().track(14, (byte)0);
    }

    @Override
    public int getArmorProtectionValue() {
        int var1 = super.getArmorProtectionValue() + 2;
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
                this.goals.add(1, this.breakDoorsGoal);
            } else {
                this.goals.method_4497(this.breakDoorsGoal);
            }
        }
    }

    @Override
    public boolean isBaby() {
        return this.getDataTracker().getByte(12) == 1;
    }

    @Override
    protected int getXpToDrop(PlayerEntity var1) {
        if (this.isBaby()) {
            this.experiencePoints = (int)(this.experiencePoints * 2.5F);
        }

        return super.getXpToDrop(var1);
    }

    public void setBaby(boolean var1) {
        this.getDataTracker().setProperty(12, (byte)(var1 ? 1 : 0));
        if (this.world != null && !this.world.isClient) {
            EntityAttributeInstance var2 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            var2.method_6193(BABY_SPEED_BOOST_MODIFIER);
            if (var1) {
                var2.addModifier(BABY_SPEED_BOOST_MODIFIER);
            }
        }

        this.changeType(var1);
    }

    public boolean isVillager() {
        return this.getDataTracker().getByte(13) == 1;
    }

    public void setVillager(boolean var1) {
        this.getDataTracker().setProperty(13, (byte)(var1 ? 1 : 0));
    }

    @Override
    public void tickMovement() {
        if (this.world.isDay() && !this.world.isClient && !this.isBaby()) {
            float var1 = this.getBrightnessAtEyes(1.0F);
            BlockPos var2 = new BlockPos(this.x, Math.round(this.y), this.z);
            if (var1 > 0.5F && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.world.hasDirectSunlight(var2)) {
                boolean var3 = true;
                ItemStack var4 = this.getMainSlot(4);
                if (var4 != null) {
                    if (var4.isDamageable()) {
                        var4.setDamage(var4.getDamage() + this.random.nextInt(2));
                        if (var4.getDamage() >= var4.getMaxDamage()) {
                            this.method_6111(var4);
                            this.setArmorSlot(4, null);
                        }
                    }

                    var3 = false;
                }

                if (var3) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.hasVehicle() && this.getTarget() != null && this.vehicle instanceof ChickenEntity) {
            ((MobEntity)this.vehicle).getNavigation().startMovingAlong(this.getNavigation().getCurrentPath(), 1.5);
        }

        super.tickMovement();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (super.damage(var1, var2)) {
            LivingEntity var3 = this.getTarget();
            if (var3 == null && var1.getAttacker() instanceof LivingEntity) {
                var3 = (LivingEntity)var1.getAttacker();
            }

            if (var3 != null
                && this.world.getGlobalDifficulty() == Difficulty.HARD
                && this.random.nextFloat() < this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).getValue()) {
                int var4 = MathHelper.floor(this.x);
                int var5 = MathHelper.floor(this.y);
                int var6 = MathHelper.floor(this.z);
                ZombieEntity var7 = new ZombieEntity(this.world);

                for (int var8 = 0; var8 < 50; var8++) {
                    int var9 = var4 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int var10 = var5 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int var11 = var6 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    if (World.isOpaque(this.world, new BlockPos(var9, var10 - 1, var11))
                        && this.world.getLightLevelWithNeighbours(new BlockPos(var9, var10, var11)) < 10) {
                        var7.updatePosition(var9, var10, var11);
                        if (!this.world.isPlayerInRange(var9, var10, var11, 7.0)
                            && this.world.hasEntityIn(var7.getBoundingBox(), var7)
                            && this.world.doesBoxCollide(var7, var7.getBoundingBox()).isEmpty()
                            && !this.world.containsFluid(var7.getBoundingBox())) {
                            this.world.spawnEntity(var7);
                            var7.setTarget(var3);
                            var7.initialize(this.world.getLocalDifficulty(new BlockPos(var7)), null);
                            this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE)
                                .addModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.05F, 0));
                            var7.initializeAttribute(REINFORCEMENTS_ATTRIBUTE)
                                .addModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05F, 0));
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
        if (!this.world.isClient && this.getConversionType()) {
            int var1 = this.method_4564();
            this.ticksUntilConversion -= var1;
            if (this.ticksUntilConversion <= 0) {
                this.convertInWater();
            }
        }

        super.tick();
    }

    @Override
    public boolean tryAttack(Entity var1) {
        boolean var2 = super.tryAttack(var1);
        if (var2) {
            int var3 = this.world.getGlobalDifficulty().getId();
            if (this.getStackInHand() == null && this.isOnFire() && this.random.nextFloat() < var3 * 0.3F) {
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
    protected Item getDefaultDrop() {
        return Items.ROTTEN_FLESH;
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.UNDEAD;
    }

    @Override
    protected void method_4473() {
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
    protected void initEquipment(LocalDifficulty var1) {
        super.initEquipment(var1);
        if (this.random.nextFloat() < (this.world.getGlobalDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int var2 = this.random.nextInt(3);
            if (var2 == 0) {
                this.setArmorSlot(0, new ItemStack(Items.IRON_SWORD));
            } else {
                this.setArmorSlot(0, new ItemStack(Items.IRON_SHOVEL));
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.isBaby()) {
            var1.putBoolean("IsBaby", true);
        }

        if (this.isVillager()) {
            var1.putBoolean("IsVillager", true);
        }

        var1.putInt("ConversionTime", this.getConversionType() ? this.ticksUntilConversion : -1);
        var1.putBoolean("CanBreakDoors", this.canBreakDoors());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.getBoolean("IsBaby")) {
            this.setBaby(true);
        }

        if (var1.getBoolean("IsVillager")) {
            this.setVillager(true);
        }

        if (var1.contains("ConversionTime", 99) && var1.getInt("ConversionTime") > -1) {
            this.setConversionTime(var1.getInt("ConversionTime"));
        }

        this.setCanBreakDoors(var1.getBoolean("CanBreakDoors"));
    }

    @Override
    public void onKilledOther(LivingEntity var1) {
        super.onKilledOther(var1);
        if ((this.world.getGlobalDifficulty() == Difficulty.NORMAL || this.world.getGlobalDifficulty() == Difficulty.HARD) && var1 instanceof VillagerEntity) {
            if (this.world.getGlobalDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return;
            }

            MobEntity var2 = (MobEntity)var1;
            ZombieEntity var3 = new ZombieEntity(this.world);
            var3.copyPosition(var1);
            this.world.removeEntity(var1);
            var3.initialize(this.world.getLocalDifficulty(new BlockPos(var3)), null);
            var3.setVillager(true);
            if (var1.isBaby()) {
                var3.setBaby(true);
            }

            var3.setAiDisabled(var2.hasNoAi());
            if (var2.hasCustomName()) {
                var3.setCustomName(var2.getCustomName());
                var3.setCustomNameVisible(var2.isCustomNameVisible());
            }

            this.world.spawnEntity(var3);
            this.world.syncWorldEvent(null, 1016, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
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
    protected boolean canPickupItem(ItemStack var1) {
        return var1.getItem() == Items.EGG && this.isBaby() && this.hasVehicle() ? false : super.canPickupItem(var1);
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        float var3 = var1.getClampedLocalDifficulty();
        this.setCanPickUpLoot(this.random.nextFloat() < 0.55F * var3);
        if (var2 == null) {
            var2 = new class_1718(this, this.world.random.nextFloat() < 0.05F, this.world.random.nextFloat() < 0.05F, null);
        }

        if (var2 instanceof class_1718) {
            class_1718 var4 = (class_1718)var2;
            if (var4.field_6929) {
                this.setVillager(true);
            }

            if (var4.field_6928) {
                this.setBaby(true);
                if (this.world.random.nextFloat() < 0.05) {
                    List var5 = this.world.getEntitiesInBox(ChickenEntity.class, this.getBoundingBox().expand(5.0, 3.0, 5.0), EntityPredicate.NOT_MOUNTED);
                    if (!var5.isEmpty()) {
                        ChickenEntity var6 = (ChickenEntity)var5.get(0);
                        var6.setHasJockey(true);
                        this.startRiding(var6);
                    }
                } else if (this.world.random.nextFloat() < 0.05) {
                    ChickenEntity var10 = new ChickenEntity(this.world);
                    var10.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    var10.initialize(var1, null);
                    var10.setHasJockey(true);
                    this.world.spawnEntity(var10);
                    this.startRiding(var10);
                }
            }
        }

        this.setCanBreakDoors(this.random.nextFloat() < var3 * 0.1F);
        this.initEquipment(var1);
        this.updateEnchantments(var1);
        if (this.getMainSlot(4) == null) {
            Calendar var8 = this.world.getCalenderInstance();
            if (var8.get(2) + 1 == 10 && var8.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setArmorSlot(4, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.PUMPKIN));
                this.armorDropChances[4] = 0.0F;
            }
        }

        this.initializeAttribute(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE)
            .addModifier(new AttributeModifier("Random spawn bonus", this.random.nextDouble() * 0.05F, 0));
        double var9 = this.random.nextDouble() * 1.5 * var3;
        if (var9 > 1.0) {
            this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).addModifier(new AttributeModifier("Random zombie-spawn bonus", var9, 2));
        }

        if (this.random.nextFloat() < var3 * 0.05F) {
            this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 0.25 + 0.5, 0));
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 3.0 + 1.0, 2));
            this.setCanBreakDoors(true);
        }

        return var2;
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.GOLDEN_APPLE && var2.getData() == 0 && this.isVillager() && this.hasStatusEffect(StatusEffect.WEAKNESS)) {
            if (!var1.abilities.creativeMode) {
                var2.count--;
            }

            if (var2.count <= 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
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
        this.getDataTracker().setProperty(14, (byte)1);
        this.method_6149(StatusEffect.WEAKNESS.id);
        this.addStatusEffect(new StatusEffectInstance(StatusEffect.STRENGTH.id, var1, Math.min(this.world.getGlobalDifficulty().getId() - 1, 0)));
        this.world.sendEntityStatus(this, (byte)16);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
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
            super.handleStatus(var1);
        }
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return !this.getConversionType();
    }

    public boolean getConversionType() {
        return this.getDataTracker().getByte(14) == 1;
    }

    protected void convertInWater() {
        VillagerEntity var1 = new VillagerEntity(this.world);
        var1.copyPosition(this);
        var1.initialize(this.world.getLocalDifficulty(new BlockPos(var1)), null);
        var1.method_4567();
        if (this.isBaby()) {
            var1.setAge(-24000);
        }

        this.world.removeEntity(this);
        var1.setAiDisabled(this.hasNoAi());
        if (this.hasCustomName()) {
            var1.setCustomName(this.getCustomName());
            var1.setCustomNameVisible(this.isCustomNameVisible());
        }

        this.world.spawnEntity(var1);
        var1.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 200, 0));
        this.world.syncWorldEvent(null, 1017, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
    }

    protected int method_4564() {
        int var1 = 1;
        if (this.random.nextFloat() < 0.01F) {
            int var2 = 0;
            class_2553 var3 = new class_2553();

            for (int var4 = (int)this.x - 4; var4 < (int)this.x + 4 && var2 < 14; var4++) {
                for (int var5 = (int)this.y - 4; var5 < (int)this.y + 4 && var2 < 14; var5++) {
                    for (int var6 = (int)this.z - 4; var6 < (int)this.z + 4 && var2 < 14; var6++) {
                        Block var7 = this.world.getBlockState(var3.method_10512(var4, var5, var6)).getBlock();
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

    public void changeType(boolean var1) {
        this.increaseBounds(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void setBounds(float var1, float var2) {
        boolean var3 = this.boundWidth > 0.0F && this.boundHeight > 0.0F;
        this.boundWidth = var1;
        this.boundHeight = var2;
        if (!var3) {
            this.increaseBounds(1.0F);
        }
    }

    protected final void increaseBounds(float var1) {
        super.setBounds(this.boundWidth * var1, this.boundHeight * var1);
    }

    @Override
    public double getHeightOffset() {
        return this.isBaby() ? 0.0 : -0.35;
    }

    @Override
    public void onKilled(DamageSource var1) {
        super.onKilled(var1);
        if (var1.getAttacker() instanceof CreeperEntity
            && !(this instanceof ZombiePigmanEntity)
            && ((CreeperEntity)var1.getAttacker()).method_3074()
            && ((CreeperEntity)var1.getAttacker()).shouldDropHead()) {
            ((CreeperEntity)var1.getAttacker()).onHeadDropped();
            this.dropItem(new ItemStack(Items.SKULL, 1, 2), 0.0F);
        }
    }
}


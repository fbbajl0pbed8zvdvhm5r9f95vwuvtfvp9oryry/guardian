package net.minecraft.entity.mob;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class ZombieEntity extends HostileEntity {
    protected static final EntityAttribute REINFORCEMENTS_ATTRIBUTE = new ClampedEntityAttribute("zombie.spawnReinforcements", 0.0, 0.0, 1.0)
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
        this.getNavigation().method_2782(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(2, new MeleeAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goals.add(4, new MeleeAttackGoal(this, VillagerEntity.class, 1.0, true));
        this.goals.add(5, new GoToWalkTargetGoal(this, 1.0));
        this.goals.add(6, new MoveThroughVillageGoal(this, 1.0, false));
        this.goals.add(7, new WanderAroundGoal(this, 1.0));
        this.goals.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 0, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, VillagerEntity.class, 0, false));
        this.setBounds(0.6F, 1.8F);
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(40.0);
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

    @Override
    protected boolean method_2608() {
        return true;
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
            if (var1 > 0.5F
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))) {
                boolean var2 = true;
                ItemStack var3 = this.getMainSlot(4);
                if (var3 != null) {
                    if (var3.isDamageable()) {
                        var3.setDamage(var3.getDamage() + this.random.nextInt(2));
                        if (var3.getDamage() >= var3.getMaxDamage()) {
                            this.method_6111(var3);
                            this.setArmorSlot(4, null);
                        }
                    }

                    var2 = false;
                }

                if (var2) {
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
        if (!super.damage(var1, var2)) {
            return false;
        }

        LivingEntity var3 = this.getTarget();
        if (var3 == null && this.method_2691() instanceof LivingEntity) {
            var3 = (LivingEntity)this.method_2691();
        }

        if (var3 == null && var1.getAttacker() instanceof LivingEntity) {
            var3 = (LivingEntity)var1.getAttacker();
        }

        if (var3 != null && this.world.difficulty == Difficulty.HARD && this.random.nextFloat() < this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).getValue()
            )
         {
            int var4 = MathHelper.floor(this.x);
            int var5 = MathHelper.floor(this.y);
            int var6 = MathHelper.floor(this.z);
            ZombieEntity var7 = new ZombieEntity(this.world);

            for (int var8 = 0; var8 < 50; var8++) {
                int var9 = var4 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                int var10 = var5 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                int var11 = var6 + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                if (World.canBuildOnTopOfBlock(this.world, var9, var10 - 1, var11) && this.world.method_3720(var9, var10, var11) < 10) {
                    var7.updatePosition(var9, var10, var11);
                    if (this.world.hasEntityIn(var7.boundingBox)
                        && this.world.doesBoxCollide(var7, var7.boundingBox).isEmpty()
                        && !this.world.containsFluid(var7.boundingBox)) {
                        this.world.spawnEntity(var7);
                        var7.setTarget(var3);
                        var7.method_6156(null);
                        this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.05F, 0));
                        var7.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05F, 0));
                        break;
                    }
                }
            }
        }

        return true;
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
            int var3 = this.world.difficulty.getId();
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
    protected void method_2494(int var1, int var2, int var3, Block var4) {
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
    protected void method_2672(int var1) {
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
    protected void method_4473() {
        super.method_4473();
        if (this.random.nextFloat() < (this.world.difficulty == Difficulty.HARD ? 0.05F : 0.01F)) {
            int var1 = this.random.nextInt(3);
            if (var1 == 0) {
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
        if ((this.world.difficulty == Difficulty.NORMAL || this.world.difficulty == Difficulty.HARD) && var1 instanceof VillagerEntity) {
            if (this.world.difficulty != Difficulty.HARD && this.random.nextBoolean()) {
                return;
            }

            ZombieEntity var2 = new ZombieEntity(this.world);
            var2.copyPosition(var1);
            this.world.removeEntity(var1);
            var2.method_6156(null);
            var2.setVillager(true);
            if (var1.isBaby()) {
                var2.setBaby(true);
            }

            this.world.spawnEntity(var2);
            this.world.dispatchEvent(null, 1016, (int)this.x, (int)this.y, (int)this.z, 0);
        }
    }

    @Override
    public EntityData method_6156(EntityData var1) {
        var1 = super.method_6156(var1);
        float var2 = this.world.getLocalDifficulty(this.x, this.y, this.z);
        this.setCanPickUpLoot(this.random.nextFloat() < 0.55F * var2);
        if (var1 == null) {
            var1 = new class_1718(this, this.world.random.nextFloat() < 0.05F, this.world.random.nextFloat() < 0.05F, null);
        }

        if (var1 instanceof class_1718) {
            class_1718 var3 = (class_1718)var1;
            if (var3.field_6929) {
                this.setVillager(true);
            }

            if (var3.field_6928) {
                this.setBaby(true);
                if (this.world.random.nextFloat() < 0.05) {
                    List var4 = this.world.getEntitiesInBox(ChickenEntity.class, this.boundingBox.expand(5.0, 3.0, 5.0), EntityPredicate.field_9084);
                    if (!var4.isEmpty()) {
                        ChickenEntity var5 = (ChickenEntity)var4.get(0);
                        var5.setHasJockey(true);
                        this.startRiding(var5);
                    }
                } else if (this.world.random.nextFloat() < 0.05) {
                    ChickenEntity var9 = new ChickenEntity(this.world);
                    var9.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    var9.method_6156(null);
                    var9.setHasJockey(true);
                    this.world.spawnEntity(var9);
                    this.startRiding(var9);
                }
            }
        }

        this.setCanBreakDoors(this.random.nextFloat() < var2 * 0.1F);
        this.method_4473();
        this.method_4474();
        if (this.getMainSlot(4) == null) {
            Calendar var7 = this.world.getCalenderInstance();
            if (var7.get(2) + 1 == 10 && var7.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setArmorSlot(4, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.PUMPKIN));
                this.armorDropChances[4] = 0.0F;
            }
        }

        this.initializeAttribute(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE)
            .addModifier(new AttributeModifier("Random spawn bonus", this.random.nextDouble() * 0.05F, 0));
        double var8 = this.random.nextDouble() * 1.5 * this.world.getLocalDifficulty(this.x, this.y, this.z);
        if (var8 > 1.0) {
            this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).addModifier(new AttributeModifier("Random zombie-spawn bonus", var8, 2));
        }

        if (this.random.nextFloat() < var2 * 0.05F) {
            this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 0.25 + 0.5, 0));
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 3.0 + 1.0, 2));
            this.setCanBreakDoors(true);
        }

        return var1;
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
        this.addStatusEffect(new StatusEffectInstance(StatusEffect.STRENGTH.id, var1, Math.min(this.world.difficulty.getId() - 1, 0)));
        this.world.sendEntityStatus(this, (byte)16);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 16) {
            this.world
                .playSound(
                    this.x + 0.5, this.y + 0.5, this.z + 0.5, "mob.zombie.remedy", 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F, false
                );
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
        var1.method_6156(null);
        var1.method_4567();
        if (this.isBaby()) {
            var1.setAge(-24000);
        }

        this.world.removeEntity(this);
        this.world.spawnEntity(var1);
        var1.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 200, 0));
        this.world.dispatchEvent(null, 1017, (int)this.x, (int)this.y, (int)this.z, 0);
    }

    protected int method_4564() {
        int var1 = 1;
        if (this.random.nextFloat() < 0.01F) {
            int var2 = 0;

            for (int var3 = (int)this.x - 4; var3 < (int)this.x + 4 && var2 < 14; var3++) {
                for (int var4 = (int)this.y - 4; var4 < (int)this.y + 4 && var2 < 14; var4++) {
                    for (int var5 = (int)this.z - 4; var5 < (int)this.z + 4 && var2 < 14; var5++) {
                        Block var6 = this.world.getBlock(var3, var4, var5);
                        if (var6 == Blocks.IRON_BARS || var6 == Blocks.BED) {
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
}


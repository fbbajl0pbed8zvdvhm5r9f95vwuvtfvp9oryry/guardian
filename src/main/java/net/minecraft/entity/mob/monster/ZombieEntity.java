package net.minecraft.entity.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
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
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.entity.mob.passive.VillagerEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ZombieEntity extends MonsterEntity {
    private int ticksUntilConversion = 0;

    public ZombieEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.walkSpeed = 0.23F;
        this.getPathNavigation().setCanOpenDoors(true);
        this.goals.addGoal(0, new SwimGoal(this));
        this.goals.addGoal(1, new BreakDoorGoal(this));
        this.goals.addGoal(2, new MeleeAttackGoal(this, PlayerEntity.class, this.walkSpeed, false));
        this.goals.addGoal(3, new MeleeAttackGoal(this, VillagerEntity.class, this.walkSpeed, true));
        this.goals.addGoal(4, new WanderThroughVillageGoal(this, this.walkSpeed));
        this.goals.addGoal(5, new WanderThroughVillageAtNightGoal(this, this.walkSpeed, false));
        this.goals.addGoal(6, new WanderAroundGoal(this, this.walkSpeed));
        this.goals.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.addGoal(7, new LookAroundGoal(this));
        this.targetGoals.addGoal(1, new RevengeGoal(this, false));
        this.targetGoals.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        this.targetGoals.addGoal(2, new ActiveTargetGoal(this, VillagerEntity.class, 16.0F, 0, false));
    }

    @Override
    public float getSpeedModifier() {
        return super.getSpeedModifier() * (this.isBaby() ? 1.5F : 1.0F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(12, (byte)0);
        this.getSyncedData().register(13, (byte)0);
        this.getSyncedData().register(14, (byte)0);
    }

    @Override
    public int getMaxHealth() {
        return 20;
    }

    @Override
    public int getArmorProtection() {
        int var1 = super.getArmorProtection() + 2;
        if (var1 > 20) {
            var1 = 20;
        }

        return var1;
    }

    @Override
    protected boolean aiEnabled() {
        return true;
    }

    @Override
    public boolean isBaby() {
        return this.getSyncedData().getByte(12) == 1;
    }

    public void setBaby(boolean var1) {
        this.getSyncedData().update(12, (byte)1);
    }

    public boolean isVillager() {
        return this.getSyncedData().getByte(13) == 1;
    }

    public void setType(boolean var1) {
        this.getSyncedData().update(13, (byte)(var1 ? 1 : 0));
    }

    @Override
    public void mobTick() {
        super.mobTick();
    }

    @Override
    public void tick() {
        if (!this.world.isMultiplayer && this.isConverting()) {
            int var1 = 1;
            if (this.random.nextFloat() < 0.01F) {
                int var2 = 0;

                for (int var3 = (int)this.x - 4; var3 < (int)this.x + 4 && var2 < 14; var3++) {
                    for (int var4 = (int)this.y - 4; var4 < (int)this.y + 4 && var2 < 14; var4++) {
                        for (int var5 = (int)this.z - 4; var5 < (int)this.z + 4 && var2 < 14; var5++) {
                            int var6 = this.world.getBlock(var3, var4, var5);
                            if (var6 == Block.IRON_BARS.id || var6 == Block.BED.id) {
                                if (this.random.nextFloat() < 0.3F) {
                                    var1++;
                                }

                                var2++;
                            }
                        }
                    }
                }
            }

            this.ticksUntilConversion -= var1;
            if (this.ticksUntilConversion <= 0) {
                VillagerEntity var7 = new VillagerEntity(this.world);
                var7.copyPositionAndRotationFrom(this);
                var7.setEntityVariety();
                if (this.isBaby()) {
                    var7.setBreedingAge(-24000);
                }

                this.world.removeEntity(this);
                this.world.addEntity(var7);
                var7.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 200, 0));
            }
        }

        super.tick();
    }

    @Override
    public int getAttackDamage(Entity var1) {
        ItemStack var2 = this.getDisplayItemInHand();
        int var3 = 4;
        if (var2 != null) {
            var3 += var2.getAttackDamage(this);
        }

        return var3;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.zombie";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombiehurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombiedeath";
    }

    @Override
    protected int getDropItem() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected void dropRareItem(int var1) {
        this.dropItem(Item.IRON_INGOT.id, 1);
    }

    @Override
    protected void addRandomEquipment() {
        super.addRandomEquipment();
        if (this.random.nextFloat() < (this.world.difficulty == 3 ? 0.05F : 0.01F)) {
            int var1 = this.random.nextInt(3);
            if (var1 == 0) {
                this.setEquipment(0, new ItemStack(Item.IRON_SWORD));
            } else {
                this.setEquipment(0, new ItemStack(Item.IRON_SHOVEL));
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

        if (var1.getInt("ConversionTime") > -1) {
            this.setConversionTime(var1.getInt("ConversionTime"));
        }
    }

    @Override
    public void onKill(MobEntity var1) {
        super.onKill(var1);
        if (this.world.difficulty >= 2 && var1 instanceof VillagerEntity) {
            if (this.world.difficulty == 2 && this.random.nextBoolean()) {
                return;
            }

            ZombieEntity var2 = new ZombieEntity(this.world);
            var2.copyPositionAndRotationFrom(var1);
            this.world.removeEntity(var1);
            var2.setEntityVariety();
            var2.setType(true);
            if (var1.isBaby()) {
                var2.setBaby(true);
            }

            this.world.addEntity(var2);
        }
    }

    @Override
    public void setEntityVariety() {
        if (this.world.random.nextFloat() < 0.1F) {
            this.setType(true);
        }

        this.addRandomEquipment();
        this.enchantWeaponsAndArmor();
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        ItemStack var2 = var1.getItemInHand();
        if (var2 != null && var2.getItem() == Item.GOLDEN_APPLE && var2.getMetadata() == 0 && this.isVillager() && this.hasStatusEffect(StatusEffect.WEAKNESS)) {
            if (!this.world.isMultiplayer) {
                this.setConversionTime(this.random.nextInt(2401) + 3600);
            }

            return true;
        } else {
            return false;
        }
    }

    private void setConversionTime(int var1) {
        this.ticksUntilConversion = var1;
        this.getSyncedData().update(14, (byte)1);
        this.removeStatusEffect(StatusEffect.WEAKNESS.id);
        this.addStatusEffect(new StatusEffectInstance(StatusEffect.STRENGTH.id, var1, Math.min(this.world.difficulty - 1, 0)));
    }

    public boolean isConverting() {
        return this.getSyncedData().getByte(14) == 1;
    }
}


package net.minecraft.entity.mob;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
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
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ZombieEntity extends HostileEntity {
    private int ticksUntilConversion = 0;

    public ZombieEntity(World var1) {
        super(var1);
        this.texture = "/mob/zombie.png";
        this.field_3352 = 0.23F;
        this.getNavigation().method_2782(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new BreakDoorGoal(this));
        this.goals.add(2, new MeleeAttackGoal(this, PlayerEntity.class, this.field_3352, false));
        this.goals.add(3, new MeleeAttackGoal(this, VillagerEntity.class, this.field_3352, true));
        this.goals.add(4, new GoToWalkTargetGoal(this, this.field_3352));
        this.goals.add(5, new MoveThroughVillageGoal(this, this.field_3352, false));
        this.goals.add(6, new WanderAroundGoal(this, this.field_3352));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(7, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, 16.0F, 0, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, VillagerEntity.class, 16.0F, 0, false));
    }

    @Override
    protected int method_5389() {
        return 40;
    }

    @Override
    public float getSpeed() {
        return super.getSpeed() * (this.method_2662() ? 1.5F : 1.0F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.getDataTracker().track(12, (byte)0);
        this.getDataTracker().track(13, (byte)0);
        this.getDataTracker().track(14, (byte)0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.isVillager() ? "/mob/zombie_villager.png" : "/mob/zombie.png";
    }

    @Override
    public int method_2599() {
        return 20;
    }

    @Override
    public int method_2601() {
        int var1 = super.method_2601() + 2;
        if (var1 > 20) {
            var1 = 20;
        }

        return var1;
    }

    @Override
    protected boolean method_2608() {
        return true;
    }

    @Override
    public boolean method_2662() {
        return this.getDataTracker().getByte(12) == 1;
    }

    public void setBaby(boolean var1) {
        this.getDataTracker().setProperty(12, (byte)1);
    }

    public boolean isVillager() {
        return this.getDataTracker().getByte(13) == 1;
    }

    public void setVillager(boolean var1) {
        this.getDataTracker().setProperty(13, (byte)(var1 ? 1 : 0));
    }

    @Override
    public void method_2651() {
        if (this.world.isDay() && !this.world.isClient && !this.method_2662()) {
            float var1 = this.getBrightnessAtEyes(1.0F);
            if (var1 > 0.5F
                && this.random.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F
                && this.world.isAboveHighestBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))) {
                boolean var2 = true;
                ItemStack var3 = this.method_4484(4);
                if (var3 != null) {
                    if (var3.isDamageable()) {
                        var3.setDamage(var3.getDamage() + this.random.nextInt(2));
                        if (var3.getDamage() >= var3.getMaxDamage()) {
                            this.method_2586(var3);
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

        super.method_2651();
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
    public boolean method_2671(Entity var1) {
        boolean var2 = super.method_2671(var1);
        if (var2 && this.method_2640() == null && this.isOnFire() && this.random.nextFloat() < this.world.difficulty * 0.3F) {
            var1.setOnFireFor(2 * this.world.difficulty);
        }

        return var2;
    }

    @Override
    public int method_4551(Entity var1) {
        ItemStack var2 = this.method_2640();
        float var3 = (float)(this.method_2599() - this.method_2600()) / this.method_2599();
        int var4 = 3 + MathHelper.floor(var3 * 4.0F);
        if (var2 != null) {
            var4 += var2.method_3410(this);
        }

        return var4;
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
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    public EntityGroup getEntityGroup() {
        return EntityGroup.UNDEAD;
    }

    @Override
    protected void dropRandomItem(int var1) {
        switch (this.random.nextInt(3)) {
            case 0:
                this.method_2526(Item.IRON_INGOT.id, 1);
                break;
            case 1:
                this.method_2526(Item.CARROTS.id, 1);
                break;
            case 2:
                this.method_2526(Item.POTATO.id, 1);
        }
    }

    @Override
    protected void method_4473() {
        super.method_4473();
        if (this.random.nextFloat() < (this.world.difficulty == 3 ? 0.05F : 0.01F)) {
            int var1 = this.random.nextInt(3);
            if (var1 == 0) {
                this.setArmorSlot(0, new ItemStack(Item.IRON_SWORD));
            } else {
                this.setArmorSlot(0, new ItemStack(Item.IRON_SHOVEL));
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.method_2662()) {
            var1.putBoolean("IsBaby", true);
        }

        if (this.isVillager()) {
            var1.putBoolean("IsVillager", true);
        }

        var1.putInt("ConversionTime", this.getConversionType() ? this.ticksUntilConversion : -1);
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

        if (var1.contains("ConversionTime") && var1.getInt("ConversionTime") > -1) {
            this.setConversionTime(var1.getInt("ConversionTime"));
        }
    }

    @Override
    public void method_2501(MobEntity var1) {
        super.method_2501(var1);
        if (this.world.difficulty >= 2 && var1 instanceof VillagerEntity) {
            if (this.world.difficulty == 2 && this.random.nextBoolean()) {
                return;
            }

            ZombieEntity var2 = new ZombieEntity(this.world);
            var2.copyPosition(var1);
            this.world.removeEntity(var1);
            var2.method_4475();
            var2.setVillager(true);
            if (var1.method_2662()) {
                var2.setBaby(true);
            }

            this.world.spawnEntity(var2);
            this.world.dispatchEvent(null, 1016, (int)this.x, (int)this.y, (int)this.z, 0);
        }
    }

    @Override
    public void method_4475() {
        this.setCanPickUpLoot(this.random.nextFloat() < field_5334[this.world.difficulty]);
        if (this.world.random.nextFloat() < 0.05F) {
            this.setVillager(true);
        }

        this.method_4473();
        this.method_4474();
        if (this.method_4484(4) == null) {
            Calendar var1 = this.world.getCalenderInstance();
            if (var1.get(2) + 1 == 10 && var1.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setArmorSlot(4, new ItemStack(this.random.nextFloat() < 0.1F ? Block.JACK_O_LANTERN : Block.PUMPKIN));
                this.armorDropChances[4] = 0.0F;
            }
        }
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.getMainHandStack();
        if (var2 != null && var2.getItem() == Item.GOLDEN_APPLE && var2.getData() == 0 && this.isVillager() && this.hasStatusEffect(StatusEffect.WEAKNESS)) {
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
        this.method_4482(StatusEffect.WEAKNESS.id);
        this.method_2654(new StatusEffectInstance(StatusEffect.STRENGTH.id, var1, Math.min(this.world.difficulty - 1, 0)));
        this.world.sendEntityStatus(this, (byte)16);
    }

    public boolean getConversionType() {
        return this.getDataTracker().getByte(14) == 1;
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

    protected void convertInWater() {
        VillagerEntity var1 = new VillagerEntity(this.world);
        var1.copyPosition(this);
        var1.method_4475();
        var1.method_4567();
        if (this.method_2662()) {
            var1.setAge(-24000);
        }

        this.world.removeEntity(this);
        this.world.spawnEntity(var1);
        var1.method_2654(new StatusEffectInstance(StatusEffect.NAUSEA.id, 200, 0));
        this.world.dispatchEvent(null, 1017, (int)this.x, (int)this.y, (int)this.z, 0);
    }

    protected int method_4564() {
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

        return var1;
    }
}


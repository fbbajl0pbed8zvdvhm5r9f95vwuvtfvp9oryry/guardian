package net.minecraft.entity.living.mob.monster;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.05, 0)
        .setSerialized(false);
    private int angerValue;
    private int angerSoundDelay;
    private UUID attackerUuid;

    public ZombiePigmanEntity(World var1) {
        super(var1);
        this.immuneToFire = true;
    }

    @Override
    public void setAttacker(LivingEntity var1) {
        super.setAttacker(var1);
        if (var1 != null) {
            this.attackerUuid = var1.getUuid();
        }
    }

    @Override
    protected void initMoveGoals() {
        this.targetSelector.addGoal(1, new ZombiePigmanEntity__RevengeGoal(this));
        this.targetSelector.addGoal(2, new ZombiePigmanEntity__TargetPlayerGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(REINFORCEMENTS_ATTRIBUTE).setBase(0.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(5.0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void mobAiTick() {
        EntityAttributeInstance var1 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (this.isAngry()) {
            if (!this.isBaby() && !var1.hasModifier(ATTACKING_SPEED_BOOST)) {
                var1.addModifier(ATTACKING_SPEED_BOOST);
            }

            this.angerValue--;
        } else if (var1.hasModifier(ATTACKING_SPEED_BOOST)) {
            var1.removeModifier(ATTACKING_SPEED_BOOST);
        }

        if (this.angerSoundDelay > 0 && --this.angerSoundDelay == 0) {
            this.playSound("mob.zombiepig.zpigangry", this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        if (this.angerValue > 0 && this.attackerUuid != null && this.getAttacker() == null) {
            PlayerEntity var2 = this.world.getPlayer(this.attackerUuid);
            this.setAttacker(var2);
            this.attackingPlayer = var2;
            this.playerHitTimer = this.getLastAttackedTime();
        }

        super.mobAiTick();
    }

    @Override
    public boolean canSpawn() {
        return this.world.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean isUnobstructed() {
        return this.world.isUnobstructed(this.getShape(), this)
            && this.world.getCollisions(this, this.getShape()).isEmpty()
            && !this.world.containsLiquid(this.getShape());
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putShort("Anger", (short)this.angerValue);
        if (this.attackerUuid != null) {
            var1.putString("HurtBy", this.attackerUuid.toString());
        } else {
            var1.putString("HurtBy", "");
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.angerValue = var1.getShort("Anger");
        String var2 = var1.getString("HurtBy");
        if (var2.length() > 0) {
            this.attackerUuid = UUID.fromString(var2);
            PlayerEntity var3 = this.world.getPlayer(this.attackerUuid);
            this.setAttacker(var3);
            if (var3 != null) {
                this.attackingPlayer = var3;
                this.playerHitTimer = this.getLastAttackedTime();
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof PlayerEntity) {
            this.getAngryTo(var3);
        }

        return super.takeDamage(var1, var2);
    }

    private void getAngryTo(Entity var1) {
        this.angerValue = 400 + this.random.nextInt(400);
        this.angerSoundDelay = this.random.nextInt(40);
        if (var1 instanceof LivingEntity) {
            this.setAttacker((LivingEntity)var1);
        }
    }

    public boolean isAngry() {
        return this.angerValue > 0;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.zombiepig.zpig";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombiepig.zpighurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombiepig.zpigdeath";
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(2 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.ROTTEN_FLESH, 1);
        }

        var3 = this.random.nextInt(2 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.dropItem(Items.GOLD_NUGGET, 1);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        return false;
    }

    @Override
    protected void dropRareItem() {
        this.dropItem(Items.GOLD_INGOT, 1);
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty var1) {
        this.setEquipment(0, new ItemStack(Items.GOLDEN_SWORD));
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        super.initialize(var1, var2);
        this.setType(false);
        return var2;
    }
}


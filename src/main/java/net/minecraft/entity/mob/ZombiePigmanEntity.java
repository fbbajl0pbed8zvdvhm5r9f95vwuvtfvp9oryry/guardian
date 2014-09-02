package net.minecraft.entity.mob;

import java.util.UUID;
import net.minecraft.class_2652;
import net.minecraft.class_2653;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_UUID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier field_6915 = new AttributeModifier(ATTACKING_SPEED_BOOST_UUID, "Attacking speed boost", 0.05, 0)
        .setSerialized(false);
    private int anger;
    private int angrySoundDelay;
    private UUID angerTarget;

    public ZombiePigmanEntity(World var1) {
        super(var1);
        this.isFireImmune = true;
    }

    @Override
    public void setAttacker(LivingEntity var1) {
        super.setAttacker(var1);
        if (var1 != null) {
            this.angerTarget = var1.getUuid();
        }
    }

    @Override
    protected void initCustomGoals() {
        this.attackGoals.add(1, new class_2653(this));
        this.attackGoals.add(2, new class_2652(this));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).setBaseValue(0.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.23F);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(5.0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void creatureTick() {
        EntityAttributeInstance var1 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (this.isAngry()) {
            if (!this.isBaby() && !var1.hasModifier(field_6915)) {
                var1.addModifier(field_6915);
            }

            this.anger--;
        } else if (var1.hasModifier(field_6915)) {
            var1.method_6193(field_6915);
        }

        if (this.angrySoundDelay > 0 && --this.angrySoundDelay == 0) {
            this.playSound("mob.zombiepig.zpigangry", this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        if (this.anger > 0 && this.angerTarget != null && this.getAttacker() == null) {
            PlayerEntity var2 = this.world.getPlayerByUuid(this.angerTarget);
            this.setAttacker(var2);
            this.attackingPlayer = var2;
            this.playerHitTimer = this.getLastHurtTimestamp();
        }

        super.creatureTick();
    }

    @Override
    public boolean canSpawn() {
        return this.world.getGlobalDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean hasNoSpawnCollisions() {
        return this.world.hasEntityIn(this.getBoundingBox(), this)
            && this.world.doesBoxCollide(this, this.getBoundingBox()).isEmpty()
            && !this.world.containsFluid(this.getBoundingBox());
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putShort("Anger", (short)this.anger);
        if (this.angerTarget != null) {
            var1.putString("HurtBy", this.angerTarget.toString());
        } else {
            var1.putString("HurtBy", "");
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.anger = var1.getShort("Anger");
        String var2 = var1.getString("HurtBy");
        if (var2.length() > 0) {
            this.angerTarget = UUID.fromString(var2);
            PlayerEntity var3 = this.world.getPlayerByUuid(this.angerTarget);
            this.setAttacker(var3);
            if (var3 != null) {
                this.attackingPlayer = var3;
                this.playerHitTimer = this.getLastHurtTimestamp();
            }
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof PlayerEntity) {
            this.method_3088(var3);
        }

        return super.damage(var1, var2);
    }

    private void method_3088(Entity var1) {
        this.anger = 400 + this.random.nextInt(400);
        this.angrySoundDelay = this.random.nextInt(40);
        if (var1 instanceof LivingEntity) {
            this.setAttacker((LivingEntity)var1);
        }
    }

    public boolean isAngry() {
        return this.anger > 0;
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
    protected void dropLoot(boolean var1, int var2) {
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
    public boolean method_2537(PlayerEntity var1) {
        return false;
    }

    @Override
    protected void method_4473() {
        this.dropItem(Items.GOLD_INGOT, 1);
    }

    @Override
    protected void initEquipment(LocalDifficulty var1) {
        this.setArmorSlot(0, new ItemStack(Items.GOLDEN_SWORD));
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        super.initialize(var1, var2);
        this.setVillager(false);
        return var2;
    }
}


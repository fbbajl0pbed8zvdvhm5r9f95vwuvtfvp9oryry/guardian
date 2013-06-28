package net.minecraft.entity.mob;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_UUID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier field_6915 = new AttributeModifier(ATTACKING_SPEED_BOOST_UUID, "Attacking speed boost", 0.45, 0)
        .setSerialized(false);
    private int anger;
    private int angrySoundDelay;
    private Entity field_6916;

    public ZombiePigmanEntity(World var1) {
        super(var1);
        this.isFireImmune = true;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(REINFORCEMENTS_ATTRIBUTE).setBaseValue(0.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.5);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(5.0);
    }

    @Override
    protected boolean method_2608() {
        return false;
    }

    @Override
    public void tick() {
        if (this.field_6916 != this.field_3415 && !this.world.isClient) {
            EntityAttributeInstance var1 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            var1.method_6193(field_6915);
            if (this.field_3415 != null) {
                var1.addModifier(field_6915);
            }
        }

        this.field_6916 = this.field_3415;
        if (this.angrySoundDelay > 0 && --this.angrySoundDelay == 0) {
            this.playSound("mob.zombiepig.zpigangry", this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        super.tick();
    }

    @Override
    public boolean canSpawn() {
        return this.world.difficulty > 0
            && this.world.hasEntityIn(this.boundingBox)
            && this.world.doesBoxCollide(this, this.boundingBox).isEmpty()
            && !this.world.containsFluid(this.boundingBox);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putShort("Anger", (short)this.anger);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.anger = var1.getShort("Anger");
    }

    @Override
    protected Entity method_2689() {
        return this.anger == 0 ? null : super.method_2689();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof PlayerEntity) {
            List var4 = this.world.getEntitiesIn(this, this.boundingBox.expand(32.0, 32.0, 32.0));

            for (int var5 = 0; var5 < var4.size(); var5++) {
                Entity var6 = (Entity)var4.get(var5);
                if (var6 instanceof ZombiePigmanEntity) {
                    ZombiePigmanEntity var7 = (ZombiePigmanEntity)var6;
                    var7.method_3088(var3);
                }
            }

            this.method_3088(var3);
        }

        return super.damage(var1, var2);
    }

    private void method_3088(Entity var1) {
        this.field_3415 = var1;
        this.anger = 400 + this.random.nextInt(400);
        this.angrySoundDelay = this.random.nextInt(40);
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
            this.method_2526(Item.ROTTEN_FLESH.id, 1);
        }

        var3 = this.random.nextInt(2 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.method_2526(Item.GOLD_NUGGET.id, 1);
        }
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        return false;
    }

    @Override
    protected void method_2672(int var1) {
        this.method_2526(Item.GOLD_INGOT.id, 1);
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    protected void method_4473() {
        this.setArmorSlot(0, new ItemStack(Item.GOLD_SWORD));
    }

    @Override
    public EntityData method_6156(EntityData var1) {
        super.method_6156(var1);
        this.setVillager(false);
        return var1;
    }
}


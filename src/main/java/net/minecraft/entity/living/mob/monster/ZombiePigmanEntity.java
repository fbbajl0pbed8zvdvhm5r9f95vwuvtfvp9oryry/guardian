package net.minecraft.entity.living.mob.monster;

import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ZombiePigmanEntity extends ZombieEntity {
    private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
    private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.45, 0)
        .setSerialized(false);
    private int angerValue = 0;
    private int angerSoundDelay = 0;
    private Entity angerTarget = null;

    public ZombiePigmanEntity(World var1) {
        super(var1);
        this.texture = "mob/pigzombie.png";
        this.immuneToFire = true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(REINFORCEMENTS_ATTRIBUTE).setBase(0.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(5.0);
    }

    @Override
    protected boolean aiEnabled() {
        return false;
    }

    @Override
    public void tick() {
        if (this.angerTarget != this.walkTarget && !this.world.isMultiplayer) {
            EntityAttributeInstance var1 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            var1.removeModifier(ATTACKING_SPEED_BOOST);
            if (this.walkTarget != null) {
                var1.addModifier(ATTACKING_SPEED_BOOST);
            }
        }

        this.angerTarget = this.walkTarget;
        if (this.angerSoundDelay > 0 && --this.angerSoundDelay == 0) {
            this.playSound("mob.zombiepig.zpigangry", this.getSoundVolume() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        super.tick();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return this.texture;
    }

    @Override
    public boolean canSpawn() {
        return this.world.difficulty > 0
            && this.world.isUnobstructed(this.shape)
            && this.world.getCollisions(this, this.shape).isEmpty()
            && !this.world.containsLiquid(this.shape);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putShort("Anger", (short)this.angerValue);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.angerValue = var1.getShort("Anger");
    }

    @Override
    protected Entity findTarget() {
        return this.angerValue == 0 ? null : super.findTarget();
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof PlayerEntity) {
            List var4 = this.world.getEntities(this, this.shape.grown(32.0, 32.0, 32.0));

            for (int var5 = 0; var5 < var4.size(); var5++) {
                Entity var6 = (Entity)var4.get(var5);
                if (var6 instanceof ZombiePigmanEntity) {
                    ZombiePigmanEntity var7 = (ZombiePigmanEntity)var6;
                    var7.getAngryTo(var3);
                }
            }

            this.getAngryTo(var3);
        }

        return super.takeDamage(var1, var2);
    }

    private void getAngryTo(Entity var1) {
        this.walkTarget = var1;
        this.angerValue = 400 + this.random.nextInt(400);
        this.angerSoundDelay = this.random.nextInt(40);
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
            this.dropItem(Item.ROTTEN_FLESH.id, 1);
        }

        var3 = this.random.nextInt(2 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.dropItem(Item.GOLD_NUGGET.id, 1);
        }
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        return false;
    }

    @Override
    protected void dropRareItem(int var1) {
        this.dropItem(Item.GOLD_INGOT.id, 1);
    }

    @Override
    protected int getDropItem() {
        return Item.ROTTEN_FLESH.id;
    }

    @Override
    protected void addRandomEquipment() {
        this.setEquipment(0, new ItemStack(Item.GOLDEN_SWORD));
    }

    @Override
    public EntityData initialize(EntityData var1) {
        super.initialize(var1);
        this.setType(false);
        return var1;
    }
}


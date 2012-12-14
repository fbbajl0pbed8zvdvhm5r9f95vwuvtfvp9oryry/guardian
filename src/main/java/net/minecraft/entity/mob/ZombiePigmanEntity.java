package net.minecraft.entity.mob;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ZombiePigmanEntity extends ZombieEntity {
    private int anger = 0;
    private int angrySoundDelay = 0;

    public ZombiePigmanEntity(World var1) {
        super(var1);
        this.texture = "/mob/pigzombie.png";
        this.field_3352 = 0.5F;
        this.isFireImmune = true;
    }

    @Override
    protected boolean method_2608() {
        return false;
    }

    @Override
    public void tick() {
        this.field_3352 = this.field_3415 != null ? 0.95F : 0.5F;
        if (this.angrySoundDelay > 0 && --this.angrySoundDelay == 0) {
            this.playSound("mob.zombiepig.zpigangry", this.method_2602() * 2.0F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 1.8F);
        }

        super.tick();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        return "/mob/pigzombie.png";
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
    public boolean damage(DamageSource var1, int var2) {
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
    protected void method_2587(boolean var1, int var2) {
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
    protected void dropRandomItem(int var1) {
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
    public void method_4475() {
        super.method_4475();
        this.setVillager(false);
    }

    @Override
    public int method_4551(Entity var1) {
        ItemStack var2 = this.method_2640();
        int var3 = 5;
        if (var2 != null) {
            var3 += var2.method_3410(this);
        }

        return var3;
    }
}


package net.minecraft.entity.passive;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathAwareEntity {
    public PassiveEntity(World var1) {
        super(var1);
    }

    public abstract PassiveEntity breed(PassiveEntity entity);

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.id == Item.SPAWN_EGG.id && !this.world.isClient) {
            Class var3 = EntityType.getEntityById(var2.getData());
            if (var3 != null && var3.isAssignableFrom(this.getClass())) {
                PassiveEntity var4 = this.breed(this);
                if (var4 != null) {
                    var4.setAge(-24000);
                    var4.refreshPositionAndAngles(this.x, this.y, this.z, 0.0F, 0.0F);
                    this.world.spawnEntity(var4);
                    if (!var1.abilities.creativeMode) {
                        var2.count--;
                        if (var2.count <= 0) {
                            var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                        }
                    }
                }
            }
        }

        return super.method_2537(var1);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(12, new Integer(0));
    }

    public int age() {
        return this.dataTracker.getInt(12);
    }

    public void setAge(int var1) {
        this.dataTracker.setProperty(12, var1);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Age", this.age());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setAge(var1.getInt("Age"));
    }

    @Override
    public void method_2651() {
        super.method_2651();
        int var1 = this.age();
        if (var1 < 0) {
            this.setAge(++var1);
        } else if (var1 > 0) {
            this.setAge(--var1);
        }
    }

    @Override
    public boolean method_2662() {
        return this.age() < 0;
    }
}


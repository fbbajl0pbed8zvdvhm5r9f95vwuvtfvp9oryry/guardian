package net.minecraft.entity.passive;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathAwareEntity {
    private float field_6114 = -1.0F;
    private float field_6115;

    public PassiveEntity(World var1) {
        super(var1);
    }

    public abstract PassiveEntity breed(PassiveEntity entity);

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.SPAWN_EGG) {
            if (!this.world.isClient) {
                Class var3 = EntityType.getEntityById(var2.getData());
                if (var3 != null && var3.isAssignableFrom(this.getClass())) {
                    PassiveEntity var4 = this.breed(this);
                    if (var4 != null) {
                        var4.setAge(-24000);
                        var4.refreshPositionAndAngles(this.x, this.y, this.z, 0.0F, 0.0F);
                        this.world.spawnEntity(var4);
                        if (var2.hasCustomName()) {
                            var4.method_5397(var2.getCustomName());
                        }

                        if (!var1.abilities.creativeMode) {
                            var2.count--;
                            if (var2.count <= 0) {
                                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                            }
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
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(12, new Integer(0));
    }

    public int age() {
        return this.dataTracker.getInt(12);
    }

    public void method_6095(int var1) {
        int var2 = this.age();
        var2 += var1 * 20;
        if (var2 > 0) {
            var2 = 0;
        }

        this.setAge(var2);
    }

    public void setAge(int var1) {
        this.dataTracker.setProperty(12, var1);
        this.method_5377(this.isBaby());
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
    public void tickMovement() {
        super.tickMovement();
        if (this.world.isClient) {
            this.method_5377(this.isBaby());
        } else {
            int var1 = this.age();
            if (var1 < 0) {
                this.setAge(++var1);
            } else if (var1 > 0) {
                this.setAge(--var1);
            }
        }
    }

    @Override
    public boolean isBaby() {
        return this.age() < 0;
    }

    public void method_5377(boolean var1) {
        this.method_5378(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void setBounds(float var1, float var2) {
        boolean var3 = this.field_6114 > 0.0F;
        this.field_6114 = var1;
        this.field_6115 = var2;
        if (!var3) {
            this.method_5378(1.0F);
        }
    }

    protected final void method_5378(float var1) {
        super.setBounds(this.field_6114 * var1, this.field_6115 * var1);
    }
}


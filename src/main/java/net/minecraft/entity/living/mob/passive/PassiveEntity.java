package net.minecraft.entity.living.mob.passive;

import net.minecraft.entity.Entities;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathFinderMobEntity {
    protected int breedingAge;
    protected int forcedAge;
    protected int happyTicksRemaining;
    private float ageWidth = -1.0F;
    private float ageHeight;

    public PassiveEntity(World var1) {
        super(var1);
    }

    public abstract PassiveEntity makeChild(PassiveEntity passiveEntity);

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.SPAWN_EGG) {
            if (!this.world.isClient) {
                Class var3 = Entities.getType(var2.getMetadata());
                if (var3 != null && this.getClass() == var3) {
                    PassiveEntity var4 = this.makeChild(this);
                    if (var4 != null) {
                        var4.setBreedingAge(-24000);
                        var4.setPositionAndAngles(this.x, this.y, this.z, 0.0F, 0.0F);
                        this.world.addEntity(var4);
                        if (var2.hasCustomHoverName()) {
                            var4.setCustomName(var2.getHoverName());
                        }

                        if (!var1.abilities.creativeMode) {
                            var2.size--;
                            if (var2.size <= 0) {
                                var1.inventory.setItem(var1.inventory.selectedSlot, null);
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
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(12, (byte)0);
    }

    public int getBreedingAge() {
        return this.world.isClient ? this.syncedData.getByte(12) : this.breedingAge;
    }

    public void growUp(int var1, boolean var2) {
        int var3 = this.getBreedingAge();
        int var4 = var3;
        var3 += var1 * 20;
        if (var3 > 0) {
            var3 = 0;
            if (var4 < 0) {
                this.onGrowUp();
            }
        }

        int var5 = var3 - var4;
        this.setBreedingAge(var3);
        if (var2) {
            this.forcedAge += var5;
            if (this.happyTicksRemaining == 0) {
                this.happyTicksRemaining = 40;
            }
        }

        if (this.getBreedingAge() == 0) {
            this.setBreedingAge(this.forcedAge);
        }
    }

    public void growUp(int var1) {
        this.growUp(var1, false);
    }

    public void setBreedingAge(int var1) {
        this.syncedData.update(12, (byte)MathHelper.clamp(var1, -1, 1));
        this.breedingAge = var1;
        this.setAgeSize(this.isBaby());
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("Age", this.getBreedingAge());
        var1.putInt("ForcedAge", this.forcedAge);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setBreedingAge(var1.getInt("Age"));
        this.forcedAge = var1.getInt("ForcedAge");
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.world.isClient) {
            if (this.happyTicksRemaining > 0) {
                if (this.happyTicksRemaining % 4 == 0) {
                    this.world
                        .addParticle(
                            ParticleType.VILLAGER_HAPPY,
                            this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                            this.y + 0.5 + this.random.nextFloat() * this.height,
                            this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                            0.0,
                            0.0,
                            0.0
                        );
                }

                this.happyTicksRemaining--;
            }

            this.setAgeSize(this.isBaby());
        } else {
            int var1 = this.getBreedingAge();
            if (var1 < 0) {
                this.setBreedingAge(++var1);
                if (var1 == 0) {
                    this.onGrowUp();
                }
            } else if (var1 > 0) {
                this.setBreedingAge(--var1);
            }
        }
    }

    protected void onGrowUp() {
    }

    @Override
    public boolean isBaby() {
        return this.getBreedingAge() < 0;
    }

    public void setAgeSize(boolean var1) {
        this.resizeBounds(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void setSize(float var1, float var2) {
        boolean var3 = this.ageWidth > 0.0F;
        this.ageWidth = var1;
        this.ageHeight = var2;
        if (!var3) {
            this.resizeBounds(1.0F);
        }
    }

    protected final void resizeBounds(float var1) {
        super.setSize(this.ageWidth * var1, this.ageHeight * var1);
    }
}


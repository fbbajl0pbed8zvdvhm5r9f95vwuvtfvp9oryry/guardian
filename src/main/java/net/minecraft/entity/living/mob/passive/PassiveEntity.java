package net.minecraft.entity.living.mob.passive;

import javax.annotation.Nullable;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathFinderMobEntity {
    private static final DataAttribute<Boolean> CHILD = SyncedData.registerSerializer(PassiveEntity.class, DataSerializers.BOOLEAN);
    protected int breedingAge;
    protected int forcedAge;
    protected int happyTicksRemaining;
    private float ageWidth = -1.0F;
    private float ageHeight;

    public PassiveEntity(World world) {
        super(world);
    }

    @Nullable
    public abstract PassiveEntity makeChild(PassiveEntity passiveEntity);

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.SPAWN_EGG) {
            if (!this.world.isClient) {
                Class<? extends Entity> class_ = Entities.REGISTRY.get(SpawnEggItem.readTypeFromNbt(itemStack));
                if (class_ != null && this.getClass() == class_) {
                    PassiveEntity passiveEntity = this.makeChild(this);
                    if (passiveEntity != null) {
                        passiveEntity.setBreedingAge(-24000);
                        passiveEntity.setPositionAndAngles(this.x, this.y, this.z, 0.0F, 0.0F);
                        this.world.addEntity(passiveEntity);
                        if (itemStack.hasCustomHoverName()) {
                            passiveEntity.setCustomName(itemStack.getHoverName());
                        }

                        if (!playerEntity.abilities.creativeMode) {
                            itemStack.decrease(1);
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean isSpawnEggSameType(ItemStack itemStack, Class<? extends Entity> class_) {
        if (itemStack.getItem() != Items.SPAWN_EGG) {
            return false;
        }

        Class<? extends Entity> class_2 = Entities.REGISTRY.get(SpawnEggItem.readTypeFromNbt(itemStack));
        return class_2 != null && class_ == class_2;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CHILD, false);
    }

    public int getBreedingAge() {
        if (this.world.isClient) {
            return this.syncedData.get(CHILD) ? -1 : 1;
        } else {
            return this.breedingAge;
        }
    }

    public void growUp(int i, boolean bl) {
        int j = this.getBreedingAge();
        int k = j;
        j += i * 20;
        if (j > 0) {
            j = 0;
            if (k < 0) {
                this.onGrowUp();
            }
        }

        int l = j - k;
        this.setBreedingAge(j);
        if (bl) {
            this.forcedAge += l;
            if (this.happyTicksRemaining == 0) {
                this.happyTicksRemaining = 40;
            }
        }

        if (this.getBreedingAge() == 0) {
            this.setBreedingAge(this.forcedAge);
        }
    }

    public void growUp(int i) {
        this.growUp(i, false);
    }

    public void setBreedingAge(int i) {
        this.syncedData.set(CHILD, i < 0);
        this.breedingAge = i;
        this.setAgeSize(this.isBaby());
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Age", this.getBreedingAge());
        nbtCompound.putInt("ForcedAge", this.forcedAge);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setBreedingAge(nbtCompound.getInt("Age"));
        this.forcedAge = nbtCompound.getInt("ForcedAge");
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (CHILD.equals(dataAttribute)) {
            this.setAgeSize(this.isBaby());
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.world.isClient) {
            if (this.happyTicksRemaining > 0) {
                if (this.happyTicksRemaining % 4 == 0) {
                    this.world
                        .addParticle(
                            ParticleTypes.HAPPY_VILLAGER,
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
        } else {
            int i = this.getBreedingAge();
            if (i < 0) {
                this.setBreedingAge(++i);
                if (i == 0) {
                    this.onGrowUp();
                }
            } else if (i > 0) {
                this.setBreedingAge(--i);
            }
        }
    }

    protected void onGrowUp() {
    }

    @Override
    public boolean isBaby() {
        return this.getBreedingAge() < 0;
    }

    public void setAgeSize(boolean bl) {
        this.resizeBounds(bl ? 0.5F : 1.0F);
    }

    @Override
    protected final void setSize(float f, float g) {
        boolean bl = this.ageWidth > 0.0F;
        this.ageWidth = f;
        this.ageHeight = g;
        if (!bl) {
            this.resizeBounds(1.0F);
        }
    }

    protected final void resizeBounds(float f) {
        super.setSize(this.ageWidth * f, this.ageHeight * f);
    }
}


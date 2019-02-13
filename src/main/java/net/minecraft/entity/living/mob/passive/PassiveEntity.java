package net.minecraft.entity.living.mob.passive;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathFinderMobEntity {
    private static final DataAttribute<Boolean> CHILD = SyncedData.registerSerializer(PassiveEntity.class, DataSerializers.BOOLEAN);
    protected int breedingAge;
    protected int forcedAge;
    protected int happyTicksRemaining;

    protected PassiveEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Nullable
    public abstract PassiveEntity makeChild(PassiveEntity passiveEntity);

    protected void m_49863857(PlayerEntity playerEntity, PassiveEntity passiveEntity) {
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        if (item instanceof SpawnEggItem && ((SpawnEggItem)item).isType(itemStack.getNbt(), this.getType())) {
            if (!this.world.isClient) {
                PassiveEntity passiveEntity = this.makeChild(this);
                if (passiveEntity != null) {
                    passiveEntity.setBreedingAge(-24000);
                    passiveEntity.setPositionAndAngles(this.x, this.y, this.z, 0.0F, 0.0F);
                    this.world.addEntity(passiveEntity);
                    if (itemStack.hasCustomHoverName()) {
                        passiveEntity.setCustomName(itemStack.getHoverName());
                    }

                    this.m_49863857(playerEntity, passiveEntity);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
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
        this.m_86794142();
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
            this.m_86794142();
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
                            this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                            this.y + 0.5 + this.random.nextFloat() * this.m_94915055(),
                            this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                            0.0,
                            0.0,
                            0.0
                        );
                }

                this.happyTicksRemaining--;
            }
        } else if (this.isAlive()) {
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

    public final void m_86794142() {
        float f = this.m_46868282();
        EntityType<?> entityType = this.getType();
        this.setSize(entityType.m_20079164() * f, entityType.m_39357292() * f);
    }
}


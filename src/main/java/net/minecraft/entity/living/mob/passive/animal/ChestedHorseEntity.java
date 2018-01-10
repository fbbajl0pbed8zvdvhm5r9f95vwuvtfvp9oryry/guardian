package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public abstract class ChestedHorseEntity extends HorseBaseEntity {
    private static final DataAttribute<Boolean> CHEST = SyncedData.registerSerializer(ChestedHorseEntity.class, DataSerializers.BOOLEAN);

    protected ChestedHorseEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.canRun = false;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CHEST, false);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(this.getChildHealthBonus());
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.175F);
        this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(0.5);
    }

    public boolean hasChest() {
        return this.syncedData.get(CHEST);
    }

    public void setChest(boolean bl) {
        this.syncedData.set(CHEST, bl);
    }

    @Override
    protected int getInventorySize() {
        return this.hasChest() ? 17 : super.getInventorySize();
    }

    @Override
    public double getMountHeight() {
        return super.getMountHeight() - 0.25;
    }

    @Override
    protected SoundEvent getAngrySound() {
        super.getAngrySound();
        return SoundEvents.ENTITY_DONKEY_ANGRY;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.hasChest()) {
            if (!this.world.isClient) {
                this.dropItem(Blocks.CHEST);
            }

            this.setChest(false);
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper, String string) {
        HorseBaseEntity.registerSchema(dataFixerUpper, string);
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix(string, "Items"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("ChestedHorse", this.hasChest());
        if (this.hasChest()) {
            NbtList nbtList = new NbtList();

            for (int i = 2; i < this.inventory.getSize(); i++) {
                ItemStack itemStack = this.inventory.getItem(i);
                if (!itemStack.isEmpty()) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    itemStack.writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setChest(nbtCompound.getBoolean("ChestedHorse"));
        if (this.hasChest()) {
            NbtList nbtList = nbtCompound.getList("Items", 10);
            this.updateInventory();

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 2 && j < this.inventory.getSize()) {
                    this.inventory.setItem(j, ItemStack.fromNbt(nbtCompound2));
                }
            }
        }

        this.updateSaddle();
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i == 499) {
            if (this.hasChest() && itemStack.isEmpty()) {
                this.setChest(false);
                this.updateInventory();
                return true;
            }

            if (!this.hasChest() && itemStack.getItem() == Blocks.CHEST.asItem()) {
                this.setChest(true);
                this.updateInventory();
                return true;
            }
        }

        return super.replaceItem(i, itemStack);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() instanceof SpawnEggItem) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!this.isBaby()) {
            if (this.isTame() && playerEntity.isSneaking()) {
                this.openInventory(playerEntity);
                return true;
            }

            if (this.hasPassengers()) {
                return super.interactMob(playerEntity, interactionHand);
            }
        }

        if (!itemStack.isEmpty()) {
            boolean bl = this.receiveFood(playerEntity, itemStack);
            if (!bl) {
                if (!this.isTame()) {
                    if (itemStack.interact(playerEntity, this, interactionHand)) {
                        return true;
                    }

                    this.playAngrySound();
                    return true;
                }

                if (!this.hasChest() && itemStack.getItem() == Blocks.CHEST.asItem()) {
                    this.setChest(true);
                    this.getChestSound();
                    bl = true;
                    this.updateInventory();
                }

                if (!this.isBaby() && !this.isSaddled() && itemStack.getItem() == Items.SADDLE) {
                    this.openInventory(playerEntity);
                    return true;
                }
            }

            if (bl) {
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                return true;
            }
        } else {
            if (this.isBaby()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            this.putPlayerOnBack(playerEntity);
        }

        return true;
    }

    protected void getChestSound() {
        this.playSound(SoundEvents.ENTITY_DONKEY_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
    }

    public int getInventoryColumns() {
        return 5;
    }
}


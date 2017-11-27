package net.minecraft.entity.decoration;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemFrameEntity extends DecorationEntity {
    private static final Logger f_96223273 = LogManager.getLogger();
    private static final DataAttribute<ItemStack> STACK = SyncedData.registerSerializer(ItemFrameEntity.class, DataSerializers.ITEM_STACK);
    private static final DataAttribute<Integer> ROTATION = SyncedData.registerSerializer(ItemFrameEntity.class, DataSerializers.INTEGER);
    private float setDropChance = 1.0F;

    public ItemFrameEntity(World world) {
        super(world);
    }

    public ItemFrameEntity(World world, BlockPos blockPos, Direction direction) {
        super(world, blockPos);
        this.setDirection(direction);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(STACK, ItemStack.EMPTY);
        this.getSyncedData().register(ROTATION, 0);
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!damageSource.isExplosive() && !this.getDisplayItem().isEmpty()) {
            if (!this.world.isClient) {
                this.dropItemOrItemFrame(damageSource.getAttacker(), false);
                this.playSound(SoundEvents.ENTITY_ITEMFRAME_REMOVE_ITEM, 1.0F, 1.0F);
                this.setDisplayItem(ItemStack.EMPTY);
            }

            return true;
        } else {
            return super.takeDamage(damageSource, f);
        }
    }

    @Override
    public int getWidth() {
        return 12;
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = 16.0;
        e *= 64.0 * getViewDistanceScaling();
        return d < e * e;
    }

    @Override
    public void onAttack(@Nullable Entity entity) {
        this.playSound(SoundEvents.ENTITY_ITEMFRAME_BREAK, 1.0F, 1.0F);
        this.dropItemOrItemFrame(entity, true);
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.ENTITY_ITEMFRAME_PLACE, 1.0F, 1.0F);
    }

    public void dropItemOrItemFrame(@Nullable Entity entity, boolean bl) {
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            ItemStack itemStack = this.getDisplayItem();
            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                if (playerEntity.abilities.creativeMode) {
                    this.removeItem(itemStack);
                    return;
                }
            }

            if (bl) {
                this.dropItem(new ItemStack(Items.ITEM_FRAME), 0.0F);
            }

            if (!itemStack.isEmpty() && this.random.nextFloat() < this.setDropChance) {
                itemStack = itemStack.copy();
                this.removeItem(itemStack);
                this.dropItem(itemStack, 0.0F);
            }
        }
    }

    private void removeItem(ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            if (itemStack.getItem() == Items.FILLED_MAP) {
                SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, this.world);
                savedMapData.decorations.remove("frame-" + this.getNetworkId());
            }

            itemStack.setItemFrame(null);
        }
    }

    public ItemStack getDisplayItem() {
        return this.getSyncedData().get(STACK);
    }

    public void setDisplayItem(ItemStack itemStack) {
        this.setDisplayItem(itemStack, true);
    }

    private void setDisplayItem(ItemStack itemStack, boolean bl) {
        if (!itemStack.isEmpty()) {
            itemStack = itemStack.copy();
            itemStack.setSize(1);
            itemStack.setItemFrame(this);
        }

        this.getSyncedData().set(STACK, itemStack);
        if (!itemStack.isEmpty()) {
            this.playSound(SoundEvents.ENTITY_ITEMFRAME_ADD_ITEM, 1.0F, 1.0F);
        }

        if (bl && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (dataAttribute.equals(STACK)) {
            ItemStack itemStack = this.getDisplayItem();
            if (!itemStack.isEmpty() && itemStack.getItemFrame() != this) {
                itemStack.setItemFrame(this);
            }
        }
    }

    public int rotation() {
        return this.getSyncedData().get(ROTATION);
    }

    public void setItemRotation(int i) {
        this.setItemRotation(i, true);
    }

    private void setItemRotation(int i, boolean bl) {
        this.getSyncedData().set(ROTATION, i % 8);
        if (bl && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix(ItemFrameEntity.class, "Item"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        if (!this.getDisplayItem().isEmpty()) {
            nbtCompound.put("Item", this.getDisplayItem().writeNbt(new NbtCompound()));
            nbtCompound.putByte("ItemRotation", (byte)this.rotation());
            nbtCompound.putFloat("ItemDropChance", this.setDropChance);
        }

        super.writeCustomNbt(nbtCompound);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Item");
        if (nbtCompound2 != null && !nbtCompound2.isEmpty()) {
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound2);
            if (itemStack.isEmpty()) {
                f_96223273.warn("Unable to load item from: " + nbtCompound2);
            }

            this.setDisplayItem(itemStack, false);
            this.setItemRotation(nbtCompound.getByte("ItemRotation"), false);
            if (nbtCompound.contains("ItemDropChance", 99)) {
                this.setDropChance = nbtCompound.getFloat("ItemDropChance");
            }
        }

        super.readCustomNbt(nbtCompound);
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!this.world.isClient) {
            if (this.getDisplayItem().isEmpty()) {
                if (!itemStack.isEmpty()) {
                    this.setDisplayItem(itemStack);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
                    }
                }
            } else {
                this.playSound(SoundEvents.ENTITY_ITEMFRAME_ROTATE_ITEM, 1.0F, 1.0F);
                this.setItemRotation(this.rotation() + 1);
            }
        }

        return true;
    }

    public int getAnalogSignal() {
        return this.getDisplayItem().isEmpty() ? 0 : this.rotation() % 8 + 1;
    }
}


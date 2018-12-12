package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_09053167;
import net.minecraft.util.DefaultedList;

public class BarrelBlockEntity extends LootInventoryBlockEntity {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(27, ItemStack.EMPTY);

    private BarrelBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public BarrelBlockEntity() {
        this(BlockEntityType.BARREL);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        InventoryHelper.toNbt(nbtCompound, this.inventory);
        if (this.customName != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.customName));
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        InventoryHelper.fromNbt(nbtCompound, this.inventory);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.inventory.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.inventory.set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    @Override
    protected DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    protected void setInventory(DefaultedList<ItemStack> defaultedList) {
        this.inventory = defaultedList;
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_09053167(playerInventory, this, playerEntity);
    }

    @Override
    public String getMenuType() {
        return "minecraft:barrel";
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("container.barrel");
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.customName;
    }

    @Override
    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }
}


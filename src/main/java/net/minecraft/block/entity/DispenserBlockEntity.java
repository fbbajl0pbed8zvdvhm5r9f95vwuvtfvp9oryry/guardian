package net.minecraft.block.entity;

import java.util.Random;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;

public class DispenserBlockEntity extends LootInventoryBlockEntity {
    private static final Random RANDOM = new Random();
    private DefaultedList<ItemStack> inventory = DefaultedList.of(9, ItemStack.EMPTY);

    protected DispenserBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public DispenserBlockEntity() {
        this(BlockEntityType.DISPENSER);
    }

    @Override
    public int getSize() {
        return 9;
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

    public int pickNonEmptySlot() {
        this.unpackLoot(null);
        int i = -1;
        int j = 1;

        for (int k = 0; k < this.inventory.size(); k++) {
            if (!this.inventory.get(k).isEmpty() && RANDOM.nextInt(j++) == 0) {
                i = k;
            }
        }

        return i;
    }

    public int insertItem(ItemStack itemStack) {
        for (int i = 0; i < this.inventory.size(); i++) {
            if (this.inventory.get(i).isEmpty()) {
                this.setItem(i, itemStack);
                return i;
            }
        }

        return -1;
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        return text != null ? text : new TranslatableText("container.dispenser");
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("dispenser", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (!this.readLootTable(nbtCompound)) {
            InventoryHelper.fromNbt(nbtCompound, this.inventory);
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            InventoryHelper.toNbt(nbtCompound, this.inventory);
        }

        Text text = this.getCustomName();
        if (text != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(text));
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public String getMenuType() {
        return "minecraft:dispenser";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        this.unpackLoot(playerEntity);
        return new DispenserMenu(playerInventory, this);
    }

    @Override
    protected DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    protected void setInventory(DefaultedList<ItemStack> defaultedList) {
        this.inventory = defaultedList;
    }
}


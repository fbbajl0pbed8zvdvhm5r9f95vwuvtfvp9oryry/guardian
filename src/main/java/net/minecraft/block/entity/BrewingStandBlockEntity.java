package net.minecraft.block.entity;

import java.util.Arrays;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BrewingStandBlockEntity extends InventoryBlockEntity implements Tickable, SidedInventory {
    private static final int[] INGREDIENT_SLOTS = new int[]{3};
    private static final int[] POTION_SLOTS = new int[]{0, 1, 2, 3};
    private static final int[] SIDE_SLOTS = new int[]{0, 1, 2, 4};
    private DefaultedList<ItemStack> inventory = DefaultedList.of(5, ItemStack.EMPTY);
    private int timer;
    private boolean[] hasPotion;
    private Item ingredient;
    private String customName;
    private int fuel;

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.brewing";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    @Override
    public int getSize() {
        return this.inventory.size();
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
    public void tick() {
        ItemStack itemStack = this.inventory.get(4);
        if (this.fuel <= 0 && itemStack.getItem() == Items.BLAZE_POWDER) {
            this.fuel = 20;
            itemStack.decrease(1);
            this.markDirty();
        }

        boolean bl = this.canBrew();
        boolean bl2 = this.timer > 0;
        ItemStack itemStack2 = this.inventory.get(3);
        if (bl2) {
            this.timer--;
            boolean bl3 = this.timer == 0;
            if (bl3 && bl) {
                this.brew();
                this.markDirty();
            } else if (!bl) {
                this.timer = 0;
                this.markDirty();
            } else if (this.ingredient != itemStack2.getItem()) {
                this.timer = 0;
                this.markDirty();
            }
        } else if (bl && this.fuel > 0) {
            this.fuel--;
            this.timer = 400;
            this.ingredient = itemStack2.getItem();
            this.markDirty();
        }

        if (!this.world.isClient) {
            boolean[] bls = this.findHasPotion();
            if (!Arrays.equals(bls, this.hasPotion)) {
                this.hasPotion = bls;
                BlockState blockState = this.world.getBlockState(this.getPos());
                if (!(blockState.getBlock() instanceof BrewingStandBlock)) {
                    return;
                }

                for (int i = 0; i < BrewingStandBlock.HAS_BOTTLE.length; i++) {
                    blockState = blockState.set(BrewingStandBlock.HAS_BOTTLE[i], bls[i]);
                }

                this.world.setBlockState(this.pos, blockState, 2);
            }
        }
    }

    public boolean[] findHasPotion() {
        boolean[] bls = new boolean[3];

        for (int i = 0; i < 3; i++) {
            if (!this.inventory.get(i).isEmpty()) {
                bls[i] = true;
            }
        }

        return bls;
    }

    private boolean canBrew() {
        ItemStack itemStack = this.inventory.get(3);
        if (itemStack.isEmpty()) {
            return false;
        }

        if (!BrewingRecipes.isIngredient(itemStack)) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            ItemStack itemStack2 = this.inventory.get(i);
            if (!itemStack2.isEmpty() && BrewingRecipes.hasRecipe(itemStack2, itemStack)) {
                return true;
            }
        }

        return false;
    }

    private void brew() {
        ItemStack itemStack = this.inventory.get(3);

        for (int i = 0; i < 3; i++) {
            this.inventory.set(i, BrewingRecipes.applyIngredient(itemStack, this.inventory.get(i)));
        }

        itemStack.decrease(1);
        BlockPos blockPos = this.getPos();
        if (itemStack.getItem().hasRecipeRemainder()) {
            ItemStack itemStack2 = new ItemStack(itemStack.getItem().getRecipeRemainder());
            if (itemStack.isEmpty()) {
                itemStack = itemStack2;
            } else {
                InventoryUtils.dropItem(this.world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack2);
            }
        }

        this.inventory.set(3, itemStack);
        this.world.doEvent(1035, blockPos, 0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix(BrewingStandBlockEntity.class, "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("Items", 10);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            int j = nbtCompound2.getByte("Slot");
            if (j >= 0 && j < this.inventory.size()) {
                this.inventory.set(j, new ItemStack(nbtCompound2));
            }
        }

        this.timer = nbtCompound.getShort("BrewTime");
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        this.fuel = nbtCompound.getByte("Fuel");
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putShort("BrewTime", (short)this.timer);
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.inventory.size(); i++) {
            ItemStack itemStack = this.inventory.get(i);
            if (!itemStack.isEmpty()) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)i);
                itemStack.writeNbt(nbtCompound2);
                nbtList.addElement(nbtCompound2);
            }
        }

        nbtCompound.put("Items", nbtList);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        nbtCompound.putByte("Fuel", (byte)this.fuel);
        return nbtCompound;
    }

    @Override
    public ItemStack getItem(int i) {
        return i >= 0 && i < this.inventory.size() ? this.inventory.get(i) : ItemStack.EMPTY;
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
        if (i >= 0 && i < this.inventory.size()) {
            this.inventory.set(i, itemStack);
        }
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        if (i == 3) {
            return BrewingRecipes.isIngredient(itemStack);
        }

        Item item = itemStack.getItem();
        return i == 4
            ? item == Items.BLAZE_POWDER
            : item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.GLASS_BOTTLE;
    }

    @Override
    public int[] getSlots(Direction direction) {
        if (direction == Direction.UP) {
            return INGREDIENT_SLOTS;
        } else {
            return direction == Direction.DOWN ? POTION_SLOTS : SIDE_SLOTS;
        }
    }

    @Override
    public boolean canPushItem(int i, ItemStack itemStack, Direction direction) {
        return this.isItemAllowed(i, itemStack);
    }

    @Override
    public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
        return i == 3 ? itemStack.getItem() == Items.GLASS_BOTTLE : true;
    }

    @Override
    public String getMenuType() {
        return "minecraft:brewing_stand";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new BrewingStandMenu(playerInventory, this);
    }

    @Override
    public int getData(int i) {
        switch (i) {
            case 0:
                return this.timer;
            case 1:
                return this.fuel;
            default:
                return 0;
        }
    }

    @Override
    public void setData(int i, int j) {
        switch (i) {
            case 0:
                this.timer = j;
                break;
            case 1:
                this.fuel = j;
        }
    }

    @Override
    public int getDataSize() {
        return 2;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }
}


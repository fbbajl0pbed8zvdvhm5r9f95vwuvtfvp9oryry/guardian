package net.minecraft.block.entity;

import java.util.Arrays;
import javax.annotation.Nullable;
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
    private ItemStack[] inventory = new ItemStack[5];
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
        return this.inventory.length;
    }

    @Override
    public void tick() {
        if (this.fuel <= 0 && this.inventory[4] != null && this.inventory[4].getItem() == Items.BLAZE_POWDER) {
            this.fuel = 20;
            this.inventory[4].size--;
            if (this.inventory[4].size <= 0) {
                this.inventory[4] = null;
            }

            this.markDirty();
        }

        boolean bl = this.canBrew();
        boolean bl2 = this.timer > 0;
        if (bl2) {
            this.timer--;
            boolean bl3 = this.timer == 0;
            if (bl3 && bl) {
                this.brew();
                this.markDirty();
            } else if (!bl) {
                this.timer = 0;
                this.markDirty();
            } else if (this.ingredient != this.inventory[3].getItem()) {
                this.timer = 0;
                this.markDirty();
            }
        } else if (bl && this.fuel > 0) {
            this.fuel--;
            this.timer = 400;
            this.ingredient = this.inventory[3].getItem();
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
            if (this.inventory[i] != null) {
                bls[i] = true;
            }
        }

        return bls;
    }

    private boolean canBrew() {
        if (this.inventory[3] != null && this.inventory[3].size > 0) {
            ItemStack itemStack = this.inventory[3];
            if (!BrewingRecipes.isIngredient(itemStack)) {
                return false;
            }

            for (int i = 0; i < 3; i++) {
                ItemStack itemStack2 = this.inventory[i];
                if (itemStack2 != null && BrewingRecipes.hasRecipe(itemStack2, itemStack)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private void brew() {
        ItemStack itemStack = this.inventory[3];

        for (int i = 0; i < 3; i++) {
            this.inventory[i] = BrewingRecipes.applyIngredient(itemStack, this.inventory[i]);
        }

        itemStack.size--;
        BlockPos blockPos = this.getPos();
        if (itemStack.getItem().hasRecipeRemainder()) {
            ItemStack itemStack2 = new ItemStack(itemStack.getItem().getRecipeRemainder());
            if (itemStack.size <= 0) {
                itemStack = itemStack2;
            } else {
                InventoryUtils.dropItem(this.world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack2);
            }
        }

        if (itemStack.size <= 0) {
            itemStack = null;
        }

        this.inventory[3] = itemStack;
        this.world.doEvent(1035, blockPos, 0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Cauldron", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            int j = nbtCompound2.getByte("Slot");
            if (j >= 0 && j < this.inventory.length) {
                this.inventory[j] = ItemStack.fromNbt(nbtCompound2);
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

        for (int i = 0; i < this.inventory.length; i++) {
            if (this.inventory[i] != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)i);
                this.inventory[i].writeNbt(nbtCompound2);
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

    @Nullable
    @Override
    public ItemStack getItem(int i) {
        return i >= 0 && i < this.inventory.length ? this.inventory[i] : null;
    }

    @Nullable
    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Nullable
    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        if (i >= 0 && i < this.inventory.length) {
            this.inventory[i] = itemStack;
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
        Arrays.fill(this.inventory, null);
    }
}


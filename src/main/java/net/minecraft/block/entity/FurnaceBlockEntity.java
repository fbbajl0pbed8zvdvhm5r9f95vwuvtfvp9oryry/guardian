package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.item.BoatItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class FurnaceBlockEntity extends InventoryBlockEntity implements Tickable, SidedInventory {
    private static final int[] INVENTORY_SLOTS_TOP = new int[]{0};
    private static final int[] INVENTORY_SLOTS_BOTTOM = new int[]{2, 1};
    private static final int[] INVENTORY_SLOTS_SIDES = new int[]{1};
    private DefaultedList<ItemStack> inventory = DefaultedList.of(3, ItemStack.EMPTY);
    private int fuelTime;
    private int totalFuelTime;
    private int cookTime;
    private int totalCookTime;
    private String customName;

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
        ItemStack itemStack2 = this.inventory.get(i);
        boolean bl = !itemStack.isEmpty() && itemStack.matchesItem(itemStack2) && ItemStack.matchesNbt(itemStack, itemStack2);
        this.inventory.set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        if (i == 0 && !bl) {
            this.totalCookTime = this.getTotalCookTime(itemStack);
            this.cookTime = 0;
            this.markDirty();
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.furnace";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix(FurnaceBlockEntity.class, "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        InventoryHelper.fromNbt(nbtCompound, this.inventory);
        this.fuelTime = nbtCompound.getShort("BurnTime");
        this.cookTime = nbtCompound.getShort("CookTime");
        this.totalCookTime = nbtCompound.getShort("CookTimeTotal");
        this.totalFuelTime = getFuelTime(this.inventory.get(1));
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putShort("BurnTime", (short)this.fuelTime);
        nbtCompound.putShort("CookTime", (short)this.cookTime);
        nbtCompound.putShort("CookTimeTotal", (short)this.totalCookTime);
        InventoryHelper.toNbt(nbtCompound, this.inventory);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean hasFuel() {
        return this.fuelTime > 0;
    }

    @Environment(EnvType.CLIENT)
    public static boolean isLit(Inventory inventory) {
        return inventory.getData(0) > 0;
    }

    @Override
    public void tick() {
        boolean bl = this.hasFuel();
        boolean bl2 = false;
        if (this.hasFuel()) {
            this.fuelTime--;
        }

        if (!this.world.isClient) {
            ItemStack itemStack = this.inventory.get(1);
            if (this.hasFuel() || !itemStack.isEmpty() && !this.inventory.get(0).isEmpty()) {
                if (!this.hasFuel() && this.canCook()) {
                    this.fuelTime = getFuelTime(itemStack);
                    this.totalFuelTime = this.fuelTime;
                    if (this.hasFuel()) {
                        bl2 = true;
                        if (!itemStack.isEmpty()) {
                            Item item = itemStack.getItem();
                            itemStack.decrease(1);
                            if (itemStack.isEmpty()) {
                                Item item2 = item.getRecipeRemainder();
                                this.inventory.set(1, item2 == null ? ItemStack.EMPTY : new ItemStack(item2));
                            }
                        }
                    }
                }

                if (this.hasFuel() && this.canCook()) {
                    this.cookTime++;
                    if (this.cookTime == this.totalCookTime) {
                        this.cookTime = 0;
                        this.totalCookTime = this.getTotalCookTime(this.inventory.get(0));
                        this.finishCooking();
                        bl2 = true;
                    }
                } else {
                    this.cookTime = 0;
                }
            } else if (!this.hasFuel() && this.cookTime > 0) {
                this.cookTime = MathHelper.clamp(this.cookTime - 2, 0, this.totalCookTime);
            }

            if (bl != this.hasFuel()) {
                bl2 = true;
                this.world.setBlockState(this.pos, this.world.getBlockState(this.pos).set(FurnaceBlock.LIT, this.hasFuel()), 3);
            }
        }

        if (bl2) {
            this.markDirty();
        }
    }

    public int getTotalCookTime(ItemStack itemStack) {
        return 200;
    }

    private boolean canCook() {
        if (this.inventory.get(0).isEmpty()) {
            return false;
        } else {
            ItemStack itemStack = SmeltingManager.getInstance().getResult(this.inventory.get(0));
            if (itemStack.isEmpty()) {
                return false;
            } else {
                ItemStack itemStack2 = this.inventory.get(2);
                if (itemStack2.isEmpty()) {
                    return true;
                } else if (!itemStack2.matchesItem(itemStack)) {
                    return false;
                } else {
                    return itemStack2.getSize() < this.getMaxStackSize() && itemStack2.getSize() < itemStack2.getMaxSize()
                        ? true
                        : itemStack2.getSize() < itemStack.getMaxSize();
                }
            }
        }
    }

    public void finishCooking() {
        if (this.canCook()) {
            ItemStack itemStack = this.inventory.get(0);
            ItemStack itemStack2 = SmeltingManager.getInstance().getResult(itemStack);
            ItemStack itemStack3 = this.inventory.get(2);
            if (itemStack3.isEmpty()) {
                this.inventory.set(2, itemStack2.copy());
            } else if (itemStack3.getItem() == itemStack2.getItem()) {
                itemStack3.increase(1);
            }

            if (itemStack.getItem() == Item.byBlock(Blocks.WET_SPONGE) && !this.inventory.get(1).isEmpty() && this.inventory.get(1).getItem() == Items.BUCKET) {
                this.inventory.set(1, new ItemStack(Items.WATER_BUCKET));
            }

            itemStack.decrease(1);
        }
    }

    public static int getFuelTime(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }

        Item item = itemStack.getItem();
        if (item == Item.byBlock(Blocks.OAK_SLAB)
            || item == Item.byBlock(Blocks.SPRUCE_SLAB)
            || item == Item.byBlock(Blocks.BIRCH_SLAB)
            || item == Item.byBlock(Blocks.JUNGLE_SLAB)
            || item == Item.byBlock(Blocks.ACACIA_SLAB)
            || item == Item.byBlock(Blocks.DARK_OAK_SLAB)) {
            return 150;
        }

        if (item == Item.byBlock(Blocks.WHITE_WOOL)
            || item == Item.byBlock(Blocks.ORANGE_WOOL)
            || item == Item.byBlock(Blocks.MAGENTA_WOOL)
            || item == Item.byBlock(Blocks.LIGHT_BLUE_WOOL)
            || item == Item.byBlock(Blocks.YELLOW_WOOL)
            || item == Item.byBlock(Blocks.LIME_WOOL)
            || item == Item.byBlock(Blocks.PINK_WOOL)
            || item == Item.byBlock(Blocks.GRAY_WOOL)
            || item == Item.byBlock(Blocks.LIGHT_GRAY_WOOL)
            || item == Item.byBlock(Blocks.CYAN_WOOL)
            || item == Item.byBlock(Blocks.PURPLE_WOOL)
            || item == Item.byBlock(Blocks.BLUE_WOOL)
            || item == Item.byBlock(Blocks.BROWN_WOOL)
            || item == Item.byBlock(Blocks.GREEN_WOOL)
            || item == Item.byBlock(Blocks.RED_WOOL)
            || item == Item.byBlock(Blocks.BLACK_WOOL)) {
            return 100;
        }

        if (item == Item.byBlock(Blocks.WHITE_CARPET)
            || item == Item.byBlock(Blocks.ORANGE_CARPET)
            || item == Item.byBlock(Blocks.MAGENTA_CARPET)
            || item == Item.byBlock(Blocks.LIGHT_BLUE_CARPET)
            || item == Item.byBlock(Blocks.YELLOW_CARPET)
            || item == Item.byBlock(Blocks.LIME_CARPET)
            || item == Item.byBlock(Blocks.PINK_CARPET)
            || item == Item.byBlock(Blocks.GRAY_CARPET)
            || item == Item.byBlock(Blocks.LIGHT_GRAY_CARPET)
            || item == Item.byBlock(Blocks.CYAN_CARPET)
            || item == Item.byBlock(Blocks.PURPLE_CARPET)
            || item == Item.byBlock(Blocks.BLUE_CARPET)
            || item == Item.byBlock(Blocks.BROWN_CARPET)
            || item == Item.byBlock(Blocks.GREEN_CARPET)
            || item == Item.byBlock(Blocks.RED_CARPET)
            || item == Item.byBlock(Blocks.BLACK_CARPET)) {
            return 67;
        }

        if (item == Item.byBlock(Blocks.LADDER)) {
            return 300;
        }

        if (item != Item.byBlock(Blocks.OAK_BUTTON)
            && item != Item.byBlock(Blocks.SPRUCE_BUTTON)
            && item != Item.byBlock(Blocks.BIRCH_BUTTON)
            && item != Item.byBlock(Blocks.JUNGLE_BUTTON)
            && item != Item.byBlock(Blocks.ACACIA_BUTTON)
            && item != Item.byBlock(Blocks.DARK_OAK_BUTTON)) {
            if (Block.byItem(item).defaultState().getMaterial() == Material.WOOD) {
                return 300;
            } else if (item == Item.byBlock(Blocks.COAL_BLOCK)) {
                return 16000;
            } else if (item instanceof ToolItem && "WOOD".equals(((ToolItem)item).getTierName())) {
                return 200;
            } else if (item instanceof SwordItem && "WOOD".equals(((SwordItem)item).getTierName())) {
                return 200;
            } else if (item instanceof HoeItem && "WOOD".equals(((HoeItem)item).getTierName())) {
                return 200;
            } else if (item == Items.STICK) {
                return 100;
            } else if (item == Items.BOW || item == Items.FISHING_ROD) {
                return 300;
            } else if (item == Items.SIGN) {
                return 200;
            } else if (item == Items.COAL || item == Items.CHARCOAL) {
                return 1600;
            } else if (item == Items.LAVA_BUCKET) {
                return 20000;
            } else if (item == Item.byBlock(Blocks.OAK_SAPLING)
                || item == Item.byBlock(Blocks.POTTED_CORNFLOWER)
                || item == Item.byBlock(Blocks.BIRCH_SAPLING)
                || item == Item.byBlock(Blocks.JUNGLE_SAPLING)
                || item == Item.byBlock(Blocks.ACACIA_SAPLING)
                || item == Item.byBlock(Blocks.DARK_OAK_SAPLING)
                || item == Items.BOWL) {
                return 100;
            } else if (item == Items.BLAZE_ROD) {
                return 2400;
            } else if (item == Item.byBlock(Blocks.WOODEN_DOOR)
                || item == Item.byBlock(Blocks.SPRUCE_DOOR)
                || item == Item.byBlock(Blocks.BIRCH_DOOR)
                || item == Item.byBlock(Blocks.JUNGLE_DOOR)
                || item == Item.byBlock(Blocks.ACACIA_DOOR)
                || item == Item.byBlock(Blocks.DARK_OAK_DOOR)) {
                return 200;
            } else {
                return item instanceof BoatItem ? 400 : 0;
            }
        } else {
            return 100;
        }
    }

    public static boolean isFuel(ItemStack itemStack) {
        return getFuelTime(itemStack) > 0;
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
        if (i == 2) {
            return false;
        }

        if (i != 1) {
            return true;
        }

        ItemStack itemStack2 = this.inventory.get(1);
        return isFuel(itemStack) || FurnaceFuelSlot.isBucket(itemStack) && itemStack2.getItem() != Items.BUCKET;
    }

    @Override
    public int[] getSlots(Direction direction) {
        if (direction == Direction.DOWN) {
            return INVENTORY_SLOTS_BOTTOM;
        } else {
            return direction == Direction.UP ? INVENTORY_SLOTS_TOP : INVENTORY_SLOTS_SIDES;
        }
    }

    @Override
    public boolean canPushItem(int i, ItemStack itemStack, Direction direction) {
        return this.isItemAllowed(i, itemStack);
    }

    @Override
    public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
        if (direction == Direction.DOWN && i == 1) {
            Item item = itemStack.getItem();
            if (item != Items.WATER_BUCKET && item != Items.BUCKET) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String getMenuType() {
        return "minecraft:furnace";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new FurnaceMenu(playerInventory, this);
    }

    @Override
    public int getData(int i) {
        switch (i) {
            case 0:
                return this.fuelTime;
            case 1:
                return this.totalFuelTime;
            case 2:
                return this.cookTime;
            case 3:
                return this.totalCookTime;
            default:
                return 0;
        }
    }

    @Override
    public void setData(int i, int j) {
        switch (i) {
            case 0:
                this.fuelTime = j;
                break;
            case 1:
                this.totalFuelTime = j;
                break;
            case 2:
                this.cookTime = j;
                break;
            case 3:
                this.totalCookTime = j;
        }
    }

    @Override
    public int getDataSize() {
        return 4;
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }
}


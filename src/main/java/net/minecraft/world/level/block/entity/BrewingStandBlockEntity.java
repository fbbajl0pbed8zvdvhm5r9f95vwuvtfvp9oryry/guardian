package net.minecraft.world.level.block.entity;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, TickableBlockEntity {
    /**
     * an array of the input slot indices
     */
    private static final int[] SLOTS_FOR_UP = new int[]{3};
    private static final int[] SLOTS_FOR_DOWN = new int[]{0, 1, 2, 3};
    /**
     * an array of the output slot indices
     */
    private static final int[] SLOTS_FOR_SIDES = new int[]{0, 1, 2, 4};
    /**
     * The ItemStacks currently placed in the slots of the brewing stand
     */
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int brewTime;
    /**
     * an integer with each bit specifying whether that slot of the stand contains a potion
     */
    private boolean[] lastPotionCount;
    /**
     * used to check if the current ingredient has been removed from the brewing stand during brewing
     */
    private Item ingredient;
    private int fuel;
    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            switch (index) {
                case 0:
                    return BrewingStandBlockEntity.this.brewTime;
                case 1:
                    return BrewingStandBlockEntity.this.fuel;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0:
                    BrewingStandBlockEntity.this.brewTime = value;
                    break;
                case 1:
                    BrewingStandBlockEntity.this.fuel = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public BrewingStandBlockEntity() {
        super(BlockEntityType.BREWING_STAND);
    }

    @Override
    protected Component getDefaultName() {
        return new TranslatableComponent("container.brewing");
    }

    /**
     * Returns the number of slots in the inventory.
     */
    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public void tick() {
        ItemStack itemStack = this.items.get(4);
        if (this.fuel <= 0 && itemStack.getItem() == Items.BLAZE_POWDER) {
            this.fuel = 20;
            itemStack.shrink(1);
            this.setChanged();
        }

        boolean bl = this.isBrewable();
        boolean bl2 = this.brewTime > 0;
        ItemStack itemStack2 = this.items.get(3);
        if (bl2) {
            this.brewTime--;
            boolean bl3 = this.brewTime == 0;
            if (bl3 && bl) {
                this.doBrew();
                this.setChanged();
            } else if (!bl) {
                this.brewTime = 0;
                this.setChanged();
            } else if (this.ingredient != itemStack2.getItem()) {
                this.brewTime = 0;
                this.setChanged();
            }
        } else if (bl && this.fuel > 0) {
            this.fuel--;
            this.brewTime = 400;
            this.ingredient = itemStack2.getItem();
            this.setChanged();
        }

        if (!this.level.isClientSide) {
            boolean[] bls = this.getPotionBits();
            if (!Arrays.equals(bls, this.lastPotionCount)) {
                this.lastPotionCount = bls;
                BlockState blockState = this.level.getBlockState(this.getBlockPos());
                if (!(blockState.getBlock() instanceof BrewingStandBlock)) {
                    return;
                }

                for (int i = 0; i < BrewingStandBlock.HAS_BOTTLE.length; i++) {
                    blockState = blockState.setValue(BrewingStandBlock.HAS_BOTTLE[i], bls[i]);
                }

                this.level.setBlock(this.worldPosition, blockState, 2);
            }
        }
    }

    /**
     * @return an array of size 3 where every element represents whether or not the respective slot is not empty
     */
    public boolean[] getPotionBits() {
        boolean[] bls = new boolean[3];

        for (int i = 0; i < 3; i++) {
            if (!this.items.get(i).isEmpty()) {
                bls[i] = true;
            }
        }

        return bls;
    }

    private boolean isBrewable() {
        ItemStack itemStack = this.items.get(3);
        if (itemStack.isEmpty()) {
            return false;
        }

        if (!PotionBrewing.isIngredient(itemStack)) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            ItemStack itemStack2 = this.items.get(i);
            if (!itemStack2.isEmpty() && PotionBrewing.hasMix(itemStack2, itemStack)) {
                return true;
            }
        }

        return false;
    }

    private void doBrew() {
        ItemStack itemStack = this.items.get(3);

        for (int i = 0; i < 3; i++) {
            this.items.set(i, PotionBrewing.mix(itemStack, this.items.get(i)));
        }

        itemStack.shrink(1);
        BlockPos blockPos = this.getBlockPos();
        if (itemStack.getItem().hasCraftingRemainingItem()) {
            ItemStack itemStack2 = new ItemStack(itemStack.getItem().getCraftingRemainingItem());
            if (itemStack.isEmpty()) {
                itemStack = itemStack2;
            } else if (!this.level.isClientSide) {
                Containers.dropItemStack(this.level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack2);
            }
        }

        this.items.set(3, itemStack);
        this.level.levelEvent(1035, blockPos, 0);
    }

    @Override
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compoundTag, this.items);
        this.brewTime = compoundTag.getShort("BrewTime");
        this.fuel = compoundTag.getByte("Fuel");
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        compound.putShort("BrewTime", (short)this.brewTime);
        ContainerHelper.saveAllItems(compound, this.items);
        compound.putByte("Fuel", (byte)this.fuel);
        return compound;
    }

    /**
     * Returns the stack in the given slot.
     */
    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
    }

    /**
     * Removes up to a specified number of items from an inventory slot and returns them in a new stack.
     */
    @Override
    public ItemStack removeItem(int index, int count) {
        return ContainerHelper.removeItem(this.items, index, count);
    }

    /**
     * Removes a stack from the given slot and returns it.
     */
    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(this.items, index);
    }

    /**
     * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
     */
    @Override
    public void setItem(int index, ItemStack stack) {
        if (index >= 0 && index < this.items.size()) {
            this.items.set(index, stack);
        }
    }

    /**
     * Don't rename this method to canInteractWith due to conflicts with Container
     */
    @Override
    public boolean stillValid(Player player) {
        return this.level.getBlockEntity(this.worldPosition) != this
            ? false
            : !(player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) > 64.0);
    }

    /**
     * Returns true if automation is allowed to insert the given stack (ignoring stack size) into the given slot. For guis use Slot.isItemValid
     */
    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == 3) {
            return PotionBrewing.isIngredient(stack);
        }

        Item item = stack.getItem();
        return index == 4
            ? item == Items.BLAZE_POWDER
            : (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.GLASS_BOTTLE)
                && this.getItem(index).isEmpty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return SLOTS_FOR_UP;
        } else {
            return side == Direction.DOWN ? SLOTS_FOR_DOWN : SLOTS_FOR_SIDES;
        }
    }

    /**
     * Returns true if automation can insert the given item in the given slot from the given side.
     */
    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
        return this.canPlaceItem(index, itemStack);
    }

    /**
     * Returns true if automation can extract the given item in the given slot from the given side.
     */
    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index == 3 ? stack.getItem() == Items.GLASS_BOTTLE : true;
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return new BrewingStandMenu(id, player, this, this.dataAccess);
    }
}


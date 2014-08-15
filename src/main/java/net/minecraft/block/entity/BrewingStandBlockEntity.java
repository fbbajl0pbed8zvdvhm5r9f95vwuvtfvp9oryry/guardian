package net.minecraft.block.entity;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Direction;

public class BrewingStandBlockEntity extends InventoryBlockEntity implements Tickable, SidedInventory {
    private static final int[] INGREDIENT_SLOTS = new int[]{3};
    private static final int[] POTION_SLOTS = new int[]{0, 1, 2};
    private ItemStack[] inventory = new ItemStack[4];
    private int timer;
    private boolean[] hasPotion;
    private Item ingredient;
    private String customName;

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.brewing";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public int getSize() {
        return this.inventory.length;
    }

    @Override
    public void tick() {
        if (this.timer > 0) {
            this.timer--;
            if (this.timer == 0) {
                this.brew();
                this.markDirty();
            } else if (!this.canBrew()) {
                this.timer = 0;
                this.markDirty();
            } else if (this.ingredient != this.inventory[3].getItem()) {
                this.timer = 0;
                this.markDirty();
            }
        } else if (this.canBrew()) {
            this.timer = 400;
            this.ingredient = this.inventory[3].getItem();
        }

        if (!this.world.isClient) {
            boolean[] var1 = this.findHasPotion();
            if (!Arrays.equals(var1, this.hasPotion)) {
                this.hasPotion = var1;
                BlockState var2 = this.world.getBlockState(this.getPos());
                if (!(var2.getBlock() instanceof BrewingStandBlock)) {
                    return;
                }

                for (int var3 = 0; var3 < BrewingStandBlock.HAS_BOTTLE.length; var3++) {
                    var2 = var2.set(BrewingStandBlock.HAS_BOTTLE[var3], var1[var3]);
                }

                this.world.setBlockState(this.pos, var2, 2);
            }
        }
    }

    private boolean canBrew() {
        if (this.inventory[3] != null && this.inventory[3].size > 0) {
            ItemStack var1 = this.inventory[3];
            if (!var1.getItem().isPotionIngredient(var1)) {
                return false;
            }

            boolean var2 = false;

            for (int var3 = 0; var3 < 3; var3++) {
                if (this.inventory[var3] != null && this.inventory[var3].getItem() == Items.POTION) {
                    int var4 = this.inventory[var3].getMetadata();
                    int var5 = this.applyIngredient(var4, var1);
                    if (!PotionItem.isSplashPotion(var4) && PotionItem.isSplashPotion(var5)) {
                        var2 = true;
                        break;
                    }

                    List var6 = Items.POTION.getPotionEffects(var4);
                    List var7 = Items.POTION.getPotionEffects(var5);
                    if ((var4 <= 0 || var6 != var7) && (var6 == null || !var6.equals(var7) && var7 != null) && var4 != var5) {
                        var2 = true;
                        break;
                    }
                }
            }

            return var2;
        } else {
            return false;
        }
    }

    private void brew() {
        if (this.canBrew()) {
            ItemStack var1 = this.inventory[3];

            for (int var2 = 0; var2 < 3; var2++) {
                if (this.inventory[var2] != null && this.inventory[var2].getItem() == Items.POTION) {
                    int var3 = this.inventory[var2].getMetadata();
                    int var4 = this.applyIngredient(var3, var1);
                    List var5 = Items.POTION.getPotionEffects(var3);
                    List var6 = Items.POTION.getPotionEffects(var4);
                    if (var3 > 0 && var5 == var6 || var5 != null && (var5.equals(var6) || var6 == null)) {
                        if (!PotionItem.isSplashPotion(var3) && PotionItem.isSplashPotion(var4)) {
                            this.inventory[var2].setDamage(var4);
                        }
                    } else if (var3 != var4) {
                        this.inventory[var2].setDamage(var4);
                    }
                }
            }

            if (var1.getItem().hasRecipeRemainder()) {
                this.inventory[3] = new ItemStack(var1.getItem().getRecipeRemainder());
            } else {
                this.inventory[3].size--;
                if (this.inventory[3].size <= 0) {
                    this.inventory[3] = null;
                }
            }
        }
    }

    private int applyIngredient(int var1, ItemStack var2) {
        if (var2 == null) {
            return var1;
        } else {
            return var2.getItem().isPotionIngredient(var2) ? PotionHelper.applyIngredient(var1, var2.getItem().asPotionIngredient(var2)) : var1;
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            byte var5 = var4.getByte("Slot");
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }

        this.timer = var1.getShort("BrewTime");
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putShort("BrewTime", (short)this.timer);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventory[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public ItemStack getItem(int var1) {
        return var1 >= 0 && var1 < this.inventory.length ? this.inventory[var1] : null;
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (var1 >= 0 && var1 < this.inventory.length) {
            ItemStack var3 = this.inventory[var1];
            this.inventory[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (var1 >= 0 && var1 < this.inventory.length) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        if (var1 >= 0 && var1 < this.inventory.length) {
            this.inventory[var1] = var2;
        }
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return var1 == 3 ? var2.getItem().isPotionIngredient(var2) : var2.getItem() == Items.POTION || var2.getItem() == Items.GLASS_BOTTLE;
    }

    public boolean[] findHasPotion() {
        boolean[] var1 = new boolean[3];

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.inventory[var2] != null) {
                var1[var2] = true;
            }
        }

        return var1;
    }

    @Override
    public int[] getSlots(Direction var1) {
        return var1 == Direction.UP ? INGREDIENT_SLOTS : POTION_SLOTS;
    }

    @Override
    public boolean canPushItem(int var1, ItemStack var2, Direction var3) {
        return this.isItemAllowed(var1, var2);
    }

    @Override
    public boolean canPullItem(int var1, ItemStack var2, Direction var3) {
        return true;
    }

    @Override
    public String getMenuType() {
        return "minecraft:brewing_stand";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new BrewingStandMenu(var1, this);
    }

    @Override
    public int getData(int var1) {
        switch (var1) {
            case 0:
                return this.timer;
            default:
                return 0;
        }
    }

    @Override
    public void setData(int var1, int var2) {
        switch (var1) {
            case 0:
                this.timer = var2;
        }
    }

    @Override
    public int getDataSize() {
        return 1;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}


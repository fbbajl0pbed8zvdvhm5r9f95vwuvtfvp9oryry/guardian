package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BannerPatternItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class C_3067825 extends AbstractRecipeMenu<C_3067825> {
    private final C_3672670 f_1657408;
    private final C_3324779 f_7075633 = C_3324779.m_3730360();
    private Runnable f_4446977 = () -> {};
    private final InventorySlot f_0165735;
    private final InventorySlot f_4067225;
    private final InventorySlot f_2663451;
    private final InventorySlot f_4324140;
    private final Inventory f_8052203 = new SimpleInventory(3) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_3067825.this.onContentsChanged(this);
            C_3067825.this.f_4446977.run();
        }
    };
    private final Inventory f_9416980 = new SimpleInventory(1) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_3067825.this.f_4446977.run();
        }
    };

    public C_3067825(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_3672670.f_4435038);
    }

    public C_3067825(int i, PlayerInventory playerInventory, final C_3672670 c_3672670) {
        super(i);
        this.f_1657408 = c_3672670;
        this.f_0165735 = this.addSlot(new InventorySlot(this.f_8052203, 0, 13, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerItem;
            }
        });
        this.f_4067225 = this.addSlot(new InventorySlot(this.f_8052203, 1, 33, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof DyeItem;
            }
        });
        this.f_2663451 = this.addSlot(new InventorySlot(this.f_8052203, 2, 23, 45) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerPatternItem;
            }
        });
        this.f_4324140 = this.addSlot(new InventorySlot(this.f_9416980, 0, 143, 58) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                C_3067825.this.f_0165735.removeItem(1);
                C_3067825.this.f_4067225.removeItem(1);
                C_3067825.this.f_7075633.m_0562644(0);
                c_3672670.m_1622027((world, blockPos) -> world.playSound(null, blockPos, SoundEvents.f_8177619, SoundCategory.BLOCKS, 1.0F, 1.0F));
                return super.onItemRemoved(playerEntity, itemStack);
            }
        });

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(playerInventory, k + j * 9 + 9, 8 + k * 18, 84 + j * 18));
            }
        }

        for (int l = 0; l < 9; l++) {
            this.addSlot(new InventorySlot(playerInventory, l, 8 + l * 18, 142));
        }

        this.m_8033608(this.f_7075633);
    }

    @Override
    public C_1533903<C_3067825> m_1934261() {
        return C_1533903.f_4257902;
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return this.f_4324140.index;
    }

    @Override
    public int getCraftingWidth() {
        return 1;
    }

    @Override
    public int getCraftingHeight() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getCraftingSlotCount() {
        return 3;
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_1657408
            .m_5677294(
                (world, blockPos) -> world.getBlockState(blockPos).getBlock() != Blocks.LOOM
                    ? false
                    : playerEntity.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
                true
            );
    }

    @Environment(EnvType.CLIENT)
    public int m_5289932() {
        return this.f_7075633.m_9095741();
    }

    @Override
    public void clearCraftingSlots() {
        this.f_8052203.clear();
        this.f_9416980.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return false;
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        this.f_7075633.m_0562644(i);
        this.m_8956193();
        return true;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_0165735.getItem();
        ItemStack itemStack2 = this.f_4067225.getItem();
        ItemStack itemStack3 = this.f_2663451.getItem();
        ItemStack itemStack4 = this.f_4324140.getItem();
        if (itemStack4.isEmpty()
            || !itemStack.isEmpty()
                && !itemStack2.isEmpty()
                && this.f_7075633.m_9095741() > 0
                && (this.f_7075633.m_9095741() < BannerPattern.f_2563250 - 4 || !itemStack3.isEmpty())) {
            if (!itemStack3.isEmpty() && itemStack3.getItem() instanceof BannerPatternItem) {
                NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
                boolean bl = nbtCompound.contains("Patterns", 9) && !itemStack.isEmpty() && nbtCompound.getList("Patterns", 10).size() >= 6;
                if (bl) {
                    this.f_7075633.m_0562644(0);
                } else {
                    this.f_7075633.m_0562644(((BannerPatternItem)itemStack3.getItem()).getPattern().ordinal());
                }
            }
        } else {
            this.f_4324140.setItem(ItemStack.EMPTY);
            this.f_7075633.m_0562644(0);
        }

        this.m_8956193();
        this.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    public void m_6198663(Runnable runnable) {
        this.f_4446977 = runnable;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == this.f_4324140.index) {
                if (!this.moveItem(itemStack2, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != this.f_4067225.index && i != this.f_0165735.index && i != this.f_2663451.index) {
                if (itemStack2.getItem() instanceof BannerItem) {
                    if (!this.moveItem(itemStack2, this.f_0165735.index, this.f_0165735.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof DyeItem) {
                    if (!this.moveItem(itemStack2, this.f_4067225.index, this.f_4067225.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof BannerPatternItem) {
                    if (!this.moveItem(itemStack2, this.f_2663451.index, this.f_2663451.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 4 && i < 31) {
                    if (!this.moveItem(itemStack2, 31, 40, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 31 && i < 40 && !this.moveItem(itemStack2, 4, 31, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 4, 40, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.f_1657408.m_1622027((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.f_8052203));
    }

    private void m_8956193() {
        this.f_1657408.m_1622027((world, blockPos) -> {
            if (this.f_7075633.m_9095741() > 0) {
                ItemStack itemStack = this.f_0165735.getItem();
                ItemStack itemStack2 = this.f_4067225.getItem();
                ItemStack itemStack3 = ItemStack.EMPTY;
                if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                    itemStack3 = itemStack.copy();
                    itemStack3.setSize(1);
                    BannerPattern bannerPattern = BannerPattern.values()[this.f_7075633.m_9095741()];
                    DyeColor dyeColor = ((DyeItem)itemStack2.getItem()).getColor();
                    NbtCompound nbtCompound = itemStack3.getOrCreateNbt("BlockEntityTag");
                    NbtList nbtList;
                    if (nbtCompound.contains("Patterns", 9)) {
                        nbtList = nbtCompound.getList("Patterns", 10);
                    } else {
                        nbtList = new NbtList();
                        nbtCompound.put("Patterns", nbtList);
                    }

                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putString("Pattern", bannerPattern.getId());
                    nbtCompound2.putInt("Color", dyeColor.getId());
                    nbtList.add(nbtCompound2);
                }

                if (!ItemStack.matches(itemStack3, this.f_4324140.getItem())) {
                    this.f_4324140.setItem(itemStack3);
                }
            }
        });
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_1424398() {
        return this.f_0165735;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_2521720() {
        return this.f_4067225;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_3267257() {
        return this.f_2663451;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_0774286() {
        return this.f_4324140;
    }
}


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

public class C_50530478 extends AbstractRecipeMenu<C_50530478> {
    private final C_69568211 f_45167897;
    private final C_92821142 f_06687106 = C_92821142.m_42940294();
    private Runnable f_38715868 = () -> {};
    private final InventorySlot f_36554556;
    private final InventorySlot f_70256630;
    private final InventorySlot f_48968213;
    private final InventorySlot f_05084383;
    private final Inventory f_17853645 = new SimpleInventory(3) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_50530478.this.onContentsChanged(this);
            C_50530478.this.f_38715868.run();
        }
    };
    private final Inventory f_11242572 = new SimpleInventory(1) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_50530478.this.f_38715868.run();
        }
    };

    public C_50530478(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_69568211.f_60482895);
    }

    public C_50530478(int i, PlayerInventory playerInventory, final C_69568211 c_69568211) {
        super(i);
        this.f_45167897 = c_69568211;
        this.f_36554556 = this.addSlot(new InventorySlot(this.f_17853645, 0, 13, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerItem;
            }
        });
        this.f_70256630 = this.addSlot(new InventorySlot(this.f_17853645, 1, 33, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof DyeItem;
            }
        });
        this.f_48968213 = this.addSlot(new InventorySlot(this.f_17853645, 2, 23, 45) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerPatternItem;
            }
        });
        this.f_05084383 = this.addSlot(new InventorySlot(this.f_11242572, 0, 143, 58) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                C_50530478.this.f_36554556.removeItem(1);
                C_50530478.this.f_70256630.removeItem(1);
                C_50530478.this.f_06687106.m_59284026(0);
                c_69568211.m_37657725((world, blockPos) -> world.playSound(null, blockPos, SoundEvents.UI_LOOM_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F));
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

        this.m_87151453(this.f_06687106);
    }

    @Override
    public C_43668050<C_50530478> m_20734866() {
        return C_43668050.f_49443220;
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return this.f_05084383.index;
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
        return this.f_45167897
            .m_16477879(
                (world, blockPos) -> world.getBlockState(blockPos).getBlock() != Blocks.LOOM
                    ? false
                    : playerEntity.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
                true
            );
    }

    @Environment(EnvType.CLIENT)
    public int m_16310859() {
        return this.f_06687106.m_76634887();
    }

    @Override
    public void clearCraftingSlots() {
        this.f_17853645.clear();
        this.f_11242572.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return false;
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        this.f_06687106.m_59284026(i);
        this.m_22464663();
        return true;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_36554556.getItem();
        ItemStack itemStack2 = this.f_70256630.getItem();
        ItemStack itemStack3 = this.f_48968213.getItem();
        ItemStack itemStack4 = this.f_05084383.getItem();
        if (itemStack4.isEmpty()
            || !itemStack.isEmpty()
                && !itemStack2.isEmpty()
                && this.f_06687106.m_76634887() > 0
                && (this.f_06687106.m_76634887() < BannerPattern.f_35818285 - 4 || !itemStack3.isEmpty())) {
            if (!itemStack3.isEmpty() && itemStack3.getItem() instanceof BannerPatternItem) {
                NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
                boolean bl = nbtCompound.contains("Patterns", 9) && !itemStack.isEmpty() && nbtCompound.getList("Patterns", 10).size() >= 6;
                if (bl) {
                    this.f_06687106.m_59284026(0);
                } else {
                    this.f_06687106.m_59284026(((BannerPatternItem)itemStack3.getItem()).getPattern().ordinal());
                }
            }
        } else {
            this.f_05084383.setItem(ItemStack.EMPTY);
            this.f_06687106.m_59284026(0);
        }

        this.m_22464663();
        this.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    public void m_70955160(Runnable runnable) {
        this.f_38715868 = runnable;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == this.f_05084383.index) {
                if (!this.moveItem(itemStack2, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != this.f_70256630.index && i != this.f_36554556.index && i != this.f_48968213.index) {
                if (itemStack2.getItem() instanceof BannerItem) {
                    if (!this.moveItem(itemStack2, this.f_36554556.index, this.f_36554556.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof DyeItem) {
                    if (!this.moveItem(itemStack2, this.f_70256630.index, this.f_70256630.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof BannerPatternItem) {
                    if (!this.moveItem(itemStack2, this.f_48968213.index, this.f_48968213.index + 1, false)) {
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
        this.f_45167897.m_37657725((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.f_17853645));
    }

    private void m_22464663() {
        this.f_45167897.m_37657725((world, blockPos) -> {
            if (this.f_06687106.m_76634887() > 0) {
                ItemStack itemStack = this.f_36554556.getItem();
                ItemStack itemStack2 = this.f_70256630.getItem();
                ItemStack itemStack3 = ItemStack.EMPTY;
                if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                    itemStack3 = itemStack.copy();
                    itemStack3.setSize(1);
                    BannerPattern bannerPattern = BannerPattern.values()[this.f_06687106.m_76634887()];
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

                if (!ItemStack.matches(itemStack3, this.f_05084383.getItem())) {
                    this.f_05084383.setItem(itemStack3);
                }
            }
        });
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_54918690() {
        return this.f_36554556;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_17797857() {
        return this.f_70256630;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_57660566() {
        return this.f_48968213;
    }

    @Environment(EnvType.CLIENT)
    public InventorySlot m_22620897() {
        return this.f_05084383;
    }
}


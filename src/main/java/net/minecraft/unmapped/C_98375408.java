package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.crafting.recipe.StonecutterRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class C_98375408 extends InventoryMenu {
    static final ImmutableList<Item> f_78544401 = ImmutableList.of(
        Items.STONE,
        Items.SANDSTONE,
        Items.RED_SANDSTONE,
        Items.QUARTZ_BLOCK,
        Items.COBBLESTONE,
        Items.STONE_BRICKS,
        Items.BRICKS,
        Items.NETHER_BRICKS,
        Items.RED_NETHER_BRICKS,
        Items.PURPUR_BLOCK,
        Items.PRISMARINE,
        Items.PRISMARINE_BRICKS,
        Items.DARK_PRISMARINE,
        Items.ANDESITE,
        Items.POLISHED_ANDESITE,
        Items.GRANITE,
        Items.POLISHED_GRANITE,
        Items.DIORITE,
        Items.POLISHED_DIORITE,
        Items.MOSSY_STONE_BRICKS,
        Items.MOSSY_COBBLESTONE,
        Items.SMOOTH_SANDSTONE,
        Items.SMOOTH_RED_SANDSTONE,
        Items.SMOOTH_QUARTZ,
        Items.END_STONE,
        Items.END_STONE_BRICKS,
        Items.SMOOTH_STONE,
        Items.CUT_SANDSTONE,
        Items.CUT_RED_SANDSTONE
    );
    private final C_69568211 f_99145230;
    private final C_92821142 f_29859281 = C_92821142.m_42940294();
    private final World f_13210049;
    private List<StonecutterRecipe> f_21416427 = Lists.newArrayList();
    private ItemStack f_84008054 = ItemStack.EMPTY;
    private long f_27103425;
    final InventorySlot f_94929130;
    final InventorySlot f_37308427;
    private Runnable f_50935750 = () -> {};
    public final Inventory f_39611091 = new SimpleInventory(1) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_98375408.this.onContentsChanged(this);
            C_98375408.this.f_50935750.run();
        }
    };
    private final ResultInventory f_23369088 = new ResultInventory();

    public C_98375408(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_69568211.f_60482895);
    }

    public C_98375408(int i, PlayerInventory playerInventory, final C_69568211 c_69568211) {
        super(C_43668050.f_88730397, i);
        this.f_99145230 = c_69568211;
        this.f_13210049 = playerInventory.player.world;
        this.f_94929130 = this.addSlot(new InventorySlot(this.f_39611091, 0, 20, 33));
        this.f_37308427 = this.addSlot(new InventorySlot(this.f_23369088, 1, 143, 33) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                ItemStack itemStack2 = C_98375408.this.f_94929130.removeItem(1);
                if (!itemStack2.isEmpty()) {
                    C_98375408.this.m_89273779();
                }

                itemStack.getItem().onResult(itemStack, playerEntity.world, playerEntity);
                c_69568211.m_37657725((world, blockPos) -> {
                    long l = world.getTime();
                    if (C_98375408.this.f_27103425 != l) {
                        world.playSound(null, blockPos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                        C_98375408.this.f_27103425 = l;
                    }
                });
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

        this.m_87151453(this.f_29859281);
    }

    @Environment(EnvType.CLIENT)
    public int m_32434488() {
        return this.f_29859281.m_76634887();
    }

    @Environment(EnvType.CLIENT)
    public List<StonecutterRecipe> m_99354586() {
        return this.f_21416427;
    }

    @Environment(EnvType.CLIENT)
    public int m_70812808() {
        return this.f_21416427.size();
    }

    @Environment(EnvType.CLIENT)
    public boolean m_19830447() {
        return this.f_94929130.hasItem() && !this.f_21416427.isEmpty();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return m_14973128(this.f_99145230, playerEntity, Blocks.STONECUTTER);
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        if (i >= 0 && i < this.f_21416427.size()) {
            this.f_29859281.m_59284026(i);
            this.m_89273779();
        }

        return true;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_94929130.getItem();
        if (itemStack.getItem() != this.f_84008054.getItem()) {
            this.f_84008054 = itemStack.copy();
            this.m_04183304(inventory, itemStack);
        }
    }

    private void m_04183304(Inventory inventory, ItemStack itemStack) {
        this.f_21416427.clear();
        this.f_29859281.m_59284026(-1);
        this.f_37308427.setItem(ItemStack.EMPTY);
        if (!itemStack.isEmpty()) {
            this.f_21416427 = this.f_13210049.getCraftingManager().m_61163827(RecipeType.STONECUTTER, inventory, this.f_13210049);
        }
    }

    private void m_89273779() {
        if (!this.f_21416427.isEmpty()) {
            StonecutterRecipe stonecutterRecipe = this.f_21416427.get(this.f_29859281.m_76634887());
            this.f_37308427.setItem(stonecutterRecipe.getResult(this.f_39611091));
        } else {
            this.f_37308427.setItem(ItemStack.EMPTY);
        }

        this.updateListeners();
    }

    @Override
    public C_43668050<?> m_20734866() {
        return C_43668050.f_88730397;
    }

    @Environment(EnvType.CLIENT)
    public void m_77070010(Runnable runnable) {
        this.f_50935750 = runnable;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return false;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            Item item = itemStack2.getItem();
            itemStack = itemStack2.copy();
            if (i == 1) {
                item.onResult(itemStack2, playerEntity.world, playerEntity);
                if (!this.moveItem(itemStack2, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i == 0) {
                if (!this.moveItem(itemStack2, 2, 38, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (f_78544401.contains(item)) {
                if (!this.moveItem(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 2 && i < 29) {
                if (!this.moveItem(itemStack2, 29, 38, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 29 && i < 38 && !this.moveItem(itemStack2, 2, 29, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            }

            inventorySlot.markDirty();
            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
            this.updateListeners();
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.f_23369088.removeItemQuietly(1);
        this.f_99145230.m_37657725((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.f_39611091));
    }
}


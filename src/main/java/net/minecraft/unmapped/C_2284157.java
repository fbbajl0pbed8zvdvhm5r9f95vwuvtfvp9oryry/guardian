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

public class C_2284157 extends InventoryMenu {
    static final ImmutableList<Item> f_4353097 = ImmutableList.of(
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
    private final C_3672670 f_0242055;
    private final C_3324779 f_0818016 = C_3324779.m_3730360();
    private final World f_4202305;
    private List<StonecutterRecipe> f_6064144 = Lists.newArrayList();
    private ItemStack f_9451326 = ItemStack.EMPTY;
    private long f_0765636;
    final InventorySlot f_3364804;
    final InventorySlot f_5674931;
    private Runnable f_3111694 = () -> {};
    public final Inventory f_1869665 = new SimpleInventory(1) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_2284157.this.onContentsChanged(this);
            C_2284157.this.f_3111694.run();
        }
    };
    private final ResultInventory f_4520104 = new ResultInventory();

    public C_2284157(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_3672670.f_4435038);
    }

    public C_2284157(int i, PlayerInventory playerInventory, final C_3672670 c_3672670) {
        super(C_1533903.f_1157197, i);
        this.f_0242055 = c_3672670;
        this.f_4202305 = playerInventory.player.world;
        this.f_3364804 = this.addSlot(new InventorySlot(this.f_1869665, 0, 20, 33));
        this.f_5674931 = this.addSlot(new InventorySlot(this.f_4520104, 1, 143, 33) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                ItemStack itemStack2 = C_2284157.this.f_3364804.removeItem(1);
                if (!itemStack2.isEmpty()) {
                    C_2284157.this.m_2690515();
                }

                itemStack.getItem().onResult(itemStack, playerEntity.world, playerEntity);
                c_3672670.m_1622027((world, blockPos) -> {
                    long l = world.getTime();
                    if (C_2284157.this.f_0765636 != l) {
                        world.playSound(null, blockPos, SoundEvents.f_2841332, SoundCategory.BLOCKS, 1.0F, 1.0F);
                        C_2284157.this.f_0765636 = l;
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

        this.m_8033608(this.f_0818016);
    }

    @Environment(EnvType.CLIENT)
    public int m_2969396() {
        return this.f_0818016.m_9095741();
    }

    @Environment(EnvType.CLIENT)
    public List<StonecutterRecipe> m_8340928() {
        return this.f_6064144;
    }

    @Environment(EnvType.CLIENT)
    public int m_7370321() {
        return this.f_6064144.size();
    }

    @Environment(EnvType.CLIENT)
    public boolean m_2966042() {
        return this.f_3364804.hasItem() && !this.f_6064144.isEmpty();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return m_6513207(this.f_0242055, playerEntity, Blocks.STONECUTTER);
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        if (i >= 0 && i < this.f_6064144.size()) {
            this.f_0818016.m_0562644(i);
            this.m_2690515();
        }

        return true;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_3364804.getItem();
        if (itemStack.getItem() != this.f_9451326.getItem()) {
            this.f_9451326 = itemStack.copy();
            this.m_5416257(inventory, itemStack);
        }
    }

    private void m_5416257(Inventory inventory, ItemStack itemStack) {
        this.f_6064144.clear();
        this.f_0818016.m_0562644(-1);
        this.f_5674931.setItem(ItemStack.EMPTY);
        if (!itemStack.isEmpty()) {
            this.f_6064144 = this.f_4202305.getCraftingManager().m_0353198(RecipeType.STONECUTTER, inventory, this.f_4202305);
        }
    }

    private void m_2690515() {
        if (!this.f_6064144.isEmpty()) {
            StonecutterRecipe stonecutterRecipe = this.f_6064144.get(this.f_0818016.m_9095741());
            this.f_5674931.setItem(stonecutterRecipe.getResult(this.f_1869665));
        } else {
            this.f_5674931.setItem(ItemStack.EMPTY);
        }

        this.updateListeners();
    }

    @Override
    public C_1533903<?> m_1934261() {
        return C_1533903.f_1157197;
    }

    @Environment(EnvType.CLIENT)
    public void m_8028676(Runnable runnable) {
        this.f_3111694 = runnable;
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
            } else if (f_4353097.contains(item)) {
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
        this.f_4520104.removeItemQuietly(1);
        this.f_0242055.m_1622027((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.f_1869665));
    }
}


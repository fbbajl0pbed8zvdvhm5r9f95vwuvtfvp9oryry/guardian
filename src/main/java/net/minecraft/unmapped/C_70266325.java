package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.recipebook.GhostRecipe;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;

@Environment(EnvType.CLIENT)
public class C_70266325 extends GuiElement {
    public static boolean m_12580110(int i, int j, int k) {
        float f = (float)i / j;
        return k > 1 && (1.3F < f && f < 1.4 || i < 410);
    }

    public static int m_18665901(C_04160649 c_04160649, boolean bl, int i, int j) {
        int k;
        if (c_04160649.m_24986368() && !bl) {
            k = 160 + (i - j - 200) / 2;
        } else {
            k = (i - j) / 2;
        }

        return k;
    }

    public static void m_79244939(GhostRecipe ghostRecipe, int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl, int k, int l) {
        Lighting.turnOnGui();
        GlStateManager.disableLighting();

        for (int m = 0; m < ghostRecipe.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = ghostRecipe.getIngredient(m);
            int n = ghostIngredient.x + i;
            int o = ghostIngredient.y + j;
            if (m == 0 && bl) {
                fill(n - 4, o - 4, n + 20, o + 20, 822018048);
            } else {
                fill(n, o, n + 16, o + 16, 822018048);
            }

            GlStateManager.disableLighting();
            minecraft.getItemRenderer().renderGuiItem(minecraft.player, ghostIngredient.stack, n, o, 0.5F);
            if (m == 0 && ghostIngredient.stack.getSize() > 1) {
                minecraft.getItemRenderer().renderGuiItemDecorations(textRenderer, ghostIngredient.stack, n, o, ghostIngredient.stack.getSize() + "");
            }

            GlStateManager.enableLighting();
        }

        Lighting.turnOff();
    }

    public static void m_38214923(Minecraft minecraft, GhostRecipe ghostRecipe, int i, int j, int k, int l) {
        ItemStack itemStack = null;

        for (int m = 0; m < ghostRecipe.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = ghostRecipe.getIngredient(m);
            int n = ghostIngredient.x + i;
            int o = ghostIngredient.y + j;
            if (k >= n && l >= o && k < n + 16 && l < o + 16) {
                itemStack = ghostIngredient.stack;
            }
        }

        if (itemStack != null) {
            minecraft.screen.renderTooltip(minecraft.screen.getTooltip(itemStack), k, l);
        }
    }

    public static void m_83127962(Recipe recipe, PlayerInventory playerInventory, InventoryMenu inventoryMenu, Minecraft minecraft, GhostRecipe ghostRecipe) {
        if (inventoryMenu instanceof CraftingTableMenu) {
            CraftingTableMenu craftingTableMenu = (CraftingTableMenu)inventoryMenu;
            m_43878875(
                recipe,
                playerInventory,
                craftingTableMenu.slots,
                craftingTableMenu.networkId,
                minecraft,
                craftingTableMenu.inventory,
                craftingTableMenu.resultInventory,
                ghostRecipe
            );
        } else if (inventoryMenu instanceof PlayerMenu) {
            PlayerMenu playerMenu = (PlayerMenu)inventoryMenu;
            m_43878875(
                recipe,
                playerInventory,
                playerMenu.slots,
                playerMenu.networkId,
                minecraft,
                playerMenu.craftingInventory,
                playerMenu.resultInventory,
                ghostRecipe
            );
        }
    }

    public static void m_43878875(
        Recipe recipe,
        PlayerInventory playerInventory,
        List<InventorySlot> list,
        int i,
        Minecraft minecraft,
        CraftingInventory craftingInventory,
        ResultInventory resultInventory,
        GhostRecipe ghostRecipe
    ) {
        if ((Screen.isShiftDown() || !recipe.matches(craftingInventory, minecraft.world))
            && (ghostRecipe.getRecipe() == null || ghostRecipe.getRecipe().getLocation() != recipe.getLocation())) {
            List<PlaceRecipeC2SPacket.C_29068163> list2 = m_43670228(playerInventory, minecraft, craftingInventory, resultInventory, ghostRecipe);
            List<ItemStack> list3 = m_61801582(recipe, craftingInventory);
            if (CraftingManager.m_89958009(playerInventory, craftingInventory, recipe)) {
                List<PlaceRecipeC2SPacket.C_29068163> list4 = m_92219196(playerInventory, list, list3, recipe, Screen.isShiftDown());
                minecraft.interactionManager.placeRecipe(i, list2, list4, minecraft.player);
                playerInventory.markDirty();
            } else {
                m_94663356(recipe, recipe.getResult(), list3, ghostRecipe, list);
            }
        }
    }

    @Nonnull
    private static List<ItemStack> m_61801582(Recipe recipe, CraftingInventory craftingInventory) {
        List<ItemStack> list = recipe.getIngredients();
        if (recipe instanceof ShapedRecipe && craftingInventory.getSize() == 4) {
            int i = 0;
            Iterator iterator = list.iterator();

            while (iterator.hasNext()) {
                ItemStack itemStack = (ItemStack)iterator.next();
                if (i + 1 > craftingInventory.getWidth() && itemStack.isEmpty()) {
                    iterator.remove();
                }

                if (++i > 2) {
                    i = 0;
                }
            }
        }

        return list;
    }

    private static List<PlaceRecipeC2SPacket.C_29068163> m_92219196(
        PlayerInventory playerInventory, List<InventorySlot> list, List<ItemStack> list2, Recipe recipe, boolean bl
    ) {
        List<PlaceRecipeC2SPacket.C_29068163> list3 = Lists.newArrayList();

        while (CraftingManager.m_65982899(playerInventory, recipe)) {
            boolean bl2 = false;
            int i = 1;

            for (ItemStack itemStack : list2) {
                InventorySlot inventorySlot = list.get(i);
                if (itemStack.isEmpty()) {
                    inventorySlot.setItem(ItemStack.EMPTY);
                } else {
                    list3.add(m_22278961(inventorySlot, itemStack, playerInventory));
                }

                if (inventorySlot.getItem().getSize() == inventorySlot.getItem().getMaxSize()) {
                    bl2 = true;
                }

                i++;
            }

            if (!bl || bl2) {
                break;
            }
        }

        return list3;
    }

    private static PlaceRecipeC2SPacket.C_29068163 m_22278961(InventorySlot inventorySlot, ItemStack itemStack, PlayerInventory playerInventory) {
        int i = playerInventory.m_35421141(itemStack);
        ItemStack itemStack2 = playerInventory.getItem(i);
        ItemStack itemStack3 = itemStack2.copy();
        if (itemStack2.getSize() > 1) {
            itemStack2.setSize(itemStack2.getSize() - 1);
        } else {
            playerInventory.removeItemQuietly(i);
        }

        itemStack3.setSize(1);
        if (inventorySlot.getItem().isEmpty()) {
            inventorySlot.setItem(itemStack3);
        } else {
            inventorySlot.getItem().setSize(inventorySlot.getItem().getSize() + 1);
        }

        return new PlaceRecipeC2SPacket.C_29068163(itemStack3.copy(), inventorySlot.index, i);
    }

    private static List<PlaceRecipeC2SPacket.C_29068163> m_43670228(
        PlayerInventory playerInventory, Minecraft minecraft, CraftingInventory craftingInventory, ResultInventory resultInventory, GhostRecipe ghostRecipe
    ) {
        List<PlaceRecipeC2SPacket.C_29068163> list = Lists.newArrayList();

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                while (itemStack.getSize() > 0) {
                    int j = playerInventory.getSlotWithSpace(itemStack);
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    if (j == -1) {
                        j = playerInventory.getEmptySlot();
                        if (j == -1) {
                            minecraft.player.dropItem(itemStack2, true);
                        } else {
                            playerInventory.setItem(j, itemStack2);
                        }
                    } else {
                        ItemStack itemStack3 = playerInventory.getItem(j);
                        itemStack3.setSize(itemStack3.getSize() + 1);
                    }

                    itemStack.setSize(itemStack.getSize() - 1);
                    int k = i + 1;
                    list.add(new PlaceRecipeC2SPacket.C_29068163(itemStack2.copy(), k, j));
                }
            }
        }

        craftingInventory.clear();
        resultInventory.clear();
        ghostRecipe.clear();
        return list;
    }

    private static void m_94663356(Recipe recipe, ItemStack itemStack, List<ItemStack> list, GhostRecipe ghostRecipe, List<InventorySlot> list2) {
        ghostRecipe.setRecipe(recipe);
        int i = 1;
        ghostRecipe.addIngredient(new GhostRecipe.GhostIngredient(itemStack, list2.get(0).x, list2.get(0).y, false));

        for (ItemStack itemStack2 : list) {
            ItemStack itemStack3 = itemStack2.copy();
            if (itemStack3.isEmpty()) {
                i++;
            } else {
                boolean bl = itemStack3.getMetadata() == 32767;
                if (itemStack3.getMetadata() == 32767) {
                    itemStack3.setDamage(0);
                }

                ghostRecipe.addIngredient(new GhostRecipe.GhostIngredient(itemStack3, list2.get(i).x, list2.get(i).y, bl));
                i++;
            }
        }
    }
}


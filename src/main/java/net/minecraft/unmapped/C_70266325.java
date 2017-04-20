package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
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
        return k > 1 && 1.3F < f && f < 1.35 || i < 382;
    }

    public static int m_18665901(C_04160649 c_04160649, boolean bl, int i, int j) {
        int k;
        if (c_04160649.m_24986368() && !bl) {
            k = 177 + (i - j - 200) / 2;
        } else {
            k = (i - j) / 2;
        }

        return k;
    }

    public static boolean m_18109438(int i, int j, int k, int l, int m, int n, int o, Minecraft minecraft) {
        boolean bl = k < i || l < j || k >= i + m || l >= j + n;
        boolean bl2 = i - o < k && k < i && j < l && l < j + n;
        return bl && bl2 && !minecraft.player.inventory.getCursorItem().isEmpty();
    }

    public static void m_79244939(GhostRecipe ghostRecipe, int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl) {
        Lighting.turnOnGui();
        GlStateManager.disableLighting();

        for (int k = 0; k < ghostRecipe.size(); k++) {
            GhostRecipe.GhostIngredient ghostIngredient = ghostRecipe.getIngredient(k);
            int l = ghostIngredient.getX() + i;
            int m = ghostIngredient.getY() + j;
            if (k == 0 && bl) {
                fill(l - 4, m - 4, l + 20, m + 20, 822018048);
            } else {
                fill(l, m, l + 16, m + 16, 822018048);
            }

            GlStateManager.disableLighting();
            minecraft.getItemRenderer().renderGuiItem(minecraft.player, ghostIngredient.getItem(), l, m);
            GlStateManager.depthFunc(516);
            fill(l, m, l + 16, m + 16, 822083583);
            GlStateManager.depthFunc(515);
            if (k == 0 && ghostIngredient.getItem().getSize() > 1) {
                minecraft.getItemRenderer().renderGuiItemDecorations(textRenderer, ghostIngredient.getItem(), l, m, ghostIngredient.getItem().getSize() + "");
            }

            GlStateManager.enableLighting();
        }

        Lighting.turnOff();
    }

    public static void m_38214923(Minecraft minecraft, GhostRecipe ghostRecipe, int i, int j, int k, int l) {
        ItemStack itemStack = null;

        for (int m = 0; m < ghostRecipe.size(); m++) {
            GhostRecipe.GhostIngredient ghostIngredient = ghostRecipe.getIngredient(m);
            int n = ghostIngredient.getX() + i;
            int o = ghostIngredient.getY() + j;
            if (k >= n && l >= o && k < n + 16 && l < o + 16) {
                itemStack = ghostIngredient.getItem();
            }
        }

        if (itemStack != null && minecraft.screen != null) {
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
        if (ghostRecipe.getRecipe() == null || ghostRecipe.getRecipe().getLocation() != recipe.getLocation()) {
            List<PlaceRecipeC2SPacket.C_29068163> list2;
            if (!Screen.isShiftDown() && recipe.matches(craftingInventory, minecraft.world)) {
                list2 = Lists.newArrayList();
            } else {
                list2 = m_43670228(playerInventory, minecraft, craftingInventory, resultInventory, ghostRecipe);
            }

            List<ItemStack> list4 = recipe.getIngredients();
            if (recipe instanceof ShapedRecipe && craftingInventory.getSize() == 4) {
                list4 = m_61801582(list4, craftingInventory);
            }

            List<PlaceRecipeC2SPacket.C_29068163> list5 = Lists.newArrayList();
            if (CraftingManager.m_89958009(playerInventory, craftingInventory, recipe)) {
                list5 = m_92219196(list5, playerInventory, list, list4, recipe, Screen.isShiftDown());
            } else {
                m_94663356(recipe, recipe.getResult(), list4, ghostRecipe, list);
            }

            minecraft.interactionManager.placeRecipe(i, list2, list5, minecraft.player);
            playerInventory.markDirty();
        }
    }

    private static List<ItemStack> m_61801582(List<ItemStack> list, CraftingInventory craftingInventory) {
        int i = 0;
        Iterator<ItemStack> iterator = list.iterator();

        while (iterator.hasNext()) {
            ItemStack itemStack = iterator.next();
            if (i + 1 > craftingInventory.getWidth() && itemStack.isEmpty()) {
                iterator.remove();
            }

            if (++i > 2) {
                i = 0;
            }
        }

        return list;
    }

    private static List<PlaceRecipeC2SPacket.C_29068163> m_92219196(
        List<PlaceRecipeC2SPacket.C_29068163> list,
        PlayerInventory playerInventory,
        List<InventorySlot> list2,
        List<ItemStack> list3,
        Recipe recipe,
        boolean bl
    ) {
        while (CraftingManager.m_65982899(playerInventory, recipe)) {
            boolean bl2 = false;
            int i = 1;

            for (ItemStack itemStack : list3) {
                InventorySlot inventorySlot = list2.get(i);
                i++;
                if (inventorySlot.getItem().getSize() != inventorySlot.getItem().getMaxSize()) {
                    if (itemStack.isEmpty()) {
                        inventorySlot.setItem(ItemStack.EMPTY);
                    } else {
                        PlaceRecipeC2SPacket.C_29068163 c_29068163 = m_22278961(inventorySlot, itemStack, playerInventory);
                        if (c_29068163 == null) {
                            bl2 = true;
                            break;
                        }

                        list.add(c_29068163);
                    }

                    if (inventorySlot.getItem().getSize() == inventorySlot.getItem().getMaxSize()) {
                        bl2 = true;
                    }
                }
            }

            if (!bl || bl2) {
                break;
            }
        }

        return list;
    }

    @Nullable
    private static PlaceRecipeC2SPacket.C_29068163 m_22278961(InventorySlot inventorySlot, ItemStack itemStack, PlayerInventory playerInventory) {
        int i = playerInventory.m_35421141(itemStack, inventorySlot.getItem().isEmpty() ? 32767 : inventorySlot.getItem().getMetadata());
        ItemStack itemStack2 = i == -1 ? ItemStack.EMPTY : playerInventory.getItem(i).copy();
        if (!itemStack2.isEmpty() && (inventorySlot.getItem().isEmpty() || inventorySlot.getItem().getMetadata() == itemStack2.getMetadata())) {
            if (itemStack2.getSize() > 1) {
                playerInventory.removeItem(i, 1);
            } else {
                playerInventory.removeItemQuietly(i);
            }

            itemStack2.setSize(1);
            if (inventorySlot.getItem().isEmpty()) {
                inventorySlot.setItem(itemStack2);
            } else {
                inventorySlot.getItem().increase(1);
            }

            return new PlaceRecipeC2SPacket.C_29068163(itemStack2.copy(), inventorySlot.index, i);
        } else {
            return null;
        }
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
                        playerInventory.getItem(j).increase(1);
                    }

                    craftingInventory.removeItem(i, 1);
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


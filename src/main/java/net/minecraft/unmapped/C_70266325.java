package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.recipebook.GhostIngredient;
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

    public static void m_79244939(List<GhostIngredient> list, int i, int j, Minecraft minecraft, TextRenderer textRenderer, boolean bl) {
        Lighting.turnOnGui();
        GlStateManager.disableLighting();

        for (int k = 0; k < list.size(); k++) {
            GhostIngredient ghostIngredient = list.get(k);
            int l = ghostIngredient.x + i;
            int m = ghostIngredient.y + j;
            if (k == 0 && bl) {
                fill(l - 4, m - 4, l + 20, m + 20, 822018048);
            } else {
                fill(l, m, l + 16, m + 16, 822018048);
            }

            GlStateManager.disableLighting();
            minecraft.getItemRenderer().renderGuiItem(minecraft.player, ghostIngredient.item, l, m, 0.5F);
            if (k == 0 && ghostIngredient.item.getSize() > 1) {
                minecraft.getItemRenderer().renderGuiItemDecorations(textRenderer, ghostIngredient.item, l, m, ghostIngredient.item.getSize() + "");
            }

            GlStateManager.enableLighting();
        }

        Lighting.turnOff();
    }

    public static void m_83127962(Recipe recipe, PlayerInventory playerInventory, InventoryMenu inventoryMenu, Minecraft minecraft, List<GhostIngredient> list) {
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
                list
            );
        } else if (inventoryMenu instanceof PlayerMenu) {
            PlayerMenu playerMenu = (PlayerMenu)inventoryMenu;
            m_43878875(
                recipe, playerInventory, playerMenu.slots, playerMenu.networkId, minecraft, playerMenu.craftingInventory, playerMenu.resultInventory, list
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
        List<GhostIngredient> list2
    ) {
        if (!CraftingManager.m_79338785(recipe.getResult(), resultInventory.getItem(0))) {
            m_83936297(playerInventory, i, minecraft, craftingInventory, resultInventory, list2);
            List<ItemStack> list3 = m_61801582(recipe, craftingInventory);
            if (!CraftingManager.m_89958009(playerInventory, recipe)) {
                m_94663356(recipe.getResult(), list3, list2, list);
            } else {
                m_60925392(playerInventory, list, i, minecraft, list3);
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

                if (++i > 3) {
                    i = 0;
                }
            }
        }

        return list;
    }

    private static void m_60925392(PlayerInventory playerInventory, List<InventorySlot> list, int i, Minecraft minecraft, List<ItemStack> list2) {
        List<PlaceRecipeC2SPacket.C_29068163> list3 = Lists.newArrayList();
        int j = 1;

        for (ItemStack itemStack : list2) {
            InventorySlot inventorySlot = list.get(j);
            if (itemStack.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                int k = playerInventory.m_35421141(itemStack);
                ItemStack itemStack2 = playerInventory.getItem(k);
                ItemStack itemStack3 = itemStack2.copy();
                if (itemStack2.getSize() > 1) {
                    itemStack2.setSize(itemStack2.getSize() - 1);
                } else {
                    playerInventory.removeItemQuietly(k);
                }

                itemStack3.setSize(1);
                inventorySlot.setItem(itemStack3);
                list3.add(new PlaceRecipeC2SPacket.C_29068163(itemStack3, inventorySlot.index, k));
            }

            j++;
        }

        if (list3.size() > 0) {
            minecraft.interactionManager.placeRecipe(i, list3, minecraft.player, true);
        }

        playerInventory.markDirty();
    }

    private static void m_83936297(
        PlayerInventory playerInventory,
        int i,
        Minecraft minecraft,
        CraftingInventory craftingInventory,
        ResultInventory resultInventory,
        List<GhostIngredient> list
    ) {
        List<PlaceRecipeC2SPacket.C_29068163> list2 = Lists.newArrayList();

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack = craftingInventory.getItem(j);
            if (!itemStack.isEmpty()) {
                int k = playerInventory.getSlotWithSpace(itemStack);
                if (k == -1) {
                    k = playerInventory.getEmptySlot();
                    playerInventory.setItem(k, itemStack.copy());
                } else {
                    ItemStack itemStack2 = playerInventory.getItem(k);
                    itemStack2.setSize(itemStack2.getSize() + 1);
                }

                itemStack.setSize(1);
                int l = j + 1;
                list2.add(new PlaceRecipeC2SPacket.C_29068163(itemStack, l, k));
            }
        }

        if (list2.size() > 0) {
            minecraft.interactionManager.placeRecipe(i, list2, minecraft.player, false);
        }

        playerInventory.markDirty();
        craftingInventory.clear();
        resultInventory.clear();
        list.clear();
    }

    private static void m_94663356(ItemStack itemStack, List<ItemStack> list, List<GhostIngredient> list2, List<InventorySlot> list3) {
        int i = 1;
        list2.add(new GhostIngredient(itemStack, list3.get(0).x, list3.get(0).y, false));

        for (ItemStack itemStack2 : list) {
            ItemStack itemStack3 = itemStack2.copy();
            if (itemStack3.isEmpty()) {
                i++;
            } else {
                boolean bl = itemStack3.getMetadata() == 32767;
                if (itemStack3.getMetadata() == 32767) {
                    itemStack3.setDamage(0);
                }

                list2.add(new GhostIngredient(itemStack3, list3.get(i).x, list3.get(i).y, bl));
                i++;
            }
        }
    }
}


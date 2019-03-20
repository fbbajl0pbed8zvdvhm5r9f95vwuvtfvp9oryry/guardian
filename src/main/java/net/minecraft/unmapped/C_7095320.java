package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;

@Environment(EnvType.CLIENT)
public abstract class C_7095320 extends RecipeBookGui {
    private Iterator<Item> f_5095502;
    private Set<Item> f_1363873;
    private InventorySlot f_2998145;
    private Item f_9843682;
    private float f_1504858;

    @Override
    protected boolean m_0537214() {
        boolean bl = !this.m_9641845();
        this.m_5829909(bl);
        return bl;
    }

    protected abstract boolean m_9641845();

    protected abstract void m_5829909(boolean bl);

    @Override
    public boolean isGuiOpen() {
        return this.m_6573364();
    }

    protected abstract boolean m_6573364();

    @Override
    protected void setGuiOpen(boolean bl) {
        this.m_4726506(bl);
        if (!bl) {
            this.page.setInvisible();
        }

        this.sendUpdate();
    }

    protected abstract void m_4726506(boolean bl);

    @Override
    protected void m_9069774() {
        this.filterButton.setTexture(152, 182, 28, 18, RECIPE_BOOK_LOCATION);
    }

    @Override
    protected String m_1667444() {
        return I18n.translate(this.filterButton.isToggled() ? this.m_5975239() : "gui.recipebook.toggleRecipes.all");
    }

    protected abstract String m_5975239();

    @Override
    public void clickSlot(@Nullable InventorySlot inventorySlot) {
        super.clickSlot(inventorySlot);
        if (inventorySlot != null && inventorySlot.index < this.menu.getCraftingSlotCount()) {
            this.f_2998145 = null;
        }
    }

    @Override
    public void setGhostRecipe(Recipe<?> recipe, List<InventorySlot> list) {
        ItemStack itemStack = recipe.getResult();
        this.ghostRecipe.setRecipe(recipe);
        this.ghostRecipe.addIngredient(Ingredient.of(itemStack), list.get(2).x, list.get(2).y);
        DefaultedList<Ingredient> defaultedList = recipe.getIngredients();
        this.f_2998145 = list.get(1);
        if (this.f_1363873 == null) {
            this.f_1363873 = this.m_4306957();
        }

        this.f_5095502 = this.f_1363873.iterator();
        this.f_9843682 = null;
        Iterator<Ingredient> iterator = defaultedList.iterator();

        for (int i = 0; i < 2; i++) {
            if (!iterator.hasNext()) {
                return;
            }

            Ingredient ingredient = iterator.next();
            if (!ingredient.isEmpty()) {
                InventorySlot inventorySlot = list.get(i);
                this.ghostRecipe.addIngredient(ingredient, inventorySlot.x, inventorySlot.y);
            }
        }
    }

    protected abstract Set<Item> m_4306957();

    @Override
    public void renderGhostRecipe(int i, int j, boolean bl, float f) {
        super.renderGhostRecipe(i, j, bl, f);
        if (this.f_2998145 != null) {
            if (!Screen.hasControlDown()) {
                this.f_1504858 += f;
            }

            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            int k = this.f_2998145.x + i;
            int l = this.f_2998145.y + j;
            GuiElement.fill(k, l, k + 16, l + 16, 822018048);
            this.minecraft.getItemRenderer().renderGuiItem(this.minecraft.player, this.m_3033183().defaultItem(), k, l);
            GlStateManager.depthFunc(516);
            GuiElement.fill(k, l, k + 16, l + 16, 822083583);
            GlStateManager.depthFunc(515);
            GlStateManager.enableLighting();
            Lighting.turnOff();
        }
    }

    private Item m_3033183() {
        if (this.f_9843682 == null || this.f_1504858 > 30.0F) {
            this.f_1504858 = 0.0F;
            if (this.f_5095502 == null || !this.f_5095502.hasNext()) {
                if (this.f_1363873 == null) {
                    this.f_1363873 = this.m_4306957();
                }

                this.f_5095502 = this.f_1363873.iterator();
            }

            this.f_9843682 = this.f_5095502.next();
        }

        return this.f_9843682;
    }
}


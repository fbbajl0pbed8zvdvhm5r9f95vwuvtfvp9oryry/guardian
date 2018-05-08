package net.minecraft.unmapped;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;

@Environment(EnvType.CLIENT)
public class C_17844470 extends RecipeBookGui {
    private Iterator<Item> f_19812578;
    private Set<Item> f_79216364;
    private InventorySlot f_21494517;
    private Item f_48723387;
    private float f_62610170;

    @Override
    protected boolean m_96977712() {
        boolean bl = !this.recipeBook.isFurnaceFilteringCraftable();
        this.recipeBook.setFurnaceFilteringCraftable(bl);
        return bl;
    }

    @Override
    public boolean isGuiOpen() {
        return this.recipeBook.isFurnaceGuiOpen();
    }

    @Override
    protected void setGuiOpen(boolean bl) {
        this.recipeBook.setFurnaceGuiOpen(bl);
        if (!bl) {
            this.page.setInvisible();
        }

        this.sendUpdate();
    }

    @Override
    protected void m_12926873() {
        this.filterButton.setTexture(152, 182, 28, 18, RECIPE_BOOK_LOCATION);
    }

    @Override
    protected String m_90599221() {
        return I18n.translate(this.filterButton.isToggled() ? "gui.recipebook.toggleRecipes.smeltable" : "gui.recipebook.toggleRecipes.all");
    }

    @Override
    public void clickSlot(@Nullable InventorySlot inventorySlot) {
        super.clickSlot(inventorySlot);
        if (inventorySlot != null && inventorySlot.index < this.menu.getCraftingSlotCount()) {
            this.f_21494517 = null;
        }
    }

    @Override
    public void setGhostRecipe(Recipe recipe, List<InventorySlot> list) {
        ItemStack itemStack = recipe.getResult();
        this.ghostRecipe.setRecipe(recipe);
        this.ghostRecipe.addIngredient(Ingredient.of(itemStack), list.get(2).x, list.get(2).y);
        DefaultedList<Ingredient> defaultedList = recipe.getIngredients();
        this.f_21494517 = list.get(1);
        if (this.f_79216364 == null) {
            this.f_79216364 = FurnaceBlockEntity.getFuelTimes().keySet();
        }

        this.f_19812578 = this.f_79216364.iterator();
        this.f_48723387 = null;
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

    @Override
    public void renderGhostRecipe(int i, int j, boolean bl, float f) {
        super.renderGhostRecipe(i, j, bl, f);
        if (this.f_21494517 != null) {
            if (!Screen.isControlDown()) {
                this.f_62610170 += f;
            }

            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            int k = this.f_21494517.x + i;
            int l = this.f_21494517.y + j;
            GuiElement.fill(k, l, k + 16, l + 16, 822018048);
            this.minecraft.getItemRenderer().renderGuiItem(this.minecraft.player, this.m_27979364().defaultItem(), k, l);
            GlStateManager.depthFunc(516);
            GuiElement.fill(k, l, k + 16, l + 16, 822083583);
            GlStateManager.depthFunc(515);
            GlStateManager.enableLighting();
            Lighting.turnOff();
        }
    }

    private Item m_27979364() {
        if (this.f_48723387 == null || this.f_62610170 > 30.0F) {
            this.f_62610170 = 0.0F;
            if (this.f_19812578 == null || !this.f_19812578.hasNext()) {
                if (this.f_79216364 == null) {
                    this.f_79216364 = FurnaceBlockEntity.getFuelTimes().keySet();
                }

                this.f_19812578 = this.f_79216364.iterator();
            }

            this.f_48723387 = this.f_19812578.next();
        }

        return this.f_48723387;
    }
}


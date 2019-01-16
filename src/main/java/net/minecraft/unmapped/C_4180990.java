package net.minecraft.unmapped;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class C_4180990 extends C_7095320 {
    @Override
    protected boolean m_9641845() {
        return this.recipeBook.isFurnaceFilteringCraftable();
    }

    @Override
    protected void m_5829909(boolean bl) {
        this.recipeBook.setFurnaceFilteringCraftable(bl);
    }

    @Override
    protected boolean m_6573364() {
        return this.recipeBook.isFurnaceGuiOpen();
    }

    @Override
    protected void m_4726506(boolean bl) {
        this.recipeBook.setFurnaceGuiOpen(bl);
    }

    @Override
    protected String m_5975239() {
        return "gui.recipebook.toggleRecipes.smeltable";
    }

    @Override
    protected Set<Item> m_4306957() {
        return FurnaceBlockEntity.getFuelTimes().keySet();
    }
}


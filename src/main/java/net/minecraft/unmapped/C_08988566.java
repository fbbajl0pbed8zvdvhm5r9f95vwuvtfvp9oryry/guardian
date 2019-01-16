package net.minecraft.unmapped;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class C_08988566 extends C_17844470 {
    @Override
    protected boolean m_39154480() {
        return this.recipeBook.m_66634142();
    }

    @Override
    protected void m_82006335(boolean bl) {
        this.recipeBook.m_65618360(bl);
    }

    @Override
    protected boolean m_49375449() {
        return this.recipeBook.m_70600098();
    }

    @Override
    protected void m_88496991(boolean bl) {
        this.recipeBook.m_92660720(bl);
    }

    @Override
    protected String m_95527444() {
        return "gui.recipebook.toggleRecipes.smokable";
    }

    @Override
    protected Set<Item> m_43324387() {
        return FurnaceBlockEntity.getFuelTimes().keySet();
    }
}


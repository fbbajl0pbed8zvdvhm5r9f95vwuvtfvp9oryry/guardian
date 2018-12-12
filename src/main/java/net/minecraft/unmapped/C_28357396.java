package net.minecraft.unmapped;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class C_28357396 extends C_17844470 {
    @Override
    protected boolean m_39154480() {
        return this.recipeBook.m_90506216();
    }

    @Override
    protected void m_82006335(boolean bl) {
        this.recipeBook.m_00593797(bl);
    }

    @Override
    protected boolean m_49375449() {
        return this.recipeBook.m_49615030();
    }

    @Override
    protected void m_88496991(boolean bl) {
        this.recipeBook.m_59358476(bl);
    }

    @Override
    protected String m_95527444() {
        return "gui.recipebook.toggleRecipes.blastable";
    }

    @Override
    protected Set<Item> m_43324387() {
        return BlastFurnaceBlockEntity.getFuelTimes().keySet();
    }
}


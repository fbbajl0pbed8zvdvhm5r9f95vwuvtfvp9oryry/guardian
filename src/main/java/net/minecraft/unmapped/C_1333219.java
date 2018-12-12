package net.minecraft.unmapped;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class C_1333219 extends C_7095320 {
    @Override
    protected boolean m_9641845() {
        return this.recipeBook.m_8014918();
    }

    @Override
    protected void m_5829909(boolean bl) {
        this.recipeBook.m_7944264(bl);
    }

    @Override
    protected boolean m_6573364() {
        return this.recipeBook.m_3604097();
    }

    @Override
    protected void m_4726506(boolean bl) {
        this.recipeBook.m_5796094(bl);
    }

    @Override
    protected String m_5975239() {
        return "gui.recipebook.toggleRecipes.blastable";
    }

    @Override
    protected Set<Item> m_4306957() {
        return BlastFurnaceBlockEntity.getFuelTimes().keySet();
    }
}


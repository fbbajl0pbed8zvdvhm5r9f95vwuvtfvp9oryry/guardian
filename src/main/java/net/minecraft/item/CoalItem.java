package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class CoalItem extends Item {
    public CoalItem() {
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return Lists.newArrayList("coal", "charcoal");
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return var1.getMetadata() == 1 ? "item.charcoal" : "item.coal";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }
}


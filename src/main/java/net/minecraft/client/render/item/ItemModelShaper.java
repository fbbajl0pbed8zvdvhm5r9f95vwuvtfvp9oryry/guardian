package net.minecraft.client.render.item;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class ItemModelShaper {
    private final Map models = Maps.newHashMap();
    private final Map modelCache = Maps.newHashMap();
    private final Map modelProviders = Maps.newHashMap();
    private final ModelManager manager;

    public ItemModelShaper(ModelManager var1) {
        this.manager = var1;
    }

    public TextureAtlasSprite getParticleIcon(Item var1, int var2) {
        BakedModel var3 = this.getModel(var1, var2);
        if (var3 == null) {
            if (var1 == Items.POTION) {
                return this.manager.getBlocksAtlas().getSprite("minecraft:items/potion_bottle_splash");
            }

            var3 = this.manager.getMissingModel();
        }

        return var3.getParticleIcon();
    }

    public BakedModel getModel(ItemStack var1) {
        Item var2 = var1.getItem();
        BakedModel var3 = this.getModel(var2, this.getModelMetadata(var1));
        if (var3 == null) {
            ItemModelProvider var4 = (ItemModelProvider)this.modelProviders.get(var2);
            if (var4 != null) {
                var3 = this.manager.getModel(var4.provide(var1));
            }
        }

        if (var3 == null) {
            var3 = this.manager.getMissingModel();
        }

        return var3;
    }

    protected int getModelMetadata(ItemStack var1) {
        return var1.isDamageable() ? 0 : var1.getMetadata();
    }

    protected BakedModel getModel(Item var1, int var2) {
        return (BakedModel)this.modelCache.get(this.index(var1, var2));
    }

    private int index(Item var1, int var2) {
        return Item.getId(var1) << 16 | var2;
    }

    public void register(Item var1, int var2, ModelIdentifier var3) {
        this.models.put(this.index(var1, var2), var3);
        this.modelCache.put(this.index(var1, var2), this.manager.getModel(var3));
    }

    public void register(Item var1, ItemModelProvider var2) {
        this.modelProviders.put(var1, var2);
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Entry var2 : this.models.entrySet()) {
            this.modelCache.put(var2.getKey(), this.manager.getModel((ModelIdentifier)var2.getValue()));
        }
    }
}


package net.minecraft.client.search;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_46916402;

@Environment(EnvType.CLIENT)
public class SearchRegistry implements ResourceReloadListener {
    public static final SearchRegistry.Key<ItemStack> CREATIVE_NAMES = new SearchRegistry.Key<>();
    public static final SearchRegistry.Key<ItemStack> f_61090001 = new SearchRegistry.Key<>();
    public static final SearchRegistry.Key<RecipeCollection> RECIPE_COLLECTIONS = new SearchRegistry.Key<>();
    private final Map<SearchRegistry.Key<?>, C_46916402<?>> searchTrees = Maps.newHashMap();

    @Override
    public void reload(ResourceManager resourceManager) {
        for (C_46916402<?> c_46916402 : this.searchTrees.values()) {
            c_46916402.reload();
        }
    }

    public <T> void register(SearchRegistry.Key<T> key, C_46916402<T> c_46916402) {
        this.searchTrees.put(key, c_46916402);
    }

    public <T> C_46916402<T> getTree(SearchRegistry.Key<T> key) {
        return (C_46916402<T>)this.searchTrees.get(key);
    }

    @Environment(EnvType.CLIENT)
    public static class Key<T> {
    }
}


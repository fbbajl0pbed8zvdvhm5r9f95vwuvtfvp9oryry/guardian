package net.minecraft.client.search;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SearchRegistry implements ResourceReloadListener {
    public static final SearchRegistry.Key<ItemStack> CREATIVE_NAMES = new SearchRegistry.Key<>();
    public static final SearchRegistry.Key<RecipeCollection> RECIPE_COLLECTIONS = new SearchRegistry.Key<>();
    private final Map<SearchRegistry.Key<?>, ReloadableIdSearchTree<?>> searchTrees = Maps.newHashMap();

    @Override
    public void reload(ResourceManager resourceManager) {
        for (ReloadableIdSearchTree<?> reloadableIdSearchTree : this.searchTrees.values()) {
            reloadableIdSearchTree.reload();
        }
    }

    public <T> void register(SearchRegistry.Key<T> key, ReloadableIdSearchTree<T> reloadableIdSearchTree) {
        this.searchTrees.put(key, reloadableIdSearchTree);
    }

    public <T> SearchTree<T> getTree(SearchRegistry.Key<T> key) {
        return (SearchTree<T>)this.searchTrees.get(key);
    }

    @Environment(EnvType.CLIENT)
    public static class Key<T> {
    }
}


package net.minecraft.resource.manager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.pack.Pack;
import net.minecraft.unmapped.C_17695012;

public interface ReloadableResourceManager extends ResourceManager {
    void reload(List<Pack> list);

    @Environment(EnvType.CLIENT)
    default C_17695012 m_66218603() {
        return this.m_24284863(null);
    }

    @Environment(EnvType.CLIENT)
    C_17695012 m_24284863(@Nullable CompletableFuture<Void> completableFuture);

    default C_17695012 m_24496797() {
        return this.m_73356589(null);
    }

    C_17695012 m_73356589(@Nullable CompletableFuture<Void> completableFuture);

    void addListener(ResourceReloadListener<?> resourceReloadListener);
}


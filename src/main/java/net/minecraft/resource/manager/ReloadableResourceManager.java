package net.minecraft.resource.manager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.pack.Pack;
import net.minecraft.unmapped.C_3804018;

public interface ReloadableResourceManager extends ResourceManager {
    void reload(List<Pack> list);

    @Environment(EnvType.CLIENT)
    default C_3804018 m_8648468() {
        return this.m_1522584(null);
    }

    @Environment(EnvType.CLIENT)
    C_3804018 m_1522584(@Nullable CompletableFuture<Void> completableFuture);

    default C_3804018 m_1479933() {
        return this.m_1631674(null);
    }

    C_3804018 m_1631674(@Nullable CompletableFuture<Void> completableFuture);

    void addListener(ResourceReloadListener<?> resourceReloadListener);
}


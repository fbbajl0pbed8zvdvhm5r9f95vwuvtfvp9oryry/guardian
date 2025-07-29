package net.minecraft.util;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.PlayerConfigEntry;

public interface NameToIdCache {
    default void add(GameProfile profile) {
        this.add(new PlayerConfigEntry(profile));
    }

    void add(PlayerConfigEntry player);

    Optional<PlayerConfigEntry> findByName(String name);

    CompletableFuture<Optional<PlayerConfigEntry>> findByNameAsync(String name);

    Optional<PlayerConfigEntry> getByUuid(UUID uuid);

    void setOfflineMode(boolean offlineMode);

    void save();
}


package net.minecraft;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.util.NameToIdCache;

class class_6306$class_11706 implements NameToIdCache {
    private final Set<PlayerConfigEntry> field_61883 = new HashSet<>();

    @Override
    public void add(PlayerConfigEntry player) {
        this.field_61883.add(player);
    }

    @Override
    public Optional<PlayerConfigEntry> findByName(String name) {
        return this.field_61883
            .stream()
            .filter(playerConfigEntry -> playerConfigEntry.name().equals(name))
            .findFirst()
            .or(() -> Optional.of(PlayerConfigEntry.method_72371(name)));
    }

    @Override
    public CompletableFuture<Optional<PlayerConfigEntry>> findByNameAsync(String name) {
        return CompletableFuture.completedFuture(this.findByName(name));
    }

    @Override
    public Optional<PlayerConfigEntry> getByUuid(UUID uuid) {
        return this.field_61883.stream().filter(playerConfigEntry -> playerConfigEntry.id().equals(uuid)).findFirst();
    }

    @Override
    public void setOfflineMode(boolean offlineMode) {
    }

    @Override
    public void save() {
    }
}


package net.minecraft.server.players;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface UserNameToIdResolver {
    default void add(GameProfile gameProfile) {
        this.add(new NameAndId(gameProfile));
    }

    void add(NameAndId nameAndId);

    Optional<NameAndId> get(String string);

    CompletableFuture<Optional<NameAndId>> getAsync(String string);

    Optional<NameAndId> get(UUID uUID);

    void resolveOfflineUsers(boolean bl);

    void save();
}


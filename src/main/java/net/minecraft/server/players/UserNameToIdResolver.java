package net.minecraft.server.players;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;

public interface UserNameToIdResolver {
    default void add(GameProfile gameProfile) {
        this.add(new NameAndId(gameProfile));
    }

    void add(NameAndId nameAndId);

    Optional<NameAndId> get(String string);

    Optional<NameAndId> get(UUID uUID);

    void resolveOfflineUsers(boolean bl);

    void save();
}


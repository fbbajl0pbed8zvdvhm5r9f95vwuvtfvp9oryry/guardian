package net.minecraft.network.chat;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record ChatSender(UUID profileId, @Nullable ProfilePublicKey profilePublicKey) {
    public static final ChatSender SYSTEM;

    public ChatSender(UUID uUID, @Nullable ProfilePublicKey profilePublicKey) {
        this.profileId = uUID;
        this.profilePublicKey = profilePublicKey;
    }

    public boolean isSystem() {
        return SYSTEM.equals(this);
    }

    public UUID profileId() {
        return this.profileId;
    }

    @Nullable
    public ProfilePublicKey profilePublicKey() {
        return this.profilePublicKey;
    }

    static {
        SYSTEM = new ChatSender(Util.NIL_UUID, (ProfilePublicKey)null);
    }
}


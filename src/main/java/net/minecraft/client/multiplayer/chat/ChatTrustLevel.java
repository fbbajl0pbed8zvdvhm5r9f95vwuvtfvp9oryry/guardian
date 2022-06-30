package net.minecraft.client.multiplayer.chat;

import java.time.Instant;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.world.entity.player.ProfilePublicKey;

@Environment(EnvType.CLIENT)
public enum ChatTrustLevel {
    SECURE,
    MODIFIED,
    NOT_SECURE,
    UNKNOWN;

    public static ChatTrustLevel evaluate(PlayerChatMessage playerChatMessage, Component component, @Nullable PlayerInfo playerInfo) {
        if (playerChatMessage.hasExpiredClient(Instant.now())) {
            return NOT_SECURE;
        } else {
            ProfilePublicKey profilePublicKey = (ProfilePublicKey)Util.mapNullable(playerInfo, PlayerInfo::getProfilePublicKey);
            if (profilePublicKey != null && playerChatMessage.verify(profilePublicKey)) {
                if (playerChatMessage.unsignedContent().isPresent()) {
                    return MODIFIED;
                } else {
                    return !component.contains(playerChatMessage.signedContent()) ? MODIFIED : SECURE;
                }
            } else {
                return NOT_SECURE;
            }
        }
    }

    public boolean isNotSecure() {
        return this == NOT_SECURE;
    }

    @Nullable
    public GuiMessageTag createTag(PlayerChatMessage playerChatMessage) {
        GuiMessageTag var10000;
        switch (this) {
            case MODIFIED:
                var10000 = GuiMessageTag.chatModified(playerChatMessage.signedContent());
                break;
            case NOT_SECURE:
                var10000 = GuiMessageTag.chatNotSecure();
                break;
            default:
                var10000 = null;
        }

        return var10000;
    }
}


package net.minecraft.client.multiplayer.chat;

import java.time.Instant;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;

@Environment(EnvType.CLIENT)
public enum ChatTrustLevel {
    SECURE,
    MODIFIED,
    NOT_SECURE;

    public static ChatTrustLevel evaluate(PlayerChatMessage playerChatMessage, Component component, @Nullable PlayerInfo playerInfo, Instant instant) {
        if (playerChatMessage.hasExpiredClient(instant)) {
            return NOT_SECURE;
        } else if (playerInfo != null && playerInfo.getMessageValidator().validateMessage(playerChatMessage)) {
            if (playerChatMessage.unsignedContent().isPresent()) {
                return MODIFIED;
            } else {
                return !component.contains(playerChatMessage.signedContent().decorated()) ? MODIFIED : SECURE;
            }
        } else {
            return NOT_SECURE;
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
                var10000 = GuiMessageTag.chatModified(playerChatMessage.signedContent().plain());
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


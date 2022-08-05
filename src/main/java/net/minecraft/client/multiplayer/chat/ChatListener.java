package net.minecraft.client.multiplayer.chat;

import com.google.common.collect.Queues;
import com.mojang.authlib.GameProfile;
import java.time.Instant;
import java.util.Deque;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSigner;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.SignedMessageHeader;
import net.minecraft.network.chat.SignedMessageValidator;
import net.minecraft.util.StringDecomposer;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ChatListener {
    private static final Component CHAT_VALIDATION_FAILED_ERROR = Component.translatable("multiplayer.disconnect.chat_validation_failed");
    private final Minecraft minecraft;
    private final Deque<ChatListener.Message> delayedMessageQueue = Queues.newArrayDeque();
    private long messageDelay;
    private long previousMessageTime;

    public ChatListener(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void tick() {
        if (this.messageDelay != 0L) {
            if (Util.getMillis() >= this.previousMessageTime + this.messageDelay) {
                ChatListener.Message message = this.delayedMessageQueue.poll();

                while (message != null && !message.accept()) {
                    message = this.delayedMessageQueue.poll();
                }
            }
        }
    }

    public void setMessageDelay(double delaySeconds) {
        long l = (long)(delaySeconds * 1000.0);
        if (l == 0L && this.messageDelay > 0L) {
            this.delayedMessageQueue.forEach(ChatListener.Message::accept);
            this.delayedMessageQueue.clear();
        }

        this.messageDelay = l;
    }

    public void acceptNextDelayedMessage() {
        this.delayedMessageQueue.remove().accept();
    }

    public long queueSize() {
        return this.delayedMessageQueue.stream().filter(ChatListener.Message::isVisible).count();
    }

    public void clearQueue() {
        this.delayedMessageQueue.forEach(message -> {
            message.remove();
            message.accept();
        });
        this.delayedMessageQueue.clear();
    }

    public boolean removeFromDelayedMessageQueue(MessageSignature signature) {
        for (ChatListener.Message message : this.delayedMessageQueue) {
            if (message.removeIfSignatureMatches(signature)) {
                return true;
            }
        }

        return false;
    }

    private boolean willDelayMessages() {
        return this.messageDelay > 0L && Util.getMillis() < this.previousMessageTime + this.messageDelay;
    }

    private void handleMessage(ChatListener.Message message) {
        if (this.willDelayMessages()) {
            this.delayedMessageQueue.add(message);
        } else {
            message.accept();
        }
    }

    /**
     * Called whenever a player chat message is received from the server.
     */
    public void handleChatMessage(final PlayerChatMessage chatMessage, final ChatType.Bound boundChatType) {
        final boolean bl = this.minecraft.options.onlyShowSecureChat().get();
        final PlayerChatMessage playerChatMessage = bl ? chatMessage.removeUnsignedContent() : chatMessage;
        final Component component = boundChatType.decorate(playerChatMessage.serverContent());
        MessageSigner messageSigner = chatMessage.signer();
        if (!messageSigner.isSystem()) {
            final PlayerInfo playerInfo = this.resolveSenderPlayer(messageSigner.profileId());
            final Instant instant = Instant.now();
            this.handleMessage(new ChatListener.Message() {
                private boolean removed;

                @Override
                public boolean accept() {
                    if (this.removed) {
                        byte[] bs = chatMessage.signedBody().hash().asBytes();
                        ChatListener.this.processPlayerChatHeader(chatMessage.signedHeader(), chatMessage.headerSignature(), bs);
                        return false;
                    } else {
                        return ChatListener.this.processPlayerChatMessage(boundChatType, chatMessage, component, playerInfo, bl, instant);
                    }
                }

                @Override
                public boolean removeIfSignatureMatches(MessageSignature signature) {
                    if (chatMessage.headerSignature().equals(signature)) {
                        this.removed = true;
                        return true;
                    } else {
                        return false;
                    }
                }

                @Override
                public void remove() {
                    this.removed = true;
                }

                @Override
                public boolean isVisible() {
                    return !this.removed;
                }
            });
        } else {
            this.handleMessage(new ChatListener.Message() {
                @Override
                public boolean accept() {
                    return ChatListener.this.processNonPlayerChatMessage(boundChatType, playerChatMessage, component);
                }

                @Override
                public boolean isVisible() {
                    return true;
                }
            });
        }
    }

    public void handleChatHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
        this.handleMessage(() -> this.processPlayerChatHeader(header, headerSignature, bodyDigest));
    }

    boolean processPlayerChatMessage(
        ChatType.Bound boundChatType,
        PlayerChatMessage chatMessage,
        Component decoratedServerContent,
        @Nullable PlayerInfo playerInfo,
        boolean onlyShowSecureChat,
        Instant timestamp
    ) {
        boolean bl = this.showMessageToPlayer(boundChatType, chatMessage, decoratedServerContent, playerInfo, onlyShowSecureChat, timestamp);
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.markMessageAsProcessed(chatMessage, bl);
        }

        return bl;
    }

    private boolean showMessageToPlayer(
        ChatType.Bound boundChatType,
        PlayerChatMessage chatMessage,
        Component decoratedServerContent,
        @Nullable PlayerInfo playerInfo,
        boolean onlyShowSecureChat,
        Instant timestamp
    ) {
        ChatTrustLevel chatTrustLevel = this.evaluateTrustLevel(chatMessage, decoratedServerContent, playerInfo, timestamp);
        if (chatTrustLevel == ChatTrustLevel.BROKEN_CHAIN) {
            this.onChatChainBroken();
            return true;
        }

        if (onlyShowSecureChat && chatTrustLevel.isNotSecure()) {
            return false;
        }

        if (!this.minecraft.isBlocked(chatMessage.signer().profileId()) && !chatMessage.isFullyFiltered()) {
            GuiMessageTag guiMessageTag = chatTrustLevel.createTag(chatMessage);
            MessageSignature messageSignature = chatMessage.headerSignature();
            FilterMask filterMask = chatMessage.filterMask();
            if (filterMask.isEmpty()) {
                this.minecraft.gui.getChat().addMessage(decoratedServerContent, messageSignature, guiMessageTag);
                this.narrateChatMessage(boundChatType, chatMessage.serverContent());
            } else {
                Component component = filterMask.apply(chatMessage.signedContent());
                if (component != null) {
                    this.minecraft.gui.getChat().addMessage(boundChatType.decorate(component), messageSignature, guiMessageTag);
                    this.narrateChatMessage(boundChatType, component);
                }
            }

            this.logPlayerMessage(chatMessage, boundChatType, playerInfo, chatTrustLevel);
            this.previousMessageTime = Util.getMillis();
            return true;
        } else {
            return false;
        }
    }

    boolean processNonPlayerChatMessage(ChatType.Bound boundChatType, PlayerChatMessage chatMessage, Component decoratedServerContent) {
        this.minecraft.gui.getChat().addMessage(decoratedServerContent);
        this.narrateChatMessage(boundChatType, chatMessage.serverContent());
        this.logSystemMessage(decoratedServerContent, chatMessage.timeStamp());
        this.previousMessageTime = Util.getMillis();
        return true;
    }

    boolean processPlayerChatHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
        PlayerInfo playerInfo = this.resolveSenderPlayer(header.sender());
        if (playerInfo != null) {
            SignedMessageValidator.State state = playerInfo.getMessageValidator().validateHeader(header, headerSignature, bodyDigest);
            if (state == SignedMessageValidator.State.BROKEN_CHAIN) {
                this.onChatChainBroken();
                return true;
            }
        }

        this.logPlayerHeader(header, headerSignature, bodyDigest);
        return false;
    }

    private void onChatChainBroken() {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.getConnection().disconnect(CHAT_VALIDATION_FAILED_ERROR);
        }
    }

    private void narrateChatMessage(ChatType.Bound boundChatType, Component message) {
        this.minecraft.getNarrator().sayChatNow(() -> boundChatType.decorateNarration(message));
    }

    private ChatTrustLevel evaluateTrustLevel(
        PlayerChatMessage chatMessage, Component decoratedServerContent, @Nullable PlayerInfo playerInfo, Instant timestamp
    ) {
        return this.isSenderLocalPlayer(chatMessage.signer().profileId())
            ? ChatTrustLevel.SECURE
            : ChatTrustLevel.evaluate(chatMessage, decoratedServerContent, playerInfo, timestamp);
    }

    private void logPlayerMessage(PlayerChatMessage message, ChatType.Bound boundChatType, @Nullable PlayerInfo playerInfo, ChatTrustLevel trustLevel) {
        GameProfile gameProfile;
        if (playerInfo != null) {
            gameProfile = playerInfo.getProfile();
        } else {
            gameProfile = new GameProfile(message.signer().profileId(), boundChatType.name().getString());
        }

        ChatLog chatLog = this.minecraft.getReportingContext().chatLog();
        chatLog.push(LoggedChatMessage.player(gameProfile, boundChatType.name(), message, trustLevel));
    }

    private void logSystemMessage(Component message, Instant timestamp) {
        ChatLog chatLog = this.minecraft.getReportingContext().chatLog();
        chatLog.push(LoggedChatMessage.system(message, timestamp));
    }

    private void logPlayerHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
        ChatLog chatLog = this.minecraft.getReportingContext().chatLog();
        chatLog.push(LoggedChatMessageLink.header(header, headerSignature, bodyDigest));
    }

    @Nullable
    private PlayerInfo resolveSenderPlayer(UUID sender) {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        return clientPacketListener != null ? clientPacketListener.getPlayerInfo(sender) : null;
    }

    public void handleSystemMessage(Component message, boolean isOverlay) {
        if (!this.minecraft.options.hideMatchedNames().get() || !this.minecraft.isBlocked(this.guessChatUUID(message))) {
            if (isOverlay) {
                this.minecraft.gui.setOverlayMessage(message, false);
            } else {
                this.minecraft.gui.getChat().addMessage(message);
                this.logSystemMessage(message, Instant.now());
            }

            this.minecraft.getNarrator().sayNow(message);
        }
    }

    private UUID guessChatUUID(Component message) {
        String string = StringDecomposer.getPlainText(message);
        String string2 = StringUtils.substringBetween(string, "<", ">");
        return string2 == null ? Util.NIL_UUID : this.minecraft.getPlayerSocialManager().getDiscoveredUUID(string2);
    }

    private boolean isSenderLocalPlayer(UUID sender) {
        if (this.minecraft.isLocalServer() && this.minecraft.player != null) {
            UUID uUID = this.minecraft.player.getGameProfile().getId();
            return uUID.equals(sender);
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    interface Message {
        default boolean removeIfSignatureMatches(MessageSignature signature) {
            return false;
        }

        default void remove() {
        }

        boolean accept();

        default boolean isVisible() {
            return false;
        }
    }
}


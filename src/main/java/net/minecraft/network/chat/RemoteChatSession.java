package net.minecraft.network.chat;

import com.mojang.authlib.GameProfile;
import java.time.Duration;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record RemoteChatSession(UUID sessionId, @Nullable ProfilePublicKey profilePublicKey) {
    public static final RemoteChatSession UNVERIFIED;

    public RemoteChatSession(UUID uUID, @Nullable ProfilePublicKey profilePublicKey) {
        this.sessionId = uUID;
        this.profilePublicKey = profilePublicKey;
    }

    public SignedMessageValidator createMessageValidator() {
        return (SignedMessageValidator)(this.profilePublicKey != null ? new SignedMessageValidator.KeyBased(this.profilePublicKey.createSignatureValidator()) : SignedMessageValidator.ACCEPT_UNSIGNED);
    }

    public SignedMessageChain.Decoder createMessageDecoder(UUID uUID) {
        return this.profilePublicKey != null ? (new SignedMessageChain(uUID, this.sessionId)).decoder(this.profilePublicKey) : SignedMessageChain.Decoder.unsigned(uUID);
    }

    public Data asData() {
        return new Data(this.sessionId, (ProfilePublicKey.Data)Util.mapNullable(this.profilePublicKey, ProfilePublicKey::data));
    }

    public boolean verifiable() {
        return this.profilePublicKey != null;
    }

    public UUID sessionId() {
        return this.sessionId;
    }

    @Nullable
    public ProfilePublicKey profilePublicKey() {
        return this.profilePublicKey;
    }

    static {
        UNVERIFIED = new RemoteChatSession(Util.NIL_UUID, (ProfilePublicKey)null);
    }

    public static record Data(UUID sessionId, @Nullable ProfilePublicKey.Data profilePublicKey) {
        public static final Data UNVERIFIED;

        public Data(UUID uUID, @Nullable ProfilePublicKey.Data data) {
            this.sessionId = uUID;
            this.profilePublicKey = data;
        }

        public static Data read(FriendlyByteBuf friendlyByteBuf) {
            return new Data(friendlyByteBuf.readUUID(), (ProfilePublicKey.Data)friendlyByteBuf.readNullable(ProfilePublicKey.Data::new));
        }

        public static void write(FriendlyByteBuf friendlyByteBuf, Data data) {
            friendlyByteBuf.writeUUID(data.sessionId);
            friendlyByteBuf.writeNullable(data.profilePublicKey, (friendlyByteBufx, datax) -> {
                datax.write(friendlyByteBufx);
            });
        }

        public RemoteChatSession validate(GameProfile gameProfile, SignatureValidator signatureValidator, Duration duration) throws ProfilePublicKey.ValidationException {
            return this.profilePublicKey == null ? RemoteChatSession.UNVERIFIED : new RemoteChatSession(this.sessionId, ProfilePublicKey.createValidated(signatureValidator, gameProfile.getId(), this.profilePublicKey, duration));
        }

        public UUID sessionId() {
            return this.sessionId;
        }

        @Nullable
        public ProfilePublicKey.Data profilePublicKey() {
            return this.profilePublicKey;
        }

        static {
            UNVERIFIED = RemoteChatSession.UNVERIFIED.asData();
        }
    }
}


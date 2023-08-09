package net.minecraft.network.chat;

import com.mojang.authlib.GameProfile;
import java.time.Duration;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record RemoteChatSession(UUID sessionId, ProfilePublicKey profilePublicKey) {
    public RemoteChatSession(UUID uUID, ProfilePublicKey profilePublicKey) {
        this.sessionId = uUID;
        this.profilePublicKey = profilePublicKey;
    }

    public SignedMessageValidator createMessageValidator(Duration duration) {
        return new SignedMessageValidator.KeyBased(this.profilePublicKey.createSignatureValidator(), () -> {
            return this.profilePublicKey.data().hasExpired(duration);
        });
    }

    public SignedMessageChain.Decoder createMessageDecoder(UUID uUID) {
        return (new SignedMessageChain(uUID, this.sessionId)).decoder(this.profilePublicKey);
    }

    public Data asData() {
        return new Data(this.sessionId, this.profilePublicKey.data());
    }

    public boolean hasExpired() {
        return this.profilePublicKey.data().hasExpired();
    }

    public UUID sessionId() {
        return this.sessionId;
    }

    public ProfilePublicKey profilePublicKey() {
        return this.profilePublicKey;
    }

    public static record Data(UUID sessionId, ProfilePublicKey.Data profilePublicKey) {
        public Data(UUID uUID, ProfilePublicKey.Data data) {
            this.sessionId = uUID;
            this.profilePublicKey = data;
        }

        public static Data read(FriendlyByteBuf friendlyByteBuf) {
            return new Data(friendlyByteBuf.readUUID(), new ProfilePublicKey.Data(friendlyByteBuf));
        }

        public static void write(FriendlyByteBuf friendlyByteBuf, Data data) {
            friendlyByteBuf.writeUUID(data.sessionId);
            data.profilePublicKey.write(friendlyByteBuf);
        }

        public RemoteChatSession validate(GameProfile gameProfile, SignatureValidator signatureValidator) throws ProfilePublicKey.ValidationException {
            return new RemoteChatSession(this.sessionId, ProfilePublicKey.createValidated(signatureValidator, gameProfile.getId(), this.profilePublicKey));
        }

        public UUID sessionId() {
            return this.sessionId;
        }

        public ProfilePublicKey.Data profilePublicKey() {
            return this.profilePublicKey;
        }
    }
}


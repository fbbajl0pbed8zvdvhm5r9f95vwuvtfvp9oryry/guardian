package net.minecraft.network.message;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import javax.annotation.Nullable;
import net.minecraft.class_7638$class_10943;

/**
 * A class that validates the clients' message acknowledgment.
 * 
 * <p>When clients receive or send messages, they send "acknowledgments" to the server,
 * containing messages they've last seen or received. If there are too many messages
 * waiting for message acknowledgments (more than {@value
 * net.minecraft.server.network.ServerPlayNetworkHandler#MAX_PENDING_ACKNOWLEDGMENTS}),
 * or if the acknowledgment is incorrect, the client will be disconnected.
 */
public class AcknowledgmentValidator {
    private final int size;
    private final ObjectList<AcknowledgedMessage> messages = new ObjectArrayList<>();
    @Nullable
    private MessageSignatureData lastSignature;

    public AcknowledgmentValidator(int size) {
        this.size = size;

        for (int i = 0; i < size; i++) {
            this.messages.add(null);
        }
    }

    public void addPending(MessageSignatureData signature) {
        if (!signature.equals(this.lastSignature)) {
            this.messages.add(new AcknowledgedMessage(signature, true));
            this.lastSignature = signature;
        }
    }

    public int getMessageCount() {
        return this.messages.size();
    }

    public void removeUntil(int index) throws class_7638$class_10943 {
        int i = this.messages.size() - this.size;
        if (index >= 0 && index <= i) {
            this.messages.removeElements(0, index);
        } else {
            throw new class_7638$class_10943("Advanced last seen window by " + index + " messages, but expected at most " + i);
        }
    }

    public LastSeenMessageList validate(LastSeenMessageList.Acknowledgment acknowledgment) throws class_7638$class_10943 {
        this.removeUntil(acknowledgment.offset());
        ObjectList<MessageSignatureData> objectList = new ObjectArrayList<>(acknowledgment.acknowledged().cardinality());
        if (acknowledgment.acknowledged().length() > this.size) {
            throw new class_7638$class_10943(
                "Last seen update contained " + acknowledgment.acknowledged().length() + " messages, but maximum window size is " + this.size
            );
        }

        for (int i = 0; i < this.size; i++) {
            boolean bl = acknowledgment.acknowledged().get(i);
            AcknowledgedMessage acknowledgedMessage = this.messages.get(i);
            if (bl) {
                if (acknowledgedMessage == null) {
                    throw new class_7638$class_10943("Last seen update acknowledged unknown or previously ignored message at index " + i);
                }

                this.messages.set(i, acknowledgedMessage.unmarkAsPending());
                objectList.add(acknowledgedMessage.signature());
            } else {
                if (acknowledgedMessage != null && !acknowledgedMessage.pending()) {
                    throw new class_7638$class_10943(
                        "Last seen update ignored previously acknowledged message at index " + i + " and signature " + acknowledgedMessage.signature()
                    );
                }

                this.messages.set(i, null);
            }
        }

        LastSeenMessageList lastSeenMessageList = new LastSeenMessageList(objectList);
        if (!acknowledgment.method_68856(lastSeenMessageList)) {
            throw new class_7638$class_10943("Checksum mismatch on last seen update: the client and server must have desynced");
        } else {
            return lastSeenMessageList;
        }
    }
}


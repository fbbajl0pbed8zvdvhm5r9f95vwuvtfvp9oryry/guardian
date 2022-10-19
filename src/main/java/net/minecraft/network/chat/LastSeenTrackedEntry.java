package net.minecraft.network.chat;

public record LastSeenTrackedEntry(MessageSignature signature, boolean pending) {
    public LastSeenTrackedEntry(MessageSignature messageSignature, boolean bl) {
        this.signature = messageSignature;
        this.pending = bl;
    }

    public LastSeenTrackedEntry acknowledge() {
        return this.pending ? new LastSeenTrackedEntry(this.signature, false) : this;
    }

    public MessageSignature signature() {
        return this.signature;
    }

    public boolean pending() {
        return this.pending;
    }
}


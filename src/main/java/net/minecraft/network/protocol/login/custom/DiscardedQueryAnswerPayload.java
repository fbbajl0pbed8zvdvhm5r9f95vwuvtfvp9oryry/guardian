package net.minecraft.network.protocol.login.custom;

import net.minecraft.network.FriendlyByteBuf;

public final class DiscardedQueryAnswerPayload extends Record implements CustomQueryAnswerPayload {
    public static final DiscardedQueryAnswerPayload INSTANCE = new DiscardedQueryAnswerPayload();

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public final String toString() {
        return this.toString<invokedynamic>(this);
    }

    public final int hashCode() {
        return this.hashCode<invokedynamic>(this);
    }

    public final boolean equals(Object object) {
        return this.equals<invokedynamic>(this, object);
    }
}


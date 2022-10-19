package net.minecraft.commands.arguments;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignableCommand;

public record ArgumentSignatures(List<Entry> entries) {
    public static final ArgumentSignatures EMPTY = new ArgumentSignatures(List.of());
    private static final int MAX_ARGUMENT_COUNT = 8;
    private static final int MAX_ARGUMENT_NAME_LENGTH = 16;

    public ArgumentSignatures(FriendlyByteBuf friendlyByteBuf) {
        this((List)friendlyByteBuf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 8), Entry::new));
    }

    public ArgumentSignatures(List<Entry> list) {
        this.entries = list;
    }

    @Nullable
    public MessageSignature get(String string) {
        Iterator var2 = this.entries.iterator();

        Entry entry;
        do {
            if (!var2.hasNext()) {
                return null;
            }

            entry = (Entry)var2.next();
        } while(!entry.name.equals(string));

        return entry.signature;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.entries, (friendlyByteBufx, entry) -> {
            entry.write(friendlyByteBufx);
        });
    }

    public static ArgumentSignatures signCommand(SignableCommand<?> signableCommand, Signer signer) {
        List<Entry> list = signableCommand.arguments().stream().map((argument) -> {
            MessageSignature messageSignature = signer.sign(argument.value());
            return messageSignature != null ? new Entry(argument.name(), messageSignature) : null;
        }).filter(Objects::nonNull).toList();
        return new ArgumentSignatures(list);
    }

    public List<Entry> entries() {
        return this.entries;
    }

    public static record Entry(String name, MessageSignature signature) {
        public Entry(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUtf(16), MessageSignature.read(friendlyByteBuf));
        }

        public Entry(String string, MessageSignature messageSignature) {
            this.name = string;
            this.signature = messageSignature;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUtf(this.name, 16);
            MessageSignature.write(friendlyByteBuf, this.signature);
        }

        public String name() {
            return this.name;
        }

        public MessageSignature signature() {
            return this.signature;
        }
    }

    @FunctionalInterface
    public interface Signer {
        @Nullable
        MessageSignature sign(String var1);
    }
}


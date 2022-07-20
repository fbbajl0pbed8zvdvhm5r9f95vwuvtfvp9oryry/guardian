package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PreviewableCommand;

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

    public MessageSignature get(String string) {
        Iterator var2 = this.entries.iterator();

        Entry entry;
        do {
            if (!var2.hasNext()) {
                return MessageSignature.EMPTY;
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

    public static boolean hasSignableArguments(PreviewableCommand<?> previewableCommand) {
        return previewableCommand.arguments().stream().anyMatch((argument) -> {
            return argument.previewType() instanceof SignedArgument;
        });
    }

    public static ArgumentSignatures signCommand(PreviewableCommand<?> previewableCommand, Signer signer) {
        List<Entry> list = collectPlainSignableArguments(previewableCommand).stream().map((pair) -> {
            MessageSignature messageSignature = signer.sign((String)pair.getFirst(), (String)pair.getSecond());
            return new Entry((String)pair.getFirst(), messageSignature);
        }).toList();
        return new ArgumentSignatures(list);
    }

    public static List<Pair<String, String>> collectPlainSignableArguments(PreviewableCommand<?> previewableCommand) {
        List<Pair<String, String>> list = new ArrayList();
        Iterator var2 = previewableCommand.arguments().iterator();

        while(var2.hasNext()) {
            PreviewableCommand.Argument<?> argument = (PreviewableCommand.Argument)var2.next();
            PreviewedArgument var5 = argument.previewType();
            if (var5 instanceof SignedArgument<?> signedArgument) {
                String string = getSignableText(signedArgument, argument.parsedValue());
                list.add(Pair.of(argument.name(), string));
            }
        }

        return list;
    }

    private static <T> String getSignableText(SignedArgument<T> signedArgument, ParsedArgument<?, ?> parsedArgument) {
        return signedArgument.getSignableText(parsedArgument.getResult());
    }

    public List<Entry> entries() {
        return this.entries;
    }

    public static record Entry(String name, MessageSignature signature) {
        public Entry(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUtf(16), new MessageSignature(friendlyByteBuf));
        }

        public Entry(String string, MessageSignature messageSignature) {
            this.name = string;
            this.signature = messageSignature;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUtf(this.name, 16);
            this.signature.write(friendlyByteBuf);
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
        MessageSignature sign(String var1, String var2);
    }
}


package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PreviewableCommand;

public record ArgumentSignatures(List<ArgumentSignatures.Entry> entries) {
    public static final ArgumentSignatures EMPTY = new ArgumentSignatures(List.of());
    private static final int MAX_ARGUMENT_COUNT = 8;
    private static final int MAX_ARGUMENT_NAME_LENGTH = 16;

    public ArgumentSignatures(FriendlyByteBuf buffer) {
        this(buffer.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 8), ArgumentSignatures.Entry::new));
    }

    public MessageSignature get(String key) {
        for (ArgumentSignatures.Entry entry : this.entries) {
            if (entry.name.equals(key)) {
                return entry.signature;
            }
        }

        return MessageSignature.EMPTY;
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(this.entries, (friendlyByteBuf, entry) -> entry.write(friendlyByteBuf));
    }

    public static boolean hasSignableArguments(PreviewableCommand<?> command) {
        return command.arguments().stream().anyMatch(argument -> argument.previewType() instanceof SignedArgument);
    }

    public static ArgumentSignatures signCommand(PreviewableCommand<?> command, ArgumentSignatures.Signer signer) {
        List<ArgumentSignatures.Entry> list = collectPlainSignableArguments(command).stream().map(pair -> {
            MessageSignature messageSignature = signer.sign(pair.getFirst(), pair.getSecond());
            return new ArgumentSignatures.Entry(pair.getFirst(), messageSignature);
        }).toList();
        return new ArgumentSignatures(list);
    }

    public static List<Pair<String, String>> collectPlainSignableArguments(PreviewableCommand<?> command) {
        List<Pair<String, String>> list = new ArrayList<>();

        for (PreviewableCommand.Argument<?> argument : command.arguments()) {
            if (argument.previewType() instanceof SignedArgument<?> signedArgument) {
                String string = getSignableText(signedArgument, argument.parsedValue());
                list.add(Pair.of(argument.name(), string));
            }
        }

        return list;
    }

    private static <T> String getSignableText(SignedArgument<T> signedArgument, ParsedArgument<?, ?> parsedArgument) {
        return signedArgument.getSignableText((T)parsedArgument.getResult());
    }

    public record Entry(String name, MessageSignature signature) {
        public Entry(FriendlyByteBuf buffer) {
            this(buffer.readUtf(16), new MessageSignature(buffer));
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeUtf(this.name, 16);
            this.signature.write(buffer);
        }
    }

    @FunctionalInterface
    public interface Signer {
        MessageSignature sign(String argumentName, String argumentText);
    }
}


package net.minecraft.commands.arguments;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;

public record ArgumentSignatures(List<ArgumentSignatures.Entry> entries) {
    public static final ArgumentSignatures EMPTY = new ArgumentSignatures(List.of());
    private static final int MAX_ARGUMENT_COUNT = 8;
    private static final int MAX_ARGUMENT_NAME_LENGTH = 16;

    public ArgumentSignatures(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 8), ArgumentSignatures.Entry::new));
    }

    public MessageSignature get(String string) {
        for (ArgumentSignatures.Entry entry : this.entries) {
            if (entry.name.equals(string)) {
                return entry.signature;
            }
        }

        return MessageSignature.EMPTY;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.entries, (friendlyByteBufx, entry) -> entry.write(friendlyByteBufx));
    }

    public static boolean hasSignableArguments(ParseResults<?> parseResults) {
        CommandContextBuilder<?> commandContextBuilder = parseResults.getContext().getLastChild();

        for (ParsedCommandNode<?> parsedCommandNode : commandContextBuilder.getNodes()) {
            if (parsedCommandNode.getNode() instanceof ArgumentCommandNode<?, ?> argumentCommandNode && argumentCommandNode.getType() instanceof SignedArgument
                )
             {
                ParsedArgument<?, ?> parsedArgument = commandContextBuilder.getArguments().get(argumentCommandNode.getName());
                if (parsedArgument != null) {
                    return true;
                }
            }
        }

        return false;
    }

    public static ArgumentSignatures signCommand(CommandContextBuilder<?> commandContextBuilder, ArgumentSignatures.Signer signer) {
        List<ArgumentSignatures.Entry> list = collectLastChildPlainSignableArguments(commandContextBuilder).stream().map(pair -> {
            MessageSignature messageSignature = signer.sign(pair.getFirst(), pair.getSecond());
            return new ArgumentSignatures.Entry(pair.getFirst(), messageSignature);
        }).toList();
        return new ArgumentSignatures(list);
    }

    private static List<Pair<String, String>> collectLastChildPlainSignableArguments(CommandContextBuilder<?> commandContextBuilder) {
        CommandContextBuilder<?> commandContextBuilder2 = commandContextBuilder.getLastChild();
        List<Pair<String, String>> list = new ArrayList<>();

        for (ParsedCommandNode<?> parsedCommandNode : commandContextBuilder2.getNodes()) {
            if (parsedCommandNode.getNode() instanceof ArgumentCommandNode<?, ?> argumentCommandNode
                && argumentCommandNode.getType() instanceof SignedArgument<?> signedArgument) {
                ParsedArgument<?, ?> parsedArgument = commandContextBuilder2.getArguments().get(argumentCommandNode.getName());
                if (parsedArgument != null) {
                    String string = getSignableText(signedArgument, parsedArgument);
                    list.add(Pair.of(argumentCommandNode.getName(), string));
                }
            }
        }

        return list;
    }

    private static <T> String getSignableText(SignedArgument<T> signedArgument, ParsedArgument<?, ?> parsedArgument) {
        return signedArgument.getSignableText((T)parsedArgument.getResult());
    }

    public record Entry(String name, MessageSignature signature) {
        public Entry(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUtf(16), new MessageSignature(friendlyByteBuf));
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUtf(this.name, 16);
            this.signature.write(friendlyByteBuf);
        }
    }

    @FunctionalInterface
    public interface Signer {
        MessageSignature sign(String string, String string2);
    }
}


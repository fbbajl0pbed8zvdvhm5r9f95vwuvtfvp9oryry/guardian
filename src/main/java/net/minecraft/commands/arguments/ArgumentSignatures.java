package net.minecraft.commands.arguments;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;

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

    public static boolean hasSignableArguments(ParseResults<?> parseResults) {
        CommandContextBuilder<?> commandContextBuilder = parseResults.getContext().getLastChild();
        Iterator var2 = commandContextBuilder.getNodes().iterator();

        while(var2.hasNext()) {
            ParsedCommandNode<?> parsedCommandNode = (ParsedCommandNode)var2.next();
            CommandNode var5 = parsedCommandNode.getNode();
            if (var5 instanceof ArgumentCommandNode<?, ?> argumentCommandNode) {
                if (argumentCommandNode.getType() instanceof SignedArgument) {
                    ParsedArgument<?, ?> parsedArgument = (ParsedArgument)commandContextBuilder.getArguments().get(argumentCommandNode.getName());
                    if (parsedArgument != null) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static ArgumentSignatures signCommand(CommandContextBuilder<?> commandContextBuilder, Signer signer) {
        List<Entry> list = collectLastChildPlainSignableArguments(commandContextBuilder).stream().map((pair) -> {
            MessageSignature messageSignature = signer.sign((String)pair.getFirst(), (String)pair.getSecond());
            return new Entry((String)pair.getFirst(), messageSignature);
        }).toList();
        return new ArgumentSignatures(list);
    }

    private static List<Pair<String, String>> collectLastChildPlainSignableArguments(CommandContextBuilder<?> commandContextBuilder) {
        CommandContextBuilder<?> commandContextBuilder2 = commandContextBuilder.getLastChild();
        List<Pair<String, String>> list = new ArrayList();
        Iterator var3 = commandContextBuilder2.getNodes().iterator();

        while(var3.hasNext()) {
            ParsedCommandNode<?> parsedCommandNode = (ParsedCommandNode)var3.next();
            CommandNode var7 = parsedCommandNode.getNode();
            if (var7 instanceof ArgumentCommandNode<?, ?> argumentCommandNode) {
                ArgumentType var9 = argumentCommandNode.getType();
                if (var9 instanceof SignedArgument<?> signedArgument) {
                    ParsedArgument<?, ?> parsedArgument = (ParsedArgument)commandContextBuilder2.getArguments().get(argumentCommandNode.getName());
                    if (parsedArgument != null) {
                        String string = getSignableText(signedArgument, parsedArgument);
                        list.add(Pair.of(argumentCommandNode.getName(), string));
                    }
                }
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


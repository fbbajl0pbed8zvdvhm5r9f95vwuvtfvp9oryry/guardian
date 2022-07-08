package net.minecraft.commands.arguments;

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
import net.minecraft.network.chat.Component;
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

    public static ArgumentSignatures signCommand(CommandContextBuilder<?> commandContextBuilder, Signer signer) {
        List<Entry> list = collectLastChildPlainSignableComponents(commandContextBuilder).stream().map((pair) -> {
            MessageSignature messageSignature = signer.sign((String)pair.getFirst(), (Component)pair.getSecond());
            return new Entry((String)pair.getFirst(), messageSignature);
        }).toList();
        return new ArgumentSignatures(list);
    }

    private static List<Pair<String, Component>> collectLastChildPlainSignableComponents(CommandContextBuilder<?> commandContextBuilder) {
        CommandContextBuilder<?> commandContextBuilder2 = commandContextBuilder.getLastChild();
        List<Pair<String, Component>> list = new ArrayList();
        Iterator var3 = commandContextBuilder2.getNodes().iterator();

        while(var3.hasNext()) {
            ParsedCommandNode<?> parsedCommandNode = (ParsedCommandNode)var3.next();
            CommandNode var7 = parsedCommandNode.getNode();
            if (var7 instanceof ArgumentCommandNode<?, ?> argumentCommandNode) {
                ArgumentType var9 = argumentCommandNode.getType();
                if (var9 instanceof SignedArgument<?> signedArgument) {
                    ParsedArgument<?, ?> parsedArgument = (ParsedArgument)commandContextBuilder2.getArguments().get(argumentCommandNode.getName());
                    if (parsedArgument != null) {
                        Component component = getPlainComponentUnchecked(signedArgument, parsedArgument);
                        list.add(Pair.of(argumentCommandNode.getName(), component));
                    }
                }
            }
        }

        return list;
    }

    private static <T> Component getPlainComponentUnchecked(SignedArgument<T> signedArgument, ParsedArgument<?, ?> parsedArgument) {
        return signedArgument.getPlainSignableComponent(parsedArgument.getResult());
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
        MessageSignature sign(String var1, Component var2);
    }
}


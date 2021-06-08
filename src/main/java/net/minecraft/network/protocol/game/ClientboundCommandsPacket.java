package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import javax.annotation.Nullable;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener> {
    private static final byte MASK_TYPE = 3;
    private static final byte FLAG_EXECUTABLE = 4;
    private static final byte FLAG_REDIRECT = 8;
    private static final byte FLAG_CUSTOM_SUGGESTIONS = 16;
    private static final byte TYPE_ROOT = 0;
    private static final byte TYPE_LITERAL = 1;
    private static final byte TYPE_ARGUMENT = 2;
    private final RootCommandNode<SharedSuggestionProvider> root;

    public ClientboundCommandsPacket(RootCommandNode<SharedSuggestionProvider> root) {
        this.root = root;
    }

    public ClientboundCommandsPacket(FriendlyByteBuf buffer) {
        List<ClientboundCommandsPacket.Entry> list = buffer.readList(ClientboundCommandsPacket::readNode);
        resolveEntries(list);
        int i = buffer.readVarInt();
        this.root = (RootCommandNode<SharedSuggestionProvider>)list.get(i).node;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap = enumerateNodes(this.root);
        List<CommandNode<SharedSuggestionProvider>> list = getNodesInIdOrder(object2IntMap);
        buffer.writeCollection(list, (friendlyByteBuf, commandNode) -> writeNode(friendlyByteBuf, commandNode, object2IntMap));
        buffer.writeVarInt(object2IntMap.get(this.root));
    }

    private static void resolveEntries(List<ClientboundCommandsPacket.Entry> entries) {
        List<ClientboundCommandsPacket.Entry> list = Lists.newArrayList(entries);

        while (!list.isEmpty()) {
            boolean bl = list.removeIf(entry -> entry.build(entries));
            if (!bl) {
                throw new IllegalStateException("Server sent an impossible command tree");
            }
        }
    }

    private static Object2IntMap<CommandNode<SharedSuggestionProvider>> enumerateNodes(RootCommandNode<SharedSuggestionProvider> rootNode) {
        Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap = new Object2IntOpenHashMap<>();
        Queue<CommandNode<SharedSuggestionProvider>> queue = Queues.newArrayDeque();
        queue.add(rootNode);

        CommandNode<SharedSuggestionProvider> commandNode;
        while ((commandNode = queue.poll()) != null) {
            if (!object2IntMap.containsKey(commandNode)) {
                int i = object2IntMap.size();
                object2IntMap.put(commandNode, i);
                queue.addAll(commandNode.getChildren());
                if (commandNode.getRedirect() != null) {
                    queue.add(commandNode.getRedirect());
                }
            }
        }

        return object2IntMap;
    }

    private static List<CommandNode<SharedSuggestionProvider>> getNodesInIdOrder(Object2IntMap<CommandNode<SharedSuggestionProvider>> nodeToIdMap) {
        ObjectArrayList<CommandNode<SharedSuggestionProvider>> objectArrayList = new ObjectArrayList<>(nodeToIdMap.size());
        objectArrayList.size(nodeToIdMap.size());

        for (Object2IntMap.Entry<CommandNode<SharedSuggestionProvider>> entry : Object2IntMaps.fastIterable(nodeToIdMap)) {
            objectArrayList.set(entry.getIntValue(), entry.getKey());
        }

        return objectArrayList;
    }

    private static ClientboundCommandsPacket.Entry readNode(FriendlyByteBuf buffer) {
        byte b = buffer.readByte();
        int[] is = buffer.readVarIntArray();
        int i = (b & 8) != 0 ? buffer.readVarInt() : 0;
        ArgumentBuilder<SharedSuggestionProvider, ?> argumentBuilder = createBuilder(buffer, b);
        return new ClientboundCommandsPacket.Entry(argumentBuilder, b, i, is);
    }

    @Nullable
    private static ArgumentBuilder<SharedSuggestionProvider, ?> createBuilder(FriendlyByteBuf buffer, byte flags) {
        int i = flags & 3;
        if (i == 2) {
            String string = buffer.readUtf();
            ArgumentType<?> argumentType = ArgumentTypes.deserialize(buffer);
            if (argumentType == null) {
                return null;
            }

            RequiredArgumentBuilder<SharedSuggestionProvider, ?> requiredArgumentBuilder = RequiredArgumentBuilder.argument(string, argumentType);
            if ((flags & 16) != 0) {
                requiredArgumentBuilder.suggests(SuggestionProviders.getProvider(buffer.readResourceLocation()));
            }

            return requiredArgumentBuilder;
        } else {
            return i == 1 ? LiteralArgumentBuilder.literal(buffer.readUtf()) : null;
        }
    }

    private static void writeNode(
        FriendlyByteBuf buffer, CommandNode<SharedSuggestionProvider> node, Map<CommandNode<SharedSuggestionProvider>, Integer> nodeIds
    ) {
        byte b = 0;
        if (node.getRedirect() != null) {
            b = (byte)(b | 8);
        }

        if (node.getCommand() != null) {
            b = (byte)(b | 4);
        }

        if (node instanceof RootCommandNode) {
            b = (byte)(b | 0);
        } else if (node instanceof ArgumentCommandNode) {
            b = (byte)(b | 2);
            if (((ArgumentCommandNode)node).getCustomSuggestions() != null) {
                b = (byte)(b | 16);
            }
        } else {
            if (!(node instanceof LiteralCommandNode)) {
                throw new UnsupportedOperationException("Unknown node type " + node);
            }

            b = (byte)(b | 1);
        }

        buffer.writeByte(b);
        buffer.writeVarInt(node.getChildren().size());

        for (CommandNode<SharedSuggestionProvider> commandNode : node.getChildren()) {
            buffer.writeVarInt(nodeIds.get(commandNode));
        }

        if (node.getRedirect() != null) {
            buffer.writeVarInt(nodeIds.get(node.getRedirect()));
        }

        if (node instanceof ArgumentCommandNode<SharedSuggestionProvider, ?> argumentCommandNode) {
            buffer.writeUtf(argumentCommandNode.getName());
            ArgumentTypes.serialize(buffer, argumentCommandNode.getType());
            if (argumentCommandNode.getCustomSuggestions() != null) {
                buffer.writeResourceLocation(SuggestionProviders.getName(argumentCommandNode.getCustomSuggestions()));
            }
        } else if (node instanceof LiteralCommandNode) {
            buffer.writeUtf(((LiteralCommandNode)node).getLiteral());
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleCommands(this);
    }

    public RootCommandNode<SharedSuggestionProvider> getRoot() {
        return this.root;
    }

    static class Entry {
        @Nullable
        private final ArgumentBuilder<SharedSuggestionProvider, ?> builder;
        private final byte flags;
        private final int redirect;
        private final int[] children;
        @Nullable
        CommandNode<SharedSuggestionProvider> node;

        Entry(@Nullable ArgumentBuilder<SharedSuggestionProvider, ?> builder, byte flags, int redirect, int[] children) {
            this.builder = builder;
            this.flags = flags;
            this.redirect = redirect;
            this.children = children;
        }

        public boolean build(List<ClientboundCommandsPacket.Entry> entries) {
            if (this.node == null) {
                if (this.builder == null) {
                    this.node = new RootCommandNode<>();
                } else {
                    if ((this.flags & 8) != 0) {
                        if (entries.get(this.redirect).node == null) {
                            return false;
                        }

                        this.builder.redirect(entries.get(this.redirect).node);
                    }

                    if ((this.flags & 4) != 0) {
                        this.builder.executes(commandContext -> 0);
                    }

                    this.node = this.builder.build();
                }
            }

            for (int i : this.children) {
                if (entries.get(i).node == null) {
                    return false;
                }
            }

            for (int j : this.children) {
                CommandNode<SharedSuggestionProvider> commandNode = entries.get(j).node;
                if (!(commandNode instanceof RootCommandNode)) {
                    this.node.addChild(commandNode);
                }
            }

            return true;
        }
    }
}


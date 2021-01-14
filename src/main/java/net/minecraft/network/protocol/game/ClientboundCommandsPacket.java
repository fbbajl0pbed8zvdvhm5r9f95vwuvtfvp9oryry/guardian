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
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener> {
    private RootCommandNode<SharedSuggestionProvider> root;

    public ClientboundCommandsPacket() {
    }

    public ClientboundCommandsPacket(RootCommandNode<SharedSuggestionProvider> root) {
        this.root = root;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        ClientboundCommandsPacket.Entry[] entrys = new ClientboundCommandsPacket.Entry[friendlyByteBuf.readVarInt()];

        for (int i = 0; i < entrys.length; i++) {
            entrys[i] = readNode(friendlyByteBuf);
        }

        resolveEntries(entrys);
        this.root = (RootCommandNode<SharedSuggestionProvider>)entrys[friendlyByteBuf.readVarInt()].node;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap = enumerateNodes(this.root);
        CommandNode<SharedSuggestionProvider>[] commandNodes = getNodesInIdOrder(object2IntMap);
        buffer.writeVarInt(commandNodes.length);

        for (CommandNode<SharedSuggestionProvider> commandNode : commandNodes) {
            writeNode(buffer, commandNode, object2IntMap);
        }

        buffer.writeVarInt(object2IntMap.get(this.root));
    }

    private static void resolveEntries(ClientboundCommandsPacket.Entry[] entrys) {
        List<ClientboundCommandsPacket.Entry> list = Lists.newArrayList(entrys);

        while (!list.isEmpty()) {
            boolean bl = list.removeIf(entry -> entry.build(entrys));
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

    private static CommandNode<SharedSuggestionProvider>[] getNodesInIdOrder(Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap) {
        CommandNode<SharedSuggestionProvider>[] commandNodes = new CommandNode[object2IntMap.size()];

        for (Object2IntMap.Entry<CommandNode<SharedSuggestionProvider>> entry : Object2IntMaps.fastIterable(object2IntMap)) {
            commandNodes[entry.getIntValue()] = entry.getKey();
        }

        return commandNodes;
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
            String string = buffer.readUtf(32767);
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
            return i == 1 ? LiteralArgumentBuilder.literal(buffer.readUtf(32767)) : null;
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

        if (node instanceof ArgumentCommandNode) {
            ArgumentCommandNode<SharedSuggestionProvider, ?> argumentCommandNode = (ArgumentCommandNode<SharedSuggestionProvider, ?>)node;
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

    @Environment(EnvType.CLIENT)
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
        private CommandNode<SharedSuggestionProvider> node;

        private Entry(@Nullable ArgumentBuilder<SharedSuggestionProvider, ?> builder, byte flags, int redirect, int[] children) {
            this.builder = builder;
            this.flags = flags;
            this.redirect = redirect;
            this.children = children;
        }

        public boolean build(ClientboundCommandsPacket.Entry[] entrys) {
            if (this.node == null) {
                if (this.builder == null) {
                    this.node = new RootCommandNode<>();
                } else {
                    if ((this.flags & 8) != 0) {
                        if (entrys[this.redirect].node == null) {
                            return false;
                        }

                        this.builder.redirect(entrys[this.redirect].node);
                    }

                    if ((this.flags & 4) != 0) {
                        this.builder.executes(commandContext -> 0);
                    }

                    this.node = this.builder.build();
                }
            }

            for (int i : this.children) {
                if (entrys[i].node == null) {
                    return false;
                }
            }

            for (int j : this.children) {
                CommandNode<SharedSuggestionProvider> commandNode = entrys[j].node;
                if (!(commandNode instanceof RootCommandNode)) {
                    this.node.addChild(commandNode);
                }
            }

            return true;
        }
    }
}


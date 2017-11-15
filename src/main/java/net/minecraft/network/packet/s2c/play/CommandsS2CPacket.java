package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CommandsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private RootCommandNode<SuggestionProvider> root;

    public CommandsS2CPacket() {
    }

    public CommandsS2CPacket(RootCommandNode<SuggestionProvider> rootCommandNode) {
        this.root = rootCommandNode;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        CommandsS2CPacket.Entry[] entrys = new CommandsS2CPacket.Entry[packetByteBuf.readVarInt()];
        Deque<CommandsS2CPacket.Entry> deque = new ArrayDeque<>(entrys.length);

        for (int i = 0; i < entrys.length; i++) {
            entrys[i] = this.readNode(packetByteBuf);
            deque.add(entrys[i]);
        }

        while (!deque.isEmpty()) {
            boolean bl = false;
            Iterator<CommandsS2CPacket.Entry> iterator = deque.iterator();

            while (iterator.hasNext()) {
                CommandsS2CPacket.Entry entry = iterator.next();
                if (entry.build(entrys)) {
                    iterator.remove();
                    bl = true;
                }
            }

            if (!bl) {
                throw new IllegalStateException("Server sent an impossible command tree");
            }
        }

        this.root = (RootCommandNode<SuggestionProvider>)entrys[packetByteBuf.readVarInt()].node;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        Map<CommandNode<SuggestionProvider>, Integer> map = Maps.newHashMap();
        Deque<CommandNode<SuggestionProvider>> deque = new ArrayDeque<>();
        deque.add(this.root);

        while (!deque.isEmpty()) {
            CommandNode<SuggestionProvider> commandNode = deque.pollFirst();
            if (!map.containsKey(commandNode)) {
                int i = map.size();
                map.put(commandNode, i);
                deque.addAll(commandNode.getChildren());
                if (commandNode.getRedirect() != null) {
                    deque.add(commandNode.getRedirect());
                }
            }
        }

        CommandNode<SuggestionProvider>[] commandNodes = new CommandNode[map.size()];

        for (Map.Entry<CommandNode<SuggestionProvider>, Integer> entry : map.entrySet()) {
            commandNodes[entry.getValue()] = entry.getKey();
        }

        packetByteBuf.writeVarInt(commandNodes.length);

        for (CommandNode<SuggestionProvider> commandNode2 : commandNodes) {
            this.writeNode(packetByteBuf, commandNode2, map);
        }

        packetByteBuf.writeVarInt(map.get(this.root));
    }

    private CommandsS2CPacket.Entry readNode(PacketByteBuf packetByteBuf) {
        byte b = packetByteBuf.readByte();
        int[] is = packetByteBuf.readIntArray();
        int i = (b & 8) != 0 ? packetByteBuf.readVarInt() : 0;
        ArgumentBuilder<SuggestionProvider, ?> argumentBuilder = this.createBuilder(packetByteBuf, b);
        return new CommandsS2CPacket.Entry(argumentBuilder, b, i, is);
    }

    @Nullable
    private ArgumentBuilder<SuggestionProvider, ?> createBuilder(PacketByteBuf packetByteBuf, byte b) {
        int i = b & 3;
        if (i == 2) {
            String string = packetByteBuf.readString(32767);
            ArgumentType<?> argumentType = ArgumentSerializers.deserialize(packetByteBuf);
            if (argumentType == null) {
                return null;
            }

            RequiredArgumentBuilder<SuggestionProvider, ?> requiredArgumentBuilder = RequiredArgumentBuilder.argument(string, argumentType);
            if ((b & 16) != 0) {
                requiredArgumentBuilder.suggests(SuggestionProviders.get(packetByteBuf.readIdentifier()));
            }

            return requiredArgumentBuilder;
        } else {
            return i == 1 ? LiteralArgumentBuilder.literal(packetByteBuf.readString(32767)) : null;
        }
    }

    private void writeNode(PacketByteBuf packetByteBuf, CommandNode<SuggestionProvider> commandNode, Map<CommandNode<SuggestionProvider>, Integer> map) {
        byte b = 0;
        if (commandNode.getRedirect() != null) {
            b = (byte)(b | 8);
        }

        if (commandNode.getCommand() != null) {
            b = (byte)(b | 4);
        }

        if (commandNode instanceof RootCommandNode) {
            b = (byte)(b | 0);
        } else if (commandNode instanceof ArgumentCommandNode) {
            b = (byte)(b | 2);
            if (((ArgumentCommandNode)commandNode).getCustomSuggestions() != null) {
                b = (byte)(b | 16);
            }
        } else {
            if (!(commandNode instanceof LiteralCommandNode)) {
                throw new UnsupportedOperationException("Unknown node type " + commandNode);
            }

            b = (byte)(b | 1);
        }

        packetByteBuf.writeVarInt(b);
        packetByteBuf.writeVarInt(commandNode.getChildren().size());

        for (CommandNode<SuggestionProvider> commandNode2 : commandNode.getChildren()) {
            packetByteBuf.writeVarInt(map.get(commandNode2));
        }

        if (commandNode.getRedirect() != null) {
            packetByteBuf.writeVarInt(map.get(commandNode.getRedirect()));
        }

        if (commandNode instanceof ArgumentCommandNode) {
            ArgumentCommandNode<SuggestionProvider, ?> argumentCommandNode = (ArgumentCommandNode<SuggestionProvider, ?>)commandNode;
            packetByteBuf.writeString(argumentCommandNode.getName());
            ArgumentSerializers.serialize(packetByteBuf, argumentCommandNode.getType());
            if (argumentCommandNode.getCustomSuggestions() != null) {
                packetByteBuf.writeIdentifier(SuggestionProviders.getName(argumentCommandNode.getCustomSuggestions()));
            }
        } else if (commandNode instanceof LiteralCommandNode) {
            packetByteBuf.writeString(((LiteralCommandNode)commandNode).getLiteral());
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCommands(this);
    }

    @Environment(EnvType.CLIENT)
    public RootCommandNode<SuggestionProvider> getRoot() {
        return this.root;
    }

    static class Entry {
        @Nullable
        private final ArgumentBuilder<SuggestionProvider, ?> builder;
        private final byte flags;
        private final int redirect;
        private final int[] children;
        private CommandNode<SuggestionProvider> node;

        private Entry(@Nullable ArgumentBuilder<SuggestionProvider, ?> argumentBuilder, byte b, int i, int[] is) {
            this.builder = argumentBuilder;
            this.flags = b;
            this.redirect = i;
            this.children = is;
        }

        public boolean build(CommandsS2CPacket.Entry[] entrys) {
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
                CommandNode<SuggestionProvider> commandNode = entrys[j].node;
                if (!(commandNode instanceof RootCommandNode)) {
                    this.node.addChild(commandNode);
                }
            }

            return true;
        }
    }
}


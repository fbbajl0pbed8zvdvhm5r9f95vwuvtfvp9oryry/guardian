package net.minecraft.network.protocol.game;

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
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener> {
    private RootCommandNode<SharedSuggestionProvider> root;

    public ClientboundCommandsPacket() {
    }

    public ClientboundCommandsPacket(RootCommandNode<SharedSuggestionProvider> rootCommandNode) {
        this.root = rootCommandNode;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        Entry[] entrys = new Entry[friendlyByteBuf.readVarInt()];
        Deque<Entry> deque = new ArrayDeque(entrys.length);

        for(int i = 0; i < entrys.length; ++i) {
            entrys[i] = this.readNode(friendlyByteBuf);
            deque.add(entrys[i]);
        }

        boolean bl;
        do {
            if (deque.isEmpty()) {
                this.root = (RootCommandNode)entrys[friendlyByteBuf.readVarInt()].node;
                return;
            }

            bl = false;
            Iterator<Entry> iterator = deque.iterator();

            while(iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                if (entry.build(entrys)) {
                    iterator.remove();
                    bl = true;
                }
            }
        } while(bl);

        throw new IllegalStateException("Server sent an impossible command tree");
    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        Map<CommandNode<SharedSuggestionProvider>, Integer> map = Maps.newHashMap();
        Deque<CommandNode<SharedSuggestionProvider>> deque = new ArrayDeque();
        deque.add(this.root);

        while(!deque.isEmpty()) {
            CommandNode<SharedSuggestionProvider> commandNode = (CommandNode)deque.pollFirst();
            if (!map.containsKey(commandNode)) {
                int i = map.size();
                map.put(commandNode, i);
                deque.addAll(commandNode.getChildren());
                if (commandNode.getRedirect() != null) {
                    deque.add(commandNode.getRedirect());
                }
            }
        }

        CommandNode<SharedSuggestionProvider>[] commandNodes = (CommandNode[])(new CommandNode[map.size()]);

        Map.Entry entry;
        for(Iterator var10 = map.entrySet().iterator(); var10.hasNext(); commandNodes[(Integer)entry.getValue()] = (CommandNode)entry.getKey()) {
            entry = (Map.Entry)var10.next();
        }

        friendlyByteBuf.writeVarInt(commandNodes.length);
        CommandNode[] var11 = commandNodes;
        int var12 = commandNodes.length;

        for(int var7 = 0; var7 < var12; ++var7) {
            CommandNode<SharedSuggestionProvider> commandNode2 = var11[var7];
            this.writeNode(friendlyByteBuf, commandNode2, map);
        }

        friendlyByteBuf.writeVarInt((Integer)map.get(this.root));
    }

    private Entry readNode(FriendlyByteBuf friendlyByteBuf) {
        byte b = friendlyByteBuf.readByte();
        int[] is = friendlyByteBuf.readVarIntArray();
        int i = (b & 8) != 0 ? friendlyByteBuf.readVarInt() : 0;
        ArgumentBuilder<SharedSuggestionProvider, ?> argumentBuilder = this.createBuilder(friendlyByteBuf, b);
        return new Entry(argumentBuilder, b, i, is);
    }

    @Nullable
    private ArgumentBuilder<SharedSuggestionProvider, ?> createBuilder(FriendlyByteBuf friendlyByteBuf, byte b) {
        int i = b & 3;
        if (i == 2) {
            String string = friendlyByteBuf.readUtf(32767);
            ArgumentType<?> argumentType = ArgumentTypes.deserialize(friendlyByteBuf);
            if (argumentType == null) {
                return null;
            } else {
                RequiredArgumentBuilder<SharedSuggestionProvider, ?> requiredArgumentBuilder = RequiredArgumentBuilder.argument(string, argumentType);
                if ((b & 16) != 0) {
                    requiredArgumentBuilder.suggests(SuggestionProviders.getProvider(friendlyByteBuf.readResourceLocation()));
                }

                return requiredArgumentBuilder;
            }
        } else {
            return i == 1 ? LiteralArgumentBuilder.literal(friendlyByteBuf.readUtf(32767)) : null;
        }
    }

    private void writeNode(FriendlyByteBuf friendlyByteBuf, CommandNode<SharedSuggestionProvider> commandNode, Map<CommandNode<SharedSuggestionProvider>, Integer> map) {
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

        friendlyByteBuf.writeByte(b);
        friendlyByteBuf.writeVarInt(commandNode.getChildren().size());
        Iterator var5 = commandNode.getChildren().iterator();

        while(var5.hasNext()) {
            CommandNode<SharedSuggestionProvider> commandNode2 = (CommandNode)var5.next();
            friendlyByteBuf.writeVarInt((Integer)map.get(commandNode2));
        }

        if (commandNode.getRedirect() != null) {
            friendlyByteBuf.writeVarInt((Integer)map.get(commandNode.getRedirect()));
        }

        if (commandNode instanceof ArgumentCommandNode) {
            ArgumentCommandNode<SharedSuggestionProvider, ?> argumentCommandNode = (ArgumentCommandNode)commandNode;
            friendlyByteBuf.writeUtf(argumentCommandNode.getName());
            ArgumentTypes.serialize(friendlyByteBuf, argumentCommandNode.getType());
            if (argumentCommandNode.getCustomSuggestions() != null) {
                friendlyByteBuf.writeResourceLocation(SuggestionProviders.getName(argumentCommandNode.getCustomSuggestions()));
            }
        } else if (commandNode instanceof LiteralCommandNode) {
            friendlyByteBuf.writeUtf(((LiteralCommandNode)commandNode).getLiteral());
        }

    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleCommands(this);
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
        private CommandNode<SharedSuggestionProvider> node;

        private Entry(@Nullable ArgumentBuilder<SharedSuggestionProvider, ?> argumentBuilder, byte b, int i, int[] is) {
            this.builder = argumentBuilder;
            this.flags = b;
            this.redirect = i;
            this.children = is;
        }

        public boolean build(Entry[] entrys) {
            if (this.node == null) {
                if (this.builder == null) {
                    this.node = new RootCommandNode();
                } else {
                    if ((this.flags & 8) != 0) {
                        if (entrys[this.redirect].node == null) {
                            return false;
                        }

                        this.builder.redirect(entrys[this.redirect].node);
                    }

                    if ((this.flags & 4) != 0) {
                        this.builder.executes((commandContext) -> {
                            return 0;
                        });
                    }

                    this.node = this.builder.build();
                }
            }

            int[] var2 = this.children;
            int var3 = var2.length;

            int var4;
            int j;
            for(var4 = 0; var4 < var3; ++var4) {
                j = var2[var4];
                if (entrys[j].node == null) {
                    return false;
                }
            }

            var2 = this.children;
            var3 = var2.length;

            for(var4 = 0; var4 < var3; ++var4) {
                j = var2[var4];
                CommandNode<SharedSuggestionProvider> commandNode = entrys[j].node;
                if (!(commandNode instanceof RootCommandNode)) {
                    this.node.addChild(commandNode);
                }
            }

            return true;
        }
    }
}


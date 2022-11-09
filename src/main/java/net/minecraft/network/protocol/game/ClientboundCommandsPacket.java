package net.minecraft.network.protocol.game;

import com.google.common.collect.Queues;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.function.BiPredicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener> {
    private static final byte MASK_TYPE = 3;
    private static final byte FLAG_EXECUTABLE = 4;
    private static final byte FLAG_REDIRECT = 8;
    private static final byte FLAG_CUSTOM_SUGGESTIONS = 16;
    private static final byte TYPE_ROOT = 0;
    private static final byte TYPE_LITERAL = 1;
    private static final byte TYPE_ARGUMENT = 2;
    private final int rootIndex;
    private final List<Entry> entries;

    public ClientboundCommandsPacket(RootCommandNode<SharedSuggestionProvider> rootCommandNode) {
        Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap = enumerateNodes(rootCommandNode);
        this.entries = createEntries(object2IntMap);
        this.rootIndex = object2IntMap.getInt(rootCommandNode);
    }

    public ClientboundCommandsPacket(FriendlyByteBuf friendlyByteBuf) {
        this.entries = friendlyByteBuf.readList(ClientboundCommandsPacket::readNode);
        this.rootIndex = friendlyByteBuf.readVarInt();
        validateEntries(this.entries);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.entries, (friendlyByteBufx, entry) -> {
            entry.write(friendlyByteBufx);
        });
        friendlyByteBuf.writeVarInt(this.rootIndex);
    }

    private static void validateEntries(List<Entry> list, BiPredicate<Entry, IntSet> biPredicate) {
        IntSet intSet = new IntOpenHashSet(IntSets.fromTo(0, list.size()));

        boolean bl;
        do {
            if (intSet.isEmpty()) {
                return;
            }

            bl = intSet.removeIf((i) -> {
                return biPredicate.test((Entry)list.get(i), intSet);
            });
        } while(bl);

        throw new IllegalStateException("Server sent an impossible command tree");
    }

    private static void validateEntries(List<Entry> list) {
        validateEntries(list, Entry::canBuild);
        validateEntries(list, Entry::canResolve);
    }

    private static Object2IntMap<CommandNode<SharedSuggestionProvider>> enumerateNodes(RootCommandNode<SharedSuggestionProvider> rootCommandNode) {
        Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap = new Object2IntOpenHashMap();
        Queue<CommandNode<SharedSuggestionProvider>> queue = Queues.newArrayDeque();
        queue.add(rootCommandNode);

        CommandNode commandNode;
        while((commandNode = (CommandNode)queue.poll()) != null) {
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

    private static List<Entry> createEntries(Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap) {
        ObjectArrayList<Entry> objectArrayList = new ObjectArrayList(object2IntMap.size());
        objectArrayList.size(object2IntMap.size());
        ObjectIterator var2 = Object2IntMaps.fastIterable(object2IntMap).iterator();

        while(var2.hasNext()) {
            Object2IntMap.Entry<CommandNode<SharedSuggestionProvider>> entry = (Object2IntMap.Entry)var2.next();
            objectArrayList.set(entry.getIntValue(), createEntry((CommandNode)entry.getKey(), object2IntMap));
        }

        return objectArrayList;
    }

    private static Entry readNode(FriendlyByteBuf friendlyByteBuf) {
        byte b = friendlyByteBuf.readByte();
        int[] is = friendlyByteBuf.readVarIntArray();
        int i = (b & 8) != 0 ? friendlyByteBuf.readVarInt() : 0;
        NodeStub nodeStub = read(friendlyByteBuf, b);
        return new Entry(nodeStub, b, i, is);
    }

    @Nullable
    private static NodeStub read(FriendlyByteBuf friendlyByteBuf, byte b) {
        int i = b & 3;
        String string2;
        if (i == 2) {
            string2 = friendlyByteBuf.readUtf();
            int j = friendlyByteBuf.readVarInt();
            ArgumentTypeInfo<?, ?> argumentTypeInfo = (ArgumentTypeInfo)BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byId(j);
            if (argumentTypeInfo == null) {
                return null;
            } else {
                ArgumentTypeInfo.Template<?> template = argumentTypeInfo.deserializeFromNetwork(friendlyByteBuf);
                ResourceLocation resourceLocation = (b & 16) != 0 ? friendlyByteBuf.readResourceLocation() : null;
                return new ArgumentNodeStub(string2, template, resourceLocation);
            }
        } else if (i == 1) {
            string2 = friendlyByteBuf.readUtf();
            return new LiteralNodeStub(string2);
        } else {
            return null;
        }
    }

    private static Entry createEntry(CommandNode<SharedSuggestionProvider> commandNode, Object2IntMap<CommandNode<SharedSuggestionProvider>> object2IntMap) {
        int i = 0;
        int k;
        if (commandNode.getRedirect() != null) {
            i |= 8;
            k = object2IntMap.getInt(commandNode.getRedirect());
        } else {
            k = 0;
        }

        if (commandNode.getCommand() != null) {
            i |= 4;
        }

        Object nodeStub3;
        if (commandNode instanceof RootCommandNode) {
            i |= 0;
            nodeStub3 = null;
        } else if (commandNode instanceof ArgumentCommandNode) {
            ArgumentCommandNode<SharedSuggestionProvider, ?> argumentCommandNode = (ArgumentCommandNode)commandNode;
            nodeStub3 = new ArgumentNodeStub(argumentCommandNode);
            i |= 2;
            if (argumentCommandNode.getCustomSuggestions() != null) {
                i |= 16;
            }
        } else {
            if (!(commandNode instanceof LiteralCommandNode)) {
                throw new UnsupportedOperationException("Unknown node type " + commandNode);
            }

            LiteralCommandNode literalCommandNode = (LiteralCommandNode)commandNode;
            nodeStub3 = new LiteralNodeStub(literalCommandNode.getLiteral());
            i |= 1;
        }

        Stream var10000 = commandNode.getChildren().stream();
        Objects.requireNonNull(object2IntMap);
        int[] is = var10000.mapToInt(object2IntMap::getInt).toArray();
        return new Entry((NodeStub)nodeStub3, i, k, is);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleCommands(this);
    }

    public RootCommandNode<SharedSuggestionProvider> getRoot(CommandBuildContext commandBuildContext) {
        return (RootCommandNode)(new NodeResolver(commandBuildContext, this.entries)).resolve(this.rootIndex);
    }

    private static class Entry {
        @Nullable
        final NodeStub stub;
        final int flags;
        final int redirect;
        final int[] children;

        Entry(@Nullable NodeStub nodeStub, int i, int j, int[] is) {
            this.stub = nodeStub;
            this.flags = i;
            this.redirect = j;
            this.children = is;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(this.flags);
            friendlyByteBuf.writeVarIntArray(this.children);
            if ((this.flags & 8) != 0) {
                friendlyByteBuf.writeVarInt(this.redirect);
            }

            if (this.stub != null) {
                this.stub.write(friendlyByteBuf);
            }

        }

        public boolean canBuild(IntSet intSet) {
            if ((this.flags & 8) != 0) {
                return !intSet.contains(this.redirect);
            } else {
                return true;
            }
        }

        public boolean canResolve(IntSet intSet) {
            int[] var2 = this.children;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                int i = var2[var4];
                if (intSet.contains(i)) {
                    return false;
                }
            }

            return true;
        }
    }

    interface NodeStub {
        ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext var1);

        void write(FriendlyByteBuf var1);
    }

    private static class ArgumentNodeStub implements NodeStub {
        private final String id;
        private final ArgumentTypeInfo.Template<?> argumentType;
        @Nullable
        private final ResourceLocation suggestionId;

        @Nullable
        private static ResourceLocation getSuggestionId(@Nullable SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
            return suggestionProvider != null ? SuggestionProviders.getName(suggestionProvider) : null;
        }

        ArgumentNodeStub(String string, ArgumentTypeInfo.Template<?> template, @Nullable ResourceLocation resourceLocation) {
            this.id = string;
            this.argumentType = template;
            this.suggestionId = resourceLocation;
        }

        public ArgumentNodeStub(ArgumentCommandNode<SharedSuggestionProvider, ?> argumentCommandNode) {
            this(argumentCommandNode.getName(), ArgumentTypeInfos.unpack(argumentCommandNode.getType()), getSuggestionId(argumentCommandNode.getCustomSuggestions()));
        }

        public ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext commandBuildContext) {
            ArgumentType<?> argumentType = this.argumentType.instantiate(commandBuildContext);
            RequiredArgumentBuilder<SharedSuggestionProvider, ?> requiredArgumentBuilder = RequiredArgumentBuilder.argument(this.id, argumentType);
            if (this.suggestionId != null) {
                requiredArgumentBuilder.suggests(SuggestionProviders.getProvider(this.suggestionId));
            }

            return requiredArgumentBuilder;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUtf(this.id);
            serializeCap(friendlyByteBuf, this.argumentType);
            if (this.suggestionId != null) {
                friendlyByteBuf.writeResourceLocation(this.suggestionId);
            }

        }

        private static <A extends ArgumentType<?>> void serializeCap(FriendlyByteBuf friendlyByteBuf, ArgumentTypeInfo.Template<A> template) {
            serializeCap(friendlyByteBuf, template.type(), template);
        }

        private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void serializeCap(FriendlyByteBuf friendlyByteBuf, ArgumentTypeInfo<A, T> argumentTypeInfo, ArgumentTypeInfo.Template<A> template) {
            friendlyByteBuf.writeVarInt(BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getId(argumentTypeInfo));
            argumentTypeInfo.serializeToNetwork(template, friendlyByteBuf);
        }
    }

    private static class LiteralNodeStub implements NodeStub {
        private final String id;

        LiteralNodeStub(String string) {
            this.id = string;
        }

        public ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext commandBuildContext) {
            return LiteralArgumentBuilder.literal(this.id);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUtf(this.id);
        }
    }

    private static class NodeResolver {
        private final CommandBuildContext context;
        private final List<Entry> entries;
        private final List<CommandNode<SharedSuggestionProvider>> nodes;

        NodeResolver(CommandBuildContext commandBuildContext, List<Entry> list) {
            this.context = commandBuildContext;
            this.entries = list;
            ObjectArrayList<CommandNode<SharedSuggestionProvider>> objectArrayList = new ObjectArrayList();
            objectArrayList.size(list.size());
            this.nodes = objectArrayList;
        }

        public CommandNode<SharedSuggestionProvider> resolve(int i) {
            CommandNode<SharedSuggestionProvider> commandNode = (CommandNode)this.nodes.get(i);
            if (commandNode != null) {
                return commandNode;
            } else {
                Entry entry = (Entry)this.entries.get(i);
                Object commandNode3;
                if (entry.stub == null) {
                    commandNode3 = new RootCommandNode();
                } else {
                    ArgumentBuilder<SharedSuggestionProvider, ?> argumentBuilder = entry.stub.build(this.context);
                    if ((entry.flags & 8) != 0) {
                        argumentBuilder.redirect(this.resolve(entry.redirect));
                    }

                    if ((entry.flags & 4) != 0) {
                        argumentBuilder.executes((commandContext) -> {
                            return 0;
                        });
                    }

                    commandNode3 = argumentBuilder.build();
                }

                this.nodes.set(i, commandNode3);
                int[] var10 = entry.children;
                int var6 = var10.length;

                for(int var7 = 0; var7 < var6; ++var7) {
                    int j = var10[var7];
                    CommandNode<SharedSuggestionProvider> commandNode4 = this.resolve(j);
                    if (!(commandNode4 instanceof RootCommandNode)) {
                        ((CommandNode)commandNode3).addChild(commandNode4);
                    }
                }

                return (CommandNode)commandNode3;
            }
        }
    }
}


package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class NbtPathArgument implements ArgumentType<NbtPathArgument.NbtPath> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo=bar}");
    public static final SimpleCommandExceptionType ERROR_INVALID_NODE = new SimpleCommandExceptionType(
        new TranslatableComponent("arguments.nbtpath.node.invalid")
    );
    public static final DynamicCommandExceptionType ERROR_NOTHING_FOUND = new DynamicCommandExceptionType(
        path -> new TranslatableComponent("arguments.nbtpath.nothing_found", path)
    );

    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }

    public static NbtPathArgument.NbtPath getPath(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, NbtPathArgument.NbtPath.class);
    }

    public NbtPathArgument.NbtPath parse(StringReader reader) throws CommandSyntaxException {
        List<NbtPathArgument.Node> list = Lists.newArrayList();
        int i = reader.getCursor();
        Object2IntMap<NbtPathArgument.Node> object2IntMap = new Object2IntOpenHashMap<>();
        boolean bl = true;

        while (reader.canRead() && reader.peek() != ' ') {
            NbtPathArgument.Node node = parseNode(reader, bl);
            list.add(node);
            object2IntMap.put(node, reader.getCursor() - i);
            bl = false;
            if (reader.canRead()) {
                char c = reader.peek();
                if (c != ' ' && c != '[' && c != '{') {
                    reader.expect('.');
                }
            }
        }

        return new NbtPathArgument.NbtPath(reader.getString().substring(i, reader.getCursor()), list.toArray(new NbtPathArgument.Node[0]), object2IntMap);
    }

    private static NbtPathArgument.Node parseNode(StringReader reader, boolean first) throws CommandSyntaxException {
        switch (reader.peek()) {
            case '"':
                String string = reader.readString();
                return readObjectNode(reader, string);
            case '[':
                reader.skip();
                int i = reader.peek();
                if (i == 123) {
                    CompoundTag compoundTag2 = new TagParser(reader).readStruct();
                    reader.expect(']');
                    return new NbtPathArgument.MatchElementNode(compoundTag2);
                } else {
                    if (i == 93) {
                        reader.skip();
                        return NbtPathArgument.AllElementsNode.INSTANCE;
                    }

                    int j = reader.readInt();
                    reader.expect(']');
                    return new NbtPathArgument.IndexedElementNode(j);
                }
            case '{':
                if (!first) {
                    throw ERROR_INVALID_NODE.createWithContext(reader);
                }

                CompoundTag compoundTag = new TagParser(reader).readStruct();
                return new NbtPathArgument.MatchRootObjectNode(compoundTag);
            default:
                String string2 = readUnquotedName(reader);
                return readObjectNode(reader, string2);
        }
    }

    private static NbtPathArgument.Node readObjectNode(StringReader reader, String name) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '{') {
            CompoundTag compoundTag = new TagParser(reader).readStruct();
            return new NbtPathArgument.MatchObjectNode(name, compoundTag);
        } else {
            return new NbtPathArgument.CompoundChildNode(name);
        }
    }

    /**
     * Reads a tag name until the next special character. Throws if the result would be a 0-length string. Does not handle quoted tag names.
     */
    private static String readUnquotedName(StringReader reader) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && isAllowedInUnquotedName(reader.peek())) {
            reader.skip();
        }

        if (reader.getCursor() == i) {
            throw ERROR_INVALID_NODE.createWithContext(reader);
        } else {
            return reader.getString().substring(i, reader.getCursor());
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    /**
     * @return {@code true} if the given character is normal for a tag name; otherwise {@code false} if it has special meaning for paths.
     */
    private static boolean isAllowedInUnquotedName(char ch) {
        return ch != ' ' && ch != '"' && ch != '[' && ch != ']' && ch != '.' && ch != '{' && ch != '}';
    }

    private static Predicate<Tag> createTagPredicate(CompoundTag tag) {
        return other -> NbtUtils.compareNbt(tag, other, true);
    }

    static class AllElementsNode implements NbtPathArgument.Node {
        public static final NbtPathArgument.AllElementsNode INSTANCE = new NbtPathArgument.AllElementsNode();

        private AllElementsNode() {
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof CollectionTag) {
                tags.addAll((CollectionTag)tag);
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
                if (collectionTag.isEmpty()) {
                    Tag tag2 = supplier.get();
                    if (collectionTag.addTag(0, tag2)) {
                        tags.add(tag2);
                    }
                } else {
                    tags.addAll((Collection<? extends Tag>)collectionTag);
                }
            }
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (!(tag instanceof CollectionTag)) {
                return 0;
            }

            CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
            int i = collectionTag.size();
            if (i == 0) {
                collectionTag.addTag(0, supplier.get());
                return 1;
            }

            Tag tag2 = supplier.get();
            int j = i - (int)collectionTag.stream().filter(tag2::equals).count();
            if (j == 0) {
                return 0;
            }

            collectionTag.clear();
            if (!collectionTag.addTag(0, tag2)) {
                return 0;
            }

            for (int k = 1; k < i; k++) {
                collectionTag.addTag(k, supplier.get());
            }

            return j;
        }

        @Override
        public int removeTag(Tag tag) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
                int i = collectionTag.size();
                if (i > 0) {
                    collectionTag.clear();
                    return i;
                }
            }

            return 0;
        }
    }

    static class CompoundChildNode implements NbtPathArgument.Node {
        private final String name;

        public CompoundChildNode(String name) {
            this.name = name;
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof CompoundTag) {
                Tag tag2 = ((CompoundTag)tag).get(this.name);
                if (tag2 != null) {
                    tags.add(tag2);
                }
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2;
                if (compoundTag.contains(this.name)) {
                    tag2 = compoundTag.get(this.name);
                } else {
                    tag2 = supplier.get();
                    compoundTag.put(this.name, tag2);
                }

                tags.add(tag2);
            }
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = supplier.get();
                Tag tag3 = compoundTag.put(this.name, tag2);
                if (!tag2.equals(tag3)) {
                    return 1;
                }
            }

            return 0;
        }

        @Override
        public int removeTag(Tag tag) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                if (compoundTag.contains(this.name)) {
                    compoundTag.remove(this.name);
                    return 1;
                }
            }

            return 0;
        }
    }

    static class IndexedElementNode implements NbtPathArgument.Node {
        private final int index;

        public IndexedElementNode(int index) {
            this.index = index;
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
                int i = collectionTag.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    tags.add(collectionTag.get(j));
                }
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            this.getTag(tag, tags);
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
                int i = collectionTag.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    Tag tag2 = collectionTag.get(j);
                    Tag tag3 = supplier.get();
                    if (!tag3.equals(tag2) && collectionTag.setTag(j, tag3)) {
                        return 1;
                    }
                }
            }

            return 0;
        }

        @Override
        public int removeTag(Tag tag) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag<?>)tag;
                int i = collectionTag.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    collectionTag.remove(j);
                    return 1;
                }
            }

            return 0;
        }
    }

    static class MatchElementNode implements NbtPathArgument.Node {
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchElementNode(CompoundTag pattern) {
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                listTag.stream().filter(this.predicate).forEach(tags::add);
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            MutableBoolean mutableBoolean = new MutableBoolean();
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                listTag.stream().filter(this.predicate).forEach(currentTag -> {
                    tags.add(currentTag);
                    mutableBoolean.setTrue();
                });
                if (mutableBoolean.isFalse()) {
                    CompoundTag compoundTag = this.pattern.copy();
                    listTag.add(compoundTag);
                    tags.add(compoundTag);
                }
            }
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            int i = 0;
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                int j = listTag.size();
                if (j == 0) {
                    listTag.add(supplier.get());
                    i++;
                } else {
                    for (int k = 0; k < j; k++) {
                        Tag tag2 = listTag.get(k);
                        if (this.predicate.test(tag2)) {
                            Tag tag3 = supplier.get();
                            if (!tag3.equals(tag2) && listTag.setTag(k, tag3)) {
                                i++;
                            }
                        }
                    }
                }
            }

            return i;
        }

        @Override
        public int removeTag(Tag tag) {
            int i = 0;
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;

                for (int j = listTag.size() - 1; j >= 0; j--) {
                    if (this.predicate.test(listTag.get(j))) {
                        listTag.remove(j);
                        i++;
                    }
                }
            }

            return i;
        }
    }

    static class MatchObjectNode implements NbtPathArgument.Node {
        private final String name;
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchObjectNode(String name, CompoundTag pattern) {
            this.name = name;
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof CompoundTag) {
                Tag tag2 = ((CompoundTag)tag).get(this.name);
                if (this.predicate.test(tag2)) {
                    tags.add(tag2);
                }
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = compoundTag.get(this.name);
                if (tag2 == null) {
                    tag2 = this.pattern.copy();
                    compoundTag.put(this.name, tag2);
                    tags.add(tag2);
                } else if (this.predicate.test(tag2)) {
                    tags.add(tag2);
                }
            }
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    Tag tag3 = supplier.get();
                    if (!tag3.equals(tag2)) {
                        compoundTag.put(this.name, tag3);
                        return 1;
                    }
                }
            }

            return 0;
        }

        @Override
        public int removeTag(Tag tag) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    compoundTag.remove(this.name);
                    return 1;
                }
            }

            return 0;
        }
    }

    static class MatchRootObjectNode implements NbtPathArgument.Node {
        private final Predicate<Tag> predicate;

        public MatchRootObjectNode(CompoundTag tag) {
            this.predicate = NbtPathArgument.createTagPredicate(tag);
        }

        @Override
        public void getTag(Tag tag, List<Tag> tags) {
            if (tag instanceof CompoundTag && this.predicate.test(tag)) {
                tags.add(tag);
            }
        }

        @Override
        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags) {
            this.getTag(tag, tags);
        }

        /**
         * Creates an empty element of the type read by this node.
         */
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        @Override
        public int setTag(Tag tag, Supplier<Tag> supplier) {
            return 0;
        }

        @Override
        public int removeTag(Tag tag) {
            return 0;
        }
    }

    public static class NbtPath {
        private final String original;
        private final Object2IntMap<NbtPathArgument.Node> nodeToOriginalPosition;
        private final NbtPathArgument.Node[] nodes;

        public NbtPath(String original, NbtPathArgument.Node[] nodes, Object2IntMap<NbtPathArgument.Node> nodeToOriginPosition) {
            this.original = original;
            this.nodes = nodes;
            this.nodeToOriginalPosition = nodeToOriginPosition;
        }

        public List<Tag> get(Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);

            for (NbtPathArgument.Node node : this.nodes) {
                list = node.get(list);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }

            return list;
        }

        public int countMatching(Tag tag) {
            List<Tag> list = Collections.singletonList(tag);

            for (NbtPathArgument.Node node : this.nodes) {
                list = node.get(list);
                if (list.isEmpty()) {
                    return 0;
                }
            }

            return list.size();
        }

        private List<Tag> getOrCreateParents(Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                NbtPathArgument.Node node = this.nodes[i];
                int j = i + 1;
                list = node.getOrCreate(list, this.nodes[j]::createPreferredParentTag);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }

            return list;
        }

        public List<Tag> getOrCreate(Tag tag, Supplier<Tag> supplier) throws CommandSyntaxException {
            List<Tag> list = this.getOrCreateParents(tag);
            NbtPathArgument.Node node = this.nodes[this.nodes.length - 1];
            return node.getOrCreate(list, supplier);
        }

        private static int apply(List<Tag> tags, Function<Tag, Integer> function) {
            return tags.stream().map(function).reduce(0, (a, b) -> a + b);
        }

        public int set(Tag tag, Supplier<Tag> supplier) throws CommandSyntaxException {
            List<Tag> list = this.getOrCreateParents(tag);
            NbtPathArgument.Node node = this.nodes[this.nodes.length - 1];
            return apply(list, currentTag -> node.setTag(currentTag, supplier));
        }

        public int remove(Tag tag) {
            List<Tag> list = Collections.singletonList(tag);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                list = this.nodes[i].get(list);
            }

            NbtPathArgument.Node node = this.nodes[this.nodes.length - 1];
            return apply(list, node::removeTag);
        }

        private CommandSyntaxException createNotFoundException(NbtPathArgument.Node node) {
            int i = this.nodeToOriginalPosition.getInt(node);
            return NbtPathArgument.ERROR_NOTHING_FOUND.create(this.original.substring(0, i));
        }

        @Override
        public String toString() {
            return this.original;
        }
    }

    interface Node {
        void getTag(Tag tag, List<Tag> tags);

        void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> tags);

        /**
         * Creates an empty element of the type read by this node.
         */
        Tag createPreferredParentTag();

        int setTag(Tag tag, Supplier<Tag> supplier);

        int removeTag(Tag tag);

        default List<Tag> get(List<Tag> tags) {
            return this.collect(tags, this::getTag);
        }

        default List<Tag> getOrCreate(List<Tag> tags, Supplier<Tag> supplier) {
            return this.collect(tags, (tag, tagList) -> this.getOrCreateTag(tag, supplier, tagList));
        }

        default List<Tag> collect(List<Tag> tags, BiConsumer<Tag, List<Tag>> consumer) {
            List<Tag> list = Lists.newArrayList();

            for (Tag tag : tags) {
                consumer.accept(tag, list);
            }

            return list;
        }
    }
}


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
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class NbtPathArgument implements ArgumentType<NbtPath> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo=bar}");
    public static final SimpleCommandExceptionType ERROR_INVALID_NODE = new SimpleCommandExceptionType(new TranslatableComponent("arguments.nbtpath.node.invalid"));
    public static final DynamicCommandExceptionType ERROR_NOTHING_FOUND = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("arguments.nbtpath.nothing_found", new Object[]{object});
    });
    private static final char INDEX_MATCH_START = '[';
    private static final char INDEX_MATCH_END = ']';
    private static final char KEY_MATCH_START = '{';
    private static final char KEY_MATCH_END = '}';
    private static final char QUOTED_KEY_START = '"';

    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }

    public static NbtPath getPath(CommandContext<CommandSourceStack> commandContext, String string) {
        return (NbtPath)commandContext.getArgument(string, NbtPath.class);
    }

    public NbtPath parse(StringReader stringReader) throws CommandSyntaxException {
        List<Node> list = Lists.newArrayList();
        int i = stringReader.getCursor();
        Object2IntMap<Node> object2IntMap = new Object2IntOpenHashMap();
        boolean bl = true;

        while(stringReader.canRead() && stringReader.peek() != ' ') {
            Node node = parseNode(stringReader, bl);
            list.add(node);
            object2IntMap.put(node, stringReader.getCursor() - i);
            bl = false;
            if (stringReader.canRead()) {
                char c = stringReader.peek();
                if (c != ' ' && c != '[' && c != '{') {
                    stringReader.expect('.');
                }
            }
        }

        return new NbtPath(stringReader.getString().substring(i, stringReader.getCursor()), (Node[])list.toArray(new Node[0]), object2IntMap);
    }

    private static Node parseNode(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        String string;
        switch (stringReader.peek()) {
            case '"':
                string = stringReader.readString();
                return readObjectNode(stringReader, string);
            case '[':
                stringReader.skip();
                int i = stringReader.peek();
                if (i == '{') {
                    CompoundTag compoundTag2 = (new TagParser(stringReader)).readStruct();
                    stringReader.expect(']');
                    return new MatchElementNode(compoundTag2);
                } else {
                    if (i == ']') {
                        stringReader.skip();
                        return NbtPathArgument.AllElementsNode.INSTANCE;
                    }

                    int j = stringReader.readInt();
                    stringReader.expect(']');
                    return new IndexedElementNode(j);
                }
            case '{':
                if (!bl) {
                    throw ERROR_INVALID_NODE.createWithContext(stringReader);
                }

                CompoundTag compoundTag = (new TagParser(stringReader)).readStruct();
                return new MatchRootObjectNode(compoundTag);
            default:
                string = readUnquotedName(stringReader);
                return readObjectNode(stringReader, string);
        }
    }

    private static Node readObjectNode(StringReader stringReader, String string) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '{') {
            CompoundTag compoundTag = (new TagParser(stringReader)).readStruct();
            return new MatchObjectNode(string, compoundTag);
        } else {
            return new CompoundChildNode(string);
        }
    }

    private static String readUnquotedName(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while(stringReader.canRead() && isAllowedInUnquotedName(stringReader.peek())) {
            stringReader.skip();
        }

        if (stringReader.getCursor() == i) {
            throw ERROR_INVALID_NODE.createWithContext(stringReader);
        } else {
            return stringReader.getString().substring(i, stringReader.getCursor());
        }
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static boolean isAllowedInUnquotedName(char c) {
        return c != ' ' && c != '"' && c != '[' && c != ']' && c != '.' && c != '{' && c != '}';
    }

    private static Predicate<Tag> createTagPredicate(CompoundTag compoundTag) {
        return (tag) -> {
            return NbtUtils.compareNbt(compoundTag, tag, true);
        };
    }

    static class MatchRootObjectNode implements Node {
        private final Predicate<Tag> predicate;

        public MatchRootObjectNode(CompoundTag compoundTag) {
            this.predicate = NbtPathArgument.createTagPredicate(compoundTag);
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof CompoundTag && this.predicate.test(tag)) {
                list.add(tag);
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            this.getTag(tag, list);
        }

        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            return 0;
        }

        public int removeTag(Tag tag) {
            return 0;
        }
    }

    static class MatchObjectNode implements Node {
        private final String name;
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchObjectNode(String string, CompoundTag compoundTag) {
            this.name = string;
            this.pattern = compoundTag;
            this.predicate = NbtPathArgument.createTagPredicate(compoundTag);
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof CompoundTag) {
                Tag tag2 = ((CompoundTag)tag).get(this.name);
                if (this.predicate.test(tag2)) {
                    list.add(tag2);
                }
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = compoundTag.get(this.name);
                if (tag2 == null) {
                    Tag tag2 = this.pattern.copy();
                    compoundTag.put(this.name, tag2);
                    list.add(tag2);
                } else if (this.predicate.test(tag2)) {
                    list.add(tag2);
                }
            }

        }

        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    Tag tag3 = (Tag)supplier.get();
                    if (!tag3.equals(tag2)) {
                        compoundTag.put(this.name, tag3);
                        return 1;
                    }
                }
            }

            return 0;
        }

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

    static class AllElementsNode implements Node {
        public static final AllElementsNode INSTANCE = new AllElementsNode();

        private AllElementsNode() {
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof CollectionTag) {
                list.addAll((CollectionTag)tag);
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                if (collectionTag.isEmpty()) {
                    Tag tag2 = (Tag)supplier.get();
                    if (collectionTag.addTag(0, tag2)) {
                        list.add(tag2);
                    }
                } else {
                    list.addAll(collectionTag);
                }
            }

        }

        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (!(tag instanceof CollectionTag)) {
                return 0;
            } else {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                int i = collectionTag.size();
                if (i == 0) {
                    collectionTag.addTag(0, (Tag)supplier.get());
                    return 1;
                } else {
                    Tag tag2 = (Tag)supplier.get();
                    Stream var10001 = collectionTag.stream();
                    tag2.getClass();
                    int j = i - (int)var10001.filter(tag2::equals).count();
                    if (j == 0) {
                        return 0;
                    } else {
                        collectionTag.clear();
                        if (!collectionTag.addTag(0, tag2)) {
                            return 0;
                        } else {
                            for(int k = 1; k < i; ++k) {
                                collectionTag.addTag(k, (Tag)supplier.get());
                            }

                            return j;
                        }
                    }
                }
            }
        }

        public int removeTag(Tag tag) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                int i = collectionTag.size();
                if (i > 0) {
                    collectionTag.clear();
                    return i;
                }
            }

            return 0;
        }
    }

    static class MatchElementNode implements Node {
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;

        public MatchElementNode(CompoundTag compoundTag) {
            this.pattern = compoundTag;
            this.predicate = NbtPathArgument.createTagPredicate(compoundTag);
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                listTag.stream().filter(this.predicate).forEach(list::add);
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            MutableBoolean mutableBoolean = new MutableBoolean();
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                listTag.stream().filter(this.predicate).forEach((tagx) -> {
                    list.add(tagx);
                    mutableBoolean.setTrue();
                });
                if (mutableBoolean.isFalse()) {
                    CompoundTag compoundTag = this.pattern.copy();
                    listTag.add(compoundTag);
                    list.add(compoundTag);
                }
            }

        }

        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            int i = 0;
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;
                int j = listTag.size();
                if (j == 0) {
                    listTag.add(supplier.get());
                    ++i;
                } else {
                    for(int k = 0; k < j; ++k) {
                        Tag tag2 = listTag.get(k);
                        if (this.predicate.test(tag2)) {
                            Tag tag3 = (Tag)supplier.get();
                            if (!tag3.equals(tag2) && listTag.setTag(k, tag3)) {
                                ++i;
                            }
                        }
                    }
                }
            }

            return i;
        }

        public int removeTag(Tag tag) {
            int i = 0;
            if (tag instanceof ListTag) {
                ListTag listTag = (ListTag)tag;

                for(int j = listTag.size() - 1; j >= 0; --j) {
                    if (this.predicate.test(listTag.get(j))) {
                        listTag.remove(j);
                        ++i;
                    }
                }
            }

            return i;
        }
    }

    static class IndexedElementNode implements Node {
        private final int index;

        public IndexedElementNode(int i) {
            this.index = i;
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                int i = collectionTag.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    list.add(collectionTag.get(j));
                }
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            this.getTag(tag, list);
        }

        public Tag createPreferredParentTag() {
            return new ListTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
                int i = collectionTag.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    Tag tag2 = (Tag)collectionTag.get(j);
                    Tag tag3 = (Tag)supplier.get();
                    if (!tag3.equals(tag2) && collectionTag.setTag(j, tag3)) {
                        return 1;
                    }
                }
            }

            return 0;
        }

        public int removeTag(Tag tag) {
            if (tag instanceof CollectionTag) {
                CollectionTag<?> collectionTag = (CollectionTag)tag;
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

    static class CompoundChildNode implements Node {
        private final String name;

        public CompoundChildNode(String string) {
            this.name = string;
        }

        public void getTag(Tag tag, List<Tag> list) {
            if (tag instanceof CompoundTag) {
                Tag tag2 = ((CompoundTag)tag).get(this.name);
                if (tag2 != null) {
                    list.add(tag2);
                }
            }

        }

        public void getOrCreateTag(Tag tag, Supplier<Tag> supplier, List<Tag> list) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag3;
                if (compoundTag.contains(this.name)) {
                    tag3 = compoundTag.get(this.name);
                } else {
                    tag3 = (Tag)supplier.get();
                    compoundTag.put(this.name, tag3);
                }

                list.add(tag3);
            }

        }

        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }

        public int setTag(Tag tag, Supplier<Tag> supplier) {
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                Tag tag2 = (Tag)supplier.get();
                Tag tag3 = compoundTag.put(this.name, tag2);
                if (!tag2.equals(tag3)) {
                    return 1;
                }
            }

            return 0;
        }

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

    interface Node {
        void getTag(Tag var1, List<Tag> var2);

        void getOrCreateTag(Tag var1, Supplier<Tag> var2, List<Tag> var3);

        Tag createPreferredParentTag();

        int setTag(Tag var1, Supplier<Tag> var2);

        int removeTag(Tag var1);

        default List<Tag> get(List<Tag> list) {
            return this.collect(list, this::getTag);
        }

        default List<Tag> getOrCreate(List<Tag> list, Supplier<Tag> supplier) {
            return this.collect(list, (tag, listx) -> {
                this.getOrCreateTag(tag, supplier, listx);
            });
        }

        default List<Tag> collect(List<Tag> list, BiConsumer<Tag, List<Tag>> biConsumer) {
            List<Tag> list2 = Lists.newArrayList();
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                Tag tag = (Tag)var4.next();
                biConsumer.accept(tag, list2);
            }

            return list2;
        }
    }

    public static class NbtPath {
        private final String original;
        private final Object2IntMap<Node> nodeToOriginalPosition;
        private final Node[] nodes;

        public NbtPath(String string, Node[] nodes, Object2IntMap<Node> object2IntMap) {
            this.original = string;
            this.nodes = nodes;
            this.nodeToOriginalPosition = object2IntMap;
        }

        public List<Tag> get(Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);
            Node[] var3 = this.nodes;
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Node node = var3[var5];
                list = node.get(list);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }

            return list;
        }

        public int countMatching(Tag tag) {
            List<Tag> list = Collections.singletonList(tag);
            Node[] var3 = this.nodes;
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Node node = var3[var5];
                list = node.get(list);
                if (list.isEmpty()) {
                    return 0;
                }
            }

            return list.size();
        }

        private List<Tag> getOrCreateParents(Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);

            for(int i = 0; i < this.nodes.length - 1; ++i) {
                Node node = this.nodes[i];
                int j = i + 1;
                Node var10002 = this.nodes[j];
                var10002.getClass();
                list = node.getOrCreate(list, var10002::createPreferredParentTag);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }

            return list;
        }

        public List<Tag> getOrCreate(Tag tag, Supplier<Tag> supplier) throws CommandSyntaxException {
            List<Tag> list = this.getOrCreateParents(tag);
            Node node = this.nodes[this.nodes.length - 1];
            return node.getOrCreate(list, supplier);
        }

        private static int apply(List<Tag> list, Function<Tag, Integer> function) {
            return (Integer)list.stream().map(function).reduce(0, (integer, integer2) -> {
                return integer + integer2;
            });
        }

        public int set(Tag tag, Tag tag2) throws CommandSyntaxException {
            tag2.getClass();
            return this.set(tag, tag2::copy);
        }

        public int set(Tag tag, Supplier<Tag> supplier) throws CommandSyntaxException {
            List<Tag> list = this.getOrCreateParents(tag);
            Node node = this.nodes[this.nodes.length - 1];
            return apply(list, (tagx) -> {
                return node.setTag(tagx, supplier);
            });
        }

        public int remove(Tag tag) {
            List<Tag> list = Collections.singletonList(tag);

            for(int i = 0; i < this.nodes.length - 1; ++i) {
                list = this.nodes[i].get(list);
            }

            Node node = this.nodes[this.nodes.length - 1];
            node.getClass();
            return apply(list, node::removeTag);
        }

        private CommandSyntaxException createNotFoundException(Node node) {
            int i = this.nodeToOriginalPosition.getInt(node);
            return NbtPathArgument.ERROR_NOTHING_FOUND.create(this.original.substring(0, i));
        }

        public String toString() {
            return this.original;
        }
    }
}


package net.minecraft.command.argument;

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
import net.minecraft.nbt.NbtCollection;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class NbtPathArgument implements ArgumentType<NbtPathArgument.NbtPath> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo=bar}");
    public static final SimpleCommandExceptionType INVALID_NODE_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("arguments.nbtpath.node.invalid")
    );
    public static final DynamicCommandExceptionType f_63361899 = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.nbtpath.nothing_found", object)
    );

    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }

    public static NbtPathArgument.NbtPath getNbtPath(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, NbtPathArgument.NbtPath.class);
    }

    public NbtPathArgument.NbtPath parse(StringReader stringReader) throws CommandSyntaxException {
        List<NbtPathArgument.C_15993481> list = Lists.newArrayList();
        int i = stringReader.getCursor();
        Object2IntMap<NbtPathArgument.C_15993481> object2IntMap = new Object2IntOpenHashMap<>();
        boolean bl = true;

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            NbtPathArgument.C_15993481 c_15993481 = m_36069019(stringReader, bl);
            list.add(c_15993481);
            object2IntMap.put(c_15993481, stringReader.getCursor() - i);
            bl = false;
            if (stringReader.canRead()) {
                char c = stringReader.peek();
                if (c != ' ' && c != '[' && c != '{') {
                    stringReader.expect('.');
                }
            }
        }

        return new NbtPathArgument.NbtPath(
            stringReader.getString().substring(i, stringReader.getCursor()), list.toArray(new NbtPathArgument.C_15993481[0]), object2IntMap
        );
    }

    private static NbtPathArgument.C_15993481 m_36069019(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        switch (stringReader.peek()) {
            case '"':
                String string = stringReader.readString();
                return m_71090189(stringReader, string);
            case '[':
                stringReader.skip();
                int i = stringReader.peek();
                if (i == 123) {
                    NbtCompound nbtCompound2 = new SnbtParser(stringReader).readCompound();
                    stringReader.expect(']');
                    return new NbtPathArgument.C_85665194(nbtCompound2);
                } else {
                    if (i == 93) {
                        stringReader.skip();
                        return NbtPathArgument.C_81669996.f_61110747;
                    }

                    int j = stringReader.readInt();
                    stringReader.expect(']');
                    return new NbtPathArgument.IndexedElementNode(j);
                }
            case '{':
                if (!bl) {
                    throw INVALID_NODE_EXCEPTION.createWithContext(stringReader);
                }

                NbtCompound nbtCompound = new SnbtParser(stringReader).readCompound();
                return new NbtPathArgument.C_23025921(nbtCompound);
            default:
                String string2 = parseUnquotedString(stringReader);
                return m_71090189(stringReader, string2);
        }
    }

    private static NbtPathArgument.C_15993481 m_71090189(StringReader stringReader, String string) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '{') {
            NbtCompound nbtCompound = new SnbtParser(stringReader).readCompound();
            return new NbtPathArgument.C_88406756(string, nbtCompound);
        } else {
            return new NbtPathArgument.NbtCompoundNode(string);
        }
    }

    private static String parseUnquotedString(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isAllowedInUnquotedString(stringReader.peek())) {
            stringReader.skip();
        }

        if (stringReader.getCursor() == i) {
            throw INVALID_NODE_EXCEPTION.createWithContext(stringReader);
        } else {
            return stringReader.getString().substring(i, stringReader.getCursor());
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static boolean isAllowedInUnquotedString(char c) {
        return c != ' ' && c != '"' && c != '[' && c != ']' && c != '.' && c != '{' && c != '}';
    }

    private static Predicate<NbtElement> m_61868353(NbtCompound nbtCompound) {
        return nbtElement -> NbtUtils.matches(nbtCompound, nbtElement, true);
    }

    interface C_15993481 {
        void m_00700111(NbtElement nbtElement, List<NbtElement> list);

        void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list);

        NbtElement m_82481849();

        int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier);

        int m_76113753(NbtElement nbtElement);

        default List<NbtElement> m_60868925(List<NbtElement> list) {
            return this.m_09387170(list, this::m_00700111);
        }

        default List<NbtElement> m_49303921(List<NbtElement> list, Supplier<NbtElement> supplier) {
            return this.m_09387170(list, (nbtElement, listx) -> this.m_26949591(nbtElement, supplier, listx));
        }

        default List<NbtElement> m_09387170(List<NbtElement> list, BiConsumer<NbtElement, List<NbtElement>> biConsumer) {
            List<NbtElement> list2 = Lists.newArrayList();

            for (NbtElement nbtElement : list) {
                biConsumer.accept(nbtElement, list2);
            }

            return list2;
        }
    }

    static class C_23025921 implements NbtPathArgument.C_15993481 {
        private final Predicate<NbtElement> f_75495471;

        public C_23025921(NbtCompound nbtCompound) {
            this.f_75495471 = NbtPathArgument.m_61868353(nbtCompound);
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound && this.f_75495471.test(nbtElement)) {
                list.add(nbtElement);
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            this.m_00700111(nbtElement, list);
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtCompound();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            return 0;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            return 0;
        }
    }

    static class C_81669996 implements NbtPathArgument.C_15993481 {
        public static final NbtPathArgument.C_81669996 f_61110747 = new NbtPathArgument.C_81669996();

        private C_81669996() {
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCollection) {
                list.addAll((NbtCollection)nbtElement);
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                if (nbtCollection.isEmpty()) {
                    NbtElement nbtElement2 = supplier.get();
                    if (nbtCollection.addUnchecked(0, nbtElement2)) {
                        list.add(nbtElement2);
                    }
                } else {
                    list.addAll((Collection<? extends NbtElement>)nbtCollection);
                }
            }
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtList();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            if (!(nbtElement instanceof NbtCollection)) {
                return 0;
            }

            NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
            int i = nbtCollection.size();
            if (i == 0) {
                nbtCollection.addUnchecked(0, supplier.get());
                return 1;
            }

            NbtElement nbtElement2 = supplier.get();
            int j = i - (int)nbtCollection.stream().filter(nbtElement2::equals).count();
            if (j == 0) {
                return 0;
            }

            nbtCollection.clear();
            if (!nbtCollection.addUnchecked(0, nbtElement2)) {
                return 0;
            }

            for (int k = 1; k < i; k++) {
                nbtCollection.addUnchecked(k, supplier.get());
            }

            return j;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                int i = nbtCollection.size();
                if (i > 0) {
                    nbtCollection.clear();
                    return i;
                }
            }

            return 0;
        }
    }

    static class C_85665194 implements NbtPathArgument.C_15993481 {
        private final NbtCompound f_81350141;
        private final Predicate<NbtElement> f_12237527;

        public C_85665194(NbtCompound nbtCompound) {
            this.f_81350141 = nbtCompound;
            this.f_12237527 = NbtPathArgument.m_61868353(nbtCompound);
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;
                nbtList.stream().filter(this.f_12237527).forEach(list::add);
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            MutableBoolean mutableBoolean = new MutableBoolean();
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;
                nbtList.stream().filter(this.f_12237527).forEach(nbtElementx -> {
                    list.add(nbtElementx);
                    mutableBoolean.setTrue();
                });
                if (mutableBoolean.isFalse()) {
                    NbtCompound nbtCompound = this.f_81350141.copy();
                    nbtList.add(nbtCompound);
                    list.add(nbtCompound);
                }
            }
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtList();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            int i = 0;
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;
                int j = nbtList.size();
                if (j == 0) {
                    nbtList.add(supplier.get());
                    i++;
                } else {
                    for (int k = 0; k < j; k++) {
                        NbtElement nbtElement2 = nbtList.get(k);
                        if (this.f_12237527.test(nbtElement2)) {
                            NbtElement nbtElement3 = supplier.get();
                            if (!nbtElement3.equals(nbtElement2) && nbtList.setUnchecked(k, nbtElement3)) {
                                i++;
                            }
                        }
                    }
                }
            }

            return i;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            int i = 0;
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;

                for (int j = nbtList.size() - 1; j >= 0; j--) {
                    if (this.f_12237527.test(nbtList.get(j))) {
                        nbtList.remove(j);
                        i++;
                    }
                }
            }

            return i;
        }
    }

    static class C_88406756 implements NbtPathArgument.C_15993481 {
        private final String f_84190526;
        private final NbtCompound f_51702107;
        private final Predicate<NbtElement> f_78617294;

        public C_88406756(String string, NbtCompound nbtCompound) {
            this.f_84190526 = string;
            this.f_51702107 = nbtCompound;
            this.f_78617294 = NbtPathArgument.m_61868353(nbtCompound);
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtElement nbtElement2 = ((NbtCompound)nbtElement).get(this.f_84190526);
                if (this.f_78617294.test(nbtElement2)) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_84190526);
                if (nbtElement2 == null) {
                    nbtElement2 = this.f_51702107.copy();
                    nbtCompound.put(this.f_84190526, nbtElement2);
                    list.add(nbtElement2);
                } else if (this.f_78617294.test(nbtElement2)) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtCompound();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_84190526);
                if (this.f_78617294.test(nbtElement2)) {
                    NbtElement nbtElement3 = supplier.get();
                    if (!nbtElement3.equals(nbtElement2)) {
                        nbtCompound.put(this.f_84190526, nbtElement3);
                        return 1;
                    }
                }
            }

            return 0;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_84190526);
                if (this.f_78617294.test(nbtElement2)) {
                    nbtCompound.remove(this.f_84190526);
                    return 1;
                }
            }

            return 0;
        }
    }

    static class IndexedElementNode implements NbtPathArgument.C_15993481 {
        private final int index;

        public IndexedElementNode(int i) {
            this.index = i;
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                int i = nbtCollection.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    list.add(nbtCollection.get(j));
                }
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            this.m_00700111(nbtElement, list);
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtList();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                int i = nbtCollection.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    NbtElement nbtElement2 = nbtCollection.get(j);
                    NbtElement nbtElement3 = supplier.get();
                    if (!nbtElement3.equals(nbtElement2) && nbtCollection.setUnchecked(j, nbtElement3)) {
                        return 1;
                    }
                }
            }

            return 0;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                int i = nbtCollection.size();
                int j = this.index < 0 ? i + this.index : this.index;
                if (0 <= j && j < i) {
                    nbtCollection.remove(j);
                    return 1;
                }
            }

            return 0;
        }
    }

    static class NbtCompoundNode implements NbtPathArgument.C_15993481 {
        private final String name;

        public NbtCompoundNode(String string) {
            this.name = string;
        }

        @Override
        public void m_00700111(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtElement nbtElement2 = ((NbtCompound)nbtElement).get(this.name);
                if (nbtElement2 != null) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public void m_26949591(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2;
                if (nbtCompound.contains(this.name)) {
                    nbtElement2 = nbtCompound.get(this.name);
                } else {
                    nbtElement2 = supplier.get();
                    nbtCompound.put(this.name, nbtElement2);
                }

                list.add(nbtElement2);
            }
        }

        @Override
        public NbtElement m_82481849() {
            return new NbtCompound();
        }

        @Override
        public int m_66693193(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = supplier.get();
                NbtElement nbtElement3 = nbtCompound.put(this.name, nbtElement2);
                if (!nbtElement2.equals(nbtElement3)) {
                    return 1;
                }
            }

            return 0;
        }

        @Override
        public int m_76113753(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                if (nbtCompound.contains(this.name)) {
                    nbtCompound.remove(this.name);
                    return 1;
                }
            }

            return 0;
        }
    }

    public static class NbtPath {
        private final String original;
        private final Object2IntMap<NbtPathArgument.C_15993481> f_99383385;
        private final NbtPathArgument.C_15993481[] nodes;

        public NbtPath(String string, NbtPathArgument.C_15993481[] c_15993481s, Object2IntMap<NbtPathArgument.C_15993481> object2IntMap) {
            this.original = string;
            this.nodes = c_15993481s;
            this.f_99383385 = object2IntMap;
        }

        public List<NbtElement> m_62053170(NbtElement nbtElement) throws CommandSyntaxException {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (NbtPathArgument.C_15993481 c_15993481 : this.nodes) {
                list = c_15993481.m_60868925(list);
                if (list.isEmpty()) {
                    throw this.m_88667584(c_15993481);
                }
            }

            return list;
        }

        public int get(NbtElement nbtElement) {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (NbtPathArgument.C_15993481 c_15993481 : this.nodes) {
                list = c_15993481.m_60868925(list);
                if (list.isEmpty()) {
                    return 0;
                }
            }

            return list.size();
        }

        private List<NbtElement> m_17733545(NbtElement nbtElement) throws CommandSyntaxException {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                NbtPathArgument.C_15993481 c_15993481 = this.nodes[i];
                int j = i + 1;
                list = c_15993481.m_49303921(list, this.nodes[j]::m_82481849);
                if (list.isEmpty()) {
                    throw this.m_88667584(c_15993481);
                }
            }

            return list;
        }

        public List<NbtElement> m_37868442(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            List<NbtElement> list = this.m_17733545(nbtElement);
            NbtPathArgument.C_15993481 c_15993481 = this.nodes[this.nodes.length - 1];
            return c_15993481.m_49303921(list, supplier);
        }

        private static int m_44493844(List<NbtElement> list, Function<NbtElement, Integer> function) {
            return list.stream().map(function).reduce(0, (integer, integer2) -> integer + integer2);
        }

        public int getOrCreate(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            List<NbtElement> list = this.m_17733545(nbtElement);
            NbtPathArgument.C_15993481 c_15993481 = this.nodes[this.nodes.length - 1];
            return m_44493844(list, nbtElementx -> c_15993481.m_66693193(nbtElementx, supplier));
        }

        public int remove(NbtElement nbtElement) {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                list = this.nodes[i].m_60868925(list);
            }

            NbtPathArgument.C_15993481 c_15993481 = this.nodes[this.nodes.length - 1];
            return m_44493844(list, c_15993481::m_76113753);
        }

        private CommandSyntaxException m_88667584(NbtPathArgument.C_15993481 c_15993481) {
            int i = this.f_99383385.getInt(c_15993481);
            return NbtPathArgument.f_63361899.create(this.original.substring(0, i));
        }

        @Override
        public String toString() {
            return this.original;
        }
    }
}


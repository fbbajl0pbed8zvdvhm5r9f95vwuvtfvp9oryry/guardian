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
    public static final DynamicCommandExceptionType f_3736572 = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.nbtpath.nothing_found", object)
    );

    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }

    public static NbtPathArgument.NbtPath getNbtPath(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, NbtPathArgument.NbtPath.class);
    }

    public NbtPathArgument.NbtPath parse(StringReader stringReader) throws CommandSyntaxException {
        List<NbtPathArgument.C_2948571> list = Lists.newArrayList();
        int i = stringReader.getCursor();
        Object2IntMap<NbtPathArgument.C_2948571> object2IntMap = new Object2IntOpenHashMap<>();
        boolean bl = true;

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            NbtPathArgument.C_2948571 c_2948571 = m_8024281(stringReader, bl);
            list.add(c_2948571);
            object2IntMap.put(c_2948571, stringReader.getCursor() - i);
            bl = false;
            if (stringReader.canRead()) {
                char c = stringReader.peek();
                if (c != ' ' && c != '[' && c != '{') {
                    stringReader.expect('.');
                }
            }
        }

        return new NbtPathArgument.NbtPath(
            stringReader.getString().substring(i, stringReader.getCursor()), list.toArray(new NbtPathArgument.C_2948571[0]), object2IntMap
        );
    }

    private static NbtPathArgument.C_2948571 m_8024281(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        switch (stringReader.peek()) {
            case '"':
                String string = stringReader.readString();
                return m_3595742(stringReader, string);
            case '[':
                stringReader.skip();
                int i = stringReader.peek();
                if (i == 123) {
                    NbtCompound nbtCompound2 = new SnbtParser(stringReader).readCompound();
                    stringReader.expect(']');
                    return new NbtPathArgument.C_6102579(nbtCompound2);
                } else {
                    if (i == 93) {
                        stringReader.skip();
                        return NbtPathArgument.C_7263950.f_2095951;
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
                return new NbtPathArgument.C_4927897(nbtCompound);
            default:
                String string2 = parseUnquotedString(stringReader);
                return m_3595742(stringReader, string2);
        }
    }

    private static NbtPathArgument.C_2948571 m_3595742(StringReader stringReader, String string) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '{') {
            NbtCompound nbtCompound = new SnbtParser(stringReader).readCompound();
            return new NbtPathArgument.C_0404080(string, nbtCompound);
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

    private static Predicate<NbtElement> m_4674333(NbtCompound nbtCompound) {
        return nbtElement -> NbtUtils.matches(nbtCompound, nbtElement, true);
    }

    static class C_0404080 implements NbtPathArgument.C_2948571 {
        private final String f_0760340;
        private final NbtCompound f_8183068;
        private final Predicate<NbtElement> f_1362965;

        public C_0404080(String string, NbtCompound nbtCompound) {
            this.f_0760340 = string;
            this.f_8183068 = nbtCompound;
            this.f_1362965 = NbtPathArgument.m_4674333(nbtCompound);
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtElement nbtElement2 = ((NbtCompound)nbtElement).get(this.f_0760340);
                if (this.f_1362965.test(nbtElement2)) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_0760340);
                if (nbtElement2 == null) {
                    nbtElement2 = this.f_8183068.copy();
                    nbtCompound.put(this.f_0760340, nbtElement2);
                    list.add(nbtElement2);
                } else if (this.f_1362965.test(nbtElement2)) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public NbtElement m_6374202() {
            return new NbtCompound();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_0760340);
                if (this.f_1362965.test(nbtElement2)) {
                    NbtElement nbtElement3 = supplier.get();
                    if (!nbtElement3.equals(nbtElement2)) {
                        nbtCompound.put(this.f_0760340, nbtElement3);
                        return 1;
                    }
                }
            }

            return 0;
        }

        @Override
        public int m_4136423(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                NbtElement nbtElement2 = nbtCompound.get(this.f_0760340);
                if (this.f_1362965.test(nbtElement2)) {
                    nbtCompound.remove(this.f_0760340);
                    return 1;
                }
            }

            return 0;
        }
    }

    interface C_2948571 {
        void m_8584729(NbtElement nbtElement, List<NbtElement> list);

        void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list);

        NbtElement m_6374202();

        int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier);

        int m_4136423(NbtElement nbtElement);

        default List<NbtElement> m_8994994(List<NbtElement> list) {
            return this.m_0612703(list, this::m_8584729);
        }

        default List<NbtElement> m_5482507(List<NbtElement> list, Supplier<NbtElement> supplier) {
            return this.m_0612703(list, (nbtElement, listx) -> this.m_8281458(nbtElement, supplier, listx));
        }

        default List<NbtElement> m_0612703(List<NbtElement> list, BiConsumer<NbtElement, List<NbtElement>> biConsumer) {
            List<NbtElement> list2 = Lists.newArrayList();

            for (NbtElement nbtElement : list) {
                biConsumer.accept(nbtElement, list2);
            }

            return list2;
        }
    }

    static class C_4927897 implements NbtPathArgument.C_2948571 {
        private final Predicate<NbtElement> f_5838436;

        public C_4927897(NbtCompound nbtCompound) {
            this.f_5838436 = NbtPathArgument.m_4674333(nbtCompound);
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound && this.f_5838436.test(nbtElement)) {
                list.add(nbtElement);
            }
        }

        @Override
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            this.m_8584729(nbtElement, list);
        }

        @Override
        public NbtElement m_6374202() {
            return new NbtCompound();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
            return 0;
        }

        @Override
        public int m_4136423(NbtElement nbtElement) {
            return 0;
        }
    }

    static class C_6102579 implements NbtPathArgument.C_2948571 {
        private final NbtCompound f_1972889;
        private final Predicate<NbtElement> f_4124486;

        public C_6102579(NbtCompound nbtCompound) {
            this.f_1972889 = nbtCompound;
            this.f_4124486 = NbtPathArgument.m_4674333(nbtCompound);
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;
                nbtList.stream().filter(this.f_4124486).forEach(list::add);
            }
        }

        @Override
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            MutableBoolean mutableBoolean = new MutableBoolean();
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;
                nbtList.stream().filter(this.f_4124486).forEach(nbtElementx -> {
                    list.add(nbtElementx);
                    mutableBoolean.setTrue();
                });
                if (mutableBoolean.isFalse()) {
                    NbtCompound nbtCompound = this.f_1972889.copy();
                    nbtList.add(nbtCompound);
                    list.add(nbtCompound);
                }
            }
        }

        @Override
        public NbtElement m_6374202() {
            return new NbtList();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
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
                        if (this.f_4124486.test(nbtElement2)) {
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
        public int m_4136423(NbtElement nbtElement) {
            int i = 0;
            if (nbtElement instanceof NbtList) {
                NbtList nbtList = (NbtList)nbtElement;

                for (int j = nbtList.size() - 1; j >= 0; j--) {
                    if (this.f_4124486.test(nbtList.get(j))) {
                        nbtList.remove(j);
                        i++;
                    }
                }
            }

            return i;
        }
    }

    static class C_7263950 implements NbtPathArgument.C_2948571 {
        public static final NbtPathArgument.C_7263950 f_2095951 = new NbtPathArgument.C_7263950();

        private C_7263950() {
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCollection) {
                list.addAll((NbtCollection)nbtElement);
            }
        }

        @Override
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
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
        public NbtElement m_6374202() {
            return new NbtList();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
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
        public int m_4136423(NbtElement nbtElement) {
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

    static class IndexedElementNode implements NbtPathArgument.C_2948571 {
        private final int index;

        public IndexedElementNode(int i) {
            this.index = i;
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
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
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
            this.m_8584729(nbtElement, list);
        }

        @Override
        public NbtElement m_6374202() {
            return new NbtList();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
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
        public int m_4136423(NbtElement nbtElement) {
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

    static class NbtCompoundNode implements NbtPathArgument.C_2948571 {
        private final String name;

        public NbtCompoundNode(String string) {
            this.name = string;
        }

        @Override
        public void m_8584729(NbtElement nbtElement, List<NbtElement> list) {
            if (nbtElement instanceof NbtCompound) {
                NbtElement nbtElement2 = ((NbtCompound)nbtElement).get(this.name);
                if (nbtElement2 != null) {
                    list.add(nbtElement2);
                }
            }
        }

        @Override
        public void m_8281458(NbtElement nbtElement, Supplier<NbtElement> supplier, List<NbtElement> list) {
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
        public NbtElement m_6374202() {
            return new NbtCompound();
        }

        @Override
        public int m_3462676(NbtElement nbtElement, Supplier<NbtElement> supplier) {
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
        public int m_4136423(NbtElement nbtElement) {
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
        private final Object2IntMap<NbtPathArgument.C_2948571> f_2923219;
        private final NbtPathArgument.C_2948571[] nodes;

        public NbtPath(String string, NbtPathArgument.C_2948571[] c_2948571s, Object2IntMap<NbtPathArgument.C_2948571> object2IntMap) {
            this.original = string;
            this.nodes = c_2948571s;
            this.f_2923219 = object2IntMap;
        }

        public List<NbtElement> m_3916673(NbtElement nbtElement) throws CommandSyntaxException {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (NbtPathArgument.C_2948571 c_2948571 : this.nodes) {
                list = c_2948571.m_8994994(list);
                if (list.isEmpty()) {
                    throw this.m_1793820(c_2948571);
                }
            }

            return list;
        }

        public int get(NbtElement nbtElement) {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (NbtPathArgument.C_2948571 c_2948571 : this.nodes) {
                list = c_2948571.m_8994994(list);
                if (list.isEmpty()) {
                    return 0;
                }
            }

            return list.size();
        }

        private List<NbtElement> m_2604923(NbtElement nbtElement) throws CommandSyntaxException {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                NbtPathArgument.C_2948571 c_2948571 = this.nodes[i];
                int j = i + 1;
                list = c_2948571.m_5482507(list, this.nodes[j]::m_6374202);
                if (list.isEmpty()) {
                    throw this.m_1793820(c_2948571);
                }
            }

            return list;
        }

        public List<NbtElement> m_7147142(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            List<NbtElement> list = this.m_2604923(nbtElement);
            NbtPathArgument.C_2948571 c_2948571 = this.nodes[this.nodes.length - 1];
            return c_2948571.m_5482507(list, supplier);
        }

        private static int m_0804540(List<NbtElement> list, Function<NbtElement, Integer> function) {
            return list.stream().map(function).reduce(0, (integer, integer2) -> integer + integer2);
        }

        public int getOrCreate(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            List<NbtElement> list = this.m_2604923(nbtElement);
            NbtPathArgument.C_2948571 c_2948571 = this.nodes[this.nodes.length - 1];
            return m_0804540(list, nbtElementx -> c_2948571.m_3462676(nbtElementx, supplier));
        }

        public int remove(NbtElement nbtElement) {
            List<NbtElement> list = Collections.singletonList(nbtElement);

            for (int i = 0; i < this.nodes.length - 1; i++) {
                list = this.nodes[i].m_8994994(list);
            }

            NbtPathArgument.C_2948571 c_2948571 = this.nodes[this.nodes.length - 1];
            return m_0804540(list, c_2948571::m_4136423);
        }

        private CommandSyntaxException m_1793820(NbtPathArgument.C_2948571 c_2948571) {
            int i = this.f_2923219.getInt(c_2948571);
            return NbtPathArgument.f_3736572.create(this.original.substring(0, i));
        }

        @Override
        public String toString() {
            return this.original;
        }
    }
}


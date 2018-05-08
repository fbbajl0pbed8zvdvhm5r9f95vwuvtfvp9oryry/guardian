package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtCollection;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.command.source.CommandSourceStack;

public class NbtPathArgument implements ArgumentType<NbtPathArgument.NbtPath> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", ".");
    private static final ParameterizedCommandExceptionType INVALID_CHILD_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.nbtpath.child.invalid", "Can't access child '${child}', either doesn't exist or parent isn't a compound", "child"
    );
    private static final ParameterizedCommandExceptionType INVALID_ELEMENT_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.nbtpath.element.invalid", "Can't access element ${index}, either doesn't exist or parent isn't a list", "index"
    );
    private static final SimpleCommandExceptionType INVALID_NODE_EXCEPTION = new SimpleCommandExceptionType(
        "arguments.nbtpath.node.invalid", "Invalid nbt path, expected element name or index"
    );

    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }

    public static NbtPathArgument.NbtPath getNbtPath(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, NbtPathArgument.NbtPath.class);
    }

    public NbtPathArgument.NbtPath parse(StringReader stringReader) throws CommandSyntaxException {
        List<NbtPathArgument.Node> list = Lists.newArrayList();
        int i = stringReader.getCursor();

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            switch (stringReader.peek()) {
                case '"':
                    list.add(new NbtPathArgument.NbtCompoundNode(stringReader.readString()));
                    break;
                case '[':
                    stringReader.skip();
                    list.add(new NbtPathArgument.IndexedElementNode(stringReader.readInt()));
                    stringReader.expect(']');
                    break;
                default:
                    list.add(new NbtPathArgument.NbtCompoundNode(this.parseUnquotedString(stringReader)));
            }

            if (stringReader.canRead()) {
                char c = stringReader.peek();
                if (c != ' ' && c != '[') {
                    stringReader.expect('.');
                }
            }
        }

        return new NbtPathArgument.NbtPath(stringReader.getString().substring(i, stringReader.getCursor()), list.toArray(new NbtPathArgument.Node[0]));
    }

    private String parseUnquotedString(StringReader stringReader) throws CommandSyntaxException {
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
        return c != ' ' && c != '"' && c != '[' && c != ']' && c != '.';
    }

    static class IndexedElementNode implements NbtPathArgument.Node {
        private final int index;

        public IndexedElementNode(int i) {
            this.index = i;
        }

        @Override
        public NbtElement get(NbtElement nbtElement) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                if (nbtCollection.size() > this.index) {
                    return nbtCollection.getUnchecked(this.index);
                }
            }

            throw NbtPathArgument.INVALID_ELEMENT_EXCEPTION.create(this.index);
        }

        @Override
        public NbtElement getOrCreate(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            return this.get(nbtElement);
        }

        @Override
        public NbtElement createParent() {
            return new NbtList();
        }

        @Override
        public void getOrCreate(NbtElement nbtElement, NbtElement nbtElement2) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                if (nbtCollection.size() > this.index) {
                    nbtCollection.setUnchecked(this.index, nbtElement2);
                    return;
                }
            }

            throw NbtPathArgument.INVALID_ELEMENT_EXCEPTION.create(this.index);
        }

        @Override
        public void remove(NbtElement nbtElement) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                if (nbtCollection.size() > this.index) {
                    nbtCollection.removeUnchecked(this.index);
                    return;
                }
            }

            throw NbtPathArgument.INVALID_ELEMENT_EXCEPTION.create(this.index);
        }
    }

    static class NbtCompoundNode implements NbtPathArgument.Node {
        private final String name;

        public NbtCompoundNode(String string) {
            this.name = string;
        }

        @Override
        public NbtElement get(NbtElement nbtElement) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCompound) {
                return ((NbtCompound)nbtElement).get(this.name);
            } else {
                throw NbtPathArgument.INVALID_CHILD_EXCEPTION.create(this.name);
            }
        }

        @Override
        public NbtElement getOrCreate(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                if (nbtCompound.contains(this.name)) {
                    return nbtCompound.get(this.name);
                }

                NbtElement nbtElement2 = supplier.get();
                nbtCompound.put(this.name, nbtElement2);
                return nbtElement2;
            } else {
                throw NbtPathArgument.INVALID_CHILD_EXCEPTION.create(this.name);
            }
        }

        @Override
        public NbtElement createParent() {
            return new NbtCompound();
        }

        @Override
        public void getOrCreate(NbtElement nbtElement, NbtElement nbtElement2) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                nbtCompound.put(this.name, nbtElement2);
            } else {
                throw NbtPathArgument.INVALID_CHILD_EXCEPTION.create(this.name);
            }
        }

        @Override
        public void remove(NbtElement nbtElement) throws CommandSyntaxException {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                if (nbtCompound.contains(this.name)) {
                    nbtCompound.remove(this.name);
                    return;
                }
            }

            throw NbtPathArgument.INVALID_CHILD_EXCEPTION.create(this.name);
        }
    }

    public static class NbtPath {
        private final String original;
        private final NbtPathArgument.Node[] nodes;

        public NbtPath(String string, NbtPathArgument.Node[] nodes) {
            this.original = string;
            this.nodes = nodes;
        }

        public NbtElement get(NbtElement nbtElement) throws CommandSyntaxException {
            for (NbtPathArgument.Node node : this.nodes) {
                nbtElement = node.get(nbtElement);
            }

            return nbtElement;
        }

        public NbtElement getOrCreate(NbtElement nbtElement, NbtElement nbtElement2) throws CommandSyntaxException {
            for (int i = 0; i < this.nodes.length; i++) {
                NbtPathArgument.Node node = this.nodes[i];
                if (i < this.nodes.length - 1) {
                    int j = i + 1;
                    nbtElement = node.getOrCreate(nbtElement, () -> this.nodes[j].createParent());
                } else {
                    node.getOrCreate(nbtElement, nbtElement2);
                }
            }

            return nbtElement;
        }

        @Override
        public String toString() {
            return this.original;
        }

        public void remove(NbtElement nbtElement) throws CommandSyntaxException {
            for (int i = 0; i < this.nodes.length; i++) {
                NbtPathArgument.Node node = this.nodes[i];
                if (i < this.nodes.length - 1) {
                    nbtElement = node.get(nbtElement);
                } else {
                    node.remove(nbtElement);
                }
            }
        }
    }

    interface Node {
        NbtElement get(NbtElement nbtElement) throws CommandSyntaxException;

        NbtElement getOrCreate(NbtElement nbtElement, Supplier<NbtElement> supplier) throws CommandSyntaxException;

        NbtElement createParent();

        void getOrCreate(NbtElement nbtElement, NbtElement nbtElement2) throws CommandSyntaxException;

        void remove(NbtElement nbtElement) throws CommandSyntaxException;
    }
}


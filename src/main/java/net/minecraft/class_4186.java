package net.minecraft;

import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.PacketByteBuf;

public class class_4186 implements ArgumentType<class_4186.class_4187> {
    public static final SuggestionProvider<class_3915> field_20535 = (commandContext, suggestionsBuilder) -> {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        class_4318 lvt3 = new class_4318(stringReader);

        try {
            lvt3.method_19818();
        } catch (CommandSyntaxException var5) {
        }

        return lvt3.method_19761(
            suggestionsBuilder, suggestionsBuilderx -> class_3965.method_17571(commandContext.getSource().method_17576(), suggestionsBuilderx)
        );
    };
    private static final Collection<String> field_20536 = Arrays.asList("Player", "0123", "*", "@e");
    private static final SimpleCommandExceptionType field_20537 = new SimpleCommandExceptionType(new TranslatableText("argument.scoreHolder.empty"));
    private final boolean field_20538;

    public class_4186(boolean bl) {
        this.field_20538 = bl;
    }

    public static String method_18923(CommandContext<class_3915> commandContext, String string) throws CommandSyntaxException {
        return method_18929(commandContext, string).iterator().next();
    }

    public static Collection<String> method_18929(CommandContext<class_3915> commandContext, String string) throws CommandSyntaxException {
        return method_18924(commandContext, string, Collections::emptyList);
    }

    public static Collection<String> method_18930(CommandContext<class_3915> commandContext, String string) throws CommandSyntaxException {
        return method_18924(commandContext, string, commandContext.getSource().method_17473().method_20333()::getKnownPlayers);
    }

    public static Collection<String> method_18924(CommandContext<class_3915> commandContext, String string, Supplier<Collection<String>> supplier) throws CommandSyntaxException {
        Collection<String> collection = commandContext.getArgument(string, class_4186.class_4187.class).getNames(commandContext.getSource(), supplier);
        if (collection.isEmpty()) {
            throw class_4062.field_19707.create();
        } else {
            return collection;
        }
    }

    public static class_4186 method_18919() {
        return new class_4186(false);
    }

    public static class_4186 method_18927() {
        return new class_4186(true);
    }

    public class_4186.class_4187 parse(StringReader stringReader) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '@') {
            class_4318 lvt2 = new class_4318(stringReader);
            class_4317 lvt3 = lvt2.method_19818();
            if (!this.field_20538 && lvt3.method_19726() > 1) {
                throw class_4062.field_19704.create();
            } else {
                return new class_4186.class_4188(lvt3);
            }
        } else {
            int i = stringReader.getCursor();

            while (stringReader.canRead() && stringReader.peek() != ' ') {
                stringReader.skip();
            }

            String string = stringReader.getString().substring(i, stringReader.getCursor());
            if (string.equals("*")) {
                return (lvt0, supplier) -> {
                    Collection<String> collectionx = supplier.get();
                    if (collectionx.isEmpty()) {
                        throw field_20537.create();
                    } else {
                        return collectionx;
                    }
                };
            }

            Collection<String> collection = Collections.singleton(string);
            return (lvt1, supplier) -> collection;
        }
    }

    @Override
    public Collection<String> getExamples() {
        return field_20536;
    }

    @FunctionalInterface
    public interface class_4187 {
        Collection<String> getNames(class_3915 var1, Supplier<Collection<String>> supplier) throws CommandSyntaxException;
    }

    public static class class_4188 implements class_4186.class_4187 {
        private final class_4317 field_20539;

        public class_4188(class_4317 lvt1) {
            this.field_20539 = lvt1;
        }

        @Override
        public Collection<String> getNames(class_3915 lvt1, Supplier<Collection<String>> supplier) throws CommandSyntaxException {
            List<? extends Entity> list = this.field_20539.method_19735(lvt1);
            if (list.isEmpty()) {
                throw class_4062.field_19707.create();
            }

            List<String> list2 = Lists.newArrayList();

            for (Entity entity : list) {
                list2.add(entity.method_15586());
            }

            return list2;
        }
    }

    public static class class_4189 implements class_4322<class_4186> {
        public void method_18932(class_4186 argumentType, PacketByteBuf packetByteBuf) {
            byte b = 0;
            if (argumentType.field_20538) {
                b = (byte)(b | 1);
            }

            packetByteBuf.writeByte(b);
        }

        public class_4186 method_18933(PacketByteBuf packetByteBuf) {
            byte b = packetByteBuf.readByte();
            boolean bl = (b & 1) != 0;
            return new class_4186(bl);
        }

        public void method_18931(class_4186 argumentType, JsonObject jsonObject) {
            jsonObject.addProperty("amount", argumentType.field_20538 ? "multiple" : "single");
        }
    }
}


package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class class_4102 implements ArgumentType<class_4102.class_4103> {
    private static final Collection<String> field_19867 = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");

    public static class_4102 method_18091() {
        return new class_4102();
    }

    public static Text method_18093(CommandContext<class_3915> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, class_4102.class_4103.class)
            .method_18094(commandContext.getSource(), commandContext.getSource().method_17575(2));
    }

    public class_4102.class_4103 parse(StringReader stringReader) throws CommandSyntaxException {
        return class_4102.class_4103.method_18095(stringReader, true);
    }

    @Override
    public Collection<String> getExamples() {
        return field_19867;
    }

    public static class class_2306 {
        private final int field_10393;
        private final int field_19870;
        private final class_4317 field_19871;

        public class_2306(int i, int j, class_4317 lvt3) {
            this.field_10393 = i;
            this.field_19870 = j;
            this.field_19871 = lvt3;
        }

        public int method_9512() {
            return this.field_10393;
        }

        public int method_9513() {
            return this.field_19870;
        }

        @Nullable
        public Text method_18096(class_3915 lvt1) throws CommandSyntaxException {
            return class_4317.method_19732(this.field_19871.method_19735(lvt1));
        }
    }

    public static class class_4103 {
        private final String field_19868;
        private final class_4102.class_2306[] field_19869;

        public class_4103(String string, class_4102.class_2306[] lvt2) {
            this.field_19868 = string;
            this.field_19869 = lvt2;
        }

        public Text method_18094(class_3915 lvt1, boolean bl) throws CommandSyntaxException {
            if (this.field_19869.length != 0 && bl) {
                Text text = new LiteralText(this.field_19868.substring(0, this.field_19869[0].method_9512()));
                int i = this.field_19869[0].method_9512();

                for (class_4102.class_2306 lvt8 : this.field_19869) {
                    Text text2 = lvt8.method_18096(lvt1);
                    if (i < lvt8.method_9512()) {
                        text.append(this.field_19868.substring(i, lvt8.method_9512()));
                    }

                    if (text2 != null) {
                        text.append(text2);
                    }

                    i = lvt8.method_9513();
                }

                if (i < this.field_19868.length()) {
                    text.append(this.field_19868.substring(i, this.field_19868.length()));
                }

                return text;
            } else {
                return new LiteralText(this.field_19868);
            }
        }

        public static class_4102.class_4103 method_18095(StringReader stringReader, boolean bl) throws CommandSyntaxException {
            String string = stringReader.getString().substring(stringReader.getCursor(), stringReader.getTotalLength());
            if (!bl) {
                stringReader.setCursor(stringReader.getTotalLength());
                return new class_4102.class_4103(string, new class_4102.class_2306[0]);
            }

            List<class_4102.class_2306> list = Lists.newArrayList();
            int i = stringReader.getCursor();

            while (true) {
                int j;
                class_4317 lvt6;
                while (true) {
                    if (!stringReader.canRead()) {
                        return new class_4102.class_4103(string, list.toArray(new class_4102.class_2306[list.size()]));
                    }

                    if (stringReader.peek() == '@') {
                        j = stringReader.getCursor();

                        try {
                            class_4318 lvt7 = new class_4318(stringReader);
                            lvt6 = lvt7.method_19818();
                            break;
                        } catch (CommandSyntaxException commandSyntaxException) {
                            if (commandSyntaxException.getType() != class_4318.field_21211 && commandSyntaxException.getType() != class_4318.field_21209) {
                                throw commandSyntaxException;
                            }

                            stringReader.setCursor(j + 1);
                        }
                    } else {
                        stringReader.skip();
                    }
                }

                list.add(new class_4102.class_2306(j - i, stringReader.getCursor() - i, lvt6));
            }
        }
    }
}


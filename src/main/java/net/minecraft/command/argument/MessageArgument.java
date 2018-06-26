package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class MessageArgument implements ArgumentType<MessageArgument.Message> {
    private static final Collection<String> EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");

    public static MessageArgument message() {
        return new MessageArgument();
    }

    public static Text getMessage(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, MessageArgument.Message.class)
            .toText(commandContext.getSource(), commandContext.getSource().hasPermissions(2));
    }

    public MessageArgument.Message parse(StringReader stringReader) throws CommandSyntaxException {
        return MessageArgument.Message.parseText(stringReader, true);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Message {
        private final String text;
        private final MessageArgument.Part[] parts;

        public Message(String string, MessageArgument.Part[] parts) {
            this.text = string;
            this.parts = parts;
        }

        public Text toText(CommandSourceStack commandSourceStack, boolean bl) throws CommandSyntaxException {
            if (this.parts.length != 0 && bl) {
                LiteralText literalText = new LiteralText(this.text.substring(0, this.parts[0].getStart()));
                int i = this.parts[0].getStart();

                for (MessageArgument.Part part : this.parts) {
                    Text text = part.getText(commandSourceStack);
                    if (i < part.getStart()) {
                        literalText.append(this.text.substring(i, part.getStart()));
                    }

                    if (text != null) {
                        literalText.append(text);
                    }

                    i = part.getEnd();
                }

                if (i < this.text.length()) {
                    literalText.append(this.text.substring(i, this.text.length()));
                }

                return literalText;
            } else {
                return new LiteralText(this.text);
            }
        }

        public static MessageArgument.Message parseText(StringReader stringReader, boolean bl) throws CommandSyntaxException {
            String string = stringReader.getString().substring(stringReader.getCursor(), stringReader.getTotalLength());
            if (!bl) {
                stringReader.setCursor(stringReader.getTotalLength());
                return new MessageArgument.Message(string, new MessageArgument.Part[0]);
            }

            List<MessageArgument.Part> list = Lists.newArrayList();
            int i = stringReader.getCursor();

            while (true) {
                int j;
                EntitySelector entitySelector;
                while (true) {
                    if (!stringReader.canRead()) {
                        return new MessageArgument.Message(string, list.toArray(new MessageArgument.Part[list.size()]));
                    }

                    if (stringReader.peek() == '@') {
                        j = stringReader.getCursor();

                        try {
                            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader);
                            entitySelector = entitySelectorParser.parse();
                            break;
                        } catch (CommandSyntaxException commandSyntaxException) {
                            if (commandSyntaxException.getType() != EntitySelectorParser.SELECTOR_MISSING_EXCEPTION
                                && commandSyntaxException.getType() != EntitySelectorParser.UNKNOWN_SELECTOR_EXCEPTION) {
                                throw commandSyntaxException;
                            }

                            stringReader.setCursor(j + 1);
                        }
                    } else {
                        stringReader.skip();
                    }
                }

                list.add(new MessageArgument.Part(j - i, stringReader.getCursor() - i, entitySelector));
            }
        }
    }

    public static class Part {
        private final int start;
        private final int end;
        private final EntitySelector selector;

        public Part(int i, int j, EntitySelector entitySelector) {
            this.start = i;
            this.end = j;
            this.selector = entitySelector;
        }

        public int getStart() {
            return this.start;
        }

        public int getEnd() {
            return this.end;
        }

        @Nullable
        public Text getText(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            return EntitySelector.joinNames(this.selector.findEntities(commandSourceStack));
        }
    }
}


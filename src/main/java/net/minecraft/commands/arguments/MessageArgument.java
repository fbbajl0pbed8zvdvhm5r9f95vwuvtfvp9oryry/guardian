package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;

public class MessageArgument implements SignedArgument<MessageArgument.Message> {
    private static final Collection<String> EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");

    public static MessageArgument message() {
        return new MessageArgument();
    }

    public static Component getMessage(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        MessageArgument.Message message = context.getArgument(name, MessageArgument.Message.class);
        return message.resolveComponent(context.getSource());
    }

    public static void resolveChatMessage(CommandContext<CommandSourceStack> context, String key, Consumer<PlayerChatMessage> callback) throws CommandSyntaxException {
        MessageArgument.Message message = context.getArgument(key, MessageArgument.Message.class);
        CommandSourceStack commandSourceStack = context.getSource();
        Component component = message.resolveComponent(commandSourceStack);
        CommandSigningContext commandSigningContext = commandSourceStack.getSigningContext();
        PlayerChatMessage playerChatMessage = commandSigningContext.getArgument(key);
        if (playerChatMessage != null) {
            resolveSignedMessage(callback, commandSourceStack, playerChatMessage.withUnsignedContent(component));
        } else {
            resolveDisguisedMessage(callback, commandSourceStack, PlayerChatMessage.system(message.text).withUnsignedContent(component));
        }
    }

    private static void resolveSignedMessage(Consumer<PlayerChatMessage> callback, CommandSourceStack source, PlayerChatMessage message) {
        MinecraftServer minecraftServer = source.getServer();
        CompletableFuture<FilteredText> completableFuture = filterPlainText(source, message);
        CompletableFuture<Component> completableFuture2 = minecraftServer.getChatDecorator().decorate(source.getPlayer(), message.decoratedContent());
        source.getChatMessageChainer().append(executor -> CompletableFuture.allOf(completableFuture, completableFuture2).thenAcceptAsync(ignored -> {
            PlayerChatMessage playerChatMessage2 = message.withUnsignedContent(completableFuture2.join()).filter(completableFuture.join().mask());
            callback.accept(playerChatMessage2);
        }, executor));
    }

    private static void resolveDisguisedMessage(Consumer<PlayerChatMessage> callback, CommandSourceStack source, PlayerChatMessage message) {
        MinecraftServer minecraftServer = source.getServer();
        CompletableFuture<Component> completableFuture = minecraftServer.getChatDecorator().decorate(source.getPlayer(), message.decoratedContent());
        source.getChatMessageChainer()
            .append(executor -> completableFuture.thenAcceptAsync(component -> callback.accept(message.withUnsignedContent(component)), executor));
    }

    private static CompletableFuture<FilteredText> filterPlainText(CommandSourceStack source, PlayerChatMessage message) {
        ServerPlayer serverPlayer = source.getPlayer();
        return serverPlayer != null && message.hasSignatureFrom(serverPlayer.getUUID())
            ? serverPlayer.getTextFilter().processStreamMessage(message.signedContent())
            : CompletableFuture.completedFuture(FilteredText.passThrough(message.signedContent()));
    }

    public MessageArgument.Message parse(StringReader reader) throws CommandSyntaxException {
        return MessageArgument.Message.parseText(reader, true);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Message {
        final String text;
        private final MessageArgument.Part[] parts;

        public Message(String text, MessageArgument.Part[] parts) {
            this.text = text;
            this.parts = parts;
        }

        public String getText() {
            return this.text;
        }

        public MessageArgument.Part[] getParts() {
            return this.parts;
        }

        Component resolveComponent(CommandSourceStack source) throws CommandSyntaxException {
            return this.toComponent(source, source.hasPermission(2));
        }

        /**
         * Converts this message into a text component, replacing any selectors in the text with the actual evaluated selector.
         */
        public Component toComponent(CommandSourceStack source, boolean allowSelectors) throws CommandSyntaxException {
            if (this.parts.length != 0 && allowSelectors) {
                MutableComponent mutableComponent = Component.literal(this.text.substring(0, this.parts[0].getStart()));
                int i = this.parts[0].getStart();

                for (MessageArgument.Part part : this.parts) {
                    Component component = part.toComponent(source);
                    if (i < part.getStart()) {
                        mutableComponent.append(this.text.substring(i, part.getStart()));
                    }

                    if (component != null) {
                        mutableComponent.append(component);
                    }

                    i = part.getEnd();
                }

                if (i < this.text.length()) {
                    mutableComponent.append(this.text.substring(i));
                }

                return mutableComponent;
            } else {
                return Component.literal(this.text);
            }
        }

        /**
         * Parses a message. The algorithm for this is simply to run through and look for selectors, ignoring any invalid selectors in the text (since players may type e.g. "[@]").
         */
        public static MessageArgument.Message parseText(StringReader reader, boolean allowSelectors) throws CommandSyntaxException {
            String string = reader.getString().substring(reader.getCursor(), reader.getTotalLength());
            if (!allowSelectors) {
                reader.setCursor(reader.getTotalLength());
                return new MessageArgument.Message(string, new MessageArgument.Part[0]);
            }

            List<MessageArgument.Part> list = Lists.newArrayList();
            int i = reader.getCursor();

            while (true) {
                int j;
                EntitySelector entitySelector;
                while (true) {
                    if (!reader.canRead()) {
                        return new MessageArgument.Message(string, list.toArray(new MessageArgument.Part[0]));
                    }

                    if (reader.peek() == '@') {
                        j = reader.getCursor();

                        try {
                            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(reader);
                            entitySelector = entitySelectorParser.parse();
                            break;
                        } catch (CommandSyntaxException commandSyntaxException) {
                            if (commandSyntaxException.getType() != EntitySelectorParser.ERROR_MISSING_SELECTOR_TYPE
                                && commandSyntaxException.getType() != EntitySelectorParser.ERROR_UNKNOWN_SELECTOR_TYPE) {
                                throw commandSyntaxException;
                            }

                            reader.setCursor(j + 1);
                        }
                    } else {
                        reader.skip();
                    }
                }

                list.add(new MessageArgument.Part(j - i, reader.getCursor() - i, entitySelector));
            }
        }
    }

    public static class Part {
        private final int start;
        private final int end;
        private final EntitySelector selector;

        public Part(int start, int end, EntitySelector selector) {
            this.start = start;
            this.end = end;
            this.selector = selector;
        }

        public int getStart() {
            return this.start;
        }

        public int getEnd() {
            return this.end;
        }

        public EntitySelector getSelector() {
            return this.selector;
        }

        /**
         * Runs the selector and returns the component produced by it. This method does not actually appear to ever return null.
         */
        @Nullable
        public Component toComponent(CommandSourceStack source) throws CommandSyntaxException {
            return EntitySelector.joinNames(this.selector.findEntities(source));
        }
    }
}


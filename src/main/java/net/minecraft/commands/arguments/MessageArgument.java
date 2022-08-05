package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.ChatMessageContent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.players.PlayerList;
import org.slf4j.Logger;

public class MessageArgument implements SignedArgument<MessageArgument.Message> {
    private static final Collection<String> EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");
    private static final Logger LOGGER = LogUtils.getLogger();

    public static MessageArgument message() {
        return new MessageArgument();
    }

    public static Component getMessage(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        MessageArgument.Message message = context.getArgument(name, MessageArgument.Message.class);
        return message.resolveComponent(context.getSource());
    }

    public static MessageArgument.ChatMessage getChatMessage(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        MessageArgument.Message message = context.getArgument(name, MessageArgument.Message.class);
        Component component = message.resolveComponent(context.getSource());
        CommandSigningContext commandSigningContext = context.getSource().getSigningContext();
        PlayerChatMessage playerChatMessage = commandSigningContext.getArgument(name);
        if (playerChatMessage == null) {
            ChatMessageContent chatMessageContent = new ChatMessageContent(message.text, component);
            return new MessageArgument.ChatMessage(PlayerChatMessage.system(chatMessageContent));
        } else {
            return new MessageArgument.ChatMessage(ChatDecorator.attachIfNotDecorated(playerChatMessage, component));
        }
    }

    public MessageArgument.Message parse(StringReader reader) throws CommandSyntaxException {
        return MessageArgument.Message.parseText(reader, true);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public String getSignableText(MessageArgument.Message argument) {
        return argument.getText();
    }

    public CompletableFuture<Component> resolvePreview(CommandSourceStack source, MessageArgument.Message message) throws CommandSyntaxException {
        return message.resolveDecoratedComponent(source);
    }

    @Override
    public Class<MessageArgument.Message> getValueType() {
        return MessageArgument.Message.class;
    }

    static void logResolutionFailure(CommandSourceStack source, CompletableFuture<?> completableFuture) {
        completableFuture.exceptionally(throwable -> {
            LOGGER.error("Encountered unexpected exception while resolving chat message argument from '{}'", source.getDisplayName().getString(), throwable);
            return null;
        });
    }

    public record ChatMessage(PlayerChatMessage signedArgument) {
        public void resolve(CommandSourceStack source, Consumer<PlayerChatMessage> messageConsumer) {
            MinecraftServer minecraftServer = source.getServer();
            source.getChatMessageChainer().append(() -> {
                CompletableFuture<FilteredText> completableFuture = this.filterPlainText(source, this.signedArgument.signedContent().plain());
                CompletableFuture<PlayerChatMessage> completableFuture2 = minecraftServer.getChatDecorator().decorate(source.getPlayer(), this.signedArgument);
                return CompletableFuture.allOf(completableFuture, completableFuture2).thenAcceptAsync(void_ -> {
                    PlayerChatMessage playerChatMessage = completableFuture2.join().filter(completableFuture.join().mask());
                    messageConsumer.accept(playerChatMessage);
                }, minecraftServer);
            });
        }

        private CompletableFuture<FilteredText> filterPlainText(CommandSourceStack source, String message) {
            ServerPlayer serverPlayer = source.getPlayer();
            return serverPlayer != null && this.signedArgument.hasSignatureFrom(serverPlayer.getUUID())
                ? serverPlayer.getTextFilter().processStreamMessage(message)
                : CompletableFuture.completedFuture(FilteredText.passThrough(message));
        }

        public void consume(CommandSourceStack source) {
            if (!this.signedArgument.signer().isSystem()) {
                this.resolve(source, playerChatMessage -> {
                    PlayerList playerList = source.getServer().getPlayerList();
                    playerList.broadcastMessageHeader(playerChatMessage, Set.of());
                });
            }
        }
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

        CompletableFuture<Component> resolveDecoratedComponent(CommandSourceStack source) throws CommandSyntaxException {
            Component component = this.resolveComponent(source);
            CompletableFuture<Component> completableFuture = source.getServer().getChatDecorator().decorate(source.getPlayer(), component);
            MessageArgument.logResolutionFailure(source, completableFuture);
            return completableFuture;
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


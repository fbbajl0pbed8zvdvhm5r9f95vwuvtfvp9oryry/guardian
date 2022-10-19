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

public class MessageArgument implements SignedArgument<Message> {
    private static final Collection<String> EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");

    public static MessageArgument message() {
        return new MessageArgument();
    }

    public static Component getMessage(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Message message = (Message)commandContext.getArgument(string, Message.class);
        return message.resolveComponent((CommandSourceStack)commandContext.getSource());
    }

    public static void resolveChatMessage(CommandContext<CommandSourceStack> commandContext, String string, Consumer<PlayerChatMessage> consumer) throws CommandSyntaxException {
        Message message = (Message)commandContext.getArgument(string, Message.class);
        CommandSourceStack commandSourceStack = (CommandSourceStack)commandContext.getSource();
        Component component = message.resolveComponent(commandSourceStack);
        CommandSigningContext commandSigningContext = commandSourceStack.getSigningContext();
        PlayerChatMessage playerChatMessage = commandSigningContext.getArgument(string);
        if (playerChatMessage != null) {
            resolveSignedMessage(consumer, commandSourceStack, playerChatMessage.withUnsignedContent(component));
        } else {
            resolveDisguisedMessage(consumer, commandSourceStack, PlayerChatMessage.system(message.text).withUnsignedContent(component));
        }

    }

    private static void resolveSignedMessage(Consumer<PlayerChatMessage> consumer, CommandSourceStack commandSourceStack, PlayerChatMessage playerChatMessage) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        CompletableFuture<FilteredText> completableFuture = filterPlainText(commandSourceStack, playerChatMessage);
        CompletableFuture<Component> completableFuture2 = minecraftServer.getChatDecorator().decorate(commandSourceStack.getPlayer(), playerChatMessage.decoratedContent());
        commandSourceStack.getChatMessageChainer().append((executor) -> {
            return CompletableFuture.allOf(completableFuture, completableFuture2).thenAcceptAsync((void_) -> {
                PlayerChatMessage playerChatMessage2 = playerChatMessage.withUnsignedContent((Component)completableFuture2.join()).filter(((FilteredText)completableFuture.join()).mask());
                consumer.accept(playerChatMessage2);
            }, executor);
        });
    }

    private static void resolveDisguisedMessage(Consumer<PlayerChatMessage> consumer, CommandSourceStack commandSourceStack, PlayerChatMessage playerChatMessage) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        CompletableFuture<Component> completableFuture = minecraftServer.getChatDecorator().decorate(commandSourceStack.getPlayer(), playerChatMessage.decoratedContent());
        commandSourceStack.getChatMessageChainer().append((executor) -> {
            return completableFuture.thenAcceptAsync((component) -> {
                consumer.accept(playerChatMessage.withUnsignedContent(component));
            }, executor);
        });
    }

    private static CompletableFuture<FilteredText> filterPlainText(CommandSourceStack commandSourceStack, PlayerChatMessage playerChatMessage) {
        ServerPlayer serverPlayer = commandSourceStack.getPlayer();
        return serverPlayer != null && playerChatMessage.hasSignatureFrom(serverPlayer.getUUID()) ? serverPlayer.getTextFilter().processStreamMessage(playerChatMessage.signedContent()) : CompletableFuture.completedFuture(FilteredText.passThrough(playerChatMessage.signedContent()));
    }

    public Message parse(StringReader stringReader) throws CommandSyntaxException {
        return MessageArgument.Message.parseText(stringReader, true);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Message {
        final String text;
        private final Part[] parts;

        public Message(String string, Part[] parts) {
            this.text = string;
            this.parts = parts;
        }

        public String getText() {
            return this.text;
        }

        public Part[] getParts() {
            return this.parts;
        }

        Component resolveComponent(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            return this.toComponent(commandSourceStack, commandSourceStack.hasPermission(2));
        }

        public Component toComponent(CommandSourceStack commandSourceStack, boolean bl) throws CommandSyntaxException {
            if (this.parts.length != 0 && bl) {
                MutableComponent mutableComponent = Component.literal(this.text.substring(0, this.parts[0].getStart()));
                int i = this.parts[0].getStart();
                Part[] var5 = this.parts;
                int var6 = var5.length;

                for(int var7 = 0; var7 < var6; ++var7) {
                    Part part = var5[var7];
                    Component component = part.toComponent(commandSourceStack);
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

        public static Message parseText(StringReader stringReader, boolean bl) throws CommandSyntaxException {
            String string = stringReader.getString().substring(stringReader.getCursor(), stringReader.getTotalLength());
            if (!bl) {
                stringReader.setCursor(stringReader.getTotalLength());
                return new Message(string, new Part[0]);
            } else {
                List<Part> list = Lists.newArrayList();
                int i = stringReader.getCursor();

                while(true) {
                    int j;
                    EntitySelector entitySelector2;
                    label38:
                    while(true) {
                        while(stringReader.canRead()) {
                            if (stringReader.peek() == '@') {
                                j = stringReader.getCursor();

                                try {
                                    EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader);
                                    entitySelector2 = entitySelectorParser.parse();
                                    break label38;
                                } catch (CommandSyntaxException var8) {
                                    if (var8.getType() != EntitySelectorParser.ERROR_MISSING_SELECTOR_TYPE && var8.getType() != EntitySelectorParser.ERROR_UNKNOWN_SELECTOR_TYPE) {
                                        throw var8;
                                    }

                                    stringReader.setCursor(j + 1);
                                }
                            } else {
                                stringReader.skip();
                            }
                        }

                        return new Message(string, (Part[])list.toArray(new Part[0]));
                    }

                    list.add(new Part(j - i, stringReader.getCursor() - i, entitySelector2));
                }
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

        public EntitySelector getSelector() {
            return this.selector;
        }

        @Nullable
        public Component toComponent(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            return EntitySelector.joinNames(this.selector.findEntities(commandSourceStack));
        }
    }
}


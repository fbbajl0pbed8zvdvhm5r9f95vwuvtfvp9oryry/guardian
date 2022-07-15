package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Iterator;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ChatSender;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.OutgoingPlayerChatMessage;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;

public class TeamMsgCommand {
    private static final Style SUGGEST_STYLE;
    private static final SimpleCommandExceptionType ERROR_NOT_ON_TEAM;

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("teammsg").then(Commands.argument("message", MessageArgument.message()).executes((commandContext) -> {
            MessageArgument.ChatMessage chatMessage = MessageArgument.getChatMessage(commandContext, "message");

            try {
                return sendMessage((CommandSourceStack)commandContext.getSource(), chatMessage);
            } catch (Exception var3) {
                chatMessage.consume((CommandSourceStack)commandContext.getSource());
                throw var3;
            }
        })));
        commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("tm").redirect(literalCommandNode));
    }

    private static int sendMessage(CommandSourceStack commandSourceStack, MessageArgument.ChatMessage chatMessage) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrException();
        PlayerTeam playerTeam = (PlayerTeam)entity.getTeam();
        if (playerTeam == null) {
            throw ERROR_NOT_ON_TEAM.create();
        } else {
            Component component = playerTeam.getFormattedDisplayName().withStyle(SUGGEST_STYLE);
            ChatSender chatSender = commandSourceStack.asChatSender();
            ChatType.Bound bound = ChatType.bind(ChatType.TEAM_MSG_COMMAND_INCOMING, commandSourceStack).withTargetName(component);
            ChatType.Bound bound2 = ChatType.bind(ChatType.TEAM_MSG_COMMAND_OUTGOING, commandSourceStack).withTargetName(component);
            List<ServerPlayer> list = commandSourceStack.getServer().getPlayerList().getPlayers().stream().filter((serverPlayer) -> {
                return serverPlayer == entity || serverPlayer.getTeam() == playerTeam;
            }).toList();
            chatMessage.resolve(commandSourceStack, (filteredText) -> {
                FilteredText<OutgoingPlayerChatMessage> filteredText2 = OutgoingPlayerChatMessage.createFromFiltered(filteredText, chatSender);
                Iterator var8 = list.iterator();

                while(var8.hasNext()) {
                    ServerPlayer serverPlayer = (ServerPlayer)var8.next();
                    if (serverPlayer == entity) {
                        serverPlayer.sendChatMessage((OutgoingPlayerChatMessage)filteredText2.raw(), bound2);
                    } else {
                        OutgoingPlayerChatMessage outgoingPlayerChatMessage = (OutgoingPlayerChatMessage)filteredText2.filter(commandSourceStack, serverPlayer);
                        if (outgoingPlayerChatMessage != null) {
                            serverPlayer.sendChatMessage(outgoingPlayerChatMessage, bound);
                        }
                    }
                }

                ((OutgoingPlayerChatMessage)filteredText2.raw()).sendHeadersToRemainingPlayers(commandSourceStack.getServer().getPlayerList());
            });
            return list.size();
        }
    }

    static {
        SUGGEST_STYLE = Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.type.team.hover"))).withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/teammsg "));
        ERROR_NOT_ON_TEAM = new SimpleCommandExceptionType(Component.translatable("commands.teammsg.failed.noteam"));
    }
}


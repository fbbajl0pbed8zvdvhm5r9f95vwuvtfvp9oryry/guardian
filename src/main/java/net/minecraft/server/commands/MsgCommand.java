package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingPlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;

public class MsgCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("msg").then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("message", MessageArgument.message()).executes((commandContext) -> {
            MessageArgument.ChatMessage chatMessage = MessageArgument.getChatMessage(commandContext, "message");

            try {
                return sendMessage((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), chatMessage);
            } catch (Exception var3) {
                chatMessage.consume((CommandSourceStack)commandContext.getSource());
                throw var3;
            }
        }))));
        commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("tell").redirect(literalCommandNode));
        commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("w").redirect(literalCommandNode));
    }

    private static int sendMessage(CommandSourceStack commandSourceStack, Collection<ServerPlayer> collection, MessageArgument.ChatMessage chatMessage) {
        ChatType.Bound bound = ChatType.bind(ChatType.MSG_COMMAND_INCOMING, commandSourceStack);
        chatMessage.resolve(commandSourceStack, (playerChatMessage) -> {
            OutgoingPlayerChatMessage outgoingPlayerChatMessage = OutgoingPlayerChatMessage.create(playerChatMessage);
            boolean bl = playerChatMessage.isFullyFiltered();
            Entity entity = commandSourceStack.getEntity();
            boolean bl2 = false;

            ServerPlayer serverPlayer;
            boolean bl3;
            for(Iterator var8 = collection.iterator(); var8.hasNext(); bl2 |= bl && bl3 && serverPlayer != entity) {
                serverPlayer = (ServerPlayer)var8.next();
                ChatType.Bound bound2 = ChatType.bind(ChatType.MSG_COMMAND_OUTGOING, commandSourceStack).withTargetName(serverPlayer.getDisplayName());
                commandSourceStack.sendChatMessage(outgoingPlayerChatMessage, false, bound2);
                bl3 = commandSourceStack.shouldFilterMessageTo(serverPlayer);
                serverPlayer.sendChatMessage(outgoingPlayerChatMessage, bl3, bound);
            }

            if (bl2) {
                commandSourceStack.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
            }

            outgoingPlayerChatMessage.sendHeadersToRemainingPlayers(commandSourceStack.getServer().getPlayerList());
        });
        return collection.size();
    }
}


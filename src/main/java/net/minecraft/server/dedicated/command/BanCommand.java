package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.server.PlayerBanEntry;
import net.minecraft.server.PlayerBans;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class BanCommand {
    private static final SimpleCommandExceptionType COULD_NOT_BAN_EXCEPTION = new SimpleCommandExceptionType(
        "commands.ban.failed", "Nothing changed, the player is already banned"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("ban")
                .requires(commandSourceStack -> commandSourceStack.getServer().getPlayerManager().getBans().isEnabled() && commandSourceStack.hasPermissions(3))
                .then(
                    CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                        .executes(commandContext -> ban(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets"), null))
                        .then(
                            CommandManager.argument("reason", MessageArgument.message())
                                .executes(
                                    commandContext -> ban(
                                        commandContext.getSource(),
                                        GameProfileArgument.getGameProfiles(commandContext, "targets"),
                                        MessageArgument.getMessage(commandContext, "reason")
                                    )
                                )
                        )
                )
        );
    }

    private static int ban(CommandSourceStack commandSourceStack, Collection<GameProfile> collection, @Nullable Text text) throws CommandSyntaxException {
        PlayerBans playerBans = commandSourceStack.getServer().getPlayerManager().getBans();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (!playerBans.isBanned(gameProfile)) {
                PlayerBanEntry playerBanEntry = new PlayerBanEntry(
                    gameProfile, null, commandSourceStack.getName(), null, text == null ? null : text.getString()
                );
                playerBans.add(playerBanEntry);
                i++;
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.ban.success", TextUtils.getDisplayName(gameProfile), playerBanEntry.getReason()), true
                );
                ServerPlayerEntity serverPlayerEntity = commandSourceStack.getServer().getPlayerManager().get(gameProfile.getId());
                if (serverPlayerEntity != null) {
                    serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.banned"));
                }
            }
        }

        if (i == 0) {
            throw COULD_NOT_BAN_EXCEPTION.create();
        } else {
            return i;
        }
    }
}


package net.minecraft.server.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.item.component.ResolvableProfile;

public class FetchProfileCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            Commands.literal("fetchprofile")
                .requires(Commands.hasPermission(2))
                .then(
                    Commands.literal("name")
                        .then(
                            Commands.argument("name", StringArgumentType.greedyString())
                                .executes(commandContext -> resolveName(commandContext.getSource(), StringArgumentType.getString(commandContext, "name")))
                        )
                )
                .then(
                    Commands.literal("id")
                        .then(
                            Commands.argument("id", UuidArgument.uuid())
                                .executes(commandContext -> resolveId(commandContext.getSource(), UuidArgument.getUuid(commandContext, "id")))
                        )
                )
        );
    }

    private static void reportResolvedProfile(CommandSourceStack commandSourceStack, GameProfile gameProfile, String string, Component component) {
        ResolvableProfile resolvableProfile = ResolvableProfile.createResolved(gameProfile);
        ResolvableProfile.CODEC
            .encodeStart(NbtOps.INSTANCE, resolvableProfile)
            .ifSuccess(
                tag -> {
                    String string2 = tag.toString();
                    commandSourceStack.sendSuccess(
                        () -> {
                            Component component2 = ComponentUtils.formatList(
                                List.of(
                                    Component.translatable("commands.profile_fetch.copy_component")
                                        .withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(string2))),
                                    Component.translatable("commands.profile_fetch.give_item")
                                        .withStyle(
                                            style -> style.withClickEvent(new ClickEvent.RunCommand("give @s minecraft:player_head[profile=" + string2 + "]"))
                                        )
                                ),
                                CommonComponents.SPACE,
                                mutableComponent -> ComponentUtils.wrapInSquareBrackets(mutableComponent.withStyle(ChatFormatting.GREEN))
                            );
                            return Component.translatable(string, component, component2);
                        },
                        false
                    );
                }
            )
            .ifError(error -> commandSourceStack.sendFailure(Component.translatable("commands.profile_fetch.failed_to_serialize", error.message())));
    }

    private static int resolveName(CommandSourceStack commandSourceStack, String string) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        ProfileResolver profileResolver = minecraftServer.services().profileResolver();
        Util.nonCriticalIoPool()
            .execute(
                () -> {
                    Component component = Component.literal(string);
                    Optional<GameProfile> optional = profileResolver.fetchByName(string);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            gameProfile -> reportResolvedProfile(commandSourceStack, gameProfile, "commands.profile_fetch.name.success", component),
                            () -> commandSourceStack.sendFailure(Component.translatable("commands.profile_fetch.name.failure", component))
                        )
                    );
                }
            );
        return 1;
    }

    private static int resolveId(CommandSourceStack commandSourceStack, UUID uUID) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        ProfileResolver profileResolver = minecraftServer.services().profileResolver();
        Util.nonCriticalIoPool()
            .execute(
                () -> {
                    Component component = Component.translationArg(uUID);
                    Optional<GameProfile> optional = profileResolver.fetchById(uUID);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            gameProfile -> reportResolvedProfile(commandSourceStack, gameProfile, "commands.profile_fetch.id.success", component),
                            () -> commandSourceStack.sendFailure(Component.translatable("commands.profile_fetch.id.failure", component))
                        )
                    );
                }
            );
        return 1;
    }
}


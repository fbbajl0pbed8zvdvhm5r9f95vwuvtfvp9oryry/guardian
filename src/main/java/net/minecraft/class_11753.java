package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.command.argument.UuidArgumentType;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.nbt.NbtOps;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

public class class_11753 {
    public static void method_73262(CommandDispatcher<ServerCommandSource> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("fetchprofile")
                .requires(CommandManager.requirePermissionLevel(2))
                .then(
                    CommandManager.literal("name")
                        .then(
                            CommandManager.argument("name", StringArgumentType.greedyString())
                                .executes(commandContext -> method_73266(commandContext.getSource(), StringArgumentType.getString(commandContext, "name")))
                        )
                )
                .then(
                    CommandManager.literal("id")
                        .then(
                            CommandManager.argument("id", UuidArgumentType.uuid())
                                .executes(commandContext -> method_73268(commandContext.getSource(), UuidArgumentType.getUuid(commandContext, "id")))
                        )
                )
        );
    }

    private static void method_73264(ServerCommandSource serverCommandSource, GameProfile gameProfile, String string, Text text) {
        ProfileComponent profileComponent = ProfileComponent.method_73307(gameProfile);
        ProfileComponent.CODEC
            .encodeStart(NbtOps.INSTANCE, profileComponent)
            .ifSuccess(
                nbtElement -> {
                    String string2 = nbtElement.toString();
                    serverCommandSource.sendFeedback(
                        () -> {
                            Text text2 = Texts.join(
                                List.of(
                                    Text.translatable("commands.profile_fetch.copy_component")
                                        .styled(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(string2))),
                                    Text.translatable("commands.profile_fetch.give_item")
                                        .styled(
                                            style -> style.withClickEvent(new ClickEvent.RunCommand("give @s minecraft:player_head[profile=" + string2 + "]"))
                                        )
                                ),
                                ScreenTexts.SPACE,
                                mutableText -> Texts.bracketed(mutableText.formatted(Formatting.GREEN))
                            );
                            return Text.translatable(string, text, text2);
                        },
                        false
                    );
                }
            )
            .ifError(error -> serverCommandSource.sendError(Text.translatable("commands.profile_fetch.failed_to_serialize", error.message())));
    }

    private static int method_73266(ServerCommandSource serverCommandSource, String string) {
        MinecraftServer minecraftServer = serverCommandSource.getServer();
        class_11755 lvt3 = minecraftServer.method_73550().profileResolver();
        Util.getDownloadWorkerExecutor()
            .execute(
                () -> {
                    Text text = Text.literal(string);
                    Optional<GameProfile> optional = lvt3.method_73289(string);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            gameProfile -> method_73264(serverCommandSource, gameProfile, "commands.profile_fetch.name.success", text),
                            () -> serverCommandSource.sendError(Text.translatable("commands.profile_fetch.name.failure", text))
                        )
                    );
                }
            );
        return 1;
    }

    private static int method_73268(ServerCommandSource serverCommandSource, UUID uUID) {
        MinecraftServer minecraftServer = serverCommandSource.getServer();
        class_11755 lvt3 = minecraftServer.method_73550().profileResolver();
        Util.getDownloadWorkerExecutor()
            .execute(
                () -> {
                    Text text = Text.of(uUID);
                    Optional<GameProfile> optional = lvt3.method_73290(uUID);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            gameProfile -> method_73264(serverCommandSource, gameProfile, "commands.profile_fetch.id.success", text),
                            () -> serverCommandSource.sendError(Text.translatable("commands.profile_fetch.id.failure", text))
                        )
                    );
                }
            );
        return 1;
    }
}


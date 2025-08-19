package net.minecraft.server.command;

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
import net.minecraft.server.GameProfileResolver;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

public class FetchProfileCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
            CommandManager.literal("fetchprofile")
                .requires(CommandManager.requirePermissionLevel(2))
                .then(
                    CommandManager.literal("name")
                        .then(
                            CommandManager.argument("name", StringArgumentType.greedyString())
                                .executes(context -> executeName(context.getSource(), StringArgumentType.getString(context, "name")))
                        )
                )
                .then(
                    CommandManager.literal("id")
                        .then(
                            CommandManager.argument("id", UuidArgumentType.uuid())
                                .executes(context -> executeId(context.getSource(), UuidArgumentType.getUuid(context, "id")))
                        )
                )
        );
    }

    private static void method_73264(ServerCommandSource source, GameProfile profile, String successText, Text inputText) {
        ProfileComponent profileComponent = ProfileComponent.ofStatic(profile);
        ProfileComponent.CODEC
            .encodeStart(NbtOps.INSTANCE, profileComponent)
            .ifSuccess(
                nbtElement -> {
                    String string2 = nbtElement.toString();
                    source.sendFeedback(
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
                            return Text.translatable(successText, inputText, text2);
                        },
                        false
                    );
                }
            )
            .ifError(error -> source.sendError(Text.translatable("commands.profile_fetch.failed_to_serialize", error.message())));
    }

    private static int executeName(ServerCommandSource source, String name) {
        MinecraftServer minecraftServer = source.getServer();
        GameProfileResolver gameProfileResolver = minecraftServer.getApiServices().profileResolver();
        Util.getDownloadWorkerExecutor()
            .execute(
                () -> {
                    Text text = Text.literal(name);
                    Optional<GameProfile> optional = gameProfileResolver.getProfileByName(name);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            profile -> method_73264(source, profile, "commands.profile_fetch.name.success", text),
                            () -> source.sendError(Text.translatable("commands.profile_fetch.name.failure", text))
                        )
                    );
                }
            );
        return 1;
    }

    private static int executeId(ServerCommandSource source, UUID id) {
        MinecraftServer minecraftServer = source.getServer();
        GameProfileResolver gameProfileResolver = minecraftServer.getApiServices().profileResolver();
        Util.getDownloadWorkerExecutor()
            .execute(
                () -> {
                    Text text = Text.of(id);
                    Optional<GameProfile> optional = gameProfileResolver.getProfileById(id);
                    minecraftServer.execute(
                        () -> optional.ifPresentOrElse(
                            profile -> method_73264(source, profile, "commands.profile_fetch.id.success", text),
                            () -> source.sendError(Text.translatable("commands.profile_fetch.id.failure", text))
                        )
                    );
                }
            );
        return 1;
    }
}


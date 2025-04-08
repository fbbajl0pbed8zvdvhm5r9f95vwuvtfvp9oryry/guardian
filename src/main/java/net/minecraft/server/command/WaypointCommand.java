package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.ColorArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.HexColorArgumentType;
import net.minecraft.command.argument.WaypointArgument;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.waypoint.ServerWaypoint;
import net.minecraft.world.waypoint.Waypoint;

public class WaypointCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess) {
        dispatcher.register(
            CommandManager.literal("waypoint")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("list").executes(context -> executeList(context.getSource())))
                .then(
                    CommandManager.literal("modify")
                        .then(
                            CommandManager.argument("waypoint", EntityArgumentType.entity())
                                .then(
                                    CommandManager.literal("color")
                                        .then(
                                            CommandManager.argument("color", ColorArgumentType.color())
                                                .executes(
                                                    context -> executeColor(
                                                        context.getSource(),
                                                        WaypointArgument.getWaypoint(context, "waypoint"),
                                                        ColorArgumentType.getColor(context, "color")
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hex")
                                                .then(
                                                    CommandManager.argument("color", HexColorArgumentType.hexColor())
                                                        .executes(
                                                            context -> executeColor(
                                                                context.getSource(),
                                                                WaypointArgument.getWaypoint(context, "waypoint"),
                                                                HexColorArgumentType.getArgbColor(context, "color")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("reset")
                                                .executes(context -> executeReset(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint")))
                                        )
                                )
                                .then(
                                    CommandManager.literal("fade")
                                        .then(
                                            CommandManager.literal("reset")
                                                .executes(
                                                    context -> executeFadeReset(
                                                        context.getSource(),
                                                        WaypointArgument.getWaypoint(context, "waypoint"),
                                                        Waypoint.Config.AlphaFade.DEFAULT
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.argument("fade_start", IntegerArgumentType.integer(0, 60000000))
                                                .then(
                                                    CommandManager.argument("alpha_start", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                        .then(
                                                            CommandManager.argument("fade_end", IntegerArgumentType.integer(0, 60000000))
                                                                .then(
                                                                    CommandManager.argument("alpha_end", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                                        .executes(
                                                                            context -> executeFadeReset(
                                                                                context.getSource(),
                                                                                WaypointArgument.getWaypoint(context, "waypoint"),
                                                                                new Waypoint.Config.AlphaFade(
                                                                                    IntegerArgumentType.getInteger(context, "fade_start"),
                                                                                    IntegerArgumentType.getInteger(context, "fade_end"),
                                                                                    FloatArgumentType.getFloat(context, "alpha_start"),
                                                                                    FloatArgumentType.getFloat(context, "alpha_end")
                                                                                )
                                                                            )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int executeFadeReset(ServerCommandSource source, ServerWaypoint waypoint, Waypoint.Config.AlphaFade fade) {
        updateWaypointConfig(source, waypoint, config -> config.alphaFade = fade);
        source.sendFeedback(() -> Text.translatable("commands.waypoint.modify.fade"), false);
        return 0;
    }

    private static int executeColor(ServerCommandSource source, ServerWaypoint waypoint, Formatting color) {
        updateWaypointConfig(source, waypoint, config -> config.color = Optional.of(color.getColorValue()));
        source.sendFeedback(() -> Text.translatable("commands.waypoint.modify.color", Text.literal(color.getName()).formatted(color)), false);
        return 0;
    }

    private static int executeColor(ServerCommandSource source, ServerWaypoint waypoint, Integer color) {
        updateWaypointConfig(source, waypoint, config -> config.color = Optional.of(color));
        source.sendFeedback(
            () -> Text.translatable("commands.waypoint.modify.color", Text.literal(String.format("%06X", ColorHelper.withAlpha(0, color))).withColor(color)),
            false
        );
        return 0;
    }

    private static int executeReset(ServerCommandSource source, ServerWaypoint waypoint) {
        updateWaypointConfig(source, waypoint, config -> config.color = Optional.empty());
        source.sendFeedback(() -> Text.translatable("commands.waypoint.modify.color.reset"), false);
        return 0;
    }

    private static int executeList(ServerCommandSource source) {
        ServerWorld serverWorld = source.getWorld();
        Set<ServerWaypoint> set = serverWorld.getWaypointHandler().getWaypoints();
        String string = serverWorld.getRegistryKey().getValue().toString();
        if (set.isEmpty()) {
            source.sendFeedback(() -> Text.translatable("commands.waypoint.list.empty", string), false);
            return 0;
        } else {
            Text text = Texts.join(
                set.stream()
                    .map(
                        waypoint -> {
                            if (waypoint instanceof LivingEntity livingEntity) {
                                BlockPos blockPos = livingEntity.getBlockPos();
                                return livingEntity.getStyledDisplayName()
                                    .copy()
                                    .styled(
                                        style -> style.withClickEvent(
                                                new ClickEvent.SuggestCommand(
                                                    "/execute in " + string + " run tp @s " + blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ()
                                                )
                                            )
                                            .withHoverEvent(new HoverEvent.ShowText(Text.translatable("chat.coordinates.tooltip")))
                                            .withColor(waypoint.getWaypointConfig().color.orElse(-1))
                                    );
                            } else {
                                return Text.literal(waypoint.toString());
                            }
                        }
                    )
                    .toList(),
                Function.identity()
            );
            source.sendFeedback(() -> Text.translatable("commands.waypoint.list.success", set.size(), string, text), false);
            return set.size();
        }
    }

    private static void updateWaypointConfig(ServerCommandSource source, ServerWaypoint waypoint, Consumer<Waypoint.Config> configConsumer) {
        ServerWorld serverWorld = source.getWorld();
        serverWorld.getWaypointHandler().onUntrack(waypoint);
        configConsumer.accept(waypoint.getWaypointConfig());
        serverWorld.getWaypointHandler().onTrack(waypoint);
    }
}


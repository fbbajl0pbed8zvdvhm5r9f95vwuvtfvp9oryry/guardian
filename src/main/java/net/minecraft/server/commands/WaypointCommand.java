package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ColorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.WaypointArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointTransmitter;

public class WaypointCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
            Commands.literal("waypoint")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(Commands.literal("list").executes(commandContext -> listWaypoints(commandContext.getSource())))
                .then(
                    Commands.literal("modify")
                        .then(
                            Commands.argument("waypoint", EntityArgument.entity())
                                .then(
                                    Commands.literal("color")
                                        .then(
                                            Commands.argument("color", ColorArgument.color())
                                                .executes(
                                                    commandContext -> setWaypointColor(
                                                        commandContext.getSource(),
                                                        WaypointArgument.getWaypoint(commandContext, "waypoint"),
                                                        ColorArgument.getColor(commandContext, "color")
                                                    )
                                                )
                                        )
                                        .then(
                                            Commands.literal("hex")
                                                .then(
                                                    Commands.argument("color", HexColorArgument.hexColor())
                                                        .executes(
                                                            commandContext -> setWaypointColor(
                                                                commandContext.getSource(),
                                                                WaypointArgument.getWaypoint(commandContext, "waypoint"),
                                                                HexColorArgument.getHexColor(commandContext, "color")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(
                                            Commands.literal("reset")
                                                .executes(
                                                    commandContext -> resetWaypointColor(
                                                        commandContext.getSource(), WaypointArgument.getWaypoint(commandContext, "waypoint")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("fade")
                                        .then(
                                            Commands.literal("reset")
                                                .executes(
                                                    commandContext -> setWaypointAlphaFade(
                                                        commandContext.getSource(),
                                                        WaypointArgument.getWaypoint(commandContext, "waypoint"),
                                                        Waypoint.Icon.Fade.DEFAULT
                                                    )
                                                )
                                        )
                                        .then(
                                            Commands.argument("fade_start", IntegerArgumentType.integer(0, 60000000))
                                                .then(
                                                    Commands.argument("alpha_start", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                        .then(
                                                            Commands.argument("fade_end", IntegerArgumentType.integer(0, 60000000))
                                                                .then(
                                                                    Commands.argument("alpha_end", FloatArgumentType.floatArg(0.0F, 1.0F))
                                                                        .executes(
                                                                            commandContext -> setWaypointAlphaFade(
                                                                                commandContext.getSource(),
                                                                                WaypointArgument.getWaypoint(commandContext, "waypoint"),
                                                                                new Waypoint.Icon.Fade(
                                                                                    IntegerArgumentType.getInteger(commandContext, "fade_start"),
                                                                                    IntegerArgumentType.getInteger(commandContext, "fade_end"),
                                                                                    FloatArgumentType.getFloat(commandContext, "alpha_start"),
                                                                                    FloatArgumentType.getFloat(commandContext, "alpha_end")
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

    private static int setWaypointAlphaFade(CommandSourceStack commandSourceStack, WaypointTransmitter waypointTransmitter, Waypoint.Icon.Fade fade) {
        mutateIcon(commandSourceStack, waypointTransmitter, icon -> icon.alphaFade = fade);
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.waypoint.modify.fade"), false);
        return 0;
    }

    private static int setWaypointColor(CommandSourceStack commandSourceStack, WaypointTransmitter waypointTransmitter, ChatFormatting chatFormatting) {
        mutateIcon(commandSourceStack, waypointTransmitter, icon -> icon.color = Optional.of(chatFormatting.getColor()));
        commandSourceStack.sendSuccess(
            () -> Component.translatable("commands.waypoint.modify.color", Component.literal(chatFormatting.getName()).withStyle(chatFormatting)), false
        );
        return 0;
    }

    private static int setWaypointColor(CommandSourceStack commandSourceStack, WaypointTransmitter waypointTransmitter, Integer integer) {
        mutateIcon(commandSourceStack, waypointTransmitter, icon -> icon.color = Optional.of(integer));
        commandSourceStack.sendSuccess(
            () -> Component.translatable("commands.waypoint.modify.color", Component.literal(String.format("%06X", ARGB.color(0, integer))).withColor(integer)),
            false
        );
        return 0;
    }

    private static int resetWaypointColor(CommandSourceStack commandSourceStack, WaypointTransmitter waypointTransmitter) {
        mutateIcon(commandSourceStack, waypointTransmitter, icon -> icon.color = Optional.empty());
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.waypoint.modify.color.reset"), false);
        return 0;
    }

    private static int listWaypoints(CommandSourceStack commandSourceStack) {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        Set<WaypointTransmitter> set = serverLevel.getWaypointManager().transmitters();
        String string = serverLevel.dimension().location().toString();
        if (set.isEmpty()) {
            commandSourceStack.sendSuccess(() -> Component.translatable("commands.waypoint.list.empty", string), false);
            return 0;
        } else {
            Component component = ComponentUtils.formatList(
                set.stream()
                    .map(
                        waypointTransmitter -> {
                            if (waypointTransmitter instanceof LivingEntity livingEntity) {
                                BlockPos blockPos = livingEntity.blockPosition();
                                return livingEntity.getFeedbackDisplayName()
                                    .copy()
                                    .withStyle(
                                        style -> style.withClickEvent(
                                                new ClickEvent.SuggestCommand(
                                                    "/execute in " + string + " run tp @s " + blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ()
                                                )
                                            )
                                            .withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip")))
                                            .withColor(waypointTransmitter.waypointIcon().color.orElse(-1))
                                    );
                            } else {
                                return Component.literal(waypointTransmitter.toString());
                            }
                        }
                    )
                    .toList(),
                Function.identity()
            );
            commandSourceStack.sendSuccess(() -> Component.translatable("commands.waypoint.list.success", set.size(), string, component), false);
            return set.size();
        }
    }

    private static void mutateIcon(CommandSourceStack commandSourceStack, WaypointTransmitter waypointTransmitter, Consumer<Waypoint.Icon> consumer) {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        serverLevel.getWaypointManager().untrackWaypoint(waypointTransmitter);
        consumer.accept(waypointTransmitter.waypointIcon());
        serverLevel.getWaypointManager().trackWaypoint(waypointTransmitter);
    }
}


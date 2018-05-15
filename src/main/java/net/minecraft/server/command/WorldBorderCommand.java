package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import net.minecraft.command.argument.Vec2fArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.border.WorldBorder;

public class WorldBorderCommand {
    private static final SimpleCommandExceptionType CENTER_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.center.failed", "Nothing changed, the world border is already centered there"
    );
    private static final SimpleCommandExceptionType SIZE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.set.failed.nochange", "Nothing changed, the world border is already that size"
    );
    private static final SimpleCommandExceptionType SIZE_TOO_SMALL_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.set.failed.small.", "World border cannot be smaller than 1 blocks wide"
    );
    private static final SimpleCommandExceptionType SIZE_TOO_LARGE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.set.failed.big.", "World border cannot be bigger than 60,000,000 blocks wide"
    );
    private static final SimpleCommandExceptionType WARNING_TIME_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.warning.time.failed", "Nothing changed, the world border warning is already that amount of time"
    );
    private static final SimpleCommandExceptionType WARNING_DISTANCE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.warning.distance.failed", "Nothing changed, the world border warning is already that distance"
    );
    private static final SimpleCommandExceptionType SAFE_ZONE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.damage.buffer.failed", "Nothing changed, the world border damage buffer is already that distance"
    );
    private static final SimpleCommandExceptionType DAMAGE_AMOUNT_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.worldborder.damage.amount.failed", "Nothing changed, the world border damage is already that amount"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("worldborder")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("add")
                        .then(
                            CommandManager.argument("distance", IntegerArgumentType.integer(-60000000, 60000000))
                                .executes(
                                    commandContext -> setSize(
                                        commandContext.getSource(),
                                        commandContext.getSource().getWorld().getWorldBorder().getLerpSize()
                                            + IntegerArgumentType.getInteger(commandContext, "distance"),
                                        0L
                                    )
                                )
                                .then(
                                    CommandManager.argument("time", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> setSize(
                                                commandContext.getSource(),
                                                commandContext.getSource().getWorld().getWorldBorder().getLerpSize()
                                                    + IntegerArgumentType.getInteger(commandContext, "distance"),
                                                commandContext.getSource().getWorld().getWorldBorder().getLerpTime()
                                                    + IntegerArgumentType.getInteger(commandContext, "time") * 1000L
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("set")
                        .then(
                            CommandManager.argument("distance", IntegerArgumentType.integer(-60000000, 60000000))
                                .executes(commandContext -> setSize(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "distance"), 0L))
                                .then(
                                    CommandManager.argument("time", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> setSize(
                                                commandContext.getSource(),
                                                IntegerArgumentType.getInteger(commandContext, "distance"),
                                                IntegerArgumentType.getInteger(commandContext, "time") * 1000L
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("center")
                        .then(
                            CommandManager.argument("pos", Vec2fArgument.vec2f())
                                .executes(commandContext -> setCenter(commandContext.getSource(), Vec2fArgument.getVec2f(commandContext, "pos")))
                        )
                )
                .then(
                    CommandManager.literal("damage")
                        .then(
                            CommandManager.literal("amount")
                                .then(
                                    CommandManager.argument("damagePerBlock", FloatArgumentType.floatArg(0.0F))
                                        .executes(
                                            commandContext -> setDamage(
                                                commandContext.getSource(), FloatArgumentType.getFloat(commandContext, "damagePerBlock")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("buffer")
                                .then(
                                    CommandManager.argument("distance", FloatArgumentType.floatArg(0.0F))
                                        .executes(
                                            commandContext -> setSafeZone(commandContext.getSource(), FloatArgumentType.getFloat(commandContext, "distance"))
                                        )
                                )
                        )
                )
                .then(CommandManager.literal("get").executes(commandContext -> querySize(commandContext.getSource())))
                .then(
                    CommandManager.literal("warning")
                        .then(
                            CommandManager.literal("distance")
                                .then(
                                    CommandManager.argument("distance", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> setWarningDistance(
                                                commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "distance")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("time")
                                .then(
                                    CommandManager.argument("time", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> setWarningTime(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "time"))
                                        )
                                )
                        )
                )
        );
    }

    private static int setSafeZone(CommandSourceStack commandSourceStack, float f) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        if (worldBorder.getSafeZone() == f) {
            throw SAFE_ZONE_UNCHANGED_EXCEPTION.create();
        }

        worldBorder.setSafeZone(f);
        commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.damage.buffer.success", String.format(Locale.ROOT, "%.2f", f)), true);
        return (int)f;
    }

    private static int setDamage(CommandSourceStack commandSourceStack, float f) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        if (worldBorder.getDamagePerBlock() == f) {
            throw DAMAGE_AMOUNT_UNCHANGED_EXCEPTION.create();
        }

        worldBorder.setDamagePerBlock(f);
        commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.damage.amount.success", String.format(Locale.ROOT, "%.2f", f)), true);
        return (int)f;
    }

    private static int setWarningTime(CommandSourceStack commandSourceStack, int i) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        if (worldBorder.getWarningTime() == i) {
            throw WARNING_TIME_UNCHANGED_EXCEPTION.create();
        }

        worldBorder.setWarningTime(i);
        commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.warning.time.success", i), true);
        return i;
    }

    private static int setWarningDistance(CommandSourceStack commandSourceStack, int i) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        if (worldBorder.getWarningDistance() == i) {
            throw WARNING_DISTANCE_UNCHANGED_EXCEPTION.create();
        }

        worldBorder.setWarningDistance(i);
        commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.warning.distance.success", i), true);
        return i;
    }

    private static int querySize(CommandSourceStack commandSourceStack) {
        double d = commandSourceStack.getWorld().getWorldBorder().getLerpSize();
        commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.get", String.format(Locale.ROOT, "%.0f", d)), false);
        return MathHelper.floor(d + 0.5);
    }

    private static int setCenter(CommandSourceStack commandSourceStack, Vec2f vec2f) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        if (worldBorder.getCenterX() == vec2f.x && worldBorder.getCenterZ() == vec2f.y) {
            throw CENTER_UNCHANGED_EXCEPTION.create();
        }

        worldBorder.setCenter(vec2f.x, vec2f.y);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.worldborder.center.success", String.format(Locale.ROOT, "%.2f", vec2f.x), String.format("%.2f", vec2f.y)), true
        );
        return 0;
    }

    private static int setSize(CommandSourceStack commandSourceStack, double d, long l) throws CommandSyntaxException {
        WorldBorder worldBorder = commandSourceStack.getWorld().getWorldBorder();
        double e = worldBorder.getLerpSize();
        if (e == d) {
            throw SIZE_UNCHANGED_EXCEPTION.create();
        }

        if (d < 1.0) {
            throw SIZE_TOO_SMALL_EXCEPTION.create();
        }

        if (d > 6.0E7) {
            throw SIZE_TOO_LARGE_EXCEPTION.create();
        }

        if (l > 0L) {
            worldBorder.setSize(e, d, l);
            if (d > e) {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.worldborder.set.grow", String.format(Locale.ROOT, "%.1f", d), Long.toString(l / 1000L)), true
                );
            } else {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.worldborder.set.shrink", String.format(Locale.ROOT, "%.1f", d), Long.toString(l / 1000L)), true
                );
            }
        } else {
            worldBorder.setSize(d);
            commandSourceStack.sendSuccess(new TranslatableText("commands.worldborder.set.immediate", String.format(Locale.ROOT, "%.1f", d)), true);
        }

        return (int)(d - e);
    }
}


package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.ProfileResults;
import org.slf4j.Logger;

public class DebugCommand {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(
        Component.translatable("commands.debug.alreadyRunning")
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("debug")
                .requires(source -> source.hasPermission(3))
                .then(Commands.literal("start").executes(context -> start(context.getSource())))
                .then(Commands.literal("stop").executes(context -> stop(context.getSource())))
                .then(
                    Commands.literal("function")
                        .requires(source -> source.hasPermission(3))
                        .then(
                            Commands.argument("name", FunctionArgument.functions())
                                .suggests(FunctionCommand.SUGGEST_FUNCTION)
                                .executes(context -> traceFunction(context.getSource(), FunctionArgument.getFunctions(context, "name")))
                        )
                )
        );
    }

    private static int start(CommandSourceStack source) throws CommandSyntaxException {
        MinecraftServer minecraftServer = source.getServer();
        if (minecraftServer.isTimeProfilerRunning()) {
            throw ERROR_ALREADY_RUNNING.create();
        }

        minecraftServer.startTimeProfiler();
        source.sendSuccess(() -> Component.translatable("commands.debug.started"), true);
        return 0;
    }

    private static int stop(CommandSourceStack source) throws CommandSyntaxException {
        MinecraftServer minecraftServer = source.getServer();
        if (!minecraftServer.isTimeProfilerRunning()) {
            throw ERROR_NOT_RUNNING.create();
        }

        ProfileResults profileResults = minecraftServer.stopTimeProfiler();
        double d = (double)profileResults.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
        double e = profileResults.getTickDuration() / d;
        source.sendSuccess(
            () -> Component.translatable(
                "commands.debug.stopped", String.format(Locale.ROOT, "%.2f", d), profileResults.getTickDuration(), String.format(Locale.ROOT, "%.2f", e)
            ),
            true
        );
        return (int)e;
    }

    private static int traceFunction(CommandSourceStack source, Collection<CommandFunction> functions) {
        int i = 0;
        MinecraftServer minecraftServer = source.getServer();
        String string = "debug-trace-" + Util.getFilenameFormattedDateTime() + ".txt";

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);

            try (Writer writer = Files.newBufferedWriter(path.resolve(string), StandardCharsets.UTF_8)) {
                PrintWriter printWriter = new PrintWriter(writer);

                for (CommandFunction commandFunction : functions) {
                    printWriter.println(commandFunction.getId());
                    DebugCommand.Tracer tracer = new DebugCommand.Tracer(printWriter);

                    try {
                        i += source.getServer().getFunctions().execute(commandFunction, source.withSource(tracer).withMaximumPermission(2), tracer, null);
                    } catch (FunctionInstantiationException functionInstantiationException) {
                        source.sendFailure(functionInstantiationException.messageComponent());
                    }
                }
            }
        } catch (UncheckedIOException | IOException exception) {
            LOGGER.warn("Tracing failed", exception);
            source.sendFailure(Component.translatable("commands.debug.function.traceFailed"));
        }

        int j = i;
        if (functions.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.debug.function.success.single", j, functions.iterator().next().getId(), string), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.debug.function.success.multiple", j, functions.size(), string), true);
        }

        return i;
    }

    static class Tracer implements ServerFunctionManager.TraceCallbacks, CommandSource {
        public static final int INDENT_OFFSET = 1;
        private final PrintWriter output;
        private int lastIndent;
        private boolean waitingForResult;

        Tracer(PrintWriter output) {
            this.output = output;
        }

        private void indentAndSave(int indent) {
            this.printIndent(indent);
            this.lastIndent = indent;
        }

        private void printIndent(int indent) {
            for (int i = 0; i < indent + 1; i++) {
                this.output.write("    ");
            }
        }

        private void newLine() {
            if (this.waitingForResult) {
                this.output.println();
                this.waitingForResult = false;
            }
        }

        @Override
        public void onCommand(int indent, String command) {
            this.newLine();
            this.indentAndSave(indent);
            this.output.print("[C] ");
            this.output.print(command);
            this.waitingForResult = true;
        }

        @Override
        public void onReturn(int indent, String returnValue, int command) {
            if (this.waitingForResult) {
                this.output.print(" -> ");
                this.output.println(command);
                this.waitingForResult = false;
            } else {
                this.indentAndSave(indent);
                this.output.print("[R = ");
                this.output.print(command);
                this.output.print("] ");
                this.output.println(returnValue);
            }
        }

        @Override
        public void onCall(int indent, ResourceLocation command, int size) {
            this.newLine();
            this.indentAndSave(indent);
            this.output.print("[F] ");
            this.output.print(command);
            this.output.print(" size=");
            this.output.println(size);
        }

        @Override
        public void onError(int indent, String command) {
            this.newLine();
            this.indentAndSave(indent + 1);
            this.output.print("[E] ");
            this.output.print(command);
        }

        @Override
        public void sendSystemMessage(Component component) {
            this.newLine();
            this.printIndent(this.lastIndent + 1);
            this.output.print("[M] ");
            this.output.println(component.getString());
        }

        @Override
        public boolean acceptsSuccess() {
            return true;
        }

        @Override
        public boolean acceptsFailure() {
            return true;
        }

        @Override
        public boolean shouldInformAdmins() {
            return false;
        }

        @Override
        public boolean alwaysAccepts() {
            return true;
        }
    }
}


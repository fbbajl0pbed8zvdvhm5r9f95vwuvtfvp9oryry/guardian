package net.minecraft.server.commands;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfileResults;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(new TranslatableComponent("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(new TranslatableComponent("commands.debug.alreadyRunning"));
    @Nullable
    private static final FileSystemProvider ZIP_FS_PROVIDER = (FileSystemProvider)FileSystemProvider.installedProviders().stream().filter((fileSystemProvider) -> {
        return fileSystemProvider.getScheme().equalsIgnoreCase("jar");
    }).findFirst().orElse((Object)null);

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("debug").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(3);
        })).then(Commands.literal("start").executes((commandContext) -> {
            return start((CommandSourceStack)commandContext.getSource());
        }))).then(Commands.literal("stop").executes((commandContext) -> {
            return stop((CommandSourceStack)commandContext.getSource());
        }))).then(Commands.literal("report").executes((commandContext) -> {
            return report((CommandSourceStack)commandContext.getSource());
        }))).then(Commands.literal("function").then(Commands.argument("name", FunctionArgument.functions()).suggests(FunctionCommand.SUGGEST_FUNCTION).executes((commandContext) -> {
            return traceFunction((CommandSourceStack)commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"));
        }))));
    }

    private static int start(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        if (minecraftServer.isProfiling()) {
            throw ERROR_ALREADY_RUNNING.create();
        } else {
            minecraftServer.startProfiling();
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.started", new Object[]{"Started the debug profiler. Type '/debug stop' to stop it."}), true);
            return 0;
        }
    }

    private static int stop(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        if (!minecraftServer.isProfiling()) {
            throw ERROR_NOT_RUNNING.create();
        } else {
            ProfileResults profileResults = minecraftServer.finishProfiling();
            File file = new File(minecraftServer.getFile("debug"), "profile-results-" + (new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")).format(new Date()) + ".txt");
            profileResults.saveResults(file.toPath());
            float f = (float)profileResults.getNanoDuration() / 1.0E9F;
            float g = (float)profileResults.getTickDuration() / f;
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.stopped", new Object[]{String.format(Locale.ROOT, "%.2f", f), profileResults.getTickDuration(), String.format("%.2f", g)}), true);
            return Mth.floor(g);
        }
    }

    private static int report(CommandSourceStack commandSourceStack) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        String string = "debug-report-" + (new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")).format(new Date());

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);
            Path path2;
            if (!SharedConstants.IS_RUNNING_IN_IDE && ZIP_FS_PROVIDER != null) {
                path2 = path.resolve(string + ".zip");
                FileSystem fileSystem = ZIP_FS_PROVIDER.newFileSystem(path2, ImmutableMap.of("create", "true"));
                Throwable var6 = null;

                try {
                    minecraftServer.saveDebugReport(fileSystem.getPath("/"));
                } catch (Throwable var16) {
                    var6 = var16;
                    throw var16;
                } finally {
                    if (fileSystem != null) {
                        if (var6 != null) {
                            try {
                                fileSystem.close();
                            } catch (Throwable var15) {
                                var6.addSuppressed(var15);
                            }
                        } else {
                            fileSystem.close();
                        }
                    }

                }
            } else {
                path2 = path.resolve(string);
                minecraftServer.saveDebugReport(path2);
            }

            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.reportSaved", new Object[]{string}), false);
            return 1;
        } catch (IOException var18) {
            LOGGER.error((String)"Failed to save debug dump", (Throwable)var18);
            commandSourceStack.sendFailure(new TranslatableComponent("commands.debug.reportFailed"));
            return 0;
        }
    }

    private static int traceFunction(CommandSourceStack commandSourceStack, Collection<CommandFunction> collection) {
        int i = 0;
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        String string = "debug-trace-" + (new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")).format(new Date()) + ".txt";

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);
            Writer writer = Files.newBufferedWriter(path.resolve(string), StandardCharsets.UTF_8);
            Throwable var7 = null;

            try {
                PrintWriter printWriter = new PrintWriter(writer);

                CommandFunction commandFunction;
                Tracer tracer;
                for(Iterator var9 = collection.iterator(); var9.hasNext(); i += commandSourceStack.getServer().getFunctions().execute(commandFunction, commandSourceStack.withSource(tracer).withMaximumPermission(2), tracer)) {
                    commandFunction = (CommandFunction)var9.next();
                    printWriter.println(commandFunction.getId());
                    tracer = new Tracer(printWriter);
                }
            } catch (Throwable var20) {
                var7 = var20;
                throw var20;
            } finally {
                if (writer != null) {
                    if (var7 != null) {
                        try {
                            writer.close();
                        } catch (Throwable var19) {
                            var7.addSuppressed(var19);
                        }
                    } else {
                        writer.close();
                    }
                }

            }
        } catch (IOException | UncheckedIOException var22) {
            LOGGER.warn((String)"Tracing failed", (Throwable)var22);
            commandSourceStack.sendFailure(new TranslatableComponent("commands.debug.function.traceFailed"));
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.function.success.single", new Object[]{i, ((CommandFunction)collection.iterator().next()).getId(), string}), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.function.success.multiple", new Object[]{i, collection.size(), string}), true);
        }

        return i;
    }

    static class Tracer implements CommandSource, ServerFunctionManager.TraceCallbacks {
        public static final int INDENT_OFFSET = 1;
        private final PrintWriter output;
        private int lastIndent;
        private boolean waitingForResult;

        private Tracer(PrintWriter printWriter) {
            this.output = printWriter;
        }

        private void indentAndSave(int i) {
            this.printIndent(i);
            this.lastIndent = i;
        }

        private void printIndent(int i) {
            for(int j = 0; j < i + 1; ++j) {
                this.output.write("    ");
            }

        }

        private void newLine() {
            if (this.waitingForResult) {
                this.output.println();
                this.waitingForResult = false;
            }

        }

        public void onCommand(int i, String string) {
            this.newLine();
            this.indentAndSave(i);
            this.output.print("[C] ");
            this.output.print(string);
            this.waitingForResult = true;
        }

        public void onReturn(int i, String string, int j) {
            if (this.waitingForResult) {
                this.output.print(" -> ");
                this.output.println(j);
                this.waitingForResult = false;
            } else {
                this.indentAndSave(i);
                this.output.print("[R = ");
                this.output.print(j);
                this.output.print("] ");
                this.output.println(string);
            }

        }

        public void onCall(int i, ResourceLocation resourceLocation, int j) {
            this.newLine();
            this.indentAndSave(i);
            this.output.print("[F] ");
            this.output.print(resourceLocation);
            this.output.print(" size=");
            this.output.println(j);
        }

        public void onError(int i, String string) {
            this.newLine();
            this.indentAndSave(i + 1);
            this.output.print("[E] ");
            this.output.print(string);
        }

        public void sendMessage(Component component, UUID uUID) {
            this.newLine();
            this.printIndent(this.lastIndent + 1);
            this.output.print("[M] ");
            if (uUID != Util.NIL_UUID) {
                this.output.print(uUID);
                this.output.print(": ");
            }

            this.output.println(component.getString());
        }

        public boolean acceptsSuccess() {
            return true;
        }

        public boolean acceptsFailure() {
            return true;
        }

        public boolean shouldInformAdmins() {
            return false;
        }

        public boolean alwaysAccepts() {
            return true;
        }
    }
}


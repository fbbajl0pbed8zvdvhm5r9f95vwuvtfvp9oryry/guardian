package net.minecraft.server.function;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.class_2991$class_6345;
import net.minecraft.class_2991$class_6346;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

public class CommandFunctionManager {
    private static final Text field_33542 = new TranslatableText("commands.debug.function.noRecursion");
    private static final Identifier TICK_FUNCTION = new Identifier("tick");
    private static final Identifier LOAD_FUNCTION = new Identifier("load");
    private final MinecraftServer server;
    @Nullable
    private class_2991$class_6345 field_33543;
    private final List<CommandFunction> tickFunctions = Lists.newArrayList();
    private boolean needToRunLoadFunctions;
    private FunctionLoader loader;

    public CommandFunctionManager(MinecraftServer server, FunctionLoader loader) {
        this.server = server;
        this.loader = loader;
        this.initialize(loader);
    }

    public int getMaxCommandChainLength() {
        return this.server.getGameRules().getInt(GameRules.MAX_COMMAND_CHAIN_LENGTH);
    }

    public CommandDispatcher<ServerCommandSource> getDispatcher() {
        return this.server.getCommandManager().getDispatcher();
    }

    public void tick() {
        this.executeAll(this.tickFunctions, TICK_FUNCTION);
        if (this.needToRunLoadFunctions) {
            this.needToRunLoadFunctions = false;
            Collection<CommandFunction> collection = this.loader.getTags().getTagOrEmpty(LOAD_FUNCTION).values();
            this.executeAll(collection, LOAD_FUNCTION);
        }
    }

    private void executeAll(Collection<CommandFunction> functions, Identifier label) {
        this.server.getProfiler().push(label::toString);

        for (CommandFunction commandFunction : functions) {
            this.execute(commandFunction, this.getTaggedFunctionSource());
        }

        this.server.getProfiler().pop();
    }

    public int execute(CommandFunction function, ServerCommandSource source) {
        return this.method_36341(function, source, null);
    }

    public int method_36341(CommandFunction commandFunction, ServerCommandSource serverCommandSource, @Nullable class_2991$class_6346 lvt3) {
        if (this.field_33543 != null) {
            if (lvt3 != null) {
                this.field_33543.method_36344(field_33542.getString());
                return 0;
            } else {
                class_2991$class_6345.method_36345(this.field_33543, commandFunction, serverCommandSource);
                return 0;
            }
        } else {
            try {
                this.field_33543 = new class_2991$class_6345(this, lvt3);
                return class_2991$class_6345.method_36347(this.field_33543, commandFunction, serverCommandSource);
            } finally {
                this.field_33543 = null;
            }
        }
    }

    /**
     * Called to update the loaded functions on datapack reload.
     * 
     * @param loader the new loader functions will be taken from
     */
    public void update(FunctionLoader loader) {
        this.loader = loader;
        this.initialize(loader);
    }

    private void initialize(FunctionLoader loader) {
        this.tickFunctions.clear();
        this.tickFunctions.addAll(loader.getTags().getTagOrEmpty(TICK_FUNCTION).values());
        this.needToRunLoadFunctions = true;
    }

    public ServerCommandSource getTaggedFunctionSource() {
        return this.server.getCommandSource().withLevel(2).withSilent();
    }

    public Optional<CommandFunction> getFunction(Identifier id) {
        return this.loader.get(id);
    }

    public Tag<CommandFunction> getTaggedFunctions(Identifier tag) {
        return this.loader.getOrCreateTag(tag);
    }

    public Iterable<Identifier> getAllFunctions() {
        return this.loader.getFunctions().keySet();
    }

    public Iterable<Identifier> getFunctionTags() {
        return this.loader.getTags().getTagIds();
    }

    public static class Entry {
        private final ServerCommandSource source;
        private final int field_33549;
        private final CommandFunction.Element element;

        public Entry(ServerCommandSource serverCommandSource, int i, CommandFunction.Element element) {
            this.source = serverCommandSource;
            this.field_33549 = i;
            this.element = element;
        }

        public void execute(
            CommandFunctionManager commandFunctionManager, Deque<CommandFunctionManager.Entry> deque, int i, @Nullable class_2991$class_6346 lvt4
        ) {
            try {
                this.element.execute(commandFunctionManager, this.source, deque, i, this.field_33549, lvt4);
            } catch (CommandSyntaxException commandSyntaxException) {
                if (lvt4 != null) {
                    lvt4.method_36352(this.field_33549, commandSyntaxException.getRawMessage().getString());
                }
            } catch (Exception exception) {
                if (lvt4 != null) {
                    lvt4.method_36352(this.field_33549, exception.getMessage());
                }
            }
        }

        @Override
        public String toString() {
            return this.element.toString();
        }
    }
}


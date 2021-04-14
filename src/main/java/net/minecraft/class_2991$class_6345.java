package net.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.function.CommandFunction;
import net.minecraft.server.function.CommandFunctionManager;

class class_2991$class_6345 {
    private int field_33545;
    @Nullable
    private final class_2991$class_6346 field_33546;
    private final Deque<CommandFunctionManager.Entry> field_33547;
    private final List<CommandFunctionManager.Entry> field_33548;

    private class_2991$class_6345(CommandFunctionManager var1, @Nullable class_2991$class_6346 lvt2) {
        this.field_33544 = var1;
        this.field_33547 = Queues.newArrayDeque();
        this.field_33548 = Lists.newArrayList();
        this.field_33546 = lvt2;
    }

    private void method_36343(CommandFunction commandFunction, ServerCommandSource serverCommandSource) {
        int i = this.field_33544.getMaxCommandChainLength();
        if (this.field_33547.size() + this.field_33548.size() < i) {
            this.field_33548.add(new CommandFunctionManager.Entry(serverCommandSource, this.field_33545, new CommandFunction.FunctionElement(commandFunction)));
        }
    }

    private int method_36346(CommandFunction commandFunction, ServerCommandSource serverCommandSource) {
        int i = this.field_33544.getMaxCommandChainLength();
        int j = 0;
        CommandFunction.Element[] elements = commandFunction.getElements();

        for (int k = elements.length - 1; k >= 0; k--) {
            this.field_33547.push(new CommandFunctionManager.Entry(serverCommandSource, 0, elements[k]));
        }

        while (!this.field_33547.isEmpty()) {
            try {
                CommandFunctionManager.Entry entry = this.field_33547.removeFirst();
                CommandFunctionManager.method_36342(this.field_33544).getProfiler().push(entry::toString);
                this.field_33545 = CommandFunctionManager.Entry.method_36348(entry);
                entry.execute(this.field_33544, this.field_33547, i, this.field_33546);
                if (!this.field_33548.isEmpty()) {
                    Lists.reverse(this.field_33548).forEach(this.field_33547::addFirst);
                    this.field_33548.clear();
                }
            } finally {
                CommandFunctionManager.method_36342(this.field_33544).getProfiler().pop();
            }

            if (++j >= i) {
                return j;
            }
        }

        return j;
    }

    public void method_36344(String string) {
        if (this.field_33546 != null) {
            this.field_33546.method_36352(this.field_33545, string);
        }
    }
}


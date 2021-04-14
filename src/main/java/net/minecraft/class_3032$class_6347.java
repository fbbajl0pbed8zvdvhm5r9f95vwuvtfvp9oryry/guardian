package net.minecraft;

import java.io.PrintWriter;
import java.util.UUID;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

class class_3032$class_6347 implements CommandOutput, class_2991$class_6346 {
    public static final int field_33550 = 1;
    private final PrintWriter field_33551;
    private int field_33552;
    private boolean field_33553;

    private class_3032$class_6347(PrintWriter printWriter) {
        this.field_33551 = printWriter;
    }

    private void method_36355(int i) {
        this.method_36356(i);
        this.field_33552 = i;
    }

    private void method_36356(int i) {
        for (int j = 0; j < i + 1; j++) {
            this.field_33551.write("    ");
        }
    }

    private void method_36357() {
        if (this.field_33553) {
            this.field_33551.println();
            this.field_33553 = false;
        }
    }

    @Override
    public void method_36349(int i, String string) {
        this.method_36357();
        this.method_36355(i);
        this.field_33551.print("[C] ");
        this.field_33551.print(string);
        this.field_33553 = true;
    }

    @Override
    public void method_36350(int i, String string, int j) {
        if (this.field_33553) {
            this.field_33551.print(" -> ");
            this.field_33551.println(j);
            this.field_33553 = false;
        } else {
            this.method_36355(i);
            this.field_33551.print("[R = ");
            this.field_33551.print(j);
            this.field_33551.print("] ");
            this.field_33551.println(string);
        }
    }

    @Override
    public void method_36351(int i, Identifier identifier, int j) {
        this.method_36357();
        this.method_36355(i);
        this.field_33551.print("[F] ");
        this.field_33551.print(identifier);
        this.field_33551.print(" size=");
        this.field_33551.println(j);
    }

    @Override
    public void method_36352(int i, String string) {
        this.method_36357();
        this.method_36355(i + 1);
        this.field_33551.print("[E] ");
        this.field_33551.print(string);
    }

    @Override
    public void sendSystemMessage(Text message, UUID sender) {
        this.method_36357();
        this.method_36356(this.field_33552 + 1);
        this.field_33551.print("[M] ");
        if (sender != Util.NIL_UUID) {
            this.field_33551.print(sender);
            this.field_33551.print(": ");
        }

        this.field_33551.println(message.getString());
    }

    @Override
    public boolean shouldReceiveFeedback() {
        return true;
    }

    @Override
    public boolean shouldTrackOutput() {
        return true;
    }

    @Override
    public boolean shouldBroadcastConsoleToOps() {
        return false;
    }

    @Override
    public boolean method_36320() {
        return true;
    }
}


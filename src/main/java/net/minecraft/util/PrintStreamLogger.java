package net.minecraft.util;

import java.io.OutputStream;
import java.io.PrintStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PrintStreamLogger extends PrintStream {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String name;

    public PrintStreamLogger(String var1, OutputStream var2) {
        super(var2);
        this.name = var1;
    }

    @Override
    public void println(String var1) {
        this.log(var1);
    }

    @Override
    public void println(Object var1) {
        this.log(String.valueOf(var1));
    }

    private void log(String var1) {
        StackTraceElement[] var2 = Thread.currentThread().getStackTrace();
        StackTraceElement var3 = var2[Math.min(3, var2.length)];
        LOGGER.info("[{}]@.({}:{}): {}", this.name, var3.getFileName(), var3.getLineNumber(), var1);
    }
}


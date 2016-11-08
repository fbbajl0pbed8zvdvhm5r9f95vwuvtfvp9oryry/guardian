package net.minecraft.util;

import java.io.OutputStream;
import java.io.PrintStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PrintStreamLogger extends PrintStream {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final String name;

    public PrintStreamLogger(String string, OutputStream outputStream) {
        super(outputStream);
        this.name = string;
    }

    @Override
    public void println(String string) {
        this.log(string);
    }

    @Override
    public void println(Object object) {
        this.log(String.valueOf(object));
    }

    protected void log(String string) {
        LOGGER.info("[{}]: {}", this.name, string);
    }
}


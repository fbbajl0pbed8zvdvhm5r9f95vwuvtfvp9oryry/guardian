package net.minecraft.data;

import java.io.IOException;

public interface DataProvider {
    void run() throws IOException;

    String getName();
}


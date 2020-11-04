package net.minecraft;

import java.nio.file.Path;

class class_2463$class_5621 extends RuntimeException {
    public class_2463$class_5621(Path path, Throwable throwable) {
        super(path.toAbsolutePath().toString(), throwable);
    }
}


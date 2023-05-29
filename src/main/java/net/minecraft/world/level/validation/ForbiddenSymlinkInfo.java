package net.minecraft.world.level.validation;

import java.nio.file.Path;

public record ForbiddenSymlinkInfo(Path link, Path target) {
    public ForbiddenSymlinkInfo(Path path, Path path2) {
        this.link = path;
        this.target = path2;
    }

    public Path link() {
        return this.link;
    }

    public Path target() {
        return this.target;
    }
}


package net.minecraft.world.level.validation;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class DirectoryValidator {
    private final PathAllowList symlinkTargetAllowList;

    public DirectoryValidator(PathAllowList symlinkTargetAllowList) {
        this.symlinkTargetAllowList = symlinkTargetAllowList;
    }

    public void validateSymlink(Path directory, List<ForbiddenSymlinkInfo> entries) throws IOException {
        Path path = Files.readSymbolicLink(directory);
        if (!this.symlinkTargetAllowList.matches(path)) {
            entries.add(new ForbiddenSymlinkInfo(directory, path));
        }
    }

    public List<ForbiddenSymlinkInfo> validateSave(Path path, boolean forceAllowSymlink) throws IOException {
        final List<ForbiddenSymlinkInfo> list = new ArrayList<>();

        BasicFileAttributes basicFileAttributes;
        try {
            basicFileAttributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        } catch (NoSuchFileException noSuchFileException) {
            return list;
        }

        if (!basicFileAttributes.isRegularFile() && !basicFileAttributes.isOther()) {
            if (basicFileAttributes.isSymbolicLink()) {
                if (!forceAllowSymlink) {
                    this.validateSymlink(path, list);
                    return list;
                }

                path = Files.readSymbolicLink(path);
            }

            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                private void validateSymlink(Path path, BasicFileAttributes attributes) throws IOException {
                    if (attributes.isSymbolicLink()) {
                        DirectoryValidator.this.validateSymlink(path, list);
                    }
                }

                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attributes) throws IOException {
                    this.validateSymlink(dir, attributes);
                    return super.preVisitDirectory(dir, attributes);
                }

                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                    this.validateSymlink(file, attributes);
                    return super.visitFile(file, attributes);
                }
            });
            return list;
        } else {
            throw new IOException("Path " + path + " is not a directory");
        }
    }
}


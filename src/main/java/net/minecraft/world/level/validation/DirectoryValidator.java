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

    public DirectoryValidator(PathAllowList pathAllowList) {
        this.symlinkTargetAllowList = pathAllowList;
    }

    public void validateSymlink(Path path, List<ForbiddenSymlinkInfo> list) throws IOException {
        Path path2 = Files.readSymbolicLink(path);
        if (!this.symlinkTargetAllowList.matches(path2)) {
            list.add(new ForbiddenSymlinkInfo(path, path2));
        }
    }

    public List<ForbiddenSymlinkInfo> validateSave(Path path, boolean bl) throws IOException {
        final List<ForbiddenSymlinkInfo> list = new ArrayList<>();

        BasicFileAttributes basicFileAttributes;
        try {
            basicFileAttributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        } catch (NoSuchFileException noSuchFileException) {
            return list;
        }

        if (!basicFileAttributes.isRegularFile() && !basicFileAttributes.isOther()) {
            if (basicFileAttributes.isSymbolicLink()) {
                if (!bl) {
                    this.validateSymlink(path, list);
                    return list;
                }

                path = Files.readSymbolicLink(path);
            }

            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                private void validateSymlink(Path path, BasicFileAttributes basicFileAttributesx) throws IOException {
                    if (basicFileAttributesx.isSymbolicLink()) {
                        DirectoryValidator.this.validateSymlink(path, list);
                    }
                }

                public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes basicFileAttributesx) throws IOException {
                    this.validateSymlink(path, basicFileAttributesx);
                    return super.preVisitDirectory(path, basicFileAttributesx);
                }

                public FileVisitResult visitFile(Path path, BasicFileAttributes basicFileAttributesx) throws IOException {
                    this.validateSymlink(path, basicFileAttributesx);
                    return super.visitFile(path, basicFileAttributesx);
                }
            });
            return list;
        } else {
            throw new IOException("Path " + path + " is not a directory");
        }
    }
}


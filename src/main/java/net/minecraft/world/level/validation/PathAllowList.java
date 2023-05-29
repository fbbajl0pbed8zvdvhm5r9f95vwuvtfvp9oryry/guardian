package net.minecraft.world.level.validation;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;

public class PathAllowList implements PathMatcher {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String COMMENT_PREFIX = "#";
    private final List<ConfigEntry> entries;
    private final Map<String, PathMatcher> compiledPaths = new ConcurrentHashMap();

    public PathAllowList(List<ConfigEntry> list) {
        this.entries = list;
    }

    public PathMatcher getForFileSystem(FileSystem fileSystem) {
        return (PathMatcher)this.compiledPaths.computeIfAbsent(fileSystem.provider().getScheme(), (string) -> {
            List list2;
            try {
                list2 = this.entries.stream().map((configEntry) -> {
                    return configEntry.compile(fileSystem);
                }).toList();
            } catch (Exception var5) {
                LOGGER.error((String)"Failed to compile file pattern list", (Throwable)var5);
                return (path) -> {
                    return false;
                };
            }

            PathMatcher var10000;
            switch (list2.size()) {
                case 0:
                    var10000 = (path) -> {
                        return false;
                    };
                    break;
                case 1:
                    var10000 = (PathMatcher)list2.get(0);
                    break;
                default:
                    var10000 = (path) -> {
                        Iterator var2 = list2.iterator();

                        PathMatcher pathMatcher;
                        do {
                            if (!var2.hasNext()) {
                                return false;
                            }

                            pathMatcher = (PathMatcher)var2.next();
                        } while(!pathMatcher.matches(path));

                        return true;
                    };
            }

            return var10000;
        });
    }

    public boolean matches(Path path) {
        return this.getForFileSystem(path.getFileSystem()).matches(path);
    }

    public static PathAllowList readPlain(BufferedReader bufferedReader) {
        return new PathAllowList(bufferedReader.lines().flatMap((string) -> {
            return PathAllowList.ConfigEntry.parse(string).stream();
        }).toList());
    }

    public static record ConfigEntry(EntryType type, String pattern) {
        public ConfigEntry(EntryType entryType, String string) {
            this.type = entryType;
            this.pattern = string;
        }

        public PathMatcher compile(FileSystem fileSystem) {
            return this.type().compile(fileSystem, this.pattern);
        }

        static Optional<ConfigEntry> parse(String string) {
            if (!string.isBlank() && !string.startsWith("#")) {
                if (!string.startsWith("[")) {
                    return Optional.of(new ConfigEntry(PathAllowList.EntryType.PREFIX, string));
                } else {
                    int i = string.indexOf(93, 1);
                    if (i == -1) {
                        throw new IllegalArgumentException("Unterminated type in line '" + string + "'");
                    } else {
                        String string2 = string.substring(1, i);
                        String string3 = string.substring(i + 1);
                        Optional var10000;
                        switch (string2) {
                            case "glob":
                            case "regex":
                                var10000 = Optional.of(new ConfigEntry(PathAllowList.EntryType.FILESYSTEM, string2 + ":" + string3));
                                break;
                            case "prefix":
                                var10000 = Optional.of(new ConfigEntry(PathAllowList.EntryType.PREFIX, string3));
                                break;
                            default:
                                throw new IllegalArgumentException("Unsupported definition type in line '" + string + "'");
                        }

                        return var10000;
                    }
                }
            } else {
                return Optional.empty();
            }
        }

        static ConfigEntry glob(String string) {
            return new ConfigEntry(PathAllowList.EntryType.FILESYSTEM, "glob:" + string);
        }

        static ConfigEntry regex(String string) {
            return new ConfigEntry(PathAllowList.EntryType.FILESYSTEM, "regex:" + string);
        }

        static ConfigEntry prefix(String string) {
            return new ConfigEntry(PathAllowList.EntryType.PREFIX, string);
        }

        public EntryType type() {
            return this.type;
        }

        public String pattern() {
            return this.pattern;
        }
    }

    @FunctionalInterface
    public interface EntryType {
        EntryType FILESYSTEM = FileSystem::getPathMatcher;
        EntryType PREFIX = (fileSystem, string) -> {
            return (path) -> {
                return path.toString().startsWith(string);
            };
        };

        PathMatcher compile(FileSystem var1, String var2);
    }
}


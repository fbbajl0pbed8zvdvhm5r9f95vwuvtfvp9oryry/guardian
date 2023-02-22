package net.minecraft;

import com.mojang.serialization.DataResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.FilenameUtils;

public class FileUtil {
    private static final Pattern COPY_COUNTER_PATTERN = Pattern.compile("(<name>.*) \\((<count>\\d*)\\)", 66);
    private static final int MAX_FILE_NAME = 255;
    private static final Pattern RESERVED_WINDOWS_FILENAMES = Pattern.compile(".*\\.|(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\..*)?", 2);
    private static final Pattern STRICT_PATH_SEGMENT_CHECK = Pattern.compile("[-._a-z0-9]+");

    public static String findAvailableName(Path path, String string, String string2) throws IOException {
        char[] var3 = SharedConstants.ILLEGAL_FILE_CHARACTERS;
        int i = var3.length;

        for(int var5 = 0; var5 < i; ++var5) {
            char c = var3[var5];
            string = string.replace(c, '_');
        }

        string = string.replaceAll("[./\"]", "_");
        if (RESERVED_WINDOWS_FILENAMES.matcher(string).matches()) {
            string = "_" + string + "_";
        }

        Matcher matcher = COPY_COUNTER_PATTERN.matcher(string);
        i = 0;
        if (matcher.matches()) {
            string = matcher.group("name");
            i = Integer.parseInt(matcher.group("count"));
        }

        if (string.length() > 255 - string2.length()) {
            string = string.substring(0, 255 - string2.length());
        }

        while(true) {
            String string3 = string;
            if (i != 0) {
                String string4 = " (" + i + ")";
                int j = 255 - string4.length();
                if (string.length() > j) {
                    string3 = string.substring(0, j);
                }

                string3 = string3 + string4;
            }

            string3 = string3 + string2;
            Path path2 = path.resolve(string3);

            try {
                Path path3 = Files.createDirectory(path2);
                Files.deleteIfExists(path3);
                return path.relativize(path3).toString();
            } catch (FileAlreadyExistsException var8) {
                ++i;
            }
        }
    }

    public static boolean isPathNormalized(Path path) {
        Path path2 = path.normalize();
        return path2.equals(path);
    }

    public static boolean isPathPortable(Path path) {
        Iterator var1 = path.iterator();

        Path path2;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            path2 = (Path)var1.next();
        } while(!RESERVED_WINDOWS_FILENAMES.matcher(path2.toString()).matches());

        return false;
    }

    public static Path createPathToResource(Path path, String string, String string2) {
        String string3 = string + string2;
        Path path2 = Paths.get(string3);
        if (path2.endsWith(string2)) {
            throw new InvalidPathException(string3, "empty resource name");
        } else {
            return path.resolve(path2);
        }
    }

    public static String getFullResourcePath(String string) {
        return FilenameUtils.getFullPath(string).replace(File.separator, "/");
    }

    public static String normalizeResourcePath(String string) {
        return FilenameUtils.normalize(string).replace(File.separator, "/");
    }

    public static DataResult<List<String>> decomposePath(String string) {
        int i = string.indexOf(47);
        if (i == -1) {
            DataResult var10000;
            switch (string) {
                case "":
                case ".":
                case "..":
                    var10000 = DataResult.error(() -> {
                        return "Invalid path '" + string + "'";
                    });
                    break;
                default:
                    var10000 = !isValidStrictPathSegment(string) ? DataResult.error(() -> {
                        return "Invalid path '" + string + "'";
                    }) : DataResult.success(List.of(string));
            }

            return var10000;
        } else {
            List<String> list = new ArrayList();
            int j = 0;
            boolean bl = false;

            while(true) {
                switch (string.substring(j, i)) {
                    case "":
                    case ".":
                    case "..":
                        return DataResult.error(() -> {
                            return "Invalid segment '" + string2 + "' in path '" + string + "'";
                        });
                }

                if (!isValidStrictPathSegment(string2)) {
                    return DataResult.error(() -> {
                        return "Invalid segment '" + string2 + "' in path '" + string + "'";
                    });
                }

                list.add(string2);
                if (bl) {
                    return DataResult.success(list);
                }

                j = i + 1;
                i = string.indexOf(47, j);
                if (i == -1) {
                    i = string.length();
                    bl = true;
                }
            }
        }
    }

    public static Path resolvePath(Path path, List<String> list) {
        int i = list.size();
        Path var10000;
        switch (i) {
            case 0:
                var10000 = path;
                break;
            case 1:
                var10000 = path.resolve((String)list.get(0));
                break;
            default:
                String[] strings = new String[i - 1];

                for(int j = 1; j < i; ++j) {
                    strings[j - 1] = (String)list.get(j);
                }

                var10000 = path.resolve(path.getFileSystem().getPath((String)list.get(0), strings));
        }

        return var10000;
    }

    public static boolean isValidStrictPathSegment(String string) {
        return STRICT_PATH_SEGMENT_CHECK.matcher(string).matches();
    }

    public static void validatePath(String... strings) {
        if (strings.length == 0) {
            throw new IllegalArgumentException("Path must have at least one element");
        } else {
            String[] var1 = strings;
            int var2 = strings.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                String string = var1[var3];
                if (string.equals("..") || string.equals(".") || !isValidStrictPathSegment(string)) {
                    throw new IllegalArgumentException("Illegal segment " + string + " in path " + Arrays.toString(strings));
                }
            }

        }
    }

    public static void createDirectoriesSafe(Path path) throws IOException {
        Files.createDirectories(Files.exists(path, new LinkOption[0]) ? path.toRealPath() : path);
    }
}


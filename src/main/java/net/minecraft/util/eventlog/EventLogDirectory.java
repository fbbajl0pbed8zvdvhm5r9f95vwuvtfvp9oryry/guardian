package net.minecraft.util.eventlog;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public class EventLogDirectory {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int COMPRESS_BUFFER_SIZE = 4096;
    private static final String COMPRESSED_EXTENSION = ".gz";
    private final Path root;
    private final String extension;

    private EventLogDirectory(Path path, String string) {
        this.root = path;
        this.extension = string;
    }

    public static EventLogDirectory open(Path path, String string) throws IOException {
        Files.createDirectories(path);
        return new EventLogDirectory(path, string);
    }

    public FileList listFiles() throws IOException {
        Stream<Path> stream = Files.list(this.root);

        FileList var2;
        try {
            var2 = new FileList(stream.filter((path) -> {
                return Files.isRegularFile(path, new LinkOption[0]);
            }).map(this::parseFile).filter(Objects::nonNull).toList());
        } catch (Throwable var5) {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable var4) {
                    var5.addSuppressed(var4);
                }
            }

            throw var5;
        }

        if (stream != null) {
            stream.close();
        }

        return var2;
    }

    @Nullable
    private File parseFile(Path path) {
        String string = path.getFileName().toString();
        int i = string.indexOf(46);
        if (i == -1) {
            return null;
        } else {
            FileId fileId = EventLogDirectory.FileId.parse(string.substring(0, i));
            if (fileId != null) {
                String string2 = string.substring(i);
                if (string2.equals(this.extension)) {
                    return new RawFile(path, fileId);
                }

                if (string2.equals(this.extension + ".gz")) {
                    return new CompressedFile(path, fileId);
                }
            }

            return null;
        }
    }

    static void tryCompress(Path path, Path path2) throws IOException {
        if (Files.exists(path2, new LinkOption[0])) {
            throw new IOException("Compressed target file already exists: " + path2);
        } else {
            FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.WRITE, StandardOpenOption.READ);

            try {
                FileLock fileLock = fileChannel.tryLock();
                if (fileLock == null) {
                    throw new IOException("Raw log file is already locked, cannot compress: " + path);
                }

                writeCompressed(fileChannel, path2);
                fileChannel.truncate(0L);
            } catch (Throwable var6) {
                if (fileChannel != null) {
                    try {
                        fileChannel.close();
                    } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                    }
                }

                throw var6;
            }

            if (fileChannel != null) {
                fileChannel.close();
            }

            Files.delete(path);
        }
    }

    private static void writeCompressed(ReadableByteChannel readableByteChannel, Path path) throws IOException {
        OutputStream outputStream = new GZIPOutputStream(Files.newOutputStream(path));

        try {
            byte[] bs = new byte[4096];
            ByteBuffer byteBuffer = ByteBuffer.wrap(bs);

            while(readableByteChannel.read(byteBuffer) >= 0) {
                byteBuffer.flip();
                outputStream.write(bs, 0, byteBuffer.limit());
                byteBuffer.clear();
            }
        } catch (Throwable var6) {
            try {
                outputStream.close();
            } catch (Throwable var5) {
                var6.addSuppressed(var5);
            }

            throw var6;
        }

        outputStream.close();
    }

    public RawFile createNewFile(LocalDate localDate) throws IOException {
        int i = 1;
        Set<FileId> set = this.listFiles().ids();

        FileId fileId;
        do {
            fileId = new FileId(localDate, i++);
        } while(set.contains(fileId));

        RawFile rawFile = new RawFile(this.root.resolve(fileId.toFileName(this.extension)), fileId);
        Files.createFile(rawFile.path());
        return rawFile;
    }

    public static class FileList implements Iterable<File> {
        private final List<File> files;

        FileList(List<File> list) {
            this.files = new ArrayList(list);
        }

        public FileList prune(LocalDate localDate, int i) {
            this.files.removeIf((file) -> {
                FileId fileId = file.id();
                LocalDate localDate2 = fileId.date().plusDays((long)i);
                if (!localDate.isBefore(localDate2)) {
                    try {
                        Files.delete(file.path());
                        return true;
                    } catch (IOException var6) {
                        EventLogDirectory.LOGGER.warn((String)"Failed to delete expired event log file: {}", (Object)file.path(), (Object)var6);
                    }
                }

                return false;
            });
            return this;
        }

        public FileList compressAll() {
            ListIterator<File> listIterator = this.files.listIterator();

            while(listIterator.hasNext()) {
                File file = (File)listIterator.next();

                try {
                    listIterator.set(file.compress());
                } catch (IOException var4) {
                    EventLogDirectory.LOGGER.warn((String)"Failed to compress event log file: {}", (Object)file.path(), (Object)var4);
                }
            }

            return this;
        }

        public Iterator<File> iterator() {
            return this.files.iterator();
        }

        public Stream<File> stream() {
            return this.files.stream();
        }

        public Set<FileId> ids() {
            return (Set)this.files.stream().map(File::id).collect(Collectors.toSet());
        }
    }

    public static record FileId(LocalDate date, int index) {
        private static final DateTimeFormatter DATE_FORMATTER;

        public FileId(LocalDate localDate, int i) {
            this.date = localDate;
            this.index = i;
        }

        @Nullable
        public static FileId parse(String string) {
            int i = string.indexOf("-");
            if (i == -1) {
                return null;
            } else {
                String string2 = string.substring(0, i);
                String string3 = string.substring(i + 1);

                try {
                    return new FileId(LocalDate.parse(string2, DATE_FORMATTER), Integer.parseInt(string3));
                } catch (DateTimeParseException | NumberFormatException var5) {
                    return null;
                }
            }
        }

        public String toString() {
            String var10000 = DATE_FORMATTER.format(this.date);
            return var10000 + "-" + this.index;
        }

        public String toFileName(String string) {
            return "" + this + string;
        }

        public LocalDate date() {
            return this.date;
        }

        public int index() {
            return this.index;
        }

        static {
            DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
        }
    }

    public static record RawFile(Path path, FileId id) implements File {
        public RawFile(Path path, FileId fileId) {
            this.path = path;
            this.id = fileId;
        }

        public FileChannel openChannel() throws IOException {
            return FileChannel.open(this.path, StandardOpenOption.WRITE, StandardOpenOption.READ);
        }

        @Nullable
        public Reader openReader() throws IOException {
            return Files.exists(this.path, new LinkOption[0]) ? Files.newBufferedReader(this.path) : null;
        }

        public CompressedFile compress() throws IOException {
            Path path = this.path.resolveSibling(this.path.getFileName().toString() + ".gz");
            EventLogDirectory.tryCompress(this.path, path);
            return new CompressedFile(path, this.id);
        }

        public Path path() {
            return this.path;
        }

        public FileId id() {
            return this.id;
        }
    }

    public static record CompressedFile(Path path, FileId id) implements File {
        public CompressedFile(Path path, FileId fileId) {
            this.path = path;
            this.id = fileId;
        }

        @Nullable
        public Reader openReader() throws IOException {
            return !Files.exists(this.path, new LinkOption[0]) ? null : new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(this.path))));
        }

        public CompressedFile compress() {
            return this;
        }

        public Path path() {
            return this.path;
        }

        public FileId id() {
            return this.id;
        }
    }

    public interface File {
        Path path();

        FileId id();

        @Nullable
        Reader openReader() throws IOException;

        CompressedFile compress() throws IOException;
    }
}


package net.minecraft.server;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementNode;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.Advancements;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeHierarchyAdapter(
            Advancement.Builder.class,
            new JsonDeserializer<Advancement.Builder>() {
                public Advancement.Builder deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                    JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "advancement");
                    return Advancement.Builder.fromJson(jsonObject, jsonDeserializationContext);
                }
            }
        )
        .registerTypeAdapter(AdvancementRewards.class, new AdvancementRewards.Deserializer())
        .registerTypeHierarchyAdapter(Text.class, new Text.Serializer())
        .registerTypeHierarchyAdapter(Style.class, new Style.Serializer())
        .registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory())
        .create();
    private static final Advancements ADVANCEMENTS = new Advancements();
    private final File dir;
    private boolean error;

    public AdvancementManager(@Nullable File file) {
        this.dir = file;
        this.reload();
    }

    public void reload() {
        this.error = false;
        ADVANCEMENTS.clear();
        Map<Identifier, Advancement.Builder> map = this.loadCustom();
        this.loadBuiltIn(map);
        ADVANCEMENTS.add(map);

        for (Advancement advancement : ADVANCEMENTS.getRoots()) {
            if (advancement.getInfo() != null) {
                AdvancementNode.run(advancement);
            }
        }
    }

    public boolean hasError() {
        return this.error;
    }

    private Map<Identifier, Advancement.Builder> loadCustom() {
        if (this.dir == null) {
            return Maps.newHashMap();
        }

        Map<Identifier, Advancement.Builder> map = Maps.newHashMap();
        this.dir.mkdirs();

        for (File file : FileUtils.listFiles(this.dir, new String[]{"json"}, true)) {
            String string = FilenameUtils.removeExtension(this.dir.toURI().relativize(file.toURI()).toString());
            String[] strings = string.split("/", 2);
            if (strings.length == 2) {
                Identifier identifier = new Identifier(strings[0], strings[1]);

                try {
                    Advancement.Builder builder = JsonUtils.fromJson(GSON, FileUtils.readFileToString(file, StandardCharsets.UTF_8), Advancement.Builder.class);
                    if (builder == null) {
                        LOGGER.error("Couldn't load custom advancement " + identifier + " from " + file + " as it's empty or null");
                    } else {
                        map.put(identifier, builder);
                    }
                } catch (JsonParseException | IllegalArgumentException runtimeException) {
                    LOGGER.error("Parsing error loading custom advancement " + identifier, runtimeException);
                    this.error = true;
                } catch (IOException iOException) {
                    LOGGER.error("Couldn't read custom advancement " + identifier + " from " + file, iOException);
                    this.error = true;
                }
            }
        }

        return map;
    }

    private void loadBuiltIn(Map<Identifier, Advancement.Builder> map) {
        FileSystem fileSystem = null;

        try {
            URL uRL = AdvancementManager.class.getResource("/assets/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot");
                this.error = true;
            } else {
                URI uRI = uRL.toURI();
                Path path;
                if ("file".equals(uRI.getScheme())) {
                    path = Paths.get(CraftingManager.class.getResource("/assets/minecraft/advancements").toURI());
                } else {
                    if (!"jar".equals(uRI.getScheme())) {
                        LOGGER.error("Unsupported scheme " + uRI + " trying to list all built-in advancements (NYI?)");
                        this.error = true;
                        return;
                    }

                    fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                    path = fileSystem.getPath("/assets/minecraft/advancements");
                }

                Iterator<Path> iterator = Files.walk(path).iterator();

                while (iterator.hasNext()) {
                    Path path4 = iterator.next();
                    if ("json".equals(FilenameUtils.getExtension(path4.toString()))) {
                        Path path5 = path.relativize(path4);
                        String string = FilenameUtils.removeExtension(path5.toString()).replaceAll("\\\\", "/");
                        Identifier identifier = new Identifier("minecraft", string);
                        if (!map.containsKey(identifier)) {
                            BufferedReader bufferedReader = null;

                            try {
                                bufferedReader = Files.newBufferedReader(path4);
                                Advancement.Builder builder = JsonUtils.fromJson(GSON, bufferedReader, Advancement.Builder.class);
                                map.put(identifier, builder);
                            } catch (JsonParseException jsonParseException) {
                                LOGGER.error("Parsing error loading built-in advancement " + identifier, jsonParseException);
                                this.error = true;
                            } catch (IOException iOException) {
                                LOGGER.error("Couldn't read advancement " + identifier + " from " + path4, iOException);
                                this.error = true;
                            } finally {
                                IOUtils.closeQuietly(bufferedReader);
                            }
                        }
                    }
                }
            }
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all built-in advancement files", exception);
            this.error = true;
        } finally {
            IOUtils.closeQuietly(fileSystem);
        }
    }

    @Nullable
    public Advancement get(Identifier identifier) {
        return ADVANCEMENTS.get(identifier);
    }

    public Iterable<Advancement> getAll() {
        return ADVANCEMENTS.getAll();
    }
}


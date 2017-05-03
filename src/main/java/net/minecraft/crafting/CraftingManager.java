package net.minecraft.crafting;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.BannerRecipes;
import net.minecraft.crafting.recipe.CloneBookRecipe;
import net.minecraft.crafting.recipe.CloneMapRecipe;
import net.minecraft.crafting.recipe.DyeArmorRecipe;
import net.minecraft.crafting.recipe.FireworksRecipe;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RepairRecipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;
import net.minecraft.crafting.recipe.ShieldRecipes;
import net.minecraft.crafting.recipe.ShulkerBoxRecipes;
import net.minecraft.crafting.recipe.TippedArrowRecipe;
import net.minecraft.crafting.recipe.UpscaleMapRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.World;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CraftingManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static int nextId;
    public static final IdRegistry<Identifier, Recipe> REGISTRY = new IdRegistry<>();

    public static boolean init() {
        try {
            register("armordye", new DyeArmorRecipe());
            register("bookcloning", new CloneBookRecipe());
            register("mapcloning", new CloneMapRecipe());
            register("mapextending", new UpscaleMapRecipe());
            register("fireworks", new FireworksRecipe());
            register("repairitem", new RepairRecipe());
            register("tippedarrow", new TippedArrowRecipe());
            register("bannerduplicate", new BannerRecipes.DuplicatePattern());
            register("banneraddpattern", new BannerRecipes.AddPattern());
            register("shielddecoration", new ShieldRecipes.Decoration());
            register("shulkerboxcoloring", new ShulkerBoxRecipes.Coloring());
            return load();
        } catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean load() {
        FileSystem fileSystem = null;
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

        try {
            URL uRL = CraftingManager.class.getResource("/assets/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot");
                return false;
            }

            URI uRI = uRL.toURI();
            Path path;
            if ("file".equals(uRI.getScheme())) {
                path = Paths.get(CraftingManager.class.getResource("/assets/minecraft/recipes").toURI());
            } else {
                if (!"jar".equals(uRI.getScheme())) {
                    LOGGER.error("Unsupported scheme " + uRI + " trying to list all recipes");
                    return false;
                }

                fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                path = fileSystem.getPath("/assets/minecraft/recipes");
            }

            Iterator<Path> iterator = Files.walk(path).iterator();

            while (iterator.hasNext()) {
                Path path4 = iterator.next();
                if ("json".equals(FilenameUtils.getExtension(path4.toString()))) {
                    Path path5 = path.relativize(path4);
                    String string = FilenameUtils.removeExtension(path5.toString()).replaceAll("\\\\", "/");
                    Identifier identifier = new Identifier(string);
                    BufferedReader bufferedReader = null;

                    try {
                        bufferedReader = Files.newBufferedReader(path4);
                        register(string, parseRecipe(JsonUtils.fromJson(gson, bufferedReader, JsonObject.class)));
                    } catch (JsonParseException jsonParseException) {
                        LOGGER.error("Parsing error loading recipe " + identifier, jsonParseException);
                        return false;
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't read recipe " + identifier + " from " + path4, iOException);
                        return false;
                    } finally {
                        IOUtils.closeQuietly(bufferedReader);
                    }
                }
            }
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all recipe files", exception);
            return false;
        } finally {
            IOUtils.closeQuietly(fileSystem);
        }

        return true;
    }

    private static Recipe parseRecipe(JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "type");
        if ("crafting_shaped".equals(string)) {
            return ShapedRecipe.fromJson(jsonObject);
        } else if ("crafting_shapeless".equals(string)) {
            return ShapelessRecipe.fromJson(jsonObject);
        } else {
            throw new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'");
        }
    }

    public static void register(String string, Recipe recipe) {
        register(new Identifier(string), recipe);
    }

    public static void register(Identifier identifier, Recipe recipe) {
        if (REGISTRY.containsKey(identifier)) {
            throw new IllegalStateException("Duplicate recipe ignored with ID " + identifier);
        }

        REGISTRY.register(nextId++, identifier, recipe);
    }

    public static ItemStack getResult(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : REGISTRY) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe.getResult(craftingInventory);
            }
        }

        return ItemStack.EMPTY;
    }

    @Nullable
    public static Recipe findRecipe(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : REGISTRY) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe;
            }
        }

        return null;
    }

    public static DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : REGISTRY) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe.getRemainder(craftingInventory);
            }
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            defaultedList.set(i, craftingInventory.getItem(i));
        }

        return defaultedList;
    }

    @Nullable
    public static Recipe getRecipe(Identifier identifier) {
        return REGISTRY.get(identifier);
    }

    public static int getId(Recipe recipe) {
        return REGISTRY.getId(recipe);
    }

    @Nullable
    public static Recipe getRecipe(int i) {
        return REGISTRY.get(i);
    }

    @Environment(EnvType.CLIENT)
    public static boolean m_65982899(PlayerInventory playerInventory, Recipe recipe) {
        for (ItemStack itemStack : m_37023346(recipe)) {
            if (playerInventory.m_33136009(itemStack) < itemStack.getSize()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public static boolean m_89958009(PlayerInventory playerInventory, CraftingInventory craftingInventory, Recipe recipe) {
        for (ItemStack itemStack : m_37023346(recipe)) {
            if (m_88587188(playerInventory, craftingInventory, itemStack) < itemStack.getSize()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    private static int m_88587188(PlayerInventory playerInventory, CraftingInventory craftingInventory, ItemStack itemStack) {
        int i = playerInventory.m_33136009(itemStack);

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (m_79338785(itemStack, itemStack2)) {
                i += itemStack2.getSize();
            }
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    private static List<ItemStack> m_37023346(Recipe recipe) {
        List<ItemStack> list = Lists.newArrayList();

        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.getItems().length != 0) {
                ItemStack itemStack = ingredient.getItems()[0].copy();
                if (!m_65152125(list, itemStack)) {
                    itemStack.setSize(1);
                    list.add(itemStack);
                }
            }
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    private static boolean m_65152125(List<ItemStack> list, ItemStack itemStack) {
        boolean bl = false;

        for (ItemStack itemStack2 : list) {
            if (m_79338785(itemStack2, itemStack)) {
                itemStack2.increase(1);
                bl = true;
                break;
            }
        }

        return bl;
    }

    @Environment(EnvType.CLIENT)
    public static boolean m_79338785(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack2.isEmpty() && itemStack.isEmpty()) {
            return true;
        } else if (itemStack2.isEmpty() != itemStack.isEmpty()) {
            return false;
        } else {
            return itemStack.getItem() != itemStack2.getItem()
                ? false
                : itemStack.getMetadata() == 32767 || itemStack.getMetadata() == itemStack2.getMetadata();
        }
    }
}


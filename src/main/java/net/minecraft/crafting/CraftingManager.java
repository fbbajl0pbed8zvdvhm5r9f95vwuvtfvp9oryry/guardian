package net.minecraft.crafting;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.BannerRecipes;
import net.minecraft.crafting.recipe.CloneBookRecipe;
import net.minecraft.crafting.recipe.CloneMapRecipe;
import net.minecraft.crafting.recipe.DyeArmorRecipe;
import net.minecraft.crafting.recipe.FireworksRecipe;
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
import net.minecraft.world.World;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CraftingManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final CraftingManager INSTANCE = new CraftingManager();
    private final Map<Identifier, Recipe> recipes = Maps.newLinkedHashMap();
    private boolean error = false;
    private final Gson f_31460354 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static CraftingManager getInstance() {
        return INSTANCE;
    }

    private CraftingManager() {
        this.register(new DyeArmorRecipe());
        this.register(new CloneBookRecipe());
        this.register(new CloneMapRecipe());
        this.register(new UpscaleMapRecipe());
        this.register(new FireworksRecipe());
        this.register(new RepairRecipe());
        this.register(new TippedArrowRecipe());
        new BannerRecipes().register(this);
        new ShieldRecipes().register(this);
        new ShulkerBoxRecipes().register(this);
        this.load();
        List<Recipe> list = Lists.newArrayList(this.recipes.values());
        Collections.sort(list, new Comparator<Recipe>() {
            public int compare(Recipe recipe, Recipe recipe2) {
                if (recipe instanceof ShapelessRecipe && recipe2 instanceof ShapedRecipe) {
                    return 1;
                } else if (recipe2 instanceof ShapelessRecipe && recipe instanceof ShapedRecipe) {
                    return -1;
                } else if (recipe2.size() < recipe.size()) {
                    return -1;
                } else {
                    return recipe2.size() > recipe.size() ? 1 : 0;
                }
            }
        });
        this.recipes.clear();

        for (Recipe recipe : list) {
            if (this.recipes.containsKey(recipe.getLocation())) {
                throw new IllegalStateException("Duplicate recipe ID detected for " + recipe.getLocation());
            }

            this.recipes.put(recipe.getLocation(), recipe);
        }
    }

    private void load() {
        FileSystem fileSystem = null;

        try {
            URL uRL = CraftingManager.class.getResource("/assets/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot");
                this.error = true;
            } else {
                URI uRI = uRL.toURI();
                Path path;
                if (uRI.getScheme().equals("file")) {
                    path = Paths.get(CraftingManager.class.getResource("/assets/minecraft/recipes").toURI());
                } else {
                    if (!uRI.getScheme().equals("jar")) {
                        LOGGER.error("Unsupported scheme " + uRI + " trying to list all recipes");
                        this.error = true;
                        return;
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
                        Identifier identifier = new Identifier("minecraft", string);
                        BufferedReader bufferedReader = null;

                        try {
                            bufferedReader = Files.newBufferedReader(path4);
                            Recipe recipe = this.parseRecipe(identifier, this.f_31460354.fromJson(bufferedReader, JsonObject.class));
                            this.register(recipe);
                        } catch (JsonParseException jsonParseException) {
                            LOGGER.error("Parsing error loading recipe " + identifier, jsonParseException);
                            this.error = true;
                        } catch (IOException iOException) {
                            LOGGER.error("Couldn't read recipe " + identifier + " from " + path4, iOException);
                            this.error = true;
                        } finally {
                            IOUtils.closeQuietly(bufferedReader);
                        }
                    }
                }
            }
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all recipe files", exception);
            this.error = true;
        } finally {
            IOUtils.closeQuietly(fileSystem);
        }
    }

    private Recipe parseRecipe(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "type");
        if (string.equals("crafting_shaped")) {
            return ShapedRecipe.fromJson(identifier, jsonObject);
        } else if (string.equals("crafting_shapeless")) {
            return ShapelessRecipe.fromJson(identifier, jsonObject);
        } else {
            throw new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'");
        }
    }

    public void register(Recipe recipe) {
        if (this.recipes.containsKey(recipe.getLocation())) {
            LOGGER.error("Duplicate recipe ignored with ID " + recipe.getLocation());
            this.error = true;
        } else {
            this.recipes.put(recipe.getLocation(), recipe);
        }
    }

    public ItemStack getResult(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe.getResult(craftingInventory);
            }
        }

        return ItemStack.EMPTY;
    }

    @Nullable
    public Recipe findRecipe(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe;
            }
        }

        return null;
    }

    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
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

    public Map<Identifier, Recipe> getRecipes() {
        return this.recipes;
    }

    @Environment(EnvType.CLIENT)
    public List<Recipe> m_10664309(ItemStack itemStack) {
        List<Recipe> list = Lists.newArrayList();

        for (Recipe recipe : this.recipes.values()) {
            if (m_79338785(recipe.getResult(), itemStack)) {
                list.add(recipe);
            }
        }

        return list;
    }

    @Nullable
    public Recipe getRecipe(Identifier identifier) {
        return this.recipes.get(identifier);
    }

    public boolean m_67420675() {
        return this.error;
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

        for (ItemStack itemStack : recipe.getIngredients()) {
            ItemStack itemStack2 = itemStack.copy();
            boolean bl = false;

            for (ItemStack itemStack3 : list) {
                if (m_79338785(itemStack3, itemStack2)) {
                    itemStack3.setSize(itemStack3.getSize() + 1);
                    bl = true;
                }
            }

            if (!bl) {
                itemStack2.setSize(1);
                list.add(itemStack2);
            }
        }

        return list;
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


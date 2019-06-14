package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_6013448;
import net.minecraft.unmapped.C_7116259;
import net.minecraft.unmapped.C_8892821;
import net.minecraft.util.registry.Registry;

public interface RecipeSerializers<T extends Recipe<?>> {
    RecipeSerializers<ShapedRecipe> SHAPED_RECIPE = m_3509246("crafting_shaped", new ShapedRecipe.Serializer());
    RecipeSerializers<ShapelessRecipe> SHAPELESS_RECIPE = m_3509246("crafting_shapeless", new ShapelessRecipe.Serializer());
    C_6013448<DyeArmorRecipe> DYE_ARMOR = m_3509246("crafting_special_armordye", new C_6013448<>(DyeArmorRecipe::new));
    C_6013448<CloneBookRecipe> CLONE_BOOK = m_3509246("crafting_special_bookcloning", new C_6013448<>(CloneBookRecipe::new));
    C_6013448<CloneMapRecipe> CLONE_MAP = m_3509246("crafting_special_mapcloning", new C_6013448<>(CloneMapRecipe::new));
    C_6013448<UpscaleMapRecipe> UPSCALE_MAP = m_3509246("crafting_special_mapextending", new C_6013448<>(UpscaleMapRecipe::new));
    C_6013448<FireworksRecipe> FIREWORKS = m_3509246("crafting_special_firework_rocket", new C_6013448<>(FireworksRecipe::new));
    C_6013448<FireworksStarRecipe> FIREWORKS_STAR = m_3509246("crafting_special_firework_star", new C_6013448<>(FireworksStarRecipe::new));
    C_6013448<FireworksStarFadeRecipe> FIREWORKS_STAR_FADE = m_3509246("crafting_special_firework_star_fade", new C_6013448<>(FireworksStarFadeRecipe::new));
    C_6013448<TippedArrowRecipe> TIPPED_ARROW = m_3509246("crafting_special_tippedarrow", new C_6013448<>(TippedArrowRecipe::new));
    C_6013448<BannerDuplicateRecipe> BANNER_DUPLICATE = m_3509246("crafting_special_bannerduplicate", new C_6013448<>(BannerDuplicateRecipe::new));
    C_6013448<ShieldDecorationRecipe> SHIELD_DECORATION = m_3509246("crafting_special_shielddecoration", new C_6013448<>(ShieldDecorationRecipe::new));
    C_6013448<ShulkerBoxColoringRecipe> SHULKER_BOX_COLORING = m_3509246("crafting_special_shulkerboxcoloring", new C_6013448<>(ShulkerBoxColoringRecipe::new));
    C_6013448<SuspiciousStewRecipe> SUSPICIOUS_STEW = m_3509246("crafting_special_suspiciousstew", new C_6013448<>(SuspiciousStewRecipe::new));
    C_6013448<RepairItemRecipe> REPAIR_ITEM = m_3509246("crafting_special_repairitem", new C_6013448<>(RepairItemRecipe::new));
    C_8892821<FurnaceRecipe> SMELTING = m_3509246("smelting", new C_8892821<>(FurnaceRecipe::new, 200));
    C_8892821<BlastFurnaceRecipe> BLASTING = m_3509246("blasting", new C_8892821<>(BlastFurnaceRecipe::new, 100));
    C_8892821<SmokerRecipe> SMOKING = m_3509246("smoking", new C_8892821<>(SmokerRecipe::new, 100));
    C_8892821<CampfireRecipe> CAMPFIRE = m_3509246("campfire_cooking", new C_8892821<>(CampfireRecipe::new, 100));
    RecipeSerializers<StonecutterRecipe> STONECUTTER = m_3509246("stonecutting", new C_7116259.C_3429756<>(StonecutterRecipe::new));

    T m_8812232(Identifier identifier, JsonObject jsonObject);

    T m_6124812(Identifier identifier, PacketByteBuf packetByteBuf);

    void m_5623471(PacketByteBuf packetByteBuf, T recipe);

    static <S extends RecipeSerializers<T>, T extends Recipe<?>> S m_3509246(String string, S recipeSerializers) {
        return Registry.register(Registry.RECIPE_SERIALIZER, string, recipeSerializers);
    }
}


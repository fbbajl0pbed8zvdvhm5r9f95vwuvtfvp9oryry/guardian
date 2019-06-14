package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_66998788;
import net.minecraft.unmapped.C_72018056;
import net.minecraft.unmapped.C_81964429;
import net.minecraft.util.registry.Registry;

public interface RecipeSerializers<T extends Recipe<?>> {
    RecipeSerializers<ShapedRecipe> SHAPED_RECIPE = m_88464048("crafting_shaped", new ShapedRecipe.Serializer());
    RecipeSerializers<ShapelessRecipe> SHAPELESS_RECIPE = m_88464048("crafting_shapeless", new ShapelessRecipe.Serializer());
    C_72018056<DyeArmorRecipe> DYE_ARMOR = m_88464048("crafting_special_armordye", new C_72018056<>(DyeArmorRecipe::new));
    C_72018056<CloneBookRecipe> CLONE_BOOK = m_88464048("crafting_special_bookcloning", new C_72018056<>(CloneBookRecipe::new));
    C_72018056<CloneMapRecipe> CLONE_MAP = m_88464048("crafting_special_mapcloning", new C_72018056<>(CloneMapRecipe::new));
    C_72018056<UpscaleMapRecipe> UPSCALE_MAP = m_88464048("crafting_special_mapextending", new C_72018056<>(UpscaleMapRecipe::new));
    C_72018056<FireworksRecipe> FIREWORKS = m_88464048("crafting_special_firework_rocket", new C_72018056<>(FireworksRecipe::new));
    C_72018056<FireworksStarRecipe> FIREWORKS_STAR = m_88464048("crafting_special_firework_star", new C_72018056<>(FireworksStarRecipe::new));
    C_72018056<FireworksStarFadeRecipe> FIREWORKS_STAR_FADE = m_88464048("crafting_special_firework_star_fade", new C_72018056<>(FireworksStarFadeRecipe::new));
    C_72018056<TippedArrowRecipe> TIPPED_ARROW = m_88464048("crafting_special_tippedarrow", new C_72018056<>(TippedArrowRecipe::new));
    C_72018056<BannerDuplicateRecipe> BANNER_DUPLICATE = m_88464048("crafting_special_bannerduplicate", new C_72018056<>(BannerDuplicateRecipe::new));
    C_72018056<ShieldDecorationRecipe> SHIELD_DECORATION = m_88464048("crafting_special_shielddecoration", new C_72018056<>(ShieldDecorationRecipe::new));
    C_72018056<ShulkerBoxColoringRecipe> SHULKER_BOX_COLORING = m_88464048(
        "crafting_special_shulkerboxcoloring", new C_72018056<>(ShulkerBoxColoringRecipe::new)
    );
    C_72018056<SuspiciousStewRecipe> SUSPICIOUS_STEW = m_88464048("crafting_special_suspiciousstew", new C_72018056<>(SuspiciousStewRecipe::new));
    C_72018056<RepairItemRecipe> REPAIR_ITEM = m_88464048("crafting_special_repairitem", new C_72018056<>(RepairItemRecipe::new));
    C_66998788<FurnaceRecipe> SMELTING = m_88464048("smelting", new C_66998788<>(FurnaceRecipe::new, 200));
    C_66998788<BlastFurnaceRecipe> BLASTING = m_88464048("blasting", new C_66998788<>(BlastFurnaceRecipe::new, 100));
    C_66998788<SmokerRecipe> SMOKING = m_88464048("smoking", new C_66998788<>(SmokerRecipe::new, 100));
    C_66998788<CampfireRecipe> CAMPFIRE = m_88464048("campfire_cooking", new C_66998788<>(CampfireRecipe::new, 100));
    RecipeSerializers<StonecutterRecipe> STONECUTTER = m_88464048("stonecutting", new C_81964429.C_82334052<>(StonecutterRecipe::new));

    T m_25437233(Identifier identifier, JsonObject jsonObject);

    T m_94750532(Identifier identifier, PacketByteBuf packetByteBuf);

    void m_59995652(PacketByteBuf packetByteBuf, T recipe);

    static <S extends RecipeSerializers<T>, T extends Recipe<?>> S m_88464048(String string, S recipeSerializers) {
        return Registry.register(Registry.RECIPE_SERIALIZER, string, recipeSerializers);
    }
}


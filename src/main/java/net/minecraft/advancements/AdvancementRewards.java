package net.minecraft.advancements;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record AdvancementRewards(int experience, List<ResourceLocation> loot, List<ResourceLocation> recipes, Optional<CacheableFunction> function) {
    public static final Codec<AdvancementRewards> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ExtraCodecs.strictOptionalField(Codec.INT, "experience", 0).forGetter(AdvancementRewards::experience),
                ExtraCodecs.strictOptionalField(ResourceLocation.CODEC.listOf(), "loot", List.of()).forGetter(AdvancementRewards::loot),
                ExtraCodecs.strictOptionalField(ResourceLocation.CODEC.listOf(), "recipes", List.of()).forGetter(AdvancementRewards::recipes),
                ExtraCodecs.strictOptionalField(CacheableFunction.CODEC, "function").forGetter(AdvancementRewards::function)
            )
            .apply(instance, AdvancementRewards::new)
    );
    public static final AdvancementRewards EMPTY = new AdvancementRewards(0, List.of(), List.of(), Optional.empty());

    public void grant(ServerPlayer player) {
        player.giveExperiencePoints(this.experience);
        LootParams lootParams = new LootParams.Builder(player.serverLevel())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .create(LootContextParamSets.ADVANCEMENT_REWARD);
        boolean bl = false;

        for (ResourceLocation resourceLocation : this.loot) {
            for (ItemStack itemStack : player.server.getLootData().getLootTable(resourceLocation).getRandomItems(lootParams)) {
                if (player.addItem(itemStack)) {
                    player.level()
                        .playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS,
                            0.2F,
                            ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                        );
                    bl = true;
                } else {
                    ItemEntity itemEntity = player.drop(itemStack, false);
                    if (itemEntity != null) {
                        itemEntity.setNoPickUpDelay();
                        itemEntity.setTarget(player.getUUID());
                    }
                }
            }
        }

        if (bl) {
            player.containerMenu.broadcastChanges();
        }

        if (!this.recipes.isEmpty()) {
            player.awardRecipesByKey(this.recipes);
        }

        MinecraftServer minecraftServer = player.server;
        this.function
            .flatMap(cacheableFunction -> cacheableFunction.get(minecraftServer.getFunctions()))
            .ifPresent(
                commandFunction -> minecraftServer.getFunctions()
                    .execute((CommandFunction<CommandSourceStack>)commandFunction, player.createCommandSourceStack().withSuppressedOutput().withPermission(2))
            );
    }

    public static class Builder {
        private int experience;
        private final ImmutableList.Builder<ResourceLocation> loot = ImmutableList.builder();
        private final ImmutableList.Builder<ResourceLocation> recipes = ImmutableList.builder();
        private Optional<ResourceLocation> function = Optional.empty();

        /**
         * Creates a new builder with the given amount of experience as a reward
         */
        public static AdvancementRewards.Builder experience(int experience) {
            return new AdvancementRewards.Builder().addExperience(experience);
        }

        /**
         * Adds the given amount of experience. (Not a direct setter)
         */
        public AdvancementRewards.Builder addExperience(int experience) {
            this.experience += experience;
            return this;
        }

        public static AdvancementRewards.Builder loot(ResourceLocation lootTableId) {
            return new AdvancementRewards.Builder().addLootTable(lootTableId);
        }

        public AdvancementRewards.Builder addLootTable(ResourceLocation lootTableId) {
            this.loot.add(lootTableId);
            return this;
        }

        /**
         * Creates a new builder with the given recipe as a reward.
         */
        public static AdvancementRewards.Builder recipe(ResourceLocation recipeId) {
            return new AdvancementRewards.Builder().addRecipe(recipeId);
        }

        /**
         * Adds the given recipe to the rewards.
         */
        public AdvancementRewards.Builder addRecipe(ResourceLocation recipeId) {
            this.recipes.add(recipeId);
            return this;
        }

        public static AdvancementRewards.Builder function(ResourceLocation functionId) {
            return new AdvancementRewards.Builder().runs(functionId);
        }

        public AdvancementRewards.Builder runs(ResourceLocation functionId) {
            this.function = Optional.of(functionId);
            return this;
        }

        public AdvancementRewards build() {
            return new AdvancementRewards(this.experience, this.loot.build(), this.recipes.build(), this.function.map(CacheableFunction::new));
        }
    }
}


package fr.iglee42.ragnalitecore.jei;

import com.google.common.collect.ImmutableList;
import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import fr.iglee42.ragnalitecore.RLCCobblegenCustomisation;
import fr.iglee42.ragnalitecore.jei.categories.*;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@JeiPlugin
public class RLCJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("ragnalitecore", "jei_plugin");
    }

    public static Item getItemFromRegistry(ResourceLocation id) {
        return BuiltInRegistries.ITEM.get(id);
    }

    public static net.minecraft.world.item.crafting.RecipeType<MBDRecipe> getRecipeTypeFromRegistry(ResourceLocation id) {
        return (net.minecraft.world.item.crafting.RecipeType<MBDRecipe>) BuiltInRegistries.RECIPE_TYPE.get(id);
    }

    public static RecipeType<MBDRecipe> createRecipeType(String name) {
        return new RecipeType<>(new ResourceLocation("ragnalitecore", name), MBDRecipe.class);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MakelyteExtractorCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MinerCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PiercerCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new OilExtractorCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SolarStationCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PumpjackCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CobblegenCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager rm = Minecraft.getInstance().level.getRecipeManager();
        registration.addRecipes(
                MakelyteExtractorCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:makelyte_extractor")))
        );

        registration.addRecipes(
                MinerCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:miner")))
        );

        registration.addRecipes(
                PiercerCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:piercer")))
        );
        registration.addRecipes(
                OilExtractorCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:oil_extractor")))
                        .stream().filter(r->!r.isXEIHidden).toList()
        );
        registration.addRecipes(
                SolarStationCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:solar_accelerator")))
                        .stream().filter(r->!r.isXEIHidden).toList()
        );
        registration.addRecipes(
                PumpjackCategory.RECIPE_TYPE,
                rm.getAllRecipesFor(getRecipeTypeFromRegistry(ResourceLocation.parse("ragnamodlite:pumpjack")))
                        .stream().filter(r->!r.isXEIHidden).toList()
        );
        registration.addRecipes(
                CobblegenCategory.RECIPE_TYPE,
                ImmutableList.copyOf(RLCCobblegenCustomisation.interactions)
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:makelyte_extractor")), MakelyteExtractorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:miner_t1")), MinerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:miner_t2")), MinerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:miner_t3")), MinerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:miner_t4")), MinerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:piercer_1")), PiercerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:piercer_2")), PiercerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:piercer_3")), PiercerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:piercer_4")), PiercerCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:oil_extractor_t1")), OilExtractorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:oil_extractor_t2")), OilExtractorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:oil_extractor_t3")), OilExtractorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:solar_accelerator")), SolarStationCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(getItemFromRegistry(ResourceLocation.parse("ragnamodlite:pumpjack")), PumpjackCategory.RECIPE_TYPE);
    }
}

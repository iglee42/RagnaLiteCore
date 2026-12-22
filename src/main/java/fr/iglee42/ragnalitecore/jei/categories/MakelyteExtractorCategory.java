package fr.iglee42.ragnalitecore.jei.categories;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import fr.iglee42.ragnalitecore.jei.RLCJeiPlugin;
import mekanism.api.math.FloatingLong;
import mekanism.common.util.UnitDisplayUtils;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MakelyteExtractorCategory implements IRecipeCategory<MBDRecipe> {

    public static final RecipeType<MBDRecipe> RECIPE_TYPE = RLCJeiPlugin.createRecipeType("makelyte_extractor");

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawable laserFull;

    public MakelyteExtractorCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(176, 110);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(RLCJeiPlugin.getItemFromRegistry(ResourceLocation.parse("ragnamodlite:makelyte_extractor"))));
        this.slotDrawable = helper.getSlotDrawable();
        this.laserFull =
                helper.drawableBuilder(new ResourceLocation("kubejs","textures/gui/makelyte_extractor/progress_full.png"),0,0,16,64)
                        .setTextureSize(16,64)
                        .buildAnimated(50, IDrawableAnimated.StartDirection.TOP, false);
    }


    @Override
    public RecipeType<MBDRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnamodlite.makelyte_extractor");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public @Nullable IDrawable getBackground() {
        return background;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MBDRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> outputs = recipe.getOutputContents(ItemRecipeCapability.CAP).stream().map(Content::getContent).map(Ingredient.class::cast).toList();
        if (outputs.isEmpty()) return;
        builder.addSlot(RecipeIngredientRole.OUTPUT, 79, 88).addIngredients(outputs.get(0));
    }

    @Override
    public void draw(MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        slotDrawable.draw(guiGraphics, 78, 87);
        guiGraphics.blit(new ResourceLocation("kubejs","textures/gui/makelyte_extractor/energy_full.png"),10,5,0,0,156,6,156,6);
        guiGraphics.blit(new ResourceLocation("kubejs","textures/gui/makelyte_extractor/progress_empty.png"),80,13,0,0,16,64,16,64);
        laserFull.draw(guiGraphics, 80,13);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        int energy = recipe.getInputContents(ForgeEnergyRecipeCapability.CAP).stream().map(Content::getContent).map(Integer.class::cast).findFirst().orElse(0);
        if (energy > 0 && mouseX >= 10 && mouseX <= 166 && mouseY >= 5 && mouseY <= 11) {
            tooltip.add(UnitDisplayUtils.getDisplayShort(FloatingLong.create(energy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY).copy().append("/tick"));
            long totalEnergy = (long) energy * recipe.duration;
            tooltip.add(Component.literal("Total: ").append(UnitDisplayUtils.getDisplayShort(FloatingLong.create(totalEnergy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY)));
        }

        if (mouseX >= 80 && mouseX <= 96 && mouseY >= 13 && mouseY <= 77) {
            tooltip.add(Component.literal("Duration: " + recipe.duration + " ticks"));
        }
    }
}

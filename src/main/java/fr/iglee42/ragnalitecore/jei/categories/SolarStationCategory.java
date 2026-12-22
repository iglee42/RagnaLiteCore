package fr.iglee42.ragnalitecore.jei.categories;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.integration.mekanism.MekanismChemicalRecipeCapability;
import fr.iglee42.ragnalitecore.jei.RLCJeiPlugin;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.math.FloatingLong;
import mekanism.client.jei.ChemicalStackRenderer;
import mekanism.client.jei.MekanismJEI;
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

public class SolarStationCategory implements IRecipeCategory<MBDRecipe> {

    public static final RecipeType<MBDRecipe> RECIPE_TYPE = RLCJeiPlugin.createRecipeType("solar_station");

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable progressFull;
    private final IDrawable slotDrawable;

    public SolarStationCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(176, 130);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(RLCJeiPlugin.getItemFromRegistry(ResourceLocation.parse("ragnamodlite:solar_accelerator"))));
        this.slotDrawable = helper.getSlotDrawable();
        this.progressFull = helper.drawableBuilder(
                new ResourceLocation("kubejs", "textures/gui/solar_station/progress.png"),
                0, 36, 36, 36)
                .setTextureSize(36, 72)
                .buildAnimated(64, IDrawableAnimated.StartDirection.TOP, false);
    }


    @Override
    public RecipeType<MBDRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnamodlite.solar_accelerator");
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
        List<Ingredient>  inputs = recipe.getInputContents(ItemRecipeCapability.CAP).stream().map(Content::getContent).map(Ingredient.class::cast).toList();
        Ingredient output = recipe.getOutputContents(ItemRecipeCapability.CAP).stream().map(Content::getContent).map(Ingredient.class::cast).findFirst().orElse(Ingredient.EMPTY);
        GasStack inputGas = recipe.getInputContents(MekanismChemicalRecipeCapability.CAP_GAS).stream().map(Content::getContent).map(GasStack.class::cast).findFirst().orElse(GasStack.EMPTY);
        GasStack outputGas = recipe.getOutputContents(MekanismChemicalRecipeCapability.CAP_GAS).stream().map(Content::getContent).map(GasStack.class::cast).findFirst().orElse(GasStack.EMPTY);

        if (!inputs.isEmpty()){
            builder.addSlot(RecipeIngredientRole.INPUT, 51,21).addIngredients(inputs.get(0));
            if (inputs.size() >= 2){
                builder.addSlot(RecipeIngredientRole.INPUT, 109,21).addIngredients(inputs.get(1));
            }
        }
        if (!output.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 80,89).addIngredients(output);

        if (!inputGas.isEmpty())
            builder.addSlot(RecipeIngredientRole.INPUT, 11, 6).addIngredient(MekanismJEI.TYPE_GAS, inputGas)
                    .setCustomRenderer(MekanismJEI.TYPE_GAS, new ChemicalStackRenderer<>(inputGas.getAmount(), 154,8));
        if (!outputGas.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 11, 115).addIngredient(MekanismJEI.TYPE_GAS, outputGas)
                    .setCustomRenderer(MekanismJEI.TYPE_GAS, new ChemicalStackRenderer<>(outputGas.getAmount(), 154,8));
    }

    @Override
    public void draw(MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.blit(new ResourceLocation("kubejs","textures/gui/solar_station/gas_bar.png"),10,5,0,0,156,10,156,10);
        guiGraphics.blit(new ResourceLocation("kubejs","textures/gui/solar_station/gas_bar.png"),10,114,0,0,156,10,156,10);
        guiGraphics.blit(new ResourceLocation("kubejs","textures/gui/solar_station/progress.png"),70,44,0,0,36,36,36, 72);
        progressFull.draw(guiGraphics,70,44);
        slotDrawable.draw(guiGraphics, 50,20);
        slotDrawable.draw(guiGraphics, 108,20);
        slotDrawable.draw(guiGraphics, 79,88);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= 70 && mouseX <= 106 && mouseY >= 44 && mouseY <= 80) {
            tooltip.add(Component.literal("Duration: " + recipe.duration + " ticks"));
        }
    }
}

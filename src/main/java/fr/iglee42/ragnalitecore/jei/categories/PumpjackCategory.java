package fr.iglee42.ragnalitecore.jei.categories;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.api.recipe.ingredient.FluidIngredient;
import com.lowdragmc.mbd2.common.capability.recipe.FluidRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.recipe.DimensionCondition;
import com.lowdragmc.mbd2.common.recipe.MachineLevelCondition;
import fr.iglee42.ragnalitecore.jei.RLCJeiPlugin;
import mekanism.api.math.FloatingLong;
import mekanism.common.util.UnitDisplayUtils;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PumpjackCategory implements IRecipeCategory<MBDRecipe> {

    public static final RecipeType<MBDRecipe> RECIPE_TYPE = RLCJeiPlugin.createRecipeType("pumpjack");

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable arrowFull;

    public PumpjackCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(176, 75);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(RLCJeiPlugin.getItemFromRegistry(ResourceLocation.parse("ragnamodlite:pumpjack"))));
        this.arrowFull =
                helper.createAnimatedRecipeArrow(100);
    }


    @Override
    public RecipeType<MBDRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnamodlite.pumpjack");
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
        FluidIngredient outputFluid = recipe.getOutputContents(FluidRecipeCapability.CAP).stream().map(Content::getContent).map(FluidIngredient.class::cast).findFirst().orElse(null);
        if (outputFluid == null) return;
        FluidStack outputStack = new FluidStack(outputFluid.getStacks()[0].getFluid(), (int) outputFluid.getAmount());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 110, 4).setFluidRenderer(outputFluid.getAmount(),false,16,59).addIngredient(ForgeTypes.FLUID_STACK, outputStack);
    }

    @Override
    public void draw(MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.blit(new ResourceLocation("ragnalite","textures/gui/planet_bottler_fluid.png"),109,3,18,61,0,0,18,61,18,61);
        guiGraphics.blit(new ResourceLocation("mbd2","textures/gui/energy_bar_background.png"),32,23,0,0,42,14,42,14);
        guiGraphics.blit(new ResourceLocation("mbd2","textures/gui/energy_bar_base.png"),32,23,0,0,42,14,42,14);
        arrowFull.draw(guiGraphics, 80,23);
        recipe.conditions.stream().filter(DimensionCondition.class::isInstance).map(DimensionCondition.class::cast).findFirst().ifPresent(r->{
            guiGraphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("Dimension: " + r.getDimension().toString()), getWidth() / 2, 66, 0xFFFFFF);
        });

    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        int energy = recipe.getInputContents(ForgeEnergyRecipeCapability.CAP).stream().map(Content::getContent).map(Integer.class::cast).findFirst().orElse(0);
        if (energy > 0 && mouseX >= 32 && mouseX <= 74 && mouseY >= 23 && mouseY <= 37) {
            tooltip.add(UnitDisplayUtils.getDisplayShort(FloatingLong.create(energy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY).copy().append("/tick"));
            long totalEnergy = (long) energy * recipe.duration;
            tooltip.add(Component.literal("Total: ").append(UnitDisplayUtils.getDisplayShort(FloatingLong.create(totalEnergy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY)));
        }

        if (mouseX >= 80 && mouseX <= 102 && mouseY >= 23 && mouseY <= 39) {
            tooltip.add(Component.literal("Duration: " + recipe.duration + " ticks"));
        }
    }
}

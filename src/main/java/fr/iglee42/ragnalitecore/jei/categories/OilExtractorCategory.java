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
import mezz.jei.api.gui.drawable.IDrawableAnimated;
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

import java.util.Arrays;
import java.util.List;

public class OilExtractorCategory implements IRecipeCategory<MBDRecipe> {

    public static final RecipeType<MBDRecipe> RECIPE_TYPE = RLCJeiPlugin.createRecipeType("oil_extractor");

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable arrowFull;

    public OilExtractorCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(156, 90);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(RLCJeiPlugin.getItemFromRegistry(ResourceLocation.parse("ragnamodlite:oil_extractor_t1"))));
        this.arrowFull = helper.drawableBuilder(
                new ResourceLocation("ragnalite", "textures/gui/planet_bottler_progress_full.png"),
                0, 0, 48, 8)
                .setTextureSize(48, 8)
                .buildAnimated(16, IDrawableAnimated.StartDirection.LEFT, false);
    }


    @Override
    public RecipeType<MBDRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnamodlite.oil_extractor");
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
        FluidIngredient inputFluid = recipe.getInputContents(FluidRecipeCapability.CAP).stream().map(Content::getContent).map(FluidIngredient.class::cast).findFirst().orElse(null);
        FluidIngredient outputFluid = recipe.getOutputContents(FluidRecipeCapability.CAP).stream().map(Content::getContent).map(FluidIngredient.class::cast).findFirst().orElse(null);
        if (inputFluid == null || outputFluid == null) return;
        FluidStack inputStack = new FluidStack(inputFluid.getStacks()[0].getFluid(), (int) inputFluid.getAmount());
        FluidStack outputStack = new FluidStack(outputFluid.getStacks()[0].getFluid(), (int) outputFluid.getAmount());
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 6).setFluidRenderer(inputFluid.getAmount(),false,16,59).addIngredient(ForgeTypes.FLUID_STACK, inputStack);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 110, 6).setFluidRenderer(outputFluid.getAmount(),false,16,59).addIngredient(ForgeTypes.FLUID_STACK, outputStack)
                .addRichTooltipCallback((ingredient, tooltip) -> {
                    tooltip.add(Component.literal("Poor: 1 mB").withStyle(ChatFormatting.GRAY));
                    tooltip.add(Component.literal("Medium: 2 mB").withStyle(ChatFormatting.GRAY));
                    tooltip.add(Component.literal("Rich: 5 mB").withStyle(ChatFormatting.GRAY));
                });
    }

    @Override
    public void draw(MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.blit(new ResourceLocation("ragnalite","textures/gui/planet_bottler_energy_full.png"),140,5,8,61,0,0,8,54,8,54);
        guiGraphics.blit(new ResourceLocation("ragnalite","textures/gui/planet_bottler_progress.png"),45,30,0,0,48,8,48,8);
        guiGraphics.blit(new ResourceLocation("ragnalite","textures/gui/planet_bottler_fluid.png"),9,5,18,61,0,0,18,61,18,61);
        guiGraphics.blit(new ResourceLocation("ragnalite","textures/gui/planet_bottler_fluid.png"),109,5,18,61,0,0,18,61,18,61);
        arrowFull.draw(guiGraphics, 45,30);
        recipe.conditions.stream().filter(DimensionCondition.class::isInstance).map(DimensionCondition.class::cast).findFirst().ifPresent(r->{
            guiGraphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("Dimension: " + r.getDimension().toString()), getWidth() / 2, 69, 0xFFFFFF);
        });

        recipe.conditions.stream().filter(MachineLevelCondition.class::isInstance).map(MachineLevelCondition.class::cast).findFirst().ifPresent(r->{
            if (r.getLevel() > 1)
                guiGraphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("Machine Tier >= " + r.getLevel()), getWidth() / 2, 79, 0xFFFFFF);
        });
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        int energy = recipe.getInputContents(ForgeEnergyRecipeCapability.CAP).stream().map(Content::getContent).map(Integer.class::cast).findFirst().orElse(0);
        if (energy > 0 && mouseX >= 160 && mouseX <= 168 && mouseY >= 5 && mouseY <= 59) {
            tooltip.add(UnitDisplayUtils.getDisplayShort(FloatingLong.create(energy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY).copy().append("/tick"));
            long totalEnergy = (long) energy * recipe.duration;
            tooltip.add(Component.literal("Total: ").append(UnitDisplayUtils.getDisplayShort(FloatingLong.create(totalEnergy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY)));
        }

        if (mouseX >= 45 && mouseX <= 93 && mouseY >= 30 && mouseY <= 38) {
            tooltip.add(Component.literal("Duration: " + recipe.duration + " ticks"));
        }
    }
}

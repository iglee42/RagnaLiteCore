package fr.iglee42.ragnalitecore.jei.categories;

import com.lowdragmc.mbd2.api.recipe.MBDRecipe;
import com.lowdragmc.mbd2.api.recipe.content.Content;
import com.lowdragmc.mbd2.common.capability.recipe.ForgeEnergyRecipeCapability;
import com.lowdragmc.mbd2.common.capability.recipe.ItemRecipeCapability;
import com.lowdragmc.mbd2.common.recipe.DimensionCondition;
import com.lowdragmc.mbd2.common.recipe.MachineLevelCondition;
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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MinerCategory implements IRecipeCategory<MBDRecipe> {

    public static final RecipeType<MBDRecipe> RECIPE_TYPE = RLCJeiPlugin.createRecipeType("planet_miner");

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawable arrowFull;

    public MinerCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(176, 60);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(RLCJeiPlugin.getItemFromRegistry(ResourceLocation.parse("ragnamodlite:miner_t1"))));
        this.slotDrawable = helper.getSlotDrawable();
        this.arrowFull =
                helper.createAnimatedRecipeArrow(100);
    }


    @Override
    public RecipeType<MBDRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnamodlite.miner");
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
        if (outputs.size() < 2) return;
        builder.addSlot(RecipeIngredientRole.OUTPUT, 110, 13).addIngredients(outputs.get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 130, 13).addIngredients(outputs.get(1));
    }

    @Override
    public void draw(MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        slotDrawable.draw(guiGraphics, 109, 12);
        slotDrawable.draw(guiGraphics, 129, 12);
        guiGraphics.blit(new ResourceLocation("mbd2","textures/gui/energy_bar_background.png"),32,13,0,0,42,14,42,14);
        guiGraphics.blit(new ResourceLocation("mbd2","textures/gui/energy_bar_base.png"),32,13,0,0,42,14,42,14);
        arrowFull.draw(guiGraphics, 80,13);
        recipe.conditions.stream().filter(DimensionCondition.class::isInstance).map(DimensionCondition.class::cast).findFirst().ifPresent(r->{
            guiGraphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("Dimension: " + r.getDimension().toString()), getWidth() / 2, 32, 0xFFFFFF);
        });

        recipe.conditions.stream().filter(MachineLevelCondition.class::isInstance).map(MachineLevelCondition.class::cast).findFirst().ifPresent(r->{
            if (r.getLevel() > 1)
                guiGraphics.drawCenteredString(Minecraft.getInstance().font, Component.translatable("Machine Tier >= " + r.getLevel()), getWidth() / 2, 42, 0xFFFFFF);
        });
        List<Content> outputs = recipe.getOutputContents(ItemRecipeCapability.CAP);
        if (outputs.size() < 2) return;
        float chance = outputs.get(1).chance;
        if (chance < 1F) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(130,13,400);
            guiGraphics.pose().scale(0.5F,0.5F,1F);
            guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable( (int)(chance * 100) + "%"), 0, 0, ChatFormatting.YELLOW.getColor());
            guiGraphics.pose().popPose();
        }

    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MBDRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        int energy = recipe.getInputContents(ForgeEnergyRecipeCapability.CAP).stream().map(Content::getContent).map(Integer.class::cast).findFirst().orElse(0);
        if (energy > 0 && mouseX >= 32 && mouseX <= 74 && mouseY >= 13 && mouseY <= 27) {
            tooltip.add(UnitDisplayUtils.getDisplayShort(FloatingLong.create(energy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY).copy().append("/tick"));
            long totalEnergy = (long) energy * recipe.duration;
            tooltip.add(Component.literal("Total: ").append(UnitDisplayUtils.getDisplayShort(FloatingLong.create(totalEnergy), UnitDisplayUtils.EnergyUnit.FORGE_ENERGY)));
        }

        if (mouseX >= 80 && mouseX <= 102 && mouseY >= 13 && mouseY <= 29) {
            tooltip.add(Component.literal("Duration: " + recipe.duration + " ticks"));
        }
    }
}

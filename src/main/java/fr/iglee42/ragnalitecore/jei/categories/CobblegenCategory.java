package fr.iglee42.ragnalitecore.jei.categories;

import fr.iglee42.ragnalitecore.RLCCobblegenCustomisation;
import fr.iglee42.ragnalitecore.RLCCobblegenCustomisation.Info;
import fr.iglee42.ragnalitecore.RagnaLiteCore;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

public class CobblegenCategory implements IRecipeCategory<Info> {
    public static final RecipeType<Info> RECIPE_TYPE = new RecipeType<>(new ResourceLocation(RagnaLiteCore.MODID, "cobblegen"), Info.class);


    private final IDrawable background;
    private final IDrawable icon;

    public CobblegenCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(78, 40);
        this.icon = helper.createDrawableItemLike(Items.COBBLESTONE);
    }
    @Override
    public RecipeType<Info> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ragnalitecore.jei.cobblegen");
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
    public void setRecipe(IRecipeLayoutBuilder builder, Info recipe, IFocusGroup focuses) {
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemLike(recipe.source().getBucket());
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemLike(recipe.flowing().getBucket());

        builder.addSlot(RecipeIngredientRole.INPUT, 10, 0).addFluidStack(recipe.source());
        builder.addSlot(RecipeIngredientRole.INPUT, 50, 0).addFluidStack(recipe.flowing());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 30, 0).addItemLike(recipe.output());

        if (recipe.below() != Blocks.AIR)
            builder.addSlot(RecipeIngredientRole.INPUT, 30, 20).addItemLike(recipe.below());
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Info recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (recipe.biome() != null && mouseX >= 0 && mouseX <= 16 && mouseY >= getHeight() - 16 && mouseY <= getHeight())
            tooltip.add(Component.literal("Biome(s): "+ recipe.biome()));
        if (recipe.dimension() != null && mouseX >= getWidth() - 16 && mouseX <= getWidth() && mouseY >= getHeight() - 16 && mouseY <= getHeight())
            tooltip.add(Component.literal("Dimension: "+ recipe.dimension()));
    }

    @Override
    public void draw(Info recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        if (recipe.biome() != null) guiGraphics.blit(new ResourceLocation("mbd2", "textures/gui/condition/biome.png"),0,getHeight() - 16,0,0,16,16,16,16);
        if (recipe.dimension() != null) guiGraphics.blit(new ResourceLocation("mbd2", "textures/gui/condition/dimension.png"),getWidth() - 16,getHeight() - 16,0,0,16,16,16,16);
    }
}

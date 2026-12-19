package fr.iglee42.ragnalitecore.mixins;

import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import fr.iglee42.ragnalitecore.client.RMQuestBackgroundRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = QuestScreen.class, remap = false)
public class QuestScreenMixin {

    @Shadow
    int zoom;
    @Shadow private double scrollWidth;
    @Shadow private double scrollHeight;

    @Shadow
    private Chapter selectedChapter;

    @Shadow
    public QuestPanel questPanel;

    @Inject(method = "drawBackground", at = @At(value = "INVOKE", target = "Ldev/ftb/mods/ftblibrary/ui/BaseScreen;drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V", shift = At.Shift.AFTER))
    private void drawCustomBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        graphics.flush();
        RMQuestBackgroundRenderer.draw(graphics, selectedChapter, x, y, w, h, questPanel.getScrollX(), questPanel.getScrollY(), scrollWidth, scrollHeight, zoom);
    }
}

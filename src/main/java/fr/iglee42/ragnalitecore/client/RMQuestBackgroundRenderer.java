package fr.iglee42.ragnalitecore.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.ftb.mods.ftbquests.quest.Chapter;
import fr.iglee42.ragnalitecore.RLCShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

import static fr.iglee42.ragnalitecore.RLCShaders.COSMIC_UVS;

public class RMQuestBackgroundRenderer
{

    public static void draw(GuiGraphics graphics, Chapter selectedChapter, int x, int y, int w, int h, double centerX, double centerY, double scrollWidth, double scrollHeight, float zoom) {

        if (RLCShaders.questCosmicUVs != null) {
            RLCShaders.questCosmicUVs.set(COSMIC_UVS);
        }

        setupUniforms(w, h, centerX, centerY, scrollWidth, scrollHeight, zoom);
        RenderSystem.setShader(() -> RLCShaders.QUEST_COSMIC_SHADER);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, x, y, 0F).uv(0F, 0F).endVertex();
        buffer.vertex(matrix, x, y + h, 0F).uv(0F, 1F).endVertex();
        buffer.vertex(matrix, x + w, y + h, 0F).uv(1F, 1F).endVertex();
        buffer.vertex(matrix, x + w, y, 0F).uv(1F, 0F).endVertex();
        BufferUploader.drawWithShader(buffer.end());
    }

    private static void setupUniforms(int w, int h, double centerX, double centerY, double scrollWidth, double scrollHeight, float zoom) {
        var mc = Minecraft.getInstance();

        float time = mc.level == null ? 0F : (mc.level.getGameTime() % 100000 + mc.getPartialTick()) / 20F;

        RLCShaders.questCosmicSize.set((float) w, (float) h);
        RLCShaders.questCosmicScrollOffset.set((float) centerX, (float) centerY);
        RLCShaders.questCosmicScrollSize.set((float) scrollWidth, (float) scrollHeight);
        RLCShaders.questCosmicTime.set(time);
        RLCShaders.questCosmicZoom.set(zoom);
    }

}

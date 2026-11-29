package fr.iglee42.ragnalitecore.mixins;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.adastra.client.screens.player.OverlayScreen;
import earth.terrarium.adastra.common.entities.vehicles.Lander;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Locale;

@Mixin(value = OverlayScreen.class, remap = false)
public class OverlayScreenMixin {

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_5452_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void rlc$showCustomOverlay(GuiGraphics graphics, float partialTick, CallbackInfo ci, LocalPlayer player, Level level, Minecraft minecraft, Font font, int width, int height, PoseStack poseStack, ItemStack chestStack, Lander lander, Entity var11){
        ci.cancel();

        int ground = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, lander.blockPosition()).getY();
        int distance = Math.max(0, lander.blockPosition().getY() - ground);

        poseStack.pushPose();
        poseStack.translate(width / 2f, height / 2f, 0);
        poseStack.scale(1.4f, 1.4f, 1.4f);

        float alpha = Mth.clamp(0.1f - (float) (lander.getDeltaMovement().y() + 0.5), 0, 1);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        graphics.drawCenteredString(font,
                Component.translatable("message.ragnalitecore.lander.auto_landing"),
                0, 60, 0x55ff55);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);

        graphics.drawCenteredString(font,
                String.valueOf(distance),
                0, 30, 0x55ff55);

        poseStack.popPose();
    }
}

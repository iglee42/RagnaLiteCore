package fr.iglee42.ragnalitecore.mixins;

import com.mojang.datafixers.util.Pair;
import earth.terrarium.adastra.common.handlers.base.SpaceStation;
import earth.terrarium.adastra.common.menus.PlanetsMenu;
import fr.iglee42.ragnalitecore.RLCPlanets;
import fr.iglee42.ragnalitecore.rift.ClientRiftManager;
import fr.iglee42.ragnalitecore.rift.RiftManager;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mixin(value = PlanetsMenu.class,remap = false)
public abstract class PlanetsMenuMixin {

    @Shadow
    public abstract List<Pair<String, SpaceStation>> getOwnedAndTeamSpaceStations(ResourceKey<Level> dimension);

    @Mutable
    @Shadow
    @Final
    protected Set<ResourceLocation> disabledPlanets;

    @Shadow
    @Final
    protected Level level;

    @Inject(method = "canConstruct", at =@At("RETURN"),cancellable = true)
    private void rlc$disableIfStationAlreadyExists(ResourceKey<Level> dimension, CallbackInfoReturnable<Boolean> cir) {
        boolean returned = cir.getReturnValue();
        if (dimension.equals(RLCPlanets.SUN_ORBIT)){
            cir.setReturnValue(returned && getOwnedAndTeamSpaceStations(dimension).isEmpty());
        }
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Ljava/util/Set;Ljava/util/Map;Lit/unimi/dsi/fastutil/objects/Object2BooleanMap;Ljava/util/Set;)V", at = @At("TAIL"))
    private void rlc$disableBIfNotAvailable(int containerId, Inventory inventory, Set<ResourceLocation> disabledPlanets, Map spaceStations, Object2BooleanMap claimedChunks, Set spawnLocations, CallbackInfo ci){
        this.disabledPlanets = new HashSet<>(disabledPlanets);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            if (ClientRiftManager.riftSize <= 0)
                this.disabledPlanets.add(ResourceLocation.fromNamespaceAndPath("ad_extendra", "b"));
        } else {
            if (!RiftManager.get(level).hasPlayerUnlocked(inventory.player))
                this.disabledPlanets.add(ResourceLocation.fromNamespaceAndPath("ad_extendra", "b"));
        }
    }
}

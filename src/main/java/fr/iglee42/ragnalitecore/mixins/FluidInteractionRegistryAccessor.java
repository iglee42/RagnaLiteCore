package fr.iglee42.ragnalitecore.mixins;

import net.minecraftforge.fluids.FluidInteractionRegistry;
import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

@Mixin(value = FluidInteractionRegistry.class, remap = false)
public interface FluidInteractionRegistryAccessor {

    @Accessor("INTERACTIONS")
    static Map<FluidType, List<FluidInteractionRegistry.InteractionInformation>> getInteractions() {
        throw new UnsupportedOperationException("This is a mixin accessor and should not be called directly.");
    }
}

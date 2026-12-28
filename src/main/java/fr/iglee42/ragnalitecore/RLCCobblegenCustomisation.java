package fr.iglee42.ragnalitecore;

import com.google.gson.*;
import fr.iglee42.ragnalitecore.mixins.FluidInteractionRegistryAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidInteractionRegistry;
import net.minecraftforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

@Mod.EventBusSubscriber(modid = RagnaLiteCore.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class RLCCobblegenCustomisation {

    public static Logger LOGGER = LoggerFactory.getLogger("RagnaLiteCobblegenCustomisation");

    private static boolean configLoaded = false;
    private static File configFile;

    public static List<Info> interactions = new ArrayList<>();

    @SubscribeEvent
    public static void onLoadComplete(FMLLoadCompleteEvent event){
        if (!configLoaded) {
            try { loadConfig();} catch (IOException e) {
                LOGGER.error("Failed to load config file", e);
            }
        }
        interactions.forEach(Info::addInteraction);
    }

   private static void loadConfig() throws IOException {
        configLoaded = true;
        configFile = new File(FMLPaths.CONFIGDIR.get().toFile(),"rmlite-cobblegen-customisation.json");
        if (configFile.exists()){
            JsonObject config = new Gson().fromJson(new FileReader(configFile),JsonObject.class);
            if (config.has("interactions") && config.get("interactions").isJsonArray()){
                JsonArray interactionsArray = config.get("interactions").getAsJsonArray();
                for (int i = 0; i < interactionsArray.size(); i++) {
                    JsonElement element = interactionsArray.get(i);
                    try {
                        if (!element.isJsonObject()) throw new JsonParseException("Interaction is not a JSON object");
                        JsonObject interactionObj = element.getAsJsonObject();
                        if (!interactionObj.has("source") || !interactionObj.get("source").isJsonPrimitive() || !interactionObj.get("source").getAsJsonPrimitive().isString()) throw new JsonParseException("Interaction does not have a valid 'source' field");

                        ResourceLocation sourceFluidId = ResourceLocation.tryParse(interactionObj.get("source").getAsString());
                        if (sourceFluidId == null)
                            throw new JsonParseException("Interaction has an invalid 'source' fluid ID");
                        Fluid sourceFluid = BuiltInRegistries.FLUID.get(sourceFluidId);
                        if (sourceFluid == Fluids.EMPTY)
                            throw new JsonParseException(sourceFluidId + " is not a valid fluid type");

                        if (!interactionObj.has("flowing") || !interactionObj.get("flowing").isJsonPrimitive() || !interactionObj.get("flowing").getAsJsonPrimitive().isString()) throw new JsonParseException("Interaction does not have a valid 'flowing' field");
                        ResourceLocation flowingFluidId = ResourceLocation.tryParse(interactionObj.get("flowing").getAsString());
                        if (flowingFluidId == null)
                            throw new JsonParseException("Interaction has an invalid 'flowing' fluid ID");
                        Fluid flowingFluid = BuiltInRegistries.FLUID.get(flowingFluidId);
                        if (flowingFluid == Fluids.EMPTY)
                            throw new JsonParseException(flowingFluidId + " is not a valid fluid type");

                        if (!interactionObj.has("output") || !interactionObj.get("output").isJsonPrimitive() || !interactionObj.get("output").getAsJsonPrimitive().isString()) throw new JsonParseException("Interaction does not have a valid 'output' field");
                        ResourceLocation outputBlockId = ResourceLocation.tryParse(interactionObj.get("output").getAsString());
                        if (outputBlockId == null)
                            throw new JsonParseException("Interaction has an invalid 'output' block ID");
                        Block outputBlock = BuiltInRegistries.BLOCK.get(outputBlockId);
                        if (outputBlock == Blocks.AIR)
                            throw new JsonParseException(outputBlockId + " is not a valid block type and cannot be air");

                        Block belowBlock = Blocks.AIR;
                        if (interactionObj.has("below") && interactionObj.get("below").isJsonPrimitive() && interactionObj.get("below").getAsJsonPrimitive().isString()) {
                            ResourceLocation belowBlockId = ResourceLocation.tryParse(interactionObj.get("below").getAsString());
                            if (belowBlockId == null)
                                throw new JsonParseException("Interaction has an invalid 'below' block ID");
                            belowBlock = BuiltInRegistries.BLOCK.getOptional(belowBlockId).orElseThrow(()-> new JsonParseException(belowBlockId + " is not a valid block type"));
                        }

                        String biome = null;
                        if (interactionObj.has("biome") && interactionObj.get("biome").isJsonPrimitive() && interactionObj.get("biome").getAsJsonPrimitive().isString()) {
                            biome = interactionObj.get("biome").getAsString();
                            if (biome.split(":").length > 2)
                                throw new JsonParseException("Interaction has an invalid 'biome' ID");
                            if (biome.isEmpty()) biome = null;
                        }

                        ResourceLocation dimension = null;
                        if (interactionObj.has("dimension") && interactionObj.get("dimension").isJsonPrimitive() && interactionObj.get("dimension").getAsJsonPrimitive().isString()) {
                            dimension = ResourceLocation.tryParse(interactionObj.get("dimension").getAsString());
                            if (dimension == null)
                                throw new JsonParseException("Interaction has an invalid 'dimension' ID");
                        }

                        interactions.add(new Info(sourceFluid, flowingFluid, belowBlock, outputBlock, biome, dimension));
                        LOGGER.info("Loaded interaction: {} + {} -> {} (below: {}, biome: {}, dimension: {})", sourceFluidId, flowingFluidId, outputBlockId, BuiltInRegistries.BLOCK.getKey(belowBlock), biome, dimension);

                    } catch (Exception e){
                        LOGGER.warn("Failed to parse interaction at index {}, skipping", i, e);
                    }
                }
            }
        } else {
            JsonObject config = new JsonObject();
            config.add("interactions",new JsonArray());
            FileWriter writer = new FileWriter(configFile);
            writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(config));
            writer.close();
        }
    }

    private static boolean checkTransformation(Level level, BlockPos pos, Info info){
        boolean dimensionValid = info.dimension() == null || level.dimension().location().equals(info.dimension());
        boolean biomeValid = info.biome() == null || isBiomeValid(level,pos,info.biome());
        boolean belowValid = info.below() == Blocks.AIR || level.getBlockState(pos.below()).is(info.below());
        return dimensionValid && biomeValid && belowValid;
    }

    private static boolean isBiomeValid(Level level, BlockPos pos, String wanted){
        Holder<Biome> biome = level.getBiome(pos);
        if (wanted.startsWith("#")) return biome.tags().anyMatch(t-> ("#"+t.location()).equals(wanted));
        ResourceLocation wantedBiome = ResourceLocation.tryParse(wanted);
        if (wantedBiome == null) return false;
        return biome.is(wantedBiome);
    }

    public record Info(Fluid source, Fluid flowing, Block below, Block output, @Nullable String biome, @Nullable ResourceLocation dimension){
        synchronized void addInteraction(){
            FluidInteractionRegistryAccessor.getInteractions().computeIfAbsent(
                    source.getFluidType(),
                    k -> new ArrayList<>()
            ).add(0,
                    new FluidInteractionRegistry.InteractionInformation(
                            (level, pos, side, state)-> !state.isSource() && level.getFluidState(side).getFluidType().equals(flowing.getFluidType()) && checkTransformation(level, pos, this),
                            output.defaultBlockState()
                    )
            );
        }
    }



}

package fr.iglee42.ragnalitecore;

import com.drd.ad_extendra.common.blocks.CustomSlidingDoorBlock;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import fr.iglee42.ragnalitecore.rift.RiftingBlock;
import fr.iglee42.ragnalitecore.rift.RiftingBlockEntity;
import fr.iglee42.ragnalitecore.slidingDoor.RMLSlidingDoor;
import fr.iglee42.ragnalitecore.slidingDoor.RMLSlidingDoorBE;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class RLCBlocks {

    public static final ResourcefulRegistry<Block> BLOCKS = ResourcefulRegistries.create(BuiltInRegistries.BLOCK, RagnaLiteCore.MODID);
    public static final ResourcefulRegistry<Block> SLIDING_DOORS = ResourcefulRegistries.create(BLOCKS);
    public static final ResourcefulRegistry<BlockEntityType<?>> BLOCK_ENTITIES = ResourcefulRegistries.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, RagnaLiteCore.MODID);

    public static final RegistryEntry<RiftingBlock> RIFTING_BLOCK = BLOCKS.register("rifting_block", () -> new RiftingBlock(Block.Properties.copy(Blocks.BEACON)));
    public static final RegistryEntry<BlockItem> RIFTING_BLOCK_ITEM = RLCItems.ITEMS.register("rifting_block", () -> new BlockItem(RIFTING_BLOCK.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryEntry<BlockEntityType<RiftingBlockEntity>> RIFTING_BLOCK_ENTITY = BLOCK_ENTITIES.register("rifting_block", () -> BlockEntityType.Builder.of(RiftingBlockEntity::new, RIFTING_BLOCK.get()).build(null));

    public static final RegistryEntry<RMLSlidingDoor> MERCURIUM_SLIDING_DOOR = registerSlidingDoor("mercurium_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> CERSIUM_SLIDING_DOOR = registerSlidingDoor("cersium_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> ERISIUM_SLIDING_DOOR = registerSlidingDoor("erisium_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> GONGGONERITE_SLIDING_DOOR = registerSlidingDoor("gonggonerite_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> HAUMEALIUM_SLIDING_DOOR = registerSlidingDoor("haumealium_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> MAKELYTE_SLIDING_DOOR = registerSlidingDoor("makelyte_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<RMLSlidingDoor> QUAOLITE_SLIDING_DOOR = registerSlidingDoor("quaolite_sliding_door", MapColor.COLOR_GRAY, 5, 5, SoundType.METAL);
    public static final RegistryEntry<BlockEntityType<RMLSlidingDoorBE>> SLIDING_DOOR_BE = BLOCK_ENTITIES.register(
            "sliding_door",
            () -> createBlockEntityType(
                    RMLSlidingDoorBE::new,
                    SLIDING_DOORS));


    private static RegistryEntry<RMLSlidingDoor> registerSlidingDoor(String name, MapColor mapColor, int hardness, int resistance, SoundType sound) {
        RegistryEntry<RMLSlidingDoor> toReturn = SLIDING_DOORS.register(name, () -> new RMLSlidingDoor(BlockBehaviour.Properties.copy(Blocks.IRON_DOOR)
                .mapColor(mapColor)
                .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(sound)));
        registerSlidingDoorItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryEntry<Item> registerSlidingDoorItem(String name, RegistryEntry<T> block) {
        return RLCItems.SLIDING_DOORS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static <E extends BlockEntity> BlockEntityType<E> createBlockEntityType(BlockEntityType.BlockEntitySupplier<E> factory, ResourcefulRegistry<Block> registry) {
        return BlockEntityType.Builder.of(factory,
                        registry.stream()
                                .map(RegistryEntry::get)
                                .toArray(Block[]::new))
                .build(null);
    }


}

package fr.iglee42.ragnalitecore.slidingDoor;

import earth.terrarium.adastra.common.blocks.SlidingDoorBlock;
import earth.terrarium.adastra.common.blocks.properties.SlidingDoorPartProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RMLSlidingDoor extends SlidingDoorBlock {
    public RMLSlidingDoor(Properties properties) {
        super(properties);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ((SlidingDoorPartProperty)state.getValue(SlidingDoorBlock.PART)).equals(SlidingDoorPartProperty.BOTTOM) ? new RMLSlidingDoorBE(pos, state) : null;
    }
}

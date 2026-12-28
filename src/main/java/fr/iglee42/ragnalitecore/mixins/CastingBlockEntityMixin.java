package fr.iglee42.ragnalitecore.mixins;

import fr.iglee42.ragnalitecore.RLCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import slimeknights.tconstruct.shared.block.entity.TableBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.CastingBlockEntity;

@Mixin(value = CastingBlockEntity.class, remap = true)
public abstract class CastingBlockEntityMixin extends TableBlockEntity {

    public CastingBlockEntityMixin(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state, Component name, int inventorySize) {
        super(tileEntityTypeIn, pos, state, name, inventorySize);
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/smeltery/block/entity/CastingBlockEntity;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 1), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void rml$useCastDurabilitySwitch(Level level, BlockPos pos, CallbackInfo ci, FluidStack currentFluid, boolean consumed, ItemStack output){
        if (!consumed)
            rml$useCastDurability(level, pos, true);
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/smeltery/block/entity/CastingBlockEntity;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 3), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void rml$useCastDurability(Level level, BlockPos pos, CallbackInfo ci, FluidStack currentFluid, boolean consumed, ItemStack output){
        if (!consumed)
            rml$useCastDurability(level, pos, false);
    }

    @Unique
    private void rml$useCastDurability(Level level, BlockPos pos, boolean switchSlot){
        ItemStack cast = getItem(switchSlot ? 1 : 0);
        int insertSlot = switchSlot ? 1 : 0;
        if (cast.isEmpty()) return;
        if (!cast.is(RLCTags.Items.CASTING_DAMAGE)) return;
        if (!cast.isDamageableItem()) return;
        boolean broken = cast.hurt(1, level.getRandom(), null);

        if (broken) {
            setItem(insertSlot, ItemStack.EMPTY);
            level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

}

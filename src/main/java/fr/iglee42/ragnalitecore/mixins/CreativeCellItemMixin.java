package fr.iglee42.ragnalitecore.mixins;

import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.storage.AEKeyFilter;
import appeng.core.definitions.AEItems;
import appeng.items.contents.CellConfig;
import appeng.items.storage.CreativeCellItem;
import appeng.util.ConfigInventory;
import me.ramidzkh.mekae2.AMItems;
import me.ramidzkh.mekae2.ae2.MekanismKeyType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CreativeCellItem.class, remap = false)
public class CreativeCellItemMixin {

    @Redirect(method = "getConfigInventory", at = @At(value = "INVOKE", target = "Lappeng/items/contents/CellConfig;create(Lnet/minecraft/world/item/ItemStack;)Lappeng/util/ConfigInventory;"))
    private ConfigInventory rml$inventoryForType(ItemStack is){
        if (AEItems.ITEM_CELL_CREATIVE.isSameAs(is))
            return CellConfig.create(AEKeyType.items().filter(), is);
        if (AEItems.FLUID_CELL_CREATIVE.isSameAs(is))
            return CellConfig.create(AEKeyType.fluids().filter(), is);
        if (is.is(AMItems.CHEMICAL_CELL_CREATIVE.get()))
            return CellConfig.create(MekanismKeyType.TYPE.filter(), is);
        return CellConfig.create(AEKeyFilter.none(), is);
    }

}

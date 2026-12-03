package defeatedcrow.dispenser.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import defeatedcrow.dispenser.DispenseBonemeal;
import defeatedcrow.dispenser.DispenseShears;
import defeatedcrow.dispenser.DispenserHervestDC;
import defeatedcrow.dispenser.ReplaceDispenseBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

@Mixin({ DispenserBlock.class })
public class DispenserMixin {

	@Inject(method = { "getDispenseMethod" }, at = { @At(value = "RETURN", ordinal = 0) }, cancellable = true, remap = true)
	public void hookDispenseMethod(ItemStack item, CallbackInfoReturnable<DispenseItemBehavior> callback) {
		DispenseItemBehavior behavior = callback.getReturnValue();
		DispenseItemBehavior next = behavior;

		if (isHarvestTool(item) && !(behavior instanceof ReplaceDispenseBehavior)) {
			next = new DispenseShears(behavior);
			//DispenserHervestDC.LOGGER.info("harvest tools");
		} else if (isBonemeal(item)) {
			next = new DispenseBonemeal(behavior);
			//DispenserHervestDC.LOGGER.info("bonemeal tools");
		}
		callback.setReturnValue(next);
	}

	private boolean isHarvestTool(ItemStack item) {
		if (item.isEmpty())
			return false;
		else
			return item.is(DispenserHervestDC.HARVEST_ITEMS);
	}

	private boolean isBonemeal(ItemStack item) {
		if (item.isEmpty())
			return false;
		else
			return item.is(DispenserHervestDC.BONEMEAL_ITEMS);
	}

}

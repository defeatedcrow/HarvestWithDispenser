package defeatedcrow.dispenser;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("dcs_dispenser")
public class DispenserHervestDC {
	public static final String MOD_ID = "dcs_dispenser";

	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static boolean loadedHaC = false;
	public static boolean loadedAgri = false;

	public static final TagKey<Item> HARVEST_ITEMS = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "harvest_items"));
	public static final TagKey<Item> HARVEST_T1 = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "harvest_items/harvest_items_t1"));
	public static final TagKey<Item> HARVEST_T2 = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "harvest_items/harvest_items_t2"));
	public static final TagKey<Item> HARVEST_T3 = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "harvest_items/harvest_items_t3"));
	public static final TagKey<Item> HARVEST_T4 = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "harvest_items/harvest_items_t4"));
	public static final TagKey<Item> BONEMEAL_ITEMS = TagKey.create(Registry.ITEM_REGISTRY, ResourceLocation.fromNamespaceAndPath(DispenserHervestDC.MOD_ID, "bonemeal_items"));

	public DispenserHervestDC(FMLJavaModLoadingContext context) {
		IEventBus bus = context.getModEventBus();
		bus.addListener(this::commonSetup);
	}

	public void commonSetup(FMLCommonSetupEvent event) {
		loadedHaC = ModList.get()
		    .isLoaded("dcs_climate");
		loadedAgri = ModList.get()
		    .isLoaded("agricraft");
	}

}

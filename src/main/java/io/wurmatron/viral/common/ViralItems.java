package io.wurmatron.viral.common;

import io.wurmatron.viral.Viral;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = Viral.MODID)
public class ViralItems {

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Viral.MODID);

    public static final RegistryObject<Item> SYRINGE_EMPTY = ITEMS.register("syringeempty", () -> new SyringeItem(new Item.Properties().setId(ITEMS.key("syringeempty")).stacksTo(8)));
    public static final RegistryObject<Item> SYRINGE_FILLED = ITEMS.register("syringefilled", () -> new SyringeItem(new Item.Properties().setId(ITEMS.key("syringefilled")).stacksTo(4)));
    public static final RegistryObject<Item> SYRINGE_CURE = ITEMS.register("syringecure", () -> new SyringeItem(new Item.Properties().setId(ITEMS.key("syringecure")).stacksTo(4)));
    public static final RegistryObject<Item> SYRINGE_IMMUNITY = ITEMS.register("syringeimmunity", () -> new SyringeItem(new Item.Properties().setId(ITEMS.key("syringeimmunity")).stacksTo(4).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> GLOWSTICK = ITEMS.register("glowstick", () -> new GlowstickItem(new Item.Properties().setId(ITEMS.key("glowstick")).stacksTo(1).durability(100)));
    public static final RegistryObject<Item> MOB_MASH = ITEMS.register("mobmash", () -> new Item(new Item.Properties().setId(ITEMS.key("mobmash"))));

    public static void register(BusGroup bus) {
        ITEMS.register(bus);
    }

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SYRINGE_EMPTY);
            event.accept(SYRINGE_FILLED);
            event.accept(SYRINGE_CURE);
            event.accept(SYRINGE_IMMUNITY);
            event.accept(GLOWSTICK);
            event.accept(MOB_MASH);
        }
    }
}

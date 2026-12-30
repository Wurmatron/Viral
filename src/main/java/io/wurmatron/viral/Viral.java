package io.wurmatron.viral;

import io.wurmatron.viral.common.ConfigHandler;
import io.wurmatron.viral.common.RepelEffect;
import io.wurmatron.viral.common.ViralItems;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Viral.MODID)
public class Viral {

    public static final String MODID = "viral";

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MODID);
    public static final RegistryObject<MobEffect> REPEL_EFFECT = EFFECTS.register("repel", () -> new RepelEffect(MobEffectCategory.BENEFICIAL, 0xc98fff));

    public Viral(FMLJavaModLoadingContext ctx) {
        BusGroup bus = ctx.getModBusGroup();
        ViralItems.register(bus);
        EFFECTS.register(bus);
        ctx.registerConfig(ModConfig.Type.COMMON, ConfigHandler.SPEC, "viral.toml");
    }
}

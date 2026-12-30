package com.softrains;

import com.softrains.command.SoftRainsCommand;
import com.softrains.radiation.RadPillItem;
import com.softrains.radiation.Radiation;
import com.softrains.world.DeadCityFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SoftRains.MODID)
public class SoftRains {
    public static final String MODID = "softrains";

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MODID);

    public static final DeferredHolder<Feature<?>, DeadCityFeature> DEAD_CITY =
            FEATURES.register("dead_city", () -> new DeadCityFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<RadPillItem> RAD_PILL =
            ITEMS.registerItem("rad_pill", RadPillItem::new, new Item.Properties().stacksTo(16));

    public SoftRains(IEventBus modBus) {
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener(Radiation::tick);
        FEATURES.register(modBus);
        NeoForge.EVENT_BUS.addListener(SoftRainsCommand::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}

package io.github.nprokudin228_a11y.dhelper;

import io.github.nprokudin228_a11y.dhelper.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DHelper.MOD_ID)
public class DHelper {
    public static final String MOD_ID = "dhelper";

    public DHelper() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        modBus.addListener(this::registerEntityAttributes);
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.DHELPER.get(), io.github.nprokudin228_a11y.dhelper.entity.DHelperEntity.createAttributes().build());
    }
}

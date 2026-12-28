package io.github.nprokudin228_a11y.dhelper.registry;

import io.github.nprokudin228_a11y.dhelper.DHelper;
import io.github.nprokudin228_a11y.dhelper.entity.DHelperEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DHelper.MOD_ID);

    public static final RegistryObject<EntityType<DHelperEntity>> DHELPER = ENTITY_TYPES.register(
            "dhelper",
            () -> EntityType.Builder.of(DHelperEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("dhelper")
    );

    private ModEntities() {}
}

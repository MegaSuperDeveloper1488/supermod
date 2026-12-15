package com.example.grinner;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GrinnerMod {
    public static final String MODID = "grinner";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<GrinnerEntity>> GRINNER = ENTITIES.register("grinner",
            () -> EntityType.Builder.of(GrinnerEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.95F).clientTrackingRange(10).build("grinner"));

    public static final DeferredItem<Item> SPAWN_EGG = ITEMS.register("grinner_spawn_egg",
            () -> new DeferredSpawnEggItem(GRINNER, 0x4a382a, 0xe8dcc0, new Item.Properties()));

    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT = sound("ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAR = sound("roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASE = sound("chase");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = sound("hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = sound("death");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(MODID, name)));
    }

    /** Вызывается один раз из конструктора главного класса вашего мода. */
    public static void register(IEventBus bus) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(com.example.grinner.client.ClientSetup::renderers);
        }
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) ->
                e.put(GRINNER.get(), GrinnerEntity.createAttributes().build()));
        bus.addListener((RegisterSpawnPlacementsEvent e) -> e.register(GRINNER.get(),
                SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GrinnerEntity::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(SPAWN_EGG.get());
        });
    }
}

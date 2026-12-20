//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common;

import blockdelta.client.render.MaterialDefinitionRegistry;
import blockdelta.common.config.ConfigurationStore;
import blockdelta.common.medical.MedicalItem;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.ServerAnimationRequests;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponItem;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class BlockDeltaMod implements ModInitializer {
  public static final Set<Identifier> identifiers;
  public static Item item;
  public static final Map<String, Item> itemByName;

  static {
    itemByName = new LinkedHashMap<String, Item>();
    identifiers = new HashSet<Identifier>();
  }

  public void onInitialize() {
    ConfigurationStore.initialize(
        ((FabricLoader.getInstance()).getConfigDir()).resolve("blockdelta-settings.json"));
    ServerAnimationRequests.registerNetworking();
    for (final MedicalItemType medicalItemType : MedicalItemType.values()) {
      final ResourceKey create =
          ResourceKey.create(
              (ResourceKey) Registries.ITEM, Identifier.parse((medicalItemType).identifier()));
      (BlockDeltaMod.itemByName)
          .put(
              (medicalItemType).identifier(),
              (Item)
                  Registry.register(
                      (Registry) BuiltInRegistries.ITEM,
                      create,
                      (Object)
                          new MedicalItem(medicalItemType, (new Item.Properties()).setId(create))));
    }
    registerSound(Identifier.parse("blockdelta:player.punch"));
    registerSound(Identifier.parse("blockdelta:player.punch.remote"));
    final MedicalItemType[] values2 = MedicalItemType.values();
    for (int length2 = values2.length, j = 0; j < length2; ++j) {
      final MedicalItemType medicalItemType2 = values2[j];
      final Iterator<String> iterator = (List.of("start", "loop", "end")).iterator();
      while ((iterator).hasNext()) {
        registerSound(
            Identifier.parse(((medicalItemType2).identifier() + "." + (iterator).next())));
      }
    }
    final Iterator<WeaponDefinition> iterator2 = (WeaponRegistry.weapons).iterator();
    while ((iterator2).hasNext()) {
      final WeaponDefinition weaponDefinition = (iterator2).next();
      final ResourceKey create2 =
          ResourceKey.create(
              (ResourceKey) Registries.ITEM, Identifier.parse((weaponDefinition).identifier()));
      (BlockDeltaMod.itemByName)
          .put(
              (weaponDefinition).identifier(),
              (Item)
                  Registry.register(
                      (Registry) BuiltInRegistries.ITEM,
                      create2,
                      (Object)
                          new WeaponItem(
                              weaponDefinition, (new Item.Properties()).setId(create2))));
      registerWeapon(weaponDefinition);
    }
    final ResourceKey create3 =
        ResourceKey.create((ResourceKey) Registries.ITEM, Identifier.parse("blockdelta:tab_icon"));
    BlockDeltaMod.item =
        (Item)
            Registry.register(
                (Registry) BuiltInRegistries.ITEM,
                create3,
                (Object) new Item((new Item.Properties()).setId(create3)));
    Registry.register(
        (Registry) BuiltInRegistries.CREATIVE_MODE_TAB,
        Identifier.parse("blockdelta:items"),
        (Object)
            ((((FabricCreativeModeTab.builder())
                            .title((Component) Component.translatable("itemGroup.blockdelta")))
                        .icon((Supplier) (() -> new ItemStack((ItemLike) BlockDeltaMod.item))))
                    .displayItems(
                        ((itemDisplayParameters, output) ->
                            (MaterialDefinitionRegistry.MATERIAL_ASSET_IDS)
                                .forEach(s ->
                                    (output)
                                        .accept(
                                            (ItemLike)
                                                (BlockDeltaMod.itemByName)
                                                    .get("blockdelta:" + s))))))
                .build());
  }

  private static void registerSound(final Identifier identifier) {
    if ((BlockDeltaMod.identifiers).add(identifier)) {
      Registry.register(
          (Registry) BuiltInRegistries.SOUND_EVENT,
          identifier,
          (Object) SoundEvent.createVariableRangeEvent(identifier));
    }
  }

  private static void registerWeapon(final WeaponDefinition weaponDefinition) {
    final Iterator<String> iterator = ((weaponDefinition).soundEvents()).iterator();
    while ((iterator).hasNext()) {
      registerSound(Identifier.parse((iterator).next()));
    }
  }
}

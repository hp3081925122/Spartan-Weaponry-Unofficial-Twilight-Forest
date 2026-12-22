package com.hp.spartantwilight;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI;
import org.xiyu.spartanweaponryunofficial.api.SpartanWeaponryAPI.WeaponItemType;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import org.xiyu.spartanweaponryunofficial.api.WeaponTraits;
import org.xiyu.spartanweaponryunofficial.api.tags.ModWeaponTraitTags;
import org.xiyu.spartanweaponryunofficial.api.trait.WeaponTrait;
import org.xiyu.spartanweaponryunofficial.init.ModCreativeTabs;
import org.xiyu.spartanweaponryunofficial.init.ModEnchantments;
import twilightforest.util.TFToolMaterials;

@Mod(Spartantwilight.MOD_ID)
public final class Spartantwilight {
    public static final String MOD_ID = "spartantwilight";
    private final DeferredRegister.Items items = DeferredRegister.createItems(MOD_ID);
    private final Map<String, Weapon> weapons = new LinkedHashMap<>();
    private record Weapon(String material, WeaponItemType type, DeferredItem<Item> item) {}

    public Spartantwilight(IEventBus bus) {
        SpartanWeaponryAPI.assertAPIVersion(MOD_ID, 15);
        DeferredRegister<WeaponTrait> traits = DeferredRegister.create(WeaponTraits.REGISTRY_KEY, MOD_ID);
        traits.register("armored_damage_bonus", () -> new TwilightTrait(false));
        traits.register("blazing", () -> new TwilightTrait(true));
        traits.register(bus);
        var pole = items.register("blaze_pole", () -> new Item(new Item.Properties()));
        addSet("ironwood", TFToolMaterials.IRONWOOD);
        addSet("fiery", TFToolMaterials.FIERY);
        addSet("steeleaf", TFToolMaterials.STEELEAF);
        addSet("knightmetal", TFToolMaterials.KNIGHTMETAL);
        items.register(bus);
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
        tabs.register(MOD_ID, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.spartantwilight"))
                .icon(() -> new ItemStack(weapons.get("knightmetal_battleaxe").item.get()))
                .displayItems((parameters, output) -> {
                    output.accept(pole.get());
                    weapons.values().stream().sorted(java.util.Comparator.comparing(Weapon::type))
                            .forEach(weapon -> output.accept(displayStack(parameters, weapon)));
                })
                .withTabsBefore(ModCreativeTabs.MODDED.getKey())
                .withTabsAfter(ModCreativeTabs.ARROWS_BOLTS.getKey())
                .build());
        tabs.register(bus);
        bus.addListener(this::components);
        NeoForge.EVENT_BUS.addListener(TwilightTrait::onArrowHit);
    }

    private void addSet(String name, Tier tier) {
        WeaponMaterial material = WeaponMaterial.builder(name, MOD_ID)
                .tier(tier)
                .repairTag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/" + name)))
                .traitsTag(ModWeaponTraitTags.create(MOD_ID, name)).build();
        for (WeaponItemType type : WeaponItemType.values()) {
            String id = name + "_" + type.getSerializedName();
            var item = items.register(id, () -> SpartanWeaponryAPI.createWeapon(type, material));
            weapons.put(id, new Weapon(name, type, item));
        }
    }

    private void components(ModifyDefaultComponentsEvent event) {
        for (Weapon weapon : weapons.values()) {
            if (weapon.material.equals("fiery")) {
                event.modify(weapon.item.get(), patch -> patch.set(DataComponents.RARITY, Rarity.UNCOMMON)
                        .set(DataComponents.FIRE_RESISTANT, Unit.INSTANCE));
            }
        }
    }

    // 保持创造栏和配方产物的初始附魔一致，普通指令取出的基础物品不强制附魔。
    private static ItemStack displayStack(CreativeModeTab.ItemDisplayParameters parameters, Weapon weapon) {
        var stack = new ItemStack(weapon.item.get());
        boolean ironwood = weapon.material.equals("ironwood");
        if (!ironwood && !weapon.material.equals("steeleaf")) return stack;
        var registry = parameters.holders().lookupOrThrow(Registries.ENCHANTMENT);
        int level = ironwood ? 1 : 2;
        switch (weapon.type.getWeaponType()) {
            case MELEE -> {
                stack.enchant(registry.getOrThrow(ironwood ? Enchantments.KNOCKBACK : Enchantments.LOOTING), level);
                if (weapon.type == WeaponItemType.BATTLEAXE) {
                    stack.enchant(registry.getOrThrow(ironwood ? Enchantments.FORTUNE : Enchantments.EFFICIENCY), level);
                }
            }
            case THROWING -> stack.enchant(registry.getOrThrow(ironwood ? ModEnchantments.PROPEL : ModEnchantments.LUCKY_THROW), level);
            case RANGED -> {
                if (ironwood && weapon.type == WeaponItemType.LONGBOW) {
                    stack.enchant(registry.getOrThrow(Enchantments.PUNCH), level);
                } else if (!ironwood && weapon.type == WeaponItemType.HEAVY_CROSSBOW) {
                    stack.enchant(registry.getOrThrow(Enchantments.QUICK_CHARGE), level);
                }
            }
        }
        return stack;
    }
}

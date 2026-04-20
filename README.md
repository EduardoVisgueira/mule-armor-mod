# Mule Armor Mod

A Forge mod for Minecraft 1.18.2 that adds horse armor support to Mules. Vanilla Mules cannot equip armor despite sharing most of their code with Horses — this mod patches that behavior at the entity level using SpongePowered Mixin, without modifying any Minecraft source files.

## Features

- Mules can now equip all four types of vanilla horse armor (Leather, Iron, Gold, Diamond)
- Dyeable leather armor works correctly on Mules, including color rendering
- Armor is visually rendered on the Mule model using a custom render layer
- Armor data persists across server restarts via manual NBT serialization
- Equipping armor plays the vanilla horse armor sound
- Compatible with chest-equipped Mules — chest equipping logic is preserved

## Technical Details

- **Platform:** Forge `40.3.11`
- **Minecraft:** `1.18.2`
- **Java:** `17`
- **Mixin target:** `Mule` class
  - Overrides `canWearArmor()` and `isArmor()` to enable the armor slot
  - Overrides `updateContainerEquipment()` to map the inventory slot to the `CHEST` equipment slot
  - Overrides `mobInteract()` to handle equipping logic with correct priority (chest > armor > default)
  - Overrides `addAdditionalSaveData()` and `readAdditionalSaveData()` for NBT persistence
- **Render layer:** `MuleArmorLayer` extends `RenderLayer<Mule, ChestedHorseModel<Mule>>`, re-uses the vanilla `HorseModel` with `HORSE_ARMOR` geometry and handles RGB tinting for dyeable armor
- **Client registration:** `ClientEventSubscriber` registers the render layer via `EntityRenderersEvent.AddLayers`

## Building

```bash
./gradlew build
```

The output `.jar` will be in `build/libs/`.

## Project Context

Developed as a freelance project. The client wanted Mules to behave like Horses in terms of armor while keeping full compatibility with the existing Blue Skies modpack they were running.

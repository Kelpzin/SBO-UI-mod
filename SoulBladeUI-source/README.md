# SoulBladeUI 1.0.0 (Minecraft 1.20.1, Forge 47.4.28, Java 17)

**Status: source only. It has never been compiled against Minecraft or run.**

## Build
- GitHub: push this folder as a repository root; the `build` workflow uploads the jar as an artifact.
- Local: install JDK 17 and Gradle 8.8, run `gradle build`; the jar lands in `build/libs/`. `gradle runClient` starts a test client.

## Install
Put the jar in the client's `mods/` folder. SAO Cardinal 5.1.0 is optional. Nothing is needed on the server.

## Controls
- ESC → SAO menu → "Soul Blade Online". Y (configurable) opens the dashboard directly.
- The inventory key opens the Soul Blade inventory (switch off in Settings; creative is untouched).

## Test checklist
1. Client starts with and without SAO Cardinal.
2. ESC shows the new SAO entry once, also after reopening; the original entries still work.
3. Inventory: drag, shift-click, right-click split, Q drop, number-key swap, drop outside, crafting.
4. Close the screen, open a chest, then creative mode: slot positions must be normal.
5. GUI scales 1-4 and a shader pack.

## Compatibility and limits
- The SAO entry uses reflection on 5.1.0 internals; if they change, it logs an error and Y still works.
- Mods that add buttons to the vanilla `InventoryScreen` (e.g. Curios) won't show them. Extra slots added
  to `InventoryMenu` are shown, up to 18; dedicated Curios slots are not integrated. No recipe book.
- Skills, classes, quests, guild and professions show "not available". Mana and RPG attributes appear only
  if another mod exposes them as synced attributes.
- Rarity: `RarityApi.registerProvider`, item tags `soulbladeui:rarity/<name>`, else vanilla rarity.
- New modules: `ModuleRegistry.register(id, supplier)` plus icon and lang keys.

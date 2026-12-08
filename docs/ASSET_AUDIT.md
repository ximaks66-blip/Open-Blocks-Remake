# Asset Audit — OpenBlocks (1.12.2 Reference -> 1.21.1 NeoForge)

> Audited from `_reference/OpenBlocks-1.12.2/src/main/resources/assets/openblocks/` and `_reference/OpenBlocks-1.12.2/src/main/java/openblocks/client/`.
> Reference code and assets are **read-only specifications**; nothing from `_reference/` is copied blindly into `src/`.

## Summary Counts

| Category | 1.12.2 Count | Notes for 1.21.1 Port |
| --- | ---: | --- |
| Block textures (`textures/blocks/`) | 127 files (123 `.png`, 4 `.png.mcmeta`) | Must migrate path to `textures/block/` |
| Item textures (`textures/items/`) | 87 files (83 `.png`, 4 `.png.mcmeta`) | Must migrate path to `textures/item/` |
| Model / GUI / Misc textures | 25 `.png` files | `textures/models/` (22), `textures/gui/` (2), `textures/misc/` (1) |
| Sound files (`sounds/*.ogg`) | 28 `.ogg` files | Mapped via `sounds.json` (21 sound events) |
| Models (`models/`) | 133 files | 74 `models/block/*` (incl. `piggy.obj` + `.mtl`), 59 `models/item/*` |
| Armatures & ASMs | 9 `.json` files | 7 `armatures/block/`, 2 `asms/block/` (Forge 1.12 animation system — removed in 1.21.1; replace with `BlockEntityRenderer` / Blockbench) |
| Blockstates (`blockstates/`) | 48 `.json` files | Regenerate via `ModBlockStateProvider` (DataGen) |

---

## 1. Texture Inventory & 1.21.1 Path Migration

> [!IMPORTANT]
> Minecraft 1.13+ flattened `textures/blocks/` -> `textures/block/` and `textures/items/` -> `textures/item/`. All texture references in models, DataGen, and fluid definitions MUST use singular `block/` and `item/` paths.

### 1.1 Block Textures (`textures/blocks/` -> `textures/block/`) — 127 files

1. `auto_anvil.png`
2. `auto_anvil_bottom.png`
3. `auto_anvil_down.png`
4. `auto_anvil_long_side.png`
5. `auto_anvil_short_side.png`
6. `auto_anvil_top.png`
7. `auto_anvil_up.png`
8. `auto_enchantment_table.png`
9. `auto_enchantment_table_bottom.png`
10. `auto_enchantment_table_top.png` (+ `.png.mcmeta`)
11. `beartrap.png`
12. `block_breaker_active.png`
13. `block_breaker_back.png`
14. `block_breaker_inactive.png`
15. `block_breaker_side.png`
16. `block_placer_back.png`
17. `block_placer_front.png`
18. `block_placer_side.png`
19. `cannon.png`
20. `canvas.png`
21. `canvas_glass.png`
22. `crayon_block.png`
23. `crayon_half_panel.png`
24. `crayon_panel.png`
25. `digital_fuse_0.png` .. `digital_fuse_7.png` (8 files)
26. `digital_fuse_side.png`
27. `donation_station.png`
28. `drawing_table.png`
29. `drawing_table_front.png`
30. `drawing_table_top.png`
31. `drop_inverted.png`
32. `egg.png`
33. `elevator.png`
34. `elevator_rot.png`
35. `fan_blades.png`
36. `fan_frame.png`
37. `flag.png`
38. `flagpole.png`
39. `grave_back.png`
40. `grave_base.png`
41. `grave_front.png`
42. `guide.png`
43. `guide_center_ender.png`
44. `guide_center_normal.png`
45. `guide_new.png`
46. `guide_side.png`
47. `guide_side_new.png`
48. `guide_top.png`
49. `guide_top_new.png`
50. `guide2.png`
51. `heal.png`
52. `item_dropper.png`
53. `item_dropper_front.png`
54. `ladder.png`
55. `light_box.png`
56. `light_box_back.png`
57. `magnet_upgrade.png`
58. `paint_can_bottom.png`
59. `paint_can_front.png`
60. `paint_can_left.png`
61. `paint_can_right.png`
62. `paint_can_side.png`
63. `paint_can_side2.png`
64. `paint_can_top.png`
65. `paint_mixer.png`
66. `path.png`
67. `pencil_block.png`
68. `pencil_half_panel.png`
69. `pencil_panel.png`
70. `piggy1.png`
71. `piggy2.png`
72. `projector.png`
73. `projector_cone.png`
74. `projector_cone_grid.png`
75. `projector_spinner_1.png`
76. `projector_spinner_2.png`
77. `radio_back.png`
78. `radio_bottom.png`
79. `radio_front.png`
80. `radio_inside.png`
81. `radio_side.png`
82. `radio_top.png`
83. `rope_ladder.png`
84. `scaffolding.png`
85. `sky_inactive.png` (+ `.png.mcmeta`)
86. `sponge.png`
87. `sprinkler.png`
88. `sprinkler_particles.png`
89. `tank.png`
90. `target_back.png`
91. `target_front.png`
92. `target_leg.png`
93. `trophy.png`
94. `vacuum_hopper.png`
95. `vacuum_hopper_body.png`
96. `vacuum_hopper_both.png`
97. `vacuum_hopper_fluids.png`
98. `vacuum_hopper_items.png`
99. `village_back.png`
100. `village_back_active.png`
101. `village_bottom.png`
102. `village_front.png`
103. `village_highlighter.png`
104. `village_side.png`
105. `village_side_active.png`
106. `village_top.png`
107. `wallpaper.png`
108. `xp_bottler_back.png`
109. `xp_bottler_bottom.png`
110. `xp_bottler_front.png`
111. `xp_bottler_sides.png`
112. `xp_bottler_top.png`
113. `xp_drain.png`
114. `xp_juice_flowing.png` (+ `.png.mcmeta`)
115. `xp_juice_still.png` (+ `.png.mcmeta`)
116. `xp_shower.png`

### 1.2 Item Textures (`textures/items/` -> `textures/item/`) — 87 files

1. `assistant_base.png`
2. `assistant_cartographer.png`
3. `beam.png`
4. `blank.png`
5. `blood_sample.png`
6. `crane_backpack.png`
7. `crane_engine.png`
8. `crane_magnet.png`
9. `crane_state_idle.png`
10. `crayon_1.png`, `crayon_2.png`
11. `cursor.png`
12. `dev_full.png`
13. `dev_null.png`
14. `dev_zero_over_zero.png`
15. `empty_map.png`
16. `epic_eraser.png`
17. `glasses_admin.png`, `glasses_crayon.png`, `glasses_pencil.png`, `glasses_technicolor.png`
18. `glider_wing.png`
19. `golden_eye.png`
20. `hang_glider.png`
21. `height_map.png` (+ `.png.mcmeta`)
22. `info_book.png`
23. `line.png`
24. `luggage.png`
25. `manipulator_base.png`
26. `manipulator_lift_down.png` (+ `.png.mcmeta`), `manipulator_lift_idle.png`, `manipulator_lift_up.png` (+ `.png.mcmeta`)
27. `manipulator_magnet_detected.png` (+ `.png.mcmeta`), `manipulator_magnet_idle.png`, `manipulator_magnet_locked.png`
28. `map_controller.png`, `map_memory.png`
29. `overlay_block.png`, `overlay_half.png`, `overlay_inverted_block.png`, `overlay_inverted_half.png`, `overlay_inverted_panel.png`, `overlay_inverted_stairs.png`, `overlay_panel.png`, `overlay_stairs.png`
30. `paintbrush.png`, `paintbrush_handle.png`, `paintbrush_paint.png`
31. `pedometer_moving.png` (+ `.png.mcmeta`), `pedometer_still.png`
32. `pencil.png`
33. `pointer.png`
34. `sketching_pencil.png`
35. `sleeping_bag.png`
36. `slimeoff.png`, `slimeon.png`
37. `sonic_glasses.png`
38. `sound_click.png`, `sound_fizz.png`, `sound_frame.png`, `sound_generic.png`, `sound_liquid.png`, `sound_mob_death.png`, `sound_mob_friendly.png`, `sound_mob_hostile.png`, `sound_mob_hurt.png`, `sound_mob_unknown.png`, `sound_note.png`, `sound_player.png`, `sound_portal.png`, `sound_rain.png`, `sound_unknown.png`
39. `sponge_on_a_stick.png`
40. `squeegee.png`
41. `stencil.png`
42. `syringe.png`
43. `tuned_crystal_1.png`, `tuned_crystal_2.png`
44. `wallpaper.png`
45. `wrench.png`
46. `xp_bucket.png`
47. `yum_yum.png`

### 1.3 GUI, Misc & Model Textures — 25 files

- `textures/gui/`: `bookimage.png`, `projector.png`
- `textures/misc/`: `glasses_obsidian.png`
- `textures/models/`: `block_frame.png`, `cannon.png`, `cartographer.png`, `crane.png`, `glasses.png`, `glasses_admin.png`, `glasses_crayon.png`, `glasses_crayon_overlay.png`, `glasses_pencil.png`, `glasses_technicolor.png`, `hang_glider.png`, `king-ish.png`, `luggage.png`, `luggage_normal_body.png`, `luggage_normal_leg.png`, `luggage_special.png`, `luggage_special_body.png`, `luggage_special_leg.png`, `magnet.png`, `ore_crusher.png`, `paint_mixer.png`, `sleeping_bag.png`

---

## 2. Sound Inventory & Legal / CC-BY Review

`sounds.json` contains **21 sound events** referencing **28 `.ogg` files** under `assets/openblocks/sounds/`.
No inline license headers or attribution comments exist inside `sounds.json` or the source tree for individual `.ogg` assets (the repository ships only the root MIT `LICENSE`). Because OpenBlocks historically sourced several sound effects from third-party libraries (e.g., Freesound / public-domain / CC-BY recordings), **every `.ogg` asset below MUST undergo provenance verification or clean-room replacement before release**.

| Sound Event (`sounds.json`) | `.ogg` File(s) | Legal / Provenance Status |
| --- | --- | --- |
| `elevator.activate` | `teleport.ogg` | **Needs Legal / CC-BY Check** |
| `cannon.activate` | `cannon.ogg` | **Needs Legal / CC-BY Check** |
| `radio.activate` | `radio.ogg` | **Needs Legal / CC-BY Check** |
| `bottler.signal` | `fill.ogg` | **Needs Legal / CC-BY Check** |
| `crayon.place` | `draw1.ogg`, `draw2.ogg`, `draw3.ogg`, `draw4.ogg` | **Needs Legal / CC-BY Check** |
| `target.open` | `open.ogg` | **Needs Legal / CC-BY Check** |
| `target.close` | `close.ogg` | **Needs Legal / CC-BY Check** |
| `beartrap.open` | `beartrapopen.ogg` | **Needs Legal / CC-BY Check** |
| `beartrap.close` | `beartrapclose.ogg`, `beartrapcloseb.ogg` | **Needs Legal / CC-BY Check** |
| `luggage.eat.item` | `chomp.ogg` | **Needs Legal / CC-BY Check** |
| `luggage.eat.food` | `slowpokenom.ogg` | **Needs Legal / CC-BY Check** |
| `luggage.walk` | `feet.ogg` | **Needs Legal / CC-BY Check** |
| `slimalyzer.signal` | `beep.ogg` | **Needs Legal / CC-BY Check** |
| `pedometer.use` | `beep.ogg` | **Needs Legal / CC-BY Check** |
| `squeegee.use` | `wipe.ogg` | **Needs Legal / CC-BY Check** |
| `best.feature.ever.fart` | `fart1.ogg`, `fart2.ogg`, `fart3.ogg`, `fart4.ogg` | **Needs Legal / CC-BY Check** |
| `annoying.mosquito` | `mosquito.ogg` | **Needs Legal / CC-BY Check** |
| `annoying.alarmclock` | `alarmclock.ogg` | **Needs Legal / CC-BY Check** |
| `annoying.vibrate` | `vibrate.ogg` | **Needs Legal / CC-BY Check** |
| `unused.mortar` | `mortar.ogg` | **Needs Legal / CC-BY Check** (likely unused) |
| `grave.rob` | `bwv565.ogg` | **Needs Legal / CC-BY Check** (Bach Toccata & Fugue recording — verify performer/recording license) |

---

## 3. Complex Models & Custom Renderers (Non-Simple-DataGen)

Simple full cubes (e.g., Elevator, Sponge, Path) and standard flat items can be generated via NeoForge DataGen (`ModBlockStateProvider` / `ModItemModelProvider`). The following blocks, items, and entities require **custom Blockbench JSON models, dynamic baked models, `LayerDefinition` entity models, or `BlockEntityRenderer` (BER)** in 1.21.1:

### 3.1 OBJ / External 3D Models
- **Piggy / Trophy OBJ** (`models/block/piggy.obj` + `piggy.mtl`): Requires NeoForge OBJ model loader or conversion to standard Blockbench/JSON model.

### 3.2 Animated / Multi-Part Blocks (1.12 Forge ASM/Armatures -> 1.21.1 `BlockEntityRenderer` or Blockbench)
- **Bear Trap** (`beartrap.json`, `armatures/block/beartrap.json`, `TileEntityBearTrapRenderer`): Animated jaw opening/closing; convert armature animation into `BlockEntityRenderer` + `LayerDefinition` or multi-state JSON model.
- **Fan** (`fan_frame.json`, `fan_blades.json`, `armatures/block/fan_blades.json`, `TileEntityFanRenderer`): Static frame JSON + spinning blades rendered in BER.
- **Sprinkler** (`sprinkler_static.json`, `sprinkler_moving.json`, `armatures/block/sprinkler_moving.json`, `TileEntitySprinklerRenderer`): Static base + rotating nozzle head in BER.
- **Paint Mixer** (`paint_mixer.json`, `paint_mixer_can.json`, `asms/block/paint_mixer.json`, `TileEntityPaintMixerRenderer`): Animated mixer arm/can.
- **Height Map Projector** (`projector_cone.json`, `projector_spinner.json`, `asms/block/projector.json`, `TileEntityProjectorRenderer`, `HeightMapRenderer`): Rotating spinner + rendered 3D terrain projection.
- **Flag** (`flag_ground.json`, `flag_wall.json`, `armatures/block/flag_ground.json`): Custom flag pole + dynamic color tinting.

### 3.3 Custom `BlockEntityRenderer` / Complex Dynamic Models
- **Tank** (`tank_empty.json`, `tank_frame_*.json`, `tank_fluid_0..16.json`, `TileEntityTankRenderer` + `tank/*` connection logic): Connected-texture frame + dynamic liquid column rendering.
- **Vacuum Hopper** (`vacuum_hopper_body.json` + `vacuum_hopper_{up,down,north,south,east,west}.json`): Multi-part directional I/O indicators (items/fluids/both) via multipart blockstate or custom model.
- **Grave** (`grave_ground.json`, `grave_free.json`, `TileEntityGraveRenderer`): Custom gravestone geometry + optional player skull/epitaph text.
- **Trophy** (`trophy_base.json`, `TileEntityTrophyRenderer`): Base pedestal + scaled living entity model rendered on top.
- **Item Cannon** (`ModelCannon.java`, `TileEntityCannonRenderer`): Custom Java `Model` (`LayerDefinition`) with pitch/yaw rotation.
- **Auto Enchantment Table** (`auto_enchantment_table.json`, `TileEntityAutoEnchantmentTableRenderer`): Floating rotating book BER.
- **Building Guide / Enhanced Building Guide** (`guide_inner.json`, `guide_marker.json`, `guide/*`): Translucent holographic block/shape projection in world space.
- **Sky Blocks** (`TileEntitySkyRenderer`, `SkyBlockRenderer`): Custom shader / skybox stencil rendering.
- **Canvas & Stencil System** (`BakedModelCanvas`, `ModelCanvas`, `StencilModelTransformer`): Dynamic baked model (`IDynamicBakedModel` in 1.21.1) with per-face color/stencil layers.
- **Golden Egg** (`egg.json`, `TileEntityGoldenEggRenderer`): Hatching animation / floating egg BER.
- **XP Drain / XP Shower** (`xp_drain.json`, `xp_shower.json`): Custom non-full-cube Blockbench JSON models (static, can be referenced by DataGen blockstates).
- **Big Button / Target** (`big_button_*.json`, `target_*.json`): Multi-state non-cube JSON models.

### 3.4 Custom Entity / Armor / Dynamic Item Models (`LayerDefinition` & `ItemOverrides`)
- **Luggage** (`ModelLuggage.java`, `EntityLuggageRenderer.java`): Animated walking chest entity (`LayerDefinition` + `EntityRenderer`).
- **Hang Glider** (`glider_wing.json`, `Model` / `EntityHangGliderRenderer.java`, `GliderPlayerRenderHandler.java`): Player pose/wing layer renderer when gliding.
- **Sleeping Bag** (`ModelSleepingBag.java`, `SleepingBagRenderHandler.java`): Player-in-bag render layer.
- **Sonic Glasses** (`ModelSonicGlasses.java` + HUD sound-wave overlay): Custom armor/head `LayerDefinition` + `ClientTickHandler` overlay.
- **Dev/Null** (`dev_null_2d*.json`, `dev_null_3d*.json`, `DevNullModel.java`): Custom item renderer / `ItemOverrides` showing contained item.
- **Crane / Mini Me / Cartographer** (`ModelCraneBackpack.java`, `ModelMiniMe.java`, `ModelCartographer.java`): Entity/wearable `LayerDefinition` models (Stage 4 / optional).

# The Watcher — a Fabric horror mod for Minecraft 1.21.1

Something has been watching you since your first night. It's patient, and it gets closer.

The Watcher is a sculpted, smooth 3D mesh (~21,000 polygons, not Minecraft boxes). It stands about 3.4 blocks tall and is starved and lopsided.

- **Hair:** long, wet black hair made of ~170 layered locks of fine, see-through strands, as in modern games, over a hair-covered scalp. It's swept back from the face, but a few wet locks hang over the right side.
- **Head:** a sculpted skull with a heavy brow, sharp cheekbones running back to the ears, hollow cheeks and temples, and a flat, noseless face with two slits.
- **Eyes:** real eyeballs set in almond-shaped, lidless eye openings. They're bloodshot and yellowed, with cloudy irises and pupils that glow in the dark. The lower lids sag to show red. The left eye darts around tracking you, while the lazy right one drifts on its own.
- **Mouth:** a grin torn open across both cheeks, with two rows of needle teeth (some broken) and an underbite of more needles.
- **Body:** lumpy, bruised, veined, wrinkled skin. Shadows are baked into every crease, and ribs push through the skin. The spine is twisted, the left shoulder droops, and a torn wound in its side exposes raw flesh and bare ribs.
- **Limbs:** arms that hang past its knees, one longer than the other, with visible tendons and long jointed fingers ending in dirty hooked claws.
- **Animation:**
  - It breathes shallowly, limps, and every so often its whole body shudders.
  - Its fingers curl and twitch on their own, its head jerks, and sometimes it slowly tilts its head almost sideways.
  - When it hunts, it runs low with its claws reaching for you. When it screams, it folds down into your face with its jaw unhinged.

There are no PNG files in the mod. Skin, bone, flesh and eyes are all painted in code.

## How it plays

Each player has a hidden **dread** level that rises while you play. It rises faster at night, in the dark, and deep underground. Dread unlocks five stages, and each new stage is announced with one quiet line of text.

| Stage | Reached after* | What starts happening |
|---|---|---|
| 0 | start | Nothing. Enjoy it. |
| 1 – *You feel watched.* | ~5 min | Cave noises, footsteps walking up behind you, torches going out where you aren't looking, **the Watcher standing far away and staring** |
| 2 – *Something is wrong here.* | ~20 min | Distant mining, chests opening, doors creaking open, chat messages from "null" (or from *you*), fake "joined the game", whispers, hotbar items swapping places. It stands closer. |
| 3 – *It knows where you sleep.* | ~45 min | Heartbeat and darkness. **Jump scares:** it waits right behind you, and if you turn around it screams in your face. |
| 4 – *It's done waiting.* | ~80 min | **At night it hunts you.** It chases you until sunrise, and your heartbeat speeds up as it gets closer. If you outrun it, it reappears behind you. |

\*Real playtime in daylight on the surface. At night or in caves it's 2–4× faster.

**About the Watcher:** while it's stalking you, it can't be hurt. If you hit it, look straight at it for too long, or walk up to it, it vanishes in black smoke. Only during a hunt can it be fought (80 HP). It never drops anything.

## Commands & settings (need cheats/OP)

```
/watcher status                  your dread and stage
/watcher stage @s 3              skip straight to a stage
/watcher trigger jumpscare       fire any event on yourself (tab-complete for the list)
/gamerule watcherEnabled false   turn the whole thing off
/gamerule watcherGriefing false  no torch removal, door opening or hotbar swaps
```

There's also a **Watcher Spawn Egg** in the Spawn Eggs tab.

## Getting it into the Modrinth App (easiest)

The build makes a **Modrinth modpack** (`.mrpack`). Importing it creates a ready-to-play instance (Minecraft 1.21.1 + Fabric + Fabric API + The Watcher) in one step.

**1. Build it.** Pick either option:

- **No Java needed (GitHub):** create a new GitHub repository and upload this whole folder to it. Open the repo's **Actions** tab, wait for the green check (about 5 minutes), open the run, and download **the-watcher-modrinth-pack**. It's a .zip containing the `.mrpack`, so unzip it once.
- **On your PC:** install **JDK 21** (e.g. Temurin 21 from adoptium.net), then in this folder run:
  ```bash
  ./gradlew build          # Windows: gradlew.bat build
  ```
  The first build downloads Minecraft and Fabric, which takes a few minutes. You get `build/distributions/The-Watcher-1.0.0.mrpack` and the plain mod jar in `build/libs/`.

**2. Import it.** In the Modrinth App, click **+** (Create instance) and choose **From file** (or "Import"). Select `The-Watcher-1.0.0.mrpack`, or just drag the file onto the app window.

**3. Play.** Launch the new "The Watcher" instance and make a world (cheats on if you want to use the test commands).

**Already have a Fabric 1.21.1 instance in the Modrinth App?** Open that instance's **Content** tab, click **Add content → Add from file**, and pick `the-watcher-1.0.0.jar` from `build/libs/`. Fabric API needs to be installed in that instance too.

**Test in a dev client** without any launcher: `./gradlew runClient`.

## Installing manually (other launchers)

1. Install **Fabric Loader** for Minecraft 1.21.1 (fabricmc.net/use).
2. Put **Fabric API** (for 1.21.1) and `the-watcher-1.0.0.jar` in your `mods` folder.
3. For multiplayer, the server needs both jars too. Every player needs both jars so they can see the Watcher.

## Tweaking

- How fast dread rises / stage thresholds: `horror/DreadState.java` (`STAGE_THRESHOLDS`) and `HorrorDirector.dreadGain`
- How often things happen: `HorrorDirector.COOLDOWN`
- Event weights and the stage each event unlocks at: the list at the top of `horror/HorrorEvent.java`
- Chat lines and whispers: `CHAT_LINES` / `WHISPERS` in `HorrorEvent.java`
- **The 3D model:** `client/mesh/WatcherSkeleton.java`. Body parts are lofted tubes and sculpted ellipsoids. `headShape` and `chestShape` sculpt the skull and ribcage, and `pose()` holds all the animation. Because this code doesn't depend on Minecraft, you can tweak it and preview it outside the game.
- **Skin, bone, flesh, hair, scalp and eyes:** `client/mesh/TexturePainter.java`. These are procedural, with no image files.
- **Hair amount, length and parting:** the hair section of the `WatcherSkeleton` constructor.

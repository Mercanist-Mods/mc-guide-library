# Guide Library

A small client-side NeoForge mod for Minecraft 26.1.2 (FTB Evolution 2) that lists every mod's guide book on one screen.

* Press **]** (right bracket) in game, or click the **book tab** on the top edge of your survival inventory.
  The key can be rebound; the tab follows the inventory when the recipe book is open.
* Type to search by book name, mod or id. Click a book (or press Enter for the top match) to open it.
* Supports **Patchouli** books, **Modonomicon** books, **GuideME** guides (AE2 and others) and **CyclopsCore** info books (EvilCraft, Integrated Dynamics).
  Each system is found through reflection, so the mod works whether or not any of them is installed.
* You don't need to own or carry the books.

## Build

Needs Java 25 (Minecraft 26.1.2, NeoForge 26.1.2). From this folder:

```
gradlew build        (Windows: gradlew.bat build)
```

The jar lands in `build/libs/guidelibrary-1.3.0.jar`. Pushing to GitHub also builds it with the included Actions workflow.

## Releasing

1. Bump `mod_version` in `gradle.properties` and add a section to `CHANGELOG.md`.
2. Create a GitHub release with tag `v<version>` (for example `v1.3.0`).
3. The Release workflow builds the jar, attaches it to the release and uploads it to CurseForge and Modrinth
   (when the `CURSEFORGE_TOKEN` / `MODRINTH_TOKEN` secrets and `CURSEFORGE_PROJECT_ID` / `MODRINTH_PROJECT_ID` variables are set).

Listing text, icon and screenshot ideas are in `publishing/`.

## Install

Get it from CurseForge (search for **Guide Library** in the CurseForge app), or by hand:

1. In the CurseForge app, right-click the FTB Evolution 2 profile and choose **Open Folder**.
2. Drop `guidelibrary-1.3.0.jar` into the `mods` folder (delete any older `guidelibrary` jar first).
3. Start the game. The key can be changed under Options > Controls > Key Binds > Guide Library.

It's client only: servers don't need it.

## License

MIT, see `LICENSE`.

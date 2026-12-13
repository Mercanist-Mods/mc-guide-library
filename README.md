# Guide Library

A small client-side NeoForge mod for Minecraft 1.21.1 (FTB Evolution) that lists every mod's guide book on one screen.

* Press **G** in game, or click the **book button** in the top right of your inventory.
* Type to search by book name, mod or id. Click a book (or press Enter for the top match) to open it.
* Supports **Patchouli** books, **Modonomicon** books and **GuideME** guides (AE2 and others).
  Each system is found through reflection, so the mod works whether or not any of them is installed.
* You don't need to own or carry the books.

## Build

Needs Java 21. From this folder:

```
gradlew build        (Windows: gradlew.bat build)
```

The jar lands in `build/libs/guidelibrary-1.0.0.jar`. Pushing to GitHub also builds it with the included Actions workflow.

## Install

1. In the CurseForge app, right-click the FTB Evolution profile and choose **Open Folder**.
2. Drop `guidelibrary-1.0.0.jar` into the `mods` folder.
3. Start the game. The key can be changed under Options > Controls > Key Binds > Guide Library.

It's client only: servers don't need it.

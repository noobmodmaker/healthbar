# Roblox Health HUD — Forge 1.20.1

A small client-side Forge mod that replaces the vanilla heart row with one continuous health bar.

## Behaviour
- 20 HP by default (the player's actual max health is used).
- Green above 70% health.
- Yellow above 30% and up to 70%.
- Red at 30% or below.
- The bar shrinks continuously as health decreases.
- No heart icons and no segmented boxes.

## Build
This is the **source project**, not a precompiled `.jar`.

Requirements:
- Java 17 JDK
- Internet access for Gradle to download ForgeGradle and Forge
- Gradle wrapper / Gradle installed

From this folder, run:
- Windows: `gradle build`
- Linux/macOS: `gradle build`

The compiled mod will be in `build/libs/RobloxHealthHUD-1.0.0.jar`.

## Install
Copy the built JAR into the Minecraft instance's `mods` folder. The instance must use:
- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.x

This mod is client-side; install it on the client. It has not been built or tested in a live Minecraft instance here.

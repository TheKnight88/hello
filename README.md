# VelocityClient

A client-side Fabric mod project for Minecraft Java Edition **1.21.11**.

## Included in this starter build

- Right Shift opens the custom ClickGUI.
- Four draggable category panels with a translucent mauve/pink theme inspired by the supplied references.
- Search field for filtering the included modules.
- Click-to-toggle modules and persistent settings in `config/velocityclient.properties`.
- Fullbright: adjusts the local gamma setting and restores the captured value when disabled.
- Zoom: narrows the local FOV and restores the captured value when disabled.
- FPS HUD, Coordinates HUD, and Keystrokes HUD.
- Compact HUD layout option.
- Settings are persisted automatically to the client config file.

## Not included

This project intentionally does not implement automated attacks, combat automation, hidden-player ESP, anti-cheat bypasses, or other unfair multiplayer features. The GUI is a foundation for legitimate client-side visual and quality-of-life additions.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.1+1.21.11
- Java 21
- Gradle 9.2+ (Loom 1.14 requires Gradle 9.2)

## Build

Open this folder in IntelliJ IDEA with the Gradle integration, allow Gradle to sync, then run:

```bash
gradle build
```

The remapped mod jar will be in `build/libs/`.

## Install

Copy the built `velocityclient-1.0.0.jar` into your Minecraft `mods` folder alongside Fabric API, then launch the Fabric 1.21.11 profile. Press **Right Shift** in-game to open the GUI.

## Notes

This is a first implementation source project, not a claim of a fully QA-tested release. Build and test it against your exact Fabric installation before using it in a main game profile. Back up existing config files before replacing them.

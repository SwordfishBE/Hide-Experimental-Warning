# Hide Experimental Warning

 Hides experimental world warnings.

- Skips lifecycle confirmation dialogs when creating or recreating a world.
- Skips the experimental/deprecated world-generation backup prompt when opening a world.
- Hides the yellow experimental text/indicator in the world list.
- Preserves the actual world lifecycle and enabled experimental features.
- Keeps legacy customized-world backup prompts and other vanilla safety checks.

Install `hide_experimental_warning-<version>.jar` in your **client** `mods` folder and remove the original Hide Experimental Warning mod. 

## Building and testing

Run `./gradlew.bat build --console=plain` on Windows, or `./gradlew build` on Linux/macOS.
Requires a full JDK 25.

Install the ordinary JAR from `build/libs`, not the sources JAR.

## Credits and license

Copyright (c) 2026 SwordfishBE.
Licensed under AGPL-3.0; see [LICENSE](LICENSE).
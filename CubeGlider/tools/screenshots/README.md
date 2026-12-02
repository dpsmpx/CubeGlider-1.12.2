# Screenshot capture

Only real Minecraft framebuffer screenshots are published. No generated illustrations or mock screenshots are used.

The separate `Capture Minecraft screenshots` workflow temporarily copies `ScreenshotCapture.java` into the development source tree, runs the actual Forge client under Xvfb, opens a real crafting table with the glider recipe, then stages a normal descent using the jump-key input and checks that the original glider reports its animation as fully open. It takes two screenshots using Minecraft's framebuffer screenshot API. It publishes only after both PNG files pass validation. The fixture is never compiled into normal CI or the distribution JAR. The temporary world uses a fixed seed.

Run manually from Actions on the main branch. This is a staged render smoke test, not a replacement for full manual gameplay/multiplayer testing.

The screenshot workflow restores the authentic Forge 1.12.2 Side enum from the downloaded universal jar if ForgeGradle's merged development jar contains BUKKIT (ForgeGradle issue #748). A CI-only init script prevents MergeTool and incompatible modular ASM jars from shadowing the runtime. Changes to the runner cache are not written back. No patched Forge binaries or extra classes are distributed.

The first successful Minecraft session (run 46746334699) captured both real PNGs before the Gradle daemon exited during teardown. The initial publication recovered those exact files from the diagnostic artifact, verified their SHA-256 digests and validated their PNG chunks. They are preserved in this module. Manual workflow dispatch captures fresh images. Future captures record an explicit completion marker; a nonzero Gradle exit is tolerated only for the specific daemon-disappearance teardown case, with proof of capture, a normal Minecraft shutdown and successful PNG validation. Other errors remain fatal.

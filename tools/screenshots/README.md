# Screenshot capture

The two SVGs in `docs/previews` are explicitly labeled illustrations, based on the original model and recipe. They are not game screenshots.

The separate `Capture Minecraft screenshots` workflow temporarily copies `ScreenshotCapture.java` into the development source tree, runs the actual Forge client under Xvfb, opens a real crafting table with the glider recipe, then stages a normal descent using the jump-key input and checks that the original glider reports its animation as fully open. It takes two screenshots using Minecraft's framebuffer screenshot API. It publishes only after both PNG files pass validation. The fixture is never compiled into normal CI or the distribution JAR. The temporary world uses a fixed seed.

Run manually from Actions on the main branch. This is a staged render smoke test, not a replacement for full manual gameplay/multiplayer testing.

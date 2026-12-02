# Screenshot fixture

This directory contains a temporary, CI-only fixture. The workflow runs real Minecraft 1.12.2 with the CubeMove mod and integrated server, captures framebuffer PNGs and publishes them only after validating the game state and PNG integrity. The fixture is never packaged in the distributable JAR. The legacy-runtime scripts are identical to those validated in CubeGlider.

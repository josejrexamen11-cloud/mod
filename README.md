# VK11
Experimental Fabric 1.21.11 project targeting a future Vulkan 1.1.177 backend.

Target API version: `VK_MAKE_API_VERSION(0, 1, 1, 177)`. Use Vulkan 1.1 core functionality; do not require Vulkan 1.2 features. Check driver capabilities at runtime and use extensions only when supported.

This is a scaffold only. It does not replace Minecraft's renderer or initialize Vulkan. No performance improvements are implemented.

Build with JDK 21 and Gradle 9.2.1: `gradle build`. GitHub Actions is configured to build and upload JARs. The build has not been verified.

Next steps: implement Vulkan instance/device selection, window/surface and swapchain integration, resource management, shaders and pipelines, and Minecraft rendering hooks. Validate on real GPUs before enabling the backend.

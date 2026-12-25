# VK11
Experimental Fabric 1.21.11 project targeting a future Vulkan 1.1.177 backend.

Target API version: `VK_MAKE_API_VERSION(0, 1, 1, 177)`. Use Vulkan 1.1 core functionality; do not require Vulkan 1.2 features. Check driver capabilities at runtime and use extensions only when supported.

The client entrypoint attempts to create a Vulkan instance requesting 1.1.177, enumerates physical devices, logs their names and API versions, and attempts to create and destroy a logical device with a graphics queue before destroying the instance. Failures are logged and Minecraft keeps its renderer. This is a probe, not a rendering backend; it does not present or draw frames. No performance improvements are implemented.

Build with JDK 21 and Gradle 9.2.1: `gradle build`. GitHub Actions is configured to build and upload JARs. The build has not been verified.

Next steps: implement Vulkan instance/device selection, window/surface and swapchain integration, resource management, shaders and pipelines, and Minecraft rendering hooks. Validate on real GPUs before enabling the backend.

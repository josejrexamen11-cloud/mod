package dev.vk11;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import java.nio.IntBuffer;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK11.VK_API_VERSION_1_1;

public final class Vk11Client implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("vk11");
    public static final int TARGET = VK_MAKE_VERSION(1, 1, 177);

    @Override
    public void onInitializeClient() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkApplicationInfo app = VkApplicationInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_APPLICATION_INFO)
                .pApplicationName(stack.UTF8("VK11"))
                .apiVersion(TARGET);
            VkInstanceCreateInfo info = VkInstanceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO).pApplicationInfo(app);
            PointerBuffer out = stack.mallocPointer(1);
            int result = vkCreateInstance(info, null, out);
            if (result != VK_SUCCESS) {
                LOG.warn("Vulkan instance creation failed: {}", result);
                return;
            }
            VkInstance instance = new VkInstance(out.get(0), info);
            try {
                IntBuffer count = stack.ints(0);
                result = vkEnumeratePhysicalDevices(instance, count, null);
                if (result != VK_SUCCESS || count.get(0) == 0) {
                    LOG.warn("No Vulkan devices available (result {})", result);
                    return;
                }
                PointerBuffer devices = stack.mallocPointer(count.get(0));
                result = vkEnumeratePhysicalDevices(instance, count, devices);
                if (result != VK_SUCCESS) {
                    LOG.warn("Device enumeration failed: {}", result);
                    return;
                }
                VkPhysicalDeviceProperties props = VkPhysicalDeviceProperties.calloc(stack);
                for (int i = 0; i < count.get(0); i++) {
                    vkGetPhysicalDeviceProperties(new VkPhysicalDevice(devices.get(i), instance), props);
                    int v = props.apiVersion();
                    LOG.info("Vulkan device: {} ({}.{}.{})", props.deviceNameString(),
                        VK_VERSION_MAJOR(v), VK_VERSION_MINOR(v), VK_VERSION_PATCH(v));
                }
            } finally {
                vkDestroyInstance(instance, null);
            }
        } catch (LinkageError | RuntimeException e) {
            LOG.warn("Vulkan probe unavailable; keeping Minecraft's renderer", e);
        }
    }
}

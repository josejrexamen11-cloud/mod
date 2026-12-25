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

    private static boolean tryDevice(VkPhysicalDevice physical, MemoryStack stack) {
        IntBuffer count = stack.ints(0);
        vkGetPhysicalDeviceQueueFamilyProperties(physical, count, null);
        if (count.get(0) == 0) return false;
        VkQueueFamilyProperties.Buffer families = VkQueueFamilyProperties.calloc(count.get(0), stack);
        vkGetPhysicalDeviceQueueFamilyProperties(physical, count, families);
        for (int i = 0; i < count.get(0); i++) {
            if (families.get(i).queueCount() == 0 || (families.get(i).queueFlags() & VK_QUEUE_GRAPHICS_BIT) == 0) continue;
            VkDeviceQueueCreateInfo.Buffer queues = VkDeviceQueueCreateInfo.calloc(1, stack);
            queues.get(0).sType(VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO).queueFamilyIndex(i).pQueuePriorities(stack.floats(1.0f));
            VkDeviceCreateInfo info = VkDeviceCreateInfo.calloc(stack).sType(VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO).pQueueCreateInfos(queues);
            PointerBuffer out = stack.mallocPointer(1);
            int result = vkCreateDevice(physical, info, null, out);
            if (result != VK_SUCCESS) { LOG.warn("Device creation failed: {}", result); continue; }
            VkDevice device = new VkDevice(out.get(0), physical, info);
            try {
                vkGetDeviceQueue(device, i, 0, out);
                LOG.info("Created Vulkan graphics device and queue (family {})", i);
            } finally { vkDestroyDevice(device, null); }
            return true;
        }
        return false;
    }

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
                    if (tryDevice(new VkPhysicalDevice(devices.get(i), instance), stack)) break;
                }
            } finally {
                vkDestroyInstance(instance, null);
            }
        } catch (LinkageError | RuntimeException e) {
            LOG.warn("Vulkan probe unavailable; keeping Minecraft's renderer", e);
        }
    }
}

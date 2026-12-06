package fr.dragonlord;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = DragonLord.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public class ModKeys {
    private static KeyMapping human;
    private static KeyMapping panther;
    private static KeyMapping leviathan;
    private static KeyMapping dragon;

    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ModKeys::registerKeys);
        MinecraftForge.EVENT_BUS.addListener(ModKeys::onClientTick);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        human = new KeyMapping("key.dragonlord.human", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_1, "key.categories.dragonlord");
        panther = new KeyMapping("key.dragonlord.panther", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_2, "key.categories.dragonlord");
        leviathan = new KeyMapping("key.dragonlord.leviathan", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_3, "key.categories.dragonlord");
        dragon = new KeyMapping("key.dragonlord.dragon", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_4, "key.categories.dragonlord");
        event.register(human);
        event.register(panther);
        event.register(leviathan);
        event.register(dragon);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (human != null && human.consumeClick()) ModNetwork.sendForm("Humain");
        if (panther != null && panther.consumeClick()) ModNetwork.sendForm("Panthère");
        if (leviathan != null && leviathan.consumeClick()) ModNetwork.sendForm("Léviathan");
        if (dragon != null && dragon.consumeClick()) ModNetwork.sendForm("Dragon");
    }
}

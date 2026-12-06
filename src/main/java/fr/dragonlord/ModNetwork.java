package fr.dragonlord;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DragonLord.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered = false;

    private ModNetwork() {}

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(0, SetFormPacket.class, SetFormPacket::encode,
                SetFormPacket::decode, SetFormPacket::handle);
        registered = true;
    }

    public static void sendForm(String form) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new SetFormPacket(form));
    }

    public static void setPlayerForm(ServerPlayer player, String form) {
        player.getPersistentData().putString("dragonlord_form", form);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§6DRAGON LORD §7- Forme : §e" + form), true);
    }
}

package fr.dragonlord;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SetFormPacket {
    private final String form;

    public SetFormPacket(String form) {
        this.form = form;
    }

    public static void encode(SetFormPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.form, 16);
    }

    public static SetFormPacket decode(FriendlyByteBuf buffer) {
        return new SetFormPacket(buffer.readUtf(16));
    }

    public static void handle(SetFormPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            if (packet.form.equals("Humain") || packet.form.equals("Panthère")
                    || packet.form.equals("Léviathan") || packet.form.equals("Dragon")) {
                ModNetwork.setPlayerForm(player, packet.form);
            }
        });
        context.setPacketHandled(true);
    }
}

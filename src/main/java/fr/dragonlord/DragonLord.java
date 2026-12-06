package fr.dragonlord;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DragonLord.MOD_ID)
public class DragonLord {
    public static final String MOD_ID = "dragonlord";

    public DragonLord() {
        ModNetwork.register();
        ModKeys.register();
    }
}

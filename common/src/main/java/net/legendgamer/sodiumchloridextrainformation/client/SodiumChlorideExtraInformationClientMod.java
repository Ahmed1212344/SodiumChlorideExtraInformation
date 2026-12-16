package net.legendgamer.sodiumchloridextrainformation.client;

import net.legendgamer.sodiumchloridextrainformation.options.SodiumChloridExtraInformationGameOptions;
import net.legendgamer.sodiumchloridextrainformation.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SodiumChlorideExtraInformationClientMod {
    public static final String MOD_ID = "sodiumchloridextrainformation";
    public static final String MOD_VERSION = "2.7.0";
    private static final String MOD_NAME = "Sodium Chloride Extra Information";
    private static Logger LOGGER;

    private static SodiumChloridExtraInformationGameOptions CONFIG;

    public static final SessionManager SESSION_MANAGER = new SessionManager();

    public static SodiumChloridExtraInformationGameOptions options() {
        return CONFIG;
    }

    public static Logger logger() {
        if (LOGGER == null) {
            LOGGER = LoggerFactory.getLogger(MOD_NAME);
        }

        return LOGGER;
    }

    public static long getTotalTimePlayed() {
        return SESSION_MANAGER.getTotalTimePlayed();
    }

    public static void onInitialization() {
        CONFIG = SodiumChloridExtraInformationGameOptions.load();
    }
}

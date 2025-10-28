package co.juuno.player.android;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class Constants {
    
    /**
     * Immutable Array of Amazon Signage Stick model identifiers
     */
    public static final Set<String> AMAZON_SIGNAGE_STICK_MODEL_IDS =
                        Collections.unmodifiableSet(new HashSet<>(Arrays.asList("AFKLNK")));

    /**
     * Geniatech device model identifier
     */
    public static final String GENIATECH_MODEL_ID = "ohm";
} 
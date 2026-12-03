package net.kaelos.aedynamics.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ModConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue MOLECULAR_STACK_CARD_OPERATIONS;
    public static final ForgeConfigSpec.IntValue ADVANCED_SPEED_CARD_OPERATIONS;
    public static final ForgeConfigSpec.IntValue INSCRIBER_ADVANCED_SPEED_POWER;
    public static final ForgeConfigSpec.IntValue INSCRIBER_MOLECULAR_STACK_MAX_BATCH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("upgrades");
        MOLECULAR_STACK_CARD_OPERATIONS = builder
                .comment("Operations per tick for Import/Export Buses with a Molecular Stack Card.")
                .defineInRange("molecularStackCardOperations", 50000, 1, 1_000_000);
        ADVANCED_SPEED_CARD_OPERATIONS = builder
                .comment("Operations per tick for Import/Export Buses with an Advanced Acceleration Card.")
                .defineInRange("advancedSpeedCardOperations", 1024, 1, 1_000_000);
        builder.pop();

        builder.push("inscriber");
        INSCRIBER_ADVANCED_SPEED_POWER = builder
                .comment("AE power consumed per craft in an Inscriber with an Advanced Acceleration Card.")
                .defineInRange("advancedSpeedPower", 4000, 0, 1_000_000);
        INSCRIBER_MOLECULAR_STACK_MAX_BATCH = builder
                .comment("Maximum batch size in an Inscriber with a Molecular Stack Card.")
                .defineInRange("molecularStackMaxBatch", 64, 1, 64);
        builder.pop();

        SPEC = builder.build();
    }

    private ModConfig() {}
}

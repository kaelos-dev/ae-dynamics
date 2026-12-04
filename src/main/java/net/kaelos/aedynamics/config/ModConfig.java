package net.kaelos.aedynamics.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ModConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue QUANTUM_SPEED_BUS_OPERATIONS;
    public static final ForgeConfigSpec.IntValue MOLECULAR_STACK_BUS_OPERATIONS;
    public static final ForgeConfigSpec.IntValue COMBINED_BUS_OPERATIONS;

    public static final ForgeConfigSpec.IntValue IO_PORT_QUANTUM_SPEED_ITEMS;
    public static final ForgeConfigSpec.IntValue IO_PORT_MOLECULAR_STACK_ITEMS;
    public static final ForgeConfigSpec.IntValue IO_PORT_COMBINED_ITEMS;

    public static final ForgeConfigSpec.IntValue INSCRIBER_QUANTUM_SPEED_POWER;
    public static final ForgeConfigSpec.IntValue INSCRIBER_MOLECULAR_STACK_MAX_BATCH;

    public static final ForgeConfigSpec.IntValue ASSEMBLER_QUANTUM_SPEED_POWER;
    public static final ForgeConfigSpec.IntValue ASSEMBLER_MOLECULAR_STACK_MAX_BATCH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("upgrades");
        QUANTUM_SPEED_BUS_OPERATIONS = builder
                .comment("Operations per tick for Import/Export Buses with a Quantum Acceleration Card.")
                .defineInRange("quantumSpeedBusOperations", 64, 1, 1_000_000);
        MOLECULAR_STACK_BUS_OPERATIONS = builder
                .comment("Operations per tick for Import/Export Buses with a Molecular Stack Card.")
                .defineInRange("molecularStackBusOperations", 512, 1, 1_000_000);
        COMBINED_BUS_OPERATIONS = builder
                .comment("Operations per tick for Import/Export Buses with both Quantum Acceleration and Molecular Stack Cards.")
                .defineInRange("combinedBusOperations", 16_384, 1, 1_000_000);

        IO_PORT_QUANTUM_SPEED_ITEMS = builder
                .comment("Items moved per tick in an ME IO Port with a Quantum Acceleration Card.")
                .defineInRange("ioPortQuantumSpeedItems", 16_384, 1, Integer.MAX_VALUE);
        IO_PORT_MOLECULAR_STACK_ITEMS = builder
                .comment("Items moved per tick in an ME IO Port with a Molecular Stack Card.")
                .defineInRange("ioPortMolecularStackItems", 65_536, 1, Integer.MAX_VALUE);
        IO_PORT_COMBINED_ITEMS = builder
                .comment("Items moved per tick in an ME IO Port with both Quantum Acceleration and Molecular Stack Cards.")
                .defineInRange("ioPortCombinedItems", Integer.MAX_VALUE, 1, Integer.MAX_VALUE);
        builder.pop();

        builder.push("inscriber");
        INSCRIBER_QUANTUM_SPEED_POWER = builder
                .comment("Base AE power consumed per craft in an Inscriber with a Quantum Acceleration Card.")
                .defineInRange("quantumSpeedPower", 2_000, 0, 1_000_000);
        INSCRIBER_MOLECULAR_STACK_MAX_BATCH = builder
                .comment("Maximum batch size in an Inscriber with a Molecular Stack Card.")
                .defineInRange("molecularStackMaxBatch", 64, 1, 64);
        builder.pop();

        builder.push("assembler");
        ASSEMBLER_QUANTUM_SPEED_POWER = builder
                .comment("Base AE power consumed per craft in Molecular Assemblers with a Quantum Acceleration Card.")
                .defineInRange("quantumSpeedPower", 100, 0, 1_000_000);
        ASSEMBLER_MOLECULAR_STACK_MAX_BATCH = builder
                .comment("Maximum batched crafts per cycle in Molecular Assemblers with a Molecular Stack Card.")
                .defineInRange("molecularStackMaxBatch", 64, 1, 64);
        builder.pop();

        SPEC = builder.build();
    }

    private ModConfig() {}
}

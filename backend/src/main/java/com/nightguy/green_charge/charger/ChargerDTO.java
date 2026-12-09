package com.nightguy.green_charge.charger;

import java.util.UUID;

public record ChargerDTO(UUID publicId, String code, String name, String location) {}
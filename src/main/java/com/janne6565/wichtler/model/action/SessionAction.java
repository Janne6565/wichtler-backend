package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Create or edit a round. Optional fields are cleared when sent as null or blank. */
public record SessionAction(
        @NotBlank @Size(max = 80) String name,
        @NotNull @DecimalMin("0.00") @Digits(integer = 6, fraction = 2) BigDecimal budget,
        @NotNull LocalDate giftDate,
        LocalTime giftTime,
        @Size(max = 200) String location,
        @Size(max = 1000) String note,
        @NotNull Boolean adminParticipates) {}

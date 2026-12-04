package com.example.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UpdateFreeSlotsRequest {

    @NotNull(message = "空闲时间段列表不能为null")
    @Size(max =12 , message = "空闲时间段列表不能超过12个")
    private List<@NotNull(message = "时间段不能为空")  @Valid TimeSlot> freeSlots;
}

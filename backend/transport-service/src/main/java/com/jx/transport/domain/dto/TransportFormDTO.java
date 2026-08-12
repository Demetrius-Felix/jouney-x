package com.jx.transport.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TransportFormDTO {
    @NotNull(message = "类型不能为空")
    @Min(1)
    @Max(2)
    private Integer type;
    @NotBlank(message = "班次号不能为空")
    @Size(max = 20)
    private String code;
    @NotBlank(message = "出发城市不能为空")
    @Size(max = 50)
    private String fromCity;
    @NotBlank(message = "到达城市不能为空")
    @Size(max = 50)
    private String toCity;
    private String fromStation;
    private String toStation;
    @NotNull(message = "出发时间不能为空")
    private LocalDateTime departTime;
    @NotNull(message = "到达时间不能为空")
    private LocalDateTime arriveTime;
    private Integer durationMin;
    @Size(max = 50)
    private String carrier;
}

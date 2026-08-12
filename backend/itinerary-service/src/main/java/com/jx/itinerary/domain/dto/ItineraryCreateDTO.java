package com.jx.itinerary.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ItineraryCreateDTO {
    @NotBlank(message = "行程标题不能为空")
    @Size(max = 100)
    private String title;
    @Size(max = 50)
    private String city;
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    private String coverImage;
    private Integer shared = 0;
}

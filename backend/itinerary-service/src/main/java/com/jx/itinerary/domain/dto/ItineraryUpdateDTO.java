package com.jx.itinerary.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ItineraryUpdateDTO {
    @NotBlank(message = "行程标题不能为空")
    @Size(max = 100)
    private String title;
    @Size(max = 50)
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private String coverImage;
    /** 0不公开 1公开 */
    private Integer shared;
}

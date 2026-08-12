package com.jx.attraction.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryFormDTO {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50)
    private String name;
    private Integer sort;
}

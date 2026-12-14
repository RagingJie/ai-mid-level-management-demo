package com.example.aimiddleware.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "不能为空") @Size(max = 10000, message = "不能超过 10000 个字符") String message) { }

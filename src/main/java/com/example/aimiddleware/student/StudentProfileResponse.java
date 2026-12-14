package com.example.aimiddleware.student;

import java.util.List;

public record StudentProfileResponse(String studentId, String privacy, List<Tag> tags) {
    public record Tag(String category, String label, String level) { }
}

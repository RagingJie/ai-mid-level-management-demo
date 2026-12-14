package com.example.aimiddleware.student;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentProfileController {
    private final StudentProfileService studentProfileService;

    /** 创建学生画像 HTTP 控制器。
     * @param studentProfileService 查询学生模拟画像的业务服务
     */
    public StudentProfileController(StudentProfileService studentProfileService) {
        this.studentProfileService = studentProfileService;
    }

    /** 按路径中的学生 ID 查询并返回脱敏模拟画像。
     * @param studentId 要查询的模拟学生 ID
     * @return 已脱敏的画像标签和隐私说明
     */
    @GetMapping("/{studentId}/profile")
    public StudentProfileResponse profile(@PathVariable String studentId) {
        return studentProfileService.getProfile(studentId);
    }
}

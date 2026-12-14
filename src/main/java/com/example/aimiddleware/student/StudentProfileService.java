package com.example.aimiddleware.student;

import com.example.aimiddleware.security.ContentSafetyService;
import com.example.aimiddleware.student.StudentProfileResponse.Tag;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {
    private static final Logger log = LoggerFactory.getLogger(StudentProfileService.class);
    private final Map<String, List<Tag>> mockProfiles = Map.of(
            "S1001", List.of(
                    new Tag("学习习惯", "作业完成稳定", "普通"),
                    new Tag("学科表现", "数学需要巩固", "关注"),
                    new Tag("课堂参与", "主动提问", "积极")),
            "S1002", List.of(
                    new Tag("学习习惯", "复习频率较高", "积极"),
                    new Tag("学科表现", "语文阅读表现良好", "普通")),
            "S1003", List.of(
                    new Tag("学习习惯", "作业提交需要提醒", "关注"),
                    new Tag("课堂参与", "小组活动参与积极", "积极")));

    private final ContentSafetyService safetyService;

    /** 创建学生画像模拟服务并注入返回数据脱敏器。
     * @param safetyService 用于清理标签文本的安全服务
     */
    public StudentProfileService(ContentSafetyService safetyService) {
        this.safetyService = safetyService;
    }

    /** 按模拟学生 ID 查询标签、记录不含身份信息的日志并脱敏返回。
     * @param studentId 用于查找模拟画像的学生 ID
     * @return 不包含原始学生 ID 的模拟画像标签
     * @throws NoSuchElementException 没有对应模拟画像时抛出
     */
    public StudentProfileResponse getProfile(String studentId) {
        log.info("business_call operation=student_profile_lookup");
        List<Tag> tags = mockProfiles.get(studentId.toUpperCase(Locale.ROOT));
        if (tags == null) throw new NoSuchElementException("未找到该学生的模拟画像");
        // 原始学生 ID 只用于本地模拟数据查询，不回传给调用方。
        List<Tag> safeTags = tags.stream()
                .map(tag -> new Tag(safetyService.sanitizeOutput(tag.category()),
                        safetyService.sanitizeOutput(tag.label()), safetyService.sanitizeOutput(tag.level())))
                .toList();
        return new StudentProfileResponse("已脱敏", "模拟数据；不包含姓名、联系方式等身份信息", safeTags);
    }
}

package com.example.aimiddleware.student;

import java.util.List;

/** 学生画像查询响应。
 * @param studentId 脱敏后的学生标识，不包含请求中的原始 ID
 * @param privacy 关于画像数据范围的隐私说明
 * @param tags 已进行安全处理的模拟标签
 */
public record StudentProfileResponse(String studentId, String privacy, List<Tag> tags) {
    /** 学生画像中的单个分类标签。
     * @param category 标签分类，例如学习习惯
     * @param label 标签内容
     * @param level 标签级别或状态
     */
    public record Tag(String category, String label, String level) { }
}

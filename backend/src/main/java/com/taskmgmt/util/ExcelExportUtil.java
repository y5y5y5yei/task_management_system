package com.taskmgmt.util;

import com.taskmgmt.entity.Task;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Component
public class ExcelExportUtil {

    public byte[] exportTasks(java.util.List<Task> tasks) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("任务列表");

            // 标题样式
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "标题", "描述", "状态", "优先级", "截止日期",
                    "创建人ID", "指派人ID", "关联资讯", "标签", "创建时间", "更新时间"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 日期格式化
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // 填充数据
            int rowIdx = 1;
            for (Task task : tasks) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(task.getId());
                row.createCell(1).setCellValue(task.getTitle() != null ? task.getTitle() : "");
                row.createCell(2).setCellValue(task.getDescription() != null ? task.getDescription() : "");
                row.createCell(3).setCellValue(task.getStatus() != null ? getStatusLabel(task.getStatus()) : "");
                row.createCell(4).setCellValue(task.getPriority() != null ? getPriorityLabel(task.getPriority()) : "");
                row.createCell(5).setCellValue(task.getDeadline() != null ? task.getDeadline().format(dateFormatter) : "");
                row.createCell(6).setCellValue(task.getCreatorId() != null ? task.getCreatorId() : 0);
                row.createCell(7).setCellValue(task.getAssigneeId() != null ? task.getAssigneeId() : 0);
                row.createCell(8).setCellValue(task.getRelatedNewsTitle() != null ? task.getRelatedNewsTitle() : "");
                row.createCell(9).setCellValue(task.getTags() != null ? task.getTags() : "");
                row.createCell(10).setCellValue(task.getCreatedAt() != null ? task.getCreatedAt().format(dateTimeFormatter) : "");
                row.createCell(11).setCellValue(task.getUpdatedAt() != null ? task.getUpdatedAt().format(dateTimeFormatter) : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private String getStatusLabel(Task.Status status) {
        return switch (status) {
            case TODO -> "待办";
            case IN_PROGRESS -> "进行中";
            case IN_REVIEW -> "待审核";
            case DONE -> "已完成";
            case CANCELLED -> "已取消";
        };
    }

    private String getPriorityLabel(Task.Priority priority) {
        return switch (priority) {
            case LOW -> "低";
            case MEDIUM -> "中";
            case HIGH -> "高";
            case URGENT -> "紧急";
        };
    }
}

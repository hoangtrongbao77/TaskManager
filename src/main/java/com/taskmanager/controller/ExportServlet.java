package com.taskmanager.controller;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** [PREMIUM] Xuất danh sách công việc ra file CSV (mở được bằng Excel, giữ tiếng Việt). */
@WebServlet("/export")
public class ExportServlet extends HttpServlet {

    private final TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        List<Task> tasks;
        try {
            tasks = taskDAO.search(u.getId(), null, null, null);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"cong-viec-" + LocalDate.now() + ".csv\"");
        PrintWriter out = resp.getWriter();
        out.write('﻿'); // BOM để Excel nhận UTF-8
        out.println("ID,Tiêu đề,Danh mục,Ưu tiên,Trạng thái,Hạn chót,Quá hạn,Mô tả");
        for (Task t : tasks) {
            out.println(String.join(",",
                    String.valueOf(t.getId()),
                    csv(t.getTitle()),
                    csv(t.getCategoryName() == null ? "Chưa phân loại" : t.getCategoryName()),
                    csv(t.getPriorityLabel()),
                    csv(t.getStatusLabel()),
                    csv(t.getDueDateText()),
                    t.isOverdue() ? "Có" : "",
                    csv(t.getDescription())));
        }
        out.flush();
    }

    /** Escape CSV + chống CSV injection (ô bắt đầu bằng = + - @) */
    private static String csv(String s) {
        if (s == null) {
            return "";
        }
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s.replace("\"", "\"\"").replace("\r", "").replace("\n", " ") + "\"";
    }
}

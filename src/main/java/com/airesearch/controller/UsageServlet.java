package com.airesearch.controller;

import com.airesearch.dao.UsageDao;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/reports")
public class UsageServlet extends HttpServlet {
    private final UsageDao usageDao=new UsageDao();
    protected void doGet(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException {
        try {
            List<Map<String,Object>> rows=usageDao.last30Days();double total=0;
            for(Map<String,Object> row:rows) total+=((Number)row.get("used")).doubleValue();
            q.setAttribute("usage",rows);q.setAttribute("total",total);
            q.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(q,s);
        } catch(Exception e) { getServletContext().log("Usage report failed",e);s.sendError(503,"Usage report unavailable."); }
    }
}

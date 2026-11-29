package com.airesearch.controller;

import com.airesearch.dao.DashboardDao;
import com.airesearch.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns={"/admin/dashboard","/researcher/dashboard"})
public class DashboardServlet extends HttpServlet {
    private final DashboardDao dao=new DashboardDao();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        try { User u=(User)req.getSession().getAttribute("user");
            req.setAttribute("counts",u.getRole().equals("ADMIN")?dao.adminCounts():dao.researcherCounts(u.getId()));
            req.getRequestDispatcher("/WEB-INF/views/"+(u.getRole().equals("ADMIN")?"admin":"researcher")+"/dashboard.jsp").forward(req,resp);
        } catch(Exception e){getServletContext().log("Dashboard load failed",e);resp.sendError(503,"Dashboard data is unavailable. Check the MySQL connection.");}
    }
}

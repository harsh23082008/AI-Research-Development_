package com.airesearch.controller;

import com.airesearch.dao.UserDao;
import com.airesearch.model.User;
import com.airesearch.util.Passwords;
import com.airesearch.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {
    private final UserDao dao=new UserDao();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        try {req.setAttribute("users",dao.findAll(req.getParameter("q"),req.getParameter("role"),req.getParameter("status")));req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req,resp);}
        catch(Exception e){getServletContext().log("User list failed",e);resp.sendError(503,"Unable to load users.");}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        if(!Web.validCsrf(req)){resp.sendError(403);return;}
        String action=req.getParameter("action");
        try {
            if("create".equals(action)) {
                String name=Web.text(req.getParameter("name"),120),email=Web.text(req.getParameter("email"),190).toLowerCase();String password=req.getParameter("password"),role=req.getParameter("role");
                if(name.length()<2 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || password==null || password.length()<12 || !password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*") || !java.util.Set.of("RESEARCHER","ADMIN").contains(role)) throw new IllegalArgumentException("Provide a valid name/email, role, and a password of at least 12 characters containing a letter and a number.");
                dao.create(name,email,Passwords.hash(password),role);
            } else if("update".equals(action)) {
                long id=Long.parseLong(req.getParameter("id"));String name=Web.text(req.getParameter("name"),120),email=Web.text(req.getParameter("email"),190).toLowerCase(),role=req.getParameter("role");
                User actor=(User)req.getSession().getAttribute("user");
                if(name.length()<2||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")||!java.util.Set.of("RESEARCHER","ADMIN").contains(role))throw new IllegalArgumentException("Provide a valid name, email and role.");
                if(actor.getId()==id&& !"ADMIN".equals(role))throw new IllegalArgumentException("You cannot remove your own administrator role.");
                dao.update(id,name,email,role);
            } else if("status".equals(action)) {dao.updateStatus(Long.parseLong(req.getParameter("id")),req.getParameter("status"));}
            else if("delete".equals(action)) {dao.delete(Long.parseLong(req.getParameter("id")));}
            else throw new IllegalArgumentException("Unknown action.");
            resp.sendRedirect(req.getContextPath()+"/admin/users?success=1");
        } catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}
        catch(java.sql.SQLIntegrityConstraintViolationException e){req.setAttribute("error","That email address is already in use, or the account has related records.");doGet(req,resp);}
        catch(Exception e){getServletContext().log("User update failed",e);req.setAttribute("error","User change could not be saved.");doGet(req,resp);}
    }
}

package com.airesearch.controller;

import com.airesearch.model.User;
import com.airesearch.service.AuthService;
import com.airesearch.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns={"/login","/logout"})
public class LoginServlet extends HttpServlet {
    private final AuthService auth=new AuthService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        if(req.getServletPath().equals("/logout")){if(req.getSession(false)!=null)req.getSession(false).invalidate();resp.sendRedirect(req.getContextPath()+"/");return;}
        Web.csrf(req);
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        req.setCharacterEncoding("UTF-8");
        if(!Web.validCsrf(req)){resp.sendError(403);return;}
        try {
            var result=auth.login(req.getParameter("email"),req.getParameter("password"));
            if(result.isEmpty()){req.setAttribute("error","Email or password is incorrect, or the account is inactive.");req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req,resp);return;}
            HttpSession old=req.getSession(false);if(old!=null)old.invalidate();
            HttpSession session=req.getSession(true);session.setAttribute("user",result.get());Web.csrf(req);
            User u=result.get();resp.sendRedirect(req.getContextPath()+("ADMIN".equals(u.getRole())?"/admin/dashboard":"/researcher/dashboard"));
        } catch(Exception e){getServletContext().log("Login failed",e);req.setAttribute("error","Sign-in is temporarily unavailable. Check the database configuration.");req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req,resp);}
    }
}

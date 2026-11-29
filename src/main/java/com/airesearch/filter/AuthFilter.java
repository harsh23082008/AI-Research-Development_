package com.airesearch.filter;

import com.airesearch.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns={"/admin/*","/researcher/*"})
public class AuthFilter implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain) throws IOException,ServletException {
        HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse res=(HttpServletResponse)response;
        Object value=req.getSession(false)==null?null:req.getSession(false).getAttribute("user");
        if(!(value instanceof User user)){res.sendRedirect(req.getContextPath()+"/login");return;}
        String expected=req.getRequestURI().contains("/admin/")?"ADMIN":"RESEARCHER";
        if(!expected.equals(user.getRole())){res.sendError(403);return;}
        if("POST".equalsIgnoreCase(req.getMethod())) {
            Object token=req.getSession(false).getAttribute("csrf");
            if(!(token instanceof String) || !token.equals(req.getParameter("csrf"))){res.sendError(403,"Invalid request token.");return;}
        }
        chain.doFilter(request,response);
    }
}

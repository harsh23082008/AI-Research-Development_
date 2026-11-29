package com.airesearch.controller;

import com.airesearch.dao.ResourceDao;
import com.airesearch.util.Web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/admin/resources")
public class ResourceServlet extends HttpServlet {
    private final ResourceDao resources=new ResourceDao();

    protected void doGet(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException {
        try {
            q.setAttribute("resources",resources.list());
            String raw=q.getParameter("edit");
            if(raw!=null) resources.find(Long.parseLong(raw)).ifPresent(value->q.setAttribute("edit",value));
            q.getRequestDispatcher("/WEB-INF/views/admin/resources.jsp").forward(q,s);
        } catch(Exception e) { getServletContext().log("Resource listing failed",e);s.sendError(503,"Resource service unavailable."); }
    }
    protected void doPost(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException {
        try {
            String action=q.getParameter("action"); long id=Long.parseLong(q.getParameter("id")==null?"0":q.getParameter("id"));
            if("delete".equals(action)) resources.delete(id);
            else if("save".equals(action)) {
                String name=Web.text(q.getParameter("name"),140),type=q.getParameter("type"),unit=Web.text(q.getParameter("unit"),32),status=q.getParameter("status"),description=Web.text(q.getParameter("description"),3000);
                double capacity=Double.parseDouble(q.getParameter("capacity")),available=Double.parseDouble(q.getParameter("available"));
                if(name.isBlank()||unit.isBlank()||!Double.isFinite(capacity)||!Double.isFinite(available)||capacity<0||available<0||available>capacity||!Set.of("COMPUTE","GPU","CPU","STORAGE").contains(type)||!Set.of("AVAILABLE","IN_USE","MAINTENANCE","RETIRED").contains(status)) throw new IllegalArgumentException("Check resource values and capacity.");
                resources.save(id,name,type,description,capacity,available,unit,status);
            } else throw new IllegalArgumentException("Unknown action.");
            s.sendRedirect(q.getContextPath()+"/admin/resources?success=1");
        } catch(Exception e) { getServletContext().log("Resource change failed",e);q.setAttribute("error",e instanceof IllegalArgumentException?e.getMessage():"Resource update could not be saved.");doGet(q,s); }
    }
}

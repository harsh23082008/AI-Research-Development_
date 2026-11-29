package com.airesearch.controller;

import com.airesearch.dao.ExperimentDao;
import com.airesearch.dao.TrainingDao;
import com.airesearch.model.User;
import com.airesearch.util.Web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/researcher/experiments")
public class ExperimentServlet extends HttpServlet {
    private final TrainingDao trainingDao=new TrainingDao();
    private final ExperimentDao experimentDao=new ExperimentDao();
    protected void doGet(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException {
        User user=(User)q.getSession().getAttribute("user");
        try { q.setAttribute("projects",trainingDao.projects(user.getId()));q.setAttribute("experiments",experimentDao.listForMember(user.getId()));q.getRequestDispatcher("/WEB-INF/views/researcher/experiments.jsp").forward(q,s); }
        catch(Exception e){getServletContext().log("Experiment load failed",e);s.sendError(503,"Experiment service unavailable.");}
    }
    protected void doPost(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException {
        User user=(User)q.getSession().getAttribute("user");
        try {
            String name=Web.text(q.getParameter("name"),180),model=Web.text(q.getParameter("model"),120);long project=Long.parseLong(q.getParameter("project"));
            if(name.isBlank()||model.isBlank())throw new IllegalArgumentException("Experiment name and model are required.");
            experimentDao.create(project,user.getId(),name,model);s.sendRedirect(q.getContextPath()+"/researcher/experiments?success=1");
        } catch(Exception e){getServletContext().log("Experiment create failed",e);q.setAttribute("error",e instanceof IllegalArgumentException?e.getMessage():"Experiment could not be saved.");doGet(q,s);}
    }
}

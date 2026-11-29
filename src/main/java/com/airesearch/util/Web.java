package com.airesearch.util;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

public final class Web {
    private Web() { }
    public static String context(HttpServletRequest req) { return req.getContextPath(); }
    public static String csrf(HttpServletRequest req) {
        var session=req.getSession();
        if(session.getAttribute("csrf") == null) session.setAttribute("csrf", UUID.randomUUID().toString());
        return (String)session.getAttribute("csrf");
    }
    public static boolean validCsrf(HttpServletRequest req) {
        Object expected=req.getSession(false)==null?null:req.getSession(false).getAttribute("csrf");
        return expected instanceof String && expected.equals(req.getParameter("csrf"));
    }
    public static String text(String s, int max) {
        if(s==null) return "";
        String v=s.strip();
        if(v.length()>max) throw new IllegalArgumentException("A submitted field is too long.");
        return v;
    }
}

package com.airesearch.config;

import com.airesearch.util.Passwords;
import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;

/** One-time bootstrap utility. Run with the application classpath and database environment configured. */
public final class CreateAdmin {
    private CreateAdmin() { }
    public static void main(String[] args) throws Exception {
        Console console=System.console();
        if(console==null) throw new IllegalStateException("Run this utility from an interactive terminal.");
        String name=console.readLine("Administrator full name: ").strip();
        String email=console.readLine("Administrator email: ").strip().toLowerCase();
        char[] chars=console.readPassword("Password (12+ characters): ");String password=new String(chars);java.util.Arrays.fill(chars,'\0');
        if(name.length()<2||name.length()>120||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")||password.length()<12||!password.matches(".*[A-Za-z].*")||!password.matches(".*[0-9].*"))throw new IllegalArgumentException("Invalid name, email, or password policy.");
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO users(full_name,email,password_hash,role,status) VALUES(?,?,?,'ADMIN','ACTIVE')")) {p.setString(1,name);p.setString(2,email);p.setString(3,Passwords.hash(password));p.executeUpdate();}
        console.printf("Administrator account created for %s%n",email);
    }
}

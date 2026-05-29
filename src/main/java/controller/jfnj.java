/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import utils.DbUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

@WebServlet("/dbtest")
public class jfnj extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            try (Connection con = DbUtil.getConnection()) {
                if (con != null && !con.isClosed()) {
                    out.println("<h1>Conexión a BD exitosa ✅</h1>");
                } else {
                    out.println("<h1>No se pudo conectar a la BD ❌</h1>");
                }
            } catch (Exception e) {
                out.println("<h1>Error al conectar: " + e.getMessage() + "</h1>");
            }
        }
    }
}

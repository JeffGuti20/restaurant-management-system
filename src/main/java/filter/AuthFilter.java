package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        String role = (session != null) ? (String) session.getAttribute("authRole") : null;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // 🔹 permite login, registro y recursos estáticos sin login
        if (path.startsWith("/login") || path.startsWith("/register") || path.startsWith("/resources")) {
            chain.doFilter(request, response);
            return;
        }

        if (role == null) {
            // No autenticado → redirigir al login
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 🔹 corregido: comparación insensible a mayúsculas
        if ("INVITADO".equalsIgnoreCase(role) && (path.contains("/carrito") || path.contains("/checkout"))) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("admin".equalsIgnoreCase(role)) {
            if (!path.startsWith("/admin")) {
                res.sendRedirect(req.getContextPath() + "/admin/menu");
                return;
            }
        }

        if ("user".equalsIgnoreCase(role)) {
            if (path.startsWith("/admin")) {
                res.sendRedirect(req.getContextPath() + "/menu");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}

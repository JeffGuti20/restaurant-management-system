package controller;

import dao.CategoriaDAO;
import model.Categoria;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/categorias")
public class AdminCategoriasServlet extends HttpServlet {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = (String) req.getSession().getAttribute("authUsername");
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int page = 1;
        try { if (req.getParameter("page") != null) page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int pageSize = 10;
        try { if (req.getParameter("pageSize") != null) pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (Exception ignored) {}
        if (page < 1) page = 1;
        if (pageSize <= 0) pageSize = 10;

        int total = categoriaDAO.contarCategorias();
        int totalPages = (int)Math.ceil(Math.max(1, total) * 1.0 / pageSize);
        if (page > totalPages) page = totalPages;
        int offset = (page - 1) * pageSize;

        List<Categoria> categorias = categoriaDAO.listarPaginado(offset, pageSize);

        int from = total == 0 ? 0 : offset + 1;
        int to = Math.min(total, offset + categorias.size());

        int maxBtns = 7;
        int start = Math.max(1, page - 3);
        int end = Math.min(totalPages, start + maxBtns - 1);
        if (end - start + 1 < maxBtns) start = Math.max(1, end - maxBtns + 1);

        req.setAttribute("categorias", categorias);
        req.setAttribute("total", total);
        req.setAttribute("page", page);
        req.setAttribute("pageSize", pageSize);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        req.setAttribute("start", start);
        req.setAttribute("end", end);
        req.getRequestDispatcher("/WEB-INF/pages/admin/categorias.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = (String) req.getSession().getAttribute("authUsername");
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        if (action == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/categorias");
            return;
        }

        try {
            switch (action) {
                case "agregar": {
                    String nombre = req.getParameter("nombre");
                    Categoria c = new Categoria();
                    c.setNombre(nombre);
                    categoriaDAO.insertar(c);
                    break;
                }
                case "editar": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    String nombre = req.getParameter("nombre");
                    Categoria c = new Categoria();
                    c.setId(id);
                    c.setNombre(nombre);
                    categoriaDAO.actualizar(c);
                    break;
                }
                case "eliminar": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    categoriaDAO.eliminar(id);
                    break;
                }
                default:
                    resp.sendError(404);
                    return;
            }
            resp.sendRedirect(req.getContextPath() + "/admin/categorias");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

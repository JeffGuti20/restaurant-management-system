package controller;

import dao.ProductoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import model.Producto;

@WebServlet("/admin/productos")
@MultipartConfig
public class ProductoServlet extends HttpServlet {

    private ProductoDAO dao = new ProductoDAO();

    @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    String busqueda = request.getParameter("busqueda");
    int categoria = 0;
    try { if(request.getParameter("categoriaFiltro")!=null) categoria = Integer.parseInt(request.getParameter("categoriaFiltro")); } catch(Exception ignored){}

    int page = 1;
    try { if(request.getParameter("page")!=null) page = Integer.parseInt(request.getParameter("page")); } catch(Exception ignored){}
    if (page < 1) page = 1;

    int pageSize = 7; // <-- PAGE SIZE DEFAULT = 7
    try { if(request.getParameter("pageSize")!=null) pageSize = Integer.parseInt(request.getParameter("pageSize")); } catch(Exception ignored){}
    if (pageSize <= 0) pageSize = 7;

    int total = dao.contarActivos(categoria, busqueda);
    int totalPages = (int)Math.ceil(total * 1.0 / pageSize);
    if(totalPages == 0) totalPages = 1;
    if(page > totalPages) page = totalPages;

    int offset = (page - 1) * pageSize;

    List<Producto> productos = dao.listarActivosPaginado(categoria, busqueda, offset, pageSize);
    request.setAttribute("productos", productos);
    request.setAttribute("total", total);
    request.setAttribute("page", page);
    request.setAttribute("pageSize", pageSize);
    request.setAttribute("totalPages", totalPages);
    request.setAttribute("categorias", dao.listarCategorias());
    request.setAttribute("categoriaFiltro", categoria);
    request.setAttribute("busqueda", busqueda);

    request.getRequestDispatcher("/WEB-INF/pages/admin/productos.jsp").forward(request, response);
}

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if(action == null) { response.sendRedirect(request.getContextPath()+"/admin/productos"); return; }

        switch(action) {
            case "agregar": agregar(request); break;
            case "editar": editar(request); break;
            case "eliminar": eliminar(request); break;
            case "estado": cambiarEstado(request); break;
        }

        response.sendRedirect(request.getContextPath()+"/admin/productos");
    }

    private void agregar(HttpServletRequest request) throws IOException, ServletException {
    try {
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        double precio = Double.parseDouble(request.getParameter("precio"));
        int categoria = Integer.parseInt(request.getParameter("categoria"));
        int estado = Integer.parseInt(request.getParameter("estado"));

        Part part = request.getPart("imagen"); // obtenemos la imagen
        System.out.println("=== DEBUG AGREGAR PRODUCTO ===");
        System.out.println("Nombre: " + nombre);
        System.out.println("Descripcion: " + descripcion);
        System.out.println("Precio: " + precio);
        System.out.println("Categoria: " + categoria);
        System.out.println("Estado: " + estado);
        System.out.println("Part imagen: " + part);
        if(part != null) System.out.println("Imagen size: " + part.getSize());
        else System.out.println("No se recibió imagen");

        byte[] imagen = obtenerImagen(part);

        System.out.println("Imagen obtenida (bytes): " + (imagen != null ? imagen.length : "null"));

        Producto p = new Producto(0,nombre,descripcion,precio,categoria,estado,imagen);
        boolean ok = dao.insertar(p);
        System.out.println("Insertar producto OK? " + ok);
    } catch(Exception e) {
        e.printStackTrace();
    }
}


    private void editar(HttpServletRequest request) throws IOException, ServletException {
        int id = Integer.parseInt(request.getParameter("id"));
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        double precio = Double.parseDouble(request.getParameter("precio"));
        int categoria = Integer.parseInt(request.getParameter("categoria"));
        int estado = Integer.parseInt(request.getParameter("estado"));

        byte[] nuevaImagen = obtenerImagen(request.getPart("imagen"));
        Producto productoActual = dao.obtenerPorId(id);
        byte[] imagenFinal = (nuevaImagen != null) ? nuevaImagen : productoActual.getImagen();

        Producto p = new Producto(id,nombre,descripcion,precio,categoria,estado,imagenFinal);
        dao.actualizar(p);
    }

    private void eliminar(HttpServletRequest request) {
        int id = Integer.parseInt(request.getParameter("id"));
        dao.eliminar(id);
    }

    private void cambiarEstado(HttpServletRequest request) {
        int id = Integer.parseInt(request.getParameter("id"));
        int estado = Integer.parseInt(request.getParameter("estado"));
        dao.cambiarEstado(id, estado);
    }

    private byte[] obtenerImagen(Part part) throws IOException {
        if(part != null && part.getSize() > 0) {
            try (InputStream is = part.getInputStream(); ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
                byte[] temp = new byte[1024];
                int bytesRead;
                while((bytesRead = is.read(temp)) != -1) buffer.write(temp,0,bytesRead);
                return buffer.toByteArray();
            }
        }
        return null;
    }
}

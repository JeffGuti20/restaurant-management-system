package filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class EncodingFilter implements Filter {
  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    if (req.getCharacterEncoding() == null) req.setCharacterEncoding("UTF-8");
    res.setCharacterEncoding("UTF-8");
    // útil para servlets puros (los JSP ya envían su contentType)
    if (res.getContentType() == null) {
      ((HttpServletResponse) res).setContentType("text/html; charset=UTF-8");
    }
    chain.doFilter(req, res);
  }
}

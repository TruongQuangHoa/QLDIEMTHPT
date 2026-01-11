package filter;

import service.AdminMenuService;
import service.impl.AdminMenuServiceImpl;
import model.bean.AdminMenu;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

@WebFilter("/admin/*")
public class AdminMenuFilter implements Filter {

    private AdminMenuService menuService = new AdminMenuServiceImpl();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        List<AdminMenu> menus = menuService.getAllActiveMenus();
        request.setAttribute("adminMenus", menus);

        chain.doFilter(req, res);
    }
}

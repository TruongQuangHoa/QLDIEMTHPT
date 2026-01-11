package controller.admin;

import model.DAO.AdminMenuDAO;
import model.DAO.MenuDAO;
import model.DAO.impl.AdminMenuDAOImpl;
import model.DAO.impl.MenuDAOImpl;
import model.bean.AdminMenu;
import model.bean.Menu;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap; 
import java.util.List;
import java.util.Map;

// URL mapping cho đúng chuẩn admin CRUD
@WebServlet("/admin/Menu/*")
public class MenuController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Khai báo DAO
    private MenuDAO dao = new MenuDAOImpl(); // Sử dụng MenuDAO
    private AdminMenuDAO adminMenuDAO = new AdminMenuDAOImpl();

    // *** HÀM BUILD MENU TREE (Lấy từ QLKhoiController để đảm bảo tính nhất quán) ***
    private List<AdminMenu> buildMenuTree(List<AdminMenu> flatMenus, String contextPath) {
        List<AdminMenu> allMenus = new ArrayList<>(flatMenus);
        Map<Integer, AdminMenu> menuMap = new HashMap<>(); 

        // 1. Khởi tạo Map và tính ItemTarget (Đường dẫn đích)
        for (AdminMenu m : allMenus) {
            menuMap.put((int) m.getAdminMenuID(), m);

            if (m.getIdName() == null || m.getIdName().isEmpty()) {
                m.setIdName("menu-" + m.getAdminMenuID());
            }

            String controller = m.getControllerName();
            String action = m.getActionName();
            
            // FIX LỖI ĐƯỜNG DẪN TRANG CHỦ: Chỉ trỏ về /admin
            if (m.getAdminMenuID() == 1 || ("Home".equalsIgnoreCase(controller) && "Index".equalsIgnoreCase(action))) {
                m.setItemTarget(contextPath + "/admin");
            } 
            // Trường hợp Menu Con tiêu chuẩn
            else if (controller != null && !controller.isEmpty() && action != null && !action.isEmpty()) {
                m.setItemTarget(contextPath + "/admin/" + controller + "/" + action);
            } 
            // Trường hợp Menu Cha (Không có controller/action)
            else {
                m.setItemTarget("#");
            }
        }

        // 2. Gán con cho cha (Sử dụng AdminMenuID làm khóa tra cứu)
        for (AdminMenu m : allMenus) {
            int parentId = m.getParentLevel();
            if (parentId != 0) {
                AdminMenu parent = menuMap.get(parentId); // Tra cứu cha bằng AdminMenuID
                if (parent != null) {
                    if (parent.getSubMenus() == null)
                        parent.setSubMenus(new ArrayList<>());
                    parent.getSubMenus().add(m);
                }
            }
        }

        // 3. Chỉ trả về menu root (ParentLevel = 0)
        List<AdminMenu> rootMenus = new ArrayList<>();
        for (AdminMenu m : allMenus) {
            if (m.getParentLevel() == 0) {
                rootMenus.add(m);
            }
        }

        return rootMenus;
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // --- LOGIC TẢI VÀ TRUYỀN MENU CHO SIDEBAR ---
        List<AdminMenu> flatMenus = adminMenuDAO.getActiveMenus();
        List<AdminMenu> treeMenus = buildMenuTree(flatMenus, request.getContextPath());
        request.setAttribute("menus", treeMenus);
        // ----------------------------------------------------

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) action = "/Index";

        // Sử dụng switch case để điều hướng các hành động GET
        switch (action) {
            case "/Index":
                // Lấy tất cả menu (thường là menu cha) để hiển thị danh sách
                // getUserMenus trả về cây menu cấp cha để hiển thị
                request.setAttribute("list", dao.getUserMenus()); 
                request.setAttribute("contentPage", "/WEB-INF/admin/Menu/Index.jsp");
                request.getRequestDispatcher("/WEB-INF/admin/layout.jsp").forward(request, response);
                break;

            case "/Create":
                request.setAttribute("contentPage", "/WEB-INF/admin/Menu/Create.jsp");
                request.getRequestDispatcher("/WEB-INF/admin/layout.jsp").forward(request, response);
                break;

            case "/Edit":
                try {
                    int editId = Integer.parseInt(request.getParameter("id"));
                    request.setAttribute("menu", dao.getById(editId)); // Đặt tên attribute là "menu"
                    request.setAttribute("contentPage", "/WEB-INF/admin/Menu/Edit.jsp");
                    request.getRequestDispatcher("/WEB-INF/admin/layout.jsp").forward(request, response);
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID Menu không hợp lệ.");
                }
                break;

            case "/Delete":
                try {
                    int delId = Integer.parseInt(request.getParameter("id"));
                    request.setAttribute("menu", dao.getById(delId)); // Đặt tên attribute là "menu"
                    request.setAttribute("contentPage", "/WEB-INF/admin/Menu/Delete.jsp");
                    request.getRequestDispatcher("/WEB-INF/admin/layout.jsp").forward(request, response);
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID Menu không hợp lệ.");
                }
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/admin/Menu/Index");
        }
    }

    /**
     * Phương thức helper để lấy dữ liệu từ request và tạo đối tượng Menu.
     * Phương thức này cần thiết vì Menu có nhiều trường dữ liệu phức tạp hơn QLKhoi.
     */
    private Menu getMenuFromRequest(HttpServletRequest request) {
        Menu m = new Menu();
        
        // MenuID chỉ tồn tại khi Edit/Delete
        String menuIdParam = request.getParameter("MenuID");
        if (menuIdParam != null && !menuIdParam.isEmpty()) {
             try {
                 m.setMenuID(Integer.parseInt(menuIdParam));
             } catch (NumberFormatException e) { /* Bỏ qua nếu không phải số */ }
        }

        // Lấy các trường thông tin khác (String)
        m.setMenuName(request.getParameter("MenuName"));
        m.setControllerName(request.getParameter("ControllerName"));
        m.setActionName(request.getParameter("ActionName"));
        m.setIcon(request.getParameter("Icon"));
        m.setIdName(request.getParameter("IdName"));
        m.setItemTarget(request.getParameter("ItemTarget"));
        
        // IsActive (Checkbox)
        m.setActive(request.getParameter("IsActive") != null);

        // Các trường số nguyên (Levels, ParentID, MenuOrder, Position)
        try {
            m.setLevels(Integer.parseInt(request.getParameter("Levels")));
        } catch (NumberFormatException e) { m.setLevels(1); } // Mặc định Levels = 1

        try {
            // ParentID có thể là 0 nếu là menu cha
            String parentIdParam = request.getParameter("ParentID");
            if (parentIdParam != null && !parentIdParam.isEmpty()) {
                 m.setParentID(Integer.parseInt(parentIdParam)); 
            } else {
                 m.setParentID(0);
            }
        } catch (NumberFormatException e) { m.setParentID(0); }
        
        try {
            m.setMenuOrder(Integer.parseInt(request.getParameter("MenuOrder")));
        } catch (NumberFormatException e) { m.setMenuOrder(0); }

        try {
            m.setPosition(Integer.parseInt(request.getParameter("Position")));
        } catch (NumberFormatException e) { m.setPosition(0); }
        
        return m;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Đặt encoding để nhận tiếng Việt
        request.setCharacterEncoding("UTF-8");
        
        String action = request.getPathInfo();

        if ("/Create".equals(action)) {
            Menu m = getMenuFromRequest(request);
            dao.insert(m);
            response.sendRedirect(request.getContextPath() + "/admin/Menu/Index");

        } else if ("/Edit".equals(action)) {
            Menu m = getMenuFromRequest(request);
            dao.update(m);
            response.sendRedirect(request.getContextPath() + "/admin/Menu/Index");

        } else if ("/Delete".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("MenuID"));
                dao.delete(id);
                response.sendRedirect(request.getContextPath() + "/admin/Menu/Index");
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID Menu không hợp lệ.");
            }
        
        } else if ("/ToggleStatus".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Menu m = dao.getById(id);
                if (m != null) {
                    m.setActive(!m.isActive());
                    dao.update(m);
                }
                response.sendRedirect(request.getContextPath() + "/admin/Menu/Index");
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID Menu không hợp lệ.");
            }
        }
    }
}
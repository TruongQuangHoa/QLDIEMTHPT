package service.impl;

import model.DAO.AdminMenuDAO;
import model.DAO.impl.AdminMenuDAOImpl;
import model.bean.AdminMenu;
import service.AdminMenuService;

import java.util.List;

public class AdminMenuServiceImpl implements AdminMenuService {
    private AdminMenuDAO dao = new AdminMenuDAOImpl();

    @Override
    public List<AdminMenu> getAllActiveMenus() {
        return dao.getActiveMenus();
    }
}

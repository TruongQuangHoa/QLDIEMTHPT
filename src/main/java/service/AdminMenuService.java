package service;

import java.util.List;
import model.bean.AdminMenu;

public interface AdminMenuService {
    List<AdminMenu> getAllActiveMenus();
}

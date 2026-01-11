package model.DAO;

import java.util.List;
import model.bean.Menu;

public interface MenuDAO {
    List<Menu> getUserMenus();
    Menu getById(int id);
    void insert(Menu m);
    void update(Menu m);
    void delete(int id);
}

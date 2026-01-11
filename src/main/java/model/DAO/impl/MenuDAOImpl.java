package model.DAO.impl;

import config.DBConnection;
import model.bean.Menu;
import model.bean.QLKhoaHoc;
import model.DAO.MenuDAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuDAOImpl implements MenuDAO {

    @Override
    public List<Menu> getUserMenus() {

        List<Menu> allMenus = new ArrayList<>();
        Map<Integer, Menu> menuMap = new HashMap<>();

        String sql = """
            SELECT *
            FROM Menu
            ORDER BY ParentID ASC, MenuOrder ASC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // 1. Load tất cả menu
            while (rs.next()) {
                Menu m = new Menu();
                m.setMenuID(rs.getInt("MenuID"));
                m.setMenuName(rs.getString("MenuName"));
                m.setActive(rs.getBoolean("IsActive"));
                m.setControllerName(rs.getString("ControllerName"));
                m.setActionName(rs.getString("ActionName"));
                m.setLevels(rs.getInt("Levels"));
                m.setParentID(rs.getInt("ParentID"));
                m.setMenuOrder(rs.getInt("MenuOrder"));
                m.setPosition(rs.getInt("Position"));
                m.setIcon(rs.getString("Icon"));
                m.setIdName(rs.getString("IDName"));
                m.setItemTarget(rs.getString("ItemTarget"));
                m.setSubMenus(new ArrayList<>());

                allMenus.add(m);
                menuMap.put(m.getMenuID(), m);
            }

            // 2. Build cây menu
            List<Menu> rootMenus = new ArrayList<>();

            for (Menu m : allMenus) {
                if (m.getParentID() == 0) {
                    rootMenus.add(m); // Menu cha
                } else {
                    Menu parent = menuMap.get(m.getParentID());
                    if (parent != null) {
                        parent.getSubMenus().add(m);
                    }
                }
            }

            return rootMenus;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

	@Override
	public Menu getById(int id) {
        // ... (Giữ nguyên phương thức này)
		String sql = "SELECT MenuID, MenuName, IsActive, ControllerName, ActionName, Levels, ParentID, MenuOrder, Position, Icon, IDName, ItemTarget FROM Menu WHERE MenuID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Menu m = new Menu();
                m.setMenuID(rs.getInt("MenuID"));
                m.setMenuName(rs.getString("MenuName"));
                m.setControllerName(rs.getString("ControllerName"));
                m.setActionName(rs.getString("ActionName"));
                m.setLevels(rs.getInt("Levels"));
                m.setParentID(rs.getInt("ParentID"));
                m.setMenuOrder(rs.getInt("MenuOrder"));
                m.setPosition(rs.getInt("Position"));
                m.setIcon(rs.getString("Icon"));
                m.setIdName(rs.getString("IdName"));
                m.setItemTarget(rs.getString("ItemTarget"));
                m.setActive(rs.getBoolean("IsActive"));
                return m;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
	}

	/**
	 * Thêm một Menu mới vào cơ sở dữ liệu.
	 * * @param m Đối tượng Menu cần thêm.
	 */
	@Override
	public void insert(Menu m) {
		String sql = """
            INSERT INTO Menu (MenuName, IsActive, ControllerName, ActionName, Levels, ParentID, MenuOrder, Position, Icon, IDName, ItemTarget)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
		try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getMenuName());
            ps.setBoolean(2, m.isActive());
            ps.setString(3, m.getControllerName());
            ps.setString(4, m.getActionName());
            ps.setInt(5, m.getLevels());
            // ParentID có thể là NULL, nếu không phải là Menu con
            if (m.getParentID() == 0) { 
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, m.getParentID());
            }
            ps.setInt(7, m.getMenuOrder());
            ps.setInt(8, m.getPosition());
            ps.setString(9, m.getIcon());
            ps.setString(10, m.getIdName());
            ps.setString(11, m.getItemTarget());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
	}

	/**
	 * Cập nhật thông tin của một Menu đã tồn tại.
	 * * @param m Đối tượng Menu chứa thông tin cập nhật.
	 */
	@Override
	public void update(Menu m) {
		String sql = """
            UPDATE Menu SET 
                MenuName = ?, IsActive = ?, ControllerName = ?, ActionName = ?, 
                Levels = ?, ParentID = ?, MenuOrder = ?, Position = ?, 
                Icon = ?, IDName = ?, ItemTarget = ? 
            WHERE MenuID = ?
        """;
		try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getMenuName());
            ps.setBoolean(2, m.isActive());
            ps.setString(3, m.getControllerName());
            ps.setString(4, m.getActionName());
            ps.setInt(5, m.getLevels());
            // ParentID có thể là NULL, nếu không phải là Menu con
            if (m.getParentID() == 0) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, m.getParentID());
            }
            ps.setInt(7, m.getMenuOrder());
            ps.setInt(8, m.getPosition());
            ps.setString(9, m.getIcon());
            ps.setString(10, m.getIdName());
            ps.setString(11, m.getItemTarget());
            ps.setInt(12, m.getMenuID()); // Điều kiện WHERE

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
	}

	/**
	 * Xóa một Menu dựa trên ID.
	 * * @param id ID của Menu cần xóa.
	 */
	@Override
	public void delete(int id) {
		String sql = "DELETE FROM Menu WHERE MenuID = ?";
		try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
	}
}
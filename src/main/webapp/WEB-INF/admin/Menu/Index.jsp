<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- Import Menu Bean --%>
<%@ page import="model.bean.Menu"%>
<%@ page import="java.util.List"%>
<%@ page import="java.util.function.BiFunction"%>
<c:set var="contextPath" value="${pageContext.request.contextPath}"/>

<%
    // Lấy danh sách menu (dạng cây) từ Controller
    List<Menu> rootMenus = (List<Menu>) request.getAttribute("list"); 
%>

<main id="main" class="main">

    <div class="pagetitle d-flex justify-content-between align-items-center">
        <h2>Danh sách Menu Hệ thống</h2>
        <a href="${contextPath}/admin/Menu/Create" class="btn btn-success">
            <i class="bi bi-plus-lg me-1"></i> Thêm Menu Mới
        </a>
    </div>

    <section class="section dashboard mt-3">
        <div class="row">
            <div class="col-12">
                <div class="card recent-sales overflow-auto">
                    <div class="card-body mt-3">

                        <table class="table table-striped table-bordered">
                            <thead class="table-dark">
                                <tr>
                                    <th class="text-center">ID</th>
                                    <th class="text-start">Tên Menu (Phân cấp)</th>
                                    <th class="text-center">Cấp độ</th>
                                    <th class="text-center">Thứ tự</th>
                                    <th class="text-center">Controller/Action</th>
                                    <th class="text-center">Hiển thị</th>
                                    <th class="text-center">Chức năng</th>
                                </tr>
                            </thead>

                            <tbody>
                                <% 
                                    // ----------------------------------------------------
                                    // SCRIPTLET: Hàm Helper đệ quy để hiển thị Menu Tree
                                    // ----------------------------------------------------
                                    /**
                                     * Hàm đệ quy để render cấu trúc menu thành các hàng HTML.
                                     * (Kỹ thuật này được dùng vì JSTL không hỗ trợ đệ quy dễ dàng).
                                     */
                                    BiFunction<Menu, Integer, String> renderMenuTree = new BiFunction<Menu, Integer, String>() {
                                        @Override
                                        public String apply(Menu menu, Integer level) {
                                            StringBuilder html = new StringBuilder();
                                            String context = (String) request.getAttribute("contextPath");

                                            // Tạo khoảng thụt lề để thể hiện cấp độ
                                            String indent = String.format("<span style='padding-left: %dpx;'></span>", (level - 1) * 20);
                                            String prefix = level > 1 ? "<i class='bi bi-arrow-return-right me-2 text-muted'></i> " : "";
                                            
                                            // Bắt đầu hàng hiện tại
                                            html.append("<tr>");
                                            html.append("<td class='text-center'>").append(menu.getMenuID()).append("</td>");
                                            html.append("<td class='text-start'>").append(indent).append(prefix);
                                            
                                            // Hiển thị Icon (nếu có)
                                            if (menu.getIcon() != null && !menu.getIcon().isEmpty()) {
                                                html.append("<i class='").append(menu.getIcon()).append(" me-2'></i> ");
                                            }
                                            
                                            // Tên Menu (có link chi tiết, giả định nếu cần)
                                            html.append("<b>").append(menu.getMenuName()).append("</b>");
                                            
                                            html.append("</td>");
                                            
                                            html.append("<td class='text-center'>").append(menu.getLevels()).append("</td>");
                                            html.append("<td class='text-center'>").append(menu.getMenuOrder()).append("</td>");
                                            html.append("<td class='text-center'>").append(menu.getControllerName()).append("/").append(menu.getActionName()).append("</td>");

                                            // Cột Hiển thị (Toggle Status)
                                            html.append("<td class='text-center'>");
                                            html.append("<form action='").append(context).append("/admin/Menu/ToggleStatus' method='post' class='d-inline'>");
                                            html.append("<input type='hidden' name='id' value='").append(menu.getMenuID()).append("' />");
                                            
                                            String checked = menu.isActive() ? "checked" : "";
                                            html.append("<input type='checkbox' name='IsActive' ").append(checked).append(" onchange='this.form.submit()' />");
                                            html.append("</form>");
                                            html.append("</td>");

                                            // Cột Chức năng
                                            html.append("<td class='text-center'>");
                                            html.append("<a href='").append(context).append("/admin/Menu/Edit?id=").append(menu.getMenuID()).append("' class='btn btn-primary btn-sm me-2' title='Sửa'>");
                                            html.append("<i class='bi bi-pencil'></i>");
                                            html.append("</a>");

                                            html.append("<a href='").append(context).append("/admin/Menu/Delete?id=").append(menu.getMenuID()).append("' class='btn btn-danger btn-sm' title='Xóa' onclick=\"return confirm('Bạn có chắc muốn xóa Menu \\'").append(menu.getMenuName()).append("\\' không?');\">");
                                            html.append("<i class='bi bi-trash'></i>");
                                            html.append("</a>");
                                            html.append("</td>");
                                            html.append("</tr>");
                                            
                                            // Đệ quy cho SubMenus
                                            if (menu.getSubMenus() != null && !menu.getSubMenus().isEmpty()) {
                                                for (Menu subMenu : menu.getSubMenus()) {
                                                    html.append(apply(subMenu, level + 1)); // Gọi đệ quy
                                                }
                                            }
                                            
                                            return html.toString();
                                        }
                                    };
                                    
                                    // ----------------------------------------------------
                                    // Vòng lặp chính để gọi hàm đệ quy
                                    // ----------------------------------------------------
                                    if (rootMenus != null && !rootMenus.isEmpty()) {
                                        for (Menu menu : rootMenus) {
                                            out.print(renderMenuTree.apply(menu, 1)); // Bắt đầu từ cấp 1
                                        }
                                    } else {
                                %>

                                    <tr>
                                        <td colspan="7" class="text-center">Chưa có dữ liệu Menu</td>
                                    </tr>

                                <% } %>
                            </tbody>
                        </table>

                    </div>
                </div>
            </div>
        </div>
    </section>

</main>
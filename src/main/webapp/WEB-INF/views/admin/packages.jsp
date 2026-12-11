<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Gói Premium"/>
<c:set var="activeMenu" value="admin-packages"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Quản lý gói Premium (Product)</h1>
        <div class="muted">Gói bị ẩn sẽ không hiển thị trên trang bảng giá nhưng đơn hàng cũ vẫn được giữ.</div>
    </div>
</div>

<div class="grid grid-2" style="grid-template-columns: minmax(0,2fr) minmax(0,1fr)">
    <div class="card">
        <div class="table-wrap">
            <table>
                <thead><tr><th>Tên gói</th><th>Giá</th><th>Thời hạn</th><th>Trạng thái</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="p" items="${packages}">
                    <tr>
                        <td><div class="task-title"><c:out value="${p.name}"/></div><div class="small muted"><c:out value="${p.description}"/></div></td>
                        <td style="white-space:nowrap">${p.priceText}</td>
                        <td>${p.durationDays} ngày</td>
                        <td>
                            <c:choose>
                                <c:when test="${p.active}"><span class="badge badge-APPROVED">Đang bán</span></c:when>
                                <c:otherwise><span class="badge badge-free">Đã ẩn</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td class="actions">
                            <a class="btn btn-sm" href="${ctx}/admin/packages?edit=${p.id}">Sửa</a>
                            <form class="inline" method="post" action="${ctx}/admin/packages" onsubmit="return confirm('Xóa gói này?')">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${p.id}">
                                <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty packages}"><tr><td colspan="5" class="empty">Chưa có gói nào.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <h2>${empty editing ? 'Thêm gói mới' : 'Sửa gói'}</h2>
        <form method="post" action="${ctx}/admin/packages">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" value="${editing.id}">
            <div class="field">
                <label for="name">Tên gói</label>
                <input type="text" id="name" name="name" maxlength="100" required value="<c:out value='${editing.name}'/>">
            </div>
            <div class="field">
                <label for="description">Mô tả</label>
                <input type="text" id="description" name="description" maxlength="255" value="<c:out value='${editing.description}'/>">
            </div>
            <div class="row">
                <div class="field">
                    <label for="price">Giá (VNĐ)</label>
                    <input type="number" id="price" name="price" min="0" step="1000" required value="${editing.price}">
                </div>
                <div class="field">
                    <label for="durationDays">Số ngày</label>
                    <input type="number" id="durationDays" name="durationDays" min="1" max="3650" required value="${editing.durationDays}">
                </div>
            </div>
            <div class="field">
                <label class="check"><input type="checkbox" name="active" ${empty editing or editing.active ? 'checked' : ''}> Đang mở bán</label>
            </div>
            <button class="btn btn-primary" type="submit">${empty editing ? 'Thêm gói' : 'Lưu thay đổi'}</button>
            <c:if test="${not empty editing}"><a class="btn" href="${ctx}/admin/packages">Hủy</a></c:if>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

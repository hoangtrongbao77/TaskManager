<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Danh mục"/>
<c:set var="activeMenu" value="categories"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Danh mục công việc</h1>
        <div class="muted">
            Nhóm các công việc theo chủ đề.
            <c:if test="${not me.premium}">Gói Free: ${fn:length(categories)}/${maxCategories} danh mục.</c:if>
        </div>
    </div>
</div>

<div class="grid grid-2" style="grid-template-columns: minmax(0,2fr) minmax(0,1fr)">
    <div class="card">
        <div class="table-wrap">
            <table>
                <thead>
                <tr><th>Tên</th><th>Tiến độ</th><th>Công việc</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="cat" items="${categories}">
                    <tr>
                        <td>
                            <div class="task-title"><span class="dot" style="background:${cat.color}"></span><c:out value="${cat.name}"/></div>
                            <div class="small muted"><c:out value="${cat.description}"/></div>
                        </td>
                        <td style="min-width:120px">
                            <div class="progress"><div style="width:${cat.donePercent}%;background:${cat.color}"></div></div>
                            <div class="small muted">${cat.donePercent}%</div>
                        </td>
                        <td><a href="${ctx}/tasks?category=${cat.id}">${cat.taskCount} việc</a></td>
                        <td class="actions">
                            <a class="btn btn-sm" href="${ctx}/categories?edit=${cat.id}">Sửa</a>
                            <form class="inline" method="post" action="${ctx}/categories"
                                  onsubmit="return confirm('Xóa danh mục này? Các công việc bên trong sẽ chuyển sang Chưa phân loại.')">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${cat.id}">
                                <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty categories}">
                    <tr><td colspan="4" class="empty">Bạn chưa có danh mục nào.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${not empty editing}">
                <h2>Sửa danh mục</h2>
            </c:when>
            <c:otherwise>
                <h2>Thêm danh mục</h2>
            </c:otherwise>
        </c:choose>
        <c:set var="limitReached" value="${empty editing and not me.premium and fn:length(categories) >= maxCategories}"/>
        <c:if test="${limitReached}">
            <div class="alert alert-info">Đã đạt giới hạn gói Free. <a href="${ctx}/premium">Nâng cấp Premium</a> để tạo không giới hạn.</div>
        </c:if>
        <form method="post" action="${ctx}/categories">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="${empty editing ? 'create' : 'update'}">
            <input type="hidden" name="id" value="${editing.id}">
            <div class="field">
                <label for="name">Tên danh mục</label>
                <input type="text" id="name" name="name" maxlength="100" required value="<c:out value='${editing.name}'/>">
            </div>
            <div class="field">
                <label for="color">Màu</label>
                <input type="color" id="color" name="color" value="${empty editing ? '#4f46e5' : editing.color}">
            </div>
            <div class="field">
                <label for="description">Mô tả</label>
                <input type="text" id="description" name="description" maxlength="255" value="<c:out value='${editing.description}'/>">
            </div>
            <button class="btn btn-primary" type="submit" ${limitReached ? 'disabled' : ''}>
                ${empty editing ? 'Thêm' : 'Lưu thay đổi'}
            </button>
            <c:if test="${not empty editing}">
                <a class="btn" href="${ctx}/categories">Hủy</a>
            </c:if>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

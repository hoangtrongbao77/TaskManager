<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Công việc"/>
<c:set var="activeMenu" value="tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<%-- URL hiện tại (kèm bộ lọc) để quay lại sau khi đổi trạng thái / xóa --%>
<c:set var="backUrl" value="/tasks${empty pageContext.request.queryString ? '' : '?'}${pageContext.request.queryString}"/>

<div class="page-head">
    <div>
        <h1>Công việc</h1>
        <div class="muted">
            <c:choose>
                <c:when test="${me.premium}">Bạn có ${taskCount} công việc.</c:when>
                <c:otherwise>Gói Free: ${taskCount}/${maxTasks} công việc.</c:otherwise>
            </c:choose>
        </div>
    </div>
    <div>
        <c:choose>
            <c:when test="${me.premium}">
                <a class="btn" href="${ctx}/export">Xuất CSV</a>
            </c:when>
            <c:otherwise>
                <a class="btn" href="${ctx}/premium" title="Chức năng Premium">Xuất CSV <span class="badge badge-premium">PRO</span></a>
            </c:otherwise>
        </c:choose>
        <a class="btn btn-primary" href="${ctx}/tasks?action=new">+ Thêm công việc</a>
    </div>
</div>

<form class="card" method="get" action="${ctx}/tasks">
    <div class="row">
        <div class="field" style="flex:2">
            <label for="q">Tìm kiếm</label>
            <input type="text" id="q" name="q" placeholder="Tiêu đề hoặc mô tả..." value="<c:out value='${fQ}'/>">
        </div>
        <div class="field">
            <label for="category">Danh mục</label>
            <select id="category" name="category">
                <option value="">Tất cả</option>
                <option value="0" ${fCategory == '0' ? 'selected' : ''}>Chưa phân loại</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${fCategory == cat.id.toString() ? 'selected' : ''}><c:out value="${cat.name}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="status">Trạng thái</label>
            <select id="status" name="status">
                <option value="">Tất cả</option>
                <option value="TODO" ${fStatus == 'TODO' ? 'selected' : ''}>Cần làm</option>
                <option value="IN_PROGRESS" ${fStatus == 'IN_PROGRESS' ? 'selected' : ''}>Đang làm</option>
                <option value="DONE" ${fStatus == 'DONE' ? 'selected' : ''}>Hoàn thành</option>
            </select>
        </div>
        <div class="field" style="flex:0">
            <button class="btn btn-primary" type="submit">Lọc</button>
        </div>
    </div>
</form>

<div class="card">
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>Công việc</th><th>Danh mục</th><th>Ưu tiên</th><th>Hạn chót</th><th>Trạng thái</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="t" items="${tasks}">
                <tr class="${t.status == 'DONE' ? 'task-done' : ''}">
                    <td>
                        <div class="task-title"><c:out value="${t.title}"/></div>
                        <c:if test="${not empty t.description}">
                            <div class="small muted"><c:out value="${fn:length(t.description) > 80 ? fn:substring(t.description, 0, 80).concat('...') : t.description}"/></div>
                        </c:if>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${empty t.categoryName}"><span class="muted small">Chưa phân loại</span></c:when>
                            <c:otherwise><span class="dot" style="background:${t.categoryColor}"></span><c:out value="${t.categoryName}"/></c:otherwise>
                        </c:choose>
                    </td>
                    <td><span class="badge badge-${t.priority}">${t.priorityLabel}</span></td>
                    <td class="${t.overdue ? 'overdue' : ''}" style="white-space:nowrap">${t.dueDateText}</td>
                    <td>
                        <%-- Đổi trạng thái nhanh --%>
                        <form method="post" action="${ctx}/tasks">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="status">
                            <input type="hidden" name="id" value="${t.id}">
                            <input type="hidden" name="back" value="<c:out value='${backUrl}'/>">
                            <select name="status" onchange="this.form.submit()" style="width:auto;padding:4px 8px">
                                <option value="TODO" ${t.status == 'TODO' ? 'selected' : ''}>Cần làm</option>
                                <option value="IN_PROGRESS" ${t.status == 'IN_PROGRESS' ? 'selected' : ''}>Đang làm</option>
                                <option value="DONE" ${t.status == 'DONE' ? 'selected' : ''}>Hoàn thành</option>
                            </select>
                        </form>
                    </td>
                    <td class="actions">
                        <a class="btn btn-sm" href="${ctx}/tasks?action=edit&id=${t.id}">Sửa</a>
                        <form class="inline" method="post" action="${ctx}/tasks" onsubmit="return confirm('Xóa công việc này?')">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${t.id}">
                            <input type="hidden" name="back" value="<c:out value='${backUrl}'/>">
                            <button class="btn btn-sm btn-danger" type="submit">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty tasks}">
                <tr><td colspan="6" class="empty">Không có công việc nào phù hợp.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

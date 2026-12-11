<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isEdit" value="${task.id > 0}"/>
<c:set var="pageTitle" value="${isEdit ? 'Sửa công việc' : 'Thêm công việc'}"/>
<c:set var="activeMenu" value="tasks"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>${pageTitle}</h1>
        <div class="muted"><a href="${ctx}/tasks">&larr; Quay lại danh sách</a></div>
    </div>
</div>

<div class="card" style="max-width:720px">
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/>
            <c:if test="${not me.premium}"> <a href="${ctx}/premium">Xem gói Premium</a></c:if>
        </div>
    </c:if>

    <form method="post" action="${ctx}/tasks">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${task.id}">

        <div class="field">
            <label for="title">Tiêu đề *</label>
            <input type="text" id="title" name="title" maxlength="200" required value="<c:out value='${task.title}'/>">
        </div>
        <div class="field">
            <label for="description">Mô tả</label>
            <textarea id="description" name="description"><c:out value="${task.description}"/></textarea>
        </div>
        <div class="row">
            <div class="field">
                <label for="categoryId">Danh mục</label>
                <select id="categoryId" name="categoryId">
                    <option value="0">Chưa phân loại</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}" ${task.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="field">
                <label for="dueDate">Hạn chót</label>
                <input type="date" id="dueDate" name="dueDate" value="${task.dueDateIso}">
            </div>
        </div>
        <div class="row">
            <div class="field">
                <label for="priority">Độ ưu tiên</label>
                <select id="priority" name="priority">
                    <option value="HIGH" ${task.priority == 'HIGH' ? 'selected' : ''}>Cao</option>
                    <option value="MEDIUM" ${task.priority == 'MEDIUM' ? 'selected' : ''}>Trung bình</option>
                    <option value="LOW" ${task.priority == 'LOW' ? 'selected' : ''}>Thấp</option>
                </select>
            </div>
            <div class="field">
                <label for="status">Trạng thái</label>
                <select id="status" name="status">
                    <option value="TODO" ${task.status == 'TODO' ? 'selected' : ''}>Cần làm</option>
                    <option value="IN_PROGRESS" ${task.status == 'IN_PROGRESS' ? 'selected' : ''}>Đang làm</option>
                    <option value="DONE" ${task.status == 'DONE' ? 'selected' : ''}>Hoàn thành</option>
                </select>
            </div>
        </div>
        <button class="btn btn-primary" type="submit">${isEdit ? 'Lưu thay đổi' : 'Thêm công việc'}</button>
        <a class="btn" href="${ctx}/tasks">Hủy</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>${artist.name} - Nghệ sĩ</title>
    <style>
        body { font-family: Arial, sans-serif; background: #121212; color: #f5f5f5; margin: 0; padding: 24px; }
        .container { max-width: 800px; margin: 0 auto; background: #1e1e1e; padding: 24px; border-radius: 12px; }
        .artist-header { display: flex; align-items: center; gap: 20px; margin-bottom: 24px; }
        .artist-header img { width: 120px; height: 120px; border-radius: 50%; object-fit: cover; border: 2px solid #1db954; }
        .song-list { list-style: none; padding: 0; margin: 0; }
        .song-item { display: flex; justify-content: space-between; align-items: center; padding: 12px; border-bottom: 1px solid #2e2e2e; }
        .back-link { display: inline-block; margin-top: 20px; color: #1db954; text-decoration: none; }
        .back-link:hover { text-decoration: underline; }
    </style>
</head>
<body>
<div class="container">
    <div class="artist-header">
        <c:if test="${not empty artist.image}">
            <img src="${pageContext.request.contextPath}/${artist.image}" alt="${artist.name}">
        </c:if>
        <div>
            <h1>${artist.name}</h1>
            <p>Top bài hát nổi bật</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty songs}">
            <p>Chưa có bài hát nào cho nghệ sĩ này.</p>
        </c:when>
        <c:otherwise>
            <ul class="song-list">
                <c:forEach items="${songs}" var="s">
                    <li class="song-item">
                        <span><strong>${s.title}</strong> - ${s.genre}</span>
                        <span>${s.views} lượt nghe</span>
                    </li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>

    <a class="back-link" href="${pageContext.request.contextPath}/home">&larr; Quay lại trang chủ</a>
</div>
</body>
</html>

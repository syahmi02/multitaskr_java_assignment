<%@ page import="formHandling.Auth"%>
<%@ page import="formHandling.Comments"%>
<%@ page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@  taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
// This page used to be readable by anyone who typed its URL
if (!Auth.isAdmin(session)) {
	response.sendRedirect("login-admin.jsp");
	return;
}

// Reached directly rather than through the servlet, so there is no data yet
if (request.getAttribute("comments") == null) {
	response.sendRedirect("ShowComments");
	return;
}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/comment.css" rel="stylesheet" type="text/css">
<script src="https://code.jquery.com/jquery-3.7.1.slim.min.js"
	integrity="sha384-5AkRS45j4ukf+JbWAfHL8P4onPA9p0KwwP7pUdjSQA3ss9edbJUJc/XcYAiheSSz"
	crossorigin="anonymous" type="text/javascript"></script>
<script src="js/design.js" type="text/javascript"></script>
<title>Multitaskr</title>
</head>
<body>
	<div class="container">
		<header>
			<div>
				<img src="images/logo.png" alt="logo image of the website"
					class="logo">
			</div>
			<button class="toggle" aria-controls="nav-pages"
				aria-expanded="false"></button>
			<nav>
				<ul id="nav-pages" data-visible="false">
					<li><a class="text-color" href="logout.jsp">Home (Logout)</a></li>
				</ul>
			</nav>
		</header>
		<div class="content">
			<p>Messages sent through the contact form</p>
			<c:if test="${not empty errorMessage}">
				<p class="error">
					<c:out value="${errorMessage}" />
				</p>
			</c:if>
			<ul>
				<c:forEach var="comment" items="${comments}">
					<%-- c:out escapes; a bare ${...} let a comment inject markup here --%>
					<li><span class="from"> <c:out
								value="${empty comment.fullName ? 'Unknown sender' : comment.fullName}" />
							<c:if test="${not empty comment.email}">
								&lt;<c:out value="${comment.email}" />&gt;
							</c:if>
					</span> <span class="message"><c:out value="${comment.commentText}" /></span></li>
				</c:forEach>
			</ul>
			<c:if test="${empty comments}">
				<p>No comments yet.</p>
			</c:if>
		</div>
	</div>
</body>
</html>

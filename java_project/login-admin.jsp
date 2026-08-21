<%@ page import="formHandling.Auth"%>
<%@ page import="formHandling.Html"%>
<%@ page import="formHandling.Csrf"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
// Already signed in as the administrator, no need to ask again
if (Auth.isAdmin(session)) {
	response.sendRedirect("ShowComments");
	return;
}

String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/admin-style.css" rel="stylesheet" type="text/css">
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
					<li><a class="text-color" href="main.jsp">Home</a></li>
					<li><a class="text-color" href="todo.jsp">Todo</a></li>
					<li><a class="text-color" href="planner.jsp">Planner</a></li>
					<li><a class="text-color" href="user.jsp">Profile</a></li>
					<li><a class="text-color" href="contact.jsp">Contact</a></li>
				</ul>
			</nav>
		</header>

	</div>
	<div class="container2">
		<input type="checkbox" id="check">
		<div class="login form">
			<header>Login</header>
			<%
			if (errorMessage != null) {
			%>
			<p class="error"><%=Html.escape(errorMessage)%></p>
			<%
			}
			%>
			<form action="ValidateAdmin" method="post">
				<%=Csrf.field(session)%>
				<p>User: Admin</p>
				<input type="password" placeholder="Enter your password"
					name="password-admin" required> <input type="submit"
					class="button" value="Login">
			</form>
		</div>

	</div>
</body>
</html>

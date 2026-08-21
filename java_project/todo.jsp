<%@ page import="formHandling.Auth"%>
<%@ page import="formHandling.Html"%>
<%@ page import="formHandling.Csrf"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
// The list itself lives in the database now, scoped to the signed in
// user's id, so there is no point rendering the page for a visitor who
// is not signed in
if (!Auth.isLoggedIn(session)) {
	response.sendRedirect("main.jsp");
	return;
}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/todostyle.css" rel="stylesheet" type="text/css">
<!-- FontAwesome kit scripts are generated per-account and are not
     versioned static files, so they cannot carry a static SRI hash (the
     content is expected to change server-side). If this needs to be
     airtight, self-host the icon set instead of using the kit script. -->
<script src="https://kit.fontawesome.com/018afc7666.js"
	crossorigin="anonymous"></script>
<script src="https://code.jquery.com/jquery-3.7.1.slim.min.js"
	integrity="sha384-5AkRS45j4ukf+JbWAfHL8P4onPA9p0KwwP7pUdjSQA3ss9edbJUJc/XcYAiheSSz"
	crossorigin="anonymous" type="text/javascript"></script>
<script src="js/design.js" type="text/javascript"></script>
<script src="js/todolist.js" type="text/javascript"></script>
<title>Multitaskr</title>
</head>
<body>
	<div class="container">
		<%
		String username = (String) session.getAttribute("username");
		if (username != null) {
		%>
		<div class="user">
			<p>
				Logged in as:
				<%=Html.escape(username)%></p>
			<a href="logout.jsp"><button>Log out</button></a>
		</div>
		<%
		}
		%>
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

		<div class="todo">
			<h2>
				To-Do List<img src="images/icon.png" alt="todo list icon">
			</h2>
			<div class="list-row">
				<input type="text" id="input-box" placeholder="Add to your list!">
				<button id="addlist">Add</button>
			</div>
			<ul id="list-container" data-csrf="<%=Html.escape(Csrf.token(session))%>">
			</ul>
		</div>
	</div>
</body>
</html>
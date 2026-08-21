<%@ page import="formHandling.Html"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/userstyle.css" rel="stylesheet" type="text/css">
<script src="https://code.jquery.com/jquery-3.7.1.slim.min.js"
	integrity="sha384-5AkRS45j4ukf+JbWAfHL8P4onPA9p0KwwP7pUdjSQA3ss9edbJUJc/XcYAiheSSz"
	crossorigin="anonymous" type="text/javascript"></script>
<script src="js/design.js" type="text/javascript"></script>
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

		<div class="profile">
			<%
			if (username != null) {
			%>
			<h2>Your Profile</h2>
			<div class="profile-row">
				<span class="label">Username</span> <span class="value"><%=Html.escape(username)%></span>
			</div>
			<div class="profile-row">
				<span class="label">Status</span> <span class="value">Signed in</span>
			</div>
			<div class="profile-links">
				<a href="todo.jsp"><button>
						<span></span>My to-do list
					</button></a> <a href="planner.jsp"><button>
						<span></span>My planner
					</button></a>
			</div>
			<%
			} else {
			%>
			<h2>You are not signed in</h2>
			<p>Log in or sign up to see your profile.</p>
			<div class="profile-links">
				<a href="main.jsp"><button>
						<span></span>Go to login
					</button></a>
			</div>
			<%
			}
			%>
		</div>
	</div>
</body>
</html>

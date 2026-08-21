<%@ page import="formHandling.Auth"%>
<%@ page import="formHandling.Html"%>
<%@ page import="formHandling.Csrf"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/contactstyle.css" rel="stylesheet" type="text/css">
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

		<div class="container-content flex">
			<div class="contact flex">
				<div class="header">
					<h1>Contact Us</h1>
					<p>Lorem ipsum dolor sit amet consectetur adipisicing elit.
						Molestias cumque quidem ipsa blanditiis accusantium aperiam
						voluptate neque, adipisci nam labore.</p>
				</div>
				<div class="inside flex">
					<div class="info">
						<div class="box">
							<div class="icon flex">
								<i class="fa-solid fa-map-pin"></i>
							</div>
							<div class="text">
								<h3>Address</h3>
								<p>Lorem ipsum dolor sit amet consectetur adipisicing elit.
									Autem, voluptatem.</p>
							</div>
						</div>
						<div class="box">
							<div class="icon flex">
								<i class="fa-solid fa-phone"></i>
							</div>
							<div class="text">
								<h3>Phone</h3>
								<p>000-000-0000</p>
							</div>
						</div>
						<div class="box">
							<div class="icon flex">
								<i class="fa-solid fa-envelope"></i>
							</div>
							<div class="text">
								<h3>Email</h3>
								<p>something@gmail.com</p>
							</div>
						</div>
					</div>
					<div class="contactForm">
						<form action="AddComment" method = "post">
								<%=Csrf.field(session)%>
							<h3>Send Message</h3>
								<%
								String errorMessage = (String) request.getAttribute("errorMessage");
								if (errorMessage != null) {
								%>
								<p class="error"><%=Html.escape(errorMessage)%></p>
								<%
								} else if (request.getParameter("sent") != null) {
								%>
								<p class="sent">Thanks, your message has been sent.</p>
								<%
								}
								%>
							<%
							// A signed in visitor already gave us their name and email at
							// signup, so there is no point asking again here
							if (!Auth.isLoggedIn(session)) {
							%>
							<div class="inputBox">
								<input type="text" name="fullname" required> <span>Full
									Name</span>
							</div>
							<div class="inputBox">
								<input type="email" name="email" required> <span>Email</span>
							</div>
							<%
							}
							%>
							<div class="inputBox">
								<textarea name= "comments" required></textarea>
								<span>Type your message...</span>
							</div>
							<div class="inputBox">
								<input type="submit" value="Send">
							</div>
						</form>
					</div>
				</div>
			</div>
		</div>
		<footer> </footer>
	</div>
</body>
</html>
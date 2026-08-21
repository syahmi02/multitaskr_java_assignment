<%@ page import="formHandling.Html"%>
<%@ page import="formHandling.Csrf"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
String username = (String) session.getAttribute("username");
String errorMessage = (String) request.getAttribute("errorMessage");

boolean loggedIn = (username != null);

// A failed login or signup lands back here, so the forms have to be on screen
// already rather than waiting for the "Come sign up!" click. Someone already
// signed in has no use for either form, so they are not rendered at all.
boolean showForms = (errorMessage != null) && !loggedIn;
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="css/mainstyle.css" rel="stylesheet" type="text/css">
<script src="https://code.jquery.com/jquery-3.7.1.slim.min.js"
	integrity="sha384-5AkRS45j4ukf+JbWAfHL8P4onPA9p0KwwP7pUdjSQA3ss9edbJUJc/XcYAiheSSz"
	crossorigin="anonymous" type="text/javascript"></script>
<script src="js/design.js" type="text/javascript"></script>
<noscript>
	<%-- Without jQuery the forms stay hidden and the site has no way in --%>
	<style>
.main {
	display: none;
}

.container2 {
	display: block;
}
</style>
</noscript>
<title>Multitaskr</title>
</head>
<body>
	<div class="container">
		<%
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
				<img src="images/logo.png" alt="logo image of the website" class="logo">
			</div>
			<button class="toggle" aria-controls="nav-pages" aria-expanded="false"></button>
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

		<div class="main"<%=showForms ? " style=\"display: none\"" : ""%>>
			<h1>Be the most efficient you you can be!</h1>
			<p>Lorem ipsum dolor sit amet consectetur adipisicing elit.<br>Quam et, iure quibusdam ullam culpa beatae quia nobis repudiandae a reprehenderit!</p>
			<%
			// A logged in visitor can still land here with a message, and there is
			// no form on screen to show it in
			if (loggedIn && errorMessage != null) {
			%>
			<p class="error"><%=Html.escape(errorMessage)%></p>
			<%
			}
			%>
			<div class="main-buttons">
				<%
				if (loggedIn) {
				%>
				<a href = "planner.jsp"><button><span></span>Go to your planner</button></a>
				<%
				} else {
				%>
				<button class="gosignup"><span></span>Come sign up!</button>
				<%
				}
				%>
				<a href = "contact.jsp"><button><span></span>How to contact us?</button></a>
			</div>

		</div>
	</div>
	<%
	if (!loggedIn) {
	%>
	<div class="container2"<%=showForms ? " style=\"display: block\"" : ""%>>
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
		  <form action="ValidateLogin" method="post">
			<%=Csrf.field(session)%>
			<input type="email" placeholder="Enter your email" name="email-login" required>
			<input type="password" placeholder="Enter your password" name="password-login" required>
			<a href="login-admin.jsp">Log in as administrator</a>
			<input type="submit" class="button" value="Login">
		  </form>
		  <div class="signup">
			<span class="signup">Don't have an account?
			 <label for="check">Signup</label>
			</span>
		  </div>
		</div>
		<div class="registration form">
		  <header>Signup</header>
		  <%
		  if (errorMessage != null) {
		  %>
		  <p class="error"><%=Html.escape(errorMessage)%></p>
		  <%
		  }
		  %>
		  <form action="ValidateSignUp" method="post">
			<%=Csrf.field(session)%>
		    <input type="text" placeholder="Enter your username" name="username" required>
			<input type="email" placeholder="Enter your email" name="email-signup" required>
			<input type="password" placeholder="Create a password" name="password-signup" required>
			<input type="password" placeholder="Confirm your password" name="confirm-password-signup" required>
			<input type="submit" class="button" value="Signup">
		  </form>
		  <div class="signup">
			<span class="signup">Already have an account?
			 <label for="check">Login</label>
			</span>
		  </div>
		</div>
	  </div>
	<%
	}
	%>
</body>
</html>

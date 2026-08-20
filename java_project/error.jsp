<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8" isErrorPage="true"%>
<%@ page import="formHandling.Html"%>
<%
// Paths must be absolute. The browser resolves relative URLs against the address
// that failed, so on /multitaskr/some/deep/missing/path a relative href to
// css/mainstyle.css would point at a directory that does not exist.
String base = request.getContextPath();

Integer statusAttr = (Integer) request.getAttribute("javax.servlet.error.status_code");
int status = (statusAttr != null) ? statusAttr.intValue() : 500;

String heading;
String detail;
if (status == 404) {
	heading = "Page not found";
	detail = "That page does not exist. It may have been renamed or the link may be wrong.";
} else {
	heading = "Something went wrong";
	detail = "The page could not be shown. Please try again.";
}

// Log the real cause for whoever is running the server, but never render it:
// a stack trace on screen tells an attacker the file layout and library versions
Throwable cause = (Throwable) request.getAttribute("javax.servlet.error.exception");
if (cause != null) {
	getServletContext().log("Unhandled error at "
			+ request.getAttribute("javax.servlet.error.request_uri"), cause);
}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<link href="<%=base%>/css/errorstyle.css" rel="stylesheet" type="text/css">
<title>Multitaskr</title>
</head>
<body>
	<div class="container">
		<header>
			<div>
				<a href="<%=base%>/main.jsp"><img
					src="<%=base%>/images/logo.png"
					alt="logo image of the website" class="logo"></a>
			</div>
		</header>

		<div class="error-box">
			<p class="status"><%=status%></p>
			<h1><%=Html.escape(heading)%></h1>
			<p><%=Html.escape(detail)%></p>
			<div class="error-links">
				<a href="<%=base%>/main.jsp"><button>
						<span></span>Back to home
					</button></a> <a href="<%=base%>/contact.jsp"><button>
						<span></span>Contact us
					</button></a>
			</div>
		</div>
	</div>
</body>
</html>

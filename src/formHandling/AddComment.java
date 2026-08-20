package formHandling;


import java.io.IOException;
import java.sql.*;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class AddComment
 */
@WebServlet("/AddComment")
public class AddComment extends HttpServlet {
	private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public AddComment() {
        super();
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		if (!Csrf.isValid(request)) {
			request.setAttribute("errorMessage", "Your session expired. Please try again.");
			request.getRequestDispatcher("contact.jsp").forward(request, response);
			return;
		}

		// A signed in visitor already gave us their name and email at signup;
		// asking again on this form served no purpose but to be filled in
		// with whatever they happened to type
		HttpSession session = request.getSession(false);
		String fullName;
		String email;
		if (Auth.isLoggedIn(session)) {
			fullName = (String) session.getAttribute(Auth.USERNAME);
			email = Auth.email(session);
		} else {
			fullName = Validation.trimToNull(request.getParameter("fullname"));
			email = Validation.trimToNull(request.getParameter("email"));
		}

		String comment = Validation.trimToNull(request.getParameter("comments"));

		// The form marks the remaining fields required, but the browser is
		// not the only thing that can post here
		String invalid = null;
		if (comment == null) {
			invalid = "Please type a message before sending.";
		} else if (fullName == null) {
			invalid = "Please tell us your name.";
		} else if (!Validation.isEmail(email)) {
			invalid = "Please give a valid email address so we can reply.";
		}

		if (invalid != null) {
			request.setAttribute("errorMessage", invalid);
			request.getRequestDispatcher("contact.jsp").forward(request, response);
			return;
		}

		// The name and email used to be thrown away: the form fields had no name
		// attribute, and the table had nowhere to put them
		String sql = "INSERT INTO comments (full_name, email, comment_text) VALUES (?, ?, ?)";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, fullName);
			ps.setString(2, email);
			ps.setString(3, comment);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "Could not send your message. Please try again.");
			request.getRequestDispatcher("contact.jsp").forward(request, response);
			return;
		}

		response.sendRedirect("contact.jsp?sent=1");
	}
}

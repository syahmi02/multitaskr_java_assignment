package formHandling;


import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.sql.*;

/**
 * Servlet implementation class ValidateLogin
 */
@WebServlet("/ValidateLogin")
public class ValidateLogin extends HttpServlet {
	private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public ValidateLogin() {
        super();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Logging in is not a GET. Handling it here put the password in the query
		// string and the access log, and made the CSRF token pointless because a
		// forged GET needs no form.
		response.sendRedirect("main.jsp");
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		if (!Csrf.isValid(request)) {
			request.setAttribute("errorMessage", "Your session expired. Please try again.");
			request.getRequestDispatcher("main.jsp").forward(request, response);
			return;
		}

		String email = request.getParameter("email-login");
        String password = request.getParameter("password-login");

        AuthenticatedUser user = authenticateUser(email, password);

        if (user != null) {
        	// Abandon the pre-login session so its id cannot be fixed in advance
        	HttpSession old = request.getSession(false);
        	if (old != null) {
        		old.invalidate();
        	}

        	HttpSession sess = request.getSession(true);
            sess.setAttribute(Auth.USERNAME, user.username);
            sess.setAttribute(Auth.USER_ID, user.id);
            // The query matched this email, so it is the authenticated user's
            sess.setAttribute(Auth.EMAIL, email);
            sess.setAttribute(Auth.ROLE, Auth.ROLE_USER);

            // Redirect to a home page or dashboard
            response.sendRedirect("connection.jsp");
        } else {
            // Authentication failed - forward so main.jsp can render the message
            request.setAttribute("errorMessage", "Invalid email or password");
            request.getRequestDispatcher("main.jsp").forward(request, response);
        }
	}

	private AuthenticatedUser authenticateUser(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        // The password can no longer be matched in SQL, because the stored value
        // is a salted hash. Look the user up by email, then verify.
        String sql = "Select id, username, password from users where email = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Passwords.matches(password, rs.getString("password"))) {
                    // If there is a match, return the id and username together
                    return new AuthenticatedUser(rs.getInt("id"), rs.getString("username"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // Return null if authentication fails
    }

	/**
	 * The two columns needed to start a session, kept together so they cannot
	 * go out of sync between the query and the caller.
	 */
	private static final class AuthenticatedUser {
		final int id;
		final String username;

		AuthenticatedUser(int id, String username) {
			this.id = id;
			this.username = username;
		}
	}
}

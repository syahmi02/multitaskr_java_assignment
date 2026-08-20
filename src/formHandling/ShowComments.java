package formHandling;


import java.io.IOException;
import java.sql.*;
import java.util.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class ShowComments
 */
@WebServlet("/ShowComments")
public class ShowComments extends HttpServlet {
	private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public ShowComments() {
        super();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Every comment in the database was readable by anyone who typed this
		// URL, so the role check has to happen here and not only on the form
		if (!Auth.isAdmin(request.getSession(false))) {
			response.sendRedirect("login-admin.jsp");
			return;
		}

		List<Comments> comments = new ArrayList<>();

		// try-with-resources on the connection too - it used to be left open on
		// every single admin page load
		String sql = "SELECT full_name, email, comment_text FROM comments ORDER BY id DESC";

		try (Connection connection = Database.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {
				Comments comment = new Comments();
				comment.setFullName(resultSet.getString("full_name"));
				comment.setEmail(resultSet.getString("email"));
				comment.setCommentText(resultSet.getString("comment_text"));
				comments.add(comment);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "Could not load the comments.");
		}

		request.setAttribute("comments", comments);
		request.getRequestDispatcher("/admin.jsp").forward(request, response);
	}
}

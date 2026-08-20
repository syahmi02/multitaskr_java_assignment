package formHandling;
import java.io.Serializable;

public class Comments implements Serializable {
	private static final long serialVersionUID = 2L;

	private String fullName;
	private String email;
	private String commentText;

	public Comments()
	{
	}

	public Comments(String commentText) {
		super();
		this.commentText = commentText;
	}

	public Comments(String fullName, String email, String commentText) {
		super();
		this.fullName = fullName;
		this.email = email;
		this.commentText = commentText;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCommentText() {
		return commentText;
	}

	public void setCommentText(String commentText) {
		this.commentText = commentText;
	}
}

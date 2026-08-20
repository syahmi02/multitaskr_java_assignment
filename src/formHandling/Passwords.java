package formHandling;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing with PBKDF2, which ships with the JDK so no extra jar is
 * needed. Replaces storing the password exactly as the user typed it.
 *
 * Stored format:  pbkdf2$&lt;iterations&gt;$&lt;salt-base64&gt;$&lt;hash-base64&gt;
 *
 * The salt is random per user, so two people with the same password get
 * different rows, and the iteration count is stored alongside the hash so it
 * can be raised later without invalidating existing accounts.
 */
public final class Passwords {

	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final String PREFIX = "pbkdf2";
	private static final int ITERATIONS = 120000;
	private static final int KEY_BITS = 256;
	private static final int SALT_BYTES = 16;

	private static final SecureRandom RANDOM = new SecureRandom();

	private Passwords() {
	}

	public static String hash(String plain) {
		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);

		byte[] hash = derive(plain, salt, ITERATIONS);

		Base64.Encoder encoder = Base64.getEncoder().withoutPadding();
		return PREFIX + "$" + ITERATIONS
				+ "$" + encoder.encodeToString(salt)
				+ "$" + encoder.encodeToString(hash);
	}

	/**
	 * @param stored the value read out of users.password
	 */
	public static boolean matches(String plain, String stored) {
		if (plain == null || stored == null) {
			return false;
		}

		String[] parts = stored.split("\\$");
		if (parts.length != 4 || !PREFIX.equals(parts[0])) {
			// Not a hash this class produced. Rejected on purpose rather than
			// falling back to a plain text comparison, so a hand written row
			// cannot quietly bypass hashing.
			return false;
		}

		try {
			int iterations = Integer.parseInt(parts[1]);
			Base64.Decoder decoder = Base64.getDecoder();
			byte[] salt = decoder.decode(parts[2]);
			byte[] expected = decoder.decode(parts[3]);

			byte[] actual = derive(plain, salt, iterations);

			// Constant time, so a comparison cannot be timed to leak the hash
			return MessageDigest.isEqual(expected, actual);
		} catch (RuntimeException e) {
			return false;
		}
	}

	private static byte[] derive(String plain, byte[] salt, int iterations) {
		try {
			KeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, iterations, KEY_BITS);
			return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
		} catch (Exception e) {
			// A missing PBKDF2 provider is not something the caller can recover
			// from, and silently returning false would look like a wrong password
			throw new IllegalStateException("Cannot hash password", e);
		}
	}
}

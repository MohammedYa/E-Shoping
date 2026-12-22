package user.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
public class RememberMeUtil {
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	/**
	 * Generates a cryptographically secure random token.
	 *
	 * @return a URL-safe Base64 token without padding
	 */
	public String generateToken() {

		byte[] randomBytes = new byte[32];

		SECURE_RANDOM.nextBytes(randomBytes);
		
		return Base64.getUrlEncoder()
		        .withoutPadding()
		        .encodeToString(randomBytes);
	}
	
	/**
	 * Generates a SHA-256 hash from the original token.
	 *
	 * @param token the original token
	 * @return the token hash as a hexadecimal string
	 * @throws NoSuchAlgorithmException if SHA-256 is unavailable
	 */
	public String hashToken(String token) throws NoSuchAlgorithmException {
		MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
		byte[] tokenBytes = token.getBytes(StandardCharsets.UTF_8);
		byte[] hashBytes = messageDigest.digest(tokenBytes);
		return HexFormat.of().formatHex(hashBytes);
	} 
}
 
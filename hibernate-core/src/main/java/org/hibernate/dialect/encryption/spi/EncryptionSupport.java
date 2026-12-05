package org.hibernate.dialect.encryption.spi;

import org.hibernate.Incubating;
import org.hibernate.SPI;

/** Native SQL encryption patterns: {@code ?1} is the value and {@code ?2} the key. */
@Incubating(since = "8.1")
@SPI({ SPI.Role.USE, SPI.Role.IMPLEMENT, SPI.Role.SUPPLY })
public interface EncryptionSupport {

	String encryptPattern(boolean binary);

	String decryptPattern(boolean binary);

	/** Whether the key parameter contains the decoded bytes instead of Base64 text. */
	default boolean binaryKey() {
		return false;
	}
}

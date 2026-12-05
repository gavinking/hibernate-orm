package org.hibernate.dialect.encryption.spi;

import org.hibernate.Incubating;
import org.hibernate.SPI;

import static org.hibernate.type.SqlTypes.LONG32VARBINARY;

/**
 * Native SQL encryption patterns: {@code ?1} is the value and {@code ?2} the key.
 * A pattern may refer to the value more than once.
 */
@Incubating(since = "8.1")
@SPI({ SPI.Role.USE, SPI.Role.IMPLEMENT, SPI.Role.SUPPLY })
public interface EncryptionSupport {

	/** The {@linkplain org.hibernate.type.SqlTypes SQL type code} of the column storing the ciphertext. */
	default int getColumnTypeCode() {
		return LONG32VARBINARY;
	}

	String encryptPattern(boolean binary);

	String decryptPattern(boolean binary);

	/** Whether the key parameter contains the decoded bytes instead of Base64 text. */
	default boolean binaryKey() {
		return false;
	}
}

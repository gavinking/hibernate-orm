package org.hibernate.sql.ast.internal.encryption;

import java.util.Base64;
import java.util.Map;

import org.hibernate.MappingException;

import static org.hibernate.cfg.EncryptionSettings.ENCRYPTION_KEY;

/// The configured encryption key, validated and decoded once at boot.
public final class EncryptionKey {
	private final String text;
	private final byte[] bytes;

	private EncryptionKey(String text, byte[] bytes) {
		this.text = text;
		this.bytes = bytes;
	}

	public static EncryptionKey fromSettings(Map<String, Object> settings) {
		if ( settings.get( ENCRYPTION_KEY ) instanceof String key && key.length() == 44 ) {
			try {
				final byte[] bytes = Base64.getDecoder().decode( key );
				if ( bytes.length == 32 ) {
					return new EncryptionKey( key, bytes );
				}
			}
			catch (IllegalArgumentException ignored) {
				// Do not include the key or the decoder exception in diagnostics.
			}
		}
		throw new MappingException( "@Encrypted requires '" + ENCRYPTION_KEY
				+ "' to contain a Base64-encoded random 32-byte key" );
	}

	/// The Base64 text of the key
	String text() {
		return text;
	}

	/// The decoded key
	byte[] bytes() {
		return bytes;
	}

	@Override
	public String toString() {
		return "EncryptionKey[****]";
	}
}

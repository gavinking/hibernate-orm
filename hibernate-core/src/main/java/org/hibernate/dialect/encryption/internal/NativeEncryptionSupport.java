package org.hibernate.dialect.encryption.internal;

import org.hibernate.dialect.encryption.spi.EncryptionSupport;

public enum NativeEncryptionSupport implements EncryptionSupport {
	POSTGRESQL(false) {
		@Override
		public String encryptPattern(boolean binary) {
			return binary
					? "pgp_sym_encrypt_bytea(?1,cast(?2 as text),'cipher-algo=aes256')"
					: "pgp_sym_encrypt(cast(?1 as text),cast(?2 as text),'cipher-algo=aes256')";
		}

		@Override
		public String decryptPattern(boolean binary) {
			return (binary ? "pgp_sym_decrypt_bytea" : "pgp_sym_decrypt") + "(?1,cast(?2 as text))";
		}
	},
	MYSQL(true) {
		@Override
		public String encryptPattern(boolean binary) {
			return aesEncryptPattern( binary, "" );
		}

		@Override
		public String decryptPattern(boolean binary) {
			return aesDecryptPattern( binary, "" );
		}
	},
	MARIADB(true) {
		@Override
		public String encryptPattern(boolean binary) {
			return aesEncryptPattern( binary, ",'aes-256-cbc'" );
		}

		@Override
		public String decryptPattern(boolean binary) {
			return aesDecryptPattern( binary, ",'aes-256-cbc'" );
		}
	},
	SQL_SERVER(false) {
		@Override
		public String encryptPattern(boolean binary) {
			// NEWID prevents SQL Server from evaluating encryption of a constant
			// just once for a whole bulk statement. CRYPT_GEN_RANDOM supplies the
			// prefix; the GUID is only an additional seed, not an encryption key.
			return "encryptbypassphrase(cast(?2 as nvarchar(44)),"
					+ "crypt_gen_random(16,convert(varbinary(16),newid()))+convert(varbinary(max),"
					+ (binary ? "?1" : "cast(?1 as nvarchar(max))") + "))";
		}

		@Override
		public String decryptPattern(boolean binary) {
			final String decrypted = "substring(decryptbypassphrase(cast(?2 as nvarchar(44)),?1),17,8000)";
			return binary ? decrypted : "convert(nvarchar(max)," + decrypted + ")";
		}
	};

	private final boolean binaryKey;

	NativeEncryptionSupport(boolean binaryKey) {
		this.binaryKey = binaryKey;
	}

	@Override
	public boolean binaryKey() {
		return binaryKey;
	}

	private static String aesEncryptPattern(boolean binary, String modeArgument) {
		// CBC encrypts a fresh random first block followed by the plaintext.
		// Its first ciphertext block is therefore a fresh, unpredictable IV for
		// the remaining blocks. This avoids evaluating RANDOM_BYTES twice or
		// sharing an IV across rows of an INSERT SELECT or a bulk UPDATE.
		return "aes_encrypt(concat(random_bytes(16),cast("
				+ (binary ? "?1" : "convert(?1 using utf8mb4)")
				+ " as binary)),?2,unhex(repeat('00',16))"
				+ modeArgument + ")";
	}

	private static String aesDecryptPattern(boolean binary, String modeArgument) {
		final String decrypted = "substring(aes_decrypt(?1,?2,unhex(repeat('00',16))"
				+ modeArgument + "),17)";
		return binary ? decrypted : "convert(" + decrypted + " using utf8mb4)";
	}
}

package org.hibernate.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import org.hibernate.Incubating;
import org.hibernate.binder.internal.EncryptedBinder;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Encrypts a basic {@link String} or {@code byte[]} attribute using database
 * functions. The column contains binary ciphertext; Hibernate expressions
 * referring to the attribute operate on plaintext.
 * <p>
 * Requires {@link org.hibernate.cfg.EncryptionSettings#ENCRYPTION_KEY}, a
 * Base64-encoded, randomly generated 256-bit key. Keys are JDBC parameters,
 * never SQL literals. Changing the key does not migrate existing data.
 * <p>
 * Supported by PostgreSQL with {@code pgcrypto}, MySQL, MariaDB 11.2+, and
 * SQL Server 2017+. MySQL and MariaDB use AES-256-CBC, which provides
 * confidentiality but does not detect tampering. MySQL connections must use
 * {@code block_encryption_mode='aes-256-cbc'}. SQL Server limits the size
 * of the encrypted value to 8000 bytes.
 * <p>
 * Encryption applies to database storage, not to entity state, caches,
 * application logs, or native SQL. Transport encryption is still necessary.
 * Encrypted attributes must not be identifiers, versions, or natural ids.
 *
 * @since 8.1
 */
@Incubating(since = "8.1")
@AttributeBinderType(binder = EncryptedBinder.class)
@Target({ FIELD, METHOD })
@Retention(RUNTIME)
public @interface Encrypted {
}
